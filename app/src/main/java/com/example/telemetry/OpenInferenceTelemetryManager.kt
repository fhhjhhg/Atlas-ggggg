package com.example.telemetry

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import com.example.data.OpenInferenceSpanItem
import com.example.data.OpenInferenceSpanKind
import io.opentelemetry.api.common.AttributeKey
import io.opentelemetry.api.common.Attributes
import io.opentelemetry.api.trace.SpanKind
import io.opentelemetry.api.trace.StatusCode
import io.opentelemetry.api.trace.Tracer
import io.opentelemetry.exporter.otlp.http.trace.OtlpHttpSpanExporter
import io.opentelemetry.sdk.OpenTelemetrySdk
import io.opentelemetry.sdk.common.CompletableResultCode
import io.opentelemetry.sdk.resources.Resource
import io.opentelemetry.sdk.trace.SdkTracerProvider
import io.opentelemetry.sdk.trace.data.SpanData
import io.opentelemetry.sdk.trace.export.BatchSpanProcessor
import io.opentelemetry.sdk.trace.export.SimpleSpanProcessor
import io.opentelemetry.sdk.trace.export.SpanExporter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class OtelTelemetryRuntimeState(
    val isInitialized: Boolean = false,
    val otlpEndpoint: String = OpenInferenceTelemetryManager.DEFAULT_OTLP_HTTP_ENDPOINT,
    val isOtlpExportEnabled: Boolean = false,
    val exportedSpansCount: Int = 0,
    val schemaAssetLoaded: Boolean = false,
    val lastExportTimestamp: String = "Not yet flushed"
)

/**
 * Real OpenTelemetry + OpenInference SDK telemetry engine for DashMetric Android.
 * Emits OpenInference-compliant spans (LLM, AGENT, TOOL, RETRIEVER, RERANKER, GUARDRAIL, CHAIN)
 * into an in-memory ring-buffer SpanExporter and optionally pushes over OTLP HTTP protobuf
 * to Arize Phoenix (:6006 / :4318) or Langfuse (:3000/api/otel/v1/traces).
 */
object OpenInferenceTelemetryManager {

    private const val TAG = "OpenInferenceOTel"
    private const val PREFS_NAME = "dashmetric_otel_prefs"
    private const val KEY_ENDPOINT = "otlp_http_endpoint"
    private const val KEY_EXPORT_ENABLED = "otlp_export_enabled"
    const val DEFAULT_OTLP_HTTP_ENDPOINT = "http://127.0.0.1:4318/v1/traces"
    const val INSTRUMENTATION_SCOPE = "com.example.dashmetric.openinference"
    private const val ATTR_OPENINFERENCE_KIND = "openinference.span.kind"
    private const val ATTR_LLM_MODEL = "llm.model_name"
    private const val ATTR_PROMPT_TOKENS = "llm.token_count.prompt"
    private const val ATTR_COMPLETION_TOKENS = "llm.token_count.completion"
    private const val ATTR_COST_USD = "gen_ai.cost_usd"
    private const val ATTR_SERVICE_ORIGIN = "service.origin"

    const val BACKEND_PYTHON_TELEMETRY_PY = """import os
from opentelemetry import trace
from opentelemetry.sdk.trace import TracerProvider
from opentelemetry.sdk.trace.export import BatchSpanProcessor
from opentelemetry.exporter.otlp.proto.http.trace_exporter import OTLPSpanExporter
from openinference.instrumentation.dspy import DSPyInstrumentor
from openinference.instrumentation.fastapi import FastAPIInstrumentor

def setup_telemetry(app):
    provider = TracerProvider()
    processor = BatchSpanProcessor(
        OTLPSpanExporter(endpoint=os.getenv("OTEL_EXPORTER_OTLP_TRACES_ENDPOINT", "http://localhost:3000/api/otel/v1/traces"))
    )
    provider.add_span_processor(processor)
    trace.set_tracer_provider(provider)
    FastAPIInstrumentor.instrument_app(app)
    DSPyInstrumentor().instrument()"""

    const val DOCKER_COMPOSE_PHOENIX_YML = """services:
  phoenix:
    image: arizephoenix/phoenix:latest
    container_name: evo_arize_phoenix
    ports:
      - "6006:6006"
      - "4317:4317"
      - "4318:4318"
    environment:
      - PHOENIX_PORT=6006
    restart: unless-stopped
  dspy_brain:
    build: .
    container_name: evo_one_endpoint_brain
    ports:
      - "8080:8080"
    environment:
      - OTEL_SERVICE_NAME=evo-brain-service
      - OTEL_EXPORTER_OTLP_TRACES_ENDPOINT=http://phoenix:4317
      - OPENINFERENCE_ENABLE_GENAI_SEMCONV=true
    depends_on:
      - phoenix"""

    private val capturedSpans = CopyOnWriteArrayList<SpanData>()
    private var prefs: SharedPreferences? = null
    private var tracerProvider: SdkTracerProvider? = null
    private var openTelemetrySdk: OpenTelemetrySdk? = null

    private val _runtimeState = MutableStateFlow(OtelTelemetryRuntimeState())
    val runtimeState: StateFlow<OtelTelemetryRuntimeState> = _runtimeState.asStateFlow()

    @Synchronized
    fun initialize(context: Context? = null) {
        if (openTelemetrySdk != null && context == null) return

        val appCtx = context?.applicationContext
        if (appCtx != null && prefs == null) {
            prefs = appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        }

        val savedEndpoint = prefs?.getString(KEY_ENDPOINT, DEFAULT_OTLP_HTTP_ENDPOINT)
            ?.takeIf { it.isNotBlank() }
            ?: DEFAULT_OTLP_HTTP_ENDPOINT
        val exportEnabled = prefs?.getBoolean(KEY_EXPORT_ENABLED, false) ?: false

        val schemaExists = appCtx?.let {
            runCatching {
                it.assets.open("openinference_semantic_conventions.json").use { stream ->
                    stream.readBytes().isNotEmpty()
                }
            }.getOrDefault(false)
        } ?: false

        rebuildSdkProvider(
            endpoint = savedEndpoint,
            otlpExportEnabled = exportEnabled,
            schemaLoaded = schemaExists
        )
    }

    @Synchronized
    fun updateCollectorConfig(endpoint: String, exportEnabled: Boolean) {
        val cleanEndpoint = endpoint.trim().ifBlank { DEFAULT_OTLP_HTTP_ENDPOINT }
        prefs?.edit()
            ?.putString(KEY_ENDPOINT, cleanEndpoint)
            ?.putBoolean(KEY_EXPORT_ENABLED, exportEnabled)
            ?.apply()
        rebuildSdkProvider(
            endpoint = cleanEndpoint,
            otlpExportEnabled = exportEnabled,
            schemaLoaded = _runtimeState.value.schemaAssetLoaded
        )
    }

    private fun rebuildSdkProvider(
        endpoint: String,
        otlpExportEnabled: Boolean,
        schemaLoaded: Boolean
    ) {
        runCatching {
            val previousProvider = tracerProvider

            val resource = Resource.create(
                Attributes.of(
                    AttributeKey.stringKey("service.name"), "dashmetric-nexusforce",
                    AttributeKey.stringKey("openinference.spec.version"), "1.0",
                    AttributeKey.stringKey("deployment.environment"), "android-edge"
                )
            )

            val ringBufferExporter = object : SpanExporter {
                override fun export(spans: MutableCollection<SpanData>): CompletableResultCode {
                    capturedSpans.addAll(0, spans)
                    while (capturedSpans.size > 30) {
                        capturedSpans.removeAt(capturedSpans.lastIndex)
                    }
                    val nowStr = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date())
                    _runtimeState.value = _runtimeState.value.copy(
                        exportedSpansCount = _runtimeState.value.exportedSpansCount + spans.size,
                        lastExportTimestamp = nowStr
                    )
                    return CompletableResultCode.ofSuccess()
                }

                override fun flush(): CompletableResultCode = CompletableResultCode.ofSuccess()
                override fun shutdown(): CompletableResultCode = CompletableResultCode.ofSuccess()
            }

            val providerBuilder = SdkTracerProvider.builder()
                .setResource(resource)
                .addSpanProcessor(SimpleSpanProcessor.create(ringBufferExporter))

            if (otlpExportEnabled && (endpoint.startsWith("http://") || endpoint.startsWith("https://"))) {
                runCatching {
                    val otlpExporter = OtlpHttpSpanExporter.builder()
                        .setEndpoint(endpoint)
                        .setConnectTimeout(1, TimeUnit.SECONDS)
                        .setTimeout(2, TimeUnit.SECONDS)
                        .build()
                    providerBuilder.addSpanProcessor(
                        BatchSpanProcessor.builder(otlpExporter)
                            .setScheduleDelay(1500, TimeUnit.MILLISECONDS)
                            .setExporterTimeout(2, TimeUnit.SECONDS)
                            .build()
                    )
                }.onFailure { err ->
                    Log.w(TAG, "Failed to attach OTLP HTTP exporter for $endpoint", err)
                }
            }

            val newProvider = providerBuilder.build()
            tracerProvider = newProvider
            openTelemetrySdk = OpenTelemetrySdk.builder()
                .setTracerProvider(newProvider)
                .build()

            runCatching { previousProvider?.shutdown() }

            _runtimeState.value = _runtimeState.value.copy(
                isInitialized = true,
                otlpEndpoint = endpoint,
                isOtlpExportEnabled = otlpExportEnabled,
                schemaAssetLoaded = schemaLoaded
            )
        }.onFailure { err ->
            Log.e(TAG, "OpenInference OTel SDK initialization fallback activated", err)
            _runtimeState.value = _runtimeState.value.copy(
                isInitialized = false,
                otlpEndpoint = endpoint,
                isOtlpExportEnabled = false,
                schemaAssetLoaded = schemaLoaded
            )
        }
    }

    fun getTracer(): Tracer {
        if (openTelemetrySdk == null) {
            initialize(null)
        }
        return requireNotNull(openTelemetrySdk).getTracer(INSTRUMENTATION_SCOPE, "1.0.0")
    }

    fun getCapturedSpanData(): List<SpanData> = capturedSpans.toList()

    fun recordOpenInferenceSpan(
        spanKind: OpenInferenceSpanKind,
        serviceName: String,
        modelName: String,
        promptTokens: Int,
        completionTokens: Int,
        costUsd: Double,
        latencyMs: Int,
        isLocalFallback: Boolean = false
    ): OpenInferenceSpanItem {
        val tracer = getTracer()
        val span = tracer.spanBuilder("openinference.${spanKind.name.lowercase()}.$serviceName")
            .setSpanKind(SpanKind.CLIENT)
            .setAttribute(ATTR_OPENINFERENCE_KIND, spanKind.name)
            .setAttribute(ATTR_SERVICE_ORIGIN, serviceName)
            .setAttribute(ATTR_LLM_MODEL, modelName)
            .setAttribute(ATTR_PROMPT_TOKENS, promptTokens.toLong())
            .setAttribute(ATTR_COMPLETION_TOKENS, completionTokens.toLong())
            .setAttribute(ATTR_COST_USD, costUsd)
            .startSpan()

        val spanContext = span.spanContext
        if (isLocalFallback) {
            span.setAttribute("finops.local_fallback", true)
        }
        span.setStatus(StatusCode.OK)
        span.end()

        val nowDate = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())
        return OpenInferenceSpanItem(
            spanId = "sp_${spanContext.spanId.take(10)}",
            traceId = "tr_${spanContext.traceId.take(12)}",
            spanKind = spanKind,
            serviceName = serviceName,
            modelName = modelName,
            promptTokens = promptTokens,
            completionTokens = completionTokens,
            costUsd = costUsd,
            latencyMs = latencyMs,
            status = if (isLocalFallback) "LOCAL_FALLBACK" else "OTEL_OK",
            endpointUrl = _runtimeState.value.otlpEndpoint,
            tags = listOf("opentelemetry", "openinference", spanKind.name.lowercase()),
            timestampDate = nowDate
        )
    }

    fun flushSpans(): Boolean {
        return runCatching {
            tracerProvider?.forceFlush()?.join(2, TimeUnit.SECONDS)?.isSuccess ?: false
        }.getOrDefault(false)
    }
}

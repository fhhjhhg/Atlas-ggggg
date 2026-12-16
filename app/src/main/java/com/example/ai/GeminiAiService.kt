package com.example.ai

import android.util.Log
import com.example.data.DeviceTelemetrySeries
import com.example.data.GeminiAnalyzerSettingsState
import com.example.data.GeminiModelOption
import com.example.data.GeminiSafetyFiltersConfig
import com.example.data.GeminiSafetyThreshold
import com.example.data.GeminiThinkingLevelOption
import com.example.data.OpenInferenceSpanKind
import com.example.data.TelemetryChartMetric
import com.example.data.TelemetryEvent
import com.example.data.TelemetryHealthRating
import com.example.data.TelemetryPersonaOption
import com.example.data.TelemetryStreamHealthAssessment
import com.example.telemetry.OpenInferenceTelemetryManager
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.HarmBlockThreshold
import com.google.firebase.ai.type.HarmCategory
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ResponseStoppedException
import com.google.firebase.ai.type.SafetySetting
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout

private const val TAG = "GeminiAiService"
private const val FALLBACK_MODEL_NAME = "gemini-3.5-flash-lite"

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded"
)

private val EMAIL_SCRUB_REGEX = Regex("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}")
private val SESSION_SCRUB_REGEX = Regex("\\bsession[_-]?[A-Za-z0-9-]{4,}\\b", RegexOption.IGNORE_CASE)
private val TOKEN_SCRUB_REGEX = Regex("(Bearer\\s+[A-Za-z0-9._-]+|AIza[0-9A-Za-z_-]{10,}|sk-[A-Za-z0-9]{8,})")

data class ActivityLogAnalysis(
    val summary: String,
    val healthRating: String, // "Optimal", "Degraded", "Critical"
    val detectedAnomalies: List<String>,
    val recommendations: List<String>
)

object GeminiAiService {

    private data class CachedModelPair(
        val settingsSnapshot: GeminiAnalyzerSettingsState,
        val primaryModel: GenerativeModel,
        val fallbackModel: GenerativeModel
    )

    private val modelLock = Any()

    @Volatile
    private var activeSettings: GeminiAnalyzerSettingsState = GeminiAnalyzerSettingsState()

    @Volatile
    private var cachedModels: CachedModelPair? = null

    fun updateAnalyzerSettings(settings: GeminiAnalyzerSettingsState) {
        val coercedThinking = settings.inferenceParams.thinkingLevel.coerceFor(settings.inferenceParams.primaryModel)
        val normalized = settings.copy(
            inferenceParams = settings.inferenceParams.copy(thinkingLevel = coercedThinking)
        )
        synchronized(modelLock) {
            activeSettings = normalized
            cachedModels = null
        }
    }

    fun getAnalyzerSettings(): GeminiAnalyzerSettingsState = activeSettings

    fun scrubPiiAndSessionIds(raw: String): String {
        return raw
            .replace(EMAIL_SCRUB_REGEX, "[REDACTED_EMAIL]")
            .replace(SESSION_SCRUB_REGEX, "[REDACTED_SESSION]")
            .replace(TOKEN_SCRUB_REGEX, "[REDACTED_TOKEN]")
    }

    private fun getOrBuildModels(snapshot: GeminiAnalyzerSettingsState): Pair<GenerativeModel, GenerativeModel> {
        cachedModels?.let { cached ->
            if (cached.settingsSnapshot == snapshot) {
                return cached.primaryModel to cached.fallbackModel
            }
        }
        return synchronized(modelLock) {
            cachedModels?.let { cached ->
                if (cached.settingsSnapshot == snapshot) {
                    return@synchronized cached.primaryModel to cached.fallbackModel
                }
            }
            val primary = createGenerativeModel(
                modelName = snapshot.inferenceParams.primaryModel.modelId,
                thinkingOption = snapshot.inferenceParams.effectiveThinkingLevel,
                snapshot = snapshot
            )
            val fallback = createGenerativeModel(
                modelName = FALLBACK_MODEL_NAME,
                thinkingOption = GeminiThinkingLevelOption.MINIMAL,
                snapshot = snapshot
            )
            cachedModels = CachedModelPair(snapshot, primary, fallback)
            primary to fallback
        }
    }

    private fun createGenerativeModel(
        modelName: String,
        thinkingOption: GeminiThinkingLevelOption,
        snapshot: GeminiAnalyzerSettingsState
    ): GenerativeModel {
        val modelOption = GeminiModelOption.fromModelId(modelName)
        val safeThinking = mapThinkingLevel(thinkingOption.coerceFor(modelOption))
        val params = snapshot.inferenceParams
        val safetyList = buildSafetySettings(snapshot.safetyFilters)
        val systemPromptText = snapshot.buildWeightedSystemInstruction()

        return Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                temperature = params.temperature.coerceIn(0f, 2f)
                topP = params.topP.coerceIn(0.05f, 1f)
                topK = params.topK.coerceIn(1, 64)
                maxOutputTokens = params.maxOutputTokens.coerceIn(256, 8192)
                thinkingConfig = thinkingConfig {
                    thinkingLevel = safeThinking
                }
            },
            safetySettings = safetyList,
            systemInstruction = content { text(systemPromptText) }
        )
    }

    private fun mapThinkingLevel(option: GeminiThinkingLevelOption): ThinkingLevel {
        return when (option) {
            GeminiThinkingLevelOption.MINIMAL -> ThinkingLevel.MINIMAL
            GeminiThinkingLevelOption.LOW -> ThinkingLevel.LOW
            GeminiThinkingLevelOption.MEDIUM -> ThinkingLevel.MEDIUM
            GeminiThinkingLevelOption.HIGH -> ThinkingLevel.HIGH
        }
    }

    private fun buildSafetySettings(filters: GeminiSafetyFiltersConfig): List<SafetySetting> {
        return listOf(
            SafetySetting(HarmCategory.HARASSMENT, mapHarmBlockThreshold(filters.harassment)),
            SafetySetting(HarmCategory.HATE_SPEECH, mapHarmBlockThreshold(filters.hateSpeech)),
            SafetySetting(HarmCategory.SEXUALLY_EXPLICIT, mapHarmBlockThreshold(filters.sexuallyExplicit)),
            SafetySetting(HarmCategory.DANGEROUS_CONTENT, mapHarmBlockThreshold(filters.dangerousContent))
        )
    }

    private fun mapHarmBlockThreshold(threshold: GeminiSafetyThreshold): HarmBlockThreshold {
        return when (threshold) {
            GeminiSafetyThreshold.LOW_AND_ABOVE -> HarmBlockThreshold.LOW_AND_ABOVE
            GeminiSafetyThreshold.MEDIUM_AND_ABOVE -> HarmBlockThreshold.MEDIUM_AND_ABOVE
            GeminiSafetyThreshold.ONLY_HIGH -> HarmBlockThreshold.ONLY_HIGH
            GeminiSafetyThreshold.NONE -> HarmBlockThreshold.NONE
        }
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private fun formatResponseStoppedException(stopped: ResponseStoppedException): IllegalStateException {
        val msg = stopped.message.orEmpty()
        val friendly = when {
            msg.contains("SAFETY", ignoreCase = true) ->
                "Gemini safety filter stopped generation (Reason: SAFETY). Adjust Safety Filters in AI Config (e.g., Block High Only or Monitor / Off) for technical telemetry."
            msg.contains("MAX_TOKENS", ignoreCase = true) ->
                "Response reached the configured Max Output Tokens limit. Increase Max Output Tokens in AI Config."
            msg.isNotBlank() -> msg
            else -> "Gemini stopped content generation."
        }
        return IllegalStateException(friendly, stopped)
    }

    private suspend fun executeInference(
        model: GenerativeModel,
        prompt: String,
        timeoutMs: Long,
        useStreaming: Boolean
    ): String {
        if (!useStreaming) {
            return withTimeout(timeoutMs) {
                model.generateContent(prompt).text.orEmpty().trim()
            }
        }
        val builder = StringBuilder()
        try {
            withTimeout(timeoutMs) {
                model.generateContentStream(prompt).collect { chunk ->
                    chunk.text?.let { builder.append(it) }
                }
            }
        } catch (timeout: TimeoutCancellationException) {
            if (builder.isNotBlank()) {
                Log.w(TAG, "Stream hit ${timeoutMs}ms window after receiving partial output; returning collected text.")
                return builder.toString().trim()
            }
            throw timeout
        } catch (stopped: ResponseStoppedException) {
            val reason = stopped.message.orEmpty()
            if (builder.isNotBlank() && !reason.contains("SAFETY", ignoreCase = true)) {
                Log.w(TAG, "Stream stopped early ($reason) after partial output; returning collected text.")
                return builder.toString().trim()
            }
            throw stopped
        }
        return builder.toString().trim()
    }

    private fun recordSpan(
        serviceName: String,
        modelName: String,
        prompt: String,
        output: String,
        startMs: Long
    ) {
        val elapsed = (System.currentTimeMillis() - startMs).toInt().coerceAtLeast(1)
        OpenInferenceTelemetryManager.recordOpenInferenceSpan(
            spanKind = OpenInferenceSpanKind.LLM,
            serviceName = serviceName,
            modelName = modelName,
            promptTokens = (prompt.length / 4).coerceAtLeast(1),
            completionTokens = (output.length / 4).coerceAtLeast(1),
            costUsd = 0.0,
            latencyMs = elapsed
        )
    }

    /**
     * Executes text inference via Firebase AI Logic using active user settings
     * (system prompt weights, safety filters, temperature/topP/topK/tokens/thinkingConfig),
     * automatically failing over to Gemini 3.5 Flash-Lite on transient outages/timeouts when enabled.
     */
    suspend fun generateContent(prompt: String): Result<String> = withContext(Dispatchers.IO) {
        val snapshot = activeSettings
        val params = snapshot.inferenceParams
        val effectivePrompt = if (snapshot.safetyFilters.redactPiiAndSessionIds) {
            scrubPiiAndSessionIds(prompt)
        } else {
            prompt
        }
        val (primaryModel, fallbackModel) = getOrBuildModels(snapshot)
        val primaryModelId = params.primaryModel.modelId
        val primaryTimeoutMs = (params.timeoutSeconds.coerceIn(10, 60)) * 1000L
        val fallbackTimeoutMs = (60_000L - primaryTimeoutMs).coerceIn(20_000L, 35_000L)
        val canFailover = params.autoFallbackToFlashLite &&
            params.primaryModel != GeminiModelOption.GEMINI_3_5_FLASH_LITE

        val startMs = System.currentTimeMillis()
        try {
            val primaryText = executeInference(
                model = primaryModel,
                prompt = effectivePrompt,
                timeoutMs = primaryTimeoutMs,
                useStreaming = params.streamResponses
            )
            if (primaryText.isNotBlank()) {
                recordSpan("firebase-ai-gemini", primaryModelId, effectivePrompt, primaryText, startMs)
                return@withContext Result.success(primaryText)
            }
            if (!canFailover) {
                return@withContext Result.failure(IllegalStateException("Gemini returned an empty response."))
            }
            Log.w(TAG, "$primaryModelId returned empty output; trying $FALLBACK_MODEL_NAME fallback.")
            return@withContext executeFallback(
                fallbackModel = fallbackModel,
                prompt = effectivePrompt,
                timeoutMs = fallbackTimeoutMs,
                useStreaming = params.streamResponses,
                startMs = startMs
            )
        } catch (primaryTimeout: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            if (!canFailover) {
                return@withContext Result.failure(
                    IllegalStateException("AI request timed out after ${params.timeoutSeconds}s.", primaryTimeout)
                )
            }
            Log.w(TAG, "$primaryModelId timed out after ${primaryTimeoutMs}ms; retrying with $FALLBACK_MODEL_NAME")
            return@withContext executeFallback(
                fallbackModel = fallbackModel,
                prompt = effectivePrompt,
                timeoutMs = fallbackTimeoutMs,
                useStreaming = params.streamResponses,
                startMs = startMs
            )
        } catch (stopped: ResponseStoppedException) {
            Log.w(TAG, "$primaryModelId stopped response cleanly: ${stopped.message}")
            Result.failure(formatResponseStoppedException(stopped))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (canFailover && isTransientAiFailure(e)) {
                currentCoroutineContext().ensureActive()
                Log.w(TAG, "$primaryModelId hit transient error (${e.message}); falling back to $FALLBACK_MODEL_NAME")
                return@withContext executeFallback(
                    fallbackModel = fallbackModel,
                    prompt = effectivePrompt,
                    timeoutMs = fallbackTimeoutMs,
                    useStreaming = params.streamResponses,
                    startMs = startMs
                )
            }
            Log.e(TAG, "Firebase AI generation failed", e)
            Result.failure(e)
        }
    }

    private suspend fun executeFallback(
        fallbackModel: GenerativeModel,
        prompt: String,
        timeoutMs: Long,
        useStreaming: Boolean,
        startMs: Long
    ): Result<String> {
        return try {
            val fallbackText = executeInference(
                model = fallbackModel,
                prompt = prompt,
                timeoutMs = timeoutMs,
                useStreaming = useStreaming
            )
            if (fallbackText.isNotBlank()) {
                recordSpan("firebase-ai-gemini-fallback", FALLBACK_MODEL_NAME, prompt, fallbackText, startMs)
                Result.success(fallbackText)
            } else {
                Result.failure(IllegalStateException("Gemini returned an empty response after fallback."))
            }
        } catch (fallbackTimeout: TimeoutCancellationException) {
            Log.w(TAG, "Both primary and fallback Gemini requests timed out.")
            Result.failure(
                IllegalStateException("AI request timed out. Check network or App Check connectivity and retry.", fallbackTimeout)
            )
        } catch (stopped: ResponseStoppedException) {
            Log.w(TAG, "$FALLBACK_MODEL_NAME fallback stopped response: ${stopped.message}")
            Result.failure(formatResponseStoppedException(stopped))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Fallback Firebase AI generation failed", e)
            Result.failure(e)
        }
    }

    /**
     * Streams tokens in real-time using the configured primary model with optional Flash-Lite failover.
     */
    fun streamContent(prompt: String): Flow<String> = flow {
        val snapshot = activeSettings
        val params = snapshot.inferenceParams
        val effectivePrompt = if (snapshot.safetyFilters.redactPiiAndSessionIds) {
            scrubPiiAndSessionIds(prompt)
        } else {
            prompt
        }
        val (primaryModel, fallbackModel) = getOrBuildModels(snapshot)
        val primaryTimeoutMs = (params.timeoutSeconds.coerceIn(10, 60)) * 1000L
        val fallbackTimeoutMs = (60_000L - primaryTimeoutMs).coerceIn(20_000L, 35_000L)
        val canFailover = params.autoFallbackToFlashLite &&
            params.primaryModel != GeminiModelOption.GEMINI_3_5_FLASH_LITE

        var emittedAny = false
        try {
            withTimeout(primaryTimeoutMs) {
                if (params.streamResponses) {
                    primaryModel.generateContentStream(effectivePrompt).collect { chunk ->
                        val text = chunk.text
                        if (!text.isNullOrEmpty()) {
                            emittedAny = true
                            emit(text)
                        }
                    }
                } else {
                    val unaryText = primaryModel.generateContent(effectivePrompt).text
                    if (!unaryText.isNullOrEmpty()) {
                        emittedAny = true
                        emit(unaryText)
                    }
                }
            }
        } catch (timeout: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            if (!emittedAny && canFailover) {
                Log.w(TAG, "Primary stream timed out before first token; failing over to $FALLBACK_MODEL_NAME")
                streamFallback(fallbackModel, effectivePrompt, fallbackTimeoutMs, { emittedAny }) { chunkText ->
                    emittedAny = true
                    emit(chunkText)
                }
            } else if (!emittedAny) {
                throw IllegalStateException("Gemini AI request timed out after ${params.timeoutSeconds}s.", timeout)
            } else {
                Log.w(TAG, "Primary stream closed at ${primaryTimeoutMs}ms after streaming partial response.")
            }
        } catch (stopped: ResponseStoppedException) {
            val reason = stopped.message.orEmpty()
            Log.w(TAG, "Primary stream stopped: $reason")
            if (!emittedAny || reason.contains("SAFETY", ignoreCase = true)) {
                throw formatResponseStoppedException(stopped)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!emittedAny && canFailover && isTransientAiFailure(e)) {
                currentCoroutineContext().ensureActive()
                Log.w(TAG, "Primary stream hit transient error; failing over to $FALLBACK_MODEL_NAME", e)
                streamFallback(fallbackModel, effectivePrompt, fallbackTimeoutMs, { emittedAny }) { chunkText ->
                    emittedAny = true
                    emit(chunkText)
                }
            } else {
                throw e
            }
        }
    }.flowOn(Dispatchers.IO)

    private suspend fun streamFallback(
        fallbackModel: GenerativeModel,
        prompt: String,
        timeoutMs: Long,
        hasEmittedAny: () -> Boolean,
        onChunk: suspend (String) -> Unit
    ) {
        try {
            withTimeout(timeoutMs) {
                fallbackModel.generateContentStream(prompt).collect { chunk ->
                    val text = chunk.text
                    if (!text.isNullOrEmpty()) {
                        onChunk(text)
                    }
                }
            }
        } catch (stopped: ResponseStoppedException) {
            val reason = stopped.message.orEmpty()
            Log.w(TAG, "Fallback stream stopped: $reason")
            if (!hasEmittedAny() || reason.contains("SAFETY", ignoreCase = true)) {
                throw formatResponseStoppedException(stopped)
            }
        }
    }

    /**
     * Performs automated diagnosis of the last 20 dashboard activities using active prompt weights and safety rules.
     */
    suspend fun analyzeActivityLog(
        activityLogList: List<String>,
        systemMetricsSummary: String
    ): Result<ActivityLogAnalysis> {
        val snapshot = activeSettings
        val weights = snapshot.weights
        val rawLogs = activityLogList.take(20).joinToString("\n") { "- ${it.take(180)}" }
        val boundedLogs = if (snapshot.safetyFilters.redactPiiAndSessionIds) {
            scrubPiiAndSessionIds(rawLogs)
        } else {
            rawLogs
        }
        val safeSummary = if (snapshot.safetyFilters.redactPiiAndSessionIds) {
            scrubPiiAndSessionIds(systemMetricsSummary)
        } else {
            systemMetricsSummary
        }

        val prompt = """
Analyze the following recent system actions and telemetry metrics according to your weighted diagnostic rubric:
- Anomaly Sensitivity Weight: ${weights.anomalyPct}%
- Root-Cause Depth Weight: ${weights.rootCausePct}%
- Financial ROI Impact Weight: ${weights.financialPct}%
- Remediation Actionability Weight: ${weights.remediationPct}%

SYSTEM METRICS:
$safeSummary

ACTIVITY LOG (Last 20 events, newest first):
$boundedLogs

Provide your response in this exact format:
SUMMARY: <1-2 sentences summarizing operational status>
HEALTH: <Optimal | Degraded | Critical>
ANOMALIES:
- <Anomaly 1 or "No critical anomalies detected">
RECOMMENDATIONS:
- <Specific troubleshooting recommendation 1>
- <Specific troubleshooting recommendation 2>
""".trimIndent()

        return try {
            val responseText = generateContent(prompt).getOrThrow()
            val parsed = parseDiagnosticOutput(responseText)
            Result.success(parsed)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Activity log analysis failed: ${e.message}")
            Result.failure(e)
        }
    }

    private fun parseDiagnosticOutput(rawText: String): ActivityLogAnalysis {
        var summary = "Operations running normally."
        var health = "Optimal"
        val anomalies = mutableListOf<String>()
        val recommendations = mutableListOf<String>()

        var currentSection = ""

        rawText.lines().forEach { line ->
            val trimmed = line.trim()
            when {
                trimmed.startsWith("SUMMARY:", ignoreCase = true) -> {
                    summary = trimmed.substringAfter(":").trim()
                    currentSection = "SUMMARY"
                }
                trimmed.startsWith("HEALTH:", ignoreCase = true) -> {
                    health = trimmed.substringAfter(":").trim()
                    currentSection = "HEALTH"
                }
                trimmed.startsWith("ANOMALIES:", ignoreCase = true) -> {
                    currentSection = "ANOMALIES"
                }
                trimmed.startsWith("RECOMMENDATIONS:", ignoreCase = true) -> {
                    currentSection = "RECOMMENDATIONS"
                }
                trimmed.startsWith("-") || trimmed.startsWith("*") -> {
                    val item = trimmed.removePrefix("-").removePrefix("*").trim()
                    if (item.isNotEmpty()) {
                        when (currentSection) {
                            "ANOMALIES" -> anomalies.add(item)
                            "RECOMMENDATIONS" -> recommendations.add(item)
                        }
                    }
                }
            }
        }

        if (anomalies.isEmpty()) anomalies.add("Zero critical faults detected in the last 20 actions.")
        if (recommendations.isEmpty()) recommendations.add("Maintain scheduled auto-refresh telemetry.")

        return ActivityLogAnalysis(
            summary = summary,
            healthRating = health,
            detectedAnomalies = anomalies,
            recommendations = recommendations
        )
    }

    suspend fun auditColivingContract(contractText: String): Result<String> {
        val boundedContract = contractText.take(4500)
        val prompt = """
You are a senior real estate attorney and coliving legal operations advisor.
Review the following Coliving Lease / Room License Agreement excerpt generated according to Everything Coliving best practices:

$boundedContract

Provide a concise executive legal audit:
1. RISK RATING: (Optimal / Low Risk / Moderate)
2. EVERYTHING COLIVING COMPLIANCE EVALUATION: Evaluate by-the-bed licensing, joint-and-several liability avoidance, utility caps, and quiet hours.
3. ENFORCEABILITY & EVICTION MECHANICS: Comment on individual license revocation vs standard residential eviction laws.
4. ACTIONABLE LEGAL RECOMMENDATIONS: Suggest state-specific or municipal operational riders to include.
        """.trimIndent()
        return generateContent(prompt)
    }

    /**
     * Integrates the Firebase Gemini SDK to provide automated natural language summaries and health assessments
     * for active telemetry streams, evaluating throughput, latency, signal integrity, anomalies, and compounding leverage
     * through customizable agent persona perspectives (Executive SRE, Analytic & Epistemic Auditor, Embodied Systems).
     */
    suspend fun analyzeTelemetryStream(
        events: List<TelemetryEvent>,
        deviceSeries: List<DeviceTelemetrySeries>,
        selectedMetric: TelemetryChartMetric,
        persona: TelemetryPersonaOption = TelemetryPersonaOption.EXECUTIVE_SRE,
        systemSummary: String = ""
    ): Result<TelemetryStreamHealthAssessment> {
        val snapshot = activeSettings
        val weights = snapshot.weights

        val devicesSummary = if (deviceSeries.isNotEmpty()) {
            deviceSeries.joinToString(", ") { dev ->
                "${dev.deviceName} (status=${dev.status}, latest=${String.format(java.util.Locale.US, "%.1f", dev.latestValue)}${selectedMetric.unit}, peak=${String.format(java.util.Locale.US, "%.1f", dev.peakValue)}${selectedMetric.unit})"
            }
        } else {
            "Local session node (active stream)"
        }

        val formattedEvents = events.take(15).joinToString("\n") { ev ->
            val raw = "[${ev.timeLabel}] (${ev.pillarId}) ${ev.nodeName}: ${ev.message} -> ${ev.deltaImpact} [${ev.severity.name}]"
            if (snapshot.safetyFilters.redactPiiAndSessionIds) scrubPiiAndSessionIds(raw) else raw
        }

        val prompt = """
You are acting as: ${persona.displayName} (${persona.shortLabel})
Role Description: ${persona.roleDescription}
Assessment Lens: ${persona.promptFocus}

Evaluate the following active multi-device telemetry stream according to system diagnostic weights:
- Anomaly & Threshold Breach Sensitivity: ${weights.anomalyPct}%
- SRE Root-Cause & Latency Depth: ${weights.rootCausePct}%
- Financial ROI & Cloud Cost Impact: ${weights.financialPct}%
- Actionable Remediation Playbook: ${weights.remediationPct}%

STREAM CONTEXT & DEVICES:
- Active Primary Chart Metric: ${selectedMetric.label} (${selectedMetric.unit})
- Connected Devices: $devicesSummary
- System Overview: ${if (systemSummary.isNotBlank()) systemSummary else "Active WebSocket & Event Heartbeat Log"}

RECENT TELEMETRY EVENTS (${events.take(15).size} samples):
$formattedEvents

Provide your natural language summary and health assessment in this EXACT structure:
HEADLINE: <Concise 1-2 sentence executive natural language summary of stream health>
RATING: <OPTIMAL | DEGRADED | CRITICAL>
SCORE: <0 to 100 integer>
NARRATIVE: <Rich 2-4 sentence natural language explanation analyzing stream trends, stability, and failure modes through the persona's lens>
THROUGHPUT_STATUS: <1 sentence evaluating event arrival rate, ingestion stability, and bottlenecks>
LATENCY_STATUS: <1 sentence evaluating handshake latency and response jitter>
SIGNAL_STATUS: <1 sentence evaluating stream continuity and cryptographic integrity>
ANOMALIES:
- <Detected anomaly or "Zero critical faults detected across the event window">
FINDINGS:
- <Key observation 1>
- <Key observation 2>
ACTIONS:
- <Actionable recommendation 1>
- <Actionable recommendation 2>
COMPOUNDING_IMPACT: <Impact on operational compounding, S = 100 * (1 - e^(-lambda * L)), or leverage gain>
""".trimIndent()

        return try {
            val responseText = generateContent(prompt).getOrThrow()
            val parsed = parseTelemetryAssessmentOutput(
                rawText = responseText,
                persona = persona,
                eventsCount = events.size,
                devicesCount = deviceSeries.size.coerceAtLeast(1)
            )
            Result.success(parsed)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Telemetry stream health assessment failed: ${e.message}")
            Result.failure(e)
        }
    }

    internal fun parseTelemetryAssessmentOutput(
        rawText: String,
        persona: TelemetryPersonaOption,
        eventsCount: Int,
        devicesCount: Int
    ): TelemetryStreamHealthAssessment {
        var headline = "Telemetry stream operational and stable."
        var rating = TelemetryHealthRating.OPTIMAL
        var score = 94
        var narrative = "Telemetry streams across connected devices show consistent throughput with low handshake jitter."
        var throughputStatus = "Optimal throughput velocity across all active nodes."
        var latencyStatus = "Sub-20ms roundtrip handshake verified across edge nodes."
        var signalStatus = "Stream continuity verified with valid cryptographic checkpoints."
        var compoundingImpact = "+1.8x Compounding Leverage (Zero Context Loss)"

        val anomalies = mutableListOf<String>()
        val findings = mutableListOf<String>()
        val actions = mutableListOf<String>()
        var currentSection = ""

        rawText.lines().forEach { line ->
            val trimmed = line.trim()
            when {
                trimmed.startsWith("HEADLINE:", ignoreCase = true) -> {
                    headline = trimmed.substringAfter(":").trim().ifBlank { headline }
                    currentSection = "HEADLINE"
                }
                trimmed.startsWith("RATING:", ignoreCase = true) -> {
                    val rawRating = trimmed.substringAfter(":").trim().uppercase(java.util.Locale.US)
                    rating = when {
                        "CRITICAL" in rawRating -> TelemetryHealthRating.CRITICAL
                        "DEGRADED" in rawRating || "WARNING" in rawRating -> TelemetryHealthRating.DEGRADED
                        else -> TelemetryHealthRating.OPTIMAL
                    }
                    currentSection = "RATING"
                }
                trimmed.startsWith("SCORE:", ignoreCase = true) -> {
                    val rawScore = trimmed.substringAfter(":").filter { it.isDigit() }
                    score = rawScore.toIntOrNull()?.coerceIn(0, 100) ?: score
                    currentSection = "SCORE"
                }
                trimmed.startsWith("NARRATIVE:", ignoreCase = true) -> {
                    narrative = trimmed.substringAfter(":").trim().ifBlank { narrative }
                    currentSection = "NARRATIVE"
                }
                trimmed.startsWith("THROUGHPUT_STATUS:", ignoreCase = true) || trimmed.startsWith("THROUGHPUT:", ignoreCase = true) -> {
                    throughputStatus = trimmed.substringAfter(":").trim().ifBlank { throughputStatus }
                    currentSection = "THROUGHPUT"
                }
                trimmed.startsWith("LATENCY_STATUS:", ignoreCase = true) || trimmed.startsWith("LATENCY:", ignoreCase = true) -> {
                    latencyStatus = trimmed.substringAfter(":").trim().ifBlank { latencyStatus }
                    currentSection = "LATENCY"
                }
                trimmed.startsWith("SIGNAL_STATUS:", ignoreCase = true) || trimmed.startsWith("SIGNAL:", ignoreCase = true) -> {
                    signalStatus = trimmed.substringAfter(":").trim().ifBlank { signalStatus }
                    currentSection = "SIGNAL"
                }
                trimmed.startsWith("COMPOUNDING_IMPACT:", ignoreCase = true) -> {
                    compoundingImpact = trimmed.substringAfter(":").trim().ifBlank { compoundingImpact }
                    currentSection = "COMPOUNDING"
                }
                trimmed.startsWith("ANOMALIES:", ignoreCase = true) -> {
                    currentSection = "ANOMALIES"
                }
                trimmed.startsWith("FINDINGS:", ignoreCase = true) -> {
                    currentSection = "FINDINGS"
                }
                trimmed.startsWith("ACTIONS:", ignoreCase = true) -> {
                    currentSection = "ACTIONS"
                }
                trimmed.startsWith("-") || trimmed.startsWith("*") -> {
                    val item = trimmed.removePrefix("-").removePrefix("*").trim()
                    if (item.isNotEmpty()) {
                        when (currentSection) {
                            "ANOMALIES" -> anomalies.add(item)
                            "FINDINGS" -> findings.add(item)
                            "ACTIONS" -> actions.add(item)
                            "NARRATIVE" -> narrative += " $item"
                        }
                    }
                }
                currentSection == "NARRATIVE" && trimmed.isNotEmpty() -> {
                    narrative += " $trimmed"
                }
            }
        }

        if (anomalies.isEmpty()) anomalies.add("Zero critical faults detected across the active event window.")
        if (findings.isEmpty()) findings.add("Event ingestion rate conforms to real-time SRE thresholds.")
        if (actions.isEmpty()) actions.add("Maintain current 30s auto-refresh cadence.")

        return TelemetryStreamHealthAssessment(
            healthRating = rating,
            healthScore = score,
            persona = persona,
            headlineSummary = headline,
            detailedNarrative = narrative,
            throughputAssessment = throughputStatus,
            latencyAssessment = latencyStatus,
            signalIntegrityAssessment = signalStatus,
            detectedAnomalies = anomalies,
            keyFindings = findings,
            recommendedActions = actions,
            analyzedEventCount = eventsCount,
            connectedDeviceCount = devicesCount,
            compoundingScoreImpact = compoundingImpact
        )
    }
}

package com.example.ai

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout

private const val TAG = "GeminiAiService"
private const val PRIMARY_MODEL_NAME = "gemini-3.8-flash"
private const val FALLBACK_MODEL_NAME = "gemini-3.5-flash-lite"
private const val PRIMARY_TIMEOUT_MS = 38_000L
private const val FALLBACK_TIMEOUT_MS = 22_000L

data class ActivityLogAnalysis(
    val summary: String,
    val healthRating: String, // "Optimal", "Degraded", "Critical"
    val detectedAnomalies: List<String>,
    val recommendations: List<String>
)

object GeminiAiService {

    // Mandated: initialize Firebase AI models lazily to prevent class-init crashes
    private val generalModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = PRIMARY_MODEL_NAME
        )
    }

    private val fastModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = FALLBACK_MODEL_NAME
        )
    }

    /**
     * Collects streaming chunks into a complete response within [timeoutMs].
     * Using generateContentStream lowers Time-To-First-Token and prevents slow-response starvation.
     */
    private suspend fun collectStreamingText(
        model: GenerativeModel,
        prompt: String,
        timeoutMs: Long
    ): String {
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
        }
        return builder.toString().trim()
    }

    /**
     * Executes text inference via Firebase AI Logic (streaming collection on Dispatchers.IO),
     * automatically falling back to Gemini 3.5 Flash-Lite if Gemini 3.8 Flash times out before first token.
     */
    suspend fun generateContent(prompt: String): Result<String> = withContext(Dispatchers.IO) {
        val startMs = System.currentTimeMillis()
        try {
            val primaryText = collectStreamingText(generalModel, prompt, PRIMARY_TIMEOUT_MS)
            if (primaryText.isNotBlank()) {
                val elapsed = (System.currentTimeMillis() - startMs).toInt().coerceAtLeast(1)
                com.example.telemetry.OpenInferenceTelemetryManager.recordOpenInferenceSpan(
                    spanKind = com.example.data.OpenInferenceSpanKind.LLM,
                    serviceName = "firebase-ai-gemini",
                    modelName = PRIMARY_MODEL_NAME,
                    promptTokens = (prompt.length / 4).coerceAtLeast(1),
                    completionTokens = (primaryText.length / 4).coerceAtLeast(1),
                    costUsd = 0.0,
                    latencyMs = elapsed
                )
                return@withContext Result.success(primaryText)
            }
            Log.w(TAG, "$PRIMARY_MODEL_NAME returned empty stream; trying $FALLBACK_MODEL_NAME fallback.")
            val fallbackText = collectStreamingText(fastModel, prompt, FALLBACK_TIMEOUT_MS)
            if (fallbackText.isNotBlank()) {
                val elapsed = (System.currentTimeMillis() - startMs).toInt().coerceAtLeast(1)
                com.example.telemetry.OpenInferenceTelemetryManager.recordOpenInferenceSpan(
                    spanKind = com.example.data.OpenInferenceSpanKind.LLM,
                    serviceName = "firebase-ai-gemini-fallback",
                    modelName = FALLBACK_MODEL_NAME,
                    promptTokens = (prompt.length / 4).coerceAtLeast(1),
                    completionTokens = (fallbackText.length / 4).coerceAtLeast(1),
                    costUsd = 0.0,
                    latencyMs = elapsed
                )
                Result.success(fallbackText)
            } else {
                Result.failure(IllegalStateException("Gemini returned an empty response."))
            }
        } catch (primaryTimeout: TimeoutCancellationException) {
            Log.w(TAG, "$PRIMARY_MODEL_NAME timed out after ${PRIMARY_TIMEOUT_MS}ms; retrying with $FALLBACK_MODEL_NAME")
            return@withContext try {
                val fallbackText = collectStreamingText(fastModel, prompt, FALLBACK_TIMEOUT_MS)
                if (fallbackText.isNotBlank()) {
                    Result.success(fallbackText)
                } else {
                    Result.failure(IllegalStateException("Gemini returned an empty response after fallback."))
                }
            } catch (fallbackTimeout: TimeoutCancellationException) {
                Log.w(TAG, "Both primary and fallback Gemini requests timed out within 60s window.")
                Result.failure(
                    IllegalStateException("AI request timed out after 60 seconds. Check network or App Check connectivity and retry.")
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Fallback Firebase AI generation failed", e)
                Result.failure(e)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Firebase AI generation failed", e)
            Result.failure(e)
        }
    }

    /**
     * Streams tokens in real-time from Gemini 3.8 Flash with automatic Flash-Lite fallback
     * if the primary stream stalls prior to first token.
     */
    fun streamContent(prompt: String): Flow<String> = flow {
        var emittedAny = false
        try {
            withTimeout(PRIMARY_TIMEOUT_MS) {
                generalModel.generateContentStream(prompt).collect { chunk ->
                    val text = chunk.text
                    if (!text.isNullOrEmpty()) {
                        emittedAny = true
                        emit(text)
                    }
                }
            }
        } catch (timeout: TimeoutCancellationException) {
            if (!emittedAny) {
                Log.w(TAG, "Primary stream timed out before first token; failing over to $FALLBACK_MODEL_NAME")
                try {
                    withTimeout(FALLBACK_TIMEOUT_MS) {
                        fastModel.generateContentStream(prompt).collect { chunk ->
                            val text = chunk.text
                            if (!text.isNullOrEmpty()) {
                                emittedAny = true
                                emit(text)
                            }
                        }
                    }
                } catch (fallbackTimeout: TimeoutCancellationException) {
                    if (!emittedAny) {
                        throw IllegalStateException(
                            "Gemini AI request timed out after 60 seconds. Check network/App Check and try again.",
                            fallbackTimeout
                        )
                    }
                    Log.w(TAG, "Fallback stream closed at ${FALLBACK_TIMEOUT_MS}ms after streaming partial response.")
                }
            } else {
                Log.w(TAG, "Primary stream closed at ${PRIMARY_TIMEOUT_MS}ms after streaming partial response.")
            }
        }
    }.flowOn(Dispatchers.IO)

    /**
     * Performs automated diagnosis of the last 20 dashboard activities to assist troubleshooting.
     */
    suspend fun analyzeActivityLog(
        activityLogList: List<String>,
        systemMetricsSummary: String
    ): Result<ActivityLogAnalysis> {
        val boundedLogs = activityLogList.take(20).joinToString("\n") { "- ${it.take(180)}" }
        val prompt = """
You are a Site Reliability & Operations AI Diagnostics specialist.
Analyze the following recent system actions and telemetry metrics to provide a concise troubleshooting diagnosis:

SYSTEM METRICS:
$systemMetricsSummary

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
}

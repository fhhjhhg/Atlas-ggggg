package com.example.data

import android.content.Context
import java.util.Locale
import kotlin.math.roundToInt

enum class GeminiModelOption(
    val modelId: String,
    val displayName: String,
    val badge: String,
    val supportsMinimalThinking: Boolean
) {
    GEMINI_4_HYDROGEN(
        modelId = "gemini-4-hydrogen",
        displayName = "Gemini 4 Hydrogen",
        badge = "Flagship Default",
        supportsMinimalThinking = false
    ),
    GEMINI_3_8_FLASH(
        modelId = "gemini-3.8-flash",
        displayName = "Gemini 3.8 Flash",
        badge = "High-Speed Analyzer",
        supportsMinimalThinking = false
    ),
    GEMINI_3_5_FLASH_LITE(
        modelId = "gemini-3.5-flash-lite",
        displayName = "Gemini 3.5 Flash-Lite",
        badge = "Ultra-Fast Edge",
        supportsMinimalThinking = true
    );

    companion object {
        fun fromModelId(id: String?): GeminiModelOption =
            entries.find { it.modelId == id } ?: GEMINI_4_HYDROGEN
    }
}

enum class GeminiThinkingLevelOption(
    val label: String,
    val summary: String
) {
    MINIMAL("Minimal", "Flash-Lite ultra-low latency"),
    LOW("Low", "Fast reasoning default"),
    MEDIUM("Medium", "Balanced SRE diagnostics"),
    HIGH("High", "Deep multi-hop root cause");

    fun coerceFor(model: GeminiModelOption): GeminiThinkingLevelOption {
        return if (!model.supportsMinimalThinking && this == MINIMAL) LOW else this
    }
}

enum class GeminiSafetyThreshold(
    val label: String,
    val description: String
) {
    LOW_AND_ABOVE("Block Low+", "Strictest filtering across telemetry"),
    MEDIUM_AND_ABOVE("Block Medium+", "Balanced production default"),
    ONLY_HIGH("Block High Only", "Permissive technical diagnostic logs"),
    NONE("Monitor / Off", "Allow raw unredacted SRE stack traces");

    companion object {
        fun fromName(name: String?): GeminiSafetyThreshold =
            entries.find { it.name == name } ?: MEDIUM_AND_ABOVE
    }
}

data class GeminiSafetyFiltersConfig(
    val harassment: GeminiSafetyThreshold = GeminiSafetyThreshold.ONLY_HIGH,
    val hateSpeech: GeminiSafetyThreshold = GeminiSafetyThreshold.ONLY_HIGH,
    val sexuallyExplicit: GeminiSafetyThreshold = GeminiSafetyThreshold.ONLY_HIGH,
    val dangerousContent: GeminiSafetyThreshold = GeminiSafetyThreshold.ONLY_HIGH,
    val redactPiiAndSessionIds: Boolean = true
) {
    val activeFilterProfileLabel: String
        get() {
            val levels = listOf(harassment, hateSpeech, sexuallyExplicit, dangerousContent)
            return when {
                levels.all { it == GeminiSafetyThreshold.LOW_AND_ABOVE } -> "Strict"
                levels.all { it == GeminiSafetyThreshold.NONE } -> "Permissive / Log Mode"
                levels.count { it == GeminiSafetyThreshold.ONLY_HIGH || it == GeminiSafetyThreshold.NONE } >= 3 -> "Technical SRE"
                else -> "Balanced"
            }
        }
}

data class SystemPromptWeightsConfig(
    val anomalySensitivityWeight: Float = 0.35f,
    val rootCauseDepthWeight: Float = 0.25f,
    val financialRoiImpactWeight: Float = 0.20f,
    val remediationActionWeight: Float = 0.20f
) {
    private val rawSum: Float
        get() = (anomalySensitivityWeight + rootCauseDepthWeight + financialRoiImpactWeight + remediationActionWeight)
            .coerceAtLeast(0.01f)

    val anomalyPct: Int
        get() = ((anomalySensitivityWeight / rawSum) * 100f).roundToInt()

    val rootCausePct: Int
        get() = ((rootCauseDepthWeight / rawSum) * 100f).roundToInt()

    val financialPct: Int
        get() = ((financialRoiImpactWeight / rawSum) * 100f).roundToInt()

    val remediationPct: Int
        get() = (100 - anomalyPct - rootCausePct - financialPct).coerceAtLeast(0)
}

data class LlmInferenceParamsConfig(
    val primaryModel: GeminiModelOption = GeminiModelOption.GEMINI_4_HYDROGEN,
    val thinkingLevel: GeminiThinkingLevelOption = GeminiThinkingLevelOption.LOW,
    val temperature: Float = 0.35f,
    val topP: Float = 0.90f,
    val topK: Int = 40,
    val maxOutputTokens: Int = 2048,
    val timeoutSeconds: Int = 25,
    val streamResponses: Boolean = true,
    val autoFallbackToFlashLite: Boolean = true
) {
    val effectiveThinkingLevel: GeminiThinkingLevelOption
        get() = thinkingLevel.coerceFor(primaryModel)
}

enum class AnalyzerSettingsPreset(
    val displayName: String,
    val subtitle: String,
    val weights: SystemPromptWeightsConfig,
    val safetyFilters: GeminiSafetyFiltersConfig,
    val inferenceParams: LlmInferenceParamsConfig
) {
    BALANCED_SRE(
        displayName = "Balanced SRE",
        subtitle = "Gemini 4 Hydrogen • Temp 0.35 • Technical SRE Safety",
        weights = SystemPromptWeightsConfig(0.35f, 0.25f, 0.20f, 0.20f),
        safetyFilters = GeminiSafetyFiltersConfig(
            harassment = GeminiSafetyThreshold.ONLY_HIGH,
            hateSpeech = GeminiSafetyThreshold.ONLY_HIGH,
            sexuallyExplicit = GeminiSafetyThreshold.ONLY_HIGH,
            dangerousContent = GeminiSafetyThreshold.ONLY_HIGH,
            redactPiiAndSessionIds = true
        ),
        inferenceParams = LlmInferenceParamsConfig(
            primaryModel = GeminiModelOption.GEMINI_4_HYDROGEN,
            thinkingLevel = GeminiThinkingLevelOption.LOW,
            temperature = 0.35f,
            topP = 0.90f,
            topK = 40,
            maxOutputTokens = 2048,
            timeoutSeconds = 25,
            streamResponses = true,
            autoFallbackToFlashLite = true
        )
    ),
    CRITICAL_INCIDENT(
        displayName = "Critical Incident",
        subtitle = "Deterministic Triage • Temp 0.15 • High Anomaly Weight",
        weights = SystemPromptWeightsConfig(0.50f, 0.30f, 0.05f, 0.15f),
        safetyFilters = GeminiSafetyFiltersConfig(
            harassment = GeminiSafetyThreshold.ONLY_HIGH,
            hateSpeech = GeminiSafetyThreshold.ONLY_HIGH,
            sexuallyExplicit = GeminiSafetyThreshold.ONLY_HIGH,
            dangerousContent = GeminiSafetyThreshold.ONLY_HIGH,
            redactPiiAndSessionIds = true
        ),
        inferenceParams = LlmInferenceParamsConfig(
            primaryModel = GeminiModelOption.GEMINI_4_HYDROGEN,
            thinkingLevel = GeminiThinkingLevelOption.MEDIUM,
            temperature = 0.15f,
            topP = 0.80f,
            topK = 24,
            maxOutputTokens = 4096,
            timeoutSeconds = 30,
            streamResponses = true,
            autoFallbackToFlashLite = true
        )
    ),
    FINOPS_ROI_AUDIT(
        displayName = "FinOps & ROI Audit",
        subtitle = "Margin & Cloud Cap Focus • Temp 0.25 • Strict Filters",
        weights = SystemPromptWeightsConfig(0.15f, 0.15f, 0.45f, 0.25f),
        safetyFilters = GeminiSafetyFiltersConfig(
            harassment = GeminiSafetyThreshold.LOW_AND_ABOVE,
            hateSpeech = GeminiSafetyThreshold.LOW_AND_ABOVE,
            sexuallyExplicit = GeminiSafetyThreshold.LOW_AND_ABOVE,
            dangerousContent = GeminiSafetyThreshold.MEDIUM_AND_ABOVE,
            redactPiiAndSessionIds = true
        ),
        inferenceParams = LlmInferenceParamsConfig(
            primaryModel = GeminiModelOption.GEMINI_3_8_FLASH,
            thinkingLevel = GeminiThinkingLevelOption.LOW,
            temperature = 0.25f,
            topP = 0.85f,
            topK = 32,
            maxOutputTokens = 3072,
            timeoutSeconds = 35,
            streamResponses = true,
            autoFallbackToFlashLite = true
        )
    ),
    FLASH_LITE_EDGE(
        displayName = "Flash-Lite Triage",
        subtitle = "Sub-second Telemetry Scan • Minimal Thinking • Temp 0.20",
        weights = SystemPromptWeightsConfig(0.40f, 0.20f, 0.10f, 0.30f),
        safetyFilters = GeminiSafetyFiltersConfig(
            harassment = GeminiSafetyThreshold.ONLY_HIGH,
            hateSpeech = GeminiSafetyThreshold.ONLY_HIGH,
            sexuallyExplicit = GeminiSafetyThreshold.ONLY_HIGH,
            dangerousContent = GeminiSafetyThreshold.ONLY_HIGH,
            redactPiiAndSessionIds = true
        ),
        inferenceParams = LlmInferenceParamsConfig(
            primaryModel = GeminiModelOption.GEMINI_3_5_FLASH_LITE,
            thinkingLevel = GeminiThinkingLevelOption.MINIMAL,
            temperature = 0.20f,
            topP = 0.85f,
            topK = 20,
            maxOutputTokens = 1024,
            timeoutSeconds = 20,
            streamResponses = true,
            autoFallbackToFlashLite = false
        )
    )
}

data class GeminiAnalyzerSettingsState(
    val customSystemPrompt: String = DEFAULT_ANALYZER_PROMPT,
    val weights: SystemPromptWeightsConfig = SystemPromptWeightsConfig(),
    val safetyFilters: GeminiSafetyFiltersConfig = GeminiSafetyFiltersConfig(),
    val inferenceParams: LlmInferenceParamsConfig = LlmInferenceParamsConfig(),
    val activePresetName: String = AnalyzerSettingsPreset.BALANCED_SRE.displayName,
    val lastSavedTimestamp: Long = 0L
) {
    fun buildWeightedSystemInstruction(): String {
        val base = customSystemPrompt.trim().ifBlank { DEFAULT_ANALYZER_PROMPT }
        return buildString {
            appendLine(base)
            appendLine()
            appendLine("[TELEMETRY ANALYZER SYSTEM WEIGHTS]")
            appendLine("- Anomaly & Threshold Breach Sensitivity: ${weights.anomalyPct}%")
            appendLine("- SRE Root-Cause & Latency Depth: ${weights.rootCausePct}%")
            appendLine("- Financial ROI & Cloud Cost Impact: ${weights.financialPct}%")
            appendLine("- Actionable Remediation Playbook: ${weights.remediationPct}%")
            if (safetyFilters.redactPiiAndSessionIds) {
                appendLine("- Privacy Guardrail: Redact user emails, tokens, and session identifiers from output.")
            }
            appendLine(
                String.format(
                    Locale.US,
                    "[INFERENCE PROFILE] Model=%s | Thinking=%s | Temp=%.2f | TopP=%.2f | TopK=%d | MaxTokens=%d",
                    inferenceParams.primaryModel.modelId,
                    inferenceParams.effectiveThinkingLevel.name,
                    inferenceParams.temperature,
                    inferenceParams.topP,
                    inferenceParams.topK,
                    inferenceParams.maxOutputTokens
                )
            )
        }.trim()
    }

    companion object {
        val DEFAULT_ANALYZER_PROMPT = """
You are an expert Autonomous Operations & Site Reliability Engineer (SRE) for NexusForce Cyber-Physical Workstation.
Analyze incoming operational telemetry, user metrics, and historical trajectories to deliver:
1. Executive operational health assessment (OPTIMAL, DEGRADED, CRITICAL)
2. Precise numerical insights with root cause diagnosis
3. Concrete, high-velocity intervention recommendations
Prioritize systemic leverage, 1000x time-savings, and zero context-compaction memory fidelity.
        """.trimIndent()
    }
}

object GeminiAnalyzerSettingsStore {
    private const val PREFS_NAME = "nexus_gemini_analyzer_settings_prefs"
    private const val KEY_SYSTEM_PROMPT = "custom_system_prompt"
    private const val KEY_WEIGHT_ANOMALY = "weight_anomaly"
    private const val KEY_WEIGHT_ROOT_CAUSE = "weight_root_cause"
    private const val KEY_WEIGHT_FINANCIAL = "weight_financial"
    private const val KEY_WEIGHT_REMEDIATION = "weight_remediation"
    private const val KEY_SAFETY_HARASSMENT = "safety_harassment"
    private const val KEY_SAFETY_HATE = "safety_hate"
    private const val KEY_SAFETY_SEXUAL = "safety_sexual"
    private const val KEY_SAFETY_DANGEROUS = "safety_dangerous"
    private const val KEY_REDACT_PII = "redact_pii"
    private const val KEY_MODEL_ID = "model_id"
    private const val KEY_THINKING_LEVEL = "thinking_level"
    private const val KEY_TEMPERATURE = "temperature"
    private const val KEY_TOP_P = "top_p"
    private const val KEY_TOP_K = "top_k"
    private const val KEY_MAX_TOKENS = "max_tokens"
    private const val KEY_TIMEOUT_SECONDS = "timeout_seconds"
    private const val KEY_STREAM = "stream_responses"
    private const val KEY_AUTO_FALLBACK = "auto_fallback"
    private const val KEY_PRESET_NAME = "active_preset_name"
    private const val KEY_LAST_SAVED = "last_saved_timestamp"
    private const val KEY_CONFIG_VERSION = "config_version"
    private const val CURRENT_CONFIG_VERSION = 2

    fun load(context: Context, fallbackPrompt: String = GeminiAnalyzerSettingsState.DEFAULT_ANALYZER_PROMPT): GeminiAnalyzerSettingsState {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val model = GeminiModelOption.fromModelId(prefs.getString(KEY_MODEL_ID, GeminiModelOption.GEMINI_4_HYDROGEN.modelId))
        val rawThinking = runCatching {
            GeminiThinkingLevelOption.valueOf(prefs.getString(KEY_THINKING_LEVEL, GeminiThinkingLevelOption.LOW.name) ?: GeminiThinkingLevelOption.LOW.name)
        }.getOrDefault(GeminiThinkingLevelOption.LOW)
        val storedPreset = prefs.getString(KEY_PRESET_NAME, AnalyzerSettingsPreset.BALANCED_SRE.displayName)
            ?: AnalyzerSettingsPreset.BALANCED_SRE.displayName
        val storedVersion = prefs.getInt(KEY_CONFIG_VERSION, 1)
        val needsSafetyCalibration = storedVersion < CURRENT_CONFIG_VERSION &&
            storedPreset == AnalyzerSettingsPreset.BALANCED_SRE.displayName

        val loadedSafety = if (needsSafetyCalibration) {
            GeminiSafetyFiltersConfig()
        } else {
            GeminiSafetyFiltersConfig(
                harassment = GeminiSafetyThreshold.fromName(prefs.getString(KEY_SAFETY_HARASSMENT, GeminiSafetyThreshold.ONLY_HIGH.name)),
                hateSpeech = GeminiSafetyThreshold.fromName(prefs.getString(KEY_SAFETY_HATE, GeminiSafetyThreshold.ONLY_HIGH.name)),
                sexuallyExplicit = GeminiSafetyThreshold.fromName(prefs.getString(KEY_SAFETY_SEXUAL, GeminiSafetyThreshold.ONLY_HIGH.name)),
                dangerousContent = GeminiSafetyThreshold.fromName(prefs.getString(KEY_SAFETY_DANGEROUS, GeminiSafetyThreshold.ONLY_HIGH.name)),
                redactPiiAndSessionIds = prefs.getBoolean(KEY_REDACT_PII, true)
            )
        }

        return GeminiAnalyzerSettingsState(
            customSystemPrompt = prefs.getString(KEY_SYSTEM_PROMPT, fallbackPrompt) ?: fallbackPrompt,
            weights = SystemPromptWeightsConfig(
                anomalySensitivityWeight = prefs.getFloat(KEY_WEIGHT_ANOMALY, 0.35f).coerceIn(0f, 1f),
                rootCauseDepthWeight = prefs.getFloat(KEY_WEIGHT_ROOT_CAUSE, 0.25f).coerceIn(0f, 1f),
                financialRoiImpactWeight = prefs.getFloat(KEY_WEIGHT_FINANCIAL, 0.20f).coerceIn(0f, 1f),
                remediationActionWeight = prefs.getFloat(KEY_WEIGHT_REMEDIATION, 0.20f).coerceIn(0f, 1f)
            ),
            safetyFilters = loadedSafety,
            inferenceParams = LlmInferenceParamsConfig(
                primaryModel = model,
                thinkingLevel = rawThinking.coerceFor(model),
                temperature = prefs.getFloat(KEY_TEMPERATURE, 0.35f).coerceIn(0f, 2f),
                topP = prefs.getFloat(KEY_TOP_P, 0.90f).coerceIn(0.05f, 1f),
                topK = prefs.getInt(KEY_TOP_K, 40).coerceIn(1, 64),
                maxOutputTokens = prefs.getInt(KEY_MAX_TOKENS, 2048).coerceIn(256, 8192),
                timeoutSeconds = prefs.getInt(KEY_TIMEOUT_SECONDS, 25).coerceIn(10, 60),
                streamResponses = prefs.getBoolean(KEY_STREAM, true),
                autoFallbackToFlashLite = prefs.getBoolean(KEY_AUTO_FALLBACK, true)
            ),
            activePresetName = storedPreset,
            lastSavedTimestamp = prefs.getLong(KEY_LAST_SAVED, 0L)
        )
    }

    fun save(context: Context, state: GeminiAnalyzerSettingsState) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .putString(KEY_SYSTEM_PROMPT, state.customSystemPrompt)
            .putFloat(KEY_WEIGHT_ANOMALY, state.weights.anomalySensitivityWeight)
            .putFloat(KEY_WEIGHT_ROOT_CAUSE, state.weights.rootCauseDepthWeight)
            .putFloat(KEY_WEIGHT_FINANCIAL, state.weights.financialRoiImpactWeight)
            .putFloat(KEY_WEIGHT_REMEDIATION, state.weights.remediationActionWeight)
            .putString(KEY_SAFETY_HARASSMENT, state.safetyFilters.harassment.name)
            .putString(KEY_SAFETY_HATE, state.safetyFilters.hateSpeech.name)
            .putString(KEY_SAFETY_SEXUAL, state.safetyFilters.sexuallyExplicit.name)
            .putString(KEY_SAFETY_DANGEROUS, state.safetyFilters.dangerousContent.name)
            .putBoolean(KEY_REDACT_PII, state.safetyFilters.redactPiiAndSessionIds)
            .putString(KEY_MODEL_ID, state.inferenceParams.primaryModel.modelId)
            .putString(KEY_THINKING_LEVEL, state.inferenceParams.effectiveThinkingLevel.name)
            .putFloat(KEY_TEMPERATURE, state.inferenceParams.temperature)
            .putFloat(KEY_TOP_P, state.inferenceParams.topP)
            .putInt(KEY_TOP_K, state.inferenceParams.topK)
            .putInt(KEY_MAX_TOKENS, state.inferenceParams.maxOutputTokens)
            .putInt(KEY_TIMEOUT_SECONDS, state.inferenceParams.timeoutSeconds)
            .putBoolean(KEY_STREAM, state.inferenceParams.streamResponses)
            .putBoolean(KEY_AUTO_FALLBACK, state.inferenceParams.autoFallbackToFlashLite)
            .putString(KEY_PRESET_NAME, state.activePresetName)
            .putLong(KEY_LAST_SAVED, state.lastSavedTimestamp)
            .putInt(KEY_CONFIG_VERSION, CURRENT_CONFIG_VERSION)
            .apply()
    }
}

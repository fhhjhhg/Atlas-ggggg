package com.example

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToKey
import androidx.test.core.app.ApplicationProvider
import com.example.ai.GeminiAiService
import com.example.data.AnalyzerSettingsPreset
import com.example.data.GeminiAnalyzerSettingsState
import com.example.data.GeminiAnalyzerSettingsStore
import com.example.data.GeminiModelOption
import com.example.data.GeminiSafetyFiltersConfig
import com.example.data.GeminiSafetyThreshold
import com.example.data.GeminiThinkingLevelOption
import com.example.data.LlmInferenceParamsConfig
import com.example.data.PromptTestScenario
import com.example.data.SystemPromptWeightsConfig
import com.example.ui.NexusDashboardViewModel
import com.example.ui.screens.GeminiAnalyzerSettingsScreen
import com.example.ui.theme.MyApplicationTheme
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class GeminiAnalyzerSettingsTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun systemPromptWeights_alwaysNormalizeToHundredPercent() {
        val balanced = SystemPromptWeightsConfig(0.35f, 0.25f, 0.20f, 0.20f)
        assertEquals(
            100,
            balanced.anomalyPct + balanced.rootCausePct + balanced.financialPct + balanced.remediationPct
        )
        assertEquals(35, balanced.anomalyPct)

        val skewed = SystemPromptWeightsConfig(0.90f, 0.30f, 0.10f, 0.70f)
        assertEquals(
            100,
            skewed.anomalyPct + skewed.rootCausePct + skewed.financialPct + skewed.remediationPct
        )
        assertEquals(45, skewed.anomalyPct)
        assertEquals(35, skewed.remediationPct)
    }

    @Test
    fun thinkingLevel_coercesMinimalOnUnsupportedModels() {
        assertEquals(
            GeminiThinkingLevelOption.LOW,
            GeminiThinkingLevelOption.MINIMAL.coerceFor(GeminiModelOption.GEMINI_4_HYDROGEN)
        )
        assertEquals(
            GeminiThinkingLevelOption.LOW,
            GeminiThinkingLevelOption.MINIMAL.coerceFor(GeminiModelOption.GEMINI_3_8_FLASH)
        )
        assertEquals(
            GeminiThinkingLevelOption.MINIMAL,
            GeminiThinkingLevelOption.MINIMAL.coerceFor(GeminiModelOption.GEMINI_3_5_FLASH_LITE)
        )
    }

    @Test
    fun weightedSystemInstruction_andPiiScrubbing_reflectActiveConfiguration() {
        val state = GeminiAnalyzerSettingsState(
            customSystemPrompt = "Prioritize zero-downtime edge telemetry triage.",
            weights = SystemPromptWeightsConfig(0.50f, 0.25f, 0.15f, 0.10f),
            safetyFilters = GeminiSafetyFiltersConfig(redactPiiAndSessionIds = true),
            inferenceParams = LlmInferenceParamsConfig(
                primaryModel = GeminiModelOption.GEMINI_4_HYDROGEN,
                thinkingLevel = GeminiThinkingLevelOption.MEDIUM,
                temperature = 0.20f
            )
        )
        val compiled = state.buildWeightedSystemInstruction()
        assertTrue(compiled.contains("Prioritize zero-downtime edge telemetry triage."))
        assertTrue(compiled.contains("Anomaly & Threshold Breach Sensitivity: 50%"))
        assertTrue(compiled.contains("Privacy Guardrail: Redact user emails"))
        assertTrue(compiled.contains("Model=gemini-4-hydrogen"))
        assertTrue(compiled.contains("Thinking=MEDIUM"))

        val rawTelemetry = "User ops.lead@nexusforce.io on session_abc12345 used Bearer secretToken99"
        val scrubbed = GeminiAiService.scrubPiiAndSessionIds(rawTelemetry)
        assertFalse(scrubbed.contains("ops.lead@nexusforce.io"))
        assertFalse(scrubbed.contains("session_abc12345"))
        assertFalse(scrubbed.contains("secretToken99"))
        assertTrue(scrubbed.contains("[REDACTED_EMAIL]"))
        assertTrue(scrubbed.contains("[REDACTED_SESSION]"))
        assertTrue(scrubbed.contains("[REDACTED_TOKEN]"))
    }

    @Test
    fun settingsStore_persistsAndRestoresFullConfiguration() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val custom = GeminiAnalyzerSettingsState(
            customSystemPrompt = "Custom FinOps + SRE Analyzer Directive",
            weights = SystemPromptWeightsConfig(0.40f, 0.30f, 0.20f, 0.10f),
            safetyFilters = GeminiSafetyFiltersConfig(
                harassment = GeminiSafetyThreshold.LOW_AND_ABOVE,
                hateSpeech = GeminiSafetyThreshold.LOW_AND_ABOVE,
                sexuallyExplicit = GeminiSafetyThreshold.ONLY_HIGH,
                dangerousContent = GeminiSafetyThreshold.NONE,
                redactPiiAndSessionIds = false
            ),
            inferenceParams = LlmInferenceParamsConfig(
                primaryModel = GeminiModelOption.GEMINI_3_5_FLASH_LITE,
                thinkingLevel = GeminiThinkingLevelOption.MINIMAL,
                temperature = 0.15f,
                topP = 0.75f,
                topK = 16,
                maxOutputTokens = 4096,
                timeoutSeconds = 25,
                streamResponses = false,
                autoFallbackToFlashLite = false
            ),
            activePresetName = "Custom",
            lastSavedTimestamp = 123456789L
        )

        GeminiAnalyzerSettingsStore.save(context, custom)
        val restored = GeminiAnalyzerSettingsStore.load(context)

        assertEquals(custom.customSystemPrompt, restored.customSystemPrompt)
        assertEquals(custom.weights.anomalyPct, restored.weights.anomalyPct)
        assertEquals(GeminiSafetyThreshold.LOW_AND_ABOVE, restored.safetyFilters.harassment)
        assertEquals(GeminiSafetyThreshold.NONE, restored.safetyFilters.dangerousContent)
        assertFalse(restored.safetyFilters.redactPiiAndSessionIds)
        assertEquals(GeminiModelOption.GEMINI_3_5_FLASH_LITE, restored.inferenceParams.primaryModel)
        assertEquals(GeminiThinkingLevelOption.MINIMAL, restored.inferenceParams.effectiveThinkingLevel)
        assertEquals(0.15f, restored.inferenceParams.temperature, 0.001f)
        assertEquals(0.75f, restored.inferenceParams.topP, 0.001f)
        assertEquals(16, restored.inferenceParams.topK)
        assertEquals(4096, restored.inferenceParams.maxOutputTokens)
        assertEquals(25, restored.inferenceParams.timeoutSeconds)
        assertFalse(restored.inferenceParams.streamResponses)
        assertFalse(restored.inferenceParams.autoFallbackToFlashLite)
        assertEquals("Custom", restored.activePresetName)
    }

    @Test
    fun viewModel_presetSaveReset_syncsWithGeminiAiService() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val vm = NexusDashboardViewModel()
        vm.stopTimersForTesting()

        vm.openGeminiAnalyzerSettings()
        assertTrue(vm.uiState.value.isGeminiAnalyzerSettingsOpen)

        vm.applyAnalyzerPreset(AnalyzerSettingsPreset.CRITICAL_INCIDENT)
        assertEquals("Critical Incident", vm.uiState.value.geminiAnalyzerSettings.activePresetName)
        assertEquals(50, vm.uiState.value.geminiAnalyzerSettings.weights.anomalyPct)
        assertEquals(0.15f, GeminiAiService.getAnalyzerSettings().inferenceParams.temperature, 0.001f)

        vm.saveGeminiAnalyzerSettings(context)
        assertFalse(vm.uiState.value.isGeminiAnalyzerSettingsOpen)

        val reloadedVm = NexusDashboardViewModel()
        reloadedVm.stopTimersForTesting()
        reloadedVm.loadGeminiAnalyzerSettings(context)
        assertEquals("Critical Incident", reloadedVm.uiState.value.geminiAnalyzerSettings.activePresetName)

        reloadedVm.resetGeminiAnalyzerSettings(context)
        val resetState = reloadedVm.uiState.value.geminiAnalyzerSettings
        assertEquals(AnalyzerSettingsPreset.BALANCED_SRE.displayName, resetState.activePresetName)
        assertEquals(GeminiModelOption.GEMINI_4_HYDROGEN, GeminiAiService.getAnalyzerSettings().inferenceParams.primaryModel)
        assertEquals(GeminiSafetyThreshold.ONLY_HIGH, resetState.safetyFilters.harassment)
        assertEquals(GeminiSafetyThreshold.ONLY_HIGH, resetState.safetyFilters.hateSpeech)
        assertEquals(25, resetState.inferenceParams.timeoutSeconds)
    }

    @Test
    fun analyzerSettingsScreen_interactsAcrossAllSections() {
        var currentSettings by mutableStateOf(GeminiAnalyzerSettingsState())
        var selectedPreset: AnalyzerSettingsPreset? = null
        var saved = false
        var reset = false
        var navigatedBack = false

        val sampleScenario = PromptTestScenario(
            id = "sc_test",
            name = "Latency Spike Probe",
            description = "Simulates edge P99 burst",
            sampleMetricsSummary = "P99=420ms, CPU=88%",
            simulatedAnomaly = "Edge Queue Depth > 500"
        )

        composeTestRule.setContent {
            MyApplicationTheme {
                GeminiAnalyzerSettingsScreen(
                    settings = currentSettings,
                    testScenarios = listOf(sampleScenario),
                    selectedScenario = sampleScenario,
                    isTestingProbe = false,
                    lastEvaluation = null,
                    onUpdateSettings = { currentSettings = it },
                    onSelectPreset = {
                        selectedPreset = it
                        currentSettings = currentSettings.copy(
                            weights = it.weights,
                            safetyFilters = it.safetyFilters,
                            inferenceParams = it.inferenceParams,
                            activePresetName = it.displayName
                        )
                    },
                    onResetPromptText = {},
                    onSelectScenario = {},
                    onRunProbe = {},
                    onResetDefaults = { reset = true },
                    onSaveAndApply = { saved = true },
                    onNavigateBack = { navigatedBack = true }
                )
            }
        }

        composeTestRule.onNodeWithTag("gemini_analyzer_settings_screen").assertIsDisplayed()
        composeTestRule.onNodeWithTag("preset_chip_critical_incident").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertEquals(AnalyzerSettingsPreset.CRITICAL_INCIDENT, selectedPreset)

        composeTestRule.onNodeWithTag("analyzer_settings_list").performScrollToKey("safety_filters")
        composeTestRule.onNodeWithTag("chip_safety_harassment_low_and_above").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertEquals(GeminiSafetyThreshold.LOW_AND_ABOVE, currentSettings.safetyFilters.harassment)

        composeTestRule.onNodeWithTag("switch_redact_pii").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertFalse(currentSettings.safetyFilters.redactPiiAndSessionIds)

        composeTestRule.onNodeWithTag("analyzer_settings_list").performScrollToKey("inference_params")
        composeTestRule.onNodeWithTag("chip_model_gemini_3_5_flash_lite").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertEquals(GeminiModelOption.GEMINI_3_5_FLASH_LITE, currentSettings.inferenceParams.primaryModel)

        composeTestRule.onNodeWithTag("switch_stream_responses").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertFalse(currentSettings.inferenceParams.streamResponses)

        composeTestRule.onNodeWithTag("analyzer_settings_list").performScrollToKey("live_probe")
        composeTestRule.onNodeWithTag("btn_run_analyzer_probe").performScrollTo().assertIsDisplayed()

        composeTestRule.onNodeWithTag("btn_analyzer_reset_defaults").performClick()
        assertTrue(reset)

        composeTestRule.onNodeWithTag("btn_analyzer_save_apply").performClick()
        assertTrue(saved)

        composeTestRule.onNodeWithTag("btn_analyzer_settings_back").performClick()
        assertTrue(navigatedBack)
    }
}

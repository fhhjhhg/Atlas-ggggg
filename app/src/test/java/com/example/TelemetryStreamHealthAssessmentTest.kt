package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.ai.GeminiAiService
import com.example.data.TelemetryHealthRating
import com.example.data.TelemetryPersonaOption
import com.example.data.TelemetryStreamHealthAssessment
import com.example.ui.NexusDashboardViewModel
import com.example.ui.components.TelemetryHealthAssessmentCard
import com.example.ui.theme.MyApplicationTheme
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class TelemetryStreamHealthAssessmentTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun telemetryHealthRating_scoreRangesAreDeterministic() {
        assertEquals(TelemetryHealthRating.OPTIMAL, TelemetryHealthRating.fromScore(95))
        assertEquals(TelemetryHealthRating.OPTIMAL, TelemetryHealthRating.fromScore(85))
        assertEquals(TelemetryHealthRating.DEGRADED, TelemetryHealthRating.fromScore(84))
        assertEquals(TelemetryHealthRating.DEGRADED, TelemetryHealthRating.fromScore(60))
        assertEquals(TelemetryHealthRating.CRITICAL, TelemetryHealthRating.fromScore(59))
        assertEquals(TelemetryHealthRating.CRITICAL, TelemetryHealthRating.fromScore(0))
    }

    @Test
    fun telemetryPersonaOption_includesPhilosophicalAndExecutiveTwins() {
        val personas = TelemetryPersonaOption.values()
        assertTrue(personas.contains(TelemetryPersonaOption.EXECUTIVE_SRE))
        assertTrue(personas.contains(TelemetryPersonaOption.ANALYTIC_AUDITOR))
        assertTrue(personas.contains(TelemetryPersonaOption.EMBODIED_SYSTEMS))

        // Grounding checks from PhilPeople / Bourget brief
        assertTrue(TelemetryPersonaOption.ANALYTIC_AUDITOR.roleDescription.contains("epistemic", ignoreCase = true) ||
                TelemetryPersonaOption.ANALYTIC_AUDITOR.displayName.contains("Auditor"))
        assertTrue(TelemetryPersonaOption.EMBODIED_SYSTEMS.roleDescription.contains("cyber-physical", ignoreCase = true) ||
                TelemetryPersonaOption.EMBODIED_SYSTEMS.displayName.contains("Embodied"))
    }

    @Test
    fun geminiAiService_parseTelemetryAssessmentOutput_parsesStructuredFormat() {
        val sampleLlmOutput = """
            HEADLINE: Multi-Node Telemetry Fabric Operating at Peak Resilience
            RATING: OPTIMAL
            SCORE: 96
            NARRATIVE: Across all monitored nodes, packet delivery exceeds 99.4% with zero WAL drift.
            THROUGHPUT: 480 ev/s (nominal)
            LATENCY: 12 ms median
            SIGNAL: 99.1% coherence
            ANOMALIES:
            - Zero anomalous drops detected
            FINDINGS:
            - Cryptographic Ed25519 signatures verified on all task telemetry chunks
            - NDIR CO2 and acoustic vibration levels are within circadian thresholds
            ACTIONS:
            - Maintain continuous active telemetry polling
            - Retain 90-day WAL checkpoint compaction cycle
            COMPOUNDING_IMPACT: CS_t compounding velocity sustained at +4.8% with zero operational drag.
        """.trimIndent()

        val assessment = GeminiAiService.parseTelemetryAssessmentOutput(
            rawText = sampleLlmOutput,
            persona = TelemetryPersonaOption.EXECUTIVE_SRE,
            eventsCount = 42,
            devicesCount = 4
        )

        assertEquals("Multi-Node Telemetry Fabric Operating at Peak Resilience", assessment.headlineSummary)
        assertEquals(TelemetryHealthRating.OPTIMAL, assessment.healthRating)
        assertEquals(96, assessment.healthScore)
        assertEquals("480 ev/s (nominal)", assessment.throughputAssessment)
        assertEquals("12 ms median", assessment.latencyAssessment)
        assertEquals("99.1% coherence", assessment.signalIntegrityAssessment)
        assertEquals(TelemetryPersonaOption.EXECUTIVE_SRE, assessment.persona)
        assertEquals(42, assessment.analyzedEventCount)
        assertEquals(4, assessment.connectedDeviceCount)
        assertEquals(2, assessment.keyFindings.size)
        assertEquals(2, assessment.recommendedActions.size)
        assertTrue(assessment.compoundingScoreImpact.contains("compounding velocity"))
    }

    @Test
    fun geminiAiService_parseTelemetryAssessmentOutput_handlesDegradedAndAnomalies() {
        val degradedOutput = """
            HEADLINE: Intermittent Buffer Pressure on Secondary Mesh Node
            RATING: DEGRADED
            SCORE: 68
            NARRATIVE: Minor backpressure observed during peak burst window.
            THROUGHPUT: 180 ev/s (throttled)
            LATENCY: 85 ms peak
            SIGNAL: 87.5% coherence
            ANOMALIES:
            - Warning: Node ESP32-02 reported packet latency spike of 120ms
            - Buffer queue reached 82% capacity at timestamp 14:02:11
            FINDINGS:
            - Primary broker processed all priority commands safely
            ACTIONS:
            - Flush stale cache and increase sliding window size
            COMPOUNDING_IMPACT: Potential -1.2% drag on downstream sync if unaddressed.
        """.trimIndent()

        val assessment = GeminiAiService.parseTelemetryAssessmentOutput(
            rawText = degradedOutput,
            persona = TelemetryPersonaOption.ANALYTIC_AUDITOR,
            eventsCount = 28,
            devicesCount = 3
        )

        assertEquals(TelemetryHealthRating.DEGRADED, assessment.healthRating)
        assertEquals(68, assessment.healthScore)
        assertEquals(TelemetryPersonaOption.ANALYTIC_AUDITOR, assessment.persona)
        assertEquals(2, assessment.detectedAnomalies.size)
        assertTrue(assessment.detectedAnomalies[0].contains("latency spike"))
        assertEquals(1, assessment.keyFindings.size)
        assertEquals(1, assessment.recommendedActions.size)
    }

    @Test
    fun geminiAiService_parseTelemetryAssessmentOutput_fallbackForUnstructuredText() {
        val unstructured = "Critical alert: multiple packets lost and socket connection timed out across cluster."

        val assessment = GeminiAiService.parseTelemetryAssessmentOutput(
            rawText = unstructured,
            persona = TelemetryPersonaOption.EMBODIED_SYSTEMS,
            eventsCount = 10,
            devicesCount = 2
        )

        assertEquals(TelemetryPersonaOption.EMBODIED_SYSTEMS, assessment.persona)
        assertNotNull(assessment.detailedNarrative)
        assertTrue(assessment.keyFindings.isNotEmpty())
    }

    @Test
    fun viewModel_telemetryAssessmentState_initialAndControls() = runTest {
        val viewModel = NexusDashboardViewModel()

        val initialState = viewModel.uiState.value
        assertNotNull(initialState.latestTelemetryHealthAssessment)
        assertEquals(TelemetryPersonaOption.EXECUTIVE_SRE, initialState.selectedTelemetryAssessmentPersona)
        assertFalse(initialState.isAnalyzingTelemetryStream)
        assertTrue(initialState.isAutoTelemetryAssessmentEnabled)

        // Switch Persona
        viewModel.selectTelemetryAssessmentPersona(TelemetryPersonaOption.ANALYTIC_AUDITOR)
        assertEquals(
            TelemetryPersonaOption.ANALYTIC_AUDITOR,
            viewModel.uiState.value.selectedTelemetryAssessmentPersona
        )

        // Toggle Auto-Assessment
        viewModel.toggleAutoTelemetryAssessment()
        assertFalse(viewModel.uiState.value.isAutoTelemetryAssessmentEnabled)

        viewModel.toggleAutoTelemetryAssessment()
        assertTrue(viewModel.uiState.value.isAutoTelemetryAssessmentEnabled)

        // Toggle Card Expansion
        val initialExpanded = viewModel.uiState.value.isTelemetryHealthCardExpanded
        viewModel.toggleTelemetryHealthCardExpanded()
        assertEquals(!initialExpanded, viewModel.uiState.value.isTelemetryHealthCardExpanded)

        // Error Dismissal
        viewModel.dismissTelemetryAssessmentError()
        assertEquals(null, viewModel.uiState.value.telemetryAssessmentError)
    }

    @Test
    fun telemetryHealthAssessmentCard_rendersScoreAndControls() {
        val assessment = TelemetryStreamHealthAssessment(
            headlineSummary = "Mesh Stream Nominal",
            healthRating = TelemetryHealthRating.OPTIMAL,
            healthScore = 95,
            detailedNarrative = "All channels clear and verified.",
            throughputAssessment = "512 ev/s",
            latencyAssessment = "8 ms",
            signalIntegrityAssessment = "99.8%",
            detectedAnomalies = listOf("Zero anomalies detected"),
            keyFindings = listOf("Zero packet loss", "Ed25519 pass"),
            recommendedActions = listOf("Maintain baseline"),
            compoundingScoreImpact = "CFM multiplier at 1.42x",
            persona = TelemetryPersonaOption.EXECUTIVE_SRE
        )

        var ranAssessment = false
        var selectedPersona: TelemetryPersonaOption? = null
        var toggledAuto = false
        var toggledExpanded = false

        composeTestRule.setContent {
            MyApplicationTheme {
                TelemetryHealthAssessmentCard(
                    assessment = assessment,
                    isAnalyzing = false,
                    errorMessage = null,
                    selectedPersona = TelemetryPersonaOption.EXECUTIVE_SRE,
                    isAutoAssessmentEnabled = true,
                    isExpanded = true,
                    onRunAssessment = { ranAssessment = true },
                    onSelectPersona = { selectedPersona = it },
                    onToggleAutoAssessment = { toggledAuto = true },
                    onToggleExpanded = { toggledExpanded = true },
                    onDismissError = {}
                )
            }
        }

        // Verify elements displayed
        composeTestRule.onNodeWithTag("telemetry_health_assessment_card").assertExists()
        composeTestRule.onNodeWithTag("telemetry_health_score_badge").assertExists()
        composeTestRule.onNodeWithText("Mesh Stream Nominal").assertExists()
        composeTestRule.onNodeWithText("512 ev/s").assertExists()

        // Click Re-Assess
        composeTestRule.onNodeWithTag("btn_run_telemetry_assessment").performClick()
        assertTrue(ranAssessment)

        // Click Persona chip
        composeTestRule.onNodeWithTag("chip_persona_${TelemetryPersonaOption.ANALYTIC_AUDITOR.id}").performClick()
        assertEquals(TelemetryPersonaOption.ANALYTIC_AUDITOR, selectedPersona)

        // Click Auto-Assess toggle
        composeTestRule.onNodeWithTag("btn_toggle_auto_assessment").performClick()
        assertTrue(toggledAuto)

        // Click Expand/Collapse toggle
        composeTestRule.onNodeWithTag("btn_toggle_expand_assessment").performClick()
        assertTrue(toggledExpanded)
    }
}

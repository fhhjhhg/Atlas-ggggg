package com.example

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import com.example.data.CorpusSortMode
import com.example.data.ResearchCorpusSynthesisCatalog
import com.example.ui.components.ResearchCorpusSynthesisPanel
import com.example.ui.theme.MyApplicationTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ResearchCorpusSynthesisTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun evaluate1000Dxi_computesCompoundingArenaScoreAndCorridorRevenue() {
        val highLeverage = ResearchCorpusSynthesisCatalog.evaluate1000Dxi(
            activeProfiles = 1000,
            structuredContextPct = 95.0,
            frictionPct = 8.0,
            setupCostUsd = 300.0,
            hourlyValueUsd = 65.0,
            prestoPinsTarget = 250
        )
        assertTrue(highLeverage.dxiMultiplierX > 500.0)
        assertTrue(highLeverage.arenaScore >= 8.5)
        assertTrue(highLeverage.gateVerdict.contains("LOCK DEFAULTS"))
        assertEquals(7500.0, highLeverage.corridorRevenueUsd, 0.01)
        assertTrue(highLeverage.paybackWeeks < 1.0)

        val lowContextHalt = ResearchCorpusSynthesisCatalog.evaluate1000Dxi(
            activeProfiles = 10,
            structuredContextPct = 15.0,
            frictionPct = 85.0
        )
        assertTrue(lowContextHalt.arenaScore < 6.5)
        assertTrue(lowContextHalt.gateVerdict.contains("HALT & SIMPLIFY"))
    }

    @Test
    fun rankFilterAndSynergize_operatesAcrossTemplatesAndAttachedCorpus() {
        val all = ResearchCorpusSynthesisCatalog.rankAndFilterBlueprints("", CorpusSortMode.ROI_MULTIPLIER)
        assertTrue(all.size >= 6)
        assertTrue(all.first().roiMultiplierX >= all.last().roiMultiplierX)

        val timeSorted = ResearchCorpusSynthesisCatalog.rankAndFilterBlueprints("", CorpusSortMode.TIME_SAVED)
        assertTrue(timeSorted.first().weeklyHoursSaved >= timeSorted.last().weeklyHoursSaved)

        val notebookFilter = ResearchCorpusSynthesisCatalog.rankAndFilterBlueprints("NotebookLM", CorpusSortMode.ARENA_SCORE)
        assertTrue(notebookFilter.any { it.sku.contains("NLM") })

        val synergy = ResearchCorpusSynthesisCatalog.synergizeSelection(
            all,
            setOf("bp_sase_1000dxi_master", "bp_notebooklm_icml_editor")
        )
        assertEquals(2, synergy.selectedCount)
        assertTrue(synergy.totalWeeklyHoursSaved > 30.0)
        assertTrue(synergy.synthesizedPrompt.contains("EVO-SASE-1000DXI-01"))
        assertTrue(synergy.synthesizedPrompt.contains("EVO-NLM-ICML2026-02"))

        val papers = ResearchCorpusSynthesisCatalog.getResearchPaperBenchmarks()
        assertTrue(papers.any { it.citationTag.contains("2610.00905") })
        assertTrue(papers.any { it.citationTag.contains("2609.23980") })
        assertTrue(papers.any { it.citationTag.contains("2605.25246") })
        assertTrue(papers.any { it.citationTag.contains("2606.12231") })
    }

    @Test
    fun researchCorpusSynthesisPanel_rendersTabsActionsAndFiltersCleanly() {
        var queuedTitle: String? = null
        var appliedPrompt: String? = null

        composeTestRule.setContent {
            MyApplicationTheme {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    ResearchCorpusSynthesisPanel(
                        onQueueTask = { title, _, _, _, _, _, _, _, _, _ ->
                            queuedTitle = title
                        },
                        onApplySystemPrompt = { prompt ->
                            appliedPrompt = prompt
                        }
                    )
                }
            }
        }

        // Default tab: 1000DXI & ROI calculator
        composeTestRule.onNodeWithTag("dxi_calculator_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("btn_queue_1000dxi_stack").performScrollTo().performClick()
        assertTrue(queuedTitle?.contains("1000DXI") == true)

        composeTestRule.onNodeWithTag("btn_apply_1000dxi_prompt").performScrollTo().performClick()
        assertTrue(appliedPrompt?.contains("1000DXI PROFILE MATRIX") == true)

        // Switch to Templates & Prompts tab (scroll tab bar back into vertical viewport first)
        composeTestRule.onNodeWithTag("corpus_tab_bar").performScrollTo()
        composeTestRule.onNodeWithTag("corpus_tab_templates_prompts").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("corpus_synergy_summary_card").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("btn_synergize_apply_prompt").performScrollTo().performClick()
        assertTrue(appliedPrompt?.contains("ONE-TAP SYNERGY STACK") == true)

        composeTestRule.onNodeWithTag("input_corpus_search").performScrollTo().performTextInput("Kaggle")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("corpus_blueprint_bp_colab_kaggle_gradio_bio").performScrollTo().assertIsDisplayed()

        // Switch to Bio • VLMs • APKs tab
        composeTestRule.onNodeWithTag("corpus_tab_bar").performScrollTo()
        composeTestRule.onNodeWithTag("corpus_tab_ecosystems_apks").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("ecosystem_node_node_kai_hermes_fdroid").performScrollTo().assertIsDisplayed()

        // Switch to Papers & Glossary tab
        composeTestRule.onNodeWithTag("corpus_tab_bar").performScrollTo()
        composeTestRule.onNodeWithTag("corpus_tab_benchmarks_glossary").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("MOBILECYBENCH: Executable Android Vulnerability Probes").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("glossary_item_nlp_1000dxi").performScrollTo().assertIsDisplayed()

        // Switch to Ingestion Spec & Applets tab
        composeTestRule.onNodeWithTag("corpus_tab_bar").performScrollTo()
        composeTestRule.onNodeWithTag("corpus_tab_multi_platform_ingest").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("multi_platform_ingestion_panel").assertIsDisplayed()
        composeTestRule.onNodeWithTag("btn_apply_universal_ingestion_prompt").performScrollTo().performClick()
        assertTrue(appliedPrompt?.contains("EVO-GODMODE-MULTIPLATFORM-INGESTION-SPEC-20261118-R5") == true)

        // Sub-tab: Timebox & Next 10
        composeTestRule.onNodeWithTag("ingestion_subtab_bar").performScrollTo()
        composeTestRule.onNodeWithTag("ingest_subtab_timebox_next10").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("btn_queue_next10_1").performScrollTo().performClick()
        assertTrue(queuedTitle?.contains("Lock Daily Budget Cap") == true)

        // Sub-tab: 1000x & Y1-Y5
        composeTestRule.onNodeWithTag("ingestion_subtab_bar").performScrollTo()
        composeTestRule.onNodeWithTag("ingest_subtab_scoreboard_forecast").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("forecast_year_5").performScrollTo().assertIsDisplayed()

        // Sub-tab: Applet History
        composeTestRule.onNodeWithTag("ingestion_subtab_bar").performScrollTo()
        composeTestRule.onNodeWithTag("ingest_subtab_applet_history").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("applet_history_item_dashmetric").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("btn_queue_applet_echopaths").performScrollTo().performClick()
        assertTrue(queuedTitle?.contains("EchoPaths") == true)

        // Switch to Tri-LLC & R10 Apex tab
        composeTestRule.onNodeWithTag("corpus_tab_bar").performScrollTo()
        composeTestRule.onNodeWithTag("corpus_tab_tri_llc_r10").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("tri_llc_sovereign_panel").assertIsDisplayed()
        composeTestRule.onNodeWithTag("btn_apply_r10_apex_prompt").performScrollTo().performClick()
        assertTrue(appliedPrompt?.contains("GEMINI 2026 — R10") == true)

        composeTestRule.onNodeWithTag("btn_tier_high").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("credit_amortization_sim_card").performScrollTo().assertIsDisplayed()

        composeTestRule.onNodeWithTag("trillc_subtab_bar").performScrollTo()
        composeTestRule.onNodeWithTag("trillc_subtab_rehab_tiers").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("btn_queue_rehab_t4").performScrollTo().performClick()
        assertTrue(queuedTitle?.contains("Full Shell") == true)

        composeTestRule.onNodeWithTag("trillc_subtab_bar").performScrollTo()
        composeTestRule.onNodeWithTag("trillc_subtab_portfolio_35bed").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("trillc_phase_5").performScrollTo().assertIsDisplayed()

        composeTestRule.onNodeWithTag("trillc_subtab_bar").performScrollTo()
        composeTestRule.onNodeWithTag("trillc_subtab_roles_habitat_stack").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("btn_queue_rh_biophilic_habitat").performScrollTo().performClick()
        assertTrue(queuedTitle?.contains("Biophilic Habitat") == true)
    }

    @Test
    fun multiPlatformIngestionCatalog_verifiesRoutesTimeboxesForecastsAndAppletHistory() {
        val routes = com.example.data.MultiPlatformIngestionCatalog.getPlatformRoutes()
        assertEquals(7, routes.size)
        assertTrue(routes.any { it.platformRuntime.contains("Android Studio") && it.executionScopeModels.contains("PocketHermes") })

        val timeboxes = com.example.data.MultiPlatformIngestionCatalog.getTimeBoxedBlocks()
        assertEquals(6, timeboxes.size)
        assertEquals(listOf(1, 5, 15, 30, 60, 90), timeboxes.map { it.durationMin })

        val weighted = com.example.data.MultiPlatformIngestionCatalog.computeWeightedEcosystemScore(
            roi = 9.5, synergy = 9.4, strategicFit = 9.8, timeSaved = 9.2, reusability = 9.6, ease = 9.0, maintenance = 2.0
        )
        assertTrue(weighted > 9.0)

        val forecasts = com.example.data.MultiPlatformIngestionCatalog.getFiveYearProForma()
        assertEquals(5, forecasts.size)
        assertEquals("$1,109,982", forecasts.last().totalGrossRevenueUsd)

        val phases = com.example.data.MultiPlatformIngestionCatalog.getNvidiaHardwarePhases()
        assertEquals(4, phases.size)

        val next10 = com.example.data.MultiPlatformIngestionCatalog.getNext10Actions()
        assertEquals(10, next10.size)

        val applets = com.example.data.MultiPlatformIngestionCatalog.getAppletAccessHistory()
        assertTrue(applets.any { it.name == "DashMetric" })
        assertTrue(applets.any { it.name == "Robotics Spatial Understanding" })
        assertTrue(applets.any { it.name == "Video to Learning App" })
    }

    @Test
    fun triLlcSovereignCatalog_evaluatesAmortizationRehabAnd35BedPortfolio() {
        val midEval = com.example.data.TriLlcSovereignCatalog.evaluateCreditStackAmortization(
            combinedStackUsd = 125000,
            promoMonths = 18,
            monthlyPoolUsd = 8699
        )
        assertEquals(6944, midEval.monthlyRequiredPayoffUsd)
        assertEquals(1755, midEval.netMonthlySurplusUsd)
        assertTrue(midEval.selfLiquidatesBeforeCliff)

        val rehab = com.example.data.TriLlcSovereignCatalog.getRehabTiers()
        assertEquals(4, rehab.size)
        assertEquals(6750, rehab.last().contingency15PctUsd)

        val portfolio = com.example.data.TriLlcSovereignCatalog.getPortfolioUnderwriting()
        assertEquals(5, portfolio.size)
        assertEquals("$710,000", portfolio.last().purchasePrice)

        val rolesHabitat = com.example.data.TriLlcSovereignCatalog.getRolesHabitatAndEvoStack()
        assertEquals(5, rolesHabitat.size)
        assertTrue(rolesHabitat.any { it.summary.contains("Pyrocystis fusiformis") })
    }
}

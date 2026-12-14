package com.example

import android.content.Context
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
import androidx.test.core.app.ApplicationProvider
import com.example.data.KpiDomainCategory
import com.example.data.OpenInferenceSpanKind
import com.example.data.WidgetType
import com.example.ui.NexusDashboardViewModel
import com.example.ui.components.CoachMarkTourOverlay
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.widgets.KpiGridDashboardWidget
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class GodmodeSynergyAndOnboardingTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `first launch onboarding auto triggers coach mark tour and persists completion`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = context.getSharedPreferences("nexus_onboarding_prefs", Context.MODE_PRIVATE)
        prefs.edit().clear().commit()

        val vm = NexusDashboardViewModel()
        vm.stopTimersForTesting()

        assertFalse(vm.uiState.value.isCoachMarkTourActive)
        vm.checkFirstLaunchOnboarding(context)
        assertTrue(vm.uiState.value.isCoachMarkTourActive)
        assertEquals(0, vm.uiState.value.coachTourStep)

        // Advance through steps: 0 (Widget Dragging) -> 1 (Folder Creation) -> 2 (Voice Commands)
        vm.nextCoachTourStep()
        assertEquals(1, vm.uiState.value.coachTourStep)
        vm.nextCoachTourStep()
        assertEquals(2, vm.uiState.value.coachTourStep)

        // Execute sample voice command during tour
        vm.executeTourVoiceCommand("Refresh telemetry", context)
        assertTrue(vm.uiState.value.coachMarkSimulationMessage?.contains("Refresh telemetry") == true)

        // Finish and persist flag
        vm.dismissCoachMarkTour(context, markCompleted = true)
        assertFalse(vm.uiState.value.isCoachMarkTourActive)
        assertTrue(prefs.getBoolean("has_completed_interactive_coach_tour_v2", false))

        // Subsequent launch should NOT auto-trigger tour
        val vm2 = NexusDashboardViewModel()
        vm2.stopTimersForTesting()
        vm2.checkFirstLaunchOnboarding(context)
        assertFalse(vm2.uiState.value.isCoachMarkTourActive)
    }

    @Test
    fun `folder creation and widget drag reordering update state cleanly`() {
        val vm = NexusDashboardViewModel()
        vm.stopTimersForTesting()

        val initialFirstId = vm.uiState.value.widgets.sortedBy { it.order }.first().id
        val initialSecondId = vm.uiState.value.widgets.sortedBy { it.order }[1].id

        vm.moveWidgetByIndex(0, 1)
        val reordered = vm.uiState.value.widgets.sortedBy { it.order }
        assertEquals(initialSecondId, reordered[0].id)
        assertEquals(initialFirstId, reordered[1].id)

        val initialFoldersCount = vm.uiState.value.folders.size
        vm.createFolder(
            name = "Bio & Twin Lab",
            colorHex = "#00FFA3",
            initialWidgetIds = listOf("widget_kpi_grid", "widget_godmode_synergy"),
            category = "EVO_BIO",
            tags = listOf("bio", "twin"),
            budgetCostUsd = 30.0,
            externalUrl = "https://evobioatlas.com"
        )
        assertEquals(initialFoldersCount + 1, vm.uiState.value.folders.size)
        val created = vm.uiState.value.folders.last()
        assertEquals("Bio & Twin Lab", created.name)
        assertEquals(created.id, vm.uiState.value.selectedFolderId)
        assertEquals(2, created.widgetIds.size)

        vm.deleteFolder(created.id)
        assertEquals(initialFoldersCount, vm.uiState.value.folders.size)
        assertEquals(null, vm.uiState.value.selectedFolderId)
    }

    @Test
    fun `kpi summary grid supports rearranging and adding cards with metadata`() {
        val vm = NexusDashboardViewModel()
        vm.stopTimersForTesting()

        val firstKpi = vm.uiState.value.kpiCards[0]
        val secondKpi = vm.uiState.value.kpiCards[1]

        vm.swapKpiCards(firstKpi.id, secondKpi.id)
        assertEquals(secondKpi.id, vm.uiState.value.kpiCards[0].id)
        assertEquals(firstKpi.id, vm.uiState.value.kpiCards[1].id)

        val initialCount = vm.uiState.value.kpiCards.size
        vm.addKpiCard(
            title = "SkinCast Forecast Lift",
            value = 94.8,
            unit = "%",
            trendPercentage = 18.4,
            category = KpiDomainCategory.DIGITAL_TWIN,
            tags = listOf("skincast", "multimodal", "roi"),
            colorHex = "#00F0FF",
            costUsd = 1.33,
            roiMultiplier = "3.4x Lift",
            url = "https://arxiv.org/abs/2611.15023"
        )
        assertEquals(initialCount + 1, vm.uiState.value.kpiCards.size)
        val added = vm.uiState.value.kpiCards.first()
        assertEquals("SkinCast Forecast Lift", added.title)
        assertEquals("https://arxiv.org/abs/2611.15023", added.url)
    }

    @Test
    fun `godmode openinference spans budget killswitch and synergy tasks work end to end`() {
        val vm = NexusDashboardViewModel()
        vm.stopTimersForTesting()

        // Verify grounded widgets are registered
        assertTrue(vm.uiState.value.widgets.any { it.widgetType == WidgetType.KPI_GRID_DASHBOARD })
        assertTrue(vm.uiState.value.widgets.any { it.widgetType == WidgetType.GODMODE_SYNERGY_ATLAS })
        assertNotNull(vm.uiState.value.godmodeModuleSkus.find { it.appId == "com.yourcompany.dashmetric" })

        // Emit OpenInference span and check budget tracking
        val initialSpans = vm.uiState.value.openInferenceSpans.size
        val initialSpend = vm.uiState.value.dailyCloudSpendUsd
        vm.emitOpenInferenceSpan(OpenInferenceSpanKind.TOOL, "hermes-fastmcp", "gemini-3.8-flash", 0.25)
        assertEquals(initialSpans + 1, vm.uiState.value.openInferenceSpans.size)
        assertEquals(initialSpend + 0.25, vm.uiState.value.dailyCloudSpendUsd, 0.001)

        // Toggle Kill Switch
        vm.toggleKillSwitch(true)
        assertTrue(vm.uiState.value.isKillSwitchEngaged)

        // Add & Toggle Synergy Task
        val initialTasks = vm.uiState.value.synergyTasks.size
        vm.addSynergyTask(
            title = "Sync Zenodo DOI Snapshot",
            description = "Verify E_rel <= 1% learning object gate and publish to Zenodo",
            cadenceMinutes = 30,
            grossErStage = "Response Modulation",
            category = "Evo Bio",
            tags = listOf("zenodo", "binder"),
            colorHex = "#BD00FF",
            estimatedCostUsd = 0.0,
            roiImpactLabel = "DOI Verified",
            url = "https://zenodo.org"
        )
        assertEquals(initialTasks + 1, vm.uiState.value.synergyTasks.size)
        val newTask = vm.uiState.value.synergyTasks.first()
        assertFalse(newTask.isCompleted)
        vm.toggleSynergyTask(newTask.id)
        assertTrue(vm.uiState.value.synergyTasks.first().isCompleted)
    }

    @Test
    fun `compose kpi lazy vertical grid and coach mark overlay render cleanly`() {
        val vm = NexusDashboardViewModel()
        vm.stopTimersForTesting()
        vm.startCoachMarkTour()

        composeTestRule.setContent {
            MyApplicationTheme {
                KpiGridDashboardWidget(
                    state = vm.uiState.value,
                    onSelectCategory = { vm.selectKpiCategory(it) },
                    onMoveKpi = { id, delta -> vm.moveKpiCard(id, delta) },
                    onSwapKpis = { src, tgt -> vm.swapKpiCards(src, tgt) },
                    onOpenAddKpi = { vm.openAddKpiDialog() }
                )
                CoachMarkTourOverlay(
                    isVisible = true,
                    currentStep = 0,
                    widgetDragBounds = null,
                    folderButtonBounds = null,
                    voiceButtonBounds = null,
                    simulationMessage = null,
                    onNext = { vm.nextCoachTourStep() },
                    onPrevious = { vm.previousCoachTourStep() },
                    onSkip = {},
                    onFinish = {},
                    onTryWidgetSwap = {},
                    onTryOpenCreateFolder = {},
                    onExecuteVoiceCommand = {}
                )
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("kpi_lazy_vertical_grid").assertIsDisplayed()
        composeTestRule.onNodeWithTag("coach_mark_tour_overlay").assertIsDisplayed()
        composeTestRule.onNodeWithText("Widget Dragging & Grid Layout").assertIsDisplayed()
        composeTestRule.onNodeWithTag("coach_mark_next_button").performClick()
        assertEquals(1, vm.uiState.value.coachTourStep)
    }

    @Test
    fun `superprompter synergy matrix ranks protocols and generates 5 section prompt`() {
        val vm = NexusDashboardViewModel()
        vm.stopTimersForTesting()

        val matrix = vm.uiState.value.synergyForceMatrix
        assertTrue(matrix.size >= 7)
        assertTrue(matrix.any { "A2A" in it.protocolsAndFormats && "n8n" in it.protocolsAndFormats })
        assertTrue(matrix.any { it.url == "https://github.com/fhhjhhg/GPTs" })

        vm.selectSynergyCategory(com.example.data.SynergyMatrixCategory.EVO_BIO_LAB)
        assertEquals(com.example.data.SynergyMatrixCategory.EVO_BIO_LAB, vm.uiState.value.selectedSynergyCategory)

        vm.selectSynergySortMode(com.example.data.SynergySortMode.FORCE_MULTIPLIER)
        assertEquals(com.example.data.SynergySortMode.FORCE_MULTIPLIER, vm.uiState.value.synergySortMode)

        vm.updateSuperPrompterRole("Lead Bio-Agentic Strategist")
        vm.updateSuperPrompterGoal("Synthesize Evo Bio and A2A force multipliers")
        vm.buildSuperPrompterBlueprint()

        val prompt = vm.uiState.value.generatedSuperPrompt
        assertTrue(prompt.contains("Lead Bio-Agentic Strategist"))
        assertTrue(prompt.contains("1. Clearly Defined Input"))
        assertTrue(prompt.contains("2. Descriptive Context"))
        assertTrue(prompt.contains("3. Rules to Accomplish the Task"))
        assertTrue(prompt.contains("4. Step-by-Step Procedure"))
        assertTrue(prompt.contains("5. Examples"))

        vm.applySuperPromptAsSystemPrompt(prompt)
        assertEquals(prompt, vm.uiState.value.customGeminiSystemPrompt)
    }

    @Test
    fun `operational profiles plugins workflows and calendar integrate end to end`() {
        val vm = NexusDashboardViewModel()
        vm.stopTimersForTesting()

        val profiles = vm.uiState.value.operationalProfiles
        assertTrue(profiles.any { it.url == "https://hol.org/plugins" })
        assertTrue(profiles.any { it.url == "https://github.com/santifer/awesome-ai-plugins" })
        assertTrue(profiles.any { it.url == "https://santifer.io/self-healing-chatbot#architecture" })
        assertTrue(profiles.any { it.url == "https://github.com/fhhjhhg/cv-santiago" })

        vm.activateOperationalProfile("prof_self_healing_chatbot")
        assertEquals("prof_self_healing_chatbot", vm.uiState.value.activeOperationalProfileId)
        assertEquals(132, vm.uiState.value.heartbeatSoul.currentBpm)
        assertEquals("SELF_HEALING_LOOP", vm.uiState.value.heartbeatSoul.soulState)

        val wfId = vm.uiState.value.operationalWorkflows.first().id
        val wasDone = vm.uiState.value.operationalWorkflows.first().isCompleted
        vm.toggleOperationalWorkflow(wfId)
        assertEquals(!wasDone, vm.uiState.value.operationalWorkflows.first().isCompleted)

        val initialCount = vm.uiState.value.operationalProfiles.size
        vm.addOperationalProfile(
            name = "Custom Evo-Planter RAG Profile",
            roleSummary = "Autonomous MCP + OSF + Diffusers profile",
            category = com.example.data.OperationalProfileCategory.GODMODE_BIO_EDGE,
            algoPipeline = "OpenPlanter -> EvoBio -> Binder",
            roiForecast = "9.5x Forecast",
            url = "https://github.com/fhhjhhg/cv-santiago"
        )
        assertEquals(initialCount + 1, vm.uiState.value.operationalProfiles.size)

        composeTestRule.setContent {
            MyApplicationTheme {
                com.example.ui.components.OperationalProfilesPanel(
                    state = vm.uiState.value,
                    onSelectCategory = { vm.selectOperationalProfileCategory(it) },
                    onActivateProfile = { vm.activateOperationalProfile(it) },
                    onPluginQueryChanged = { vm.filterOperationalPlugins(it) },
                    onToggleWorkflow = { vm.toggleOperationalWorkflow(it) },
                    onAddProfile = { name, summary, cat, algo, roi, url ->
                        vm.addOperationalProfile(name, summary, cat, algo, roi, url)
                    }
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("operational_profiles_panel").assertIsDisplayed()
        composeTestRule.onNodeWithTag("profile_mode_tab_1").performClick()
        composeTestRule.onNodeWithTag("input_plugin_search").assertIsDisplayed()
        composeTestRule.onNodeWithTag("profile_mode_tab_3").performClick()
        composeTestRule.onNodeWithTag("oasf_standards_subpanel").assertIsDisplayed()
    }

    @Test
    fun `oasf skill categories hol hcs14 standards and sf compound engineering integrate end to end`() {
        val vm = NexusDashboardViewModel()
        vm.stopTimersForTesting()

        val profiles = vm.uiState.value.operationalProfiles
        val plugins = vm.uiState.value.operationalPlugins
        val standards = vm.uiState.value.holStandards
        val oasfCats = vm.uiState.value.oasfSkillCategories

        assertTrue(profiles.any { it.url == "https://schema.oasf.outshift.com/skill_categories#" })
        assertTrue(profiles.any { it.url == "https://hol.org/docs/standards/hcs-14/#oasf-skills-integration-100-informative" })
        assertTrue(profiles.any { it.url == "https://hol.org/registry/plugins/gella-sangamesh-gupta%2Fsf-compound-engineering#install" })
        assertTrue(standards.any { it.url == "https://hol.org/docs/standards/" })
        assertTrue(plugins.any { it.id == "plg_sf_compound_engineering" })
        assertTrue(oasfCats.any { it.categorySlug == "retrieval_augmented_generation" })

        val hadAnalytical = "oasf_analytical" in vm.uiState.value.selectedOasfSkillCategoryIds
        vm.toggleOasfSkillCategory("oasf_analytical")
        assertEquals(!hadAnalytical, "oasf_analytical" in vm.uiState.value.selectedOasfSkillCategoryIds)

        val recordJson = com.example.data.OperationalProfilesSeed.buildHcs14OasfRecordJson(
            vm.uiState.value.selectedOasfSkillCategoryIds
        )
        assertTrue(recordJson.contains("HCS-14"))
        assertTrue(recordJson.contains("schema.oasf.outshift.com/skill_categories#"))
        assertTrue(recordJson.contains("analytical_skills/coding_skills/code_optimization"))

        composeTestRule.setContent {
            MyApplicationTheme {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    com.example.ui.components.OasfStandardsSubPanel(
                        state = vm.uiState.value,
                        onToggleOasfSkillCategory = { vm.toggleOasfSkillCategory(it) }
                    )
                }
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("oasf_standards_subpanel").assertIsDisplayed()
        composeTestRule.onNodeWithTag("hcs14_oasf_record_preview").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("sf_compound_engineering_card").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun `standards formulas scoreboards and vibe coding glossary integrate with task queue`() {
        val vm = NexusDashboardViewModel()
        vm.stopTimersForTesting()

        val standards = com.example.data.StandardsScoreboardsCatalog.getStandardsAndRules()
        val scoreboards = com.example.data.StandardsScoreboardsCatalog.getFormulasAndScoreboards()
        val glossary = com.example.data.StandardsScoreboardsCatalog.getGlossaryAndPersonas()
        val projects = com.example.data.StandardsScoreboardsCatalog.getSynergizedProjects()

        assertTrue(standards.any { it.url == "https://modelcontextprotocol.io" })
        assertTrue(standards.any { it.url == "https://a2a-protocol.org" })
        assertTrue(standards.any { it.url == "https://a2ui.org" })
        assertTrue(standards.any { it.url == "https://agents.md" })
        assertTrue(scoreboards.any { "OpenCode" in it.stackComponents && "OpenHands" in it.stackComponents })
        assertTrue(glossary.any { it.term.contains("Vibe Coding") })
        assertTrue(projects.isNotEmpty())

        val initialTaskCount = vm.uiState.value.synergyTasks.size

        composeTestRule.setContent {
            MyApplicationTheme {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    com.example.ui.components.StandardsScoreboardsPanel(
                        onQueueProjectTask = { title, desc, cadence, stage, cat, tags, color, cost, roi, url ->
                            vm.addSynergyTask(title, desc, cadence, stage, cat, tags, color, cost, roi, url)
                        }
                    )
                }
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("standards_scoreboards_panel").assertIsDisplayed()
        composeTestRule.onNodeWithTag("kb_section_formulas_scoreboard").performClick()
        composeTestRule.onNodeWithTag("scoreboard_card_sb_r2a_velocity").assertIsDisplayed()
        composeTestRule.onNodeWithTag("kb_section_glossary_personas").performClick()
        composeTestRule.onNodeWithTag("input_glossary_search").assertIsDisplayed()
        composeTestRule.onNodeWithTag("kb_section_projects_synergy").performClick()
        composeTestRule.onNodeWithTag("btn_queue_project_proj_openhands_opencode_crew").performScrollTo().performClick()

        assertEquals(initialTaskCount + 1, vm.uiState.value.synergyTasks.size)
    }

    @Test
    fun `platform arbitrage tokenomics vlms diffusers dspy textgrad arize integrate cleanly`() {
        val vm = NexusDashboardViewModel()
        vm.stopTimersForTesting()

        val calc = com.example.data.ArbitrageTokenomicsCatalog.computeArbitrageSummary(
            localZfsTb = 50,
            onlineCloudTb = 50,
            cloudProvider = com.example.data.StorageCloudOption.BACKBLAZE_B2,
            baselineCloudApiUsdPerDay = 24.0,
            edgeOffloadFraction = 0.80
        )
        assertEquals(347.50, calc.monthlyCloudStorageUsd, 0.01)
        assertEquals(4.80, calc.dailyApiSpendWithOffloadUsd, 0.01)
        assertTrue(calc.netMonthlyArbitrageSavingsUsd > 1000.0)
        assertTrue(calc.compoundingForceMultiplier > 8.0)

        val opps = com.example.data.ArbitrageTokenomicsCatalog.getRankedArbitrageOpportunities()
        val pipelines = com.example.data.ArbitrageTokenomicsCatalog.getMultimodalPipelines()
        val opts = com.example.data.ArbitrageTokenomicsCatalog.getPromptOptimizers()
        val sprint = com.example.data.ArbitrageTokenomicsCatalog.getSevenDaySprintBlueprint()

        assertTrue(opps.any { it.referenceUrl == "https://share.gemini.google/Ty0PdKPDCiHN" })
        assertTrue(pipelines.any { it.referenceUrl == "https://github.com/QwenLM/Qwen2.5-VL" })
        assertTrue(pipelines.any { it.referenceUrl == "https://github.com/huggingface/diffusers" })
        assertTrue(pipelines.any { it.referenceUrl == "https://github.com/ArcInstitute/evo2" })
        assertTrue(opts.any { it.url == "https://github.com/stanfordnlp/dspy" })
        assertTrue(opts.any { it.url == "https://github.com/zou-group/textgrad" })
        assertTrue(opts.any { it.url == "https://github.com/Arize-ai/phoenix" })
        assertEquals(7, sprint.size)

        val initialTasks = vm.uiState.value.synergyTasks.size

        composeTestRule.setContent {
            MyApplicationTheme {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    com.example.ui.components.ArbitrageTokenomicsPanel(
                        onQueueTask = { title, desc, cadence, stage, cat, tags, color, cost, roi, url ->
                            vm.addSynergyTask(title, desc, cadence, stage, cat, tags, color, cost, roi, url)
                        }
                    )
                }
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("arbitrage_tokenomics_panel").assertIsDisplayed()
        composeTestRule.onNodeWithTag("arbitrage_calculator_card").assertIsDisplayed()

        composeTestRule.onNodeWithTag("arb_tab_vlms_diffusers_bio").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("mm_pipeline_mm_vlm_roof").performScrollTo().assertIsDisplayed()

        composeTestRule.onNodeWithTag("arb_tab_dspy_textgrad_arize").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("opt_card_opt_dspy").performScrollTo().assertIsDisplayed()

        composeTestRule.onNodeWithTag("arb_tab_sprint_and_resources").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("btn_open_shared_gemini_brief").performScrollTo().assertIsDisplayed()

        composeTestRule.onNodeWithTag("arb_tab_arbitrage_tokenomics").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("btn_queue_arb_arb_compute_tokenomics").performScrollTo().performClick()
        assertEquals(initialTasks + 1, vm.uiState.value.synergyTasks.size)
    }

    @Test
    fun `agentic awesome skills bundles and reverse engineer anything integrate end to end`() {
        val vm = NexusDashboardViewModel()
        vm.stopTimersForTesting()

        val expectedUrl =
            "https://github.com/sickn33/agentic-awesome-skills/blob/560b762c309d6b96315855d7968727d3bca7df20/docs/users/bundles.md"
        assertEquals(expectedUrl, com.example.data.AgenticBundlesReaCatalog.BUNDLES_DOC_URL)

        val bundles = com.example.data.AgenticBundlesReaCatalog.getCuratedBundles()
        assertTrue(bundles.any { "@reverse-engineer-anything" in it.includedSkills })
        assertTrue(bundles.any { it.bundleName.contains("Security Engineer") })
        assertTrue(bundles.any { it.bundleName.contains("Web Wizard") })
        assertTrue(bundles.any { it.bundleName.contains("OSS Maintainer") })

        val prompt = com.example.data.AgenticBundlesReaCatalog.buildBundleAndReaPrompt(
            bundle = bundles.first(),
            targetKind = com.example.data.ReaTargetKind.NATIVE_FIRMWARE,
            targetArtifact = "libnexus_telemetry.so"
        )
        assertTrue(prompt.contains("Use @reverse-engineer-anything on authorized target: libnexus_telemetry.so"))
        assertTrue(prompt.contains(expectedUrl))

        assertTrue(vm.uiState.value.operationalProfiles.any { it.url == expectedUrl })
        assertTrue(vm.uiState.value.operationalPlugins.any { it.url == expectedUrl })
        assertTrue(vm.uiState.value.operationalWorkflows.any { it.url == expectedUrl })

        val initialTasks = vm.uiState.value.synergyTasks.size

        composeTestRule.setContent {
            MyApplicationTheme {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    com.example.ui.components.OperationalProfilesPanel(
                        state = vm.uiState.value,
                        onSelectCategory = { vm.selectOperationalProfileCategory(it) },
                        onActivateProfile = { vm.activateOperationalProfile(it) },
                        onPluginQueryChanged = { vm.filterOperationalPlugins(it) },
                        onToggleWorkflow = { vm.toggleOperationalWorkflow(it) },
                        onAddProfile = { name, summary, cat, algo, roi, url ->
                            vm.addOperationalProfile(name, summary, cat, algo, roi, url)
                        },
                        onToggleOasfSkillCategory = { vm.toggleOasfSkillCategory(it) },
                        onQueueBundleTask = { title, desc, cadence, stage, cat, tags, color, cost, roi, url ->
                            vm.addSynergyTask(title, desc, cadence, stage, cat, tags, color, cost, roi, url)
                        }
                    )
                }
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("profile_mode_tab_4").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("agentic_bundles_rea_panel").assertIsDisplayed()
        composeTestRule.onNodeWithTag("bundle_card_bundle_security_engineer").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("rea_target_native_firmware").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("rea_phase_2").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("btn_queue_bundle_rea_task").performScrollTo().performClick()
        assertEquals(initialTasks + 1, vm.uiState.value.synergyTasks.size)
    }
}

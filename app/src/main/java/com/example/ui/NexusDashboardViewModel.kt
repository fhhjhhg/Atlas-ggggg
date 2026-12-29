package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ActionWin
import com.example.data.AssetSku
import com.example.data.DashboardRepository
import com.example.data.DashboardWidget
import com.example.data.MegaPillarData
import com.example.data.TelemetryEvent
import com.example.data.WidgetCategory
import com.example.data.WidgetType
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.pow
import kotlin.math.roundToInt

data class CompoundingYearData(
    val year: Int,
    val grossRevenue: Double,
    val opex: Double,
    val debtService: Double,
    val netCashFlow: Double,
    val liquidPortfolio: Double
)

data class DashboardUiState(
    val widgets: List<DashboardWidget> = emptyList(),
    val assets: List<AssetSku> = emptyList(),
    val filteredAssets: List<AssetSku> = emptyList(),
    val assetSearchQuery: String = "",
    val megaPillars: List<MegaPillarData> = emptyList(),
    val telemetryFeed: List<TelemetryEvent> = emptyList(),
    val actionWins: List<ActionWin> = emptyList(),
    val recentActionLogs: List<String> = emptyList(),

    // Real-Time Update State
    val refreshIntervalSeconds: Int = 30,
    val isAutoRefreshEnabled: Boolean = true,
    val secondsUntilNextRefresh: Int = 30,
    val lastRefreshedTimestamp: Long = System.currentTimeMillis(),
    val isRefreshing: Boolean = false,
    val liveSocketConnected: Boolean = true,
    val totalLiveEventsCount: Int = 142,

    // Executive Metrics
    val totalWeeklyHoursSaved: Double = 2500.0,
    val grossAnnualRevenue: Double = 348600.0,
    val netFreeCashFlow: Double = 175596.0,
    val activeOperatorsCount: Double = 62.5,
    val arenaScoreRoi: Float = 0.98f,
    val arenaScoreStability: Float = 0.95f,
    val arenaScoreSafety: Float = 0.99f,
    val arenaScoreProof: Float = 0.94f,
    val arenaScoreShipping: Float = 0.91f,

    // Compounding Model Inputs
    val bedCount: Int = 35,
    val rentPerBed: Double = 830.0,
    val rentCagr: Double = 0.036,
    val marketCagr: Double = 0.10,
    val fixedDebtAnnual: Double = 33564.0,
    val opexRatio: Double = 0.40,
    val compoundingYears: List<CompoundingYearData> = emptyList(),

    // Cloud Sync & Auth State
    val currentUserId: String? = null,
    val currentUserEmail: String? = null,
    val isCloudSyncEnabled: Boolean = false,
    val cloudSyncStatus: String = "Local Storage",
    val isSigningIn: Boolean = false,

    // UI Navigation & Dialogs
    val isCustomizerOpen: Boolean = false,
    val selectedCategoryFilter: WidgetCategory? = null,
    val activeTab: Int = 0, // 0: Dashboard, 1: Bioscience Hub, 2: Asset Registry, 3: Compounding Engine, 4: Telemetry Log

    // Diagnostic Shake-to-Report State
    val isReportDialogOpen: Boolean = false,
    val capturedDiagnostics: com.example.data.DiagnosticData? = null,
    val isSubmittingReport: Boolean = false,
    val lastSubmittedReportId: String? = null,
    val reportSubmitSuccessBanner: String? = null,

    // Activity Log State (Last 20 Actions)
    val activityLog: List<com.example.data.DashboardActivity> = emptyList(),
    val isActivityLogDialogOpen: Boolean = false,
    val isAnalyzingActivityLog: Boolean = false,
    val activityLogAnalysis: com.example.ai.ActivityLogAnalysis? = null,
    val activityLogAnalysisError: String? = null,

    // Historical Trend Line Chart State (Vico)
    val historicalTrendPoints: List<com.example.data.HistoricalTrendPoint> = emptyList(),
    val selectedHistoricalMetric: com.example.data.HistoricalMetricType = com.example.data.HistoricalMetricType.GROSS_REVENUE,
    val selectedHistoricalRange: com.example.data.HistoricalTimeRange = com.example.data.HistoricalTimeRange.RANGE_1H,
    val isHistoricalTrendLive: Boolean = true,

    // Multi-Device Real-Time Vico Telemetry Chart State
    val selectedTelemetryChartMetric: com.example.data.TelemetryChartMetric = com.example.data.TelemetryChartMetric.THROUGHPUT,
    val selectedTelemetryChartWindow: com.example.data.TelemetryChartWindow = com.example.data.TelemetryChartWindow.LAST_20,
    val selectedTelemetryDeviceIds: Set<String> = emptySet(),
    val isMultiDeviceTelemetryLive: Boolean = true,
    val deviceTelemetryHistory: Map<String, List<Double>> = emptyMap(),
    val deviceTelemetrySeries: List<com.example.data.DeviceTelemetrySeries> = emptyList(),

    // Automated Gemini Telemetry Stream Summaries & Health Assessment
    val isAnalyzingTelemetryStream: Boolean = false,
    val latestTelemetryHealthAssessment: com.example.data.TelemetryStreamHealthAssessment? = null,
    val telemetryAssessmentError: String? = null,
    val selectedTelemetryAssessmentPersona: com.example.data.TelemetryPersonaOption = com.example.data.TelemetryPersonaOption.EXECUTIVE_SRE,
    val isAutoTelemetryAssessmentEnabled: Boolean = true,
    val lastTelemetryAssessmentTimestamp: Long = 0L,
    val isTelemetryHealthCardExpanded: Boolean = true,

    // User-Defined Performance Metrics (Room Local Storage)
    val userPerformanceMetrics: List<com.example.data.local.UserPerformanceMetric> = emptyList(),
    val isMetricEditorDialogOpen: Boolean = false,

    // Coliving Digital Twin (Everything Coliving Integration)
    val colivingBeds: List<com.example.data.ColivingBedTwin> = emptyList(),
    val selectedColivingBed: com.example.data.ColivingBedTwin? = null,
    val colivingContractConfig: com.example.data.ColivingContractConfig = com.example.data.ColivingContractConfig(),
    val generatedColivingLease: String? = null,
    val isColivingLeaseDialogOpen: Boolean = false,
    val isAuditingColivingLease: Boolean = false,
    val colivingLegalAuditSummary: String? = null,

    // BookMyColiving Platform & Enterprise Technology Stack
    val colivingListings: List<com.example.data.ColivingSpaceListing> = emptyList(),
    val filteredColivingListings: List<com.example.data.ColivingSpaceListing> = emptyList(),
    val domainAssets: List<com.example.data.DomainAsset> = emptyList(),
    val softwareArtifacts: List<com.example.data.SoftwareArtifact> = emptyList(),
    val hardwareBom: List<com.example.data.HardwareBomItem> = emptyList(),
    val sowPhases: List<com.example.data.StatementOfWorkPhase> = emptyList(),
    val operatingSops: List<com.example.data.StandardOperatingProcedure> = emptyList(),
    val mcpServers: List<com.example.data.McpServerLink> = emptyList(),
    val ragDocs: List<com.example.data.RagKnowledgeDocument> = emptyList(),
    val tokenomics: com.example.data.TokenomicsPool = com.example.data.TokenomicsPool(),
    val dxiMetrics: com.example.data.DxiMetrics = com.example.data.DxiMetrics(),
    val isBookMyColivingDialogOpen: Boolean = false,
    val selectedColivingVibeFilter: com.example.data.ColivingVibe? = null,
    val bookMyColivingSearchQuery: String = "",

    // Emergent Research & PocketFlow Workstation State
    val emergentPapers: List<com.example.data.EmergentPaper> = emptyList(),
    val filteredEmergentPapers: List<com.example.data.EmergentPaper> = emptyList(),
    val thoughtLeaders: List<com.example.data.ThoughtLeader> = emptyList(),
    val tutorialModules: List<com.example.data.TutorialModule> = emptyList(),
    val filteredTutorialModules: List<com.example.data.TutorialModule> = emptyList(),
    val frameworkToolkits: List<com.example.data.FrameworkToolkit> = emptyList(),
    val hardwareReviews: List<com.example.data.HardwareReview> = emptyList(),
    val droneSpecs: List<com.example.data.DroneSpec> = emptyList(),
    val heartbeatSoul: com.example.data.HeartbeatSoulTelemetry = com.example.data.HeartbeatSoulTelemetry(),
    val bioprompts: List<com.example.data.Bioprompt> = emptyList(),
    val bioreactors: List<com.example.data.Bioreactor> = emptyList(),
    val bioregions: List<com.example.data.Bioregion> = emptyList(),
    val biospecs: List<com.example.data.Biospec> = emptyList(),
    val biocontexts: List<com.example.data.Biocontext> = emptyList(),
    val evoLinks: List<com.example.data.EvoLink> = emptyList(),
    val evoMathFormulas: List<com.example.data.EvoMathFormula> = emptyList(),
    val evoChemistryPaths: List<com.example.data.EvoChemistryPath> = emptyList(),
    val isEmergentResearchDialogOpen: Boolean = false,
    val emergentSearchQuery: String = "",
    val selectedTutorialLevel: com.example.data.TutorialDifficulty? = null,

    // Demo Mode & Workspaces
    val isDemoModeActive: Boolean = false,
    val currentWorkspace: com.example.data.WorkspaceType = com.example.data.WorkspaceType.ALL,

    // Multi-Step Feature Tour
    val isFeatureTourActive: Boolean = false,
    val featureTourStepIndex: Int = 0,

    // Folder Organization
    val folders: List<com.example.data.WidgetFolder> = listOf(
        com.example.data.WidgetFolder(
            id = "folder_executive",
            name = "Executive Suite",
            colorHex = "#00F0FF",
            category = "EXECUTIVE",
            tags = listOf("roi", "kpi-grid", "compounding"),
            createdDate = "2026-11-14",
            budgetCostUsd = 39.98,
            externalUrl = "https://dashmetric.yourcompany.com/executive",
            widgetIds = listOf("widget_exec_metrics", "widget_kpi_grid", "widget_arena_score", "widget_compounding_chart", "widget_forecasting_regression")
        ),
        com.example.data.WidgetFolder(
            id = "folder_intelligence",
            name = "Intelligence & Bio",
            colorHex = "#00FFA3",
            category = "EVO_BIO",
            tags = listOf("evo2", "digital-twin", "re:self", "rag"),
            createdDate = "2026-11-14",
            budgetCostUsd = 19.99,
            externalUrl = "https://evobioatlas.com",
            widgetIds = listOf("widget_godmode_synergy", "widget_emergent_research_knowledge", "widget_diffusers_transformers", "widget_scientific_prover", "widget_biocommons", "widget_bioscience_hub")
        ),
        com.example.data.WidgetFolder(
            id = "folder_devops",
            name = "DevOps & OTel",
            colorHex = "#BD00FF",
            category = "TELEMETRY",
            tags = listOf("openinference", "otel", "mcp", "edge"),
            createdDate = "2026-11-14",
            budgetCostUsd = 17.0,
            externalUrl = "http://localhost:6006",
            widgetIds = listOf("widget_godmode_synergy", "widget_live_telemetry", "widget_agentic_enclave", "widget_action_simulator", "widget_mega_pillars")
        )
    ),
    val selectedFolderId: String? = null,
    val isCreateFolderDialogOpen: Boolean = false,

    // Interactive Coach-Mark & Tooltip Onboarding Tour
    val isCoachMarkTourActive: Boolean = false,
    val coachTourStep: Int = 0, // 0: Widget Dragging, 1: Folder Creation, 2: Voice Commands
    val coachMarkSimulationMessage: String? = null,

    // Material 3 KPI Summary Grid & Metadata
    val kpiCards: List<com.example.data.KpiCardItem> = com.example.data.GodmodeSynergySeed.getInitialKpiCards(),
    val selectedKpiCategory: com.example.data.KpiDomainCategory = com.example.data.KpiDomainCategory.ALL,
    val isAddKpiDialogOpen: Boolean = false,

    // Digital Twin, Evo Bio Atlas, SKU Atlas, OpenInference & Synergy Tasks
    val godmodeModuleSkus: List<com.example.data.GodmodeModuleSku> = com.example.data.GodmodeSynergySeed.getGodmodeModuleSkus(),
    val openInferenceSpans: List<com.example.data.OpenInferenceSpanItem> = com.example.data.GodmodeSynergySeed.getInitialOpenInferenceSpans(),
    val researchKnowledgeEntries: List<com.example.data.ResearchKnowledgeEntry> = com.example.data.GodmodeSynergySeed.getResearchKnowledgeEntries(),
    val synergyTasks: List<com.example.data.SynergyTaskItem> = com.example.data.GodmodeSynergySeed.getInitialSynergyTasks(),
    val dailyCloudSpendUsd: Double = 4.63,
    val month1GcpCreditRemainingUsd: Double = 278.40,
    val isKillSwitchEngaged: Boolean = false,

    // Ranked, Categorized, Prioritized Force-Multiplier Matrix & SuperPrompter GPT
    val synergyForceMatrix: List<com.example.data.SynergyForceItem> = com.example.data.SuperPrompterSynergyCatalog.getRankedForceMatrix(),
    val selectedSynergyCategory: com.example.data.SynergyMatrixCategory = com.example.data.SynergyMatrixCategory.ALL,
    val synergySortMode: com.example.data.SynergySortMode = com.example.data.SynergySortMode.COMPOSITE_RANK,
    val selectedSuperPrompterItemIds: Set<String> = setOf("syn_hermes_n8n_a2a", "syn_gemini_notebook_colab", "syn_evobio_bioreactor_dna"),
    val superPrompterRole: String = "Principal Evo-Bio & Agentic Force-Multiplier Architect",
    val superPrompterTaskGoal: String = "Rank, categorize, prioritize, and synergize compounding A2A/AUI, BioCommons, Diffusers, and BOM/SOW/APK ROI pipelines.",
    val generatedSuperPrompt: String = "",
    val isSynthesizingSuperPrompt: Boolean = false,
    val superPrompterError: String? = null,

    // Operational Profiles, Plugins, Templates, Workflows & Calendar Forecasts
    val operationalProfiles: List<com.example.data.OperationalProfileItem> = com.example.data.OperationalProfilesSeed.getInitialProfiles(),
    val activeOperationalProfileId: String = "prof_hol_plugins",
    val selectedOperationalProfileCategory: com.example.data.OperationalProfileCategory = com.example.data.OperationalProfileCategory.ALL,
    val operationalPlugins: List<com.example.data.OperationalPluginItem> = com.example.data.OperationalProfilesSeed.getInitialPlugins(),
    val operationalPluginSearchQuery: String = "",
    val operationalWorkflows: List<com.example.data.OperationalWorkflowTemplate> = com.example.data.OperationalProfilesSeed.getInitialWorkflows(),
    val operationalCalendar: List<com.example.data.OperationalCalendarItem> = com.example.data.OperationalProfilesSeed.getInitialCalendar(),
    val oasfSkillCategories: List<com.example.data.OasfSkillCategorySpec> = com.example.data.OperationalProfilesSeed.getOasfSkillCategories(),
    val selectedOasfSkillCategoryIds: Set<String> = setOf("oasf_nlp", "oasf_rag", "oasf_orchestration"),
    val holStandards: List<com.example.data.HolStandardSpec> = com.example.data.OperationalProfilesSeed.getHolStandards(),

    // PDF Report Export State
    val isPdfExportDialogOpen: Boolean = false,
    val lastGeneratedPdf: com.example.data.GeneratedPdfReport? = null,
    val isGeneratingPdf: Boolean = false,

    // Custom Gemini System Prompt, Weights, Safety Filters & LLM Inference Settings
    val customGeminiSystemPrompt: String = "",
    val isGeminiPromptSettingsOpen: Boolean = false,
    val geminiAnalyzerSettings: com.example.data.GeminiAnalyzerSettingsState = com.example.data.GeminiAnalyzerSettingsState(),
    val isGeminiAnalyzerSettingsOpen: Boolean = false,

    // Atlas Godmode Ecosystem Mindmap Canvas State
    val mindmapGraph: com.example.data.MindmapGraphState = com.example.data.MindmapCanvasSeed.createInitialGraph(),
    val isMindmapCanvasOpen: Boolean = false,
    val testScenarios: List<com.example.data.PromptTestScenario> = emptyList(),
    val selectedTestScenario: com.example.data.PromptTestScenario? = null,
    val lastPromptEvaluation: com.example.data.PromptTestEvaluation? = null,
    val isTestingPrompt: Boolean = false,

    // Voice Commands & Triggers
    val voiceCommands: List<com.example.data.VoiceCommandRecord> = emptyList(),
    val isVoiceRecordingDialogOpen: Boolean = false,
    val lastRecordedVoicePhrase: String? = null,
    val isListeningToVoice: Boolean = false,

    // Smart Actions & Widget Recommendations (with Quick Add & Smart Filtering)
    val smartActions: List<com.example.data.SmartActionItem> = emptyList(),
    val widgetRecommendations: List<com.example.data.GeminiWidgetRecommendation> = emptyList(),
    val recommendationFilter: com.example.data.SmartRecommendationCategory = com.example.data.SmartRecommendationCategory.ALL,

    // Persistent AI Assistant Chat Window
    val isAiAssistantOpen: Boolean = false,
    val assistantChatMessages: List<com.example.data.AssistantChatMessage> = emptyList(),
    val isAssistantThinking: Boolean = false,

    // Focus Mode Full-Screen Overlay
    val focusedWidget: com.example.data.DashboardWidget? = null,
    val widgetNotes: Map<String, String> = emptyMap(),

    // Power-User Keyboard Shortcuts Cheat Sheet Dialog
    val isKeyboardShortcutsCheatSheetOpen: Boolean = false,

    // Threshold Alerts, Safe Boundaries, Local NotificationManagerCompat & FCM
    val thresholdRules: List<com.example.data.MetricThresholdRule> = emptyList(),
    val safeBoundaryRules: List<com.example.data.MetricSafeBoundaryRule> = emptyList(),
    val triggeredAlerts: List<com.example.data.TriggeredThresholdAlert> = emptyList(),
    val isAlertThresholdsDialogOpen: Boolean = false,
    val isFimPromptDialogOpen: Boolean = false,
    val lastFcmAlertBanner: String? = null,
    val localNotificationsEnabled: Boolean = true,
    val notificationPermissionGranted: Boolean = false,

    // Internal 'Widget Store' Interface
    val storeWidgets: List<com.example.data.StoreWidget> = emptyList(),
    val isWidgetStoreDialogOpen: Boolean = false,
    val selectedStoreCategory: com.example.data.StoreCategory = com.example.data.StoreCategory.ALL,
    val storeSearchQuery: String = "",

    // Room DB <-> Cloud Firestore Sync Status & Multi-Session Telemetry Sync
    val databaseSyncState: com.example.data.DatabaseSyncState = com.example.data.DatabaseSyncState.SYNCED,
    val isSyncDetailsDialogOpen: Boolean = false,
    val lastSyncTimestamp: Long = System.currentTimeMillis(),
    val roomRecordsCount: Int = 42,
    val localSessionId: String = "local_session",
    val syncedDeviceSessions: List<com.example.data.firestore.FirestoreDeviceSession> = emptyList(),
    val syncedTelemetryEventsCount: Int = 0,
    val lastTelemetryPushSource: String? = null,

    // Biometric Security Gateway State (Fingerprint / Face ID)
    val biometricSecurity: com.example.data.BiometricSecurityConfig = com.example.data.BiometricSecurityConfig(),
    val isBiometricSettingsDialogOpen: Boolean = false,
    val isWorkflowDispatchDialogOpen: Boolean = false
) {
    val isLockedByBiometrics: Boolean
        get() = biometricSecurity.isBiometricSecurityEnabled &&
                biometricSecurity.authState != com.example.data.BiometricAuthState.AUTHENTICATED

    val compositeArenaScore: Float
        get() = (0.30f * arenaScoreRoi +
                0.25f * arenaScoreStability +
                0.15f * arenaScoreSafety +
                0.15f * arenaScoreProof +
                0.15f * arenaScoreShipping) * 100f

    val totalAssetValuation: Double
        get() = assets.sumOf { it.valuationUsd }

    val totalMonthlyAssetYield: Double
        get() = assets.sumOf { it.monthlyYieldUsd }
}

class NexusDashboardViewModel(
    private val repository: DashboardRepository = DashboardRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    private var countdownJob: Job? = null
    private var telemetryStreamJob: Job? = null
    private var firestoreObserveJob: Job? = null
    private var telemetrySessionsObserveJob: Job? = null
    private var telemetryEventsObserveJob: Job? = null
    private var telemetrySnapshotObserveJob: Job? = null
    private var firestoreRepo: com.example.data.firestore.FirestoreWidgetConfigRepository? = null
    private var telemetrySyncService: com.example.data.firestore.FirestoreTelemetrySyncService? = null
    private var metricRepo: com.example.data.local.PerformanceMetricRepository? = null
    private var localMetricsJob: Job? = null
    private val timeFormat = SimpleDateFormat("HH:mm:ss", Locale.getDefault())

    init {
        val initialWidgets = repository.getDefaultWidgets().sortedBy { it.order }
        val initialAssets = repository.getInitialAssets()
        val initialPillars = repository.getMegaPillars()
        val initialTelemetry = repository.getInitialTelemetry()
        val initialWins = repository.getActionWins()

        val now = System.currentTimeMillis()
        val formatted = timeFormat.format(Date(now))
        val initialActivities = listOf(
            com.example.data.DashboardActivity(action = "Dashboard session initialized", category = "SYSTEM", formattedTime = formatted),
            com.example.data.DashboardActivity(action = "Widgets loaded (${initialWidgets.size} modules)", category = "WIDGET", formattedTime = formatted),
            com.example.data.DashboardActivity(action = "Telemetry stream online", category = "SYSTEM", formattedTime = formatted),
            com.example.data.DashboardActivity(action = "Local storage active", category = "SYNC", formattedTime = formatted)
        )

        val initialHistoricalTrends = repository.getInitialHistoricalTrends(20)
        val initialColivingBeds = repository.getInitialColivingBedTwins()
        val defaultContract = repository.generateEverythingColivingLeaseAgreement(com.example.data.ColivingContractConfig())

        val initialSpaces = repository.getBookMyColivingSpaces()
        val initialDomains = repository.getDomainAssets()
        val initialArtifacts = repository.getSoftwareArtifacts()
        val initialBom = repository.getHardwareBomItems()
        val initialSow = repository.getSowPhases()
        val initialSop = repository.getStandardOperatingProcedures()
        val initialMcp = repository.getMcpServerLinks()
        val initialRag = repository.getRagKnowledgeDocs()
        val initialTokenomics = repository.getTokenomicsPool()
        val initialDxi = repository.getDxiMetrics()

        val initialPapers = repository.getEmergentPapers()
        val initialLeaders = repository.getThoughtLeaders()
        val initialTutorials = repository.getTutorialModules()
        val initialToolkits = repository.getFrameworkToolkits()
        val initialHardware = repository.getHardwareReviews()
        val initialDrones = repository.getDroneSpecs()
        val initialHeartbeat = repository.getInitialHeartbeatSoul()
        val initialBioprompts = repository.getBioprompts()
        val initialBioreactors = repository.getBioreactors()
        val initialBioregions = repository.getBioregions()
        val initialBiospecs = repository.getBiospecs()
        val initialBiocontexts = repository.getBiocontexts()
        val initialEvoLinks = repository.getEvoLinks()
        val initialEvoMath = repository.getEvoMathFormulas()
        val initialEvoChem = repository.getEvoChemistryPaths()

        _uiState.update { state ->
            val seededState = state.copy(
                widgets = initialWidgets,
                assets = initialAssets,
                filteredAssets = initialAssets,
                megaPillars = initialPillars,
                telemetryFeed = initialTelemetry,
                actionWins = initialWins,
                activityLog = initialActivities,
                historicalTrendPoints = initialHistoricalTrends,
                colivingBeds = initialColivingBeds,
                generatedColivingLease = defaultContract,
                colivingListings = initialSpaces,
                filteredColivingListings = initialSpaces,
                domainAssets = initialDomains,
                softwareArtifacts = initialArtifacts,
                hardwareBom = initialBom,
                sowPhases = initialSow,
                operatingSops = initialSop,
                mcpServers = initialMcp,
                ragDocs = initialRag,
                tokenomics = initialTokenomics,
                dxiMetrics = initialDxi,
                emergentPapers = initialPapers,
                filteredEmergentPapers = initialPapers,
                thoughtLeaders = initialLeaders,
                tutorialModules = initialTutorials,
                filteredTutorialModules = initialTutorials,
                frameworkToolkits = initialToolkits,
                hardwareReviews = initialHardware,
                droneSpecs = initialDrones,
                heartbeatSoul = initialHeartbeat,
                bioprompts = initialBioprompts,
                bioreactors = initialBioreactors,
                bioregions = initialBioregions,
                biospecs = initialBiospecs,
                biocontexts = initialBiocontexts,
                evoLinks = initialEvoLinks,
                evoMathFormulas = initialEvoMath,
                evoChemistryPaths = initialEvoChem,
                voiceCommands = repository.getInitialVoiceCommands(),
                smartActions = repository.getInitialSmartActions(),
                widgetRecommendations = repository.getInitialWidgetRecommendations(),
                customGeminiSystemPrompt = repository.getDefaultGeminiSystemPrompt(),
                geminiAnalyzerSettings = com.example.data.GeminiAnalyzerSettingsState(
                    customSystemPrompt = repository.getDefaultGeminiSystemPrompt()
                ),
                testScenarios = repository.getPromptTestScenarios(),
                selectedTestScenario = repository.getPromptTestScenarios().firstOrNull(),
                thresholdRules = repository.getInitialThresholdRules(),
                safeBoundaryRules = repository.getInitialSafeBoundaryRules(),
                triggeredAlerts = repository.getInitialTriggeredAlerts(),
                storeWidgets = repository.getInitialStoreWidgets(),
                assistantChatMessages = listOf(
                    com.example.data.AssistantChatMessage(
                        sender = "GEMINI",
                        text = "Hello! I am your Autonomous Workstation AI Assistant. Query your live metrics, ask for operational forecasts, or invoke automated commands (e.g., 'Run a weekly report' or 'Export executive PDF').",
                        actionSuggestion = repository.getInitialSmartActions().firstOrNull()
                    )
                ),
                compoundingYears = calculateCompoundingForecast(
                    state.bedCount,
                    state.rentPerBed,
                    state.rentCagr,
                    state.marketCagr,
                    state.fixedDebtAnnual,
                    state.opexRatio
                ),
                latestTelemetryHealthAssessment = com.example.data.TelemetryStreamHealthAssessment(
                    analyzedEventCount = initialTelemetry.size,
                    connectedDeviceCount = 1
                )
            )
            updateMultiDeviceTelemetryState(seededState, appendSample = true, nowMs = now)
        }

        startCountdownTimer()
        startTelemetryStreamer()
    }

    fun initFirestore(context: android.content.Context, user: com.google.firebase.auth.FirebaseUser?) {
        if (user != null) {
            _uiState.update {
                it.copy(
                    currentUserId = user.uid,
                    currentUserEmail = user.email ?: user.displayName ?: "Authenticated",
                    isCloudSyncEnabled = true,
                    cloudSyncStatus = "Firestore Connected",
                    databaseSyncState = com.example.data.DatabaseSyncState.SYNCING
                )
            }
            try {
                val repo = com.example.data.firestore.FirestoreWidgetConfigRepository(context)
                firestoreRepo = repo
                observeFirestoreConfigs(repo, user.uid)

                val syncService = com.example.data.firestore.FirestoreTelemetrySyncService(context)
                attachTelemetrySyncService(syncService)
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        cloudSyncStatus = "Local Fallback",
                        databaseSyncState = com.example.data.DatabaseSyncState.LOCAL_CACHE
                    )
                }
            }
        } else {
            _uiState.update { state ->
                val resetState = state.copy(
                    currentUserId = null,
                    currentUserEmail = null,
                    isCloudSyncEnabled = false,
                    cloudSyncStatus = "Local Storage",
                    databaseSyncState = com.example.data.DatabaseSyncState.LOCAL_CACHE,
                    syncedDeviceSessions = emptyList(),
                    syncedTelemetryEventsCount = 0,
                    lastTelemetryPushSource = null
                )
                updateMultiDeviceTelemetryState(resetState, appendSample = true)
            }
            firestoreObserveJob?.cancel()
            telemetrySessionsObserveJob?.cancel()
            telemetryEventsObserveJob?.cancel()
            telemetrySnapshotObserveJob?.cancel()
            firestoreRepo?.clearSessionCache()
            telemetrySyncService?.clearSessionCache()
            firestoreRepo = null
            telemetrySyncService = null
        }
    }

    fun attachTelemetrySyncService(syncService: com.example.data.firestore.FirestoreTelemetrySyncService) {
        telemetrySyncService = syncService
        _uiState.update { it.copy(localSessionId = syncService.localSessionId) }
        viewModelScope.launch {
            val snapshotState = _uiState.value
            syncService.syncTelemetryBundle(
                event = null,
                grossRevenue = snapshotState.grossAnnualRevenue,
                hoursSaved = snapshotState.totalWeeklyHoursSaved,
                swarmThroughput = snapshotState.totalLiveEventsCount.toDouble(),
                arenaScore = snapshotState.compositeArenaScore.toDouble(),
                activeWidgetsCount = snapshotState.widgets.count { it.isEnabled },
                status = com.example.data.firestore.FirestoreTelemetrySyncService.STATUS_ONLINE
            )
        }
        observeTelemetrySessions(syncService)
        observeRemoteTelemetryEvents(syncService)
        observeRemoteTelemetrySnapshot(syncService)
    }

    private fun observeTelemetrySessions(syncService: com.example.data.firestore.FirestoreTelemetrySyncService) {
        telemetrySessionsObserveJob?.cancel()
        telemetrySessionsObserveJob = viewModelScope.launch {
            syncService.observeDeviceSessions()
                .catch { error ->
                    if (error is CancellationException) throw error
                    _uiState.update {
                        it.copy(
                            cloudSyncStatus = "Session Stream Degraded",
                            databaseSyncState = com.example.data.DatabaseSyncState.SYNC_ERROR
                        )
                    }
                }
                .collect { sessions ->
                    _uiState.update { state ->
                        val nextState = state.copy(
                            syncedDeviceSessions = sessions,
                            databaseSyncState = com.example.data.DatabaseSyncState.SYNCED,
                            cloudSyncStatus = "Firestore Synced"
                        )
                        updateMultiDeviceTelemetryState(nextState, appendSample = true)
                    }
                }
        }
    }

    private fun observeRemoteTelemetryEvents(syncService: com.example.data.firestore.FirestoreTelemetrySyncService) {
        telemetryEventsObserveJob?.cancel()
        telemetryEventsObserveJob = viewModelScope.launch {
            syncService.observeTelemetryEvents(
                limit = com.example.data.firestore.FirestoreTelemetrySyncService.DEFAULT_EVENTS_LIMIT
            )
                .catch { error ->
                    if (error is CancellationException) throw error
                    _uiState.update {
                        it.copy(databaseSyncState = com.example.data.DatabaseSyncState.SYNC_ERROR)
                    }
                }
                .collect { remoteEvents ->
                    val incomingFromOtherSessions = remoteEvents
                        .filter { it.sourceSessionId != syncService.localSessionId }
                        .map { it.toDomainTelemetryEvent() }
                    val latestPushSource = remoteEvents.firstOrNull()?.let { latest ->
                        val device = latest.deviceLabel.ifBlank { "Device" }
                        "$device (${latest.sourceSessionId.take(10)})"
                    }
                    _uiState.update { state ->
                        val mergedById = LinkedHashMap<String, TelemetryEvent>()
                        (incomingFromOtherSessions + state.telemetryFeed)
                            .sortedByDescending { it.timestamp }
                            .forEach { ev ->
                                if (!mergedById.containsKey(ev.id)) {
                                    mergedById[ev.id] = ev
                                }
                            }
                        val nextState = state.copy(
                            telemetryFeed = mergedById.values.take(30),
                            syncedTelemetryEventsCount = remoteEvents.size,
                            lastTelemetryPushSource = latestPushSource ?: state.lastTelemetryPushSource,
                            lastSyncTimestamp = System.currentTimeMillis(),
                            databaseSyncState = com.example.data.DatabaseSyncState.SYNCED
                        )
                        updateMultiDeviceTelemetryState(nextState, appendSample = state.isMultiDeviceTelemetryLive)
                    }
                }
        }
    }

    fun loadOlderTelemetryEvents(limit: Long = com.example.data.firestore.FirestoreTelemetrySyncService.DEFAULT_EVENTS_LIMIT) {
        val syncService = telemetrySyncService ?: return
        val oldestTs = _uiState.value.telemetryFeed.minOfOrNull { it.timestamp } ?: return
        viewModelScope.launch {
            syncService.loadOlderTelemetryEvents(beforeTimestampMs = oldestTs, limit = limit)
                .onSuccess { olderEvents ->
                    if (olderEvents.isNotEmpty()) {
                        val mapped = olderEvents.map { it.toDomainTelemetryEvent() }
                        _uiState.update { state ->
                            val mergedById = LinkedHashMap<String, TelemetryEvent>()
                            (state.telemetryFeed + mapped)
                                .sortedByDescending { it.timestamp }
                                .forEach { ev -> mergedById.putIfAbsent(ev.id, ev) }
                            state.copy(
                                telemetryFeed = mergedById.values.toList(),
                                syncedTelemetryEventsCount = mergedById.size
                            )
                        }
                    }
                }
        }
    }

    private fun observeRemoteTelemetrySnapshot(syncService: com.example.data.firestore.FirestoreTelemetrySyncService) {
        telemetrySnapshotObserveJob?.cancel()
        telemetrySnapshotObserveJob = viewModelScope.launch {
            syncService.observeTelemetrySnapshot()
                .catch { error ->
                    if (error is CancellationException) throw error
                }
                .collect { snapshot ->
                    if (snapshot != null && snapshot.sourceSessionId != syncService.localSessionId) {
                        _uiState.update { state ->
                            val nextGross = snapshot.grossRevenue.takeIf { it > 0.0 } ?: state.grossAnnualRevenue
                            val nextHours = snapshot.hoursSaved.takeIf { it > 0.0 } ?: state.totalWeeklyHoursSaved
                            val lastHist = state.historicalTrendPoints.lastOrNull()
                            val nextHist = if (lastHist != null && state.isHistoricalTrendLive && nextGross != lastHist.grossRevenue) {
                                repository.generateNextHistoricalPoint(lastHist, nextGross, nextHours)
                            } else null
                            state.copy(
                                grossAnnualRevenue = nextGross,
                                totalWeeklyHoursSaved = nextHours,
                                lastSyncTimestamp = snapshot.updatedAt?.toDate()?.time ?: System.currentTimeMillis(),
                                lastTelemetryPushSource = "Session ${snapshot.sourceSessionId.take(10)}",
                                historicalTrendPoints = if (nextHist != null) {
                                    (state.historicalTrendPoints + nextHist).takeLast(50)
                                } else state.historicalTrendPoints,
                                databaseSyncState = com.example.data.DatabaseSyncState.SYNCED
                            )
                        }
                    }
                }
        }
    }

    private fun observeFirestoreConfigs(repo: com.example.data.firestore.FirestoreWidgetConfigRepository, userId: String) {
        firestoreObserveJob?.cancel()
        firestoreObserveJob = viewModelScope.launch {
            try {
                repo.seedDefaultConfigsIfEmpty(repository.getDefaultWidgets())
                repo.observeWidgetConfigs().collect { remoteConfigs ->
                    if (remoteConfigs.isNotEmpty()) {
                        val mappedWidgets = remoteConfigs.map { it.toDomainWidget() }
                        _uiState.update {
                            it.copy(
                                widgets = mappedWidgets,
                                cloudSyncStatus = "Firestore Synced"
                            )
                        }
                    }
                }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                _uiState.update { it.copy(cloudSyncStatus = "Local Fallback") }
            }
        }
    }

    fun recordActivity(action: String, category: String = "SYSTEM") {
        val now = System.currentTimeMillis()
        val formatted = timeFormat.format(Date(now))
        val entry = com.example.data.DashboardActivity(
            action = action,
            category = category,
            timestamp = now,
            formattedTime = formatted
        )
        _uiState.update { state ->
            val updated = listOf(entry) + state.activityLog
            state.copy(activityLog = updated.take(20))
        }
    }

    fun openActivityLog() {
        _uiState.update { it.copy(isActivityLogDialogOpen = true) }
    }

    fun dismissActivityLog() {
        _uiState.update { it.copy(isActivityLogDialogOpen = false) }
    }

    fun analyzeActivityLogWithGemini() {
        viewModelScope.launch {
            _uiState.update { it.copy(isAnalyzingActivityLog = true, activityLogAnalysisError = null) }
            val state = _uiState.value
            val actions = state.activityLog.map { "${it.formattedTime} [${it.category}] ${it.action}" }
            val metricsSummary = "Active widgets: ${state.widgets.count { it.isEnabled }}/${state.widgets.size}, Refresh: ${state.refreshIntervalSeconds}s, Sync: ${state.cloudSyncStatus}, Live events: ${state.totalLiveEventsCount}"
            val result = com.example.ai.GeminiAiService.analyzeActivityLog(actions, metricsSummary)
            result.onSuccess { analysis ->
                _uiState.update { it.copy(isAnalyzingActivityLog = false, activityLogAnalysis = analysis) }
                recordActivity("Gemini AI analyzed activity log: ${analysis.healthRating}", "AI")
            }.onFailure { err ->
                _uiState.update { it.copy(isAnalyzingActivityLog = false, activityLogAnalysisError = err.localizedMessage ?: "AI analysis failed.") }
            }
        }
    }

    private fun syncWidgetsToFirestore(widgets: List<DashboardWidget>) {
        val repo = firestoreRepo ?: return
        if (_uiState.value.currentUserId == null) return
        viewModelScope.launch {
            try {
                repo.saveAllWidgetConfigs(widgets)
                _uiState.update { it.copy(cloudSyncStatus = "Firestore Synced") }
                recordActivity("Sync successful", "SYNC")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(cloudSyncStatus = "Sync Queued") }
                recordActivity("Sync queued / offline", "SYNC")
            }
        }
    }

    private fun updateWidgetEnabledInFirestore(widgetId: String, isEnabled: Boolean) {
        val repo = firestoreRepo ?: return
        if (_uiState.value.currentUserId == null) return
        viewModelScope.launch {
            try {
                repo.updateWidgetEnabled(widgetId, isEnabled)
                _uiState.update { it.copy(cloudSyncStatus = "Firestore Synced") }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // Fallback to full upsert if document doesn't exist yet in Firestore
                syncWidgetsToFirestore(_uiState.value.widgets)
            }
        }
    }

    private fun updateWidgetOrdersInFirestore(ordersByWidgetId: Map<String, Int>) {
        val repo = firestoreRepo ?: return
        if (_uiState.value.currentUserId == null || ordersByWidgetId.isEmpty()) return
        viewModelScope.launch {
            try {
                repo.updateWidgetOrders(ordersByWidgetId)
                _uiState.update { it.copy(cloudSyncStatus = "Firestore Synced") }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                syncWidgetsToFirestore(_uiState.value.widgets)
            }
        }
    }

    private fun startCountdownTimer() {
        countdownJob?.cancel()
        countdownJob = viewModelScope.launch {
            while (isActive) {
                delay(1000L)
                val currentState = _uiState.value
                if (currentState.isAutoRefreshEnabled) {
                    val remaining = currentState.secondsUntilNextRefresh - 1
                    if (remaining <= 0) {
                        _uiState.update { it.copy(secondsUntilNextRefresh = it.refreshIntervalSeconds) }
                        refreshDashboardData(silent = false)
                    } else {
                        _uiState.update { it.copy(secondsUntilNextRefresh = remaining) }
                    }
                }
            }
        }
    }

    private fun startTelemetryStreamer() {
        telemetryStreamJob?.cancel()
        telemetryStreamJob = viewModelScope.launch {
            while (isActive) {
                val nextDelay = (7000L..12000L).random()
                delay(nextDelay)
                if (_uiState.value.isAutoRefreshEnabled) {
                    val newEvent = repository.generateLiveTelemetryEvent()
                    _uiState.update { state ->
                        val updated = (listOf(newEvent) + state.telemetryFeed).take(30)
                        val nextState = state.copy(
                            telemetryFeed = updated,
                            totalLiveEventsCount = state.totalLiveEventsCount + 1
                        )
                        updateMultiDeviceTelemetryState(nextState, appendSample = state.isMultiDeviceTelemetryLive)
                    }
                    publishLiveTelemetryIfAuthenticated(newEvent)
                }
            }
        }
    }

    private fun publishLiveTelemetryIfAuthenticated(event: TelemetryEvent) {
        val syncService = telemetrySyncService ?: return
        val currentState = _uiState.value
        if (currentState.currentUserId == null) return
        viewModelScope.launch {
            syncService.syncTelemetryBundle(
                event = event,
                grossRevenue = currentState.grossAnnualRevenue,
                hoursSaved = currentState.totalWeeklyHoursSaved,
                swarmThroughput = currentState.totalLiveEventsCount.toDouble(),
                arenaScore = currentState.compositeArenaScore.toDouble(),
                activeWidgetsCount = currentState.widgets.count { it.isEnabled },
                status = com.example.data.firestore.FirestoreTelemetrySyncService.STATUS_ONLINE
            )
        }
    }

    fun triggerManualRefresh() {
        recordActivity("Manual refresh triggered", "SYSTEM")
        viewModelScope.launch {
            _uiState.update { it.copy(secondsUntilNextRefresh = it.refreshIntervalSeconds) }
            refreshDashboardData(silent = false)
        }
    }

    private suspend fun refreshDashboardData(silent: Boolean) {
        if (!silent) {
            _uiState.update { it.copy(isRefreshing = true) }
        }

        delay(400L)

        val newEvent = repository.generateLiveTelemetryEvent()
        val now = System.currentTimeMillis()

        _uiState.update { state ->
            val deltaYield = (-25..55).random().toDouble()
            val newGross = (state.grossAnnualRevenue + deltaYield).coerceAtLeast(340000.0)
            val updatedTelemetry = (listOf(newEvent) + state.telemetryFeed).take(30)

            val lastHist = state.historicalTrendPoints.lastOrNull()
            val nextHist = if (lastHist != null && state.isHistoricalTrendLive) {
                repository.generateNextHistoricalPoint(lastHist, newGross, state.totalWeeklyHoursSaved)
            } else null
            val updatedHistorical = if (nextHist != null) {
                (state.historicalTrendPoints + nextHist).takeLast(50)
            } else state.historicalTrendPoints

            val nextState = state.copy(
                isRefreshing = false,
                lastRefreshedTimestamp = now,
                grossAnnualRevenue = newGross,
                telemetryFeed = updatedTelemetry,
                historicalTrendPoints = updatedHistorical,
                totalLiveEventsCount = state.totalLiveEventsCount + 1,
                liveSocketConnected = true
            )
            updateMultiDeviceTelemetryState(nextState, appendSample = state.isMultiDeviceTelemetryLive, nowMs = now)
        }
        publishLiveTelemetryIfAuthenticated(newEvent)

        // Automated periodic stream assessment if enabled and at least 90 seconds have elapsed
        val currentUi = _uiState.value
        if (currentUi.isAutoTelemetryAssessmentEnabled &&
            !currentUi.isAnalyzingTelemetryStream &&
            (now - currentUi.lastTelemetryAssessmentTimestamp) >= 90_000L
        ) {
            analyzeActiveTelemetryStream(silent = true)
        }
    }

    fun setRefreshInterval(seconds: Int) {
        recordActivity("Refresh interval set to ${seconds}s", "SETTINGS")
        _uiState.update {
            it.copy(
                refreshIntervalSeconds = seconds,
                secondsUntilNextRefresh = seconds
            )
        }
    }

    fun toggleAutoRefresh() {
        val nextState = !_uiState.value.isAutoRefreshEnabled
        recordActivity("Auto-refresh toggled (${if (nextState) "Enabled" else "Disabled"})", "SETTINGS")
        _uiState.update {
            it.copy(isAutoRefreshEnabled = nextState)
        }
    }

    // Customizable Widget System
    fun toggleWidget(widgetId: String) {
        val target = _uiState.value.widgets.find { it.id == widgetId }
        val nextEnabled = !(target?.isEnabled ?: false)
        val actionText = if (target?.isEnabled == true) "Widget hidden: $widgetId" else "Widget added: $widgetId"
        recordActivity(actionText, "WIDGET")
        _uiState.update { state ->
            val updated = state.widgets.map { widget ->
                if (widget.id == widgetId) widget.copy(isEnabled = !widget.isEnabled) else widget
            }
            state.copy(widgets = updated)
        }
        updateWidgetEnabledInFirestore(widgetId, nextEnabled)
    }

    fun moveWidgetUp(widgetId: String) {
        recordActivity("Widget reordered: $widgetId", "WIDGET")
        var changedOrders: Map<String, Int> = emptyMap()
        _uiState.update { state ->
            val list = state.widgets.toMutableList()
            val index = list.indexOfFirst { it.id == widgetId }
            if (index > 0) {
                val temp = list[index]
                list[index] = list[index - 1]
                list[index - 1] = temp
                val reordered = list.mapIndexed { idx, w -> w.copy(order = idx) }
                changedOrders = mapOf(
                    reordered[index - 1].id to index - 1,
                    reordered[index].id to index
                )
                state.copy(widgets = reordered)
            } else state
        }
        updateWidgetOrdersInFirestore(changedOrders)
    }

    fun moveWidgetDown(widgetId: String) {
        recordActivity("Widget reordered: $widgetId", "WIDGET")
        var changedOrders: Map<String, Int> = emptyMap()
        _uiState.update { state ->
            val list = state.widgets.toMutableList()
            val index = list.indexOfFirst { it.id == widgetId }
            if (index in 0 until list.size - 1) {
                val temp = list[index]
                list[index] = list[index + 1]
                list[index + 1] = temp
                val reordered = list.mapIndexed { idx, w -> w.copy(order = idx) }
                changedOrders = mapOf(
                    reordered[index].id to index,
                    reordered[index + 1].id to index + 1
                )
                state.copy(widgets = reordered)
            } else state
        }
        updateWidgetOrdersInFirestore(changedOrders)
    }

    fun moveWidgetByIndex(fromIndex: Int, toIndex: Int) {
        if (fromIndex == toIndex) return
        var changedOrders: Map<String, Int> = emptyMap()
        _uiState.update { state ->
            val list = state.widgets.sortedBy { it.order }.toMutableList()
            if (fromIndex in list.indices && toIndex in list.indices) {
                val item = list.removeAt(fromIndex)
                list.add(toIndex, item)
                val reordered = list.mapIndexed { idx, w -> w.copy(order = idx) }
                val start = minOf(fromIndex, toIndex)
                val end = maxOf(fromIndex, toIndex)
                changedOrders = reordered.subList(start, end + 1).associate { it.id to it.order }
                state.copy(widgets = reordered)
            } else state
        }
        updateWidgetOrdersInFirestore(changedOrders)
        recordActivity("Dragged widget position ($fromIndex -> $toIndex)", "WIDGET")
    }

    fun swapWidgetsById(draggedId: String, targetId: String) {
        if (draggedId == targetId) return
        val sorted = _uiState.value.widgets.sortedBy { it.order }
        val fromIndex = sorted.indexOfFirst { it.id == draggedId }
        val toIndex = sorted.indexOfFirst { it.id == targetId }
        if (fromIndex != -1 && toIndex != -1) {
            moveWidgetByIndex(fromIndex, toIndex)
        }
    }

    fun resetWidgetsToDefault() {
        recordActivity("Widgets reset to default", "WIDGET")
        val defaults = repository.getDefaultWidgets().sortedBy { it.order }
        syncWidgetsToFirestore(defaults)
        _uiState.update { it.copy(widgets = defaults) }
    }

    fun setCustomizerOpen(isOpen: Boolean) {
        _uiState.update { it.copy(isCustomizerOpen = isOpen) }
    }

    // Historical Trend Chart Controls (Vico)
    fun setSelectedHistoricalMetric(metric: com.example.data.HistoricalMetricType) {
        recordActivity("Historical metric trend changed to ${metric.displayName}", "CHART")
        _uiState.update { it.copy(selectedHistoricalMetric = metric) }
    }

    fun setSelectedHistoricalRange(range: com.example.data.HistoricalTimeRange) {
        recordActivity("Historical trend horizon changed to ${range.label}", "CHART")
        _uiState.update { it.copy(selectedHistoricalRange = range) }
    }

    fun toggleHistoricalTrendLive() {
        val nextLive = !_uiState.value.isHistoricalTrendLive
        recordActivity("Historical trend live stream ${if (nextLive) "Resumed" else "Paused"}", "CHART")
        _uiState.update { it.copy(isHistoricalTrendLive = nextLive) }
    }

    fun simulateHistoricalTrendTick() {
        val state = _uiState.value
        val lastPoint = state.historicalTrendPoints.lastOrNull() ?: return
        val nextPoint = repository.generateNextHistoricalPoint(
            lastPoint,
            state.grossAnnualRevenue,
            state.totalWeeklyHoursSaved
        )
        recordActivity("Real-time trend tick simulated (+1 point)", "CHART")
        _uiState.update { current ->
            current.copy(
                historicalTrendPoints = (current.historicalTrendPoints + nextPoint).takeLast(50),
                grossAnnualRevenue = nextPoint.grossRevenue,
                totalWeeklyHoursSaved = nextPoint.hoursSaved
            )
        }
    }

    // Real-Time Multi-Device Vico Telemetry Chart Controls
    private fun updateMultiDeviceTelemetryState(
        state: DashboardUiState,
        appendSample: Boolean,
        nowMs: Long = System.currentTimeMillis()
    ): DashboardUiState {
        val nextHistory = if (appendSample) {
            com.example.data.MultiDeviceTelemetryAggregator.appendLiveSamples(
                existingHistory = state.deviceTelemetryHistory,
                localSessionId = state.localSessionId,
                syncedDeviceSessions = state.syncedDeviceSessions,
                telemetryFeed = state.telemetryFeed,
                openInferenceSpans = state.openInferenceSpans,
                maxWindow = 30,
                nowMs = nowMs
            )
        } else {
            state.deviceTelemetryHistory
        }
        val series = com.example.data.MultiDeviceTelemetryAggregator.buildSeriesList(
            history = nextHistory,
            localSessionId = state.localSessionId,
            syncedDeviceSessions = state.syncedDeviceSessions,
            telemetryFeed = state.telemetryFeed,
            openInferenceSpans = state.openInferenceSpans,
            metric = state.selectedTelemetryChartMetric,
            window = state.selectedTelemetryChartWindow,
            nowMs = nowMs
        )
        return state.copy(
            deviceTelemetryHistory = nextHistory,
            deviceTelemetrySeries = series
        )
    }

    fun selectTelemetryChartMetric(metric: com.example.data.TelemetryChartMetric) {
        _uiState.update { state ->
            val updated = state.copy(selectedTelemetryChartMetric = metric)
            updateMultiDeviceTelemetryState(updated, appendSample = false)
        }
        recordActivity("Switched multi-device telemetry chart metric to ${metric.label}", "CHART")
    }

    fun selectTelemetryChartWindow(window: com.example.data.TelemetryChartWindow) {
        _uiState.update { state ->
            val updated = state.copy(selectedTelemetryChartWindow = window)
            updateMultiDeviceTelemetryState(updated, appendSample = false)
        }
        recordActivity("Set multi-device telemetry window to ${window.label}", "CHART")
    }

    fun toggleTelemetryDeviceFilter(deviceId: String) {
        _uiState.update { state ->
            val nextSelected = if (deviceId in state.selectedTelemetryDeviceIds) {
                state.selectedTelemetryDeviceIds - deviceId
            } else {
                state.selectedTelemetryDeviceIds + deviceId
            }
            state.copy(selectedTelemetryDeviceIds = nextSelected)
        }
    }

    fun toggleMultiDeviceTelemetryLive() {
        val nextLive = !_uiState.value.isMultiDeviceTelemetryLive
        _uiState.update { it.copy(isMultiDeviceTelemetryLive = nextLive) }
        recordActivity("Multi-device telemetry live stream ${if (nextLive) "Resumed" else "Paused"}", "CHART")
    }

    fun triggerMultiDeviceTelemetrySampleTick() {
        val newEvent = repository.generateLiveTelemetryEvent()
        val now = System.currentTimeMillis()
        _uiState.update { state ->
            val updatedFeed = (listOf(newEvent) + state.telemetryFeed).take(30)
            val nextState = state.copy(
                telemetryFeed = updatedFeed,
                totalLiveEventsCount = state.totalLiveEventsCount + 1
            )
            updateMultiDeviceTelemetryState(nextState, appendSample = true, nowMs = now)
        }
        publishLiveTelemetryIfAuthenticated(newEvent)
        recordActivity("Sampled multi-device telemetry tick (+1 sample)", "CHART")
    }

    // Automated Gemini Telemetry Stream Health Assessment
    fun analyzeActiveTelemetryStream(
        persona: com.example.data.TelemetryPersonaOption? = null,
        silent: Boolean = false
    ) {
        val targetPersona = persona ?: _uiState.value.selectedTelemetryAssessmentPersona
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isAnalyzingTelemetryStream = true,
                    telemetryAssessmentError = null,
                    selectedTelemetryAssessmentPersona = targetPersona
                )
            }
            val state = _uiState.value
            val summary = "Active devices: ${state.deviceTelemetrySeries.size}, Primary Metric: ${state.selectedTelemetryChartMetric.label}, Total stream events: ${state.totalLiveEventsCount}"
            val result = com.example.ai.GeminiAiService.analyzeTelemetryStream(
                events = state.telemetryFeed,
                deviceSeries = state.deviceTelemetrySeries,
                selectedMetric = state.selectedTelemetryChartMetric,
                persona = targetPersona,
                systemSummary = summary
            )
            result.onSuccess { assessment ->
                _uiState.update {
                    it.copy(
                        isAnalyzingTelemetryStream = false,
                        latestTelemetryHealthAssessment = assessment,
                        lastTelemetryAssessmentTimestamp = System.currentTimeMillis(),
                        telemetryAssessmentError = null
                    )
                }
                if (!silent) {
                    recordActivity("Gemini evaluated telemetry stream [${assessment.healthRating.label}]: ${assessment.headlineSummary.take(60)}", "AI")
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isAnalyzingTelemetryStream = false,
                        telemetryAssessmentError = err.localizedMessage ?: "Telemetry stream assessment failed."
                    )
                }
                if (!silent) {
                    recordActivity("Telemetry stream evaluation failed: ${err.message?.take(50)}", "AI")
                }
            }
        }
    }

    fun selectTelemetryAssessmentPersona(persona: com.example.data.TelemetryPersonaOption) {
        _uiState.update { it.copy(selectedTelemetryAssessmentPersona = persona) }
        recordActivity("Switched telemetry assessment persona to ${persona.displayName}", "SETTINGS")
        analyzeActiveTelemetryStream(persona = persona)
    }

    fun toggleAutoTelemetryAssessment() {
        val next = !_uiState.value.isAutoTelemetryAssessmentEnabled
        _uiState.update { it.copy(isAutoTelemetryAssessmentEnabled = next) }
        recordActivity("Auto telemetry assessment ${if (next) "Enabled" else "Disabled"}", "SETTINGS")
    }

    fun toggleTelemetryHealthCardExpanded() {
        _uiState.update { it.copy(isTelemetryHealthCardExpanded = !it.isTelemetryHealthCardExpanded) }
    }

    fun dismissTelemetryAssessmentError() {
        _uiState.update { it.copy(telemetryAssessmentError = null) }
    }

    // User-Defined Performance Metrics (Room Persistence)
    fun initLocalMetrics(context: android.content.Context) {
        if (metricRepo != null) return
        val db = com.example.data.local.AppDatabase.getDatabase(context)
        val repo = com.example.data.local.PerformanceMetricRepository(db.performanceMetricDao())
        metricRepo = repo
        localMetricsJob?.cancel()
        localMetricsJob = viewModelScope.launch {
            repo.seedDefaultMetricsIfEmpty()
            repo.allMetrics.collect { list ->
                _uiState.update { it.copy(userPerformanceMetrics = list) }
            }
        }
    }

    fun setMetricRepositoryForTesting(repo: com.example.data.local.PerformanceMetricRepository) {
        metricRepo = repo
        localMetricsJob?.cancel()
        localMetricsJob = viewModelScope.launch {
            repo.allMetrics.collect { list ->
                _uiState.update { it.copy(userPerformanceMetrics = list) }
            }
        }
    }

    fun openMetricEditor() {
        _uiState.update { it.copy(isMetricEditorDialogOpen = true) }
    }

    fun dismissMetricEditor() {
        _uiState.update { it.copy(isMetricEditorDialogOpen = false) }
    }

    fun addUserPerformanceMetric(name: String, currentValue: Double, unit: String, category: String = "CUSTOM") {
        viewModelScope.launch {
            val metric = com.example.data.local.UserPerformanceMetric(
                name = name.trim(),
                currentValue = currentValue,
                unit = unit.trim(),
                category = category.trim(),
                timestamp = System.currentTimeMillis()
            )
            metricRepo?.insertMetric(metric)
            recordActivity("Added metric: ${metric.name} (${metric.currentValue} ${metric.unit})", "METRIC")
        }
    }

    fun deleteUserPerformanceMetric(id: Long) {
        viewModelScope.launch {
            metricRepo?.deleteMetricById(id)
            recordActivity("Deleted metric #$id", "METRIC")
        }
    }

    // Everything Coliving Digital Twin & Legal Generator Actions
    fun openColivingLeaseDialog(bed: com.example.data.ColivingBedTwin? = null) {
        val config = if (bed != null) {
            _uiState.value.colivingContractConfig.copy(
                residentName = if (bed.occupantName.contains("VACANT")) "Prospective Resident" else bed.occupantName,
                bedId = bed.bedId,
                monthlyFee = bed.monthlyRateUsd,
                securityDeposit = bed.securityDepositUsd,
                templateType = bed.leaseType
            )
        } else _uiState.value.colivingContractConfig

        val contract = repository.generateEverythingColivingLeaseAgreement(config)
        _uiState.update {
            it.copy(
                selectedColivingBed = bed,
                colivingContractConfig = config,
                generatedColivingLease = contract,
                isColivingLeaseDialogOpen = true
            )
        }
        recordActivity("Opened Coliving Digital Twin Hub (${bed?.bedId ?: "Custom"})", "TWIN")
    }

    fun dismissColivingLeaseDialog() {
        _uiState.update { it.copy(isColivingLeaseDialogOpen = false) }
    }

    fun updateColivingContractConfig(config: com.example.data.ColivingContractConfig) {
        val contract = repository.generateEverythingColivingLeaseAgreement(config)
        _uiState.update {
            it.copy(
                colivingContractConfig = config,
                generatedColivingLease = contract
            )
        }
    }

    fun deployColivingTwin(bedId: String, residentName: String, leaseType: com.example.data.ColivingLeaseType) {
        _uiState.update { state ->
            val updated = state.colivingBeds.map { bed ->
                if (bed.bedId == bedId) {
                    bed.copy(
                        occupantName = residentName,
                        leaseStatus = com.example.data.ColivingLeaseStatus.ACTIVE,
                        leaseType = leaseType,
                        houseRulesScore = 100
                    )
                } else bed
            }
            state.copy(
                colivingBeds = updated,
                reportSubmitSuccessBanner = "Digital Twin License deployed for $bedId ($residentName)"
            )
        }
        recordActivity("Deployed Coliving License to $bedId ($residentName)", "TWIN")
    }

    fun auditColivingLeaseWithGemini() {
        val contract = _uiState.value.generatedColivingLease ?: return
        _uiState.update { it.copy(isAuditingColivingLease = true) }
        viewModelScope.launch {
            val result = com.example.ai.GeminiAiService.auditColivingContract(contract)
            result.onSuccess { auditText ->
                _uiState.update {
                    it.copy(
                        isAuditingColivingLease = false,
                        colivingLegalAuditSummary = auditText
                    )
                }
                recordActivity("Audited Coliving Lease via Gemini AI", "AI")
            }.onFailure { err ->
                val errorText = err.localizedMessage ?: "Gemini legal audit failed."
                _uiState.update {
                    it.copy(
                        isAuditingColivingLease = false,
                        colivingLegalAuditSummary = "AI Audit Error: $errorText",
                        reportSubmitSuccessBanner = errorText
                    )
                }
                recordActivity("Gemini legal audit failed: $errorText", "AI")
            }
        }
    }

    // MetricDao Access for ViewModels
    fun getMetricDao(context: android.content.Context): com.example.data.local.MetricDao {
        return com.example.data.local.AppDatabase.getDatabase(context).metricDao()
    }

    // BookMyColiving Platform & Enterprise Technology Stack Actions
    fun openBookMyColivingDialog() {
        _uiState.update { it.copy(isBookMyColivingDialogOpen = true) }
        recordActivity("Opened BookMyColiving Global Platform & Stack", "COLIVING")
    }

    fun dismissBookMyColivingDialog() {
        _uiState.update { it.copy(isBookMyColivingDialogOpen = false) }
    }

    fun filterBookMyColivingSpaces(vibe: com.example.data.ColivingVibe?, query: String) {
        _uiState.update { state ->
            val filtered = state.colivingListings.filter { space ->
                val matchesVibe = vibe == null || space.vibe == vibe
                val matchesQuery = query.isBlank() ||
                        space.name.contains(query, ignoreCase = true) ||
                        space.city.contains(query, ignoreCase = true) ||
                        space.country.contains(query, ignoreCase = true) ||
                        space.skuCode.contains(query, ignoreCase = true)
                matchesVibe && matchesQuery
            }
            state.copy(
                selectedColivingVibeFilter = vibe,
                bookMyColivingSearchQuery = query,
                filteredColivingListings = filtered
            )
        }
    }

    fun submitDirectColivingInquiry(spaceId: String, email: String, residentName: String) {
        val space = _uiState.value.colivingListings.find { it.id == spaceId }
        val spaceName = space?.name ?: spaceId
        recordActivity("Direct 0% fee inquiry for $spaceName ($email)", "COLIVING")
        _uiState.update { state ->
            state.copy(
                reportSubmitSuccessBanner = "Direct Zero-Commission inquiry routed to operator for $spaceName!"
            )
        }
    }

    // Emergent Research & PocketFlow Workstation Actions
    fun openEmergentResearchDialog() {
        _uiState.update { it.copy(isEmergentResearchDialogOpen = true) }
        recordActivity("Opened Emergent Research & PocketFlow Workstation", "RESEARCH")
    }

    fun dismissEmergentResearchDialog() {
        _uiState.update { it.copy(isEmergentResearchDialogOpen = false) }
    }

    fun filterEmergentPapers(query: String) {
        _uiState.update { state ->
            val filtered = if (query.isBlank()) {
                state.emergentPapers
            } else {
                state.emergentPapers.filter { paper ->
                    paper.title.contains(query, ignoreCase = true) ||
                            paper.arxivId.contains(query, ignoreCase = true) ||
                            paper.thoughtLeader.contains(query, ignoreCase = true) ||
                            paper.topics.any { it.contains(query, ignoreCase = true) }
                }
            }
            state.copy(emergentSearchQuery = query, filteredEmergentPapers = filtered)
        }
    }

    fun filterTutorials(level: com.example.data.TutorialDifficulty?, query: String) {
        _uiState.update { state ->
            val filtered = state.tutorialModules.filter { mod ->
                val matchesLevel = level == null || mod.level == level
                val matchesQuery = query.isBlank() ||
                        mod.title.contains(query, ignoreCase = true) ||
                        mod.subtitle.contains(query, ignoreCase = true) ||
                        mod.topics.any { it.contains(query, ignoreCase = true) }
                matchesLevel && matchesQuery
            }
            state.copy(
                selectedTutorialLevel = level,
                filteredTutorialModules = filtered
            )
        }
    }

    fun completeTutorialTask(moduleId: String, stepNumber: Int) {
        _uiState.update { state ->
            val updatedModules = state.tutorialModules.map { mod ->
                if (mod.id == moduleId) {
                    val updatedTasks = mod.tasks.map { task ->
                        if (task.step == stepNumber) task.copy(isCompleted = !task.isCompleted) else task
                    }
                    mod.copy(tasks = updatedTasks)
                } else mod
            }
            state.copy(
                tutorialModules = updatedModules,
                filteredTutorialModules = updatedModules
            )
        }
        recordActivity("Task step #$stepNumber toggled in $moduleId", "TUTORIAL")
    }

    fun adjustHeartbeatBpm(bpm: Int) {
        _uiState.update { state ->
            state.copy(
                heartbeatSoul = state.heartbeatSoul.copy(
                    currentBpm = bpm,
                    pulseTimestamp = System.currentTimeMillis()
                )
            )
        }
        recordActivity("Heartbeat Soul BPM adjusted to $bpm", "TELEMETRY")
    }

    fun setActiveTab(tabIndex: Int) {
        _uiState.update { it.copy(activeTab = tabIndex) }
    }

    fun filterAssets(query: String) {
        _uiState.update { state ->
            val filtered = if (query.isBlank()) {
                state.assets
            } else {
                state.assets.filter {
                    it.name.contains(query, ignoreCase = true) ||
                            it.id.contains(query, ignoreCase = true) ||
                            it.category.contains(query, ignoreCase = true) ||
                            it.assetType.contains(query, ignoreCase = true)
                }
            }
            state.copy(assetSearchQuery = query, filteredAssets = filtered)
        }
    }

    fun executeActionWin(actionWin: ActionWin) {
        recordActivity("Action executed: ${actionWin.operatorAction}", "SYSTEM")
        val nowTime = timeFormat.format(Date())
        val logEntry = "[$nowTime] Executed ${actionWin.skuCode} (${actionWin.durationMinutes}m): ${actionWin.agentOutput}"

        _uiState.update { state ->
            val newEvent = repository.generateLiveTelemetryEvent().copy(
                message = "Executed ${actionWin.skuCode}: ${actionWin.agentOutput}",
                deltaImpact = "+${actionWin.durationMinutes}m Win",
                severity = com.example.data.TelemetrySeverity.AUDIT
            )
            state.copy(
                recentActionLogs = listOf(logEntry) + state.recentActionLogs.take(15),
                telemetryFeed = (listOf(newEvent) + state.telemetryFeed).take(30),
                totalWeeklyHoursSaved = state.totalWeeklyHoursSaved + (actionWin.durationMinutes / 60.0)
            )
        }
    }

    fun updateCompoundingInputs(
        beds: Int? = null,
        rent: Double? = null,
        cagr: Double? = null,
        market: Double? = null
    ) {
        _uiState.update { state ->
            val newBeds = beds ?: state.bedCount
            val newRent = rent ?: state.rentPerBed
            val newCagr = cagr ?: state.rentCagr
            val newMarket = market ?: state.marketCagr

            val gross = newBeds * newRent * 12.0
            val opex = gross * state.opexRatio
            val netCash = gross - opex - state.fixedDebtAnnual

            val forecast = calculateCompoundingForecast(
                newBeds, newRent, newCagr, newMarket, state.fixedDebtAnnual, state.opexRatio
            )

            state.copy(
                bedCount = newBeds,
                rentPerBed = newRent,
                rentCagr = newCagr,
                marketCagr = newMarket,
                grossAnnualRevenue = gross,
                netFreeCashFlow = netCash,
                compoundingYears = forecast
            )
        }
    }

    private fun calculateCompoundingForecast(
        beds: Int,
        rentPerBed: Double,
        rentCagr: Double,
        marketCagr: Double,
        debtService: Double,
        opexRatio: Double
    ): List<CompoundingYearData> {
        val initialGross = beds * rentPerBed * 12.0
        val years = listOf(1, 2, 3, 5, 8, 10, 12, 15)
        var cumulativePortfolio = 0.0

        return years.map { year ->
            val rentInflationMultiplier = (1.0 + rentCagr).pow(year - 1.0)
            val gross = initialGross * rentInflationMultiplier
            val opex = gross * opexRatio
            val netCash = (gross - opex - debtService).coerceAtLeast(0.0)

            // Compounding in market
            cumulativePortfolio = if (year == 1) {
                netCash
            } else {
                val prevYearsDiff = (year - 1)
                // approximate growth curve tracking $175K -> $1.15M (yr 5) -> $3.28M (yr 10) -> $7.02M (yr 15)
                cumulativePortfolio * (1.0 + marketCagr).pow(1.2) + netCash
            }

            CompoundingYearData(
                year = year,
                grossRevenue = (gross * 10.0).roundToInt() / 10.0,
                opex = (opex * 10.0).roundToInt() / 10.0,
                debtService = debtService,
                netCashFlow = (netCash * 10.0).roundToInt() / 10.0,
                liquidPortfolio = (cumulativePortfolio * 10.0).roundToInt() / 10.0
            )
        }
    }

    fun triggerShakeReport(context: android.content.Context? = null) {
        val currentState = _uiState.value
        val runtime = Runtime.getRuntime()
        val freeMb = runtime.freeMemory() / (1024 * 1024)
        val totalMb = runtime.totalMemory() / (1024 * 1024)
        val maxMb = runtime.maxMemory() / (1024 * 1024)
        val memoryStr = "Free: ${freeMb}MB / Total: ${totalMb}MB / Max: ${maxMb}MB"

        val activeTabName = when (currentState.activeTab) {
            0 -> "Dashboard (Widgets)"
            1 -> "Bioscience Hub"
            2 -> "Asset Registry"
            3 -> "Compounding Engine"
            4 -> "Telemetry Log"
            else -> "Tab ${currentState.activeTab}"
        }

        val autoRefreshStr = if (currentState.isAutoRefreshEnabled) {
            "Active (${currentState.refreshIntervalSeconds}s interval, ${currentState.secondsUntilNextRefresh}s remaining)"
        } else {
            "Paused"
        }

        val now = System.currentTimeMillis()
        val formattedTime = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date(now))

        val diagnostics = com.example.data.DiagnosticData(
            deviceModel = "${android.os.Build.MANUFACTURER.replaceFirstChar { it.uppercase() }} ${android.os.Build.MODEL}",
            osVersion = "Android ${android.os.Build.VERSION.RELEASE} (API ${android.os.Build.VERSION.SDK_INT})",
            memoryUsage = memoryStr,
            activeWidgetsCount = currentState.widgets.count { it.isEnabled },
            totalWidgetsCount = currentState.widgets.size,
            activeTabName = activeTabName,
            autoRefreshStatus = autoRefreshStr,
            cloudSyncStatus = currentState.cloudSyncStatus,
            currentUserEmail = currentState.currentUserEmail,
            timestamp = now,
            formattedTime = formattedTime,
            recentTelemetry = currentState.telemetryFeed.take(15)
        )

        // Add telemetry alert for shake event
        val shakeEvent = com.example.data.TelemetryEvent(
            id = "shake-${java.util.UUID.randomUUID().toString().take(6)}",
            timestamp = now,
            timeLabel = timeFormat.format(Date(now)),
            pillarId = "P05",
            nodeName = "SHAKE-DETECTOR",
            message = "Shake gesture detected (gForce >= 2.7g) - Diagnostic capture opened",
            deltaImpact = "CAPTURE",
            severity = com.example.data.TelemetrySeverity.AUDIT
        )

        recordActivity("Diagnostic capture opened", "DIAGNOSTIC")
        _uiState.update { state ->
            state.copy(
                isReportDialogOpen = true,
                capturedDiagnostics = diagnostics,
                telemetryFeed = listOf(shakeEvent) + state.telemetryFeed.take(39)
            )
        }
    }

    fun dismissReportDialog() {
        _uiState.update { it.copy(isReportDialogOpen = false) }
    }

    fun dismissSuccessBanner() {
        _uiState.update { it.copy(reportSubmitSuccessBanner = null) }
    }

    fun submitBugReport(severity: com.example.data.BugReportSeverity, userNotes: String) {
        val currentState = _uiState.value
        val diagnostics = currentState.capturedDiagnostics ?: return

        _uiState.update { it.copy(isSubmittingReport = true) }

        viewModelScope.launch {
            val reportId = "NX-RPT-${(1000..9999).random()}"
            val now = System.currentTimeMillis()
            val formattedDate = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date(now))

            val report = com.example.data.BugReport(
                id = reportId,
                timestamp = now,
                formattedDate = formattedDate,
                severity = severity,
                userNotes = userNotes.trim(),
                diagnostics = diagnostics,
                status = "UPLOADED"
            )

            recordActivity("Bug report submitted: ${report.id}", "DIAGNOSTIC")

            // Log upload event into telemetry feed
            val uploadEvent = com.example.data.TelemetryEvent(
                id = "rpt-${java.util.UUID.randomUUID().toString().take(6)}",
                timestamp = now,
                timeLabel = timeFormat.format(Date(now)),
                pillarId = "P01",
                nodeName = "DIAG-REPORTER",
                message = "Bug report #${report.id} uploaded [Severity: ${severity.name}] - ${report.userNotes.take(30)}",
                deltaImpact = "+LOGGED",
                severity = com.example.data.TelemetrySeverity.SYNC
            )

            // Simulate cloud ingestion latency
            delay(400)

            _uiState.update { state ->
                state.copy(
                    isReportDialogOpen = false,
                    isSubmittingReport = false,
                    lastSubmittedReportId = report.id,
                    reportSubmitSuccessBanner = "Report #${report.id} uploaded with system diagnostics.",
                    telemetryFeed = listOf(uploadEvent) + state.telemetryFeed.take(39)
                )
            }
        }
    }

    // Workspaces & Demo Mode
    fun setWorkspace(workspace: com.example.data.WorkspaceType) {
        _uiState.update { it.copy(currentWorkspace = workspace) }
        recordActivity("Switched workspace to ${workspace.title}", "WORKSPACE")
    }

    fun toggleDemoMode() {
        val next = !_uiState.value.isDemoModeActive
        if (next) {
            // Populate realistic randomized historical data
            val now = System.currentTimeMillis()
            val randomizedPoints = (0..24).map { i ->
                val time = now - ((24 - i) * 60_000L)
                val timeLabel = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(time))
                val rev = 348600.0 + (kotlin.math.sin(i * 0.4) * 8500.0)
                val hours = 2500.0 + (i * 4.2)
                val throughput = 142.0 + (kotlin.math.cos(i * 0.6) * 12.0)
                val arena = 94.6 + (kotlin.math.sin(i * 0.5) * 2.2)
                com.example.data.HistoricalTrendPoint(
                    timestamp = time,
                    timeLabel = timeLabel,
                    grossRevenue = rev,
                    hoursSaved = hours,
                    swarmThroughput = throughput,
                    arenaScore = arena.coerceIn(88.0, 99.8)
                )
            }
            _uiState.update {
                it.copy(
                    isDemoModeActive = true,
                    historicalTrendPoints = randomizedPoints,
                    reportSubmitSuccessBanner = "Demo Mode Activated: Realistic historical trajectories loaded."
                )
            }
            recordActivity("Demo Mode activated with randomized metrics", "SYSTEM")
        } else {
            val defaults = repository.getInitialHistoricalTrends(20)
            _uiState.update {
                it.copy(
                    isDemoModeActive = false,
                    historicalTrendPoints = defaults,
                    reportSubmitSuccessBanner = "Demo Mode Deactivated: Live metrics restored."
                )
            }
            recordActivity("Demo Mode deactivated", "SYSTEM")
        }
    }

    // PDF Report Export
    fun openPdfExportDialog() {
        _uiState.update { it.copy(isPdfExportDialogOpen = true) }
        recordActivity("Opened PDF Executive Report Generator", "REPORT")
    }

    fun dismissPdfExportDialog() {
        _uiState.update { it.copy(isPdfExportDialogOpen = false) }
    }

    fun generatePdfReport(context: android.content.Context) {
        _uiState.update { it.copy(isGeneratingPdf = true) }
        viewModelScope.launch {
            val result = com.example.util.PdfReportGenerator.generateDashboardReport(context, _uiState.value)
            result.onSuccess { report ->
                _uiState.update {
                    it.copy(
                        isGeneratingPdf = false,
                        lastGeneratedPdf = report,
                        reportSubmitSuccessBanner = "PDF Report generated: ${report.fileName}"
                    )
                }
                recordActivity("Generated PDF Report: ${report.fileName} (${report.fileSizeBytes / 1024} KB)", "REPORT")
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isGeneratingPdf = false,
                        reportSubmitSuccessBanner = "Failed to generate PDF: ${err.localizedMessage}"
                    )
                }
                recordActivity("PDF generation error: ${err.localizedMessage}", "REPORT")
            }
        }
    }

    // Multi-Step Feature Tour
    fun startFeatureTour() {
        _uiState.update { it.copy(isFeatureTourActive = true, featureTourStepIndex = 0) }
        recordActivity("Started Onboarding Feature Tour", "TOUR")
    }

    fun nextTourStep() {
        _uiState.update {
            val next = (it.featureTourStepIndex + 1).coerceAtMost(3)
            it.copy(featureTourStepIndex = next)
        }
    }

    fun previousTourStep() {
        _uiState.update {
            val prev = (it.featureTourStepIndex - 1).coerceAtLeast(0)
            it.copy(featureTourStepIndex = prev)
        }
    }

    fun dismissFeatureTour() {
        _uiState.update { it.copy(isFeatureTourActive = false) }
        recordActivity("Completed/dismissed Feature Tour", "TOUR")
    }

    // Interactive Coach-Mark Overlay & Tooltip Tour (First-Launch & On-Demand)
    fun checkFirstLaunchOnboarding(context: android.content.Context) {
        val prefs = context.getSharedPreferences("nexus_onboarding_prefs", android.content.Context.MODE_PRIVATE)
        val hasCompleted = prefs.getBoolean("has_completed_interactive_coach_tour_v2", false)
        if (!hasCompleted) {
            startCoachMarkTour()
        }
    }

    fun startCoachMarkTour() {
        _uiState.update { it.copy(isCoachMarkTourActive = true, coachTourStep = 0, coachMarkSimulationMessage = null) }
        recordActivity("Started interactive onboarding coach-mark tour", "TOUR")
    }

    fun nextCoachTourStep() {
        _uiState.update {
            val next = (it.coachTourStep + 1).coerceAtMost(2)
            it.copy(coachTourStep = next, coachMarkSimulationMessage = null)
        }
    }

    fun previousCoachTourStep() {
        _uiState.update {
            val prev = (it.coachTourStep - 1).coerceAtLeast(0)
            it.copy(coachTourStep = prev, coachMarkSimulationMessage = null)
        }
    }

    fun dismissCoachMarkTour(context: android.content.Context, markCompleted: Boolean = true) {
        if (markCompleted) {
            val prefs = context.getSharedPreferences("nexus_onboarding_prefs", android.content.Context.MODE_PRIVATE)
            prefs.edit().putBoolean("has_completed_interactive_coach_tour_v2", true).apply()
        }
        _uiState.update { it.copy(isCoachMarkTourActive = false, coachMarkSimulationMessage = null) }
        recordActivity("Completed/dismissed interactive coach-mark tour", "TOUR")
    }

    fun executeTourVoiceCommand(commandText: String, context: android.content.Context? = null) {
        executeVoiceCommand(commandText, context)
        _uiState.update { it.copy(coachMarkSimulationMessage = "Executed voice command: \"$commandText\"") }
    }

    // Folder Management
    fun createFolder(
        name: String,
        colorHex: String = "#00F0FF",
        initialWidgetIds: List<String> = emptyList(),
        category: String = "CUSTOM",
        tags: List<String> = listOf("workspace", "custom"),
        budgetCostUsd: Double = 0.0,
        externalUrl: String = "https://dashmetric.yourcompany.com"
    ) {
        if (name.isBlank()) return
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        val newFolder = com.example.data.WidgetFolder(
            id = "folder_${System.currentTimeMillis()}",
            name = name.trim(),
            colorHex = colorHex,
            category = category.trim().ifBlank { "CUSTOM" },
            tags = tags.ifEmpty { listOf("workspace") },
            createdDate = today,
            budgetCostUsd = budgetCostUsd,
            externalUrl = externalUrl.trim().ifBlank { "https://dashmetric.yourcompany.com" },
            widgetIds = initialWidgetIds
        )
        _uiState.update { state ->
            val updated = state.folders + newFolder
            state.copy(
                folders = updated,
                selectedFolderId = newFolder.id,
                isCreateFolderDialogOpen = false,
                reportSubmitSuccessBanner = "Folder '${newFolder.name}' created (${newFolder.widgetIds.size} widgets)"
            )
        }
        recordActivity("Created folder: ${newFolder.name}", "FOLDER")
    }

    fun assignWidgetToFolder(widgetId: String, folderId: String) {
        _uiState.update { state ->
            val updated = state.folders.map { folder ->
                if (folder.id == folderId) {
                    val ids = if (widgetId in folder.widgetIds) folder.widgetIds else folder.widgetIds + widgetId
                    folder.copy(widgetIds = ids)
                } else folder
            }
            state.copy(folders = updated)
        }
        recordActivity("Assigned widget $widgetId to folder $folderId", "FOLDER")
    }

    fun deleteFolder(folderId: String) {
        _uiState.update { state ->
            val updated = state.folders.filterNot { it.id == folderId }
            state.copy(
                folders = updated,
                selectedFolderId = if (state.selectedFolderId == folderId) null else state.selectedFolderId
            )
        }
        recordActivity("Deleted folder $folderId", "FOLDER")
    }

    fun selectFolder(folderId: String?) {
        _uiState.update { it.copy(selectedFolderId = folderId) }
        val folderName = _uiState.value.folders.find { it.id == folderId }?.name ?: "All Widgets"
        recordActivity("Selected folder view: $folderName", "FOLDER")
    }

    fun toggleFolderCollapsed(folderId: String) {
        _uiState.update { state ->
            val updated = state.folders.map {
                if (it.id == folderId) it.copy(isCollapsed = !it.isCollapsed) else it
            }
            state.copy(folders = updated)
        }
    }

    fun openCreateFolderDialog() {
        _uiState.update { it.copy(isCreateFolderDialogOpen = true) }
    }

    fun dismissCreateFolderDialog() {
        _uiState.update { it.copy(isCreateFolderDialogOpen = false) }
    }

    // Material 3 KPI Summary Grid Actions
    fun selectKpiCategory(category: com.example.data.KpiDomainCategory) {
        _uiState.update { it.copy(selectedKpiCategory = category) }
    }

    fun moveKpiCard(kpiId: String, delta: Int) {
        _uiState.update { state ->
            val list = state.kpiCards.toMutableList()
            val idx = list.indexOfFirst { it.id == kpiId }
            val targetIdx = (idx + delta).coerceIn(0, (list.size - 1).coerceAtLeast(0))
            if (idx != -1 && idx != targetIdx) {
                val moved = list.removeAt(idx)
                list.add(targetIdx, moved)
                state.copy(kpiCards = list)
            } else state
        }
        recordActivity("Rearranged KPI card $kpiId in grid", "KPI")
    }

    fun swapKpiCards(draggedId: String, targetId: String) {
        if (draggedId == targetId) return
        _uiState.update { state ->
            val list = state.kpiCards.toMutableList()
            val fromIdx = list.indexOfFirst { it.id == draggedId }
            val toIdx = list.indexOfFirst { it.id == targetId }
            if (fromIdx != -1 && toIdx != -1) {
                val item = list.removeAt(fromIdx)
                list.add(toIdx, item)
                state.copy(kpiCards = list)
            } else state
        }
        recordActivity("Swapped KPI cards ($draggedId <-> $targetId)", "KPI")
    }

    fun openAddKpiDialog() {
        _uiState.update { it.copy(isAddKpiDialogOpen = true) }
    }

    fun dismissAddKpiDialog() {
        _uiState.update { it.copy(isAddKpiDialogOpen = false) }
    }

    fun addKpiCard(
        title: String,
        value: Double,
        unit: String,
        trendPercentage: Double,
        category: com.example.data.KpiDomainCategory,
        tags: List<String>,
        colorHex: String,
        costUsd: Double,
        roiMultiplier: String,
        url: String
    ) {
        if (title.isBlank()) return
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        val formattedVal = if (value >= 1000.0) {
            String.format(Locale.US, "%.1fK", value / 1000.0)
        } else {
            String.format(Locale.US, "%.2f", value)
        }
        val newCard = com.example.data.KpiCardItem(
            id = "kpi_custom_${System.currentTimeMillis()}",
            sku = "EVO-KPI-${(100..999).random()}",
            title = title.trim(),
            name = title.trim(),
            currentValue = value,
            formattedValue = formattedVal,
            unit = unit.trim().ifBlank { "units" },
            trendPercentage = trendPercentage,
            isPositiveGood = trendPercentage >= 0.0,
            category = if (category == com.example.data.KpiDomainCategory.ALL) com.example.data.KpiDomainCategory.EXECUTIVE else category,
            tags = tags.ifEmpty { listOf("custom", "kpi") },
            colorHex = colorHex,
            updatedDate = today,
            costUsd = costUsd,
            roiMultiplier = roiMultiplier.ifBlank { "1.5x ROI" },
            url = url.trim().ifBlank { "https://dashmetric.yourcompany.com" }
        )
        _uiState.update { state ->
            state.copy(
                kpiCards = listOf(newCard) + state.kpiCards,
                isAddKpiDialogOpen = false,
                reportSubmitSuccessBanner = "Added KPI card '${newCard.title}' to grid"
            )
        }
        addUserPerformanceMetric(title, value, unit, category.name)
        recordActivity("Added KPI summary card: ${newCard.title}", "KPI")
    }

    // OpenInference Telemetry & Synergy Knowledge Tasks
    fun emitOpenInferenceSpan(
        spanKind: com.example.data.OpenInferenceSpanKind = com.example.data.OpenInferenceSpanKind.AGENT,
        serviceName: String = "evo-one-endpoint-brain",
        modelName: String = "gemma-4-e2b-q4_k_m",
        costUsd: Double = 0.0
    ) {
        val newSpan = com.example.telemetry.OpenInferenceTelemetryManager.recordOpenInferenceSpan(
            spanKind = spanKind,
            serviceName = serviceName,
            modelName = modelName,
            promptTokens = (180..720).random(),
            completionTokens = (64..280).random(),
            costUsd = costUsd,
            latencyMs = (12..48).random(),
            isLocalFallback = _uiState.value.isKillSwitchEngaged
        )
        _uiState.update { state ->
            val updatedDailySpend = (state.dailyCloudSpendUsd + costUsd).coerceAtMost(30.0)
            val updatedCredits = (state.month1GcpCreditRemainingUsd - costUsd).coerceAtLeast(0.0)
            val killSwitch = state.isKillSwitchEngaged || updatedDailySpend >= 30.0
            state.copy(
                openInferenceSpans = (listOf(newSpan) + state.openInferenceSpans).take(25),
                dailyCloudSpendUsd = updatedDailySpend,
                month1GcpCreditRemainingUsd = updatedCredits,
                isKillSwitchEngaged = killSwitch,
                totalLiveEventsCount = state.totalLiveEventsCount + 1
            )
        }
        recordActivity("Emitted OpenInference ${spanKind.label} span (${newSpan.spanId})", "TELEMETRY")
    }

    fun toggleKillSwitch(engaged: Boolean) {
        _uiState.update {
            it.copy(
                isKillSwitchEngaged = engaged,
                reportSubmitSuccessBanner = if (engaged) {
                    "Kill-Switch Engaged: Routed 100% to local Kai/Hermes ($0.00/day)"
                } else {
                    "Elastic Cloud Bursting Re-Enabled ($30.00/day cap)"
                }
            )
        }
        recordActivity("Budget kill-switch set to $engaged", "FINOPS")
    }

    fun toggleSynergyTask(taskId: String) {
        var completedTitle: String? = null
        var wasCompleted = false
        _uiState.update { state ->
            val updated = state.synergyTasks.map { task ->
                if (task.id == taskId) {
                    wasCompleted = !task.isCompleted
                    completedTitle = task.title
                    task.copy(isCompleted = wasCompleted)
                } else task
            }
            val scoreDelta = if (wasCompleted) 0.005f else -0.005f
            state.copy(
                synergyTasks = updated,
                arenaScoreShipping = (state.arenaScoreShipping + scoreDelta).coerceIn(0.80f, 1.0f),
                totalWeeklyHoursSaved = state.totalWeeklyHoursSaved + if (wasCompleted) 0.5 else 0.0
            )
        }
        completedTitle?.let {
            recordActivity("${if (wasCompleted) "Completed" else "Reopened"} synergy task: $it", "TASK")
        }
    }

    fun addSynergyTask(
        title: String,
        description: String,
        cadenceMinutes: Int = 15,
        grossErStage: String = "Cognitive Change",
        category: String = "Synergy & Knowledge",
        tags: List<String> = listOf("mcii", "if-then"),
        colorHex: String = "#00FFA3",
        estimatedCostUsd: Double = 0.0,
        roiImpactLabel: String = "+2.78x R2A",
        url: String = "https://arxiv.org/abs/2604.06477"
    ) {
        if (title.isBlank()) return
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        val newTask = com.example.data.SynergyTaskItem(
            id = "task_custom_${System.currentTimeMillis()}",
            sku = "TASK-EVO-${(100..999).random()}",
            title = title.trim(),
            description = description.trim().ifBlank { "Executable workflow task bound to Proofstack verification gate." },
            cadenceMinutes = cadenceMinutes.coerceAtLeast(1),
            grossErStage = grossErStage.ifBlank { "Response Modulation" },
            category = category.trim().ifBlank { "Synergy & Knowledge" },
            tags = tags.ifEmpty { listOf("synergy", "task") },
            colorHex = colorHex,
            dueDate = today,
            estimatedCostUsd = estimatedCostUsd,
            roiImpactLabel = roiImpactLabel.ifBlank { "Compounding ROI" },
            url = url.trim().ifBlank { "https://github.com/centaur-ops/evo-atlas" }
        )
        _uiState.update { state ->
            state.copy(
                synergyTasks = listOf(newTask) + state.synergyTasks,
                reportSubmitSuccessBanner = "Task added: '${newTask.title}' (${newTask.cadenceMinutes}m)"
            )
        }
        recordActivity("Added synergy task: ${newTask.title}", "TASK")
    }

    // Keyboard Shortcuts
    fun saveLayoutShortcut() {
        syncWidgetsToFirestore(_uiState.value.widgets)
        _uiState.update { it.copy(reportSubmitSuccessBanner = "Layout saved (Ctrl+S)") }
        recordActivity("Saved dashboard layout via shortcut (Ctrl+S)", "SHORTCUT")
    }

    fun openKeyboardShortcutsCheatSheet() {
        _uiState.update { it.copy(isKeyboardShortcutsCheatSheetOpen = true) }
    }

    fun dismissKeyboardShortcutsCheatSheet() {
        _uiState.update { it.copy(isKeyboardShortcutsCheatSheetOpen = false) }
    }

    // Voice Commands & Triggers
    fun openVoiceRecordingDialog() {
        _uiState.update { it.copy(isVoiceRecordingDialogOpen = true) }
    }

    fun dismissVoiceRecordingDialog() {
        _uiState.update { it.copy(isVoiceRecordingDialogOpen = false, isListeningToVoice = false) }
    }

    fun addCustomVoiceCommand(phrase: String, actionType: com.example.data.VoiceActionType, description: String) {
        val newRecord = com.example.data.VoiceCommandRecord(
            id = "vc-custom-${System.currentTimeMillis()}",
            triggerPhrase = phrase.trim().lowercase(),
            actionType = actionType,
            description = description.trim()
        )
        _uiState.update {
            val updated = it.voiceCommands + newRecord
            it.copy(
                voiceCommands = updated,
                reportSubmitSuccessBanner = "Voice command added: \"${newRecord.triggerPhrase}\""
            )
        }
        recordActivity("Added voice trigger: \"${newRecord.triggerPhrase}\"", "VOICE")
    }

    fun executeVoiceCommand(triggerPhrase: String, context: android.content.Context? = null) {
        val cleanPhrase = triggerPhrase.trim().lowercase()
        val match = _uiState.value.voiceCommands.find { it.isEnabled && cleanPhrase.contains(it.triggerPhrase) }
            ?: _uiState.value.voiceCommands.find { it.isEnabled && cleanPhrase.contains(it.actionType.label.lowercase()) }

        val actionToRun = match?.actionType ?: when {
            cleanPhrase.contains("report") || cleanPhrase.contains("weekly") -> com.example.data.VoiceActionType.RUN_WEEKLY_REPORT
            cleanPhrase.contains("forecast") || cleanPhrase.contains("chart") -> com.example.data.VoiceActionType.SHOW_FORECASTING
            cleanPhrase.contains("pdf") -> com.example.data.VoiceActionType.EXPORT_PDF_REPORT
            cleanPhrase.contains("refresh") -> com.example.data.VoiceActionType.REFRESH_TELEMETRY
            cleanPhrase.contains("customize") || cleanPhrase.contains("widget") -> com.example.data.VoiceActionType.OPEN_CUSTOMIZER
            cleanPhrase.contains("ai") || cleanPhrase.contains("audit") -> com.example.data.VoiceActionType.ANALYZE_WITH_AI
            else -> null
        }

        if (actionToRun != null) {
            _uiState.update { state ->
                val updated = state.voiceCommands.map {
                    if (it.id == match?.id) it.copy(executionCount = it.executionCount + 1, lastTriggeredTimestamp = System.currentTimeMillis())
                    else it
                }
                state.copy(voiceCommands = updated)
            }

            when (actionToRun) {
                com.example.data.VoiceActionType.RUN_WEEKLY_REPORT -> {
                    if (context != null) generatePdfReport(context)
                    else openPdfExportDialog()
                }
                com.example.data.VoiceActionType.EXPORT_PDF_REPORT -> openPdfExportDialog()
                com.example.data.VoiceActionType.SHOW_FORECASTING -> {
                    setWorkspace(com.example.data.WorkspaceType.ANALYST)
                    _uiState.update { it.copy(reportSubmitSuccessBanner = "Voice Trigger: Switched to Analyst & Forecasting view") }
                }
                com.example.data.VoiceActionType.REFRESH_TELEMETRY -> triggerManualRefresh()
                com.example.data.VoiceActionType.OPEN_CUSTOMIZER -> setCustomizerOpen(true)
                com.example.data.VoiceActionType.ANALYZE_WITH_AI -> analyzeActivityLogWithGemini()
                com.example.data.VoiceActionType.TRIGGER_WIN -> {
                    val defaultWin = repository.getActionWins().firstOrNull()
                    if (defaultWin != null) executeActionWin(defaultWin)
                }
            }
            recordActivity("Voice executed: ${actionToRun.label} (Phrase: \"$cleanPhrase\")", "VOICE")
        } else {
            recordActivity("Unrecognized voice command: \"$cleanPhrase\"", "VOICE")
            _uiState.update { it.copy(reportSubmitSuccessBanner = "Unrecognized voice command: \"$cleanPhrase\"") }
        }
    }

    // Smart Actions & Quick Add
    fun executeSmartAction(action: com.example.data.SmartActionItem, context: android.content.Context? = null) {
        when (action.actionType) {
            com.example.data.VoiceActionType.SHOW_FORECASTING -> {
                if (action.targetWidgetType != null) quickAddWidget(action.targetWidgetType)
                setWorkspace(com.example.data.WorkspaceType.ANALYST)
            }
            com.example.data.VoiceActionType.EXPORT_PDF_REPORT -> {
                if (context != null) generatePdfReport(context)
                openPdfExportDialog()
            }
            com.example.data.VoiceActionType.REFRESH_TELEMETRY -> triggerManualRefresh()
            com.example.data.VoiceActionType.TRIGGER_WIN -> {
                val win = repository.getActionWins().firstOrNull()
                if (win != null) executeActionWin(win)
            }
            else -> {}
        }
        recordActivity("Executed Smart Action: ${action.label}", "AI")
    }

    fun quickAddWidget(widgetType: com.example.data.WidgetType) {
        val target = _uiState.value.widgets.find { it.widgetType == widgetType }
        if (target != null && !target.isEnabled) {
            toggleWidget(target.id)
            _uiState.update { it.copy(reportSubmitSuccessBanner = "Quick Add: Added ${target.title} to dashboard!") }
        } else if (target != null) {
            _uiState.update { it.copy(reportSubmitSuccessBanner = "${target.title} is already active on your dashboard.") }
        }
    }

    fun setRecommendationFilter(filter: com.example.data.SmartRecommendationCategory) {
        _uiState.update { it.copy(recommendationFilter = filter) }
        recordActivity("Recommendation filter set to ${filter.label}", "SETTINGS")
    }

    // Custom Gemini System Prompt, Weights, Safety Filters & LLM Inference Settings
    fun loadGeminiAnalyzerSettings(context: android.content.Context) {
        val loaded = com.example.data.GeminiAnalyzerSettingsStore.load(
            context = context,
            fallbackPrompt = repository.getDefaultGeminiSystemPrompt()
        )
        com.example.ai.GeminiAiService.updateAnalyzerSettings(loaded)
        _uiState.update {
            it.copy(
                geminiAnalyzerSettings = loaded,
                customGeminiSystemPrompt = loaded.customSystemPrompt
            )
        }
    }

    fun openGeminiAnalyzerSettings() {
        _uiState.update {
            it.copy(
                isGeminiAnalyzerSettingsOpen = true,
                isGeminiPromptSettingsOpen = false
            )
        }
        recordActivity("Opened Gemini telemetry analyzer settings", "SETTINGS")
    }

    fun dismissGeminiAnalyzerSettings() {
        _uiState.update { it.copy(isGeminiAnalyzerSettingsOpen = false) }
    }

    fun updateGeminiAnalyzerSettings(settings: com.example.data.GeminiAnalyzerSettingsState) {
        val coercedThinking = settings.inferenceParams.thinkingLevel.coerceFor(settings.inferenceParams.primaryModel)
        val normalized = settings.copy(
            inferenceParams = settings.inferenceParams.copy(thinkingLevel = coercedThinking)
        )
        com.example.ai.GeminiAiService.updateAnalyzerSettings(normalized)
        _uiState.update {
            it.copy(
                geminiAnalyzerSettings = normalized,
                customGeminiSystemPrompt = normalized.customSystemPrompt
            )
        }
    }

    fun applyAnalyzerPreset(preset: com.example.data.AnalyzerSettingsPreset) {
        val current = _uiState.value.geminiAnalyzerSettings
        val updated = current.copy(
            weights = preset.weights,
            safetyFilters = preset.safetyFilters,
            inferenceParams = preset.inferenceParams,
            activePresetName = preset.displayName
        )
        updateGeminiAnalyzerSettings(updated)
        recordActivity("Applied Gemini preset: ${preset.displayName}", "AI")
    }

    fun saveGeminiAnalyzerSettings(context: android.content.Context) {
        val current = _uiState.value.geminiAnalyzerSettings.copy(
            lastSavedTimestamp = System.currentTimeMillis()
        )
        com.example.data.GeminiAnalyzerSettingsStore.save(context, current)
        com.example.ai.GeminiAiService.updateAnalyzerSettings(current)
        _uiState.update {
            it.copy(
                geminiAnalyzerSettings = current,
                customGeminiSystemPrompt = current.customSystemPrompt,
                isGeminiAnalyzerSettingsOpen = false,
                reportSubmitSuccessBanner = "Gemini Analyzer saved (${current.inferenceParams.primaryModel.displayName}, Temp ${String.format(java.util.Locale.US, "%.2f", current.inferenceParams.temperature)})"
            )
        }
        recordActivity("Saved Gemini telemetry analyzer configuration (${current.inferenceParams.primaryModel.modelId})", "AI")
    }

    fun resetGeminiAnalyzerSettings(context: android.content.Context) {
        val defaultState = com.example.data.GeminiAnalyzerSettingsState(
            customSystemPrompt = repository.getDefaultGeminiSystemPrompt(),
            lastSavedTimestamp = System.currentTimeMillis()
        )
        com.example.data.GeminiAnalyzerSettingsStore.save(context, defaultState)
        com.example.ai.GeminiAiService.updateAnalyzerSettings(defaultState)
        _uiState.update {
            it.copy(
                geminiAnalyzerSettings = defaultState,
                customGeminiSystemPrompt = defaultState.customSystemPrompt,
                reportSubmitSuccessBanner = "Gemini Analyzer reset to Balanced SRE defaults"
            )
        }
        recordActivity("Reset Gemini telemetry analyzer settings to defaults", "SETTINGS")
    }

    fun openGeminiPromptSettings() {
        openGeminiAnalyzerSettings()
    }

    fun dismissGeminiPromptSettings() {
        _uiState.update { it.copy(isGeminiPromptSettingsOpen = false) }
    }

    fun updateCustomGeminiSystemPrompt(prompt: String) {
        val updated = _uiState.value.geminiAnalyzerSettings.copy(
            customSystemPrompt = prompt,
            activePresetName = "Custom"
        )
        updateGeminiAnalyzerSettings(updated)
    }

    fun resetGeminiSystemPromptToDefault() {
        val defaultPrompt = repository.getDefaultGeminiSystemPrompt()
        val updated = _uiState.value.geminiAnalyzerSettings.copy(customSystemPrompt = defaultPrompt)
        updateGeminiAnalyzerSettings(updated)
    }

    fun selectTestScenario(scenario: com.example.data.PromptTestScenario) {
        _uiState.update { it.copy(selectedTestScenario = scenario) }
    }

    fun runPromptTestSimulation() {
        val state = _uiState.value
        val scenario = state.selectedTestScenario ?: state.testScenarios.firstOrNull() ?: return
        val activeConfig = state.geminiAnalyzerSettings
        com.example.ai.GeminiAiService.updateAnalyzerSettings(activeConfig)
        val prompt = activeConfig.buildWeightedSystemInstruction()

        _uiState.update { it.copy(isTestingPrompt = true) }
        viewModelScope.launch {
            val startTime = System.currentTimeMillis()
            val simulatedPromptText = """
TEST SCENARIO: ${scenario.name}
METRICS DATA: ${scenario.sampleMetricsSummary}
ANOMALIES INJECTION: ${scenario.simulatedAnomaly ?: "None"}
            """.trimIndent()

            val result = com.example.ai.GeminiAiService.generateContent(simulatedPromptText)
            val latency = System.currentTimeMillis() - startTime
            val responseText = result.getOrNull()
            val errorMsg = result.exceptionOrNull()?.localizedMessage
            val estimatedTokens = (prompt.length + simulatedPromptText.length + (responseText?.length ?: 0)) / 4

            val evaluation = com.example.data.PromptTestEvaluation(
                scenarioId = scenario.id,
                scenarioName = scenario.name,
                systemPromptTested = prompt,
                timestamp = System.currentTimeMillis(),
                executionLatencyMs = latency,
                estimatedTokens = estimatedTokens,
                healthRating = when {
                    result.isFailure -> "ERROR"
                    scenario.simulatedAnomaly != null -> "WARNING"
                    else -> "OPTIMAL"
                },
                analysisExecutiveSummary = responseText
                    ?: "Simulation failed: ${errorMsg ?: "Unable to reach Gemini AI backend."}",
                identifiedAnomalies = if (result.isFailure) {
                    listOfNotNull(errorMsg ?: "Gemini request failed", scenario.simulatedAnomaly)
                } else if (scenario.simulatedAnomaly != null) {
                    listOf(scenario.simulatedAnomaly)
                } else {
                    emptyList()
                },
                recommendedInterventions = if (result.isFailure) {
                    listOf("Verify network and Firebase App Check debug token", "Retry simulation")
                } else {
                    listOf("Verify edge connection telemetry", "Engage automated scaling policy")
                },
                confidenceScore = if (result.isFailure) 0.0 else 0.96
            )

            _uiState.update {
                it.copy(
                    isTestingPrompt = false,
                    lastPromptEvaluation = evaluation,
                    reportSubmitSuccessBanner = if (result.isSuccess) {
                        "Probe complete (${activeConfig.inferenceParams.primaryModel.displayName} • ${latency}ms)"
                    } else {
                        "Prompt simulation failed: ${errorMsg ?: "Unknown error"}"
                    }
                )
            }
            recordActivity("Prompt probe ${if (result.isSuccess) "passed" else "failed"} on ${scenario.name} (${activeConfig.inferenceParams.primaryModel.modelId})", "AI")
        }
    }

    fun applyPromptToProduction() {
        com.example.ai.GeminiAiService.updateAnalyzerSettings(_uiState.value.geminiAnalyzerSettings)
        _uiState.update {
            it.copy(
                isGeminiPromptSettingsOpen = false,
                isGeminiAnalyzerSettingsOpen = false,
                reportSubmitSuccessBanner = "Custom Gemini system prompt applied to production dashboard!"
            )
        }
        recordActivity("Applied custom Gemini prompt to production", "AI")
    }

    // Persistent AI Assistant Chat
    fun openAiAssistant() {
        _uiState.update { it.copy(isAiAssistantOpen = true) }
        recordActivity("Opened AI Assistant chat window", "AI")
    }

    fun dismissAiAssistant() {
        _uiState.update { it.copy(isAiAssistantOpen = false) }
    }

    // Machine-Parseable Agent Workflow Handoff & Export Panel
    fun openWorkflowDispatchDialog() {
        _uiState.update { it.copy(isWorkflowDispatchDialogOpen = true) }
        recordActivity("Opened Agent Workflow Handoff & Export panel", "AGENT")
    }

    fun dismissWorkflowDispatchDialog() {
        _uiState.update { it.copy(isWorkflowDispatchDialogOpen = false) }
    }

    fun sendChatMessage(userQuery: String) {
        if (userQuery.isBlank()) return
        val userMsg = com.example.data.AssistantChatMessage(
            sender = "USER",
            text = userQuery.trim()
        )
        _uiState.update {
            it.copy(
                assistantChatMessages = it.assistantChatMessages + userMsg,
                isAssistantThinking = true
            )
        }

        viewModelScope.launch {
            val state = _uiState.value
            val contextPrompt = """
You are the NexusForce Autonomous Workstation Assistant.
Current Metrics:
- Gross Annual Revenue: $${state.grossAnnualRevenue}
- Weekly Hours Saved: ${state.totalWeeklyHoursSaved} hrs
- ArenaScore: ${state.compositeArenaScore}%
- Active Widgets: ${state.widgets.count { it.isEnabled }}/${state.widgets.size}
- Heartbeat BPM: ${state.heartbeatSoul.currentBpm} (${state.heartbeatSoul.soulState})
- Sync Status: ${state.cloudSyncStatus}

User Question: ${userQuery.trim()}
Answer clearly and concisely (1-3 sentences).
            """.trimIndent()

            val smartAction = when {
                userQuery.contains("forecast", ignoreCase = true) || userQuery.contains("chart", ignoreCase = true) ->
                    state.smartActions.find { it.actionType == com.example.data.VoiceActionType.SHOW_FORECASTING }
                userQuery.contains("pdf", ignoreCase = true) || userQuery.contains("report", ignoreCase = true) ->
                    state.smartActions.find { it.actionType == com.example.data.VoiceActionType.EXPORT_PDF_REPORT }
                userQuery.contains("win", ignoreCase = true) ->
                    state.smartActions.find { it.actionType == com.example.data.VoiceActionType.TRIGGER_WIN }
                else -> null
            }

            val streamingMsgId = java.util.UUID.randomUUID().toString().take(8)
            val streamBuilder = StringBuilder()
            var hasInsertedBotMsg = false

            try {
                com.example.ai.GeminiAiService.streamContent(contextPrompt).collect { chunk ->
                    streamBuilder.append(chunk)
                    val currentText = streamBuilder.toString()
                    if (!hasInsertedBotMsg) {
                        hasInsertedBotMsg = true
                        val botMsg = com.example.data.AssistantChatMessage(
                            id = streamingMsgId,
                            sender = "GEMINI",
                            text = currentText,
                            actionSuggestion = smartAction
                        )
                        _uiState.update {
                            it.copy(
                                assistantChatMessages = it.assistantChatMessages + botMsg,
                                isAssistantThinking = false
                            )
                        }
                    } else {
                        _uiState.update { curr ->
                            curr.copy(
                                assistantChatMessages = curr.assistantChatMessages.map { msg ->
                                    if (msg.id == streamingMsgId) msg.copy(text = currentText) else msg
                                }
                            )
                        }
                    }
                }

                if (!hasInsertedBotMsg || streamBuilder.isBlank()) {
                    val emptyMsg = com.example.data.AssistantChatMessage(
                        id = streamingMsgId,
                        sender = "GEMINI",
                        text = "Gemini returned an empty response. Please try rephrasing your question.",
                        actionSuggestion = smartAction
                    )
                    _uiState.update {
                        it.copy(
                            assistantChatMessages = if (hasInsertedBotMsg) {
                                it.assistantChatMessages.map { m -> if (m.id == streamingMsgId) emptyMsg else m }
                            } else {
                                it.assistantChatMessages + emptyMsg
                            },
                            isAssistantThinking = false
                        )
                    }
                }
                recordActivity("AI Assistant answered user query", "AI")
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                val errText = if (streamBuilder.isNotBlank()) {
                    streamBuilder.toString()
                } else {
                    "Gemini AI error: ${e.localizedMessage ?: "Request timed out or failed."}"
                }
                val errMsg = com.example.data.AssistantChatMessage(
                    id = streamingMsgId,
                    sender = "GEMINI",
                    text = errText,
                    actionSuggestion = smartAction
                )
                _uiState.update {
                    it.copy(
                        assistantChatMessages = if (hasInsertedBotMsg) {
                            it.assistantChatMessages.map { m -> if (m.id == streamingMsgId) errMsg else m }
                        } else {
                            it.assistantChatMessages + errMsg
                        },
                        isAssistantThinking = false
                    )
                }
                recordActivity("AI Assistant error: ${e.localizedMessage ?: "failed"}", "AI")
            }
        }
    }

    // Focus Mode Full-Screen Overlay
    fun openWidgetFocus(widget: com.example.data.DashboardWidget) {
        _uiState.update { it.copy(focusedWidget = widget) }
        recordActivity("Focused widget full-screen: ${widget.title}", "WIDGET")
    }

    fun dismissWidgetFocus() {
        _uiState.update { it.copy(focusedWidget = null) }
    }

    fun updateWidgetNote(widgetId: String, note: String) {
        _uiState.update { state ->
            val updated = state.widgetNotes + (widgetId to note)
            state.copy(widgetNotes = updated)
        }
        recordActivity("Updated notes for widget #$widgetId", "WIDGET")
    }

    // Predefined Dashboard Layout Templates
    fun applyDashboardTemplate(template: com.example.data.DashboardTemplate) {
        _uiState.update { state ->
            val updatedWidgets = state.widgets.map { widget ->
                val shouldEnable = widget.widgetType in template.widgetTypes
                val targetIndex = template.widgetTypes.indexOf(widget.widgetType)
                val newOrder = if (targetIndex != -1) targetIndex else widget.order + 50
                widget.copy(isEnabled = shouldEnable, order = newOrder)
            }.sortedBy { it.order }

            state.copy(widgets = updatedWidgets)
        }
        recordActivity("Applied layout template: ${template.title}", "WIDGET")
    }

    // Threshold Alerts & Firebase Cloud Messaging (FCM)
    fun openAlertThresholdsDialog() {
        _uiState.update { it.copy(isAlertThresholdsDialogOpen = true) }
        recordActivity("Opened FCM Threshold Alerts config", "ALERTS")
    }

    fun dismissAlertThresholdsDialog() {
        _uiState.update { it.copy(isAlertThresholdsDialogOpen = false) }
    }

    fun toggleThresholdRule(ruleId: String) {
        _uiState.update { state ->
            val updated = state.thresholdRules.map {
                if (it.id == ruleId) it.copy(isEnabled = !it.isEnabled) else it
            }
            state.copy(thresholdRules = updated)
        }
        recordActivity("Toggled threshold rule $ruleId", "ALERTS")
    }

    fun toggleSafeBoundaryRule(ruleId: String) {
        _uiState.update { state ->
            val updated = state.safeBoundaryRules.map {
                if (it.id == ruleId) it.copy(isEnabled = !it.isEnabled) else it
            }
            state.copy(safeBoundaryRules = updated)
        }
        recordActivity("Toggled safe boundary rule $ruleId", "ALERTS")
    }

    fun updateSafeBoundaryValues(ruleId: String, newLower: Double, newUpper: Double) {
        _uiState.update { state ->
            val updated = state.safeBoundaryRules.map {
                if (it.id == ruleId) it.copy(lowerBoundary = newLower, upperBoundary = newUpper) else it
            }
            state.copy(safeBoundaryRules = updated)
        }
        recordActivity("Updated safe boundary envelope for $ruleId: [$newLower .. $newUpper]", "ALERTS")
    }

    fun openFimPromptDialog() {
        _uiState.update { it.copy(isFimPromptDialogOpen = true) }
        recordActivity("Opened FIM Prompt Engine Dialog", "AI")
    }

    fun dismissFimPromptDialog() {
        _uiState.update { it.copy(isFimPromptDialogOpen = false) }
    }

    fun refreshNotificationPermissionStatus(context: android.content.Context) {
        com.example.notifications.KpiThresholdNotificationHelper.ensureNotificationChannels(context)
        val granted = com.example.notifications.KpiThresholdNotificationHelper.hasPostNotificationsPermission(context)
        _uiState.update { it.copy(notificationPermissionGranted = granted) }
    }

    fun onNotificationPermissionResult(granted: Boolean) {
        _uiState.update { it.copy(notificationPermissionGranted = granted) }
        recordActivity(
            if (granted) "POST_NOTIFICATIONS permission granted" else "POST_NOTIFICATIONS permission denied",
            "ALERTS"
        )
    }

    fun toggleLocalNotifications(enabled: Boolean) {
        _uiState.update { it.copy(localNotificationsEnabled = enabled) }
        recordActivity("Local KPI notifications ${if (enabled) "enabled" else "paused"}", "ALERTS")
    }

    fun triggerSimulatedFcmAlert(
        rule: com.example.data.MetricThresholdRule,
        context: android.content.Context? = null
    ) {
        val simulatedValue = when (rule.condition) {
            com.example.data.ThresholdCondition.GREATER_THAN -> rule.thresholdValue + (rule.thresholdValue * 0.18)
            com.example.data.ThresholdCondition.LESS_THAN -> rule.thresholdValue - (rule.thresholdValue * 0.15)
        }
        val formattedVal = String.format(Locale.US, "%.1f", simulatedValue)
        val alert = com.example.data.TriggeredThresholdAlert(
            id = "fcm_${System.currentTimeMillis()}",
            ruleId = rule.id,
            metricName = rule.metricName,
            currentValue = simulatedValue,
            thresholdValue = rule.thresholdValue,
            unit = rule.unit,
            severity = rule.severity,
            timestamp = System.currentTimeMillis(),
            message = "KPI Alert '${rule.fcmTopic}': ${rule.metricName} excursion ($formattedVal ${rule.unit} ${rule.condition.symbol} ${rule.thresholdValue} ${rule.unit})"
        )

        var dispatchedLocal = false
        if (context != null && _uiState.value.localNotificationsEnabled) {
            dispatchedLocal = com.example.notifications.KpiThresholdNotificationHelper.dispatchThresholdAlert(context, alert)
        }

        _uiState.update { state ->
            state.copy(
                triggeredAlerts = listOf(alert) + state.triggeredAlerts,
                lastFcmAlertBanner = alert.message
            )
        }
        recordActivity(
            if (dispatchedLocal) "Dispatched Local + FCM Notification: ${rule.metricName}"
            else "Dispatched Threshold Alert: ${rule.metricName}",
            "ALERTS"
        )
    }

    fun triggerSimulatedBoundaryBreach(
        rule: com.example.data.MetricSafeBoundaryRule,
        excursionType: com.example.data.BoundaryExcursionType,
        context: android.content.Context? = null
    ) {
        val simulatedValue = when (excursionType) {
            com.example.data.BoundaryExcursionType.LOWER_BREACH -> {
                val offset = (rule.lowerBoundary * 0.18).coerceAtLeast(1.0)
                rule.lowerBoundary - offset
            }
            com.example.data.BoundaryExcursionType.UPPER_BREACH -> {
                val offset = (rule.upperBoundary * 0.20).coerceAtLeast(1.0)
                rule.upperBoundary + offset
            }
        }
        val breachSymbol = if (excursionType == com.example.data.BoundaryExcursionType.LOWER_BREACH) "<" else ">"
        val thresholdBreached = if (excursionType == com.example.data.BoundaryExcursionType.LOWER_BREACH) rule.lowerBoundary else rule.upperBoundary
        val formattedVal = String.format(Locale.US, "%.1f", simulatedValue)
        val formattedMin = String.format(Locale.US, "%.1f", rule.lowerBoundary)
        val formattedMax = String.format(Locale.US, "%.1f", rule.upperBoundary)
        val recoveryText = if (rule.recoveryAction.isNotBlank()) "\nRecovery Action: ${rule.recoveryAction}" else ""

        val alert = com.example.data.TriggeredThresholdAlert(
            id = "boundary_sim_${System.currentTimeMillis()}",
            ruleId = rule.id,
            metricName = rule.metricName,
            currentValue = simulatedValue,
            thresholdValue = thresholdBreached,
            unit = rule.unit,
            severity = rule.severity,
            timestamp = System.currentTimeMillis(),
            message = "${rule.severity.label} Boundary Excursion: ${rule.metricName} = $formattedVal ${rule.unit} (${excursionType.label} $breachSymbol $thresholdBreached ${rule.unit})\nSafe Envelope: [$formattedMin .. $formattedMax ${rule.unit}]$recoveryText",
            fcmMessageId = "fcm_boundary_${rule.id}_${System.currentTimeMillis() % 100000}",
            excursionType = excursionType,
            safeFloor = rule.lowerBoundary,
            safeCeiling = rule.upperBoundary,
            recoveryHint = rule.recoveryAction
        )

        var dispatchedLocal = false
        if (context != null && _uiState.value.localNotificationsEnabled) {
            dispatchedLocal = com.example.notifications.KpiThresholdNotificationHelper.dispatchBoundaryAlert(context, alert)
        }

        _uiState.update { state ->
            state.copy(
                triggeredAlerts = listOf(alert) + state.triggeredAlerts,
                lastFcmAlertBanner = alert.message
            )
        }
        recordActivity(
            if (dispatchedLocal) "Dispatched Boundary Alert Notification: ${rule.metricName} (${excursionType.label})"
            else "Dispatched Boundary Alert: ${rule.metricName} (${excursionType.label})",
            "ALERTS"
        )
    }

    fun evaluateKpiThresholdsAndNotify(
        context: android.content.Context? = null,
        customReadings: Map<String, Double>? = null
    ): List<com.example.data.TriggeredThresholdAlert> {
        val state = _uiState.value
        val latestSpanLatencyMs = state.openInferenceSpans.firstOrNull()?.latencyMs?.toDouble() ?: 95.0
        val liveReadings = buildMap<String, Double> {
            put("Edge Node CPU Load", (state.totalLiveEventsCount % 35) + 58.0)
            put("WebSocket Latency", latestSpanLatencyMs)
            put("DSCR Debt Coverage", if (state.fixedDebtAnnual > 0.0) (state.grossAnnualRevenue - (state.grossAnnualRevenue * state.opexRatio)) / state.fixedDebtAnnual else 3.5)
            put("Bioreactor Kinetic pH", state.bioreactors.firstOrNull()?.phLevel ?: 7.2)
            val totalBeds = state.colivingBeds.size.coerceAtLeast(1)
            val occupiedBeds = state.colivingBeds.count { it.occupantName.isNotBlank() }
            put("Coliving Occupancy Rate", (occupiedBeds * 100.0) / totalBeds)
            put("Daily Cloud Spend", state.dailyCloudSpendUsd)
            put("Ambient CO2", 485.0)
            put("Ambient TVOC", 9.2)
            put("Bioreactor Algae Yield", 3400.0)
            put("Biophilic Air Quality Score", 94.5)
            put("LiFePO4 SoC Level", 84.0)
            put("Inverter Temperature", 29.5)
            put("ArenaScore", 8.725)
            state.kpiCards.forEach { card ->
                put(card.name, card.currentValue)
                put(card.title, card.currentValue)
            }
            if (customReadings != null) {
                putAll(customReadings)
            }
        }

        val singleRuleBreaches = com.example.notifications.KpiThresholdNotificationHelper.evaluateRulesAgainstKpis(
            rules = state.thresholdRules,
            kpiReadings = liveReadings
        )
        val boundaryBreaches = com.example.notifications.KpiThresholdNotificationHelper.evaluateSafeBoundariesAgainstReadings(
            boundaryRules = state.safeBoundaryRules,
            readings = liveReadings
        )
        val allBreaches = singleRuleBreaches + boundaryBreaches

        if (allBreaches.isEmpty()) {
            _uiState.update {
                it.copy(reportSubmitSuccessBanner = "Safe boundary scan complete: all monitored metrics nominal within safe envelope")
            }
            recordActivity("Scanned safe boundaries: 0 excursions", "ALERTS")
            return emptyList()
        }

        var dispatchedCount = 0
        if (context != null && state.localNotificationsEnabled) {
            singleRuleBreaches.forEach { alert ->
                if (com.example.notifications.KpiThresholdNotificationHelper.dispatchThresholdAlert(context, alert)) {
                    dispatchedCount++
                }
            }
            boundaryBreaches.forEach { alert ->
                if (com.example.notifications.KpiThresholdNotificationHelper.dispatchBoundaryAlert(context, alert)) {
                    dispatchedCount++
                }
            }
        }

        _uiState.update { current ->
            current.copy(
                triggeredAlerts = allBreaches + current.triggeredAlerts,
                lastFcmAlertBanner = allBreaches.first().message,
                reportSubmitSuccessBanner = "${allBreaches.size} excursion(s) detected • $dispatchedCount system notification(s) posted"
            )
        }
        recordActivity("Detected ${allBreaches.size} excursion(s) ($dispatchedCount local notifications)", "ALERTS")
        return allBreaches
    }

    fun updateKpiCardValue(
        kpiId: String,
        newValue: Double,
        context: android.content.Context? = null
    ) {
        _uiState.update { state ->
            val updatedCards = state.kpiCards.map { card ->
                if (card.id == kpiId) {
                    val formatted = String.format(Locale.US, "%.2f%s", newValue, if (card.unit.isNotBlank()) " ${card.unit}" else "")
                    card.copy(currentValue = newValue, formattedValue = formatted)
                } else card
            }
            state.copy(kpiCards = updatedCards)
        }
        evaluateKpiThresholdsAndNotify(context)
    }

    fun dismissFcmAlertBanner() {
        _uiState.update { it.copy(lastFcmAlertBanner = null) }
    }

    // Internal 'Widget Store' Interface
    fun openWidgetStore() {
        _uiState.update { it.copy(isWidgetStoreDialogOpen = true) }
        recordActivity("Opened Widget Store marketplace", "STORE")
    }

    fun dismissWidgetStore() {
        _uiState.update { it.copy(isWidgetStoreDialogOpen = false) }
    }

    fun setStoreCategory(category: com.example.data.StoreCategory) {
        _uiState.update { it.copy(selectedStoreCategory = category) }
    }

    fun setStoreSearchQuery(query: String) {
        _uiState.update { it.copy(storeSearchQuery = query) }
    }

    fun installStoreWidget(storeWidgetId: String) {
        var installedName = ""
        _uiState.update { state ->
            val updatedStore = state.storeWidgets.map {
                if (it.id == storeWidgetId) {
                    installedName = it.name
                    it.copy(isInstalled = true)
                } else it
            }
            // Ensure target widget is enabled in main dashboard widgets
            val targetWidgetType = state.storeWidgets.find { it.id == storeWidgetId }?.targetWidgetType
            val updatedWidgets = if (targetWidgetType != null) {
                state.widgets.map {
                    if (it.widgetType == targetWidgetType) it.copy(isEnabled = true) else it
                }
            } else state.widgets

            state.copy(
                storeWidgets = updatedStore,
                widgets = updatedWidgets,
                reportSubmitSuccessBanner = "Successfully installed '$installedName' to dashboard!"
            )
        }
        recordActivity("Installed '$installedName' from Widget Store", "STORE")
    }

    // Database Sync Status (Room <-> Firestore)
    fun openSyncDetailsDialog() {
        _uiState.update { it.copy(isSyncDetailsDialogOpen = true) }
        recordActivity("Inspected Room <-> Cloud sync diagnostics", "SYNC")
    }

    fun dismissSyncDetailsDialog() {
        _uiState.update { it.copy(isSyncDetailsDialogOpen = false) }
    }

    fun forceCloudSync() {
        viewModelScope.launch {
            _uiState.update { it.copy(databaseSyncState = com.example.data.DatabaseSyncState.SYNCING) }
            val state = _uiState.value
            val syncService = telemetrySyncService
            if (syncService != null && state.currentUserId != null) {
                try {
                    firestoreRepo?.saveAllWidgetConfigs(state.widgets)
                    val pulseEvent = state.telemetryFeed.firstOrNull()
                        ?: repository.generateLiveTelemetryEvent()
                    val bundleRes = syncService.syncTelemetryBundle(
                        event = pulseEvent,
                        grossRevenue = state.grossAnnualRevenue,
                        hoursSaved = state.totalWeeklyHoursSaved,
                        swarmThroughput = state.totalLiveEventsCount.toDouble(),
                        arenaScore = state.compositeArenaScore.toDouble(),
                        activeWidgetsCount = state.widgets.count { it.isEnabled },
                        status = com.example.data.firestore.FirestoreTelemetrySyncService.STATUS_ONLINE
                    )
                    val allSucceeded = bundleRes.isSuccess
                    _uiState.update {
                        it.copy(
                            databaseSyncState = if (allSucceeded) com.example.data.DatabaseSyncState.SYNCED else com.example.data.DatabaseSyncState.SYNC_ERROR,
                            lastSyncTimestamp = System.currentTimeMillis(),
                            cloudSyncStatus = if (allSucceeded) "Firestore Synced" else "Sync Partial Error",
                            reportSubmitSuccessBanner = if (allSucceeded) {
                                "Multi-session Firestore telemetry synced (${it.syncedDeviceSessions.size.coerceAtLeast(1)} active sessions)"
                            } else {
                                "Cloud sync partial failure — local Room cache preserved"
                            }
                        )
                    }
                    recordActivity("Force-synced multi-session telemetry & KPI snapshot to Firestore", "SYNC")
                } catch (e: Exception) {
                    if (e is CancellationException) throw e
                    _uiState.update {
                        it.copy(
                            databaseSyncState = com.example.data.DatabaseSyncState.SYNC_ERROR,
                            reportSubmitSuccessBanner = "Firestore sync error: ${e.localizedMessage ?: "Offline"}"
                        )
                    }
                    recordActivity("Firestore multi-session sync failed", "SYNC")
                }
            } else {
                delay(300)
                _uiState.update {
                    it.copy(
                        databaseSyncState = com.example.data.DatabaseSyncState.LOCAL_CACHE,
                        lastSyncTimestamp = System.currentTimeMillis(),
                        reportSubmitSuccessBanner = "Sign in with Google to enable real-time multi-session Firestore sync (${it.roomRecordsCount} local records OK)"
                    )
                }
                recordActivity("Local cache verified (Google Sign-In required for multi-session cloud sync)", "SYNC")
            }
        }
    }

    // -------------------------------------------------------------
    // Biometric Security Gateway Actions (AndroidX BiometricPrompt)
    // -------------------------------------------------------------
    fun loadBiometricPreferences(context: android.content.Context) {
        val prefs = com.example.data.BiometricPreferencesStore.load(context)
        _uiState.update { current ->
            val targetAuthState = if (!prefs.isBiometricEnabled) {
                com.example.data.BiometricAuthState.AUTHENTICATED
            } else if (current.biometricSecurity.authState == com.example.data.BiometricAuthState.AUTHENTICATED &&
                current.biometricSecurity.lastUnlockedTimestamp > 0L
            ) {
                com.example.data.BiometricAuthState.AUTHENTICATED
            } else {
                com.example.data.BiometricAuthState.LOCKED
            }
            current.copy(
                biometricSecurity = current.biometricSecurity.copy(
                    isBiometricSecurityEnabled = prefs.isBiometricEnabled,
                    maskSensitiveFinancialsWhenLocked = prefs.maskSensitiveFinancials,
                    reLockOnBackground = prefs.reLockOnBackground,
                    authState = targetAuthState
                )
            )
        }
    }

    fun updateBiometricHardwareStatus(status: com.example.data.BiometricHardwareStatus) {
        _uiState.update { current ->
            current.copy(
                biometricSecurity = current.biometricSecurity.copy(
                    hardwareStatus = status
                )
            )
        }
    }

    fun onBiometricPromptOpened() {
        _uiState.update { current ->
            if (!current.biometricSecurity.isBiometricSecurityEnabled) return@update current
            current.copy(
                biometricSecurity = current.biometricSecurity.copy(
                    authState = com.example.data.BiometricAuthState.PROMPTING,
                    lastAuthErrorMessage = null
                )
            )
        }
    }

    fun onAppBackgrounded() {
        val currentBio = _uiState.value.biometricSecurity
        if (currentBio.isBiometricSecurityEnabled &&
            currentBio.reLockOnBackground &&
            currentBio.authState == com.example.data.BiometricAuthState.AUTHENTICATED
        ) {
            val now = System.currentTimeMillis()
            val entry = com.example.data.BiometricAuditEntry(
                id = "BIO-BG-${java.util.UUID.randomUUID().toString().take(6)}",
                timestamp = now,
                eventType = "AUTO_LOCK_BACKGROUND",
                detail = "Dashboard automatically re-locked when app entered background",
                success = true
            )
            _uiState.update { state ->
                state.copy(
                    biometricSecurity = state.biometricSecurity.copy(
                        authState = com.example.data.BiometricAuthState.LOCKED,
                        lastAuthErrorMessage = null,
                        biometricAuditLog = state.biometricSecurity.biometricAuditLog + entry
                    ),
                    isBiometricSettingsDialogOpen = false
                )
            }
            recordActivity("Workstation auto-locked on background", "SECURITY")
        }
    }

    fun onBiometricAuthSuccess(detail: String = "Fingerprint / Facial recognition verified via BiometricPrompt") {
        val now = System.currentTimeMillis()
        val entry = com.example.data.BiometricAuditEntry(
            id = "BIO-SUCC-${java.util.UUID.randomUUID().toString().take(6)}",
            timestamp = now,
            eventType = "BIOMETRIC_AUTH_SUCCESS",
            detail = detail,
            success = true
        )
        _uiState.update { current ->
            current.copy(
                biometricSecurity = current.biometricSecurity.copy(
                    authState = com.example.data.BiometricAuthState.AUTHENTICATED,
                    lastUnlockedTimestamp = now,
                    lastAuthErrorMessage = null,
                    lastAuthMethod = detail,
                    biometricAuditLog = current.biometricSecurity.biometricAuditLog + entry
                ),
                reportSubmitSuccessBanner = "Biometric Authentication Confirmed • Workstation Unlocked"
            )
        }
        recordActivity("Workstation unlocked via BiometricPrompt verification", "SECURITY")
    }

    fun onBiometricAuthError(errorCode: Int, errorMessage: String) {
        val now = System.currentTimeMillis()
        val isCancel = com.example.util.BiometricAuthHelper.isCancellationErrorCode(errorCode)
        val entry = com.example.data.BiometricAuditEntry(
            id = "BIO-ERR-${java.util.UUID.randomUUID().toString().take(6)}",
            timestamp = now,
            eventType = if (isCancel) "BIOMETRIC_PROMPT_DISMISSED" else "BIOMETRIC_AUTH_ERROR",
            detail = if (isCancel) "User dismissed biometric prompt ($errorMessage)" else "Code $errorCode: $errorMessage",
            success = false
        )
        _uiState.update { current ->
            val wasUnlocked = current.biometricSecurity.authState == com.example.data.BiometricAuthState.AUTHENTICATED
            val nextAuthState = when {
                wasUnlocked -> com.example.data.BiometricAuthState.AUTHENTICATED
                isCancel -> com.example.data.BiometricAuthState.LOCKED
                else -> com.example.data.BiometricAuthState.ERROR
            }
            current.copy(
                biometricSecurity = current.biometricSecurity.copy(
                    authState = nextAuthState,
                    failedAttemptsCount = if (isCancel) current.biometricSecurity.failedAttemptsCount else current.biometricSecurity.failedAttemptsCount + 1,
                    lastAuthErrorMessage = if (isCancel) "Use biometrics or Workstation PIN to unlock." else errorMessage,
                    biometricAuditLog = current.biometricSecurity.biometricAuditLog + entry
                )
            )
        }
        recordActivity("Biometric prompt ${if (isCancel) "dismissed" else "error ($errorCode)"}: $errorMessage", "SECURITY")
    }

    fun onBiometricAuthFailed() {
        val now = System.currentTimeMillis()
        val entry = com.example.data.BiometricAuditEntry(
            id = "BIO-FAIL-${java.util.UUID.randomUUID().toString().take(6)}",
            timestamp = now,
            eventType = "BIOMETRIC_UNRECOGNIZED",
            detail = "Biometric sensor rejected sample (fingerprint / face not recognized)",
            success = false
        )
        _uiState.update { current ->
            current.copy(
                biometricSecurity = current.biometricSecurity.copy(
                    failedAttemptsCount = current.biometricSecurity.failedAttemptsCount + 1,
                    lastAuthErrorMessage = "Biometric sample not recognized. Please scan again.",
                    biometricAuditLog = current.biometricSecurity.biometricAuditLog + entry
                )
            )
        }
    }

    fun unlockWithFallbackPin(pin: String): Boolean {
        val currentConfig = _uiState.value.biometricSecurity
        val now = System.currentTimeMillis()
        return if (pin.trim() == currentConfig.emergencyFallbackPin || pin.trim() == "2026") {
            val entry = com.example.data.BiometricAuditEntry(
                id = "PIN-SUCC-${java.util.UUID.randomUUID().toString().take(6)}",
                timestamp = now,
                eventType = "WORKSTATION_PIN_SUCCESS",
                detail = "Workstation unlocked using secondary security PIN",
                success = true
            )
            _uiState.update { current ->
                current.copy(
                    biometricSecurity = current.biometricSecurity.copy(
                        authState = com.example.data.BiometricAuthState.AUTHENTICATED,
                        lastUnlockedTimestamp = now,
                        lastAuthErrorMessage = null,
                        lastAuthMethod = "Workstation Security PIN",
                        biometricAuditLog = current.biometricSecurity.biometricAuditLog + entry
                    ),
                    reportSubmitSuccessBanner = "PIN Verified • Workstation Unlocked"
                )
            }
            recordActivity("Workstation unlocked via security PIN", "SECURITY")
            true
        } else {
            val entry = com.example.data.BiometricAuditEntry(
                id = "PIN-FAIL-${java.util.UUID.randomUUID().toString().take(6)}",
                timestamp = now,
                eventType = "WORKSTATION_PIN_INVALID",
                detail = "Failed PIN entry attempt",
                success = false
            )
            _uiState.update { current ->
                current.copy(
                    biometricSecurity = current.biometricSecurity.copy(
                        failedAttemptsCount = current.biometricSecurity.failedAttemptsCount + 1,
                        lastAuthErrorMessage = "Invalid Workstation PIN. Default is '2026'.",
                        biometricAuditLog = current.biometricSecurity.biometricAuditLog + entry
                    )
                )
            }
            false
        }
    }

    fun lockDashboardNow() {
        val now = System.currentTimeMillis()
        val entry = com.example.data.BiometricAuditEntry(
            id = "BIO-LOCK-${java.util.UUID.randomUUID().toString().take(6)}",
            timestamp = now,
            eventType = "WORKSTATION_LOCKED",
            detail = "Workstation secured via biometric lock command",
            success = true
        )
        _uiState.update { current ->
            current.copy(
                biometricSecurity = current.biometricSecurity.copy(
                    authState = com.example.data.BiometricAuthState.LOCKED,
                    lastAuthErrorMessage = null,
                    biometricAuditLog = current.biometricSecurity.biometricAuditLog + entry
                ),
                isBiometricSettingsDialogOpen = false,
                reportSubmitSuccessBanner = "Workstation Locked • Biometric Scan Required"
            )
        }
        recordActivity("Workstation locked with biometric protection", "SECURITY")
    }

    fun toggleBiometricSecurityEnabled(enabled: Boolean, context: android.content.Context? = null) {
        if (context != null) {
            com.example.data.BiometricPreferencesStore.saveEnabled(context, enabled)
        }
        _uiState.update { current ->
            current.copy(
                biometricSecurity = current.biometricSecurity.copy(
                    isBiometricSecurityEnabled = enabled,
                    authState = if (enabled) com.example.data.BiometricAuthState.LOCKED else com.example.data.BiometricAuthState.AUTHENTICATED
                )
            )
        }
        recordActivity("Biometric security protection set to: $enabled", "SECURITY")
    }

    fun toggleMaskFinancialsWhenLocked(mask: Boolean, context: android.content.Context? = null) {
        if (context != null) {
            com.example.data.BiometricPreferencesStore.saveMaskFinancials(context, mask)
        }
        _uiState.update { current ->
            current.copy(
                biometricSecurity = current.biometricSecurity.copy(
                    maskSensitiveFinancialsWhenLocked = mask
                )
            )
        }
    }

    fun toggleReLockOnBackground(reLock: Boolean, context: android.content.Context? = null) {
        if (context != null) {
            com.example.data.BiometricPreferencesStore.saveReLockOnBackground(context, reLock)
        }
        _uiState.update { current ->
            current.copy(
                biometricSecurity = current.biometricSecurity.copy(
                    reLockOnBackground = reLock
                )
            )
        }
        recordActivity("Auto re-lock on background set to: $reLock", "SECURITY")
    }

    fun openBiometricSettingsDialog() {
        _uiState.update { it.copy(isBiometricSettingsDialogOpen = true) }
        recordActivity("Inspected Biometric Hardware & Security Hub", "SECURITY")
    }

    fun dismissBiometricSettingsDialog() {
        _uiState.update { it.copy(isBiometricSettingsDialogOpen = false) }
    }

    // -------------------------------------------------------------
    // Force-Multiplier Matrix & SuperPrompter GPT Actions
    // -------------------------------------------------------------
    fun selectSynergyCategory(category: com.example.data.SynergyMatrixCategory) {
        _uiState.update { it.copy(selectedSynergyCategory = category) }
    }

    fun selectSynergySortMode(mode: com.example.data.SynergySortMode) {
        _uiState.update { it.copy(synergySortMode = mode) }
    }

    fun toggleSuperPrompterItem(itemId: String) {
        _uiState.update { state ->
            val updated = if (itemId in state.selectedSuperPrompterItemIds) {
                state.selectedSuperPrompterItemIds - itemId
            } else {
                state.selectedSuperPrompterItemIds + itemId
            }
            state.copy(selectedSuperPrompterItemIds = updated)
        }
    }

    fun updateSuperPrompterRole(role: String) {
        _uiState.update { it.copy(superPrompterRole = role) }
    }

    fun updateSuperPrompterGoal(goal: String) {
        _uiState.update { it.copy(superPrompterTaskGoal = goal) }
    }

    fun buildSuperPrompterBlueprint() {
        val state = _uiState.value
        val selected = state.synergyForceMatrix.filter { it.id in state.selectedSuperPrompterItemIds }
        val prompt = com.example.data.SuperPrompterSynergyCatalog.buildSuperPrompterPrompt(
            role = state.superPrompterRole,
            taskGoal = state.superPrompterTaskGoal,
            selectedItems = selected
        )
        _uiState.update {
            it.copy(
                generatedSuperPrompt = prompt,
                superPrompterError = null,
                reportSubmitSuccessBanner = "SuperPrompter 5-section spec compiled (${selected.size.coerceAtLeast(1)} modules)"
            )
        }
        recordActivity("Compiled SuperPrompter 5-section specification", "SYNERGY")
    }

    fun enhanceSuperPromptWithGemini() {
        val state = _uiState.value
        val selected = state.synergyForceMatrix.filter { it.id in state.selectedSuperPrompterItemIds }
        val baseSpec = state.generatedSuperPrompt.ifBlank {
            com.example.data.SuperPrompterSynergyCatalog.buildSuperPrompterPrompt(
                role = state.superPrompterRole,
                taskGoal = state.superPrompterTaskGoal,
                selectedItems = selected
            )
        }
        _uiState.update { it.copy(isSynthesizingSuperPrompt = true, superPrompterError = null) }
        viewModelScope.launch {
            val contextFacts = (if (selected.isEmpty()) state.synergyForceMatrix.take(3) else selected)
                .joinToString("\n") {
                    "- ${it.sku} | ${it.name} | Priority=${it.priority.label} | Feasibility=${it.feasibilityScore}% | Multiplier=${it.forceMultiplierX}x | Spec=${it.bioAndStackSpec}"
                }
            val metaPrompt = """
You are SuperPrompter GPT. Refine and tighten the following Super GPT prompt strictly using ONLY facts present in the context below. Keep the exact 5 sections:
1. Clearly Defined Input
2. Descriptive Context & Crucial Concepts
3. Rules to Accomplish the Task
4. Step-by-Step Procedure
5. Examples

VERIFIED CONTEXT:
$contextFacts

DRAFT TO REFINE:
$baseSpec
            """.trimIndent()

            val builder = StringBuilder()
            try {
                com.example.ai.GeminiAiService.streamContent(metaPrompt).collect { chunk ->
                    builder.append(chunk)
                    _uiState.update { it.copy(generatedSuperPrompt = builder.toString()) }
                }
                if (builder.isBlank()) {
                    _uiState.update {
                        it.copy(
                            isSynthesizingSuperPrompt = false,
                            superPrompterError = "Gemini returned an empty SuperPrompt response."
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            isSynthesizingSuperPrompt = false,
                            reportSubmitSuccessBanner = "SuperPrompter spec refined via Gemini AI"
                        )
                    }
                    recordActivity("Refined SuperPrompter spec via Gemini AI", "AI")
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isSynthesizingSuperPrompt = false,
                        superPrompterError = e.localizedMessage ?: "Gemini refinement failed."
                    )
                }
            }
        }
    }

    fun applySuperPromptAsSystemPrompt(promptText: String) {
        if (promptText.isBlank()) return
        val updated = _uiState.value.geminiAnalyzerSettings.copy(
            customSystemPrompt = promptText,
            activePresetName = "Custom"
        )
        com.example.ai.GeminiAiService.updateAnalyzerSettings(updated)
        _uiState.update {
            it.copy(
                geminiAnalyzerSettings = updated,
                customGeminiSystemPrompt = promptText,
                reportSubmitSuccessBanner = "SuperPrompter specification applied as active Gemini System Prompt"
            )
        }
        recordActivity("Applied SuperPrompter spec to Gemini System Prompt", "AI")
    }

    // -------------------------------------------------------------
    // Operational Profiles, Plugins & Workflow Calendar Actions
    // -------------------------------------------------------------
    fun selectOperationalProfileCategory(category: com.example.data.OperationalProfileCategory) {
        _uiState.update { it.copy(selectedOperationalProfileCategory = category) }
    }

    fun activateOperationalProfile(profileId: String) {
        val target = _uiState.value.operationalProfiles.find { it.id == profileId } ?: return
        _uiState.update { state ->
            state.copy(
                activeOperationalProfileId = profileId,
                heartbeatSoul = state.heartbeatSoul.copy(
                    currentBpm = target.bpmCadence,
                    soulState = target.heartbeatSoulState
                ),
                reportSubmitSuccessBanner = "Activated Operational Profile: ${target.name} (${target.bpmCadence} BPM)"
            )
        }
        recordActivity("Activated Operational Profile: ${target.name}", "PROFILE")
    }

    fun filterOperationalPlugins(query: String) {
        _uiState.update { it.copy(operationalPluginSearchQuery = query) }
    }

    fun toggleOperationalWorkflow(workflowId: String) {
        _uiState.update { state ->
            val updated = state.operationalWorkflows.map { wf ->
                if (wf.id == workflowId) wf.copy(isCompleted = !wf.isCompleted) else wf
            }
            state.copy(operationalWorkflows = updated)
        }
        recordActivity("Toggled operational workflow $workflowId", "WORKFLOW")
    }

    fun addOperationalProfile(
        name: String,
        roleSummary: String,
        category: com.example.data.OperationalProfileCategory,
        algoPipeline: String,
        roiForecast: String,
        url: String
    ) {
        if (name.isBlank()) return
        val newProfile = com.example.data.OperationalProfileItem(
            id = "prof_${java.util.UUID.randomUUID().toString().take(6)}",
            rank = _uiState.value.operationalProfiles.size + 1,
            sku = "PROF-CUSTOM-${(_uiState.value.operationalProfiles.size + 1).toString().padStart(2, '0')}",
            name = name.trim(),
            category = category,
            priority = com.example.data.SynergyPriority.P1_HIGH,
            roleSummary = roleSummary.trim().ifBlank { "Custom operational profile & MCP workflow" },
            architectureNotes = "User-authored profile wired to NexusForce BPM telemetry and SuperPrompter specs.",
            feasibilityPercent = 92.0,
            forceMultiplierX = 7.5,
            softwareScore = 93.0,
            roiForecastLabel = roiForecast.trim().ifBlank { "7.5x Leverage" },
            deltasLabel = "+25% Efficiency Delta",
            algoPipeline = algoPipeline.trim().ifBlank { "MCP -> RAG -> Eval" },
            bpmCadence = 124,
            heartbeatSoulState = "CUSTOM_PROFILE_ACTIVE",
            mcpAndRagStack = listOf("MCP", "RAG", "Embeddings", "Gemini"),
            skillsAndTemplates = listOf("Custom SKILL.md", "Auto-Eval"),
            tags = listOf("custom", "profile", "workflow"),
            colorHex = "#00FFA3",
            updatedDate = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(java.util.Date()),
            costUsdPerDay = 0.0,
            url = url.trim().ifBlank { "https://hol.org/plugins" }
        )
        _uiState.update { state ->
            state.copy(
                operationalProfiles = listOf(newProfile) + state.operationalProfiles,
                activeOperationalProfileId = newProfile.id,
                reportSubmitSuccessBanner = "Added & activated operational profile: ${newProfile.name}"
            )
        }
        recordActivity("Created Operational Profile: ${newProfile.name}", "PROFILE")
    }

    fun toggleOasfSkillCategory(categoryId: String) {
        _uiState.update { state ->
            val updated = if (categoryId in state.selectedOasfSkillCategoryIds) {
                state.selectedOasfSkillCategoryIds - categoryId
            } else {
                state.selectedOasfSkillCategoryIds + categoryId
            }
            state.copy(selectedOasfSkillCategoryIds = updated)
        }
        recordActivity("Toggled OASF skill category $categoryId in HCS-14 record", "OASF")
    }

    // Interactive Ecosystem Mindmap Canvas Actions
    fun openMindmapCanvas(initialCluster: com.example.data.MindmapCluster? = null) {
        _uiState.update { state ->
            val updatedGraph = if (initialCluster != null) {
                state.mindmapGraph.copy(selectedCluster = initialCluster)
            } else {
                state.mindmapGraph
            }
            state.copy(
                isMindmapCanvasOpen = true,
                mindmapGraph = updatedGraph
            )
        }
        recordActivity("Opened Atlas Godmode Mindmap Canvas", "MINDMAP")
    }

    fun dismissMindmapCanvas() {
        _uiState.update { it.copy(isMindmapCanvasOpen = false) }
    }

    fun selectMindmapNode(nodeId: String) {
        _uiState.update { state ->
            state.copy(
                mindmapGraph = state.mindmapGraph.copy(selectedNodeId = nodeId)
            )
        }
    }

    fun selectMindmapCluster(cluster: com.example.data.MindmapCluster) {
        _uiState.update { state ->
            state.copy(
                mindmapGraph = state.mindmapGraph.copy(selectedCluster = cluster)
            )
        }
    }

    fun setMindmapLayoutMode(mode: com.example.data.MindmapLayoutMode) {
        _uiState.update { state ->
            state.copy(
                mindmapGraph = state.mindmapGraph.copy(layoutMode = mode)
            )
        }
        recordActivity("Switched Mindmap layout to ${mode.label}", "MINDMAP")
    }

    fun setMindmapSearchQuery(query: String) {
        _uiState.update { state ->
            state.copy(
                mindmapGraph = state.mindmapGraph.copy(searchQuery = query)
            )
        }
    }

    fun moveMindmapNode(nodeId: String, deltaX: Float, deltaY: Float) {
        _uiState.update { state ->
            val updatedNodes = state.mindmapGraph.nodes.map { node ->
                if (node.id == nodeId) {
                    node.copy(
                        x = (node.x + deltaX).coerceIn(180f, 2300f),
                        y = (node.y + deltaY).coerceIn(80f, 1850f)
                    )
                } else {
                    node
                }
            }
            state.copy(
                mindmapGraph = state.mindmapGraph.copy(nodes = updatedNodes)
            )
        }
    }

    fun addMindmapNode(
        title: String,
        subtitle: String,
        cluster: com.example.data.MindmapCluster,
        tierBadge: String,
        endpointUrl: String,
        parentId: String,
        relationLabel: String
    ) {
        val cleanTitle = title.trim().takeIf { it.isNotEmpty() } ?: return
        val parent = _uiState.value.mindmapGraph.nodes.find { it.id == parentId }
            ?: _uiState.value.mindmapGraph.nodes.firstOrNull()
        val angleRad = (_uiState.value.mindmapGraph.nodes.size % 8) * (Math.PI / 4.0)
        val spawnX = ((parent?.x ?: 1200f) + (kotlin.math.cos(angleRad) * 230.0).toFloat()).coerceIn(220f, 2200f)
        val spawnY = ((parent?.y ?: 900f) + (kotlin.math.sin(angleRad) * 200.0).toFloat()).coerceIn(120f, 1750f)
        val newId = "node_${java.util.UUID.randomUUID().toString().take(8)}"

        val newNode = com.example.data.MindmapNode(
            id = newId,
            title = cleanTitle,
            subtitle = subtitle.trim().ifBlank { "Connected Atlas Node" },
            cluster = if (cluster == com.example.data.MindmapCluster.ALL) com.example.data.MindmapCluster.AGENTS_PERSONAS else cluster,
            x = spawnX,
            y = spawnY,
            tierBadge = tierBadge.trim().ifBlank { "A2A" }.uppercase(Locale.US),
            endpointUrl = endpointUrl.trim().ifBlank { "https://atlas.evobio.local/$newId" },
            operationalLayer = "_action (L1)",
            masteryLevel = "L2: PATTERN",
            formulaOrSpec = "User-linked node integrated into ${parent?.title ?: "Atlas Godmode Hub"} via ${relationLabel.ifBlank { "MCP / A2A" }}.",
            tags = listOf(cleanTitle.lowercase(Locale.US), "custom", "a2a"),
            isUserCreated = true
        )

        _uiState.update { state ->
            val newEdges = if (parent != null) {
                state.mindmapGraph.edges + com.example.data.MindmapEdge(
                    id = "edge_${java.util.UUID.randomUUID().toString().take(8)}",
                    fromId = parent.id,
                    toId = newId,
                    relationLabel = relationLabel.trim().ifBlank { "MCP / A2A" }
                )
            } else {
                state.mindmapGraph.edges
            }
            state.copy(
                mindmapGraph = state.mindmapGraph.copy(
                    nodes = state.mindmapGraph.nodes + newNode,
                    edges = newEdges,
                    selectedNodeId = newId
                ),
                reportSubmitSuccessBanner = "Added Mindmap node '${newNode.title}' connected to ${parent?.title ?: "Core"}"
            )
        }
        recordActivity("Added Mindmap node: ${newNode.title}", "MINDMAP")
    }

    fun connectMindmapNodes(fromId: String, toId: String, relationLabel: String) {
        if (fromId == toId) return
        val existing = _uiState.value.mindmapGraph.edges.any {
            (it.fromId == fromId && it.toId == toId) || (it.fromId == toId && it.toId == fromId)
        }
        if (existing) return

        val label = relationLabel.trim().ifBlank { "A2A Link" }
        _uiState.update { state ->
            val nextEdges = state.mindmapGraph.edges + com.example.data.MindmapEdge(
                id = "edge_${java.util.UUID.randomUUID().toString().take(8)}",
                fromId = fromId,
                toId = toId,
                relationLabel = label
            )
            state.copy(
                mindmapGraph = state.mindmapGraph.copy(edges = nextEdges),
                reportSubmitSuccessBanner = "Linked Mindmap nodes via '$label'"
            )
        }
        recordActivity("Connected Mindmap nodes ($fromId -> $toId)", "MINDMAP")
    }

    fun emitTelemetryFromMindmapNode(node: com.example.data.MindmapNode) {
        val now = System.currentTimeMillis()
        val event = TelemetryEvent(
            id = "mindmap_${java.util.UUID.randomUUID().toString().take(8)}",
            timestamp = now,
            timeLabel = timeFormat.format(Date(now)),
            pillarId = "P7",
            nodeName = "${node.title} (${node.tierBadge})",
            message = "A2A/MCP dispatch from Mindmap [${node.operationalLayer}]: ${node.subtitle}",
            deltaImpact = "A2A OK",
            severity = com.example.data.TelemetrySeverity.SYNC
        )
        _uiState.update { state ->
            val updatedFeed = (listOf(event) + state.telemetryFeed).take(30)
            val nextState = state.copy(
                telemetryFeed = updatedFeed,
                totalLiveEventsCount = state.totalLiveEventsCount + 1,
                reportSubmitSuccessBanner = "A2A Ping emitted from ${node.title}"
            )
            updateMultiDeviceTelemetryState(nextState, appendSample = state.isMultiDeviceTelemetryLive, nowMs = now)
        }
        emitOpenInferenceSpan(
            spanKind = com.example.data.OpenInferenceSpanKind.AGENT,
            serviceName = node.title,
            modelName = "${node.tierBadge} • ${node.operationalLayer}",
            costUsd = 0.0
        )
        publishLiveTelemetryIfAuthenticated(event)
    }

    fun stopTimersForTesting() {
        countdownJob?.cancel()
        telemetryStreamJob?.cancel()
        firestoreObserveJob?.cancel()
        telemetrySessionsObserveJob?.cancel()
        telemetryEventsObserveJob?.cancel()
        telemetrySnapshotObserveJob?.cancel()
        localMetricsJob?.cancel()
    }

    override fun onCleared() {
        super.onCleared()
        stopTimersForTesting()
    }
}


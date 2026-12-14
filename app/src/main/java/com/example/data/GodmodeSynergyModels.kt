package com.example.data

/**
 * Structured metadata & domain models for:
 * 1. Material 3 KPI Summary Cards & Rearrangeable LazyVerticalGrid
 * 2. Digital Twin, Evo Bio Atlas, SKU Atlas & Unified Godmode Edge-to-Cloud Stack
 * 3. OpenTelemetry & OpenInference Semantic Span Telemetry
 * 4. Empirical Research Knowledge (RE:SELF, IDE Rules, SkinCast, Learning Objects, MAS, EconEvals)
 * 5. Time-Boxed & Gross 5-Stage ER Synergy Tasks (with user task creation)
 */

enum class KpiDomainCategory(val label: String, val colorHex: String) {
    ALL("All KPIs", "#00F0FF"),
    EXECUTIVE("Executive ROI", "#00FFA3"),
    DIGITAL_TWIN("Digital Twin", "#00F0FF"),
    EVO_BIO("Evo Bio Atlas", "#38BDF8"),
    TELEMETRY("OpenInference", "#BD00FF"),
    FINOPS("$30/d Stack", "#FFB800")
}

data class KpiCardItem(
    val id: String,
    val sku: String,
    val title: String,
    val name: String,
    val currentValue: Double,
    val formattedValue: String,
    val unit: String,
    val trendPercentage: Double,
    val isPositiveGood: Boolean = true,
    val category: KpiDomainCategory,
    val tags: List<String>,
    val colorHex: String,
    val updatedDate: String,
    val costUsd: Double,
    val roiMultiplier: String,
    val url: String,
    val isFinancialSensitive: Boolean = false
)

enum class DeploymentTier(val label: String) {
    TIER_1_EDGE("Tier 1 • Mobile Edge"),
    TIER_2_MESH("Tier 2 • Sovereign Mesh"),
    TIER_3_CLOUD("Tier 3 • Cloud Burst")
}

data class GodmodeModuleSku(
    val id: String,
    val appId: String,
    val sku: String,
    val name: String,
    val role: String,
    val category: String,
    val tier: DeploymentTier,
    val tags: List<String>,
    val colorHex: String,
    val releaseDate: String,
    val dailyCostUsd: Double,
    val monthlyCostUsd: Double,
    val arenaScore: Double,
    val roiMultiplier: String,
    val url: String
)

enum class OpenInferenceSpanKind(val label: String, val colorHex: String) {
    LLM("LLM", "#00F0FF"),
    AGENT("AGENT", "#00FFA3"),
    TOOL("TOOL", "#FFB800"),
    RETRIEVER("RETRIEVER", "#BD00FF"),
    RERANKER("RERANKER", "#38BDF8"),
    GUARDRAIL("GUARDRAIL", "#FF3B6B"),
    CHAIN("CHAIN", "#A78BFA")
}

data class OpenInferenceSpanItem(
    val spanId: String,
    val traceId: String,
    val spanKind: OpenInferenceSpanKind,
    val serviceName: String,
    val modelName: String,
    val promptTokens: Int,
    val completionTokens: Int,
    val costUsd: Double,
    val latencyMs: Int,
    val status: String,
    val endpointUrl: String,
    val tags: List<String>,
    val timestampDate: String
)

data class ResearchKnowledgeEntry(
    val id: String,
    val sku: String,
    val arxivId: String,
    val title: String,
    val keyFormulaOrFinding: String,
    val category: String,
    val tags: List<String>,
    val colorHex: String,
    val publishedDate: String,
    val empiricalGain: String,
    val url: String
)

data class SynergyTaskItem(
    val id: String,
    val sku: String,
    val title: String,
    val description: String,
    val cadenceMinutes: Int,
    val grossErStage: String,
    val category: String,
    val tags: List<String>,
    val colorHex: String,
    val dueDate: String,
    val estimatedCostUsd: Double,
    val roiImpactLabel: String,
    val url: String,
    val isCompleted: Boolean = false
)

object GodmodeSynergySeed {

    fun getInitialKpiCards(): List<KpiCardItem> = listOf(
        KpiCardItem(
            id = "kpi_arena_score",
            sku = "EVO-KPI-ARENA-930",
            title = "Sovereign ArenaScore",
            name = "EVO RE:SELF Composite Quality",
            currentValue = 9.30,
            formattedValue = "9.30",
            unit = "/ 10.0",
            trendPercentage = 12.2,
            isPositiveGood = true,
            category = KpiDomainCategory.EXECUTIVE,
            tags = listOf("re:self", "roi", "safety", "local-cns"),
            colorHex = "#00FFA3",
            updatedDate = "2026-11-14",
            costUsd = 0.0,
            roiMultiplier = "7.46x Time ROI",
            url = "https://arxiv.org/abs/2604.06477"
        ),
        KpiCardItem(
            id = "kpi_r2a_efficiency",
            sku = "EVO-KPI-R2A-890",
            title = "Reflection-to-Action",
            name = "Gross ER Conversion Efficiency",
            currentValue = 89.0,
            formattedValue = "89.0",
            unit = "art/hr",
            trendPercentage = 178.1,
            isPositiveGood = true,
            category = KpiDomainCategory.EVO_BIO,
            tags = listOf("gross-er", "mcii", "if-then", "whatif"),
            colorHex = "#38BDF8",
            updatedDate = "2026-11-14",
            costUsd = 0.0,
            roiMultiplier = "2.78x vs Baseline",
            url = "https://arxiv.org/abs/2604.06477"
        ),
        KpiCardItem(
            id = "kpi_behavioral_mult",
            sku = "EVO-KPI-MCF-415",
            title = "Compounding Multiplier",
            name = "Behavioral Force Multiplier (M_CF)",
            currentValue = 4.15,
            formattedValue = "4.15",
            unit = "x",
            trendPercentage = 41.5,
            isPositiveGood = true,
            category = KpiDomainCategory.EXECUTIVE,
            tags = listOf("synergy", "compounding", "harada"),
            colorHex = "#00F0FF",
            updatedDate = "2026-11-14",
            costUsd = 1.33,
            roiMultiplier = "14.2x Multi-Sprint",
            url = "https://github.com/centaur-ops/evo-atlas"
        ),
        KpiCardItem(
            id = "kpi_net_fcf",
            sku = "EVO-KPI-FCF-175K",
            title = "Net Free Cash Flow",
            name = "Dual-LLC 35-Bed Digital Twin FCF",
            currentValue = 175596.0,
            formattedValue = "$175.6K",
            unit = "/ yr",
            trendPercentage = 14.8,
            isPositiveGood = true,
            category = KpiDomainCategory.DIGITAL_TWIN,
            tags = listOf("coliving", "twin", "assetco"),
            colorHex = "#00FFA3",
            updatedDate = "2026-11-14",
            costUsd = 33564.0,
            roiMultiplier = "$7.02M 15Y",
            url = "https://everythingcoliving.com",
            isFinancialSensitive = true
        ),
        KpiCardItem(
            id = "kpi_otel_latency",
            sku = "EVO-KPI-OTEL-18MS",
            title = "OpenInference Latency",
            name = "OTLP (:4318) Edge-to-Phoenix",
            currentValue = 18.2,
            formattedValue = "18.2",
            unit = "ms",
            trendPercentage = -24.5,
            isPositiveGood = false,
            category = KpiDomainCategory.TELEMETRY,
            tags = listOf("otel", "openinference", "phoenix", "langfuse"),
            colorHex = "#BD00FF",
            updatedDate = "2026-11-14",
            costUsd = 0.55,
            roiMultiplier = "25% Head-Sample",
            url = "http://localhost:6006"
        ),
        KpiCardItem(
            id = "kpi_gcp_envelope",
            sku = "EVO-KPI-FINOPS-300",
            title = "Month 1 GCP Envelope",
            name = "Elastic $0-$30/day Cap Remaining",
            currentValue = 278.40,
            formattedValue = "$278.40",
            unit = "/ $300",
            trendPercentage = 92.8,
            isPositiveGood = true,
            category = KpiDomainCategory.FINOPS,
            tags = listOf("gcp-credits", "kill-switch", "pubsub"),
            colorHex = "#FFB800",
            updatedDate = "2026-11-14",
            costUsd = 1.33,
            roiMultiplier = "$0 Out-of-Pocket",
            url = "https://console.cloud.google.com",
            isFinancialSensitive = true
        ),
        KpiCardItem(
            id = "kpi_edge_ram",
            sku = "EVO-KPI-EDGE-15GB",
            title = "TCL 50 XL Edge RAM",
            name = "Active Cap < 1.5 GB Physical",
            currentValue = 1.18,
            formattedValue = "1.18",
            unit = "GB",
            trendPercentage = -19.2,
            isPositiveGood = false,
            category = KpiDomainCategory.DIGITAL_TWIN,
            tags = listOf("tcl-50-xl", "gemma-e2b", "cns.db"),
            colorHex = "#00F0FF",
            updatedDate = "2026-11-14",
            costUsd = 0.0,
            roiMultiplier = "0 OOM Kills",
            url = "https://f-droid.org"
        ),
        KpiCardItem(
            id = "kpi_bio_evo2",
            sku = "EVO-KPI-BIO-94",
            title = "Evo 2 / BioNeMo Yield",
            name = "Multi-Omics Verification Gate",
            currentValue = 99.2,
            formattedValue = "99.2",
            unit = "% pass",
            trendPercentage = 6.4,
            isPositiveGood = true,
            category = KpiDomainCategory.EVO_BIO,
            tags = listOf("evo2", "bionemo", "zenodo", "doi"),
            colorHex = "#38BDF8",
            updatedDate = "2026-11-14",
            costUsd = 1.30,
            roiMultiplier = "E_rel <= 1%",
            url = "https://zenodo.org"
        )
    )

    fun getGodmodeModuleSkus(): List<GodmodeModuleSku> = listOf(
        GodmodeModuleSku(
            id = "mod_dashmetric",
            appId = "com.yourcompany.dashmetric",
            sku = "SKU-ANDROID-DASH-001",
            name = "NexusForce DashMetric Cockpit",
            role = "Primary Android 15 cyber-physical KPI & digital twin command node",
            category = "Mobile Cockpit",
            tier = DeploymentTier.TIER_1_EDGE,
            tags = listOf("android", "compose", "room", "biometric"),
            colorHex = "#00F0FF",
            releaseDate = "2026-11-14",
            dailyCostUsd = 0.0,
            monthlyCostUsd = 0.0,
            arenaScore = 9.40,
            roiMultiplier = "1000x HUD",
            url = "https://github.com/centaur-ops/evo-atlas"
        ),
        GodmodeModuleSku(
            id = "mod_kai9000",
            appId = "org.fdroid.kai9000.edge",
            sku = "SKU-EDGE-KAI-9000",
            name = "Kai 9000 Edge Node",
            role = "Alpine proot (~3 MB), whisper.cpp (;now/;log/;eod) & local LiteRT <=3B",
            category = "Edge Runtime",
            tier = DeploymentTier.TIER_1_EDGE,
            tags = listOf("f-droid", "whisper.cpp", "litert", "cns.db"),
            colorHex = "#00FFA3",
            releaseDate = "2026-11-10",
            dailyCostUsd = 0.0,
            monthlyCostUsd = 0.0,
            arenaScore = 9.15,
            roiMultiplier = "6.5x Privacy",
            url = "https://f-droid.org"
        ),
        GodmodeModuleSku(
            id = "mod_hermes",
            appId = "ai.nous.hermes.mobile",
            sku = "SKU-MCP-HERMES-040",
            name = "Hermes Mobile + Knotwork",
            role = "40+ MCP tools, cross-session SKILL.md synthesis & human-gated Knotwork",
            category = "MCP & Agent Runner",
            tier = DeploymentTier.TIER_1_EDGE,
            tags = listOf("mcp", "skill.md", "knotwork", "switchboard"),
            colorHex = "#38BDF8",
            releaseDate = "2026-11-12",
            dailyCostUsd = 0.0,
            monthlyCostUsd = 0.0,
            arenaScore = 9.05,
            roiMultiplier = "4.8x Tooling",
            url = "https://github.com/NousResearch"
        ),
        GodmodeModuleSku(
            id = "mod_openclaw_lobster",
            appId = "evo.mesh.openlobster.go",
            sku = "SKU-MESH-LOBSTER-030",
            name = "OpenClaw + OpenLobster (30MB Go)",
            role = "SOUL.md / HEARTBEAT.md gateway + 200ms Go daemon (90% RAM reduction)",
            category = "Sovereign AgentOS",
            tier = DeploymentTier.TIER_2_MESH,
            tags = listOf("openclaw", "openlobster", "ghostwork", "neo4j"),
            colorHex = "#BD00FF",
            releaseDate = "2026-11-08",
            dailyCostUsd = 0.55,
            monthlyCostUsd = 17.0,
            arenaScore = 9.50,
            roiMultiplier = "9.7x Ambient",
            url = "https://clawhub.ai"
        ),
        GodmodeModuleSku(
            id = "mod_phoenix_langfuse",
            appId = "evo.otel.openinference",
            sku = "SKU-OTEL-PHOENIX-6006",
            name = "OpenInference + Phoenix & Langfuse",
            role = "OTLP :4318 Collector fanning out traces to Phoenix (:6006) & Langfuse (:3000)",
            category = "Observability",
            tier = DeploymentTier.TIER_2_MESH,
            tags = listOf("otel", "openinference", "phoenix", "langfuse"),
            colorHex = "#BD00FF",
            releaseDate = "2026-11-14",
            dailyCostUsd = 0.0,
            monthlyCostUsd = 0.0,
            arenaScore = 9.60,
            roiMultiplier = "Zero Lock-In",
            url = "https://arize.com/phoenix"
        ),
        GodmodeModuleSku(
            id = "mod_digital_twin",
            appId = "evo.twin.ctlab.pychrono",
            sku = "SKU-TWIN-PYCHRONO-001",
            name = "DigitalTwinBuilder + SpatialAvatar-0",
            role = "Nemotron-8B + Struct-SQL schemas, PyChrono physics & 4D Gaussian splats",
            category = "Digital Twin",
            tier = DeploymentTier.TIER_3_CLOUD,
            tags = listOf("digital-twin", "pychrono", "rtsp", "4d-splat"),
            colorHex = "#00F0FF",
            releaseDate = "2026-11-11",
            dailyCostUsd = 2.40,
            monthlyCostUsd = 72.0,
            arenaScore = 9.20,
            roiMultiplier = "8.4x Simulation",
            url = "https://github.com/CTLab-ITMO/DigitalTwinBuilder"
        ),
        GodmodeModuleSku(
            id = "mod_evobio_atlas",
            appId = "com.evobioatlas.bionemo",
            sku = "SKU-BIO-EVO2-ATLAS",
            name = "Evo Bio Atlas (Evo 2 + BioWolfram)",
            role = "Genomic/biometric consciousness twin + Zenodo/OSF/Binder Quiet Funnel",
            category = "BioCommons & Genomics",
            tier = DeploymentTier.TIER_3_CLOUD,
            tags = listOf("evo2", "bionemo", "zenodo", "binder", "chompass"),
            colorHex = "#38BDF8",
            releaseDate = "2026-11-13",
            dailyCostUsd = 1.30,
            monthlyCostUsd = 39.0,
            arenaScore = 9.35,
            roiMultiplier = "DOI Verified",
            url = "https://zenodo.org"
        ),
        GodmodeModuleSku(
            id = "mod_cloud_shield",
            appId = "evo.finops.elastic30",
            sku = "SKU-FINOPS-SHIELD-3998",
            name = "Google AI Pro + Claude Pro + GCP $300",
            role = "Flat $39.98/mo baseline + $300 Month 1 GCP credits & opencode.json kill-switch",
            category = "FinOps & Routing",
            tier = DeploymentTier.TIER_3_CLOUD,
            tags = listOf("gemini-pro", "claude-code", "openrouter", "runpod"),
            colorHex = "#FFB800",
            releaseDate = "2026-11-14",
            dailyCostUsd = 1.33,
            monthlyCostUsd = 39.98,
            arenaScore = 9.45,
            roiMultiplier = "$30/d Hard Cap",
            url = "https://console.cloud.google.com"
        )
    )

    fun getInitialOpenInferenceSpans(): List<OpenInferenceSpanItem> = listOf(
        OpenInferenceSpanItem(
            spanId = "sp_9f21a8c0",
            traceId = "tr_evo_00491",
            spanKind = OpenInferenceSpanKind.AGENT,
            serviceName = "evo-one-endpoint-brain",
            modelName = "SovereignTwinRouter",
            promptTokens = 640,
            completionTokens = 218,
            costUsd = 0.0,
            latencyMs = 18,
            status = "OK",
            endpointUrl = "http://otel-collector:4318/v1/traces",
            tags = listOf("openclaw", "a2ui", "local"),
            timestampDate = "2026-11-14 21:58:12"
        ),
        OpenInferenceSpanItem(
            spanId = "sp_8c40b211",
            traceId = "tr_evo_00491",
            spanKind = OpenInferenceSpanKind.RETRIEVER,
            serviceName = "lightrag-evolinks",
            modelName = "BioBERT + ChromaDB",
            promptTokens = 180,
            completionTokens = 0,
            costUsd = 0.0,
            latencyMs = 14,
            status = "OK",
            endpointUrl = "http://localhost:6006",
            tags = listOf("ontology-rag", "cns.db"),
            timestampDate = "2026-11-14 21:58:13"
        ),
        OpenInferenceSpanItem(
            spanId = "sp_7a19d5e2",
            traceId = "tr_evo_00491",
            spanKind = OpenInferenceSpanKind.LLM,
            serviceName = "kai-dspy-mesh-node",
            modelName = "gemma-4-e2b-q4_k_m",
            promptTokens = 412,
            completionTokens = 156,
            costUsd = 0.0,
            latencyMs = 42,
            status = "OK",
            endpointUrl = "http://127.0.0.1:8080/v1",
            tags = listOf("litert", "tcl-50-xl", "$0"),
            timestampDate = "2026-11-14 21:58:14"
        ),
        OpenInferenceSpanItem(
            spanId = "sp_6e33f094",
            traceId = "tr_evo_00492",
            spanKind = OpenInferenceSpanKind.TOOL,
            serviceName = "hermes-fastmcp-server",
            modelName = "mcp:underwrite_coliving",
            promptTokens = 290,
            completionTokens = 112,
            costUsd = 0.0004,
            latencyMs = 23,
            status = "OK",
            endpointUrl = "http://localhost:3000/api/otel/v1/traces",
            tags = listOf("json-rpc", "fastmcp", "proofstack"),
            timestampDate = "2026-11-14 21:59:02"
        ),
        OpenInferenceSpanItem(
            spanId = "sp_5b12c771",
            traceId = "tr_evo_00493",
            spanKind = OpenInferenceSpanKind.GUARDRAIL,
            serviceName = "opencode-budget-gate",
            modelName = "PubSub-KillSwitch-30USD",
            promptTokens = 96,
            completionTokens = 32,
            costUsd = 0.0,
            latencyMs = 6,
            status = "GUARDED",
            endpointUrl = "https://console.cloud.google.com/billing",
            tags = listOf("kill-switch", "finops", "safe"),
            timestampDate = "2026-11-14 21:59:41"
        )
    )

    fun getResearchKnowledgeEntries(): List<ResearchKnowledgeEntry> = listOf(
        ResearchKnowledgeEntry(
            id = "res_2604_06477",
            sku = "EVO-KNOW-HCI-2604",
            arxivId = "arXiv:2604.06477v2",
            title = "RE:SELF — Reflection-to-Action & Gross 5-Stage ER",
            keyFormulaOrFinding = "η_R2A = 89.0 vs 32.0 art/hr (2.78x); 2.36x obstacles; M_CF = 4.15x; Sovereign ArenaScore 9.30/10; 7.46x net time ROI",
            category = "Cognitive & Behavioral",
            tags = listOf("re:self", "gross-er", "mcii", "if-then", "whisper.cpp"),
            colorHex = "#00FFA3",
            publishedDate = "2026-04-18",
            empiricalGain = "+278% Artifact Velocity",
            url = "https://arxiv.org/abs/2604.06477"
        ),
        ResearchKnowledgeEntry(
            id = "res_2606_12231",
            sku = "EVO-KNOW-IDE-2606",
            arxivId = "arXiv:2606.12231v1",
            title = "AI IDE Rule Taxonomy & Evolution Drivers",
            keyFormulaOrFinding = "5 primary / 25 secondary context-rule categories across 6 evolution drivers governing SKILL.md & AGENTS.md",
            category = "Agentic Engineering",
            tags = listOf("ide-rules", "skill.md", "opencode", "compliance"),
            colorHex = "#00F0FF",
            publishedDate = "2026-06-14",
            empiricalGain = "+22.99% Rule Compliance",
            url = "https://arxiv.org/abs/2606.12231"
        ),
        ResearchKnowledgeEntry(
            id = "res_2610_00905",
            sku = "EVO-KNOW-MAS-2610",
            arxivId = "arXiv:2610.00905v1",
            title = "Multi-Agent Systems Failure & Solution Taxonomy",
            keyFormulaOrFinding = "17 Issues (Orchestration 22.0%, Memory 14.7%, Tool 9.2%) -> 14 Causes (Workflow 29.4%) -> 10 Fixes (Optimize Workflow 26.0%)",
            category = "Multi-Agent Reliability",
            tags = listOf("mas", "orchestration", "memory", "wal", "otel"),
            colorHex = "#BD00FF",
            publishedDate = "2026-10-02",
            empiricalGain = "26.0% Workflow Fix Lift",
            url = "https://arxiv.org/abs/2610.00905"
        ),
        ResearchKnowledgeEntry(
            id = "res_2611_15023",
            sku = "EVO-KNOW-MOD-2611",
            arxivId = "arXiv:2611.15023v1",
            title = "SkinCast & SkinAdvisor Multimodal Forecasting",
            keyFormulaOrFinding = "Select -> Fill -> Infer -> Sales -> ROI -> Ranking pipeline with season-based temporal splitting",
            category = "Multimodal Forecasting",
            tags = listOf("multimodal", "roi-ranking", "vlm", "forecast"),
            colorHex = "#FFB800",
            publishedDate = "2026-11-11",
            empiricalGain = "6-Stage Multimodal ROI",
            url = "https://arxiv.org/abs/2611.15023"
        ),
        ResearchKnowledgeEntry(
            id = "res_2611_15686",
            sku = "EVO-KNOW-VLO-2611",
            arxivId = "arXiv:2611.15686v1",
            title = "Verification-Gated Learning Objects",
            keyFormulaOrFinding = "5-stage HTML5/MathJax/RK4/FDTD interactive synthesis gated strictly at E_rel <= 1% and NRMSE <= 1%",
            category = "Scientific Verification",
            tags = listOf("rk4", "fdtd", "verification-gate", "binder"),
            colorHex = "#38BDF8",
            publishedDate = "2026-11-12",
            empiricalGain = "E_rel <= 1.0% Gate",
            url = "https://arxiv.org/abs/2611.15686"
        ),
        ResearchKnowledgeEntry(
            id = "res_2607_19375",
            sku = "EVO-KNOW-ECON-2607",
            arxivId = "arXiv:2607.19375v1",
            title = "ECONEVALS O*NET Task Exposure & Bottlenecks",
            keyFormulaOrFinding = "1,016 occupations, 2,087 DWAs, 18,796 tasks: 46.6% of roles achieve >=25% time savings across >=50% of tasks",
            category = "Economic ROI",
            tags = listOf("onet", "econevals", "automation", "roi"),
            colorHex = "#FF3B6B",
            publishedDate = "2026-07-24",
            empiricalGain = "46.6% Roles >=25% Saved",
            url = "https://arxiv.org/abs/2607.19375"
        )
    )

    fun getInitialSynergyTasks(): List<SynergyTaskItem> = listOf(
        SynergyTaskItem(
            id = "task_1m_hud",
            sku = "TASK-CADENCE-01M",
            title = "Tag #CONTEMPLATION / #WHATIF Voice Capture",
            description = "Log in-situ voice note via Kai 9000 whisper.cpp into /data/atlas_vfs/ to emit 3-Card A2UI HUD (NOW/WHY/PROOF).",
            cadenceMinutes = 1,
            grossErStage = "Situation Selection",
            category = "Edge Capture",
            tags = listOf("1-min", "whisper.cpp", "a2ui"),
            colorHex = "#00FFA3",
            dueDate = "2026-11-14",
            estimatedCostUsd = 0.0,
            roiImpactLabel = "+2.78x R2A Efficiency",
            url = "https://arxiv.org/abs/2604.06477"
        ),
        SynergyTaskItem(
            id = "task_5m_vlm",
            sku = "TASK-CADENCE-05M",
            title = "VLM Receipt & Biometric Delta Sync",
            description = "Parse field photo via Qwen2.5-VL-3B, commit to cns.db & update OpenInference span + ArenaScore.",
            cadenceMinutes = 5,
            grossErStage = "Attentional Deployment",
            category = "Multimodal Twin",
            tags = listOf("5-min", "qwen2.5-vl", "cns.db", "otel"),
            colorHex = "#00F0FF",
            dueDate = "2026-11-14",
            estimatedCostUsd = 0.0,
            roiImpactLabel = "+0.18 ArenaScore",
            url = "http://localhost:6006"
        ),
        SynergyTaskItem(
            id = "task_15m_gross",
            sku = "TASK-CADENCE-15M",
            title = "Deploy Gross 5-Stage ER SKILL.md Block",
            description = "Wire Situation Modification -> Cognitive Change -> Response Modulation prompts into Sunday Audit & Reset.",
            cadenceMinutes = 15,
            grossErStage = "Cognitive Change",
            category = "Knowledge & Skills",
            tags = listOf("15-min", "gross-er", "skill.md"),
            colorHex = "#38BDF8",
            dueDate = "2026-11-15",
            estimatedCostUsd = 0.0,
            roiImpactLabel = "2.36x Obstacle Catch",
            url = "https://arxiv.org/abs/2604.06477"
        ),
        SynergyTaskItem(
            id = "task_30m_killswitch",
            sku = "TASK-CADENCE-30M",
            title = "Bind $30/day & $300 GCP Kill-Switch + FastMCP",
            description = "Verify opencode.json fallback to local-kai-litert & test OTLP :4318 Collector memory_limiter.",
            cadenceMinutes = 30,
            grossErStage = "Situation Modification",
            category = "FinOps & DevOps",
            tags = listOf("30-min", "gcp-300", "fastmcp", "opencode"),
            colorHex = "#FFB800",
            dueDate = "2026-11-15",
            estimatedCostUsd = 1.33,
            roiImpactLabel = "100% Budget Safety",
            url = "https://console.cloud.google.com"
        ),
        SynergyTaskItem(
            id = "task_60m_zenodo",
            sku = "TASK-CADENCE-60M",
            title = "Run 5-Day WhatIf-Review & Quiet Funnel DOI",
            description = "Compile MCII If-Then rules into evograyops_actions & push verified notebook via GitHub -> OSF -> Zenodo -> Binder.",
            cadenceMinutes = 60,
            grossErStage = "Response Modulation",
            category = "Evo Bio & Proof",
            tags = listOf("60-min", "zenodo", "osf", "binder", "mcii"),
            colorHex = "#BD00FF",
            dueDate = "2026-11-17",
            estimatedCostUsd = 0.0,
            roiImpactLabel = "4.15x M_CF Lift",
            url = "https://zenodo.org"
        )
    )
}

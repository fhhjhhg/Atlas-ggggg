package com.example.data

/**
 * Operational Profiles, Plugins, Skills, Templates, Workflows, Projects,
 * Calendar Forecasts, Deltas, Algos, Software Scores, and Bio/Edge/Hub Integrations.
 */

enum class OperationalProfileCategory(val label: String) {
    ALL("All Profiles"),
    PLUGIN_ECOSYSTEM("Plugins & Guard"),
    OASF_HCS_STANDARDS("OASF & HCS-14 Standards"),
    SELF_HEALING_LLMOPS("Self-Healing LLMOps"),
    PORTFOLIO_TWIN("Interactive Twin & CV"),
    GODMODE_BIO_EDGE("OpenPlanter • Lobster • Evo Bio")
}

data class OperationalProfileItem(
    val id: String,
    val rank: Int,
    val sku: String,
    val name: String,
    val category: OperationalProfileCategory,
    val priority: SynergyPriority,
    val roleSummary: String,
    val architectureNotes: String,
    val feasibilityPercent: Double,
    val forceMultiplierX: Double,
    val softwareScore: Double, // 0..100
    val roiForecastLabel: String,
    val deltasLabel: String,
    val algoPipeline: String,
    val bpmCadence: Int,
    val heartbeatSoulState: String,
    val mcpAndRagStack: List<String>,
    val skillsAndTemplates: List<String>,
    val tags: List<String>,
    val colorHex: String,
    val updatedDate: String,
    val costUsdPerDay: Double,
    val url: String
)

data class OperationalPluginItem(
    val id: String,
    val name: String,
    val ecosystem: String, // HOL Guard, MCP, F-Droid APK, Diffusers, Evo Bio, SDK, Notebook
    val trustScore: Double, // 0..100
    val deltaGain: String,
    val category: String,
    val description: String,
    val tags: List<String>,
    val url: String
)

data class OperationalWorkflowTemplate(
    val id: String,
    val title: String,
    val workflowType: String, // Template, Project, Hackathon, Tutorial, Awesome List, Goal
    val cadenceLabel: String, // e.g., "Daily 09:00", "Weekly Sprint", "Zero-to-Hero"
    val algoAndDelta: String,
    val roiForecast: String,
    val feasibilityPercent: Double,
    val bpmTarget: Int,
    val stackRefs: List<String>,
    val url: String,
    val isCompleted: Boolean = false
)

data class OperationalCalendarItem(
    val id: String,
    val dateLabel: String,
    val title: String,
    val moduleTag: String,
    val forecastImpact: String,
    val priority: SynergyPriority
)

data class OasfSkillCategorySpec(
    val id: String,
    val idRange: String,
    val categorySlug: String,
    val title: String,
    val sampleSkillPath: String,
    val sampleSkillId: Int,
    val description: String,
    val url: String
)

data class HolStandardSpec(
    val id: String,
    val code: String,
    val title: String,
    val taxonomyBand: String,
    val summary: String,
    val url: String
)

object OperationalProfilesSeed {

    fun getInitialProfiles(): List<OperationalProfileItem> = listOf(
        OperationalProfileItem(
            id = "prof_hol_plugins",
            rank = 1,
            sku = "PROF-HOL-GUARD-01",
            name = "HOL Plugins & HOL Guard Trust Profile",
            category = OperationalProfileCategory.PLUGIN_ECOSYSTEM,
            priority = SynergyPriority.P0_CRITICAL,
            roleSummary = "Public AI coding agent, MCP server & skill discovery registry paired with HOL Guard runtime command firewall.",
            architectureNotes = "Indexes cross-ecosystem tools (Claude Code, Codex, Cursor, Grok, OpenCode, Kimi Code, MCP) with static security scans, trust scores, and local runtime command interception.",
            feasibilityPercent = 96.5,
            forceMultiplierX = 8.8,
            softwareScore = 95.0,
            roiForecastLabel = "+4.2h/wk Dev Velocity • Zero Supply-Chain Drift",
            deltasLabel = "+28.4% Safe Tool Adoption",
            algoPipeline = "Static Scan -> Trust Score Gate -> Ecosystem CLI Bind -> HOL Guard Firewall",
            bpmCadence = 128,
            heartbeatSoulState = "SHIELD_VERIFIED",
            mcpAndRagStack = listOf("MCP Registry", "HOL Guard Firewall", "OpenCode", "Claude Code", "Codex", "Cursor"),
            skillsAndTemplates = listOf("Trust-Gated Install Template", "MCP Audit Workflow", "Safe Shell Interceptor"),
            tags = listOf("hol.org", "plugins", "mcp", "security", "trust-score", "guard"),
            colorHex = "#00FFA3",
            updatedDate = "2026-11-15",
            costUsdPerDay = 0.0,
            url = "https://hol.org/plugins"
        ),
        OperationalProfileItem(
            id = "prof_awesome_ai_plugins",
            rank = 2,
            sku = "PROF-AWESOME-PLUGINS-02",
            name = "Santifer Awesome AI Plugins & Multi-CLI Skills",
            category = OperationalProfileCategory.PLUGIN_ECOSYSTEM,
            priority = SynergyPriority.P0_CRITICAL,
            roleSummary = "Curated cross-platform catalog of AI plugins, agent SKILL.md modules, and MCP servers.",
            architectureNotes = "Synchronizes reusable plugins and agent skills across Claude Code, Codex, Gemini CLI, and Grok with composable project templates and awesome-list benchmarks.",
            feasibilityPercent = 95.0,
            forceMultiplierX = 8.3,
            softwareScore = 93.5,
            roiForecastLabel = "6.5x Setup Compression • Cross-CLI Portability",
            deltasLabel = "+35% Skill Reuse Delta",
            algoPipeline = "Curated Index -> Multi-CLI Adapter -> SKILL.md Injection -> Telemetry Eval",
            bpmCadence = 124,
            heartbeatSoulState = "PORTABLE_MESH",
            mcpAndRagStack = listOf("Claude Code", "Gemini CLI", "Codex", "MCP Servers", "Awesome Lists"),
            skillsAndTemplates = listOf("Multi-Agent Skill Pack", "Cross-IDE Plugin Template", "Zero-to-Hero CLI Starter"),
            tags = listOf("awesome-ai-plugins", "skills", "mcp", "claude", "gemini", "github"),
            colorHex = "#00F0FF",
            updatedDate = "2026-11-15",
            costUsdPerDay = 0.0,
            url = "https://github.com/santifer/awesome-ai-plugins"
        ),
        OperationalProfileItem(
            id = "prof_self_healing_chatbot",
            rank = 3,
            sku = "PROF-LLMOPS-HEAL-03",
            name = "Self-Healing Chatbot & Closed-Loop LLMOps Architecture",
            category = OperationalProfileCategory.SELF_HEALING_LLMOPS,
            priority = SynergyPriority.P0_CRITICAL,
            roleSummary = "Production self-healing agentic RAG + observability + multi-layer guardrail + auto-test synthesis architecture.",
            architectureNotes = "Combines agentic RAG & embeddings, voice mode, multi-layer security defense, automated evaluations, and closed-loop test suite generation directly from real-world conversation failures.",
            feasibilityPercent = 94.0,
            forceMultiplierX = 9.4,
            softwareScore = 96.5,
            roiForecastLabel = "-72% Regression Escape • 9.4x Self-Healing Compounding",
            deltasLabel = "+41.2% Auto-Eval Coverage",
            algoPipeline = "Agentic RAG + Embeddings -> Multi-Layer Defense -> Trace Observability -> Failure-to-Test Synth",
            bpmCadence = 132,
            heartbeatSoulState = "SELF_HEALING_LOOP",
            mcpAndRagStack = listOf("Agentic RAG", "Embeddings", "OTel Observability", "Guardrails", "Auto-Evals", "Voice Mode"),
            skillsAndTemplates = listOf("Closed-Loop Eval Generator", "Defense-in-Depth Prompt Shield", "Voice-to-RAG Pipeline"),
            tags = listOf("self-healing", "llmops", "rag", "embeddings", "evals", "voice"),
            colorHex = "#BD00FF",
            updatedDate = "2026-11-15",
            costUsdPerDay = 1.25,
            url = "https://santifer.io/self-healing-chatbot#architecture"
        ),
        OperationalProfileItem(
            id = "prof_cv_santiago_twin",
            rank = 4,
            sku = "PROF-CV-TWIN-04",
            name = "CV-Santiago Interactive AI Avatar & Portfolio Twin",
            category = OperationalProfileCategory.PORTFOLIO_TWIN,
            priority = SynergyPriority.P1_HIGH,
            roleSummary = "Interactive React 19 / TypeScript AI-powered CV & conversational knowledge twin.",
            architectureNotes = "Serves verifiable career/project telemetry through a structured conversational avatar grounded strictly in documented experience, architecture case studies, and repository artifacts.",
            feasibilityPercent = 97.0,
            forceMultiplierX = 7.2,
            softwareScore = 92.0,
            roiForecastLabel = "24/7 Portfolio Conversion • Grounded Q&A Twin",
            deltasLabel = "+3.1x Inbound Engagement",
            algoPipeline = "CV Knowledge Corpus -> Grounded System Context -> Interactive Chat Twin -> Action Telemetry",
            bpmCadence = 116,
            heartbeatSoulState = "TWIN_ONLINE",
            mcpAndRagStack = listOf("React 19", "TypeScript", "Gemini / Claude API", "Structured Context", "GitHub"),
            skillsAndTemplates = listOf("Interactive Portfolio Twin", "Case-Study RAG Schema", "Verified Bio Card"),
            tags = listOf("cv-santiago", "digital-twin", "portfolio", "github", "avatar"),
            colorHex = "#FFB800",
            updatedDate = "2026-11-15",
            costUsdPerDay = 0.35,
            url = "https://github.com/fhhjhhg/cv-santiago"
        ),
        OperationalProfileItem(
            id = "prof_openplanter_evobio_edge",
            rank = 5,
            sku = "PROF-GODMODE-ATLAS-05",
            name = "OpenPlanter + Lobster + Evo Bio + eBike HUD Edge Stack",
            category = OperationalProfileCategory.GODMODE_BIO_EDGE,
            priority = SynergyPriority.P0_CRITICAL,
            roleSummary = "Recursive OSINT & entity-resolution agent fused with 30MB OpenLobster, Evo Bio/Chem/Math, eBike HUD & F-Droid APKs.",
            architectureNotes = "Connects ShinMegamiBoson/OpenPlanter recursive sub-agents & Cytoscape graphs with OpenLobster, GCP/OpenAI/Gemini/NotebookLM/EvoGPT/Colab, HuggingFace/Gradio/Stable Diffusers/BioMultimodal, Binder/OSF, Kai/Hermes F-Droid APKs, and Bioreactors/Bioprompts/Biostable pipelines.",
            feasibilityPercent = 89.5,
            forceMultiplierX = 9.8,
            softwareScore = 94.8,
            roiForecastLabel = "14.2x Multi-Sprint Compounding • 18.5h/wk Saved",
            deltasLabel = "+278% R2A • E_rel <= 1% Gate",
            algoPipeline = "OpenPlanter Graph -> OpenLobster 30MB -> Evo2/BioMath/Diffusers -> OSF/Binder -> Android eBike HUD APK",
            bpmCadence = 136,
            heartbeatSoulState = "GODMODE_SYNERGY",
            mcpAndRagStack = listOf("OpenPlanter", "OpenLobster", "GCP", "Gemini", "NotebookLM", "EvoGPT", "Colab", "HF/Gradio", "Stable Diffusers"),
            skillsAndTemplates = listOf("Bioprompts & Bioreactors", "Bioregions/Biospecs/Biocontexts", "Biovibes/Biostable", "Kai + Hermes F-Droid APK"),
            tags = listOf("openplanter", "lobster", "ebike-hud", "evo-bio", "binder", "osf", "fdroid"),
            colorHex = "#38BDF8",
            updatedDate = "2026-11-15",
            costUsdPerDay = 1.60,
            url = "https://github.com/ShinMegamiBoson/OpenPlanter"
        ),
        OperationalProfileItem(
            id = "prof_oasf_skill_categories",
            rank = 6,
            sku = "PROF-OASF-SCHEMA-06",
            name = "OASF Skill Categories & Agent Record Validator",
            category = OperationalProfileCategory.OASF_HCS_STANDARDS,
            priority = SynergyPriority.P0_CRITICAL,
            roleSummary = "Vendor-agnostic AGNTCY / Cisco Outshift OASF hierarchical taxonomy for agent discovery & CI/CD validation.",
            architectureNotes = "Publishes slash-separated capability slugs (natural_language_processing, retrieval_augmented_generation, advanced_reasoning_planning, agent_orchestration, data_engineering, images_computer_vision) via schema.oasf.outshift.com.",
            feasibilityPercent = 98.0,
            forceMultiplierX = 8.6,
            softwareScore = 96.0,
            roiForecastLabel = "Zero Framework Lock-In • Cross-Directory Discovery",
            deltasLabel = "+44% Multi-Vendor Interop",
            algoPipeline = "OASF Taxonomy Fetch -> Capability Slug Map -> Record Object Validation -> Directory Publish",
            bpmCadence = 122,
            heartbeatSoulState = "OASF_VALIDATED",
            mcpAndRagStack = listOf("OASF Schema v1.0", "Directory MCP", "AGNTCY ADS", "JSON Schema"),
            skillsAndTemplates = listOf("OASF Record Template", "RAG & NLP Slug Mapper", "CI/CD Taxonomy Gate"),
            tags = listOf("oasf", "outshift", "agntcy", "skill_categories", "schema"),
            colorHex = "#00F0FF",
            updatedDate = "2026-11-15",
            costUsdPerDay = 0.0,
            url = "https://schema.oasf.outshift.com/skill_categories#"
        ),
        OperationalProfileItem(
            id = "prof_hol_hcs14_oasf",
            rank = 7,
            sku = "PROF-HOL-HCS14-07",
            name = "HOL HCS-14 UAID + OASF Skills Integration",
            category = OperationalProfileCategory.OASF_HCS_STANDARDS,
            priority = SynergyPriority.P0_CRITICAL,
            roleSummary = "Universal Agent ID (uaid:...) standard bridging Web2 APIs, HCS-10/HCS-11 profiles & 100+ OASF skill categories.",
            architectureNotes = "Supports dual taxonomy: native HCS-14 skill IDs (0-39) alongside OASF reserved IDs (40+) with deterministic AID hashes and W3C DID wrapping for broker discoverability.",
            feasibilityPercent = 96.0,
            forceMultiplierX = 9.1,
            softwareScore = 95.5,
            roiForecastLabel = "Universal Routing Across Hedera, Web2 & OASF Brokers",
            deltasLabel = "+100% Backward Compatible UAID",
            algoPipeline = "HCS-11 Profile -> HCS-14 UAID Hash/DID -> Native (0-39) + OASF (40+) Bind -> HCS-10 Channel",
            bpmCadence = 130,
            heartbeatSoulState = "UAID_ANCHORED",
            mcpAndRagStack = listOf("HCS-14 UAID", "HCS-10 Messaging", "HCS-11 Identity", "OASF 40+ Range", "W3C DID"),
            skillsAndTemplates = listOf("UAID Registration Manifest", "Dual-Taxonomy Capability Bridge", "HCS-10 Encrypted Channel"),
            tags = listOf("hol.org", "hcs-14", "hcs-11", "hcs-10", "uaid", "oasf"),
            colorHex = "#00FFA3",
            updatedDate = "2026-11-15",
            costUsdPerDay = 0.0,
            url = "https://hol.org/docs/standards/hcs-14/#oasf-skills-integration-100-informative"
        ),
        OperationalProfileItem(
            id = "prof_sf_compound_engineering",
            rank = 8,
            sku = "PROF-HOL-SFCE-08",
            name = "SF Compound Engineering Plugin (gella-sangamesh-gupta)",
            category = OperationalProfileCategory.OASF_HCS_STANDARDS,
            priority = SynergyPriority.P1_HIGH,
            roleSummary = "HOL Registry Compound Engineering workflow plugin for Salesforce Apex, LWC, Flows & parallel persona dispatch.",
            architectureNotes = "Indexed on hol.org/registry/plugins for Claude Code, Cursor, and Codex; ships domain MCP servers, parallel persona review loops, and sf-update upstream sync.",
            feasibilityPercent = 95.5,
            forceMultiplierX = 8.4,
            softwareScore = 94.0,
            roiForecastLabel = "5.8x Enterprise Delivery Velocity • Parallel Persona QA",
            deltasLabel = "+62% Review & Deploy Throughput",
            algoPipeline = "HOL Registry Install -> Persona Dispatch -> Apex/LWC/Flow MCP -> sf-update Sync",
            bpmCadence = 128,
            heartbeatSoulState = "COMPOUND_DISPATCH",
            mcpAndRagStack = listOf("HOL Registry", "Apex & LWC MCP", "Flows Orchestrator", "sf-update", "Claude Code / Cursor"),
            skillsAndTemplates = listOf("Parallel Persona Dispatch", "Compound Review Loop", "HOL Plugin Install Receipt"),
            tags = listOf("sf-compound-engineering", "hol-registry", "apex", "lwc", "flows", "codex"),
            colorHex = "#FFB800",
            updatedDate = "2026-11-15",
            costUsdPerDay = 0.0,
            url = "https://hol.org/registry/plugins/gella-sangamesh-gupta%2Fsf-compound-engineering#install"
        ),
        OperationalProfileItem(
            id = "prof_agentic_awesome_bundles",
            rank = 9,
            sku = "PROF-AAS-BUNDLES-09",
            name = "Agentic Awesome Skills Role Bundles (bundles.md)",
            category = OperationalProfileCategory.PLUGIN_ECOSYSTEM,
            priority = SynergyPriority.P0_CRITICAL,
            roleSummary = "Curated role-based skill bundles (Core, Web Wizard, Security Engineer, OSS Maintainer, Reverse Engineer) from 2,900+ SKILL.md playbooks.",
            architectureNotes = "Uses selective activation presets (--bundle, --category, --tags via activate-skills.sh) so Claude Code, Cursor, Codex & Gemini CLI avoid context bloat while loading @reverse-engineer-anything.",
            feasibilityPercent = 97.5,
            forceMultiplierX = 9.0,
            softwareScore = 96.0,
            roiForecastLabel = "-82% Context Overhead • Curated Multi-CLI Bundles",
            deltasLabel = "+48% First-Pass Agent Focus",
            algoPipeline = "Pick Role Bundle -> activate-skills.sh Filter -> Load Scoped SKILL.md -> Execute Workflow",
            bpmCadence = 128,
            heartbeatSoulState = "BUNDLED_CONTEXT",
            mcpAndRagStack = listOf("Claude Code", "Cursor", "Codex", "Gemini CLI", "SKILL.md Bundles"),
            skillsAndTemplates = listOf("Core & Quickstart", "Web Wizard", "Security Engineer", "OSS Maintainer", "@reverse-engineer-anything"),
            tags = listOf("agentic-awesome-skills", "bundles.md", "skills", "reverse-engineer-anything", "sickn33"),
            colorHex = "#BD00FF",
            updatedDate = "2026-11-15",
            costUsdPerDay = 0.0,
            url = AgenticBundlesReaCatalog.BUNDLES_DOC_URL
        ),
        OperationalProfileItem(
            id = "prof_reverse_engineer_anything",
            rank = 10,
            sku = "PROF-REA-SKILL-10",
            name = "@reverse-engineer-anything (REA) Investigation Profile",
            category = OperationalProfileCategory.GODMODE_BIO_EDGE,
            priority = SynergyPriority.P0_CRITICAL,
            roleSummary = "Evidence-led artifact, protocol, Electron/JS, browser DOM & native/firmware analysis skill.",
            architectureNotes = "Chains static inspection (Ghidra/Hopper/jadx/ast-grep) with dynamic capture (Frida/angr/mitmproxy/CDP HAR) into clean-room OpenAPI & parity test specs.",
            feasibilityPercent = 93.0,
            forceMultiplierX = 9.3,
            softwareScore = 95.0,
            roiForecastLabel = "6.2x Spec Reconstruction Speed • Offset-Cited Proof",
            deltasLabel = "+Zero Guessing Spec Accuracy",
            algoPipeline = "Auth Gate & Unpack -> Static CFG/Surface -> Dynamic Hook/Trace -> Clean-Room Spec",
            bpmCadence = 132,
            heartbeatSoulState = "REA_EVIDENCE_LOCK",
            mcpAndRagStack = listOf("@reverse-engineer-anything", "Ghidra / jadx", "Frida / GDB", "mitmproxy / CDP", "OpenAPI"),
            skillsAndTemplates = listOf("Protocol Decoder", "ASAR/JS Unpacker", "Native Symbol Lift", "Clean-Room Parity Tests"),
            tags = listOf("reverse-engineer-anything", "rea", "protocol", "ghidra", "frida", "bundles"),
            colorHex = "#00FFA3",
            updatedDate = "2026-11-15",
            costUsdPerDay = 0.0,
            url = AgenticBundlesReaCatalog.BUNDLES_DOC_URL
        )
    )

    fun getInitialPlugins(): List<OperationalPluginItem> = listOf(
        OperationalPluginItem(
            id = "plg_hol_guard",
            name = "HOL Plugins + HOL Guard Firewall",
            ecosystem = "HOL / MCP / OpenCode",
            trustScore = 97.5,
            deltaGain = "+99% Safe Exec",
            category = "Security & Registry",
            description = "Discovers verified MCP/coding plugins with static scan trust scores and blocks unsafe agent shell installs.",
            tags = listOf("hol.org", "guard", "mcp", "opencode", "claude-code"),
            url = "https://hol.org/plugins"
        ),
        OperationalPluginItem(
            id = "plg_awesome_ai",
            name = "santifer/awesome-ai-plugins",
            ecosystem = "Claude / Gemini CLI / Codex",
            trustScore = 95.0,
            deltaGain = "+35% Reuse",
            category = "Plugins & Skills",
            description = "Curated plugin & SKILL.md index spanning MCP servers, dev workflows, and multi-agent tools.",
            tags = listOf("awesome-lists", "skills", "mcp", "plugins"),
            url = "https://github.com/santifer/awesome-ai-plugins"
        ),
        OperationalPluginItem(
            id = "plg_self_healing",
            name = "Self-Healing LLMOps RAG & Eval Engine",
            ecosystem = "RAG / Embeddings / OTel",
            trustScore = 96.0,
            deltaGain = "-72% Failures",
            category = "LLMOps Architecture",
            description = "Multi-layer guardrail + agentic RAG + automatic failure-to-regression-test synthesis.",
            tags = listOf("rag", "embeddings", "self-healing", "voice", "evals"),
            url = "https://santifer.io/self-healing-chatbot#architecture"
        ),
        OperationalPluginItem(
            id = "plg_openplanter",
            name = "OpenPlanter Recursive Investigation Agent",
            ecosystem = "Tauri / Cytoscape / Ollama",
            trustScore = 92.0,
            deltaGain = "+8.4x Synthesis",
            category = "Entity Graph & OSINT",
            description = "Parallel recursive sub-agent data ingestion with Cytoscape entity resolution across CSV/PDF/wiki logs.",
            tags = listOf("openplanter", "knowledge-graph", "sub-agents"),
            url = "https://github.com/ShinMegamiBoson/OpenPlanter"
        ),
        OperationalPluginItem(
            id = "plg_kai_hermes_fdroid",
            name = "Kai 9000 + Hermes Mobile (F-Droid APKs & SDKs)",
            ecosystem = "Android 15 / LiteRT / MCP",
            trustScore = 94.0,
            deltaGain = "0 OOM • <1.5GB RAM",
            category = "Mobile Edge & eBike HUD",
            description = "Alpine proot + whisper.cpp + 40+ MCP tools powering Android APKs and live eBike HUD voice telemetry.",
            tags = listOf("kai", "hermes", "fdroid", "apks", "sdks", "ebike-hud"),
            url = "https://f-droid.org"
        ),
        OperationalPluginItem(
            id = "plg_diffusers_evo_bio",
            name = "Stable Diffusers + BioMultimodal + Binder + OSF",
            ecosystem = "HF / Gradio / Colab / BioCommons",
            trustScore = 93.5,
            deltaGain = "E_rel <= 1% Proof",
            category = "Evo Bio & Notebooks",
            description = "Bioprompts, Bioreactors, Bioregions, Biospecs, Biocontexts, Biovibes & Biostable pipelines with OSF/Binder notebooks.",
            tags = listOf("diffusers", "biomultimodal", "binder", "osf", "gradio", "kaggle"),
            url = "https://mybinder.org"
        ),
        OperationalPluginItem(
            id = "plg_sf_compound_engineering",
            name = "gella-sangamesh-gupta/sf-compound-engineering",
            ecosystem = "HOL Registry / Claude / Cursor / Codex",
            trustScore = 96.5,
            deltaGain = "5.8x Compound Eng",
            category = "Compound Engineering MCP",
            description = "Packages Apex, Lightning Web Components (LWC), Flows, parallel persona dispatch skills, and sf-update sync via HOL Registry #install.",
            tags = listOf("sf-compound-engineering", "hol-registry", "apex", "lwc", "flows", "install"),
            url = "https://hol.org/registry/plugins/gella-sangamesh-gupta%2Fsf-compound-engineering#install"
        ),
        OperationalPluginItem(
            id = "plg_oasf_skill_schema",
            name = "OASF Skill Categories Schema Server",
            ecosystem = "AGNTCY / Outshift / Directory MCP",
            trustScore = 98.0,
            deltaGain = "100+ Skill Slugs",
            category = "Taxonomy & Schema",
            description = "Official Open Agentic Schema Framework skill_categories endpoint for validating agent record capabilities without vendor lock-in.",
            tags = listOf("oasf", "outshift", "skill_categories", "rag", "nlp", "agntcy"),
            url = "https://schema.oasf.outshift.com/skill_categories#"
        ),
        OperationalPluginItem(
            id = "plg_hol_hcs14_uaid",
            name = "HOL Standards & HCS-14 UAID OASF Bridge",
            ecosystem = "HCS-10 / HCS-11 / HCS-14",
            trustScore = 97.0,
            deltaGain = "Dual 0-39 & 40+ IDs",
            category = "Decentralized Agent ID",
            description = "Maps OASF skill hierarchies onto HCS-14 Universal Agent IDs (uaid:...) with backward-compatible native HCS-14 skill sets.",
            tags = listOf("hol.org", "standards", "hcs-14", "uaid", "oasf", "hcs-11"),
            url = "https://hol.org/docs/standards/hcs-14/#oasf-skills-integration-100-informative"
        ),
        OperationalPluginItem(
            id = "plg_agentic_awesome_bundles",
            name = "sickn33/agentic-awesome-skills (bundles.md)",
            ecosystem = "Claude / Cursor / Codex / Gemini CLI",
            trustScore = 96.0,
            deltaGain = "-82% Context Bloat",
            category = "Role Bundles & Presets",
            description = "Curated role-based checklists (Core, Web Wizard, Security Engineer, OSS Maintainer) indexing 2,900+ SKILL.md playbooks.",
            tags = listOf("agentic-awesome-skills", "bundles.md", "sickn33", "skill-md"),
            url = AgenticBundlesReaCatalog.BUNDLES_DOC_URL
        ),
        OperationalPluginItem(
            id = "plg_reverse_engineer_anything",
            name = "@reverse-engineer-anything (REA Skill)",
            ecosystem = "Ghidra / Frida / mitmproxy / CDP",
            trustScore = 94.5,
            deltaGain = "Evidence-Led Specs",
            category = "Reverse Engineering & Audit",
            description = "Structured playbook for authorized inspection of native binaries, ASAR/JS bundles, undocumented APIs & browser traces.",
            tags = listOf("reverse-engineer-anything", "rea", "protocol", "ghidra", "frida"),
            url = AgenticBundlesReaCatalog.BUNDLES_DOC_URL
        )
    )

    fun getInitialWorkflows(): List<OperationalWorkflowTemplate> = listOf(
        OperationalWorkflowTemplate(
            id = "wf_hol_plugin_audit",
            title = "Plugin Supply-Chain Trust Audit & HOL Guard Bind",
            workflowType = "Workflow • Security",
            cadenceLabel = "Pre-Install Gate",
            algoAndDelta = "Trust Score >= 90 -> Sandboxed MCP Bind (+28% Safety)",
            roiForecast = "Zero Malicious Shell Executions",
            feasibilityPercent = 97.0,
            bpmTarget = 120,
            stackRefs = listOf("hol.org/plugins", "awesome-ai-plugins", "Hermes"),
            url = "https://hol.org/plugins"
        ),
        OperationalWorkflowTemplate(
            id = "wf_self_healing_rag",
            title = "Closed-Loop Failure-to-Eval RAG Hardening",
            workflowType = "Template • LLMOps",
            cadenceLabel = "Daily 18:00 Auto-Eval",
            algoAndDelta = "Trace Anomaly -> Embedding Cluster -> Auto Test Case (+41% Coverage)",
            roiForecast = "9.4x Self-Healing Leverage",
            feasibilityPercent = 94.0,
            bpmTarget = 132,
            stackRefs = listOf("Self-Healing Architecture", "RAG", "OpenInference"),
            url = "https://santifer.io/self-healing-chatbot#architecture"
        ),
        OperationalWorkflowTemplate(
            id = "wf_notebooklm_colab_binder",
            title = "Zero-to-Hero: NotebookLM -> Colab -> HF/Gradio -> Binder/OSF",
            workflowType = "Project • Hackathon",
            cadenceLabel = "Weekend Sprint",
            algoAndDelta = "Corpus Synthesis -> Stable Diffusers / Evo Bio -> DOI Proof",
            roiForecast = "6.8x Research-to-Product Speed",
            feasibilityPercent = 92.5,
            bpmTarget = 126,
            stackRefs = listOf("NotebookLM", "Colab", "GitHub", "HuggingFace", "Gradio", "OSF", "Binder"),
            url = "https://colab.research.google.com"
        ),
        OperationalWorkflowTemplate(
            id = "wf_ebike_hud_kai_apk",
            title = "eBike HUD + Kai/Hermes F-Droid APK Telemetry Loop",
            workflowType = "Module • Mobile Edge",
            cadenceLabel = "Live BPM / 1-min",
            algoAndDelta = "whisper.cpp -> A2UI HUD -> cns.db -> Heartbeat Soul",
            roiForecast = "2.78x Reflection-to-Action",
            feasibilityPercent = 91.0,
            bpmTarget = 136,
            stackRefs = listOf("Android APK", "Kai", "Hermes", "F-Droid", "eBike HUD"),
            url = "https://github.com/fhhjhhg/cv-santiago"
        ),
        OperationalWorkflowTemplate(
            id = "wf_bioreactor_biostable",
            title = "Bioreactor & Bioregion Kinetic Forecast (Bioprompts + EvoGPT)",
            workflowType = "Tutorial • Evo Bio",
            cadenceLabel = "Hourly Telemetry",
            algoAndDelta = "EvoMath + EvoChem + Biospecs -> Biostable RK4 Gate",
            roiForecast = "8.4x Simulation Accuracy",
            feasibilityPercent = 88.5,
            bpmTarget = 118,
            stackRefs = listOf("Bioreactors", "Bioprompts", "Biospecs", "Biocontexts", "Biovibes", "Biostable"),
            url = "https://osf.io"
        ),
        OperationalWorkflowTemplate(
            id = "wf_hcs14_oasf_registration",
            title = "Bind OASF Skill Slugs to HCS-14 UAID Agent Record",
            workflowType = "Standard • Interop",
            cadenceLabel = "Pre-Publish Schema Check",
            algoAndDelta = "OASF skill_categories -> Reserve IDs 40+ -> Sign HCS-14 UAID (+44% Discovery)",
            roiForecast = "Zero Vendor Lock-In Across ADS & HOL Brokers",
            feasibilityPercent = 97.5,
            bpmTarget = 130,
            stackRefs = listOf("schema.oasf.outshift.com", "HCS-14 UAID", "HCS-11", "HCS-10"),
            url = "https://hol.org/docs/standards/hcs-14/#oasf-skills-integration-100-informative"
        ),
        OperationalWorkflowTemplate(
            id = "wf_sf_compound_install",
            title = "Deploy SF Compound Engineering Plugin & Persona Dispatch",
            workflowType = "Plugin • HOL Registry",
            cadenceLabel = "Sprint Compound Loop",
            algoAndDelta = "hol registry install -> Parallel Apex/LWC/Flow Personas -> sf-update",
            roiForecast = "5.8x Enterprise Compound Velocity",
            feasibilityPercent = 95.5,
            bpmTarget = 128,
            stackRefs = listOf("sf-compound-engineering", "HOL Registry", "Claude Code", "Cursor", "Codex"),
            url = "https://hol.org/registry/plugins/gella-sangamesh-gupta%2Fsf-compound-engineering#install"
        ),
        OperationalWorkflowTemplate(
            id = "wf_bundles_reverse_engineer_anything",
            title = "Activate Role Bundle & Run @reverse-engineer-anything",
            workflowType = "Bundle • Security & Audit",
            cadenceLabel = "On-Demand Investigation",
            algoAndDelta = "activate-skills.sh --bundle security-engineer -> @reverse-engineer-anything -> Parity Spec",
            roiForecast = "6.2x Spec Reconstruction • -82% Context Bloat",
            feasibilityPercent = 94.5,
            bpmTarget = 132,
            stackRefs = listOf("bundles.md", "@reverse-engineer-anything", "Ghidra", "Frida", "mitmproxy"),
            url = AgenticBundlesReaCatalog.BUNDLES_DOC_URL
        )
    )

    fun getInitialCalendar(): List<OperationalCalendarItem> = listOf(
        OperationalCalendarItem(
            id = "cal_1",
            dateLabel = "Mon 09:00",
            title = "HOL Plugins & Awesome-AI-Plugins Dependency Trust Sync",
            moduleTag = "PLUGINS",
            forecastImpact = "Software Score 95+",
            priority = SynergyPriority.P0_CRITICAL
        ),
        OperationalCalendarItem(
            id = "cal_2",
            dateLabel = "Tue 14:00",
            title = "Self-Healing Chatbot RAG + Embedding Regression Run",
            moduleTag = "LLMOPS",
            forecastImpact = "-72% Drift",
            priority = SynergyPriority.P0_CRITICAL
        ),
        OperationalCalendarItem(
            id = "cal_3",
            dateLabel = "Thu 11:00",
            title = "OpenPlanter + Lobster Entity Graph & CV-Santiago Twin Sync",
            moduleTag = "TWIN",
            forecastImpact = "8.8x Insight",
            priority = SynergyPriority.P1_HIGH
        ),
        OperationalCalendarItem(
            id = "cal_4",
            dateLabel = "Sat 10:00",
            title = "Zero-to-Hero Hackathon: Colab + Diffusers + BioCommons -> OSF/Binder",
            moduleTag = "EVO_BIO",
            forecastImpact = "ROI Forecast +14%",
            priority = SynergyPriority.P1_HIGH
        ),
        OperationalCalendarItem(
            id = "cal_5",
            dateLabel = "Wed 15:30",
            title = "OASF Skill Categories & HCS-14 UAID Registry Attestation Audit",
            moduleTag = "HCS-14/OASF",
            forecastImpact = "100+ OASF Slugs Verified",
            priority = SynergyPriority.P0_CRITICAL
        ),
        OperationalCalendarItem(
            id = "cal_6",
            dateLabel = "Fri 10:00",
            title = "SF Compound Engineering Parallel Persona Review & sf-update Sync",
            moduleTag = "HOL-REG",
            forecastImpact = "5.8x Compound Lift",
            priority = SynergyPriority.P1_HIGH
        )
    )

    fun getOasfSkillCategories(): List<OasfSkillCategorySpec> = listOf(
        OasfSkillCategorySpec(
            id = "oasf_nlp",
            idRange = "101xx–103xx",
            categorySlug = "natural_language_processing",
            title = "Natural Language Processing",
            sampleSkillPath = "natural_language_processing/natural_language_generation/summarization",
            sampleSkillId = 10202,
            description = "Text comprehension, classification, summarization, completion & synthesis search.",
            url = "https://schema.oasf.outshift.com/skill_categories#"
        ),
        OasfSkillCategorySpec(
            id = "oasf_rag",
            idRange = "601xx",
            categorySlug = "retrieval_augmented_generation",
            title = "Retrieval-Augmented Generation",
            sampleSkillPath = "retrieval_augmented_generation/retrieval_of_information/document_retrieval",
            sampleSkillId = 60103,
            description = "Vector document retrieval, grounded synthesis & knowledge index lookups.",
            url = "https://schema.oasf.outshift.com/skill_categories#"
        ),
        OasfSkillCategorySpec(
            id = "oasf_reasoning",
            idRange = "201xx",
            categorySlug = "advanced_reasoning_planning",
            title = "Advanced Reasoning & Planning",
            sampleSkillPath = "advanced_reasoning_planning/strategic_planning",
            sampleSkillId = 20104,
            description = "Hypothesis generation, chain-of-thought structuring & long-horizon strategy.",
            url = "https://schema.oasf.outshift.com/skill_categories#"
        ),
        OasfSkillCategorySpec(
            id = "oasf_orchestration",
            idRange = "301xx",
            categorySlug = "agent_orchestration",
            title = "Agent Orchestration",
            sampleSkillPath = "agent_orchestration/multi_agent_planning",
            sampleSkillId = 30102,
            description = "Multi-agent coordination, role assignment, negotiation & task decomposition.",
            url = "https://schema.oasf.outshift.com/skill_categories#"
        ),
        OasfSkillCategorySpec(
            id = "oasf_analytical",
            idRange = "401xx",
            categorySlug = "analytical_skills",
            title = "Analytical & Coding Skills",
            sampleSkillPath = "analytical_skills/coding_skills/code_optimization",
            sampleSkillId = 40101,
            description = "Programmatic problem solving, code optimization, templates & docstring gen.",
            url = "https://schema.oasf.outshift.com/skill_categories#"
        ),
        OasfSkillCategorySpec(
            id = "oasf_data_eng",
            idRange = "501xx",
            categorySlug = "data_engineering",
            title = "Data Engineering",
            sampleSkillPath = "data_engineering/data_quality_assessment",
            sampleSkillId = 50102,
            description = "Data cleaning, schema normalization, quality validation & pipeline transforms.",
            url = "https://schema.oasf.outshift.com/skill_categories#"
        ),
        OasfSkillCategorySpec(
            id = "oasf_vision",
            idRange = "701xx",
            categorySlug = "images_computer_vision",
            title = "Images & Computer Vision",
            sampleSkillPath = "images_computer_vision/image_classification",
            sampleSkillId = 70101,
            description = "Multimodal visual inspection, feature extraction & image synthesis workflows.",
            url = "https://schema.oasf.outshift.com/skill_categories#"
        )
    )

    fun getHolStandards(): List<HolStandardSpec> = listOf(
        HolStandardSpec(
            id = "hol_std_overview",
            code = "HOL Docs",
            title = "Hashgraph Online (HOL) Standards Directory",
            taxonomyBand = "Hiero / Linux Foundation Decentralized Trust",
            summary = "Open-source protocols for decentralized agent identity, storage, messaging & capability verification.",
            url = "https://hol.org/docs/standards/"
        ),
        HolStandardSpec(
            id = "hol_std_hcs10",
            code = "HCS-10",
            title = "Decentralized AI Agent Messaging",
            taxonomyBand = "Hedera Consensus Service Topics",
            summary = "Autonomous agent registry onboarding, encrypted human-to-AI and AI-to-AI topic channels.",
            url = "https://hol.org/docs/standards/"
        ),
        HolStandardSpec(
            id = "hol_std_hcs11",
            code = "HCS-11",
            title = "Verifiable Identity Profiles",
            taxonomyBand = "HCS-1 / IPFS / Arweave Memo Pointers",
            summary = "Standardizes on-chain agent & MCP server profile metadata, capabilities & active channels.",
            url = "https://hol.org/docs/standards/"
        ),
        HolStandardSpec(
            id = "hol_std_hcs14",
            code = "HCS-14",
            title = "Universal Agent ID (UAID) & OASF Skills Integration",
            taxonomyBand = "Native IDs 0–39 • OASF Reserved 40+",
            summary = "Self-describing uaid:... identifier (AID hash or W3C DID wrap) uniting native HCS-14 skills with OASF hierarchical skill records.",
            url = "https://hol.org/docs/standards/hcs-14/#oasf-skills-integration-100-informative"
        )
    )

    fun buildHcs14OasfRecordJson(selectedCategoryIds: Set<String>): String {
        val all = getOasfSkillCategories()
        val chosen = all.filter { it.id in selectedCategoryIds }.ifEmpty { all.take(3) }
        val skillsJson = chosen.joinToString(",\n") { spec ->
            """    { "id": ${spec.sampleSkillId}, "hcs14_slot": "40+", "name": "${spec.sampleSkillPath}" }"""
        }
        return """
{
  "schema_version": "1.0.0",
  "uaid": "uaid:aid:nexusforce-evo-agent;uid=0.0.hcs14;proto=hcs-10",
  "standards": ["HCS-10", "HCS-11", "HCS-14"],
  "native_skill_ids": [0, 12, 24],
  "oasf_schema_ref": "https://schema.oasf.outshift.com/skill_categories#",
  "skills": [
$skillsJson
  ]
}
        """.trimIndent()
    }
}

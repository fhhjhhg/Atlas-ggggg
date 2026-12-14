package com.example.data

/**
 * Complementary AI Standards, Rules, Methods, Quantitative Formulas,
 * Agent Stack Scoreboards, World-Building / Vibe-Coding Glossary & Personas.
 */

enum class KnowledgeTrackSection(val label: String) {
    STANDARDS_RULES("Standards & Rules"),
    FORMULAS_SCOREBOARD("Formulas & Scoreboard"),
    GLOSSARY_PERSONAS("Vibe Coding & World Building"),
    PROJECTS_SYNERGY("Synergized Projects")
}

data class StandardRuleEntry(
    val id: String,
    val code: String,
    val name: String,
    val layer: String, // Context, Transport, UI, Observability, Repo Rules, Identity
    val ruleSummary: String,
    val feasibilityPercent: Double,
    val timeSavedHrsPerWk: Double,
    val roiBoostLabel: String,
    val url: String
)

data class FormulaScoreboardEntry(
    val id: String,
    val title: String,
    val equation: String,
    val thresholdGate: String,
    val stackComponents: List<String>,
    val arenaScore: Double,
    val feasibilityPercent: Double,
    val weeklyHoursGained: Double,
    val deltaGain: String,
    val bpmTarget: Int
)

data class GlossaryPersonaEntry(
    val id: String,
    val term: String,
    val domainTag: String, // Vibe Coding, World Building, Persona, Prompt Spec, Runtime
    val definition: String,
    val promptMaterialsRule: String,
    val linkedStacks: List<String>
)

data class SynergizedProjectBlueprint(
    val id: String,
    val rank: Int,
    val title: String,
    val architectureStack: String,
    val cadenceMinutes: Int,
    val bpmCadence: Int,
    val feasibilityPercent: Double,
    val roiLabel: String,
    val timeSavedHrsPerWk: Double,
    val estCostUsdPerDay: Double,
    val tags: List<String>,
    val referenceUrl: String
)

object StandardsScoreboardsCatalog {

    fun getStandardsAndRules(): List<StandardRuleEntry> = listOf(
        StandardRuleEntry(
            id = "std_mcp",
            code = "MCP",
            name = "Model Context Protocol (Linux Foundation)",
            layer = "Tools, Data & Prompt Contexts",
            ruleSummary = "Standard JSON-RPC contract binding LLMs to local DBs, RAG indexes, Git, Docker & Evo Bio tools with explicit capability scopes.",
            feasibilityPercent = 98.0,
            timeSavedHrsPerWk = 6.5,
            roiBoostLabel = "8.5x Integration Reuse",
            url = "https://modelcontextprotocol.io"
        ),
        StandardRuleEntry(
            id = "std_a2a",
            code = "A2A",
            name = "Agent2Agent Protocol",
            layer = "Cross-Agent Delegation",
            ruleSummary = "Discovers Agent Cards via HTTPS and delegates asynchronous long-running tasks across OpenClaw, CrewAI, OpenHands & Vertex AI.",
            feasibilityPercent = 94.0,
            timeSavedHrsPerWk = 5.0,
            roiBoostLabel = "7.2x Multi-Agent Handoff",
            url = "https://a2a-protocol.org"
        ),
        StandardRuleEntry(
            id = "std_a2ui_agui",
            code = "A2UI / AG-UI",
            name = "Google A2UI + CopilotKit AG-UI",
            layer = "Generative Agent Interfaces",
            ruleSummary = "A2UI emits safe declarative JSON UI components; AG-UI streams bidirectional agent state, diffs, and tool-approval events.",
            feasibilityPercent = 95.0,
            timeSavedHrsPerWk = 4.8,
            roiBoostLabel = "4.5x Faster HUD Delivery",
            url = "https://a2ui.org"
        ),
        StandardRuleEntry(
            id = "std_agents_md",
            code = "AGENTS.md / SKILL.md",
            name = "Repository Agent Rules & Skill Contracts",
            layer = "Repo Instructions & Guardrails",
            ruleSummary = "Unified instruction file governing test commands, security boundaries, code style & tool permissions for OpenCode, Claude Code & Codex.",
            feasibilityPercent = 99.0,
            timeSavedHrsPerWk = 4.2,
            roiBoostLabel = "-64% Agent Rework",
            url = "https://agents.md"
        ),
        StandardRuleEntry(
            id = "std_otel_openinference",
            code = "OTel GenAI + OpenInference",
            name = "CNCF GenAI Semantic Conventions + Arize OpenInference",
            layer = "Observability, Tracing & Evals",
            ruleSummary = "Captures gen_ai.* token/latency/cost attributes and RAG retriever/chain spans cleanly into Phoenix, Langfuse & LangSmith.",
            feasibilityPercent = 96.5,
            timeSavedHrsPerWk = 5.5,
            roiBoostLabel = "9.4x Regression Catch",
            url = "https://github.com/open-telemetry/semantic-conventions-genai"
        ),
        StandardRuleEntry(
            id = "std_ag_ui_repo",
            code = "AG-UI Spec",
            name = "Agent-User Interaction Streaming Standard",
            layer = "Human-in-the-Loop UI",
            ruleSummary = "Standardizes token deltas, state snapshots, and human-approval interrupts across OpenWebUI, LangChain & custom mobile HUDs.",
            feasibilityPercent = 93.5,
            timeSavedHrsPerWk = 3.6,
            roiBoostLabel = "Zero Custom Socket Glue",
            url = "https://docs.ag-ui.com/introduction"
        )
    )

    fun getFormulasAndScoreboards(): List<FormulaScoreboardEntry> = listOf(
        FormulaScoreboardEntry(
            id = "sb_r2a_velocity",
            title = "Reflection-to-Action & Compounding Scoreboard",
            equation = "η_R2A = Verified_Artifacts / Hr  |  M_CF = Π (1 + Δ_sprint)",
            thresholdGate = "η_R2A >= 80 art/hr • Regression Escape < 5%",
            stackComponents = listOf("OpenCode", "OpenClaw", "OpenHands", "AGENTS.md", "MCP"),
            arenaScore = 9.55,
            feasibilityPercent = 96.0,
            weeklyHoursGained = 16.5,
            deltaGain = "+278% R2A Output",
            bpmTarget = 128
        ),
        FormulaScoreboardEntry(
            id = "sb_llmops_eval",
            title = "Closed-Loop RAG & Observability Gate",
            equation = "ArenaScore = 0.30*ROI + 0.25*Stab + 0.15*(Safe + Proof + Ship)",
            thresholdGate = "Faithfulness >= 0.92 • P95 Latency < 2.5s • Cost <= $30/d",
            stackComponents = listOf("Langfuse", "LangSmith", "LangChain", "OpenInference", "OpenWebUI"),
            arenaScore = 9.40,
            feasibilityPercent = 95.0,
            weeklyHoursGained = 11.2,
            deltaGain = "+41% Auto-Eval Coverage",
            bpmTarget = 124
        ),
        FormulaScoreboardEntry(
            id = "sb_sandbox_crew",
            title = "Sandboxed Multi-Agent Container Execution",
            equation = "ROI_net = (Hours_Saved * Rate - Cloud_Spend) / Setup_Hours",
            thresholdGate = "Zero Host Escape • Docker / OpenShell Isolation = 100%",
            stackComponents = listOf("Docker", "OpenShell", "CrewAI", "Vertex AI", "A2A"),
            arenaScore = 9.25,
            feasibilityPercent = 93.0,
            weeklyHoursGained = 12.8,
            deltaGain = "7.46x Net ROI",
            bpmTarget = 130
        ),
        FormulaScoreboardEntry(
            id = "sb_world_twin_bio",
            title = "World-Building Digital Twin & Evo Bio Proof Gate",
            equation = "E_rel = ||Twin_Sim - Empirical|| / ||Empirical|| <= 0.01",
            thresholdGate = "E_rel <= 1% • Binder + OSF + Zenodo Reproducible",
            stackComponents = listOf("Gemini", "NotebookLM", "Colab", "Diffusers", "BioMultimodal", "Binder", "OpenPlanter", "OpenLobster"),
            arenaScore = 9.35,
            feasibilityPercent = 90.0,
            weeklyHoursGained = 14.0,
            deltaGain = "6.8x Research-to-SKU",
            bpmTarget = 120
        )
    )

    fun getGlossaryAndPersonas(): List<GlossaryPersonaEntry> = listOf(
        GlossaryPersonaEntry(
            id = "gl_vibe_coding",
            term = "Vibe Coding + Verification Harness",
            domainTag = "Vibe Coding Glossary",
            definition = "Intent-first natural-language software synthesis bounded by AGENTS.md rules, automated unit/Robolectric tests, and OpenInference traces.",
            promptMaterialsRule = "Context Materials = Schema + Test Contract + Build Gate; never ship uncompiled diffs.",
            linkedStacks = listOf("OpenCode", "OpenHands", "Claude Code", "Gemini", "A2UI")
        ),
        GlossaryPersonaEntry(
            id = "gl_world_building",
            term = "Executable World Building & Digital Twin",
            domainTag = "World Building",
            definition = "Persistent state-machine worlds (35-bed coliving twin, Evo Bio bioreactors, OpenPlanter entity graphs) updated live from sensors & MCP tools.",
            promptMaterialsRule = "Prompt Instructions = State Invariants + Physics/ROI Equations + Telemetry Sink.",
            linkedStacks = listOf("Digital Twin", "OpenPlanter", "OpenLobster", "Diffusers", "Binder")
        ),
        GlossaryPersonaEntry(
            id = "gl_context_spec",
            term = "Context Engineering (Materials • Requirements • Instructions)",
            domainTag = "Prompt Spec",
            definition = "Structured separation of static Materials (files/DOIs), hard Requirements (E_rel <= 1%, $30/d cap), and executable Instructions.",
            promptMaterialsRule = "Inject minimal high-signal RAG chunks + strict JSON output schemas (OASF / A2UI).",
            linkedStacks = listOf("NotebookLM", "Colab", "MCP", "RAG", "LangChain")
        ),
        GlossaryPersonaEntry(
            id = "gl_persona_mesh",
            term = "Multi-Agent Personas (Architect • Prover • Sentinel)",
            domainTag = "Agent Personas",
            definition = "Role-partitioned personas in CrewAI / OpenClaw / SF Compound Engineering: Planner decomposes DAG, Builder edits, Sentinel audits traces.",
            promptMaterialsRule = "Each persona holds a disjoint tool allowlist via MCP & HOL Guard.",
            linkedStacks = listOf("CrewAI", "OpenClaw", "CoPaw", "HOL Guard", "A2A")
        ),
        GlossaryPersonaEntry(
            id = "gl_a2c_aui",
            term = "A2C / A2UI / AUI Control Loop",
            domainTag = "Interface Standards",
            definition = "Agent-to-Context (A2C) grounds live state; Agent-to-UI (A2UI / AUI) renders adaptive Compose cards without free-text parsing.",
            promptMaterialsRule = "Respond with typed Kotlin/JSON cards (NOW / WHY / PROOF) + testTags.",
            linkedStacks = listOf("A2UI", "AG-UI", "A2A", "OpenWebUI", "eBike HUD")
        ),
        GlossaryPersonaEntry(
            id = "gl_heartbeat_bpm",
            term = "Heartbeat Soul & BPM Operational Cadence",
            domainTag = "Cadence & Deltas",
            definition = "Rhythmic scheduler (112–136 BPM telemetry ticks, 15m/60m/daily loops) triggering RAG evals, cost kill-switches & delta checkpoints.",
            promptMaterialsRule = "Every task declares cadenceMinutes, costCeilingUsd, and measurable deltaGain.",
            linkedStacks = listOf("OpenShell", "Docker", "Langfuse", "LangSmith", "Vertex AI")
        )
    )

    fun getSynergizedProjects(): List<SynergizedProjectBlueprint> = listOf(
        SynergizedProjectBlueprint(
            id = "proj_openhands_opencode_crew",
            rank = 1,
            title = "Sandboxed Auto-PR & Eval Factory (OpenCode + OpenHands + CrewAI + Docker)",
            architectureStack = "AGENTS.md + MCP + Docker/OpenShell + OpenHands + Langfuse OTel",
            cadenceMinutes = 30,
            bpmCadence = 132,
            feasibilityPercent = 96.0,
            roiLabel = "9.2x Ship Velocity • 16.5 hrs/wk Saved",
            timeSavedHrsPerWk = 16.5,
            estCostUsdPerDay = 1.40,
            tags = listOf("opencode", "openhands", "crewai", "docker", "langfuse"),
            referenceUrl = "https://github.com/OpenHands/OpenHands"
        ),
        SynergizedProjectBlueprint(
            id = "proj_openwebui_notebook_rag",
            rank = 2,
            title = "Multi-Model Corpus Workbench (OpenWebUI + NotebookLM + Gemini + LangSmith)",
            architectureStack = "OpenClaw + OpenWebUI + Agentic RAG + Colab + LangChain + LangSmith",
            cadenceMinutes = 20,
            bpmCadence = 124,
            feasibilityPercent = 95.0,
            roiLabel = "7.8x Knowledge Synthesis • 11.2 hrs/wk Saved",
            timeSavedHrsPerWk = 11.2,
            estCostUsdPerDay = 0.95,
            tags = listOf("openwebui", "openclaw", "notebooklm", "langsmith", "rag"),
            referenceUrl = "https://github.com/open-webui/open-webui"
        ),
        SynergizedProjectBlueprint(
            id = "proj_world_twin_evobio_binder",
            rank = 3,
            title = "World-Building Twin & Evo Bio Reproducible Lab (OpenPlanter + Diffusers + Binder)",
            architectureStack = "OpenPlanter + OpenLobster + CoPaw + Diffusers + BioMultimodal + Colab + Binder",
            cadenceMinutes = 60,
            bpmCadence = 120,
            feasibilityPercent = 90.0,
            roiLabel = "6.8x Research-to-Product • E_rel <= 1%",
            timeSavedHrsPerWk = 14.0,
            estCostUsdPerDay = 1.80,
            tags = listOf("world-building", "digital-twin", "diffusers", "biomultimodal", "binder"),
            referenceUrl = "https://github.com/ShinMegamiBoson/OpenPlanter"
        )
    )
}

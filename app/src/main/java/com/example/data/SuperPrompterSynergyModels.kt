package com.example.data

/**
 * Ranked, Categorized & Prioritized Synergy, Feasibility, Force-Multiplier
 * & SuperPrompter GPT Domain Models.
 */

enum class SynergyPriority(val label: String, val rankWeight: Int, val colorHex: String) {
    P0_CRITICAL("P0 • Immediate Force Multiplier", 3, "#FF3B6B"),
    P1_HIGH("P1 • High Compounding ROI", 2, "#00FFA3"),
    P2_SCALE("P2 • Horizon & Scale", 1, "#00F0FF")
}

enum class SynergyMatrixCategory(val label: String) {
    ALL("All Domains"),
    AGENT_PROTOCOLS("Hermes / n8n / A2A / AUI"),
    EVO_BIO_LAB("Evo Bio / Bioreactors / DNA"),
    MULTIMODAL_GEN("Diffusers / CoPaw / Gemini"),
    KNOWLEDGE_OPEN_SCI("Colab / HF / Zenodo / OSF"),
    SKU_BOM_GROWTH("BOM / SOW / SaaS / APKs / UGC")
}

enum class SynergySortMode(val label: String) {
    COMPOSITE_RANK("Composite Rank"),
    FORCE_MULTIPLIER("Force Multiplier (x)"),
    FEASIBILITY("Feasibility (%)"),
    TIME_SAVED("Hours Saved / Wk"),
    ARENA_SCORE("Arena Score")
}

data class SynergyForceItem(
    val id: String,
    val rank: Int,
    val sku: String,
    val name: String,
    val category: SynergyMatrixCategory,
    val priority: SynergyPriority,
    val protocolsAndFormats: List<String>, // e.g., A2A, AUI, MCP, n8n, BOM, SOW, BOG, BOS, SPU
    val bioAndStackSpec: String,
    val feasibilityScore: Double, // 0..100 %
    val forceMultiplierX: Double, // e.g., 9.7x
    val compoundingCagrNote: String,
    val weeklyHoursSaved: Double,
    val roiRatio: String,
    val arenaScore: Double,
    val bpmCadence: Int,
    val tags: List<String>,
    val colorHex: String,
    val date: String,
    val costUsd: Double,
    val url: String
) {
    val compositeRankScore: Double
        get() = (priority.rankWeight * 20.0) + (feasibilityScore * 0.35) + (forceMultiplierX * 3.5) + (arenaScore * 3.0)
}

object SuperPrompterSynergyCatalog {

    fun getRankedForceMatrix(): List<SynergyForceItem> = listOf(
        SynergyForceItem(
            id = "syn_hermes_n8n_a2a",
            rank = 1,
            sku = "SPU-A2A-HERMES-01",
            name = "Hermes Agent Skills + n8n + A2A / AUI Mesh",
            category = SynergyMatrixCategory.AGENT_PROTOCOLS,
            priority = SynergyPriority.P0_CRITICAL,
            protocolsAndFormats = listOf("A2A", "AUI", "A2UI", "MCP", "n8n", "SKILL.md"),
            bioAndStackSpec = "Cross-session Hermes skills + n8n event webhooks + A2A agent handshakes emitting A2UI 3-Card HUDs (NOW/WHY/PROOF) with bounded context instructions.",
            feasibilityScore = 96.0,
            forceMultiplierX = 9.7,
            compoundingCagrNote = "2.78x R2A velocity × 4.15x M_CF compounding across weekly sprints",
            weeklyHoursSaved = 18.5,
            roiRatio = "7.46x Net ROI",
            arenaScore = 9.55,
            bpmCadence = 128,
            tags = listOf("hermes", "n8n", "a2a", "aui", "contexts", "instructions"),
            colorHex = "#00FFA3",
            date = "2026-11-14",
            costUsd = 0.0,
            url = "https://n8n.io"
        ),
        SynergyForceItem(
            id = "syn_gemini_notebook_colab",
            rank = 2,
            sku = "SPU-COPAW-GEM-02",
            name = "CoPaw + Gemini + NotebookLM + Colab + GitHub Pipeline",
            category = SynergyMatrixCategory.MULTIMODAL_GEN,
            priority = SynergyPriority.P0_CRITICAL,
            protocolsAndFormats = listOf("Gemini", "CoPaw", "NotebookLM", "Colab", "GitHub", "API"),
            bioAndStackSpec = "Multimodal CoPaw orchestrator routing NotebookLM corpus citations -> Colab GPU notebooks -> GitHub PR actions -> Firebase AI Logic mobile APKs.",
            feasibilityScore = 94.5,
            forceMultiplierX = 8.9,
            compoundingCagrNote = "Eliminates context drift; +22.99% rule compliance (arXiv:2606.12231)",
            weeklyHoursSaved = 14.0,
            roiRatio = "8.20x Dev Lift",
            arenaScore = 9.45,
            bpmCadence = 124,
            tags = listOf("copaw", "gemini", "notebooklm", "colab", "github", "apks"),
            colorHex = "#00F0FF",
            date = "2026-11-14",
            costUsd = 1.33,
            url = "https://notebooklm.google.com"
        ),
        SynergyForceItem(
            id = "syn_evobio_bioreactor_dna",
            rank = 3,
            sku = "SPU-BIO-EVO2-03",
            name = "Evo Bio Atlas: DNA + Bioreactors + Bioprompts + BioCommons",
            category = SynergyMatrixCategory.EVO_BIO_LAB,
            priority = SynergyPriority.P0_CRITICAL,
            protocolsAndFormats = listOf("DNA", "Bioprompts", "Biospecs", "Biocontexts", "Biovibes", "Biostable"),
            bioAndStackSpec = "BioCommons -> EvoLinks -> EvoMath -> EvoChemistry -> Bioreactor telemetry across Bioregions with Biostable verification gates (E_rel <= 1%).",
            feasibilityScore = 88.0,
            forceMultiplierX = 8.4,
            compoundingCagrNote = "Closed-loop in-silico to bioreactor wet-lab iteration",
            weeklyHoursSaved = 11.2,
            roiRatio = "6.80x Yield",
            arenaScore = 9.35,
            bpmCadence = 118,
            tags = listOf("evo-bio", "bioreactors", "bioregions", "evolinks", "evomath", "evochemistry"),
            colorHex = "#38BDF8",
            date = "2026-11-14",
            costUsd = 1.30,
            url = "https://github.com/ArcInstitute/evo2"
        ),
        SynergyForceItem(
            id = "syn_diffusers_hf_gradio_kaggle",
            rank = 4,
            sku = "SPU-MM-DIFF-04",
            name = "Diffusers + BioMultimodal + HuggingFace + Gradio + Kaggle",
            category = SynergyMatrixCategory.MULTIMODAL_GEN,
            priority = SynergyPriority.P1_HIGH,
            protocolsAndFormats = listOf("Diffusers", "BioMultimodal", "HF", "Gradio", "Kaggle", "Tokens"),
            bioAndStackSpec = "Reproducible Diffusers & BioMultimodal checkpoints hosted on HuggingFace Spaces / Gradio UIs with Kaggle dataset benchmarks & API token metering.",
            feasibilityScore = 91.0,
            forceMultiplierX = 7.6,
            compoundingCagrNote = "Instant zero-to-hero inference demos feeding API & SaaS leads",
            weeklyHoursSaved = 9.5,
            roiRatio = "5.90x Reach",
            arenaScore = 9.20,
            bpmCadence = 120,
            tags = listOf("diffusers", "biomultimodal", "huggingface", "gradio", "kaggle", "zero-to-hero"),
            colorHex = "#BD00FF",
            date = "2026-11-14",
            costUsd = 0.85,
            url = "https://huggingface.co/spaces"
        ),
        SynergyForceItem(
            id = "syn_binder_osf_zenodo",
            rank = 5,
            sku = "SPU-SCI-DOI-05",
            name = "Quiet Funnel Proof: Binder + OSF + Zenodo + Verification Gate",
            category = SynergyMatrixCategory.KNOWLEDGE_OPEN_SCI,
            priority = SynergyPriority.P1_HIGH,
            protocolsAndFormats = listOf("Binder", "OSF", "Zenodo", "DOI", "HTTPS", "RK4"),
            bioAndStackSpec = "GitHub -> OSF pre-registration -> Zenodo archival DOI -> interactive MyBinder notebooks gated at NRMSE/E_rel <= 1% for immutable scientific proof.",
            feasibilityScore = 95.0,
            forceMultiplierX = 6.8,
            compoundingCagrNote = "Permanent citable artifacts boosting trust, IP & grant readiness",
            weeklyHoursSaved = 7.4,
            roiRatio = "5.40x Trust",
            arenaScore = 9.30,
            bpmCadence = 112,
            tags = listOf("binder", "osf", "zenodo", "knowledge", "ip", "doi"),
            colorHex = "#00F0FF",
            date = "2026-11-14",
            costUsd = 0.0,
            url = "https://zenodo.org"
        ),
        SynergyForceItem(
            id = "syn_sku_bom_sow_ugc_saas",
            rank = 6,
            sku = "SPU-GROWTH-BOM-06",
            name = "SKU Atlas + BOM/SOW/BOG/BOS + SaaS/APKs + SEO/UGC/Faceless",
            category = SynergyMatrixCategory.SKU_BOM_GROWTH,
            priority = SynergyPriority.P1_HIGH,
            protocolsAndFormats = listOf("SKU", "BOM", "SOW", "BOG", "BOS", "SPU", "APK", "SEO", "UGC"),
            bioAndStackSpec = "Standardized BOM/SOW/BOG/BOS operational playbooks & Gray Solutions pipelines powering Faceless UGC, programmatic SEO, SaaS billing & Android APKs.",
            feasibilityScore = 89.5,
            forceMultiplierX = 8.1,
            compoundingCagrNote = "Converts engineering & bio artifacts into recurring SaaS/APK cashflow",
            weeklyHoursSaved = 12.6,
            roiRatio = "9.10x Revenue",
            arenaScore = 9.10,
            bpmCadence = 132,
            tags = listOf("bom", "sow", "bog", "bos", "saas", "seo", "ugc", "faceless", "gray-solutions"),
            colorHex = "#FFB800",
            date = "2026-11-14",
            costUsd = 1.15,
            url = "https://github.com/fhhjhhg/GPTs"
        ),
        SynergyForceItem(
            id = "syn_superprompter_gpts",
            rank = 7,
            sku = "SPU-META-PROMPT-07",
            name = "SuperPrompter GPT Spec Synthesizer (fhhjhhg/GPTs)",
            category = SynergyMatrixCategory.AGENT_PROTOCOLS,
            priority = SynergyPriority.P0_CRITICAL,
            protocolsAndFormats = listOf("SuperPrompter", "Prompt APIs", "JSON Schema", "Algos"),
            bioAndStackSpec = "Transforms raw files/specs + Role + Goal into strict 5-section Super Prompts (Input, Context, Rules, Step-by-Step Procedure, Examples) without hallucinating.",
            feasibilityScore = 98.0,
            forceMultiplierX = 9.2,
            compoundingCagrNote = "Deterministic prompt compiler eliminating rework across every agent",
            weeklyHoursSaved = 10.5,
            roiRatio = "10.0x Leverage",
            arenaScore = 9.60,
            bpmCadence = 136,
            tags = listOf("superprompter", "gpts", "prompts", "algos", "zero-to-hero"),
            colorHex = "#FF3B6B",
            date = "2026-11-14",
            costUsd = 0.0,
            url = "https://github.com/fhhjhhg/GPTs"
        )
    )

    /**
     * Generates a strict SuperPrompter GPT meta-prompt strictly grounded in the selected file/stack context.
     */
    fun buildSuperPrompterPrompt(
        role: String,
        taskGoal: String,
        selectedItems: List<SynergyForceItem>
    ): String {
        val cleanRole = role.trim().ifBlank { "Principal Autonomous Systems & Bio-Synergy Architect" }
        val cleanGoal = taskGoal.trim().ifBlank {
            "Rank, categorize, prioritize, and synthesize compounding force multipliers across the selected stack with verified feasibility and ROI."
        }
        val activeItems = selectedItems.ifEmpty { getRankedForceMatrix().take(3) }

        val inputTypes = activeItems.flatMap { it.protocolsAndFormats }.distinct().joinToString(", ")
        val avgFeasibility = activeItems.map { it.feasibilityScore }.average()
        val combinedHoursSaved = activeItems.sumOf { it.weeklyHoursSaved }
        val maxMultiplier = activeItems.maxOfOrNull { it.forceMultiplierX } ?: 1.0

        val conceptsBlock = activeItems.joinToString("\n") { item ->
            "- **${item.name}** (${item.sku}, ${item.priority.label}, Feasibility: ${item.feasibilityScore.toInt()}%, Force Multiplier: ${item.forceMultiplierX}x, ArenaScore: ${item.arenaScore}): ${item.bioAndStackSpec} Compounding mechanism: ${item.compoundingCagrNote}."
        }

        val examplesBlock = activeItems.take(2).mapIndexed { index, item ->
            """
Example ${index + 1} (${item.sku} • ${item.category.label}):
  Input Payload: Protocols=[${item.protocolsAndFormats.joinToString(", ")}], Tags=[${item.tags.joinToString(", ")}], Budget=$${item.costUsd}/d
  Expected Output: Priority=${item.priority.label} | Feasibility=${item.feasibilityScore.toInt()}% | Multiplier=${item.forceMultiplierX}x | Time Saved=${item.weeklyHoursSaved} hrs/wk | ROI=${item.roiRatio} | Ref=${item.url}
            """.trimIndent()
        }.joinToString("\n\n")

        return """
# SUPERPROMPTER GPT SPECIFICATION

## Role & Task / Goal
You are **$cleanRole**.
Your primary task/goal is: **$cleanGoal**

## 1. Clearly Defined Input
Provide a structured context bundle containing:
- Target Domain Artifacts & Formats: **$inputTypes**
- Operational Telemetry & Constraints: SKU/BOM/SOW records, daily cost ceiling ($0–$30/day), BPM cadence targets, and verification error thresholds (`E_rel <= 1%`).
- Selected Context Modules (${activeItems.size} active, Combined Time Saved: ${"%.1f".format(combinedHoursSaved)} hrs/wk, Peak Force Multiplier: ${maxMultiplier}x, Avg Feasibility: ${"%.1f".format(avgFeasibility)}%).

## 2. Descriptive Context & Crucial Concepts
This prompt operates strictly over the verified artifacts in your selected NexusForce / Evo Bio Atlas workspace:
$conceptsBlock

Crucial Compounding Concepts:
- **Force Multiplier & Feasibility Ranking**: Prioritize P0 modules with high feasibility (>=88%) and multiplicative leverage (>=7.5x) before scaling to P2 horizon layers.
- **Protocol Interoperability**: Bind agentic skills (`Hermes SKILL.md`, `n8n`, `A2A`, `AUI`, `MCP`) with open-science proof funnels (`Colab`, `HuggingFace`, `Gradio`, `Kaggle`, `OSF`, `Zenodo`, `Binder`) and commercial packaging (`BOM`, `SOW`, `BOG`, `BOS`, `SPU`, `SaaS`, `APKs`, `SEO/UGC/Faceless`).

## 3. Rules to Accomplish the Task
1. Reference **only** entities, SKUs, protocols, formulas, costs, and URLs present in the supplied file/context — never invent unsupported claims.
2. Highlight and explain critical concepts (`A2A/AUI`, `Gross ER / R2A`, `Bioreactor/Biostable gates`, `BOM/SOW/BOG/BOS`, `ROI & ArenaScore`) clearly before emitting recommendations.
3. Score every recommendation explicitly on **Feasibility (%)**, **Force Multiplier (x)**, **Priority Tier (P0/P1/P2)**, **Time Saved (hrs/wk)**, and **Daily Cost ($/d)**.
4. Enforce fail-safe budget caps (`<= $30/day`) and local fallback routing (`local-kai-litert`) when external token budgets spike.

## 4. Step-by-Step Procedure to Accomplish the Task
1. **Ingest & Categorize**: Parse all provided artifacts into canonical categories (${activeItems.map { it.category.label }.distinct().joinToString(" | ")}).
2. **Score Feasibility & Force Multipliers**: Compute composite rank from Priority Weight, Feasibility %, Force Multiplier (x), and ArenaScore.
3. **Synergize Pipelines**: Chain upstream R&D/Bio modules (`BioCommons`, `EvoLinks`, `EvoMath`, `EvoChemistry`, `Diffusers`) into reproducible proof (`Binder`, `OSF`, `Zenodo`) and distribution (`SaaS`, `APKs`, `SEO`, `UGC`).
4. **Emit Actionable Deliverables**: Output ranked tables, BOM/SOW/BOG/BOS task cadences, BPM telemetry triggers, and verified HTTPS references.

## 5. Examples (From Provided Context)
$examplesBlock
        """.trimIndent()
    }
}

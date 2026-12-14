package com.example.data

import java.util.Locale
import kotlin.math.ln
import kotlin.math.pow

/**
 * Modular 1000DXI Force-Multiplier Calculator, Research Paper Benchmarks (ICML 2026 & arXiv corpus),
 * SASE/WAL/NotebookLM/Colab/Kaggle/Gradio/BioMultimodal Templates, BioSpecs/APKs/Overlays,
 * Faceless GrayOps Monetization, and NLP Corpus Glossary.
 */

enum class CorpusSynthesisTab(val label: String) {
    FORCE_1000DXI("1000DXI & ROI"),
    TEMPLATES_PROMPTS("Templates & Prompts"),
    ECOSYSTEMS_APKS("Bio • VLMs • APKs"),
    BENCHMARKS_GLOSSARY("Papers & Glossary"),
    MULTI_PLATFORM_INGEST("Ingestion Spec & Applets"),
    TRI_LLC_R10("Tri-LLC & R10 Apex")
}

enum class CorpusSortMode(val label: String) {
    COMPOUNDING_SCORE("Compounding"),
    ROI_MULTIPLIER("ROI Lift"),
    TIME_SAVED("Time Saved"),
    ARENA_SCORE("ArenaScore")
}

data class DxiForceEvaluation(
    val activeProfiles: Int,
    val structuredContextPct: Double,
    val frictionPct: Double,
    val setupCostUsd: Double,
    val hourlyValueUsd: Double,
    val prestoPinsTarget: Int,
    val dxiMultiplierX: Double,
    val compoundingScore: Double,
    val weeklyHoursSaved: Double,
    val arenaScore: Double,
    val paybackWeeks: Double,
    val corridorRevenueUsd: Double,
    val gateVerdict: String,
    val recommendationSummary: String
)

data class SynthesisAssetBlueprint(
    val id: String,
    val sku: String,
    val title: String,
    val assetType: String,
    val domainLane: String,
    val compoundingScore: Double,
    val roiMultiplierX: Double,
    val weeklyHoursSaved: Double,
    val arenaScore: Double,
    val bpmCadence: Int,
    val feasibilityPct: Double,
    val estCostUsdPerDay: Double,
    val stackComponents: List<String>,
    val synergyFormula: String,
    val zeroTouchPrompt: String,
    val referenceUrl: String
)

data class BioMultimodalApkNode(
    val id: String,
    val name: String,
    val layerGroup: String,
    val capabilities: String,
    val bioSpecContext: String,
    val runtimeTarget: String,
    val gateRule: String,
    val referenceUrl: String
)

data class ResearchPaperBenchmarkEntry(
    val id: String,
    val citationTag: String,
    val title: String,
    val corpusScale: String,
    val keyMetrics: String,
    val operationalTakeaway: String,
    val roiBoostLabel: String,
    val stackTags: List<String>,
    val referenceUrl: String
)

data class NlpCorpusGlossaryItem(
    val id: String,
    val term: String,
    val topicGroup: String,
    val definition: String,
    val formulaOrSpec: String,
    val linkedTags: List<String>
)

data class CorpusSynergySummary(
    val selectedCount: Int,
    val combinedCompoundingScore: Double,
    val totalWeeklyHoursSaved: Double,
    val avgArenaScore: Double,
    val totalDailyCostUsd: Double,
    val synthesizedFormula: String,
    val synthesizedPrompt: String
)

object ResearchCorpusSynthesisCatalog {

    fun evaluate1000Dxi(
        activeProfiles: Int,
        structuredContextPct: Double,
        frictionPct: Double,
        setupCostUsd: Double = 300.0,
        hourlyValueUsd: Double = 65.0,
        prestoPinsTarget: Int = 200
    ): DxiForceEvaluation {
        val safeProfiles = activeProfiles.coerceIn(1, 1000)
        val contextRatio = (structuredContextPct.coerceIn(10.0, 100.0)) / 100.0
        val frictionRatio = (frictionPct.coerceIn(1.0, 90.0)) / 100.0
        val automationEfficiency = 1.0 - frictionRatio

        // Non-linear leverage from SASE specs + WAL memory + parallel skill reuse
        val profileLogBoost = ln(safeProfiles.toDouble() + 2.0) / ln(1002.0)
        val rawLeverage = (1.0 + 999.0 * profileLogBoost.pow(1.65) * contextRatio * automationEfficiency)
        val dxiMultiplier = rawLeverage.coerceIn(1.0, 1000.0)

        // 1 DXI gain yields ~13 min/wk; profile portfolio compounds across sprints
        val weeklyHours = ((safeProfiles * 0.032) + (dxiMultiplier * 0.013 * (13.0 / 6.0))) *
            contextRatio * automationEfficiency
        val compounding = ((1.0 + (dxiMultiplier / 85.0)) * contextRatio * (1.0 + automationEfficiency))
            .coerceIn(1.0, 99.9)

        val roiComponent = ((dxiMultiplier / 1000.0) * 10.0).coerceIn(3.5, 10.0)
        val stabilityComponent = (contextRatio * 10.0).coerceIn(2.0, 10.0)
        val safetyComponent = ((1.0 - frictionRatio * 0.65) * 10.0).coerceIn(3.0, 10.0)
        val proofComponent = (7.2 + 2.8 * contextRatio).coerceIn(0.0, 10.0)
        val shippingComponent = (6.8 + 3.2 * automationEfficiency).coerceIn(0.0, 10.0)

        val arena = 0.30 * roiComponent +
            0.25 * stabilityComponent +
            0.15 * safetyComponent +
            0.15 * proofComponent +
            0.15 * shippingComponent

        val weeklyDollarValue = weeklyHours * hourlyValueUsd
        val payback = (setupCostUsd / weeklyDollarValue.coerceAtLeast(25.0)).coerceAtLeast(0.05)
        val corridorYield = prestoPinsTarget.coerceIn(0, 900) * 30.0

        val verdict = when {
            arena >= 8.5 -> "ARENA >= 8.5 • LOCK DEFAULTS & SCALE"
            arena >= 6.5 -> "OPTIMIZE CONTEXT SPEC & CUT FRICTION"
            else -> "ARENA < 6.5 • HALT & SIMPLIFY PIPELINE"
        }

        val recommendation = when {
            frictionPct > 35.0 ->
                "High friction detected: compile .cursor/rules + CLAUDE.md (+22.99% adherence) & DSPy MIPROv2 before scaling."
            structuredContextPct < 75.0 ->
                "Lift structured context density with WAL SESSION-STATE.md + NotebookLM grounded DOIs to unlock >= 8.5 ArenaScore."
            else ->
                "Optimal compounding regime: fan out OpenHands git-worktree PRs + run OSSEP $30/pin corridor sweeps at $0-$30/d cap."
        }

        return DxiForceEvaluation(
            activeProfiles = safeProfiles,
            structuredContextPct = structuredContextPct,
            frictionPct = frictionPct,
            setupCostUsd = setupCostUsd,
            hourlyValueUsd = hourlyValueUsd,
            prestoPinsTarget = prestoPinsTarget,
            dxiMultiplierX = dxiMultiplier,
            compoundingScore = compounding,
            weeklyHoursSaved = weeklyHours,
            arenaScore = arena,
            paybackWeeks = payback,
            corridorRevenueUsd = corridorYield,
            gateVerdict = verdict,
            recommendationSummary = recommendation
        )
    }

    fun getBlueprints(): List<SynthesisAssetBlueprint> = listOf(
        SynthesisAssetBlueprint(
            id = "bp_sase_1000dxi_master",
            sku = "EVO-SASE-1000DXI-01",
            title = "Atlas Godmode SASE SE4A + 1000 Profiles Master Spec",
            assetType = "Spec • Context • Template",
            domainLane = "SASE & Autonomous Engineering",
            compoundingScore = 96.8,
            roiMultiplierX = 94.0,
            weeklyHoursSaved = 18.5,
            arenaScore = 9.58,
            bpmCadence = 132,
            feasibilityPct = 97.0,
            estCostUsdPerDay = 1.25,
            stackComponents = listOf("SPEC.md", "CLAUDE.md", "SESSION-STATE.md WAL", "MRP.json", "OpenClaw"),
            synergyFormula = "DXI = (Active_Profiles * SASE_Context) / Manual_Friction | Gate: Arena >= 8.5",
            zeroTouchPrompt = "SYSTEM CONFIGURATION: You are SASE SE4A Orchestrator. Read SPEC.md + SESSION-STATE.md WAL. Execute only inside sandboxed worktrees, emit MRP.json test proof, and reject manual edits lacking non-interactive verification.",
            referenceUrl = "https://arxiv.org/abs/2606.12231"
        ),
        SynthesisAssetBlueprint(
            id = "bp_notebooklm_icml_editor",
            sku = "EVO-NLM-ICML2026-02",
            title = "NotebookLM + Gemini Apex Investigation Editor Payload",
            assetType = "One-Tap Prompt • Research Context",
            domainLane = "Knowledge Synthesis & Citations",
            compoundingScore = 94.2,
            roiMultiplierX = 62.5,
            weeklyHoursSaved = 14.0,
            arenaScore = 9.44,
            bpmCadence = 124,
            feasibilityPct = 98.0,
            estCostUsdPerDay = 0.65,
            stackComponents = listOf("NotebookLM", "Gemini Pro", "OpenRouter", "OSF DOIs", "Evidence Chain"),
            synergyFormula = "Claim -> [Citation Doc & Section] -> Confidence >= 0.90 | 15-Min Deploy",
            zeroTouchPrompt = "SYSTEM CONFIGURATION: You are EVO INVESTIGATION EDITOR & GROUNDED SYNTHESIS ENGINE. 1. Synthesize EXCLUSIVELY from uploaded sources using [Claim -> Citation -> Confidence]. 2. Output header SKU EVO-GODMODE-[LANE]-R01. 3. Include Executive Summary, Evidence Matrix, GrayOps Risk (1-5 + Rollback), and Next 10 Actions sorted by ROI & Speed.",
            referenceUrl = "https://notebooklm.google.com"
        ),
        SynthesisAssetBlueprint(
            id = "bp_colab_kaggle_gradio_bio",
            sku = "EVO-BIO-COLAB-GRADIO-03",
            title = "Colab • Kaggle • Gradio • BioMultimodal Evo2 Lab Template",
            assetType = "Notebook • Gradio • BioSpec",
            domainLane = "Bioinformatics & Open Science",
            compoundingScore = 92.6,
            roiMultiplierX = 48.0,
            weeklyHoursSaved = 15.2,
            arenaScore = 9.31,
            bpmCadence = 120,
            feasibilityPct = 92.5,
            estCostUsdPerDay = 1.60,
            stackComponents = listOf("Google Colab", "Kaggle Kernels", "Hugging Face Gradio", "Evo2 131k", "MyBinder", "OSF"),
            synergyFormula = "E_rel = ||Twin_Sim - Empirical|| / ||Empirical|| <= 1% | BioAgent 10-Pipeline Gate",
            zeroTouchPrompt = "Initialize a reproducible Kaggle/Colab + Gradio workflow wrapping BioPrompts -> Bioregions -> BioSpecs. Pin seeds, cross-check RK4/DESeq2/STAR outputs against ground truth with E_rel <= 1.0%, and mint Binder + OSF artifact hashes.",
            referenceUrl = "https://github.com/ArcInstitute/evo2"
        ),
        SynthesisAssetBlueprint(
            id = "bp_diffusers_flux_vlm_sku",
            sku = "EVO-DIFFUSERS-VLM-04",
            title = "Stable Diffusers / FLUX.1 + Qwen2.5-VL Asset & Table Forge",
            assetType = "Diffuser Pipeline • VLM Plugin",
            domainLane = "Multimodal Transformers & Media",
            compoundingScore = 90.4,
            roiMultiplierX = 39.5,
            weeklyHoursSaved = 11.8,
            arenaScore = 9.18,
            bpmCadence = 128,
            feasibilityPct = 94.0,
            estCostUsdPerDay = 1.90,
            stackComponents = listOf("HF Diffusers", "FLUX.1-dev", "T5-XXL 8bit", "Qwen2.5-VL", "VAM Action Chunk"),
            synergyFormula = "VLM_Grounding >= 0.82 * Guidance_w(7.5..12.0) | Symbolic Sum Cross-Check",
            zeroTouchPrompt = "Run VLM cross-attention grounding before generating FLUX/SD3.5 technical diagrams. Verify extracted PDF/chart tables symbolically (sum-check = 0 drift) and lock deterministic seeds.",
            referenceUrl = "https://github.com/huggingface/diffusers"
        ),
        SynthesisAssetBlueprint(
            id = "bp_faceless_grayops_monetization",
            sku = "EVO-MONETIZE-QUIET-05",
            title = "Faceless GrayOps • Quiet Authority & OSSEP Corridor Playbook",
            assetType = "Monetization • Dual-LLC • Field",
            domainLane = "Knowledge Monetization & Arbitrage",
            compoundingScore = 91.9,
            roiMultiplierX = 55.0,
            weeklyHoursSaved = 12.5,
            arenaScore = 9.26,
            bpmCadence = 126,
            feasibilityPct = 93.5,
            estCostUsdPerDay = 0.85,
            stackComponents = listOf("AssetCo LLC #1", "OpCo LLC #2", "Zenodo DOIs", "Presto $30 Pins", "Whizz Storm 1"),
            synergyFormula = "Corridor_Net = Pins * $30 + Anchor_Audits - Transit | Dual-LLC $0 DTI Leak",
            zeroTouchPrompt = "Enforce Dual-LLC isolation (AssetCo = $0 unsecured card debt; OpCo = HaaS + Zenodo DOI citations). Batch Chicago/Milwaukee OSSEP purple pins ($30/pin) along Metra UP-N / e-bike loops and flush daily receipts to WAL.",
            referenceUrl = "https://zenodo.org"
        ),
        SynthesisAssetBlueprint(
            id = "bp_frontier_or_evolve_dspy",
            sku = "EVO-OR-CORAL-DSPY-06",
            title = "Self-Evolving FrontierOR + DSPy + TextGrad Auto-Compiler",
            assetType = "Algorithm • Skill • Optimizer",
            domainLane = "Optimization & Prompt Evolution",
            compoundingScore = 93.4,
            roiMultiplierX = 71.0,
            weeklyHoursSaved = 13.4,
            arenaScore = 9.39,
            bpmCadence = 130,
            feasibilityPct = 91.0,
            estCostUsdPerDay = 1.40,
            stackComponents = listOf("FrontierOR", "CORAL/OpenEvolve", "DSPy MIPROv2", "TextGrad", "Arize Phoenix"),
            synergyFormula = "QTE: Gap <= 1% Gurobi & Time <= Gurobi | Hard Solve Jump: 51% -> 78%",
            zeroTouchPrompt = "Replace single-shot heuristics with CORAL/OpenEvolve evolutionary loops guarded by FrontierOR QTE metrics (<=1% gap, <= solver runtime) and log every span to Arize Phoenix OpenTelemetry :4318.",
            referenceUrl = "https://arxiv.org/abs/2605.25246"
        )
    )

    fun getBioMultimodalAndApkNodes(): List<BioMultimodalApkNode> = listOf(
        BioMultimodalApkNode(
            id = "node_bioprompts_reactors",
            name = "BioPrompts • BioReactors • BioRegions • BioSpecs • BioContexts",
            layerGroup = "BioMultimodal & EvoBio Stack",
            capabilities = "StripedHyena 131k ORF pruning, RK4 bioreactor ODE telemetry, AlphaFold3 pLDDT >= 85 structure alignment & kraken2/DESeq2/STAR QC gates.",
            bioSpecContext = "Biovibes -> Bioregions (Target loci) -> Biospecs (FASTQ/VCF schema) -> Biocontexts (Metadata invariants)",
            runtimeTarget = "Colab A100 • Kaggle • Together Evo-1-131k • MyBinder • OSF",
            gateRule = "Reject decoy genomes & prompt bloat (-28% failure defense) | E_rel <= 1%",
            referenceUrl = "https://github.com/ArcInstitute/evo2"
        ),
        BioMultimodalApkNode(
            id = "node_kai_hermes_fdroid",
            name = "Kai 9000 APK • Hermes F-Droid • Alpine proot Edge Mesh",
            layerGroup = "Android APKs • Overlays • SDKs",
            capabilities = "Runs llama.cpp & whisper.cpp offline (<1.5GB RAM, $0/d), handles ;now / ;log macro triggers, Zero-Touch offline SQLite WAL + GPS corridor telemetry.",
            bioSpecContext = "F-Droid FOSS SDKs • MOBILECYBENCH hardened exported IPC receivers • Non-blocking HUD",
            runtimeTarget = "Android API 26–35 • Termux/Alpine proot • XREAL 3-Card Overlay (NOW/WHY/PROOF)",
            gateRule = "No exported receiver leaks (CVE-2026-54318 check) • <1.5GB RAM budget",
            referenceUrl = "https://f-droid.org"
        ),
        BioMultimodalApkNode(
            id = "node_vlms_vams_transformers",
            name = "VLMs • VAMs • Multimodal Transformers • Gradio Spaces",
            layerGroup = "Open Inference & World Models",
            capabilities = "Qwen2.5-VL cross-attention table/defect grounding, 16-step VAM action diffusion chunks (20->5 steps fast-path), and SD 3.5 / FLUX rectified flows.",
            bioSpecContext = "Cross-modal late-interaction reranking (Recall@10 nDCG >= 0.75) & FlashAttention-3 kernels",
            runtimeTarget = "Hugging Face Diffusers • Gradio • RunPod 4090/H100 • Mac Mini M4 Pro",
            gateRule = "Visual grounding >= 0.82 confidence • Kinematic collision guard active",
            referenceUrl = "https://huggingface.co/spaces"
        ),
        BioMultimodalApkNode(
            id = "node_openclaw_lobster_harbor",
            name = "OpenClaw • OpenCode • OpenShell • OpenHands • OpenLobster • Harbor",
            layerGroup = "Agentic Ecosystems & Runtimes",
            capabilities = "Sub-30MB OpenLobster Go daemon + GhostWork NREM/REM skill consolidation (L1->L4 SKILL.md) + OpenShell eBPF container sandboxes.",
            bioSpecContext = "Zero-to-Hero SASE workflows with Harbor eval harnesses & A2A/A2C/A2UI telemetry buses",
            runtimeTarget = "Docker • Git Worktrees (7 parallel) • MCP JSON-RPC • FastAPI Brain",
            gateRule = "Zero host escape • Mandatory MRP test pass before PR merge",
            referenceUrl = "https://github.com/OpenHands/OpenHands"
        )
    )

    fun getResearchPaperBenchmarks(): List<ResearchPaperBenchmarkEntry> = listOf(
        ResearchPaperBenchmarkEntry(
            id = "paper_mas_issues",
            citationTag = "arXiv:2610.00905 (cs.SE)",
            title = "Issues, Causes & Solutions in OSS LLM Multi-Agent Systems",
            corpusScale = "22,848 issues across 21 OSS MAS repos -> 944 taxonomy",
            keyMetrics = "Orchestration 22.0%, Memory/State 14.7%, Tool 9.2% | Causes: WP 29.4%, TIP 11.7%, MP 11.1% | Fixes: Optimize Workflow 26.0%",
            operationalTakeaway = "Harden DAG state checkpoints (WAL) and strict MCP tool schemas before adding more subagents.",
            roiBoostLabel = "-29% Workflow Failures",
            stackTags = listOf("CrewAI", "AutoGen", "MetaGPT", "Flowise", "MCP"),
            referenceUrl = "https://arxiv.org/abs/2610.00905"
        ),
        ResearchPaperBenchmarkEntry(
            id = "paper_econevals_time",
            citationTag = "arXiv:2607.19375 & 2608.05172 (Stanford)",
            title = "ECONEVALS & Time-Weighted Work Task Exposure (O*NET)",
            corpusScale = "1,016 occupations • 2,087 DWAs • 18,796 tasks + CPS hours LP",
            keyMetrics = "500x cheaper than GDPval (<$1k vs >$500k) | 46.6% jobs >=50% exposed; 79.4% minimal current usage | Physical bottleneck 55%",
            operationalTakeaway = "Prioritize digital analytical workflows (11/25 top roles after s(t,o)=w*E[f] time-weighting) & leave physical stops to Presto/OSSEP.",
            roiBoostLabel = "500x Eval Cost Arbitrage",
            stackTags = listOf("ECONEVALS", "O*NET", "LP Time-Share", "ROI Matrix"),
            referenceUrl = "https://arxiv.org/abs/2607.19375"
        ),
        ResearchPaperBenchmarkEntry(
            id = "paper_mobilecybench",
            citationTag = "arXiv:2609.23980 (cs.CR)",
            title = "MOBILECYBENCH: Executable Android Vulnerability Probes",
            corpusScale = "13 OSS Android apps • 495 CIAA security probes",
            keyMetrics = "Covers Confidentiality, Integrity, Availability, Access Control; exported IPC/deep links (CVE-2026-54318 / CVE-2026-66060)",
            operationalTakeaway = "Audit AndroidManifest exported components, deep links, and hardware biometric gates via executable unit/Robolectric probes.",
            roiBoostLabel = "495 CIAA Security Gates",
            stackTags = listOf("Android Security", "CIAA Probes", "Biometrics", "IPC Audit"),
            referenceUrl = "https://arxiv.org/abs/2609.23980"
        ),
        ResearchPaperBenchmarkEntry(
            id = "paper_frontier_or",
            citationTag = "arXiv:2605.25246 (cs.AI)",
            title = "FrontierOR: Self-Evolving Algorithms for Large-Scale OR",
            corpusScale = "180 OR tasks (50 Hard subset up to 10^8 vars, 10^7 constraints)",
            keyMetrics = "QTE <= 1% Gurobi gap & <= solver time | Self-evolving CORAL/OpenEvolve lifts Hard QTE from 51% to 78%",
            operationalTakeaway = "Use multi-generation evolutionary algorithm search with hard verifier feedback instead of one-shot LLM scripts.",
            roiBoostLabel = "+27% Hard QTE Solve Rate",
            stackTags = listOf("CORAL", "OpenEvolve", "EoH", "Optimization"),
            referenceUrl = "https://arxiv.org/abs/2605.25246"
        ),
        ResearchPaperBenchmarkEntry(
            id = "paper_ai_ide_rules",
            citationTag = "arXiv:2606.12231 (cs.SE)",
            title = "Rule Taxonomy & Evolution in AI IDEs",
            corpusScale = "7,310 mined rules across 83 repos • 1,540 evolution events",
            keyMetrics = "5 primary / 25 secondary rule categories (.cursor/rules, CLAUDE.md, .kiro/steering) -> +22.99% artifact compliance (49.14% -> 72.13%)",
            operationalTakeaway = "Continuously evolve short, project-specific SKILL.md and CLAUDE.md guardrails after every agent failure.",
            roiBoostLabel = "+22.99% Agent Compliance",
            stackTags = listOf("CLAUDE.md", "AGENTS.md", "Cursor Rules", "SASE"),
            referenceUrl = "https://arxiv.org/abs/2606.12231"
        ),
        ResearchPaperBenchmarkEntry(
            id = "paper_bioagent_html_safety",
            citationTag = "ICML 2026 + arXiv:2611.15686",
            title = "BioAgent Bench • GenAI C1-C12 • Ramanujan Agent • Sockpuppetting",
            corpusScale = "10 Bioinformatics pipelines + C1-C12 anchored rubric + 17 1/pi CMFs",
            keyMetrics = "Prompt bloat cuts steps -28%; Prefill SockpuppetGCG hits 90-99% ASR (defended by LAT & Circuit Breakers); E_rel <= 1% RK4/FFT gate",
            operationalTakeaway = "Pair modular SKILL.md symbolic verification with lean pruned contexts and LAT/Circuit Breaker safety layers.",
            roiBoostLabel = "Defends -28% Bloat & 99% ASR",
            stackTags = listOf("BioAgent Bench", "Ramanujantools", "LAT Safety", "C1-C12"),
            referenceUrl = "https://arxiv.org/abs/2611.15686"
        )
    )

    fun getNlpCorpusGlossary(): List<NlpCorpusGlossaryItem> = listOf(
        NlpCorpusGlossaryItem(
            id = "nlp_sase_se4a",
            term = "SASE / SE4A (Structured Agentic Software Engineering)",
            topicGroup = "Engineering Spec",
            definition = "Shifts developers from manual typing (SE4H) to mentoring autonomous agents via SPEC.md, CLAUDE.md & Merge-Readiness Packs (MRP).",
            formulaOrSpec = "ACE (Human Specs) -> AEE (Sandboxed Worktrees) -> MRP (Non-Interactive Proof)",
            linkedTags = listOf("SPEC.md", "CLAUDE.md", "MRP", "OpenHands")
        ),
        NlpCorpusGlossaryItem(
            id = "nlp_wal_ghostwork",
            term = "Write-Ahead Logging (WAL) & GhostWork L1-L4 Consolidation",
            topicGroup = "Memory & Skills",
            definition = "Flushes turn state to SESSION-STATE.md before context compaction; overnight jobs distill L1 working -> L2 episodic -> L3 semantic -> L4 SKILL.md.",
            formulaOrSpec = "Zero Compaction Loss • +22.99% Compliance via Evolved Rules",
            linkedTags = listOf("WAL", "GhostWork", "SKILL.md", "OpenClaw")
        ),
        NlpCorpusGlossaryItem(
            id = "nlp_1000dxi",
            term = "1000DXI Force Multiplier & ArenaScore",
            topicGroup = "Formulas & Scores",
            definition = "Quantifies non-linear engineering & operational leverage when 1,000 standardized task profiles eliminate cognitive friction.",
            formulaOrSpec = "ArenaScore = 0.30*ROI + 0.25*Stab + 0.15*(Safe + Proof + Ship) >= 8.5 Lock",
            linkedTags = listOf("1000DXI", "ArenaScore", "Payback", "Compounding")
        ),
        NlpCorpusGlossaryItem(
            id = "nlp_faceless_grayops",
            term = "Faceless GrayOps & Quiet Authority Knowledge Monetization",
            topicGroup = "Monetization",
            definition = "Monetizes verified open-source toolkits, Zenodo/OSF DOIs, benchmarks & field arbitrage loops without personal brand noise or fragile ad dependencies.",
            formulaOrSpec = "Dual-LLC Firewall: AssetCo ($0 Unsecured Debt) || OpCo ($40k-$60k HaaS/Credit Stack)",
            linkedTags = listOf("Zenodo", "OSF", "Dual-LLC", "OSSEP", "Presto")
        ),
        NlpCorpusGlossaryItem(
            id = "nlp_bioprompt_chain",
            term = "BioPrompts -> BioReactors -> BioRegions -> BioSpecs -> BioContexts",
            topicGroup = "EvoBio Corpus",
            definition = "Structured biological prompt chain binding genomic regions, FASTQ/VCF schemas, RK4 reactor ODEs, and experimental metadata invariants.",
            formulaOrSpec = "E_rel <= 1.0% | pLDDT >= 85.0 | Decoy & Prompt-Bloat Filter Active",
            linkedTags = listOf("Evo2", "BioAgent", "AlphaFold3", "Colab", "Binder")
        ),
        NlpCorpusGlossaryItem(
            id = "nlp_qte_lat",
            term = "QTE (Quality-Time Efficiency) & LAT Circuit Breakers",
            topicGroup = "OR & Safety Benchmarks",
            definition = "FrontierOR optimality metric (<=1% gap, <= solver runtime) paired with Latent Adversarial Training & Circuit Breakers stopping SockpuppetGCG prefills.",
            formulaOrSpec = "Hard OR QTE: 51% -> 78% | Defense vs 90-99% Prefill Jailbreak ASR",
            linkedTags = listOf("FrontierOR", "CORAL", "Sockpuppetting", "LAT")
        )
    )

    fun rankAndFilterBlueprints(
        query: String,
        sortMode: CorpusSortMode
    ): List<SynthesisAssetBlueprint> {
        val q = query.trim()
        val filtered = if (q.isBlank()) getBlueprints() else {
            getBlueprints().filter { item ->
                item.title.contains(q, ignoreCase = true) ||
                    item.sku.contains(q, ignoreCase = true) ||
                    item.assetType.contains(q, ignoreCase = true) ||
                    item.domainLane.contains(q, ignoreCase = true) ||
                    item.stackComponents.any { it.contains(q, ignoreCase = true) }
            }
        }
        return when (sortMode) {
            CorpusSortMode.COMPOUNDING_SCORE -> filtered.sortedByDescending { it.compoundingScore }
            CorpusSortMode.ROI_MULTIPLIER -> filtered.sortedByDescending { it.roiMultiplierX }
            CorpusSortMode.TIME_SAVED -> filtered.sortedByDescending { it.weeklyHoursSaved }
            CorpusSortMode.ARENA_SCORE -> filtered.sortedByDescending { it.arenaScore }
        }
    }

    fun synergizeSelection(
        blueprints: List<SynthesisAssetBlueprint>,
        selectedIds: Set<String>
    ): CorpusSynergySummary {
        val active = blueprints.filter { it.id in selectedIds }.ifEmpty { blueprints.take(3) }
        val count = active.size
        val sumHours = active.sumOf { it.weeklyHoursSaved }
        val avgArena = if (count == 0) 0.0 else active.sumOf { it.arenaScore } / count
        val sumCost = active.sumOf { it.estCostUsdPerDay }
        val synergyBonus = 1.0 + (count - 1).coerceAtLeast(0) * 0.14
        val compounding = if (count == 0) 0.0 else (active.map { it.compoundingScore }.average() * synergyBonus).coerceAtMost(99.9)
        val stackChain = active.joinToString(" + ") { it.sku }
        val synthesizedPrompt = buildString {
            append("ONE-TAP SYNERGY STACK ($stackChain):\n")
            active.forEachIndexed { index, bp ->
                append("${index + 1}. [${bp.sku}] ${bp.title} -> ${bp.synergyFormula}\n")
            }
            append("VERIFICATION GATE: Composite ArenaScore >= ${String.format(Locale.US, "%.2f", avgArena)} | Total Saved: ${String.format(Locale.US, "%.1f", sumHours)} h/wk | Daily Spend <= ${String.format(Locale.US, "$%.2f", sumCost)}/d.")
        }
        return CorpusSynergySummary(
            selectedCount = count,
            combinedCompoundingScore = compounding,
            totalWeeklyHoursSaved = sumHours,
            avgArenaScore = avgArena,
            totalDailyCostUsd = sumCost,
            synthesizedFormula = "Synergy = Π(${active.joinToString(" * ") { it.sku }}) × ${String.format(Locale.US, "%.2f", synergyBonus)}",
            synthesizedPrompt = synthesizedPrompt
        )
    }
}

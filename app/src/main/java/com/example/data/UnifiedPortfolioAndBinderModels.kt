package com.example.data

import com.example.workflow.WorkflowEnvelope
import com.example.workflow.WorkflowHandoff
import com.example.workflow.WorkflowPayload
import java.time.Instant
import java.time.format.DateTimeFormatter
import kotlin.math.roundToLong

enum class PortfolioEcosystemMode(val label: String, val monthlyBaseUsd: Double) {
    DEDUPLICATED("Deduplicated", 42_332.50),
    ADDITIVE("Additive", 55_912.50)
}

enum class AgentStackLiftMode(val label: String, val monthlyLiftUsd: Double) {
    PHASE_1("Phase_1", 10_010.00),
    FULL_STACK("Full_Stack", 15_210.00)
}

data class UnifiedPortfolioRollupResult(
    val ecosystemMode: PortfolioEcosystemMode,
    val agentStackMode: AgentStackLiftMode,
    val strDormHaircutPct: Double,
    val frictionReservePct: Double,
    val southShoreNoiMonthly: Double,
    val oakley1DormStrMonthly: Double,
    val oakley2DormRefMonthly: Double,
    val assetCoActiveMonthly: Double,
    val ecosystemActiveMonthly: Double,
    val agenticLiftMonthly: Double,
    val opCoActiveMonthly: Double,
    val unifiedDedupBaseMonthly: Double,
    val unifiedGrossMonthly: Double,
    val strHaircutMonthly: Double,
    val frictionReserveMonthly: Double,
    val stressAdjustedNetMonthly: Double,
    val stressAdjustedNetAnnualRaw: Double = stressAdjustedNetMonthly * 12.0
) {
    val assetCoActiveAnnual: Double get() = round2(assetCoActiveMonthly * 12.0)
    val opCoActiveAnnual: Double get() = round2(opCoActiveMonthly * 12.0)
    val unifiedGrossAnnual: Double get() = round2(unifiedGrossMonthly * 12.0)
    val strHaircutAnnual: Double get() = round2(strHaircutMonthly * 12.0)
    val frictionReserveAnnual: Double get() = round2(frictionReserveMonthly * 12.0)
    val stressAdjustedNetAnnual: Double get() = round2(stressAdjustedNetAnnualRaw)
    val assetCo2DormUpsideDeltaMonthly: Double get() = round2(oakley2DormRefMonthly - oakley1DormStrMonthly)
}

data class DiffusionDispatchResponse(
    val tier: String,
    val engine: String,
    val taskType: String,
    val canvasTokens: Int? = null,
    val steps: Int? = null,
    val targetSurface: String? = null,
    val computeRoute: String? = null,
    val edgeSafe: Boolean
) {
    fun toJsonString(): String {
        val sb = StringBuilder("{\n")
        sb.append("  \"tier\": \"$tier\",\n")
        sb.append("  \"engine\": \"$engine\",\n")
        sb.append("  \"task_type\": \"$taskType\",\n")
        if (canvasTokens != null) sb.append("  \"canvas_tokens\": $canvasTokens,\n")
        if (steps != null) sb.append("  \"steps\": $steps,\n")
        if (targetSurface != null) sb.append("  \"target_surface\": \"$targetSurface\",\n")
        if (computeRoute != null) sb.append("  \"compute_route\": \"$computeRoute\",\n")
        sb.append("  \"edge_safe\": $edgeSafe\n")
        sb.append("}")
        return sb.toString()
    }
}

data class BiopromptGenomeLayer(
    val layerNumber: Int,
    val title: String,
    val subtitle: String,
    val specification: String
)

data class StoryboardFrame(
    val frameNumber: String,
    val title: String,
    val visualElement: String,
    val motionCue: String
)

data class DualEngineMatrixRow(
    val engineTier: String,
    val modelsAndEndpoints: String,
    val artifacts: String,
    val latencyOrSpeed: String,
    val ramGuardrail: String
)

private fun round2(value: Double): Double = (value * 100.0).roundToLong() / 100.0

/**
 * Exact models and deterministic calculations from:
 * - atlas_m00_m12_breakeven_tax_master_v4 (Unified Portfolio Master Rollup)
 * - BioMultimodul Binder & Dual-Engine Diffusers Blueprint (EVO-GODMODE-EVOBINDER-DUALDIFFUSION-20261219-R01)
 */
object UnifiedPortfolioAndBinderRepository {

    const val BINDER_SKU = "EVO-GODMODE-EVOBINDER-DUALDIFFUSION-20261219-R01"
    const val SOUTH_SHORE_NOI_MONTHLY = 2_860.00
    const val OAKLEY_1_DORM_STR_MONTHLY = 6_893.21
    const val OAKLEY_2_DORM_REF_MONTHLY = 9_421.71
    const val EDGE_RAM_SAFE_LIMIT_GB = 2.0

    val DIFFUSION_TASK_TYPES = listOf("hud_card", "whisper_script", "vision_render", "protein_backbone")

    const val CANONICAL_BIOPROMPT_HEADER =
        "--- sku: EVO-GODMODE-EVOBINDER-DOCX-REHAB_TWIN-20261219-R01 project: BIOCOMMONS lane: evobinder tags: [feishu_docx, digital_twin, brainrepo, bioprompt] --- # 1. Identity (Biovibes): Autonomous digital twin enforcing deterministic SOPs. # 2. Context (Biocontexts): Immutable AssetCo \$0 card debt | Mutable state in wal_buffer.json. # 3. Task (Biospecs): Reconcile daily logs, verify EXIF/proof paths, route Tier 1/2 diffusion. # 4. Process (Evomath): ArenaScore = 0.30*ROI + 0.25*Stability + 0.15*Safety + 0.15*Proof + 0.15*Shipping. # 5. Output (Biostable Diffusers): Strict JSON-RPC state update + Markdown proof summary table."

    val biopromptGenomeLayers: List<BiopromptGenomeLayer> = listOf(
        BiopromptGenomeLayer(1, "Identity", "Biovibes", "Domain persona, voice constraints, formatting boundaries."),
        BiopromptGenomeLayer(2, "Context", "Biocontexts", "Segregated Immutable Rules, Mutable State (wal_buffer.json), and History."),
        BiopromptGenomeLayer(3, "Task", "Biospecs", "Measurable user story and pass/fail acceptance criteria."),
        BiopromptGenomeLayer(4, "Process", "Evomath", "Step-by-step math, SymPy/RDKit checks, ArenaScore & sensitivity verification."),
        BiopromptGenomeLayer(5, "Output", "Biostable Diffusers", "Strict JSON-RPC payload, Markdown table, or compiled PDF.")
    )

    val dualEngineMatrix: List<DualEngineMatrixRow> = listOf(
        DualEngineMatrixRow(
            "Tier 1: Discrete Block-Diffusion",
            "DiffusionGemma-26B-A4B-it / Gemma 3 (256-tok canvas)",
            "NOW / WHY / PROOF HUD cards, JSON tool payloads, Bose Whisper scripts",
            ">1,000 tok/s (20–48 parallel steps)",
            "Android resident <= 1.5–2.0 GB RAM"
        ),
        DualEngineMatrixRow(
            "Tier 2A: Continuous Vision Diffusion",
            "FLUX.1-schnell, SDXL, ControlNet, ComfyUI",
            "Architectural renders, infographic panels, storyboard frames, AR overlays",
            "4–20 rectified-flow steps",
            "Colab L4/A100 or RunPod burst; bfloat16 + auto-stop"
        ),
        DualEngineMatrixRow(
            "Tier 2B: Biomolecular SE(3) Diffusion",
            "RFdiffusion, FrameDiff, Evo 2 (40B StripedHyena)",
            "3D protein backbones (Cα + SO(3)), hydrogel STL scaffolds, DNA designs",
            "Multi-step geometric ODE/SDE",
            "Cloud GPU / NVIDIA BioNeMo NIM microservices only"
        ),
        DualEngineMatrixRow(
            "Edge Triage & Local Hub",
            "LM Studio (localhost:1234/v1), llama.cpp, whisper.cpp",
            "EXIF/dHash check, audio-to-CSV shift logs, offline Q4_K_M queries",
            "<30 ms CPU pre-gate",
            "A2 MicroSDXC burst only (prevents thermal throttle)"
        )
    )

    val storyboardFrames: List<StoryboardFrame> = listOf(
        StoryboardFrame("01", "The Problem: Context Drift", "Split bar: Reactive Chat vs Living Binder OS (WAL)", "Red alert flashes at 60% load; snaps into green WAL buffer."),
        StoryboardFrame("02", "Cloud-to-BrainRepo Bridge", "Feishu-docx / NotebookLM -> 4-folder PARA tree", "Animated pulses sync static docs into 0-Projects to 3-Archives."),
        StoryboardFrame("03", "5-Layer Bioprompt Genome", "Stacked prism: Identity -> Context -> Task -> Process -> Output", "Layers light in teal/amber before emitting strict JSON."),
        StoryboardFrame("04", "Tier 1 vs Tier 2 Diffusion", "Dual-lane race: 256-tok canvas vs manifold denoiser", "Left lane resolves HUD text fast; right lane denoises 3D mesh."),
        StoryboardFrame("05", "Self-Healing Telemetry Loop", "Arize Phoenix (Wasserstein > 0.25) -> DSPy / TextGrad", "Ring rotates as drift drops from yellow back to green."),
        StoryboardFrame("06", "Composite ArenaScore & ROI", "0.30 ROI + 0.25 Stab + 0.15 Safe + 0.15 Proof + 0.15 Ship", "Counter ticks 3–10 hrs/wk saved per operator.")
    )

    fun calculatePortfolioRollup(
        ecosystemMode: PortfolioEcosystemMode = PortfolioEcosystemMode.DEDUPLICATED,
        agentStackMode: AgentStackLiftMode = AgentStackLiftMode.PHASE_1,
        strDormHaircutPct: Double = 25.0,
        frictionReservePct: Double = 4.0
    ): UnifiedPortfolioRollupResult {
        val cleanHaircutPct = strDormHaircutPct.coerceIn(0.0, 50.0)
        val cleanFrictionPct = frictionReservePct.coerceIn(0.0, 15.0)

        val assetCoActive = round2(SOUTH_SHORE_NOI_MONTHLY + OAKLEY_1_DORM_STR_MONTHLY)
        val ecosystemActive = ecosystemMode.monthlyBaseUsd
        val agenticLift = agentStackMode.monthlyLiftUsd
        val opCoActive = round2(ecosystemActive + agenticLift)
        val unifiedBase = round2(assetCoActive + ecosystemActive)
        val unifiedGross = round2(unifiedBase + agenticLift)
        val strHaircutRaw = OAKLEY_1_DORM_STR_MONTHLY * (cleanHaircutPct / 100.0)
        val frictionReserveRaw = unifiedGross * (cleanFrictionPct / 100.0)
        val netTotalRaw = unifiedGross - strHaircutRaw - frictionReserveRaw
        val strHaircut = round2(strHaircutRaw)
        val frictionReserve = round2(frictionReserveRaw)
        val netTotal = round2(netTotalRaw)

        return UnifiedPortfolioRollupResult(
            ecosystemMode = ecosystemMode,
            agentStackMode = agentStackMode,
            strDormHaircutPct = cleanHaircutPct,
            frictionReservePct = cleanFrictionPct,
            southShoreNoiMonthly = SOUTH_SHORE_NOI_MONTHLY,
            oakley1DormStrMonthly = OAKLEY_1_DORM_STR_MONTHLY,
            oakley2DormRefMonthly = OAKLEY_2_DORM_REF_MONTHLY,
            assetCoActiveMonthly = assetCoActive,
            ecosystemActiveMonthly = ecosystemActive,
            agenticLiftMonthly = agenticLift,
            opCoActiveMonthly = opCoActive,
            unifiedDedupBaseMonthly = unifiedBase,
            unifiedGrossMonthly = unifiedGross,
            strHaircutMonthly = strHaircut,
            frictionReserveMonthly = frictionReserve,
            stressAdjustedNetMonthly = netTotal,
            stressAdjustedNetAnnualRaw = netTotalRaw * 12.0
        )
    }

    /**
     * Exact Kotlin equivalent of FastAPI POST /api/v1/diffusion/dispatch (diffusion_router.py).
     */
    fun dispatchDiffusion(
        taskType: String,
        maxLatencyMs: Int = 500,
        edgeRamAvailableGb: Double = 1.5
    ): DiffusionDispatchResponse {
        val cleanTask = taskType.trim().lowercase()
        val cleanLatency = maxLatencyMs.coerceAtLeast(50)
        val cleanRam = edgeRamAvailableGb.coerceAtLeast(0.0)

        if (cleanTask in setOf("hud_card", "whisper_script") || cleanLatency <= 800) {
            return DiffusionDispatchResponse(
                tier = "TIER_1_DISCRETE_BLOCK",
                engine = "DiffusionGemma-26B-A4B-it",
                taskType = cleanTask,
                canvasTokens = 256,
                steps = 32,
                targetSurface = "NOW / WHY / PROOF AR HUD",
                edgeSafe = cleanRam <= EDGE_RAM_SAFE_LIMIT_GB
            )
        }
        if (cleanTask == "vision_render") {
            return DiffusionDispatchResponse(
                tier = "TIER_2A_CONTINUOUS_VISION",
                engine = "FLUX.1-schnell / SDXL + ControlNet",
                taskType = cleanTask,
                steps = 8,
                computeRoute = "Colab L4/A100 or RunPod auto-terminate Pod",
                edgeSafe = false
            )
        }
        if (cleanTask == "protein_backbone") {
            return DiffusionDispatchResponse(
                tier = "TIER_2B_SE3_BIOMOLECULAR",
                engine = "RFdiffusion / Evo 2 (NVIDIA BioNeMo NIM)",
                taskType = cleanTask,
                computeRoute = "Cloud GPU burst only",
                edgeSafe = false
            )
        }
        return DiffusionDispatchResponse(
            tier = "EDGE_TRIAGE_FALLBACK",
            engine = "LM Studio / llama.cpp / whisper.cpp",
            taskType = cleanTask,
            computeRoute = "Local CPU (<30ms pre-gate)",
            edgeSafe = cleanRam <= EDGE_RAM_SAFE_LIMIT_GB
        )
    }

    fun buildRollupWorkflowJson(result: UnifiedPortfolioRollupResult): String {
        val envelope = WorkflowEnvelope(
            schemaVersion = "1.0.0",
            status = WorkflowEnvelope.STATUS_NEEDS_CONFIRMATION,
            intentOrMode = WorkflowEnvelope.MODE_EXPORT,
            timestampUtc = DateTimeFormatter.ISO_INSTANT.format(Instant.now()),
            payload = WorkflowPayload(
                nowSummary = "Unified Portfolio (${result.ecosystemMode.label} + ${result.agentStackMode.label}): Gross $${"%.2f".format(result.unifiedGrossMonthly)}/mo | Stress-Adjusted Net $${"%.2f".format(result.stressAdjustedNetMonthly)}/mo ($${"%.2f".format(result.stressAdjustedNetAnnual)}/yr).",
                whyRationale = "Reconciles AssetCo real estate cash flow with OpCo 17-stream ecosystem and Agentic Stack lift after ${result.strDormHaircutPct}% STR haircut and ${result.frictionReservePct}% friction reserve.",
                proofTelemetry = mapOf(
                    "assetco_monthly" to result.assetCoActiveMonthly,
                    "opco_monthly" to result.opCoActiveMonthly,
                    "str_haircut_monthly" to result.strHaircutMonthly,
                    "friction_reserve_monthly" to result.frictionReserveMonthly,
                    "stress_net_monthly" to result.stressAdjustedNetMonthly,
                    "stress_net_annual" to result.stressAdjustedNetAnnual
                ),
                skuLaneTags = listOf("#unified-portfolio", "#assetco-opco", "#evobinder", BINDER_SKU),
                targetArtifactPath = "/Proofstack/2026-12-29/unified_portfolio_rollup.json",
                telemetryKpis = mapOf(
                    "ecosystem_mode" to result.ecosystemMode.label,
                    "agent_stack_mode" to result.agentStackMode.label,
                    "str_haircut_pct" to result.strDormHaircutPct,
                    "friction_reserve_pct" to result.frictionReservePct
                )
            ),
            workflowHandoff = WorkflowHandoff(
                targetSurface = WorkflowEnvelope.SURFACE_FASTAPI,
                suggestedPathOrEndpoint = "/api/v1/diffusion/dispatch",
                requiresHumanConfirmation = true,
                confirmedByHuman = false
            ),
            error = null
        )
        return envelope.toJsonString(indentSpaces = 2)
    }
}

package com.example.data

import java.util.Locale

/**
 * Platform Arbitrage, Compute/Storage Tokenomics, Open Inference (VLMs, GANs,
 * Stable Diffusers, BioMultimodal), Prompt Optimizers (DSPy, TextGrad, Arize),
 * Hardware/APK Field Mesh & 7-Day Multi-City Sprint Blueprints.
 */

enum class ArbitrageSectionTab(val label: String) {
    ARBITRAGE_TOKENOMICS("Arbitrage & Tokenomics"),
    VLMS_DIFFUSERS_BIO("VLMs • Diffusers • EvoBio"),
    DSPY_TEXTGRAD_ARIZE("DSPy • TextGrad • Arize"),
    SPRINT_AND_RESOURCES("7-Day Sprint & Links")
}

enum class StorageCloudOption(
    val label: String,
    val rateUsdPerTbMonth: Double,
    val egressNote: String
) {
    BACKBLAZE_B2("Backblaze B2", 6.95, "Free egress up to 3x stored"),
    WASABI_HOT("Wasabi Hot", 6.98, "$0 egress & $0 API request fees"),
    CLOUDFLARE_R2("Cloudflare R2", 15.00, "$0 egress across global edge")
}

data class ArbitrageSummaryResult(
    val monthlyCloudStorageUsd: Double,
    val dailyApiSpendWithOffloadUsd: Double,
    val dailyTokenSavingsUsd: Double,
    val netMonthlyArbitrageSavingsUsd: Double,
    val compoundingForceMultiplier: Double
)

data class ArbitrageOpportunityItem(
    val id: String,
    val rank: Int,
    val sku: String,
    val title: String,
    val category: String,
    val summary: String,
    val feasibilityPercent: Double,
    val roiMultiplierLabel: String,
    val weeklyHoursSaved: Double,
    val dailyCostUsd: Double,
    val arenaScore: Double,
    val stackTags: List<String>,
    val referenceUrl: String
)

data class MultimodalInferencePipeline(
    val id: String,
    val name: String,
    val modality: String, // VLM, GAN-Transformer, Stable Diffusers / DiT, EvoBio / Bioreactors
    val modelsAndTools: String,
    val biopromptLayerFlow: String,
    val gateThreshold: String,
    val referenceUrl: String
)

data class PromptOptimizerSpec(
    val id: String,
    val toolName: String,
    val role: String,
    val mechanism: String,
    val empiricalGain: String,
    val tags: List<String>,
    val url: String
)

data class SprintDayForecast(
    val dayNumber: Int,
    val focusArea: String,
    val operationalBlock: String,
    val deployedModule: String,
    val outputArtifactDelta: String
)

object ArbitrageTokenomicsCatalog {

    fun computeArbitrageSummary(
        localZfsTb: Int,
        onlineCloudTb: Int,
        cloudProvider: StorageCloudOption,
        baselineCloudApiUsdPerDay: Double,
        edgeOffloadFraction: Double
    ): ArbitrageSummaryResult {
        val safeCloudTb = onlineCloudTb.coerceAtLeast(0)
        val clampedOffload = edgeOffloadFraction.coerceIn(0.0, 0.95)
        val storageCost = safeCloudTb * cloudProvider.rateUsdPerTbMonth
        val dailySpend = baselineCloudApiUsdPerDay * (1.0 - clampedOffload)
        val dailySaved = baselineCloudApiUsdPerDay - dailySpend
        // Compare vs typical $23/TB hyperscale standard cloud storage + unoptimized cloud tokens
        val baselineHyperscaleStorage = safeCloudTb * 23.0
        val storageArbitrageDelta = (baselineHyperscaleStorage - storageCost).coerceAtLeast(0.0)
        val monthlyTokenSavings = dailySaved * 30.0
        val localCapacityBonus = if (localZfsTb >= 50) 1.15 else 1.0
        val multiplier = ((1.0 + (dailySaved * 0.45)) * localCapacityBonus)
        return ArbitrageSummaryResult(
            monthlyCloudStorageUsd = storageCost,
            dailyApiSpendWithOffloadUsd = dailySpend,
            dailyTokenSavingsUsd = dailySaved,
            netMonthlyArbitrageSavingsUsd = monthlyTokenSavings + storageArbitrageDelta,
            compoundingForceMultiplier = multiplier
        )
    }

    fun getRankedArbitrageOpportunities(): List<ArbitrageOpportunityItem> = listOf(
        ArbitrageOpportunityItem(
            id = "arb_compute_tokenomics",
            rank = 1,
            sku = "ARB-TOKEN-EDGE-01",
            title = "Edge-to-Cloud Inference Tokenomics Arbitrage",
            category = "Compute & Tokenomics",
            summary = "Routes ~80% routine reasoning & transcription to Mac Mini M4 Pro (48GB) + Kai 9000 Alpine proot (llama.cpp / whisper.cpp) and bursts heavy weights to RunPod (4090 $0.74/h, A100 $1.49/h, H100 $4.59/h) via OpenRouter.",
            feasibilityPercent = 96.5,
            roiMultiplierLabel = "80% Token Cost Reduction • $1–$30/d Cap",
            weeklyHoursSaved = 14.5,
            dailyCostUsd = 1.40,
            arenaScore = 9.60,
            stackTags = listOf("llama.cpp", "whisper.cpp", "RunPod", "OpenRouter", "Kai APK", "Hermes"),
            referenceUrl = "https://share.gemini.google/Ty0PdKPDCiHN"
        ),
        ArbitrageOpportunityItem(
            id = "arb_100tb_hybrid_storage",
            rank = 2,
            sku = "ARB-STORAGE-100TB-02",
            title = "100TB Hybrid Storage Arbitrage (ZFS RAIDZ2 + B2/Wasabi/R2)",
            category = "100TB Storage Mesh",
            summary = "Splits 100TB across local 22TB Seagate Exos/WD Ultrastar ZFS RAIDZ2 (/atlas-pool/vfs with LSI IT-mode HBA) + Backblaze B2 ($6.95/TB) / Wasabi ($6.98/TB) / Cloudflare R2 via nightly rclone sync.",
            feasibilityPercent = 95.0,
            roiMultiplierLabel = "69% Storage Savings vs Hyperscale • 3-2-1 Rule",
            weeklyHoursSaved = 9.0,
            dailyCostUsd = 11.58,
            arenaScore = 9.45,
            stackTags = listOf("OpenZFS", "RAIDZ2", "Backblaze B2", "Wasabi", "Cloudflare R2", "rclone"),
            referenceUrl = "https://share.gemini.google/Ty0PdKPDCiHN"
        ),
        ArbitrageOpportunityItem(
            id = "arb_ossep_geo_stack",
            rank = 3,
            sku = "ARB-FIELD-OSSEP-03",
            title = "OSSEP Multi-City Geo-Stacked Compliance Arbitrage",
            category = "Field Logistics & Telemetry",
            summary = "Layers Presto Map + SASSIE co-located pins ($45–$55/stop vs $25–$30 standalone) on Whizz Storm 1 e-bike + rail transit across Chicago (~900 pins), NYC (~750+), DC (~420), Boston (~380), Seattle (~350), MSP (~310).",
            feasibilityPercent = 93.0,
            roiMultiplierLabel = "$500–$830/d Floor • 13–15h Boxed",
            weeklyHoursSaved = 12.0,
            dailyCostUsd = 0.85,
            arenaScore = 9.35,
            stackTags = listOf("PrestoMap", "SASSIE", "Whizz E-Bike", "AR HUD", "NFC/RFID", "cns.db"),
            referenceUrl = "https://share.gemini.google/Ty0PdKPDCiHN"
        ),
        ArbitrageOpportunityItem(
            id = "arb_copaw_lobster_a2ui",
            rank = 4,
            sku = "ARB-AGENT-MESH-04",
            title = "CoPaw + OpenLobster + OpenHands + A2C/A2UI/A2A Stack",
            category = "Agent Protocols & APKs",
            summary = "Combines sub-30MB OpenLobster Go daemon, OpenHands container PRs, Kai 9000 / Hermes F-Droid APKs, and 3-Card AR HUD (NOW/WHY/PROOF) via A2A & A2UI telemetry.",
            feasibilityPercent = 94.0,
            roiMultiplierLabel = "9.4x Agent Throughput • 90% Less RAM",
            weeklyHoursSaved = 15.0,
            dailyCostUsd = 0.60,
            arenaScore = 9.50,
            stackTags = listOf("CoPaw", "OpenLobster", "OpenHands", "A2C", "A2UI", "A2A", "F-Droid"),
            referenceUrl = "https://github.com/OpenHands/OpenHands"
        )
    )

    fun getMultimodalPipelines(): List<MultimodalInferencePipeline> = listOf(
        MultimodalInferencePipeline(
            id = "mm_vlm_roof",
            name = "VLM Roof-to-Revenue & Field Optical Triage",
            modality = "Vision-Language Models (VLMs)",
            modelsAndTools = "Qwen2.5-VL • Fleming-VL • XREAL Air 2 Ultra • Whisper.cpp",
            biopromptLayerFlow = "Biovibes (Inspector) -> Biocontexts (Geo/Specs) -> Biospecs (Defect JSON)",
            gateThreshold = "OCR & Defect Recall >= 94% • Zero Cloud PII Leak",
            referenceUrl = "https://github.com/QwenLM/Qwen2.5-VL"
        ),
        MultimodalInferencePipeline(
            id = "mm_diffusers_gan",
            name = "Stable Diffusers / DiT & GAN-Transformer Gyroids",
            modality = "Stable Diffusers & GAN Hybrids",
            modelsAndTools = "Hugging Face Diffusers • SD 3.5 • FLUX.1 • ComfyUI • Gradio Spaces",
            biopromptLayerFlow = "Latent Noise -> GAN-Transformer Structural Block -> Biostable HUD Render",
            gateThreshold = "Geometric Coherence >= 0.96 • Deterministic Seed",
            referenceUrl = "https://github.com/huggingface/diffusers"
        ),
        MultimodalInferencePipeline(
            id = "mm_evobio_bioreactor",
            name = "Evo2 BioCommons + Bioreactors + Binder / OSF Proof",
            modality = "BioMultimodal & EvoBioinformatics",
            modelsAndTools = "ArcInstitute Evo 2 • EvoLinks • EvoMath • EvoChemistry • Colab • MyBinder • OSF",
            biopromptLayerFlow = "Bioprompts -> Bioregions/Biospecs -> Bioreactor RK4 -> OSF/Binder DOI",
            gateThreshold = "E_rel <= 1.0% Verification Gate • Reproducible Notebook",
            referenceUrl = "https://github.com/ArcInstitute/evo2"
        )
    )

    fun getPromptOptimizers(): List<PromptOptimizerSpec> = listOf(
        PromptOptimizerSpec(
            id = "opt_dspy",
            toolName = "DSPy (stanfordnlp/dspy)",
            role = "Declarative Programmatic Prompt & Weight Compiler",
            mechanism = "Replaces brittle hand-edited prompts with typed Signatures, MIPROv2/BootstrapFewShot optimizers & metric-driven assertions.",
            empiricalGain = "+23% Rule & Extraction Accuracy • Zero Prompt Drift",
            tags = listOf("dspy", "signatures", "miprov2", "specs", "zero-to-hero"),
            url = "https://github.com/stanfordnlp/dspy"
        ),
        PromptOptimizerSpec(
            id = "opt_textgrad",
            toolName = "TextGrad (zou-group/textgrad)",
            role = "Automatic Differentiation via Textual Feedback",
            mechanism = "Backpropagates natural-language critique gradients across multi-step reasoning, molecule design & code patches.",
            empiricalGain = "+18–31% Complex Reasoning & Bio-Spec Convergence",
            tags = listOf("textgrad", "textual-gradients", "evomath", "transformers"),
            url = "https://github.com/zou-group/textgrad"
        ),
        PromptOptimizerSpec(
            id = "opt_arize_phoenix",
            toolName = "Arize Phoenix (Arize-ai/phoenix)",
            role = "OpenInference Tracing, RAG Eval & Drift Telemetry",
            mechanism = "Collects OTLP :4318 / Phoenix :6006 LLM, Retriever, Reranker & Guardrail spans with automated hallucination & eval grading.",
            empiricalGain = "-72% Silent Failure Escape • Full Token Attribution",
            tags = listOf("arize", "phoenix", "openinference", "telemetry", "evals"),
            url = "https://github.com/Arize-ai/phoenix"
        )
    )

    fun getSevenDaySprintBlueprint(): List<SprintDayForecast> = listOf(
        SprintDayForecast(1, "Command & Infrastructure", "Lock $150–$500+/d floor, init GCP mesh & 100TB ZFS/B2 rclone sync", "OpenClaw + FastAPI Brain", "GCP_MESH_DEPLOY_01"),
        SprintDayForecast(2, "Macros & Edge APKs", "Deploy Kai 9000 Alpine proot + Hermes F-Droid APKs + NFC/whisper macros", "Kai 9000 + Whisper.cpp", "KAI_NODE_SYNC_02"),
        SprintDayForecast(3, "Tokenomics & Prompt Opt", "Run DSPy + TextGrad compile over Arize Phoenix traces", "DSPy + TextGrad + Phoenix", "ZERO_DRIFT_PROMPT_03"),
        SprintDayForecast(4, "Spatial Corridor Sweeps", "Execute Presto + SASSIE geo-stacked runs via e-bike & AR 3-Card HUD", "OpenTracks + VLM Triage", "GIG_SHIFT_LOG_04"),
        SprintDayForecast(5, "Opportunity Radar", "Run automated scrapers + Qwen2.5-VL Roof-to-Revenue scoring", "VLM Parser + Deal Matrix", "GO_NOGO_RUBRIC_05"),
        SprintDayForecast(6, "Product & Bio Ship", "Render SD 3.5 / FLUX assets & archive Evo2/BioMultimodal Binder to OSF", "Diffusers + OSF/Binder", "DOI_PROOF_SHIP_06"),
        SprintDayForecast(7, "Audit & ArenaScore Reset", "Compute ArenaScore, flush WAL cns.db & verify 3-2-1 backup snapshots", "CNS Rollup + VFS Sync", "ARENASCORE_LOCK_07")
    )

    fun formatUsd(value: Double): String = String.format(Locale.US, "$%.2f", value)
}

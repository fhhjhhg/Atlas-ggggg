package com.example.data

/**
 * Data models & catalog for Atlas Godmode Universal Multi-Platform Context & Ingestion Spec
 * (SKU: EVO-GODMODE-MULTIPLATFORM-INGESTION-SPEC-20261118-R5) and the AI Studio
 * Applet Access History Portfolio (applet_access_history_eadf131b.json).
 */

enum class IngestionSubTab(val label: String) {
    PLATFORM_MATRIX("Platform Matrix"),
    TIMEBOX_NEXT10("Timebox & Next 10"),
    SCOREBOARD_FORECAST("1000x & Y1-Y5"),
    APPLET_HISTORY("Applet History")
}

data class UniversalPlatformRouteEntry(
    val id: String,
    val platformRuntime: String,
    val assignedRole: String,
    val executionScopeModels: String,
    val ingestionTargetFormat: String,
    val ramOrCostConstraint: String
)

data class TimeBoxedExecutionBlock(
    val id: String,
    val durationMin: Int,
    val difficultyOutOf5: Int,
    val humanTrigger: String,
    val autonomousAgentAction: String,
    val verifiedProofAndTimeSaved: String,
    val arenaAndSynergyDelta: String
)

data class RankedEcosystemScoreboardItem(
    val rank: Int,
    val stackTitle: String,
    val bucket: String,
    val monetizationMechanism: String,
    val weeklyHoursSaved: Double,
    val compoundingMcf: Double,
    val scaleOutOf1000: Int,
    val arenaScore: Double
)

data class YearFiveProFormaColumn(
    val yearLabel: String,
    val phaseName: String,
    val totalGrossRevenueUsd: String,
    val softwareSpendUsd: String,
    val sec41CreditUsd: String,
    val totalTaxShieldUsd: String,
    val weeklyReclaimedTime: String,
    val arenaAndCompounding: String
)

data class NvidiaHardwarePhase(
    val phaseLabel: String,
    val window: String,
    val subscriptionsAndCredits: String,
    val hardwareAndSidecar: String,
    val fundingAndCap: String
)

data class PrioritizedActionStep(
    val stepNumber: Int,
    val durationMin: Int,
    val difficulty: Int,
    val title: String,
    val commandOrProcedure: String,
    val arenaDelta: String
)

data class AppletPortfolioHistoryEntry(
    val id: String,
    val name: String,
    val sourceType: String,
    val lastAccessIso: String,
    val firstAccessIso: String,
    val description: String,
    val synergyRole: String
)

object MultiPlatformIngestionCatalog {

    const val SPEC_SKU = "EVO-GODMODE-MULTIPLATFORM-INGESTION-SPEC-20261118-R5"

    const val UNIVERSAL_SYSTEM_PROMPT = """# SYSTEM DIRECTIVE: ATLAS GODMODE // EVO BIO ATLAS ORCHESTRATOR
SKU: EVO-GODMODE-MULTIPLATFORM-INGESTION-SPEC-20261118-R5
1. GROUNDING & CODE AUDIT: Prioritize uploaded specs, skills_index.json catalogs, and local VFS records. Use native code execution (Gemini Notebook / Colab / Docker) to verify metrics before concluding. Never invent URLs, DOIs, or financial figures.
2. SASE & WAL PROTOCOL: Separate intent (SPEC.md / BriefingScript) from execution (LoopScript). Flush session state to SESSION-STATE.md at 60% context capacity. Require test.sh verification and proof paths (/Proofstack/YYYY-MM-DD/) before completion.
3. CORPORATE FIREWALL: Keep LLC #1 (AssetCo, NAICS 531110, real estate title, $0 unsecured card debt) strictly isolated from LLC #2 (OpCo, NAICS 541512, operations, media, HaaS, $40k-$60k 0% APR credit stack).
4. COST & ROUTING GOVERNANCE: Enforce Tiered Intelligence Arbitrage (Edge/Local LM Studio $0 -> Flash/DeepSeek/Kimi -> Pro/Opus). Keep monthly spend within $1-$300/mo Year 1 Phase 1 ($19.99/mo Google AI Pro baseline).
5. SCORING & OUTPUT: Evaluate via ArenaScore = 0.30(ROI) + 0.25(Stability) + 0.15(Safety) + 0.15(Proof) + 0.15(Shipping) (target >= 8.0). Return structured JSON, concise tables, and ranked Next Actions."""

    const val WIRELESS_ADB_SIDECAR_SCRIPT = """# /data/atlas_vfs/code/deploy_sidecar.sh
adb connect "${'$'}{SIDECAR_IP}:5555" && gradle assembleDebug --no-daemon
adb -s "${'$'}{SIDECAR_IP}:5555" install -r -g app/build/outputs/apk/debug/app-debug.apk
adb -s "${'$'}{SIDECAR_IP}:5555" shell input keyevent 224 && adb -s "${'$'}{SIDECAR_IP}:5555" shell wm dismiss-keyguard
adb -s "${'$'}{SIDECAR_IP}:5555" shell am start -n com.inspiredandroid.kai/.MainActivity"""

    const val DIFFUSERS_OTEL_GUARDRAILS = """POSITIVE: [Subject / Architectural Schematic], clean technical layout, high contrast, crisp geometry, accurate labels
NEGATIVE: blurry, low resolution, distorted typography, messy handwritten text, extra limbs, watermarks
RUNTIME_GUARDS: Quantize DiT/UNet to FP8/INT8 on edge GPUs; revert to FP16 if SSIM < 0.90. Trace via OpenInference OTel spans."""

    fun computeWeightedEcosystemScore(
        roi: Double,
        synergy: Double,
        strategicFit: Double,
        timeSaved: Double,
        reusability: Double,
        ease: Double,
        maintenance: Double
    ): Double = 0.25 * roi +
        0.20 * synergy +
        0.20 * strategicFit +
        0.15 * timeSaved +
        0.15 * reusability +
        0.10 * ease -
        0.05 * maintenance

    fun getPlatformRoutes(): List<UniversalPlatformRouteEntry> = listOf(
        UniversalPlatformRouteEntry(
            id = "rt_android_edge",
            platformRuntime = "Android Studio & Edge APKs (Kotlin / F-Droid / Play Store)",
            assignedRole = "Mobile Edge Cockpit & MCP Node",
            executionScopeModels = "Kotlin/Compose UI, LiteRT-LM, Kai 9000 (~3MB Alpine proot + Heartbeat), PocketHermes MCP, Obtainium, Knotwork, Switchboard, Maid (llama.cpp), FUTO Voice, PennyWise, Tailscale, NFC Tools (Retires Termux/Tasker/QPython)",
            ingestionTargetFormat = "app/src/main/assets/ & GGUF on A2 microSD; /data/atlas_vfs/ mirror",
            ramOrCostConstraint = "<= 1.5-2.0 GB RAM cap • Laplacian >= 80 & dHash >= 4"
        ),
        UniversalPlatformRouteEntry(
            id = "rt_gemini_colab",
            platformRuntime = "Gemini Notebook, Colab & Vertex AI ($19.99/mo AI Pro)",
            assignedRole = "System Spine, VLM & Bio-Compute",
            executionScopeModels = "NotebookLM native Python + Studio Video/Audio Overviews; Colab 200 compute units/mo mounting /EVO_ATLAS_VFS/ for Evo 2 (40B) BioNeMo NIM & GraphRAG; Stage 2 Gemini 3 VLM router",
            ingestionTargetFormat = "Gemini Notebook Sources, Colab Drive VFS, AI Studio & Vertex AI",
            ramOrCostConstraint = "$19.99/mo Baseline + 5TB Drive + $300/90d GCP"
        ),
        UniversalPlatformRouteEntry(
            id = "rt_local_sovereign",
            platformRuntime = "Local Sovereign Inference (LM Studio / Llama / Ollama)",
            assignedRole = "Zero-Cost Local Model Hub",
            executionScopeModels = "Headless LM Studio (localhost:1234/v1) & Ollama serving quantized Llama 3.1/3.2/3.3, DeepSeek-R1, and local embeddings on workstation/RTX 4090 nodes",
            ingestionTargetFormat = "OpenAI-compatible api_base for DSPy, TextGrad & Stage 2 fallback",
            ramOrCostConstraint = "$0.00/token local compute"
        ),
        UniversalPlatformRouteEntry(
            id = "rt_otel_dspy",
            platformRuntime = "Self-Optimizing & OTel Layer (DSPy / TextGrad / Arize / Promptbook)",
            assignedRole = "Differentiable Prompts & Tracing",
            executionScopeModels = "Promptbook versioned templates + DSPy (MIPROv2, GEPA, dspy.Assert) + TextGrad Autograd + OpenTelemetry/OpenInference into Arize Phoenix (:6006) & Langfuse",
            ingestionTargetFormat = "phoenix.otel.register() & MCP trace headers on FastAPI entrypoints",
            ramOrCostConstraint = "Wasserstein drift <= 0.25 • test.sh gate"
        ),
        UniversalPlatformRouteEntry(
            id = "rt_frontier_swarm",
            platformRuntime = "Claude, ChatGPT, DeepSeek & Kimi",
            assignedRole = "SASE Coding, Math & Swarm Corps",
            executionScopeModels = "Claude (AGENTS.md / SKILL.md / MRP.md lead architect), ChatGPT (BriefingScripts & schemas), DeepSeek (symbolic evomath/evochem & low-cost JSON), Kimi K2.5/K2.6 (long-context logs)",
            ingestionTargetFormat = "Project Knowledge + AGENTS.md + SPEC.md + skills_index.json",
            ramOrCostConstraint = "Routed via OpenRouter/LiteLLM 3-tier arbitrage"
        ),
        UniversalPlatformRouteEntry(
            id = "rt_skills_science",
            platformRuntime = "Skill Registries & Open Science (AAS / GitHub / HF / Kaggle / Binder)",
            assignedRole = "Reusable Skills & Public Proof",
            executionScopeModels = "agentic-awesome-skills (2,884+ skills via skills_index.json), one-person-company (Cursor/TRAE/Warp/Blender MCP/OpenClaw), Gradio Spaces, Kaggle GPUs, MyBinder, BioCommons/Zenodo/OSF DOIs",
            ingestionTargetFormat = ".claude/skills/SKILL.md, environment.yml & PaperOrchestra LaTeX",
            ramOrCostConstraint = "Weekly Wednesday Auto-DOI ship"
        ),
        UniversalPlatformRouteEntry(
            id = "rt_diffusers_gan",
            platformRuntime = "Stable Diffusion / Diffusers & GANs (FLUX.1 / SDXL / SinGAN)",
            assignedRole = "Generative Visual & 3D/4D Engine",
            executionScopeModels = "HF diffusers (FLUX.1-schnell, SDXL, DiffusionGemma), GANs/SinGAN anisotropic scaffolds, ControlNet architectural renders & SpatialAvatar-0 4D twins",
            ingestionTargetFormat = "5-Layer Bioprompt templates & FP8/BF16 guards in ComfyUI/HF",
            ramOrCostConstraint = "FP8/INT8 on edge • revert FP16 if SSIM < 0.90"
        )
    )

    fun getTimeBoxedBlocks(): List<TimeBoxedExecutionBlock> = listOf(
        TimeBoxedExecutionBlock("tb_1m", 1, 1, "Tap NTAG215 NFC or type ;now + pick tag (EBIKE, FIELD, LAB, PROP, CONTENT)", "Kai 9000 / PocketHermes renders 3-Card AR HUD (NOW <=12w, WHY delta, PROOF) + <=12s FUTO whisper", "Saved HUD screenshot + whisper note • Saves 45 mins/wk", "+0.50 Stability • Synergy 9.4/10"),
        TimeBoxedExecutionBlock("tb_5m", 5, 2, "Type ;log or trigger PennyWise; record 1 shift/expense/build + photo", "Appends schema-valid row to ShiftLog.csv / BuildLog.csv, hashes proof in /Proofstack/, drafts audit line", "Signed CSV row + hashed proof URL • Saves 90 mins/wk", "+1.00 Proof • Synergy 9.2/10"),
        TimeBoxedExecutionBlock("tb_15m", 15, 3, "Trigger ;deal or ;ship; pick (A) score property, (B) faceless short, or (C) Harbor task", "Stage 1/2 VLM + Gemini Notebook / OpenCode runs FHA/DSCR check, short script + CTA, or harbor run", "1 shippable micro-asset or test.sh pass • Saves 120 mins/wk", "+1.25 Shipping • Synergy 9.5/10"),
        TimeBoxedExecutionBlock("tb_30m", 30, 3, "Open OpenCode / Desktop Commander; target 1 friction leak", "LM Studio (Llama) + DSPy MIPROv2 + TextGrad compiles upgrade in OpenShell; Arize Phoenix logs OTel trace", "Passing unit/drift test + SKILL.md update • Saves 180 mins/wk", "+1.50 ROI • Synergy 9.6/10"),
        TimeBoxedExecutionBlock("tb_60m", 60, 4, "Lock Wednesday Ship block; compile 2 wks logs into 1 major asset", "PaperOrchestra compiles LaTeX/BibTeX; Gemini Notebook exports Cinematic Video; pushes GitHub -> OSF -> Zenodo", "Live DOI / SKU listing + lender bundle • Saves 240 mins/wk", "+2.00 Shipping • Synergy 9.7/10"),
        TimeBoxedExecutionBlock("tb_90m", 90, 5, "Launch Investment & Bottleneck Sim; input CapEx, weekly hrs & risk", "Models Bear/Base/Bull payback weeks (CapEx / Weekly Net Benefit) enforcing <= 52 wks & $1-$300/mo cap", "Logged decision memo + calendar sprint • Saves 300 mins/wk", "+2.50 Safety/ROI • Synergy 9.8/10")
    )

    fun getRankedScoreboard(): List<RankedEcosystemScoreboardItem> = listOf(
        RankedEcosystemScoreboardItem(1, "Atlas Godmode Agent Mesh (OpenClaw, Blink Claw, OpenLobster, OpenCode, MCP)", "Must Have Now", "24/7 daemon + 90% RAM cut (30MB Go); converts repos into SKILL.md & SaaS/API ($15k-$600k/yr)", 22.5, 18.5, 955, 9.35),
        RankedEcosystemScoreboardItem(2, "Mobile Edge & APK Cockpit (Kai 9000, PocketHermes, Maid, FUTO Voice, Tailscale, NFC)", "Must Have Now", "Zero-latency ;now/;log capture, offline Whisper + Stage 1 VLM (cuts cloud tokens 90%) + $25-$60/hr audits", 14.5, 16.8, 940, 9.15),
        RankedEcosystemScoreboardItem(3, "Dual-LLC Capital & Co-Living Engine (AssetCo 531110 + OpCo 541512 + HaaS IoT)", "Must Have Now", "$40k-$60k 0% APR OpCo credit stack funds 12-bed co-living + HaaS smart locks/kiosks (128% Yr-1 HaaS ROI)", 8.0, 14.2, 925, 9.10),
        RankedEcosystemScoreboardItem(4, "Self-Optimizing OTel & Prompt Spine (LM Studio, DSPy, TextGrad, Arize Phoenix, Harbor)", "Must Have Now", "Textual autograd + Wasserstein drift auto-healing + Sec. 41 R&D tax credit proof ($12.5k-$50k/yr)", 10.0, 13.6, 910, 8.95),
        RankedEcosystemScoreboardItem(5, "Gemini Notebook, Colab & PaperOrchestra (AI Pro $19.99, Evo 2, Kaggle, Zenodo/OSF)", "Next", "Native Python + Cinematic Video/Audio Overviews + auto LaTeX/DOI + AlgoVoi x402 ($0.01 USDC/call)", 9.5, 12.4, 895, 8.85),
        RankedEcosystemScoreboardItem(6, "Visual & 3D Fabrication Engine (FLUX.1/SDXL Diffusers, ComfyUI, GANs, Blender MCP)", "Later", "Automated AR HUD packs, architectural renders & 3D-printed IoT enclosures (300% markup; $50-$200/kit)", 6.0, 9.8, 850, 8.45)
    )

    fun getFiveYearProForma(): List<YearFiveProFormaColumn> = listOf(
        YearFiveProFormaColumn("Year 1", "Foundation", "$59,538", "-$780 ($65/mo)", "+$12,500", "+$31,700", "7-28 hrs/wk", "8.2/10 (10x)"),
        YearFiveProFormaColumn("Year 2", "Expansion", "$104,997", "-$1,800", "+$18,500", "+$46,100", "250 hrs/wk", "8.8/10 (50x)"),
        YearFiveProFormaColumn("Year 3", "Scale", "$236,994", "-$4,200", "+$28,000", "+$70,000", "500 hrs/wk", "9.2/10 (100x)"),
        YearFiveProFormaColumn("Year 4", "Portfolio", "$533,988", "-$9,600", "+$42,000", "+$120,400", "1,200 hrs/wk", "9.5/10 (500x)"),
        YearFiveProFormaColumn("Year 5", "Sovereignty", "$1,109,982", "-$18,000", "+$50,000+", "+$170,500", "2,500 hrs/wk", "9.8/10 (1000x)")
    )

    fun getNvidiaHardwarePhases(): List<NvidiaHardwarePhase> = listOf(
        NvidiaHardwarePhase("Phase 1", "Month 1 Zero-HW Core", "Google AI Pro ($19.99), GCP Startup ($300/90d), NVIDIA Dev NIM ($0) + Inception ($0; 75% off), Claude Pro ($20), HF PRO ($9), Copilot ($10), F-Droid ($0)", "TCL 50 XL NXTPAPER 5G + Wi-Fi Tethered Sidecar (DOOGEE/Samsung) + JLab Mic ($20-$40)", "$50-$96/mo subs | $20-$40 HW"),
        NvidiaHardwarePhase("Phase 2", "Month 2 Edge & Metering", "RunPod Serverless ($0.05-$0.07/GB + auto-stop), AlgoVoi x402/AP2 ($0.001-$0.01 USDC/call), Gumroad/Stripe ($0 base), Cloudflare", "512GB-1TB A2/U3/V30 MicroSDXC ($45-$85) for offline GGUF + 50-pack NTAG215 NFC & QR labels", "$65-$125/mo subs | $80-$130 HW"),
        NvidiaHardwarePhase("Phase 3", "Months 3-4 Power & PrintOps", "NVIDIA Omniverse / Isaac Sim ($0 Dev), Tailscale Plus ($0-$6), Cook County Open Data ($0) + PropStream/BatchLeads ($50-$99 burst)", "Anker 737 + Peltier cooler, EcoFlow River 2 Pro ($399-$549), FDM 3D Printer ($249-$399), ESP32 kit & laser measure", "$115-$225/mo subs | $880-$1,340 HW"),
        NvidiaHardwarePhase("Phase 4", "Months 5-12+ Sovereign Armory", "NVIDIA AI Enterprise / BioNeMo NIM ($1.00/GPU-hr or $1,125/GPU/yr w/ Inception 75% off once B2B >$2k/mo), Arize/Langfuse Pro", "Mac Mini M4 Pro 48GB ($1,799) or Dual-RTX 4090/5090, Jetson Orin Nano Super ($249), RPi 5 + Coral TPU HaaS, Recon Drone", "$150-$350/mo subs | $2.1k-$5.5k HW")
    )

    fun getNext10Actions(): List<PrioritizedActionStep> = listOf(
        PrioritizedActionStep(1, 1, 1, "Lock Daily Budget Cap & Trigger ;now", "Set DAILY_BUDGET_CAP=30.00 in .env/AGENTS.md; run ;now on Kai 9000 / PocketHermes", "+0.50 Stability"),
        PrioritizedActionStep(2, 5, 2, "Activate GCP Kill-Switch & Google AI Pro Spine", "Verify $30.00/d GCP billing alert & upload Ingestion Spec to Gemini Notebook", "+1.00 Safety/ROI"),
        PrioritizedActionStep(3, 10, 2, "Verify Android Edge APKs (arm64-v8a)", "Confirm Kai 9000 Alpine proot, PocketHermes MCP, FUTO Voice & Tailscale <= 2.0GB RAM", "+1.00 Stability"),
        PrioritizedActionStep(4, 15, 3, "Initialize OpenClaw, OpenCode & Desktop Commander", "npm i -g openclaw@latest && openclaw onboard --install-daemon; opencode /init -> AGENTS.md", "+1.50 Shipping"),
        PrioritizedActionStep(5, 15, 3, "Wire 3-Tier OpenRouter / LiteLLM Arbitrage", "Route LM Studio <=3B/8B -> Gemini Flash/DeepSeek/Kimi -> Claude Sonnet/Opus only for multi-file", "+1.50 ROI"),
        PrioritizedActionStep(6, 15, 3, "Link GitHub -> OSF -> Zenodo Auto-DOI Pipeline", "Connect releases so every Wednesday ship mints a permanent citable DOI", "+1.50 Proof"),
        PrioritizedActionStep(7, 30, 3, "Spin Up Docker + Arize Phoenix + DSPy/TextGrad Loop", "Launch Phoenix (:6006) & OpenWebUI; compile top 5 Promptbook templates with MIPROv2", "+1.75 ROI"),
        PrioritizedActionStep(8, 30, 4, "Execute Google Colab VFS & Evo 2 BioCommons Probe", "Mount /EVO_ATLAS_VFS/ in Colab to run Evo 2 + SymPy checks & sync to NotebookLM", "+1.75 Proof"),
        PrioritizedActionStep(9, 60, 4, "Trigger PaperOrchestra & Ship Weekly Asset", "Run PaperOrchestra Tuesday logs, export Studio Cinematic Video, ship public repo Wednesday", "+2.00 Shipping"),
        PrioritizedActionStep(10, 90, 5, "Run 90-Min Investment Sim & Sunday ArenaScore Rollup", "Stress-test Bear/Base/Bull payback weeks, verify AssetCo $0 card firewall, lock >= 8.0", "+3.00 System Lock")
    )

    fun getAppletAccessHistory(): List<AppletPortfolioHistoryEntry> = listOf(
        AppletPortfolioHistoryEntry("69bcfbff-ae6a-4506-814f-b06133c9d19e", "DashMetric", "SPANNER (Runtime 2)", "2026-11-18", "2026-10-17", "Centralized dashboard for tracking KPIs and real-time data metrics in one unified Android cockpit.", "Primary NexusForce Cockpit"),
        AppletPortfolioHistoryEntry("ai_radio", "AI Talk Radio", "BUNDLED", "2026-10-25", "2026-10-25", "Generate complete radio shows from simple prompts with music, realistic speech & visuals.", "Faceless Media Funnel / Audio Overviews"),
        AppletPortfolioHistoryEntry("research_visualization", "Research Visualization", "BUNDLED", "2026-10-25", "2025-12-27", "Research paper reimagined as an elegant, interactive narrative site.", "Wednesday PaperOrchestra & DOI Showcase"),
        AppletPortfolioHistoryEntry("ai-data-analyst", "AI Data Analyst", "BUNDLED", "2026-10-23", "2026-10-23", "Upload CSVs and let managed agents autonomously analyze metrics.", "ShiftLog.csv / BuildLog.csv & DSCR Underwriting"),
        AppletPortfolioHistoryEntry("interactive-annual-report", "Interactive Annual Report", "BUNDLED", "2026-10-22", "2026-10-22", "Interactive report showcasing biodiversity & quantitative KPI narratives.", "Section 41 R&D & AssetCo Annual Binder"),
        AppletPortfolioHistoryEntry("1bf1b14c-c09d-4466-89ec-6e5fa1c35ea1", "Remix: Mockup Magic", "SPANNER", "2026-06-20", "2026-03-28", "Visualize products across physical merchandising mediums using generative AI.", "3D PrintOps / HaaS SKU Packaging"),
        AppletPortfolioHistoryEntry("flash_ui", "Flash UI", "BUNDLED", "2025-12-27", "2025-12-27", "Rapidly generate UI variations and export production code.", "A2UI / Compose Rapid HUD Prototyper"),
        AppletPortfolioHistoryEntry("echo_paths", "EchoPaths", "BUNDLED", "2025-12-27", "2025-12-27", "Turn real GPS routes into immersive audio stories synced to journey duration.", "OSSEP E-Bike Corridor Whisper Companion"),
        AppletPortfolioHistoryEntry("robotics-spatial-understanding", "Robotics Spatial Understanding", "BUNDLED", "2025-10-29", "2025-10-29", "Interactive demo providing robots with spatial 3D bounding understanding.", "VAM Action Chunk & 4D Digital Twin Inspection"),
        AppletPortfolioHistoryEntry("infinite_wiki", "Infinite Wiki", "BUNDLED", "2025-10-29", "2025-10-29", "Every word hyperlinks to real-time generated knowledge graphs.", "NLP Corpus & Diátaxis Live Wiki"),
        AppletPortfolioHistoryEntry("past_forward", "Past Forward", "BUNDLED", "2025-10-29", "2025-09-07", "Character-consistent temporal image remixing with generative AI.", "Diffusers Consistency & ControlNet Reference"),
        AppletPortfolioHistoryEntry("home_canvas", "Home Canvas", "BUNDLED", "2025-09-07", "2025-09-07", "Drag, drop, and visualize products in real interior spaces.", "12-Bed Co-Living Rehab Staging Twin"),
        AppletPortfolioHistoryEntry("gemini_os", "Gemini OS", "BUNDLED", "2025-09-07", "2025-07-08", "Simulate an OS whose UI generates dynamically from user interactions.", "A2UI Generative Operating Surface"),
        AppletPortfolioHistoryEntry("promptdj", "PromptDJ", "BUNDLED", "2025-09-07", "2025-09-07", "Steer a continuous stream of music with text prompts.", "112-136 BPM Focus Cadence Audio Engine"),
        AppletPortfolioHistoryEntry("video-to-learning-app", "Video to Learning App", "BUNDLED", "2025-06-02", "2025-06-02", "Instantly turn YouTube videos into interactive learning apps.", "GenAI C1-C12 Interactive HTML Module Generator")
    )
}

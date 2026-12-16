package com.example.data

enum class MindmapCluster(
    val label: String,
    val shortLabel: String,
    val colorHex: String
) {
    ALL("All Clusters", "ALL", "#00F0FF"),
    AGENTS_PERSONAS("Hermes, Personas & APKs", "AGENTS", "#00FFA3"),
    CLAW_DOCKER_SKILLS("Claw, Docker & HTTPS Prompts", "CLAW/DOCKER", "#FFB800"),
    PROTOCOLS_UIS("A2C • A2UI • A2A • OpenWebUI • Dify • n8n", "A2A/APPS", "#00E5FF"),
    MULTIMODAL_GENAI("Diffusers, Transformers, VLMs & GANs", "GENAI/VLM", "#BD00FF"),
    RESEARCH_REPRO("NotebookLM, Colab, Kaggle, BioCommons & DOIs", "SCIENCE/DOI", "#38BDF8"),
    ATLAS_OPS_LAYERS("HTTPS SKU Atlas, L0–L9 Layers & Equations", "ATLAS/OPS", "#FF00EA")
}

enum class MindmapLayoutMode(val label: String, val description: String) {
    RADIAL_CONSTELLATION("Constellation", "Radial topology around Atlas Godmode Core"),
    TEN_LAYER_PIPELINE("10 Layers (L0–L9)", "Deterministic _0tohero → _monetization flow"),
    SIX_LEVEL_ASCENT("6 Mastery (L0–L5)", "Ascent progression from Setup to Infinite Cadence")
}

data class MindmapNode(
    val id: String,
    val title: String,
    val subtitle: String,
    val cluster: MindmapCluster,
    val x: Float,
    val y: Float,
    val tierBadge: String,
    val endpointUrl: String,
    val operationalLayer: String,
    val masteryLevel: String,
    val formulaOrSpec: String,
    val tags: List<String>,
    val isCoreHub: Boolean = false,
    val isUserCreated: Boolean = false
)

data class MindmapEdge(
    val id: String,
    val fromId: String,
    val toId: String,
    val relationLabel: String,
    val isBidirectional: Boolean = false
)

data class MindmapGraphState(
    val nodes: List<MindmapNode> = emptyList(),
    val edges: List<MindmapEdge> = emptyList(),
    val selectedNodeId: String = "atlas_godmode_core",
    val selectedCluster: MindmapCluster = MindmapCluster.ALL,
    val layoutMode: MindmapLayoutMode = MindmapLayoutMode.RADIAL_CONSTELLATION,
    val searchQuery: String = ""
)

object MindmapCanvasSeed {

    const val WORLD_CENTER_X = 1200f
    const val WORLD_CENTER_Y = 900f

    val operationalLayers: List<String> = listOf(
        "_0tohero (L0)",
        "_action (L1)",
        "_specs (L2)",
        "_context (L3)",
        "_diffusers (L4)",
        "_transformers (L5)",
        "_arenas (L6)",
        "_scores (L7)",
        "_proof (L8)",
        "_monetization (L9)"
    )

    val masteryLevels: List<String> = listOf(
        "L0: SETUP",
        "L1: PROOF",
        "L2: PATTERN",
        "L3: TIME",
        "L4: SYNERGY",
        "L5: CADENCE"
    )

    fun createInitialGraph(): MindmapGraphState {
        val nodes = listOf(
            MindmapNode(
                id = "atlas_godmode_core",
                title = "Atlas Godmode Hub",
                subtitle = "Godmode Inference & Multi-Modal Core",
                cluster = MindmapCluster.ATLAS_OPS_LAYERS,
                x = 1200f,
                y = 900f,
                tierBadge = "CORE",
                endpointUrl = "https://atlas.evobio.local/godmode",
                operationalLayer = "_action (L1)",
                masteryLevel = "L5: CADENCE",
                formulaOrSpec = "ArenaScore = 0.30(ROI) + 0.25(Stability) + 0.15(Safety) + 0.15(Proof) + 0.15(Shipping) >= 8.0",
                tags = listOf("godmode", "orchestrator", "mcp", "a2a"),
                isCoreHub = true
            ),
            MindmapNode(
                id = "https_sku_atlas",
                title = "HTTPS SKU Atlas",
                subtitle = "Verified HTTPS SKU Registry & Provenance",
                cluster = MindmapCluster.ATLAS_OPS_LAYERS,
                x = 1200f,
                y = 650f,
                tierBadge = "HTTPS",
                endpointUrl = "https://sku.evobioatlas.com/v1/atlas",
                operationalLayer = "_specs (L2)",
                masteryLevel = "L2: PATTERN",
                formulaOrSpec = "Every SKU routes through HTTPS endpoints + SHA-256 Proofstack + L0..L9 deterministic suffixes.",
                tags = listOf("https", "sku-atlas", "provenance", "registry")
            ),
            MindmapNode(
                id = "compounding_equations",
                title = "Compounding Equations",
                subtitle = "NY_mo • CFM • CS_t Governance",
                cluster = MindmapCluster.ATLAS_OPS_LAYERS,
                x = 1480f,
                y = 690f,
                tierBadge = "MATH",
                endpointUrl = "https://dashmetric.yourcompany.com/equations",
                operationalLayer = "_monetization (L9)",
                masteryLevel = "L3: TIME",
                formulaOrSpec = "NY_mo = (R_base + R_HaaS + R_3D/API) - (C_debt/lease + C_token/perk); CFM = Π(1 + γ_k·η_k); CS_t = CS_{t-1}(1+g_net) + ΔProof_t·w_proof",
                tags = listOf("ny_mo", "cfm", "compounding", "roi")
            ),
            MindmapNode(
                id = "walkthrough_8_rooms",
                title = "8-Room Punch-List",
                subtitle = "STC-58+ Multi-Unit Physical Habitat",
                cluster = MindmapCluster.ATLAS_OPS_LAYERS,
                x = 920f,
                y = 690f,
                tierBadge = "HABITAT",
                endpointUrl = "https://evobioatlas.com/walkthrough-8-rooms",
                operationalLayer = "_proof (L8)",
                masteryLevel = "L1: PROOF",
                formulaOrSpec = "Rooms 1–8 sign-off: Bath/Wet Zones, SPC LVP+IXPE acoustic floors, 2200K PIR night lighting, NTAG215 smart locks & egress.",
                tags = listOf("8-bedroom", "stc-58", "punch-list", "habitat")
            ),
            MindmapNode(
                id = "hermes_agent",
                title = "Hermes Agents",
                subtitle = "Autonomous Tool-Calling Field Router",
                cluster = MindmapCluster.AGENTS_PERSONAS,
                x = 760f,
                y = 900f,
                tierBadge = "AGENT",
                endpointUrl = "https://hermes.evobioatlas.com/mcp",
                operationalLayer = "_action (L1)",
                masteryLevel = "L4: SYNERGY",
                formulaOrSpec = "PocketHermes MCP router with bounded autonomy, memory WAL, and sub-20ms A2A task dispatch.",
                tags = listOf("hermes", "agents", "mcp", "tool-calling")
            ),
            MindmapNode(
                id = "agent_personas",
                title = "Agent Personas",
                subtitle = "Emotional GPT & Role Profiles (1,000x)",
                cluster = MindmapCluster.AGENTS_PERSONAS,
                x = 540f,
                y = 770f,
                tierBadge = "PERSONA",
                endpointUrl = "https://atlas.evobio.local/personas",
                operationalLayer = "_context (L3)",
                masteryLevel = "L2: PATTERN",
                formulaOrSpec = "3 Emotional GPT States: Calm De-Escalation (<=12 words, 2200K), High-Momentum Builder (5600K), Empathetic Concierge.",
                tags = listOf("personas", "emotional-gpt", "profiles", "prompts")
            ),
            MindmapNode(
                id = "kai_apk",
                title = "KAI APK",
                subtitle = "Mobile Edge Operator & Field Scanner",
                cluster = MindmapCluster.AGENTS_PERSONAS,
                x = 460f,
                y = 960f,
                tierBadge = "APK",
                endpointUrl = "https://releases.evobioatlas.com/kai-edge.apk",
                operationalLayer = "_0tohero (L0)",
                masteryLevel = "L1: PROOF",
                formulaOrSpec = "Android APK packaging NFC NTAG215 field audit, room punch-list capture, and low-glare NXTPAPER HUD.",
                tags = listOf("kai", "apk", "android", "nfc", "edge")
            ),
            MindmapNode(
                id = "hermes_apk",
                title = "Hermes APK",
                subtitle = "PocketHermes Offline-First Terminal",
                cluster = MindmapCluster.AGENTS_PERSONAS,
                x = 560f,
                y = 1130f,
                tierBadge = "APK",
                endpointUrl = "https://releases.evobioatlas.com/pocket-hermes.apk",
                operationalLayer = "_action (L1)",
                masteryLevel = "L3: TIME",
                formulaOrSpec = "Self-contained Android APK with SQLite local knowledge graph, OTLP telemetry emitter, and MCP bridge.",
                tags = listOf("hermes-apk", "android", "sqlite", "offline-first")
            ),
            MindmapNode(
                id = "openplanter",
                title = "OpenPlanter",
                subtitle = "Biophilic Telemetry & Habitat Control",
                cluster = MindmapCluster.AGENTS_PERSONAS,
                x = 770f,
                y = 1140f,
                tierBadge = "BIO-OS",
                endpointUrl = "https://openplanter.evobioatlas.com",
                operationalLayer = "_specs (L2)",
                masteryLevel = "L4: SYNERGY",
                formulaOrSpec = "Coordinates Pyrocystis bioreactors, ESP32-S3 CO2/lux nodes, ultrasonic diffusers & peristaltic manifolds.",
                tags = listOf("openplanter", "biophilic", "mqtt", "esp32")
            ),
            MindmapNode(
                id = "lobster_agent",
                title = "Lobster",
                subtitle = "Multi-Step Shell & Workflow Runner",
                cluster = MindmapCluster.AGENTS_PERSONAS,
                x = 710f,
                y = 1310f,
                tierBadge = "RUNNER",
                endpointUrl = "https://lobster.evobioatlas.com/pipeline",
                operationalLayer = "_action (L1)",
                masteryLevel = "L2: PATTERN",
                formulaOrSpec = "Deterministic YAML/JSON workflow pipes with human-in-the-loop approval gates and verifiable artifacts.",
                tags = listOf("lobster", "workflow", "approval-gate")
            ),
            MindmapNode(
                id = "openhands_agent",
                title = "OpenHands",
                subtitle = "Autonomous Software & Repo Engineer",
                cluster = MindmapCluster.AGENTS_PERSONAS,
                x = 930f,
                y = 1280f,
                tierBadge = "DEV-AI",
                endpointUrl = "https://openhands.dev",
                operationalLayer = "_arenas (L6)",
                masteryLevel = "L4: SYNERGY",
                formulaOrSpec = "Sandboxed Docker coding agent executing PR tests, Gradle builds, and automated code synthesis.",
                tags = listOf("openhands", "coding-agent", "docker", "ci")
            ),
            MindmapNode(
                id = "openclaw_hub",
                title = "OpenClaw",
                subtitle = "Claw Orchestrator & SOUL.md Runtime",
                cluster = MindmapCluster.CLAW_DOCKER_SKILLS,
                x = 920f,
                y = 480f,
                tierBadge = "CLAW",
                endpointUrl = "https://openclaw.ai",
                operationalLayer = "_context (L3)",
                masteryLevel = "L3: TIME",
                formulaOrSpec = "OpenClaw + ZeroClaw (<5MB Rust enclave) runtime coordinating agent skills and WAL persistence.",
                tags = listOf("claw", "openclaw", "zeroclaw", "soul-md")
            ),
            MindmapNode(
                id = "claw_docker",
                title = "Claw Docker",
                subtitle = "Isolated Container & PRoot Sandboxes",
                cluster = MindmapCluster.CLAW_DOCKER_SKILLS,
                x = 700f,
                y = 430f,
                tierBadge = "DOCKER",
                endpointUrl = "https://hub.docker.com/r/evobio/claw-runtime",
                operationalLayer = "_specs (L2)",
                masteryLevel = "L2: PATTERN",
                formulaOrSpec = "Docker / Alpine PRoot isolated execution containers with reproducible MCP server mounts.",
                tags = listOf("docker", "claw", "proot", "container")
            ),
            MindmapNode(
                id = "openclaw_skills",
                title = "OpenClaw Skills",
                subtitle = "SKILL.md Modular Capability Packs",
                cluster = MindmapCluster.CLAW_DOCKER_SKILLS,
                x = 800f,
                y = 260f,
                tierBadge = "SKILLS",
                endpointUrl = "https://skills.openclaw.ai",
                operationalLayer = "_context (L3)",
                masteryLevel = "L2: PATTERN",
                formulaOrSpec = "Hot-loadable SKILL.md manifests + reference scripts for Play compliance, RAG, and telemetry audits.",
                tags = listOf("openclaw", "skills", "skill-md", "plugins")
            ),
            MindmapNode(
                id = "chatgpt_https_prompt",
                title = "ChatGPT HTTPS Prompt",
                subtitle = "HTTPS Webhook & Structured GPT Prompt",
                cluster = MindmapCluster.CLAW_DOCKER_SKILLS,
                x = 1040f,
                y = 300f,
                tierBadge = "PROMPT",
                endpointUrl = "https://chatgpt.com/g/atlas-godmode-https",
                operationalLayer = "_0tohero (L0)",
                masteryLevel = "L1: PROOF",
                formulaOrSpec = "5-Section SuperPrompt + HTTPS Actions bridging GPT reasoning to OpenClaw, n8n, and SKU Atlas APIs.",
                tags = listOf("chatgpt", "https", "prompt", "superprompt")
            ),
            MindmapNode(
                id = "a2a_protocol",
                title = "A2A Protocol",
                subtitle = "Agent-to-Agent Discovery & Task Mesh",
                cluster = MindmapCluster.PROTOCOLS_UIS,
                x = 1620f,
                y = 890f,
                tierBadge = "A2A",
                endpointUrl = "https://a2a-protocol.org/v1",
                operationalLayer = "_action (L1)",
                masteryLevel = "L4: SYNERGY",
                formulaOrSpec = "AgentCard JSON capability discovery + cross-agent delegation across Hermes, OpenHands, Dify & n8n.",
                tags = listOf("a2a", "agentcard", "mesh", "protocol")
            ),
            MindmapNode(
                id = "a2ui_aui",
                title = "A2UI & AUI",
                subtitle = "Agent-to-UI & Adaptive Generative Surfaces",
                cluster = MindmapCluster.PROTOCOLS_UIS,
                x = 1860f,
                y = 770f,
                tierBadge = "A2UI/AUI",
                endpointUrl = "https://a2ui.org/spec",
                operationalLayer = "_diffusers (L4)",
                masteryLevel = "L3: TIME",
                formulaOrSpec = "Declarative JSON component payloads streamed by agents directly into Jetpack Compose & WebXR HUDs.",
                tags = listOf("a2ui", "aui", "generative-ui", "compose")
            ),
            MindmapNode(
                id = "a2c_bridge",
                title = "A2C Bridge",
                subtitle = "Agent-to-Context & Compute Routing",
                cluster = MindmapCluster.PROTOCOLS_UIS,
                x = 1850f,
                y = 970f,
                tierBadge = "A2C",
                endpointUrl = "https://a2c.evobioatlas.com/router",
                operationalLayer = "_context (L3)",
                masteryLevel = "L3: TIME",
                formulaOrSpec = "Routes agent intents to ChromaDB/pgvector RAG context and quantized edge/cloud compute targets.",
                tags = listOf("a2c", "context", "compute", "rag")
            ),
            MindmapNode(
                id = "openwebui",
                title = "OpenWebUI",
                subtitle = "Unified Local & Cloud Chat Workspace",
                cluster = MindmapCluster.PROTOCOLS_UIS,
                x = 1780f,
                y = 1150f,
                tierBadge = "WEBUI",
                endpointUrl = "https://openwebui.com",
                operationalLayer = "_action (L1)",
                masteryLevel = "L2: PATTERN",
                formulaOrSpec = "OpenWebUI frontend wired to vLLM/Ollama/Gemini pipelines, RAG collections, and A2A tools.",
                tags = listOf("openwebui", "chat", "ollama", "vllm")
            ),
            MindmapNode(
                id = "dify_apps",
                title = "Dify Apps",
                subtitle = "Visual LLM Workflow & Agent Builder",
                cluster = MindmapCluster.PROTOCOLS_UIS,
                x = 2030f,
                y = 1090f,
                tierBadge = "DIFY",
                endpointUrl = "https://dify.ai",
                operationalLayer = "_arenas (L6)",
                masteryLevel = "L3: TIME",
                formulaOrSpec = "Declarative DSL workflows exposing REST/A2A endpoints, RAG pipelines, and tool-use telemetry.",
                tags = listOf("dify", "apps", "dsl", "workflows")
            ),
            MindmapNode(
                id = "ghostwork",
                title = "GhostWork",
                subtitle = "Headless Silent Background Workers",
                cluster = MindmapCluster.PROTOCOLS_UIS,
                x = 1980f,
                y = 600f,
                tierBadge = "DAEMON",
                endpointUrl = "https://ghostwork.evobioatlas.com",
                operationalLayer = "_scores (L7)",
                masteryLevel = "L5: CADENCE",
                formulaOrSpec = "Autonomous cron/event workers executing nightly SEO, telemetry compaction, and proof audits.",
                tags = listOf("ghostwork", "headless", "workers", "cadence")
            ),
            MindmapNode(
                id = "n8n_a2a",
                title = "n8n A2A",
                subtitle = "Webhook & 400+ Node A2A Automation",
                cluster = MindmapCluster.PROTOCOLS_UIS,
                x = 1660f,
                y = 540f,
                tierBadge = "N8N",
                endpointUrl = "https://n8n.io",
                operationalLayer = "_monetization (L9)",
                masteryLevel = "L4: SYNERGY",
                formulaOrSpec = "Orchestrates Stripe/Gumroad settlements, Firestore sync triggers, and A2A agent webhooks.",
                tags = listOf("n8n", "a2a", "webhooks", "automation")
            ),
            MindmapNode(
                id = "nexus_dashboards",
                title = "Dashboards HUD",
                subtitle = "NexusForce M3 + Vico Live Telemetry",
                cluster = MindmapCluster.PROTOCOLS_UIS,
                x = 1480f,
                y = 1130f,
                tierBadge = "DASH",
                endpointUrl = "https://dashmetric.yourcompany.com",
                operationalLayer = "_scores (L7)",
                masteryLevel = "L5: CADENCE",
                formulaOrSpec = "Real-time multi-device Vico charts, ArenaScore matrix, OTel spans & Tactical HUD overlays.",
                tags = listOf("dashboards", "vico", "telemetry", "hud")
            ),
            MindmapNode(
                id = "godmode_inference",
                title = "Godmode Inference",
                subtitle = "Quantized Multi-Model Router (vLLM/LiteRT)",
                cluster = MindmapCluster.MULTIMODAL_GENAI,
                x = 1230f,
                y = 1210f,
                tierBadge = "INFER",
                endpointUrl = "https://inference.evobioatlas.com",
                operationalLayer = "_transformers (L5)",
                masteryLevel = "L4: SYNERGY",
                formulaOrSpec = "Routes prompts across Gemini, vLLM, Ollama, LiteRT & RunPod within <=$10/mo API cap.",
                tags = listOf("godmode", "inference", "multimodal", "vllm")
            ),
            MindmapNode(
                id = "multimodal_stacks",
                title = "Multimodal Stacks",
                subtitle = "Audio • Vision • Action • 3D Fusion",
                cluster = MindmapCluster.MULTIMODAL_GENAI,
                x = 1120f,
                y = 1430f,
                tierBadge = "MULTI",
                endpointUrl = "https://stacks.evobioatlas.com/multimodal",
                operationalLayer = "_transformers (L5)",
                masteryLevel = "L3: TIME",
                formulaOrSpec = "Unified vision + audio + sensor fusion pipeline feeding AR HUDs and biometric safety checks.",
                tags = listOf("multimodal", "stacks", "sensor-fusion")
            ),
            MindmapNode(
                id = "hf_diffusers",
                title = "Diffusers",
                subtitle = "Latent Space & Structural Diffusion",
                cluster = MindmapCluster.MULTIMODAL_GENAI,
                x = 1350f,
                y = 1450f,
                tierBadge = "DIFFUSE",
                endpointUrl = "https://huggingface.co/docs/diffusers",
                operationalLayer = "_diffusers (L4)",
                masteryLevel = "L2: PATTERN",
                formulaOrSpec = "Bio-inspired 2D-to-3D TPMS gyroid lattice & architectural concept synthesis pipelines.",
                tags = listOf("diffusers", "latent", "3d", "materials")
            ),
            MindmapNode(
                id = "hf_transformers",
                title = "Transformers",
                subtitle = "Token Loops, LoRA & Attention Graphs",
                cluster = MindmapCluster.MULTIMODAL_GENAI,
                x = 1520f,
                y = 1350f,
                tierBadge = "XFORM",
                endpointUrl = "https://huggingface.co/docs/transformers",
                operationalLayer = "_transformers (L5)",
                masteryLevel = "L3: TIME",
                formulaOrSpec = "Backbone tokenization, Evo 2 genomic sequences, and DSPy/TextGrad prompt optimization.",
                tags = listOf("transformers", "lora", "attention", "nlp")
            ),
            MindmapNode(
                id = "vlms_engine",
                title = "VLMs (Vision-Lang)",
                subtitle = "Photo-Proof Audits & Habitat Inspection",
                cluster = MindmapCluster.MULTIMODAL_GENAI,
                x = 1660f,
                y = 1520f,
                tierBadge = "VLM",
                endpointUrl = "https://evobioatlas.com/vlm-audits",
                operationalLayer = "_proof (L8)",
                masteryLevel = "L4: SYNERGY",
                formulaOrSpec = "Automated photo-proof verification for e-bike lockups, room turnovers & $25–$600 micro-audits.",
                tags = listOf("vlms", "vision", "photo-proof", "audits")
            ),
            MindmapNode(
                id = "gans_synth",
                title = "GANs Synthesis",
                subtitle = "Adversarial Texture & Acoustic Twin Gen",
                cluster = MindmapCluster.MULTIMODAL_GENAI,
                x = 1230f,
                y = 1640f,
                tierBadge = "GAN",
                endpointUrl = "https://evobioatlas.com/gans",
                operationalLayer = "_diffusers (L4)",
                masteryLevel = "L2: PATTERN",
                formulaOrSpec = "Fast real-time adversarial synthesis for EEG/sEMG biosignal augmentation & material shaders.",
                tags = listOf("gans", "augmentation", "biosignals")
            ),
            MindmapNode(
                id = "stable_diffusion",
                title = "Stable Diffusion",
                subtitle = "SDXL / Flux Habitat & Merch Renders",
                cluster = MindmapCluster.MULTIMODAL_GENAI,
                x = 1460f,
                y = 1620f,
                tierBadge = "SDXL",
                endpointUrl = "https://stability.ai",
                operationalLayer = "_diffusers (L4)",
                masteryLevel = "L2: PATTERN",
                formulaOrSpec = "Renders Cyber-Biophilic Solarpunk interiors, 3D STL previews, and campus tactical posters.",
                tags = listOf("stable-diffusion", "sdxl", "renders")
            ),
            MindmapNode(
                id = "diffusers_js",
                title = "Diffusers.js (WebGPU)",
                subtitle = "In-Browser Zero-API Diffusion",
                cluster = MindmapCluster.MULTIMODAL_GENAI,
                x = 1580f,
                y = 1660f,
                tierBadge = "WEBGPU",
                endpointUrl = "https://huggingface.co/blog/diffusersjs",
                operationalLayer = "_diffusers (L4)",
                masteryLevel = "L3: TIME",
                formulaOrSpec = "Client-side WebGPU diffusion with zero server/API overhead (huggingface.co/blog/diffusersjs).",
                tags = listOf("diffusers.js", "webgpu", "dit", "zero-api", "huggingface")
            ),
            MindmapNode(
                id = "livespace_spatial",
                title = "LiveSpace 3D Memory",
                subtitle = "Streaming Spatial Intelligence",
                cluster = MindmapCluster.MULTIMODAL_GENAI,
                x = 1720f,
                y = 1640f,
                tierBadge = "SPATIAL",
                endpointUrl = "https://huggingface.co/papers/2612.18693",
                operationalLayer = "_proof (L8)",
                masteryLevel = "L4: SYNERGY",
                formulaOrSpec = "Online spatial memory and real-time reasoning for streaming spatial intelligence (arXiv:2612.18693).",
                tags = listOf("livespace", "spatial-memory", "3d", "arxiv:2612.18693", "vlm")
            ),
            MindmapNode(
                id = "notebook_lm",
                title = "NotebookLM",
                subtitle = "Grounded Source Synthesis & Briefings",
                cluster = MindmapCluster.RESEARCH_REPRO,
                x = 1360f,
                y = 330f,
                tierBadge = "NBLM",
                endpointUrl = "https://notebooklm.google.com",
                operationalLayer = "_context (L3)",
                masteryLevel = "L2: PATTERN",
                formulaOrSpec = "Grounds multi-PDF architecture playbooks, DOIs, and GraphRAG corpora with verifiable citations.",
                tags = listOf("notebooklm", "notebookllm", "citations", "rag")
            ),
            MindmapNode(
                id = "google_colab",
                title = "Google Colab",
                subtitle = "Cloud T4/A100 Eval & Training Notebooks",
                cluster = MindmapCluster.RESEARCH_REPRO,
                x = 1560f,
                y = 220f,
                tierBadge = "COLAB",
                endpointUrl = "https://colab.research.google.com",
                operationalLayer = "_arenas (L6)",
                masteryLevel = "L2: PATTERN",
                formulaOrSpec = "Zero-idle GPU notebook bursts for PyTorch, Diffusers, and Seed2.0 formal solver benchmarks.",
                tags = listOf("colab", "gpu", "jupyter", "notebooks")
            ),
            MindmapNode(
                id = "kaggle_hub",
                title = "Kaggle",
                subtitle = "Datasets, Competitions & Notebooks",
                cluster = MindmapCluster.RESEARCH_REPRO,
                x = 1760f,
                y = 310f,
                tierBadge = "KAGGLE",
                endpointUrl = "https://www.kaggle.com",
                operationalLayer = "_arenas (L6)",
                masteryLevel = "L3: TIME",
                formulaOrSpec = "Hosts public telemetry benchmarks, StealthAuthorityScore replication kernels & open datasets.",
                tags = listOf("kaggle", "datasets", "benchmarks")
            ),
            MindmapNode(
                id = "biocommons",
                title = "BioCommons",
                subtitle = "Evo 2, NeuralBench & Bio-Simulations",
                cluster = MindmapCluster.RESEARCH_REPRO,
                x = 1480f,
                y = 460f,
                tierBadge = "BIO",
                endpointUrl = "https://biocommons.org",
                operationalLayer = "_specs (L2)",
                masteryLevel = "L3: TIME",
                formulaOrSpec = "Genomic & biophilic commons bridging Evo 2 DNA language models with physical bioreactor telemetry.",
                tags = listOf("biocommons", "evo2", "genomics", "neuralbench")
            ),
            MindmapNode(
                id = "binder_repro",
                title = "Binder",
                subtitle = "One-Click Reproducible Execution Envs",
                cluster = MindmapCluster.RESEARCH_REPRO,
                x = 1860f,
                y = 450f,
                tierBadge = "BINDER",
                endpointUrl = "https://mybinder.org",
                operationalLayer = "_proof (L8)",
                masteryLevel = "L1: PROOF",
                formulaOrSpec = "Containerized repo2docker interactive notebooks validating computational claims cleanly.",
                tags = listOf("binder", "reproducible", "repo2docker")
            ),
            MindmapNode(
                id = "zenodo_doi",
                title = "Zenodo",
                subtitle = "Immutable CERN DOI Archival Releases",
                cluster = MindmapCluster.RESEARCH_REPRO,
                x = 1230f,
                y = 140f,
                tierBadge = "DOI",
                endpointUrl = "https://zenodo.org",
                operationalLayer = "_proof (L8)",
                masteryLevel = "L1: PROOF",
                formulaOrSpec = "Mints permanent DOIs for STL archives, STC-58 BOM datasets, and benchmark artifacts.",
                tags = listOf("zenodo", "doi", "archive", "proof")
            ),
            MindmapNode(
                id = "osf_registry",
                title = "OSF",
                subtitle = "Open Science Framework Preregistration",
                cluster = MindmapCluster.RESEARCH_REPRO,
                x = 1620f,
                y = 90f,
                tierBadge = "OSF",
                endpointUrl = "https://osf.io",
                operationalLayer = "_proof (L8)",
                masteryLevel = "L1: PROOF",
                formulaOrSpec = "Immutable research pre-registrations, timestamped protocols, and replication logs.",
                tags = listOf("osf", "open-science", "preregistration")
            )
        )

        val edges = listOf(
            MindmapEdge("e_core_sku", "atlas_godmode_core", "https_sku_atlas", "HTTPS SKU"),
            MindmapEdge("e_core_hermes", "atlas_godmode_core", "hermes_agent", "MCP / Tool"),
            MindmapEdge("e_core_a2a", "atlas_godmode_core", "a2a_protocol", "A2A Mesh", isBidirectional = true),
            MindmapEdge("e_core_infer", "atlas_godmode_core", "godmode_inference", "Inference"),
            MindmapEdge("e_core_openclaw", "atlas_godmode_core", "openclaw_hub", "SOUL.md"),
            MindmapEdge("e_core_dash", "atlas_godmode_core", "nexus_dashboards", "Telemetry"),
            MindmapEdge("e_sku_eq", "https_sku_atlas", "compounding_equations", "NY_mo / CFM"),
            MindmapEdge("e_sku_rooms", "https_sku_atlas", "walkthrough_8_rooms", "Room SKUs"),
            MindmapEdge("e_rooms_planter", "walkthrough_8_rooms", "openplanter", "IoT / NFC"),
            MindmapEdge("e_eq_n8n", "compounding_equations", "n8n_a2a", "Settlement"),
            MindmapEdge("e_hermes_persona", "hermes_agent", "agent_personas", "Persona"),
            MindmapEdge("e_hermes_kai", "hermes_agent", "kai_apk", "Edge Sync"),
            MindmapEdge("e_hermes_apk", "hermes_agent", "hermes_apk", "Pocket APK"),
            MindmapEdge("e_hermes_planter", "hermes_agent", "openplanter", "Habitat"),
            MindmapEdge("e_hermes_lobster", "hermes_agent", "lobster_agent", "Pipe"),
            MindmapEdge("e_lobster_openhands", "lobster_agent", "openhands_agent", "PR Build"),
            MindmapEdge("e_openhands_infer", "openhands_agent", "godmode_inference", "Code LLM"),
            MindmapEdge("e_kai_rooms", "kai_apk", "walkthrough_8_rooms", "Punch-List"),
            MindmapEdge("e_openclaw_docker", "openclaw_hub", "claw_docker", "Container"),
            MindmapEdge("e_openclaw_skills", "openclaw_hub", "openclaw_skills", "SKILL.md"),
            MindmapEdge("e_skills_gpt", "openclaw_skills", "chatgpt_https_prompt", "HTTPS Prompt"),
            MindmapEdge("e_gpt_sku", "chatgpt_https_prompt", "https_sku_atlas", "JSON Spec"),
            MindmapEdge("e_docker_hermes", "claw_docker", "hermes_agent", "Sandbox"),
            MindmapEdge("e_a2a_a2ui", "a2a_protocol", "a2ui_aui", "A2UI Stream"),
            MindmapEdge("e_a2a_a2c", "a2a_protocol", "a2c_bridge", "A2C Route"),
            MindmapEdge("e_a2a_openwebui", "a2a_protocol", "openwebui", "Tool Pipe"),
            MindmapEdge("e_a2a_dify", "a2a_protocol", "dify_apps", "Dify DSL"),
            MindmapEdge("e_a2a_n8n", "a2a_protocol", "n8n_a2a", "Webhook"),
            MindmapEdge("e_a2ui_ghost", "a2ui_aui", "ghostwork", "Background"),
            MindmapEdge("e_a2ui_dash", "a2ui_aui", "nexus_dashboards", "HUD Render"),
            MindmapEdge("e_openwebui_infer", "openwebui", "godmode_inference", "OpenAI API"),
            MindmapEdge("e_dify_a2c", "dify_apps", "a2c_bridge", "RAG Context"),
            MindmapEdge("e_infer_multi", "godmode_inference", "multimodal_stacks", "Fusion"),
            MindmapEdge("e_infer_diff", "godmode_inference", "hf_diffusers", "Latent"),
            MindmapEdge("e_infer_xform", "godmode_inference", "hf_transformers", "Tokens"),
            MindmapEdge("e_diff_sd", "hf_diffusers", "stable_diffusion", "SDXL / Flux"),
            MindmapEdge("e_multi_gan", "multimodal_stacks", "gans_synth", "Synthesis"),
            MindmapEdge("e_xform_vlm", "hf_transformers", "vlms_engine", "Vision-Lang"),
            MindmapEdge("e_vlm_dash", "vlms_engine", "nexus_dashboards", "Audit Proof"),
            MindmapEdge("e_sku_nblm", "https_sku_atlas", "notebook_lm", "Corpus"),
            MindmapEdge("e_nblm_colab", "notebook_lm", "google_colab", "Colab Eval"),
            MindmapEdge("e_colab_kaggle", "google_colab", "kaggle_hub", "Kernels"),
            MindmapEdge("e_sku_bio", "https_sku_atlas", "biocommons", "Bio Commons"),
            MindmapEdge("e_bio_binder", "biocommons", "binder_repro", "Repro Env"),
            MindmapEdge("e_nblm_zenodo", "notebook_lm", "zenodo_doi", "DOI Proof"),
            MindmapEdge("e_colab_osf", "google_colab", "osf_registry", "Preregister"),
            MindmapEdge("e_bio_infer", "biocommons", "hf_transformers", "Evo 2 Weights")
        )

        return MindmapGraphState(
            nodes = nodes,
            edges = edges,
            selectedNodeId = "atlas_godmode_core",
            selectedCluster = MindmapCluster.ALL,
            layoutMode = MindmapLayoutMode.RADIAL_CONSTELLATION,
            searchQuery = ""
        )
    }

    fun resolveNodePosition(node: MindmapNode, allNodes: List<MindmapNode>, mode: MindmapLayoutMode): Pair<Float, Float> {
        return when (mode) {
            MindmapLayoutMode.RADIAL_CONSTELLATION -> node.x to node.y
            MindmapLayoutMode.TEN_LAYER_PIPELINE -> {
                val layerIndex = operationalLayers.indexOfFirst {
                    node.operationalLayer.startsWith(it.substringBefore(" "))
                }.let { if (it >= 0) it else 1 }
                val sameLayer = allNodes.filter {
                    it.operationalLayer.startsWith(operationalLayers[layerIndex].substringBefore(" "))
                }
                val rowIdx = sameLayer.indexOfFirst { it.id == node.id }.coerceAtLeast(0)
                val x = 220f + layerIndex * 290f
                val y = 340f + rowIdx * 195f
                x to y
            }
            MindmapLayoutMode.SIX_LEVEL_ASCENT -> {
                val levelIndex = masteryLevels.indexOfFirst {
                    node.masteryLevel.startsWith(it.substringBefore(":"))
                }.let { if (it >= 0) it else 2 }
                val sameLevel = allNodes.filter {
                    it.masteryLevel.startsWith(masteryLevels[levelIndex].substringBefore(":"))
                }
                val rowIdx = sameLevel.indexOfFirst { it.id == node.id }.coerceAtLeast(0)
                val x = 260f + levelIndex * 360f
                val y = 260f + rowIdx * 175f
                x to y
            }
        }
    }
}

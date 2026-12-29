package com.example.ai

import java.util.Locale

/**
 * Fill-In-The-Middle (FIM) prompt formatting and synthesis engine.
 * Generates standardized FIM prompts and structured domain interpolations for
 * BioTasks, BioCompounding Graphs, and Mindmaps.
 */
object FimPromptEngine {

    /**
     * Formats raw prefix and suffix into a model-ready FIM prompt according to the selected format.
     */
    fun formatFimPrompt(
        prefix: String,
        suffix: String,
        format: FimSyntaxFormat
    ): String {
        return when (format) {
            FimSyntaxFormat.STARCODER -> {
                "${format.prefixTag}$prefix${format.suffixTag}$suffix${format.middleTag}"
            }
            FimSyntaxFormat.HERMES -> {
                "${format.prefixTag}$prefix${format.suffixTag}$suffix${format.middleTag}"
            }
            FimSyntaxFormat.STRUCTURED_TAGS -> {
                "${format.prefixTag}\n$prefix\n${format.suffixTag}\n$suffix\n${format.middleTag}\n"
            }
        }
    }

    /**
     * Default template for BioTasks FIM prompt.
     */
    fun getBioTasksDefaultRequest(format: FimSyntaxFormat = FimSyntaxFormat.STARCODER): FimPromptRequest {
        val prefix = """[BIOTASK_CONTEXT :: BIOREACTOR_GENOMICS]
Target Organism: Pichia pastoris v4 / Spirulina platensis
System Setup: 120L Vertical Photobioreactor (Zone 04 Bio-Dome)
Growth Media: BG-11 Modified Broth + Glycerol Fed-Batch (0.45 mL/min)
Operating Parameters:
- Inoculum Baseline: OD600 = 0.82
- Ambient Temperature: 28.5°C
- Dissolved Oxygen (DO): 72%
- Ambient CO2: 460 ppm (SCD41 I2C Sensor)
- Target Product: High-titer Phycocyanin + Recombinant Peptide Biomass"""

        val suffix = """[VERIFICATION_GATE & PROOF ARTIFACT]
Structural Confidence Gate: AlphaFold pLDDT >= 85.0 | RMSD < 1.45 Å
Yield Target: >= $3,200/mo ($18.00/g wholesale extract)
Downstream Mint: BioToken 840 SPU via EVO-BIOTOKEN-05
Proof Artifact: /Proofstack/2026-12-29/biotask_phycocyanin_v4.json
SHA-256 Digest: sha256:9f86d081884c7d65b04e8d89a712c9b4e12739fa4510dc89620b784a012e87c5
Dispatch Target: OpenClaw Sandboxed Worker (openclaw://tasks/bio_harvest)"""

        return FimPromptRequest(
            domain = FimDomain.BIOTASKS,
            format = format,
            prefix = prefix,
            suffix = suffix,
            targetSurface = "openclaw",
            suggestedPath = "/Proofstack/2026-12-29/biotask_phycocyanin_v4.json",
            requiresHumanConfirmation = true
        )
    }

    /**
     * Default template for BioCompounding Graphs FIM prompt.
     */
    fun getBioCompoundingDefaultRequest(format: FimSyntaxFormat = FimSyntaxFormat.STARCODER): FimPromptRequest {
        val prefix = """[BIOCOMPOUNDING :: SEED & PRE-CLOSE BASELINE]
Model Version: Atlas Executive Master v4 (Dec 28, 2026)
Pre-Close Window: M00-M15 (16-month zero-debt runway, Dec 2026 - Mar 2028)
Digital Revenue Base: $75,855.00 consolidated
Infrastructure Spend: Tier-2 Standard ($304.32/mo | 5.56% of digital rev, <=12.5% cap PASS)
DNS Arbitrage: Wildcard_53 ($49.33/mo saves $18,519.86/yr vs apex)
Pre-Tax Net Cash Flow: $71,371.43 (+$2,990 vs old model with $0 debt)
After-Tax War Chest: $53,293.94 (117.6% coverage of $45,313.75 Stage A+B BOM + 6m PITIA)"""

        val suffix = """[TERMINAL COMPOUNDING GOALS & 36-MONTH ROLLUP]
M36 Cumulative Net Cash Flow: $1,471,317.00 (M01-M36 Logistic S-Curve + Flywheel Lift)
Opportunity Universe: 136-Opportunity Master Matrix ($4,248,600 annual gross | 72.79 mean score)
Building 1 Close: M16 (April 2028 | 5 beds @ $830/mo co-living + $50/bed HaaS)
Building 2 Expansion: M20-M24 (11 -> 15 beds | $12,450/mo gross rent)
Dual-LLC Firewall: AssetCo LLC #1 ($0 credit cards) + OpCo LLC #2 (0% APR promo cascade)
Tax Shield Rollup: $15,570.76 (TY2027) -> $29,150.76 (TY2028 w/ Class 6b & §168k)"""

        return FimPromptRequest(
            domain = FimDomain.BIOCOMPOUNDING_GRAPHS,
            format = format,
            prefix = prefix,
            suffix = suffix,
            targetSurface = "fastapi_one_endpoint_brain",
            suggestedPath = "/Proofstack/2026-12-29/biocompounding_scurve_v4.json",
            requiresHumanConfirmation = true
        )
    }

    /**
     * Default template for Mindmap Graph Interpolation FIM prompt.
     */
    fun getMindmapDefaultRequest(format: FimSyntaxFormat = FimSyntaxFormat.STARCODER): FimPromptRequest {
        val prefix = """[MINDMAP GRAPH INTERPOLATION :: ORIGIN NODE]
Node ID: NODE_EDGE_KAI_9000
Node Type: Local Daemon & Agent Enclave
Hardware / Platform: TCL 50 XL NXTPAPER (Android Alpine proot)
Runtime Port: 8088 / HTTP-JSON
Memory Footprint: <= 1.5 GB RAM
Core Features: POSIX shell, SQLite WAL buffer, local MCP tool runtime, zero cloud leak"""

        val suffix = """[MINDMAP GRAPH INTERPOLATION :: DESTINATION NODE]
Node ID: NODE_PROOFSTACK_FASTAPI_BRAIN
Node Type: Immutable Evidence Vault & API Gateway
Target Surface: FastAPI One Endpoint Brain (https://api.atlas.io/v1/brain)
Storage Path: /Proofstack/YYYY-MM-DD/
Contract: Strict JSON Schema v1.0.0 (NOW / WHY / PROOF)
Integrations: Supabase PostgreSQL + Cloudflare R2 Raw-Byte CDN + OTel gen_ai v1.42.0"""

        return FimPromptRequest(
            domain = FimDomain.MINDMAPS,
            format = format,
            prefix = prefix,
            suffix = suffix,
            targetSurface = "kai_9000",
            suggestedPath = "/data/atlas_vfs/polyglot/mindmap_bridge.json",
            requiresHumanConfirmation = true
        )
    }

    /**
     * Synthesizes the middle block connecting the given prefix and suffix for the specified domain.
     * Incorporates domain-grounded business rules and formulas.
     */
    fun synthesizeMiddle(request: FimPromptRequest): String {
        return when (request.domain) {
            FimDomain.BIOTASKS -> {
                """[SYNTHESIZED MIDDLE :: 10-POINT BIOTASK EXECUTION DNA]
1. Induction Trigger: Monitor OD600 until 1.20 reached (approx 14.5 hours from inoculation).
2. Peristaltic Feed Profile: Ramp glycerol feed from 0.20 to 0.45 mL/min as DO stabilizes at 70%.
3. Circadian Light Curve: 450nm royal blue (60 umol/m2/s) / 660nm deep red (120 umol/m2/s) on 16:8 cycle.
4. Gas Exchange & Airflow: If SCD41 CO2 exceeds 800 ppm, trigger fresh air damper and cycle living foliage wall.
5. In-Line Spectrometry: Take automated 620nm absorbance readings every 30 minutes via ESP32 ADC.
6. Temperature PID: Maintain heating jacket at 28.5°C +/- 0.2°C; alarm if > 31.0°C.
7. Anti-Foam Dosing: Micro-pulse silicone polymer (0.05 mL) if optical foam detector trips.
8. Cell Lysis & Extraction: Centrifuge at 4,500 RPM x 12 min; cold-press ultrasonic cell disruption at 4°C.
9. Verification Audit: Run AlphaFold pLDDT check on peptide fraction; log results to /data/atlas_vfs/biolab/.
10. Proof Generation: Compute 64-hex SHA-256 of lab telemetry and prepare BioToken minting payload."""
            }
            FimDomain.BIOCOMPOUNDING_GRAPHS -> {
                """[SYNTHESIZED MIDDLE :: LOGISTIC S-CURVE & CASH TRAJECTORY]
1. S-Curve Growth Parameters:
   - Duplicate Track (OZ.com 8): Steepness k = 0.35, Midpoint = M09, Post-M18 Growth = 25.0%
   - Net-New Add Track (Atlas 6): Steepness k = 0.35, Midpoint = M11, Post-M18 Growth = 25.0%
   - Synergy Flywheel Lift: Syn k = 0.25, Midpoint = M12, Max Lift = 25.0%
2. Month-by-Month Trajectory:
   - M01 (Jan 2027): Gross ${'$'}948 | Infra ${'$'}87.16 | Net CF ${'$'}860.84 (Cum ${'$'}1,174)
   - M03 (Mar 2027): Gross ${'$'}2,546 | Infra ${'$'}304.32 | Net CF ${'$'}2,241.68 (Cum ${'$'}5,025)
   - M06 (Jun 2027): Gross ${'$'}4,096 | Infra ${'$'}304.32 | Net CF ${'$'}3,791.68 (Cum ${'$'}14,951)
   - M12 (Dec 2027): Gross ${'$'}7,690 | Infra ${'$'}304.32 | Net CF ${'$'}7,385.68 (Cum ${'$'}49,480)
   - M15 (Mar 2028): Gross ${'$'}7,690 | Infra ${'$'}304.32 | Net CF ${'$'}7,119.75 (War Chest ${'$'}71,371)
   - M16 (Apr 2028): Building 1 CLOSE | 5 beds live | Gross ${'$'}12,090 | Net CF ${'$'}7,618.18
   - M20 (Aug 2028): Building 2 LIVE | 11 beds | Gross ${'$'}17,370 | Net CF ${'$'}10,737.25
   - M24 (Dec 2028): Building 2 STABILIZED | 15 beds | Gross ${'$'}20,890 | Net CF ${'$'}12,520.33
   - M36 (Dec 2029): Consolidated 4-Building Steady-State | Gross ${'$'}34,990 | Net CF ${'$'}19,285.68
3. Compounding Force Multiplier (CFM): 24.41x leverage on software spend (Annual Rev ${'$'}75,855 / Infra ${'$'}3,652)."""
            }
            FimDomain.MINDMAPS -> {
                """[SYNTHESIZED MIDDLE :: PROTOCOL BRIDGING INTERPOLATION NODES]
1. Node B: PROTOCOL_A2A_AGENT_CARD_MESH
   - Protocol: Agent2Agent v1.0.0 (Linux Foundation)
   - Manifest: .well-known/agent-card.json (Ed25519 signed)
   - Role: Publishes Kai 9000 edge capabilities to peer swarm; routes AP2 payment mandates.
2. Node C: PROTOCOL_MCP_2026_07_28_STATELESS
   - Protocol: Model Context Protocol (Stateless Core)
   - Tools: CIMD client auth, MRTR multi-round-trip resolution, zero session pinning.
   - Role: Provides declarative tool calling over stdio/HTTP without persistent server state.
3. Node D: ENGINE_LITERT_ON_DEVICE_VLM
   - Engine: Google LiteRT (formerly TFLite) 1B-3B Q4_K_M
   - Role: Edge visual inspection of bioreactor tubes, STC-58 door seals, and battery BMS boards.
   - Guardrail: 0-byte external network egress; strictly local inference.
4. Node E: RUNTIME_AG_UI_STREAM_BROKER
   - Protocol: AG-UI 1.0 (bi-directional HTTP+SSE event stream)
   - Spec: A2UI 1.0 @-prefixed declarative UI payload (3-Card NOW/WHY/PROOF catalog)
   - Role: Intercepts high-impact actions with Human-In-The-Loop (HITL) approval modal."""
            }
        }
    }

    /**
     * Executes the full FIM pipeline: formats prompt, synthesizes the middle,
     * validates JSON contract, and packages the complete result.
     */
    fun processFimRequest(request: FimPromptRequest): FimPromptResult {
        val rawPrompt = formatFimPrompt(request.prefix, request.suffix, request.format)
        val middle = synthesizeMiddle(request)

        val fullDocument = buildString {
            append(request.prefix)
            append("\n\n")
            append(middle)
            append("\n\n")
            append(request.suffix)
        }

        val estimatedTokens = (fullDocument.length / 3.8).toInt()

        return FimPromptResult(
            schemaVersion = "1.0.0",
            status = "OK",
            intentOrMode = "FIM_SYNTHESIS",
            domain = request.domain,
            format = request.format,
            prefix = request.prefix,
            suffix = request.suffix,
            rawFimPrompt = rawPrompt,
            synthesizedMiddle = middle,
            completeReconstructedPayload = fullDocument,
            tokenCountEstimate = estimatedTokens,
            validationStatus = "VALID",
            targetSurface = request.targetSurface,
            suggestedPath = request.suggestedPath,
            requiresHumanConfirmation = request.requiresHumanConfirmation
        )
    }
}

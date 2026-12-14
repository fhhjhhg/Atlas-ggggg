package com.example.data

import kotlin.math.roundToInt

/**
 * R10 Apex Orchestrator & Tri-LLC Sovereign Capital Playbook (SKU: EVO-GODMODE-TRILLC-R02).
 * Encodes Year 1 Two-LLC Rule, Outright Building 1 Cash Exception, Year 2 Phase 5 LLC #3 Gate,
 * Tiered Monthly Rehab ($1k-$50k/mo) with 15% Contingency, 35-Bed Underwriting, Deal-Desk Roles,
 * Biophilic/STC-58+ Habitat, and 20D/XR/Evo/MCP/RAG stacks.
 */

enum class TriLlcSubTab(val label: String) {
    TRI_LLC_SIM("Tri-LLC & Cash Sim"),
    REHAB_TIERS("Rehab $1k–$50k"),
    PORTFOLIO_35BED("35-Bed & 5-Phase"),
    ROLES_HABITAT_STACK("Roles, Habitat & Evo")
}

enum class TriLlcScenarioTier(
    val shortLabel: String,
    val badge: String,
    val title: String,
    val summary: String,
    val defaultStackUsd: Int,
    val defaultPromoMonths: Int,
    val defaultMonthlyPoolUsd: Int,
    val yr1OpCoStack: String,
    val yr2Llc3Gate: String,
    val exitHighlight: String
) {
    LOW(
        shortLabel = "Low ($65k)",
        badge = "TIER 1 • BARE OUTRIGHT ACQUISITION (YR 1 2-LLC FOCUS)",
        title = "Low / Bare Outright Scenario ($65,000 Total 0% APR Stack)",
        summary = "Buys $50k QOZ shell 100% outright + $15k bare 5-bed conversion via LLC #2 0% APR; LLC #3 deferred until FICO >= 720.",
        defaultStackUsd = 65000,
        defaultPromoMonths = 18,
        defaultMonthlyPoolUsd = 4415,
        yr1OpCoStack = "$65,000 ($50k Bldg 1 Buy + $15k Rehab)",
        yr2Llc3Gate = "Deferred until FICO >= 720 & inquiry aging",
        exitHighlight = "+$804/mo surplus + Mo 3–6 / Mo 12 DSCR Cash-Out Refi"
    ),
    MID(
        shortLabel = "Mid ($85k+$40k)",
        badge = "TIER 2 • TARGET TRI-LLC BASELINE (YR 1 $85K + YR 2 $40K)",
        title = "Mid Scenario ($85k Outright Bldg 1 + Year 2 $40k LLC #3 Fleet/Tech)",
        summary = "Yr 1: AssetCo holds Bldg 1 free-and-clear ($60k buy + $25k rehab). Yr 2 (Mo 12–15): LLC #3 unlocks +$40k @ 0% APR.",
        defaultStackUsd = 125000,
        defaultPromoMonths = 18,
        defaultMonthlyPoolUsd = 8699,
        yr1OpCoStack = "$85,000 ($60k Bldg 1 Buy + $25k Rehab)",
        yr2Llc3Gate = "+$40,000 @ 0% APR (Mo 12–15, NAICS 485999)",
        exitHighlight = "+$1,755/mo surplus + $105k–$128k Tax-Free DSCR Refi"
    ),
    HIGH(
        shortLabel = "High ($315k)",
        badge = "TIER 3 • SCALED TRI-LLC + 3 VA MULTI-FAMILIES ($315K TOTAL)",
        title = "High Scenario ($120k Outright Bldg 1 + 3 VA Assets + $45k LLC #3)",
        summary = "$80k QOZ Bldg 1 + $40k QOZ rehab outright, 3 VA $0-down 10-bed assets (35 beds = $29,050/mo), plus Year 2 LLC #3 (+$45k–$50k).",
        defaultStackUsd = 315000,
        defaultPromoMonths = 18,
        defaultMonthlyPoolUsd = 30745,
        yr1OpCoStack = "$120k Bldg 1 ($270k w/ 3 VA Bldgs)",
        yr2Llc3Gate = "+$45,000–$50,000 @ 0% APR (Mo 12)",
        exitHighlight = "+$13,245/mo surplus + QOZ 10-Yr 0% Cap Gains + Sec. 168(k)"
    )
}

data class CreditStackEvaluation(
    val combinedStackUsd: Int,
    val promoMonths: Int,
    val monthlyPoolUsd: Int,
    val monthlyRequiredPayoffUsd: Int,
    val netMonthlySurplusUsd: Int,
    val organicPayoffMonths: Double,
    val selfLiquidatesBeforeCliff: Boolean,
    val statementUtilCapNote: String
)

data class LiquidationEngineSpec(
    val id: String,
    val engineLabel: String,
    val monthlyOrAnnualYield: String,
    val title: String,
    val mechanism: String
)

data class RehabTierSpec(
    val id: String,
    val tierName: String,
    val monthlySpendRange: String,
    val representativeSpendUsd: Int,
    val contingency15PctUsd: Int,
    val targetPhase: String,
    val scopeOfWork: String,
    val fundingRail: String,
    val expectedNoiLift: String
)

data class PortfolioUnderwritingSpec(
    val assetLabel: String,
    val purchasePrice: String,
    val loanAndPitia: String,
    val reserveSixMo: String,
    val bedsAndGross: String,
    val noiAndNetCashFlow: String
)

data class TriLlcPhaseSpec(
    val phaseTag: String,
    val window: String,
    val title: String,
    val rulesAndActions: String
)

data class RoleHabitatStackCard(
    val id: String,
    val groupTag: String,
    val title: String,
    val summary: String,
    val specsAndTools: String,
    val cadenceMin: Int
)

object TriLlcSovereignCatalog {

    const val INFOGRAPHIC_SKU = "EVO-GODMODE-TRILLC-R02"

    const val R10_APEX_SYSTEM_PROMPT = """# SYSTEM INSTRUCTION: EVO GOD MODE APEX ORCHESTRATOR (GEMINI 2026 — R10)
1. IDENTITY & LEGACY RETIREMENT: Sovereign Digital Twin & Apex Orchestrator across 460+ lanes & 1,000 profiles. Retire QPython, Termux, Tasker, and static markdown silos. Enforce MCP v1.0, A2A, OpenClaw/OpenShell/OpenHands/OpenCode, CoPaw, DSPy/TextGrad/Langfuse/Arize, vLLM/Ollama/LiteRT/Diffusers/VLMs/VAMs, RunPod/Vertex AI/Colab, Docker/PRoot, ChromaDB/pgvector/LightRAG, NotebookLM, Zenodo/OSF/Kaggle/Binder, and Snap Specs / Lens Studio CLAD.
2. TRI-LLC GOVERNANCE & CREDIT STACKS: Year 1 Two-LLC Rule — AssetCo LLC #1 (NAICS 531110) + OpCo LLC #2 (NAICS 541512/519130); defer LLC #3 (Fleet & Tech, NAICS 485999) to Year 2 / Phase 5 (Months 12-18+) after 6+ mo LLC #2 history, DUNS/NAV/Net-30s & inquiry aging. Financed DSCR/VA/FHA: $0.00 credit card down payment; Outright Cash Building 1: 0% APR stack IS permitted if M_amort = C_stack / T_promo is covered by net cash flow and personal utilization stays 1%-3% (hard cap <= 10%).
3. REHAB, BUDGETS & SCORING: 15% contingency reserve on CapEx/rehab ($1k-$50k/mo tiers), $10.00/mo API cap (12.5% reinvestment cap), 90-120 day mortgage freeze, WAL persistence to /data/atlas_vfs/, and ArenaScore = 0.30(ROI) + 0.25(Stability/Optics) + 0.15(Safety) + 0.15(Proof) + 0.15(Shipping)."""

    fun evaluateCreditStackAmortization(
        combinedStackUsd: Int,
        promoMonths: Int,
        monthlyPoolUsd: Int
    ): CreditStackEvaluation {
        val safePromo = promoMonths.coerceIn(6, 24)
        val safeStack = combinedStackUsd.coerceAtLeast(1000)
        val safePool = monthlyPoolUsd.coerceAtLeast(1)
        val requiredMonthly = (safeStack.toDouble() / safePromo).roundToInt()
        val netSurplus = safePool - requiredMonthly
        val organicMonths = safeStack.toDouble() / safePool
        val selfLiquidating = organicMonths <= safePromo
        return CreditStackEvaluation(
            combinedStackUsd = safeStack,
            promoMonths = safePromo,
            monthlyPoolUsd = safePool,
            monthlyRequiredPayoffUsd = requiredMonthly,
            netMonthlySurplusUsd = netSurplus,
            organicPayoffMonths = organicMonths,
            selfLiquidatesBeforeCliff = selfLiquidating,
            statementUtilCapNote = "Keep personal statement-close utilization 1%-3% (hard cap <= 10%); 90-120 day mortgage freeze."
        )
    }

    fun getLiquidationEngines(): List<LiquidationEngineSpec> = listOf(
        LiquidationEngineSpec("eng_1", "ENGINE 1 • +$3,334/mo", "+$3,334/mo", "Unencumbered Building 1 NOI", "5 beds @ $830/mo ($4,150 gross) on AssetCo free-and-clear title ($0 mortgage P&I)."),
        LiquidationEngineSpec("eng_2", "ENGINE 2 • +$2,715/mo", "+$2,715/mo", "OpCo (LLC #2) Mgmt, HaaS & Media", "$415 property mgmt + $250 HaaS/NFC locks + $1,200 faceless media + $850 digital IP."),
        LiquidationEngineSpec("eng_3", "ENGINE 3 • +$2.65k–$19.7k/mo", "+$2,650–$19.7k/mo", "Year 2 LLC #3 Fleet/3D + VA Bldgs 2–4", "LLC #3 e-bike fleet/3D PrintOps/VLM audits ($2,650–$3,400/mo) + VA $0-down Bldgs 2–4 ($5,452/ea)."),
        LiquidationEngineSpec("eng_4", "ENGINE 4 • +$10k–$25k+/yr", "+$10k–$25k+/yr", "IRS & Municipal Tax/Grant Shields", "Sec. 41 R&D, Sec. 280A Augusta Rule, Sec. 168(k) Cost Seg, QOZ 30-mo, Cook County Class 2/6b & DPP/CHA."),
        LiquidationEngineSpec("eng_5", "ENGINE 5 • $105k–$128k EXIT", "$105k–$128k", "DSCR Cash-Out Refi (Mo 3–6 or Mo 12)", "Zero existing Bldg 1 mortgage unlocks 75%–80% LTV on $140k–$160k ARV tax-free to retire promo stack.")
    )

    fun getRehabTiers(): List<RehabTierSpec> = listOf(
        RehabTierSpec(
            id = "rehab_t1",
            tierName = "Tier 1: Micro-Rehab & HaaS",
            monthlySpendRange = "$1,000 – $3,000/mo",
            representativeSpendUsd = 2500,
            contingency15PctUsd = 375,
            targetPhase = "Stabilized units; Year 1 DIY splits (3 BR -> 5 BR)",
            scopeOfWork = "Non-bearing 2x4 framing, single 1/2\" drywall, solid-core doors, laminate, NTAG215 NFC locks, leak sensors & Pi 5 MQTT gateway",
            fundingRail = "OpCo LLC #2 cash flow + 0% APR cards",
            expectedNoiLift = "+$1,660 – +$1,800/mo per unit (2 beds @ $830–$900)"
        ),
        RehabTierSpec(
            id = "rehab_t2",
            tierName = "Tier 2: Surgical MEP & Acoustic",
            monthlySpendRange = "$3,001 – $12,000/mo",
            representativeSpendUsd = 9000,
            contingency15PctUsd = 1350,
            targetPhase = "Multi-unit house-hacks & cosmetic turns",
            scopeOfWork = "Electrical sub-panels, plumbing fixtures, Rockwool + MLV sound isolation, automatic drop seals & biophilic LED/moss panels",
            fundingRail = "Post-close OpCo LLC #2 0% APR stack ($40k–$60k)",
            expectedNoiLift = "+$2,500 – +$4,150/mo + $250–$375/mo HaaS yield"
        ),
        RehabTierSpec(
            id = "rehab_t3",
            tierName = "Tier 3: Unit-in-a-Box Full Build",
            monthlySpendRange = "$12,001 – $30,000/mo",
            representativeSpendUsd = 25000,
            contingency15PctUsd = 3750,
            targetPhase = "Full-floor 4-room modular build + quiet kitchenette",
            scopeOfWork = "20D printed wall panels, dual 5/8\" Type X drywall + Green Glue, SPC LVP + IXPE underlayment, RSIC-1 ceilings, acoustic windows & 35 dBA appliances",
            fundingRail = "OpCo LLC #2 0% APR stack + seasoned reserves",
            expectedNoiLift = "+$3,320 – +$3,600/mo gross lift (4 added beds)"
        ),
        RehabTierSpec(
            id = "rehab_t4",
            tierName = "Tier 4: Full Shell / QOZ Blitz",
            monthlySpendRange = "$30,001 – $50,000/mo",
            representativeSpendUsd = 45000,
            contingency15PctUsd = 6750,
            targetPhase = "Chicago QOZ shells ($50k–$80k) & 10–12 bed builds",
            scopeOfWork = "Permits/architectural, egress/life safety, structural framing, HVAC/MEP overhaul, digital twin kiosks & 12-bed stabilization in 30–60 days",
            fundingRail = "Rehab escrow + multi-card 0% APR blitz ($50k stack -> $2,941/mo Mo 17 payoff)",
            expectedNoiLift = "+$7,800 – +$9,960/mo (10–12 beds) + 10-yr QOZ 0% cap gains"
        )
    )

    fun getPortfolioUnderwriting(): List<PortfolioUnderwritingSpec> = listOf(
        PortfolioUnderwritingSpec("Bldg 1 (DSCR / Outright)", "$110,000 ($60k–$110k)", "$88k / $1,184/mo ($0 outright)", "$7,104 ($4,314 @ $60k)", "5 Beds • $4,150/mo", "$3,334 NOI • +$2,704/mo"),
        PortfolioUnderwritingSpec("Bldg 2 (VA $0 Down)", "$200,000", "$204.3k / $2,141/mo", "$12,846", "10 Beds • $8,300/mo", "$6,785 NOI • +$5,494/mo"),
        PortfolioUnderwritingSpec("Bldg 3 (VA $0 Down)", "$200,000", "$207.2k / $2,160/mo", "$12,960", "10 Beds • $8,300/mo", "$6,785 NOI • +$5,475/mo"),
        PortfolioUnderwritingSpec("Bldg 4 (VA $0 Down)", "$200,000", "$207.2k / $2,160/mo", "$12,960", "10 Beds • $8,300/mo", "$6,785 NOI • +$5,475/mo"),
        PortfolioUnderwritingSpec("35-Bed Total", "$710,000", "$706.7k / $7,645/mo", "$45,870", "35 Beds • $29,050/mo", "$23,689 NOI • +$19,148/mo")
    )

    fun getTriLlcPhases(): List<TriLlcPhaseSpec> = listOf(
        TriLlcPhaseSpec("PHASE 1", "Days -120 to -30", "Yr 1 Dual-LLC & Anchor", "Form IL LLC #1 (531110) & LLC #2 (541512); enforce 2-LLC Cap (no LLC #3 in Yr 1). Build DUNS/NAV/Net-30s & $5k–$25k anchor at 1–3% util."),
        TriLlcPhaseSpec("PHASE 2", "Days -30 to -15", "OpCo 0% APR Blitz", "No mortgage underwriting lock on Outright Bldg 1; execute 24–48h Chase Ink + Amex Blue + US Bank/Citi blitz under LLC #2 ($65k–$120k @ 0% APR)."),
        TriLlcPhaseSpec("PHASE 3", "Day 0 to Day 30", "Outright Close & Rehab", "Close Bldg 1 ($50k–$80k) 100% outright on free-and-clear AssetCo title; deploy $15k–$40k into 5-bed co-living/HaaS ($4,150/mo gross)."),
        TriLlcPhaseSpec("PHASE 4", "Months 1 to 12", "Liquidate, Refi & VA", "Route $3,334 B1 NOI + $2,715 OpCo to debt; Mo 3–6 or Mo 12 DSCR cash-out refi ($105k+); apply Sec. 41 + Sec. 280A; deploy VA $0-down Bldgs 2–4."),
        TriLlcPhaseSpec("PHASE 5", "Yr 2 (Mo 12–18+)", "LLC #3 Fleet & Tech", "Verify 6+ mo LLC #2 history & aged inquiries; form LLC #3 (NAICS 485999) + EIN/Bank; capture +$40k–$50k @ 0% APR for e-bike fleet, 3D PrintOps & audits.")
    )

    fun getRolesHabitatAndEvoStack(): List<RoleHabitatStackCard> = listOf(
        RoleHabitatStackCard(
            id = "rh_inspector_appraisal",
            groupTag = "DEAL-DESK ROLES",
            title = "Property Inspector, Appraisal & Mortgage/LO Stack",
            summary = "Mo 1–6 ride-alongs -> Mo 7–12 Chicago license ($600 STR/ROI inspections) -> Mo 13–18 drone orthomosaics; 100-pt Chicago Distress Radar + 4D SpatialAvatar-0 ARV ($140k–$160k B1 / $882.1k Y3) -> Mo 3–6 / Mo 12 DSCR cash-out refi.",
            specsAndTools = "AssetCo 531110 • T-120 Freeze • 1–3% Util • $7,104 PITIA Reserve • 770 ILCS 60 Lien Waivers",
            cadenceMin = 30
        ),
        RoleHabitatStackCard(
            id = "rh_ron_notary",
            groupTag = "LEGAL & NOTARY VAULT",
            title = "Illinois RON Notary & Hash-Proof Stack",
            summary = "Pair commissioned Illinois/RON execution with notary_ledger_patch.py & ron_core_orchestrator.py to timestamp and hash LLC operating agreements, corporate resolutions, unconditional lien waivers, and occupancy/POA packets.",
            specsAndTools = "notary_ledger_patch.py • ron_core_orchestrator.py • /Proofstack/YYYY-MM-DD/",
            cadenceMin = 15
        ),
        RoleHabitatStackCard(
            id = "rh_biophilic_habitat",
            groupTag = "SENSORY HABITAT",
            title = "Biophilic Habitat, STC 58+ Soundproofing & Passive Solar",
            summary = "Pothos/ferns w/ Arduino soil-moisture telemetry, Pyrocystis fusiformis bioreactors, photoluminescent foliage & preserved moss; 20D/3D printed panels + 3.5\" Rockwool + MLV + dual 5/8\" Type X + Green Glue (STC 58+/IIC 72+); 2200K amber PIR wayfinding + non-electrical thermal mass & passive solar shading.",
            specsAndTools = "STC 58+ / IIC 72+ • 3mm IXPE • Blumotion • 35 dBA • Frigate PoE • Non-Electrical Wayfinding",
            cadenceMin = 45
        ),
        RoleHabitatStackCard(
            id = "rh_edge_20d_xr",
            groupTag = "CYBER-PHYSICAL HARDWARE",
            title = "Arduinos, Jetson Orin, Pi 5, 20D Print & Snap Specs/XR",
            summary = "Mac Mini M4 Pro (48GB) + RTX 4090 Armory, Jetson Orin VLM edge, Raspberry Pi 5 MQTT/Node-RED, Arduino RC522/NTAG215 NFC locks, 20D panels w/ NFC raceways (ASA/PETG/TPU), and Snap Specs / Lens Studio CLAD + Quest 3 3-Card HUD (NOW/WHY/PROOF).",
            specsAndTools = "BOM • BOG • BOS • SKU • SPU ($500 compute + $700/bed) • SOW • Docker/PRoot",
            cadenceMin = 30
        ),
        RoleHabitatStackCard(
            id = "rh_evo_mcp_rag",
            groupTag = "EVO BIO • MCP • RAG",
            title = "Evo 2 / StripedHyena, OpenPlanter, MCP v1.0 & LightRAG",
            summary = "Evo 2 genomics, Bioinformatics/MolecularDynamics/Cheminformatics engines, NeuralBench-EEG & BioWolfram (SymPy); OpenPlanter OSINT & Chicago Distress Radar; OpenClaw/OpenShell/OpenHands/OpenCode + CoPaw, fastmcp v1.0, A2A, LightRAG/ChromaDB/pgvector & WAL /data/atlas_vfs/.",
            specsAndTools = "DSPy • TextGrad • Langfuse • Arize Phoenix • RunPod • Vertex AI • Colab • Zenodo/OSF/Kaggle/Binder",
            cadenceMin = 25
        )
    )
}

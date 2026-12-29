package com.example.data

/**
 * Atlas Godmode Dec 28, 2026 Master v3 Mathematical & Financial Models.
 * Reconciles:
 * 1. M00–M12 Revenue, OpEx ($8,505), Net CF ($68,381), Dual-LLC Tax Shields ($29,151)
 * 2. OZ 2.0 Compounding Engine (14 Multipliers: OZ-01 to OZ-14, $477,840 steady-state)
 * 3. 36-Month Logistic S-Curve Compounding Ramp ($1,471,317 Cumulative)
 * 4. 122-Opportunity Matrix ($3,692,040 total annual)
 * 5. BioROI, BioTasks, BioAPI, BioTokenomics, and BioVLM/BioVAM Multimodal Edge Inference
 */

data class AtlasExecutiveSummary(
    val externalRevenue13Mo: Double = 129345.0,
    val infraOpEx13Mo: Double = 8504.83,
    val netCashFlowPreTax13Mo: Double = 68380.96,
    val taxShieldBase: Double = 29150.76,
    val repsHoursTY2027: Int = 780,
    val repsSharePercent: Double = 52.2,
    val devQreHoursTY2027: Int = 444,
    val devQreWageBasis: Double = 33300.0,
    val sec41RdCreditBase: Double = 6354.76,
    val activeScenario: String = "Base_Synergized",
    val routingStrategy: String = "Wildcard_53",
    val domainCount: Int = 1711,
    val uniqueHubs: Int = 53,
    val dnsArbitrageSavingsAnnual: Double = 18519.86,
    val compoundingForceMultiplier: Double = 41.62,
    val oz14SteadyStateAnnual: Double = 477840.0,
    val matrix122TotalAnnual: Double = 3692040.0,
    val oz2Year1Modeled: Double = 209055.0,
    val oz2Cum36MoSynTax: Double = 1471317.0,
    val oz2PvSavings1M: Double = 77937.30
)

data class AtlasExecutiveSummaryV4(
    val buildingClosePlan: String = "M16_Apr2028",
    val preCloseBuildWindowMonths: Int = 16,
    val preCloseExtRev: Double = 75855.0,
    val preCloseInfraOpEx: Double = 4217.64,
    val preCloseOpExPercentOfRev: Double = 5.56,
    val preClosePreTaxNetCf: Double = 71371.43,
    val afterTaxWarChestM01M15: Double = 53293.94,
    val stageAbBomPlusPitia: Double = 45313.75,
    val consolidated25MoExtRev: Double = 221625.0,
    val consolidated25MoPreTaxNetCf: Double = 162209.0,
    val ty2027TaxShieldBase: Double = 15570.76,
    val ty2028TaxShieldBase: Double = 29150.76,
    val ty2028RepsWeeklyTargetHours: Double = 19.23,
    val matrix136MeanScore: Double = 72.79,
    val matrix136TotalAnnual: Double = 4248600.0,
    val growthMode: String = "Conservative_Flat_M12",
    val routingStrategy: String = "Wildcard_53",
    val uniqueRoutingTargets: Int = 53,
    val dnsArbitrageSavingsAnnual: Double = 18519.86,
    val preCloseDeskSensorKitOnly: Double = 265.93,
    val preCloseDebtService: Double = 0.0
)

data class StrategicShiftComparisonRow(
    val metric: String,
    val oldM04Model: String,
    val newM16Plan: String,
    val deltaShift: String,
    val flag: String, // GAIN, SAVED, HIGHER, DEFERRED, PASS
    val note: String
)

data class StatutoryAlertItem(
    val alertNumber: Int,
    val title: String,
    val details: String,
    val category: String, // REGULATORY, TAX, HARDWARE, AGENTIC, LEGAL
    val severity: String // CRITICAL, WARNING, INFO
)

data class OzScenarioConfig(
    val id: String,
    val name: String,
    val y1RampPercent: Double,
    val synergyMultiplier: Double,
    val weeklyHoursSaved: Double,
    val y1Gross: Double,
    val netAfterInfra: Double,
    val compoundingForceMultiplier: Double,
    val status: String
)

data class OzMultiplierOpportunity(
    val id: String,
    val action: String, // ADD or DUPLICATE
    val category: String,
    val name: String,
    val benchmarkRef: String,
    val feasibilityScore: Double, // 1-10
    val compoundingScore: Double, // 1-10
    val monthlyRevenue: Double,
    val annualRevenue: Double,
    val weeklyHours: Double,
    val effectiveHourlyRate: Double,
    val synergyWeight: Double,
    val priorityWave: String,
    val complianceGate: String,
    val synergyScore: Double, // 0-100
    val forceMultiplierIndex: Double,
    val ozRank: Int,
    val rankIn122: Int,
    val activeY1Modeled: Double
)

data class OpportunityMatrixItem(
    val id: String,
    val category: String,
    val opportunity: String,
    val feasibility: Double,
    val estMonthlyRev: Double,
    val gross12Mo: Double,
    val compounding: Double,
    val weeklyHrs: Double,
    val effHourlyRate: Double,
    val synergyScore: Double,
    val sourceAction: String, // EXISTING_108, ADD, DUPLICATE
    val liveRank: Int,
    val isTop20: Boolean
)

data class CompoundingRampMonth(
    val monthNumber: Int,
    val yearMonth: String,
    val yearLabel: String,
    val dupRevenue: Double,
    val addRevenue: Double,
    val combined1x: Double,
    val synergyLiftPercent: Double,
    val synergizedRev: Double,
    val baseTaxShield: Double,
    val totalSynPlusShield: Double,
    val cumTotal: Double
)

data class TaxShieldMechanism(
    val mechanism: String,
    val lowAmount: Double,
    val baseAmount: Double,
    val highAmount: Double,
    val entity: String,
    val notes: String
)

data class BioRoiMetrics(
    val biophilicAirQualityScore: Double = 94.5, // 0-100
    val residentRetentionMultiplier: Double = 1.18, // 18% higher lease retention
    val bioreactorYieldMonthlyUsd: Double = 2850.0,
    val energyHvacSavingsMonthlyUsd: Double = 430.0,
    val stc50AcousticQuietScore: Double = 92.0,
    val ambientCo2Ppm: Double = 425.0,
    val ambientTvocIndex: Double = 18.0,
    val bioCompoundingLiftPercent: Double = 24.5
)

data class BioTaskItem(
    val id: String,
    val title: String,
    val category: String, // GENOMICS, SENSORS, BIOREACTOR, ACOUSTICS, WELLNESS
    val description: String,
    val estimatedMinutes: Int,
    val status: String, // PENDING, IN_PROGRESS, COMPLETED
    val impactKpi: String,
    val automatedTool: String
)

data class BioTokenTransaction(
    val id: String,
    val timestamp: String,
    val residentId: String,
    val actionType: String,
    val tokenAmount: Double,
    val fiatEquivalentUsd: Double,
    val verificationProof: String
)

data class BioVlmInferencePrompt(
    val id: String,
    val modelTarget: String, // "BioVLM-7B (LiteRT)", "BioVAM-Spatial-3B", "TinyML-ESP32"
    val visualSource: String, // "Bioreactor Algae Cam #1", "Room 4 Acoustic Ceiling Heatmap", "Hydroponic Root Mesh"
    val query: String,
    val detectedAnomalies: List<String>,
    val confidence: Double,
    val recommendedAction: String,
    val latencyMs: Long
)

object AtlasCockpitRepository {

    val executiveSummary = AtlasExecutiveSummary()
    val executiveSummaryV4 = AtlasExecutiveSummaryV4()

    val strategicShiftComparison = listOf(
        StrategicShiftComparisonRow(
            metric = "Pre-Close Build Window (0 Bldgs)",
            oldM04Model = "4 mos (M00–M03)",
            newM16Plan = "16 mos (M00–M15)",
            deltaShift = "+12 mos (4x runway)",
            flag = "GAIN",
            note = "Zero-debt software/media/credit sprint"
        ),
        StrategicShiftComparisonRow(
            metric = "Core Digital Revenue (Base)",
            oldM04Model = "$52,785.00",
            newM16Plan = "$75,855.00",
            deltaShift = "+$23,070.00",
            flag = "GAIN",
            note = "Flat M12 ($7,690/mo) held M13–M15"
        ),
        StrategicShiftComparisonRow(
            metric = "RE Rent + HaaS + IC Mgmt (Pre-Close)",
            oldM04Model = "$83,619.00",
            newM16Plan = "$0.00",
            deltaShift = "($83,619.00)",
            flag = "DEFERRED",
            note = "All RE/HaaS/IC shifts cleanly to M16 post-close"
        ),
        StrategicShiftComparisonRow(
            metric = "Infra OpEx (Wildcard_53)",
            oldM04Model = "$8,504.83",
            newM16Plan = "$4,217.64",
            deltaShift = "($4,287.19)",
            flag = "SAVED",
            note = "Stays T2; saves $8,320 vs T3 M08–M15"
        ),
        StrategicShiftComparisonRow(
            metric = "OpEx % of Core Digital",
            oldM04Model = "13.20%",
            newM16Plan = "5.56%",
            deltaShift = "-7.64%",
            flag = "PASS",
            note = "PASSES 12.5% cap across all M01–M15"
        ),
        StrategicShiftComparisonRow(
            metric = "Debt + 0% APR + RE OpEx + HW",
            oldM04Model = "$52,459.21",
            newM16Plan = "$265.93",
            deltaShift = "($52,193.28)",
            flag = "SAVED",
            note = "1-unit desk sensor kit only; $0 debt/mortgage"
        ),
        StrategicShiftComparisonRow(
            metric = "Pre-Tax Net Cash Flow",
            oldM04Model = "$68,380.96",
            newM16Plan = "$71,371.43",
            deltaShift = "+$2,990.47",
            flag = "HIGHER",
            note = "More net cash with ZERO leverage"
        ),
        StrategicShiftComparisonRow(
            metric = "TY2027 Direct Tax Shield (Base)",
            oldM04Model = "$29,150.76",
            newM16Plan = "$15,570.76",
            deltaShift = "($13,580.00)",
            flag = "DEFERRED",
            note = "$13,580 (6b+§168k) defers to TY2028"
        ),
        StrategicShiftComparisonRow(
            metric = "TY2027 REPS Test (§469(c)(7))",
            oldM04Model = "780h / 52.2% (PASS)",
            newM16Plan = "Deferred -> TY2028",
            deltaShift = "39-wk sprint",
            flag = "DEFERRED",
            note = "Apr 1–Dec 31 '28: ~19.23 hrs/wk (750h min)"
        )
    )

    val statutoryAlerts = listOf(
        StatutoryAlertItem(1, "Chicago Phase 3 Codes Mandatory", "Chicago Phase 3 Construction Codes mandatory Dec 1, 2026. STC-50+ acoustic separation and low-voltage conduit compliance active.", "REGULATORY", "CRITICAL"),
        StatutoryAlertItem(2, "Cook County Annual Tax Sale", "Cook County Annual Tax Sale started Dec 15, 2026 (PA 104-0460). Radar active across South Side corridor parcels.", "TAX", "WARNING"),
        StatutoryAlertItem(3, "IRS Notice 2026-66 Limits", "IRS 2027 statutory limits: 401(k) employee deferral $25,500 | §415(c) total defined contribution $75,000 | HSA $4,500 individual / $9,000 family.", "TAX", "INFO"),
        StatutoryAlertItem(4, "OBBBA §168(k) & Notice 2026-40", "OBBBA §168(k) 100% bonus depreciation permanently locked + Notice 2026-40 Opportunity Zones 2.0 57-tract transition.", "TAX", "INFO"),
        StatutoryAlertItem(5, "Cloudflare R2 Price Adjustment", "CF R2 storage increases from $0.015 to $0.0185/GB-mo (Jan 1 '27 new buckets / Mar 15 PAYG); edge DNS arbitrage preserves >$18.5k/yr.", "HARDWARE", "WARNING"),
        StatutoryAlertItem(6, "Agentic Protocol Stack 1.0", "A2A 1.0, AG-UI 1.0, A2UI 1.0, MCP 2026-07-28 specification, Open WebUI v0.14.3 deployed to local edge proot node.", "AGENTIC", "INFO"),
        StatutoryAlertItem(7, "CoPaw 1.0 & Diffusers v0.43", "CoPaw 1.0 / AgentScope 2.0.13, Hugging Face transformers v5.23, diffusers v0.43 WebGPU inference stack operational.", "AGENTIC", "INFO"),
        StatutoryAlertItem(8, "CPA QRE Substantiation Notice", "CPA Warning: Owner sweat equity ≠ §41 QREs; verify W-2 wage reporting or 65% eligible third-party contractor invoices before filing.", "LEGAL", "CRITICAL")
    )

    val ozScenarios = listOf(
        OzScenarioConfig(
            id = "conservative",
            name = "Conservative",
            y1RampPercent = 20.0,
            synergyMultiplier = 1.00,
            weeklyHoursSaved = 7.0,
            y1Gross = 95568.0,
            netAfterInfra = 87717.0,
            compoundingForceMultiplier = 14.30,
            status = "BUILD"
        ),
        OzScenarioConfig(
            id = "base_dupadd",
            name = "Base_DupAdd",
            y1RampPercent = 35.0,
            synergyMultiplier = 1.00,
            weeklyHoursSaved = 7.0,
            y1Gross = 167244.0,
            netAfterInfra = 159393.0,
            compoundingForceMultiplier = 25.03,
            status = "HIGH LEVERAGE"
        ),
        OzScenarioConfig(
            id = "base_synergized",
            name = "Base_Synergized",
            y1RampPercent = 35.0,
            synergyMultiplier = 1.25,
            weeklyHoursSaved = 7.0,
            y1Gross = 209055.0,
            netAfterInfra = 201204.0,
            compoundingForceMultiplier = 31.29,
            status = "ACTIVE • HIGH LEVERAGE"
        ),
        OzScenarioConfig(
            id = "upside_synergized",
            name = "Upside_Synergized",
            y1RampPercent = 55.0,
            synergyMultiplier = 1.45,
            weeklyHoursSaved = 10.0,
            y1Gross = 381077.0,
            netAfterInfra = 373227.0,
            compoundingForceMultiplier = 60.68,
            status = "HIGH LEVERAGE"
        )
    )

    val ozMultipliers = listOf(
        OzMultiplierOpportunity(
            id = "OZ-09",
            action = "ADD",
            category = "SaaS, Data APIs & Underwriting Tools",
            name = "Chicago Address-Level OZ 2.0 + Class 6b + DOB Violation Check API",
            benchmarkRef = "Cook tax/DOB/ADU + 2027-2028 overlap",
            feasibilityScore = 8.7,
            compoundingScore = 9.6,
            monthlyRevenue = 4100.0,
            annualRevenue = 49200.0,
            weeklyHours = 3.0,
            effectiveHourlyRate = 315.38,
            synergyWeight = 1.50,
            priorityWave = "Wave 2 (M03-M06)",
            complianceGate = "§41 R&D QRE eligible dev hrs; disclaimer: not title search",
            synergyScore = 84.3,
            forceMultiplierIndex = 121.4,
            ozRank = 1,
            rankIn122 = 5,
            activeY1Modeled = 21525.0
        ),
        OzMultiplierOpportunity(
            id = "OZ-10",
            action = "ADD",
            category = "Tax-Stack & Compliance Ops",
            name = "QOZ 2.0 + §41 R&D + §168(k) + §1031 Dual-Mode Modeler (CPA Lead-Gen)",
            benchmarkRef = "atlas_m00_m12_breakeven_tax_master_v3",
            feasibilityScore = 8.8,
            compoundingScore = 9.4,
            monthlyRevenue = 3800.0,
            annualRevenue = 45600.0,
            weeklyHours = 2.5,
            effectiveHourlyRate = 350.77,
            synergyWeight = 1.45,
            priorityWave = "Wave 1 (M01-M03)",
            complianceGate = "Flat-fee CPA lead; warn QOZ vs §1031 mutual exclusivity",
            synergyScore = 83.1,
            forceMultiplierIndex = 113.3,
            ozRank = 2,
            rankIn122 = 8,
            activeY1Modeled = 19950.0
        ),
        OzMultiplierOpportunity(
            id = "OZ-01",
            action = "DUPLICATE",
            category = "Marketplace Sponsorships (Flat-Fee)",
            name = "Chicago OZ 2.0 Flat-Fee Sponsor Directory ($999 / $1.8k / $3.6k per 6-mo)",
            benchmarkRef = "OZ.com $5k/$7.5k/$15k (20% local entry)",
            feasibilityScore = 8.6,
            compoundingScore = 9.4,
            monthlyRevenue = 3600.0,
            annualRevenue = 43200.0,
            weeklyHours = 2.5,
            effectiveHourlyRate = 332.31,
            synergyWeight = 1.45,
            priorityWave = "Wave 1 (M01-M03)",
            complianceGate = "Flat fee only; Rule 506(c) only; non-endorsement disclaimer",
            synergyScore = 81.3,
            forceMultiplierIndex = 110.8,
            ozRank = 3,
            rankIn122 = 15,
            activeY1Modeled = 18900.0
        ),
        OzMultiplierOpportunity(
            id = "OZ-14",
            action = "ADD",
            category = "Physical-Asset Synergy (HaaS + §41 + OZ 2.0)",
            name = "Own-Balance-Sheet Chicago OZ 2.0 Co-Living + §41 Lab (10-Yr 0% Gain)",
            benchmarkRef = "Atlas owns operating cash-flow node",
            feasibilityScore = 8.1,
            compoundingScore = 9.7,
            monthlyRevenue = 4150.0,
            annualRevenue = 49800.0,
            weeklyHours = 5.0,
            effectiveHourlyRate = 191.54,
            synergyWeight = 1.50,
            priorityWave = "Wave 3 (M06-M18)",
            complianceGate = "Verify tract on Nov 5 2026 list; verify Notice 2026-40",
            synergyScore = 80.0,
            forceMultiplierIndex = 116.4,
            ozRank = 4,
            rankIn122 = 18,
            activeY1Modeled = 21788.0
        ),
        OzMultiplierOpportunity(
            id = "OZ-11",
            action = "ADD",
            category = "Marketplace Syndication (312-Domain Mesh)",
            name = "24-Hub Wildcard Corridor Microsites (57 Chicago OZ 2.0 Tracts)",
            benchmarkRef = "24 hubs = $268/yr vs $3,485/yr 312 apex",
            feasibilityScore = 9.1,
            compoundingScore = 9.6,
            monthlyRevenue = 2900.0,
            annualRevenue = 34800.0,
            weeklyHours = 2.0,
            effectiveHourlyRate = 334.62,
            synergyWeight = 1.50,
            priorityWave = "Wave 1 (M00-M03)",
            complianceGate = "RFC-2606 templates -> deploy 24 apex hubs; $3,217/yr DNS arbitrage",
            synergyScore = 80.0,
            forceMultiplierIndex = 115.2,
            ozRank = 5,
            rankIn122 = 20,
            activeY1Modeled = 15225.0
        ),
        OzMultiplierOpportunity(
            id = "OZ-02",
            action = "DUPLICATE",
            category = "Community & Mastermind (Recurring)",
            name = "Chicago QOZ + Co-Living Operator Mastermind ($99/mo -> $199/mo, 20-30 seats)",
            benchmarkRef = "OZ Insiders $299/mo -> $499/mo",
            feasibilityScore = 8.8,
            compoundingScore = 9.6,
            monthlyRevenue = 2970.0,
            annualRevenue = 35640.0,
            weeklyHours = 3.0,
            effectiveHourlyRate = 228.46,
            synergyWeight = 1.45,
            priorityWave = "Wave 2 (M03-M06)",
            complianceGate = "Educational only; no investment advice; 60d guarantee",
            synergyScore = 78.0,
            forceMultiplierIndex = 108.6,
            ozRank = 6,
            rankIn122 = 25,
            activeY1Modeled = 15593.0
        ),
        OzMultiplierOpportunity(
            id = "OZ-13",
            action = "ADD",
            category = "Real Estate Financing & Grant Funnel",
            name = "OZ-Matched Lender, DSCR, VA & DPP/CHA Readiness Directory (Flat Sponsor)",
            benchmarkRef = "Bridges AssetCo/owner-occ gap in INC-05/INC-06",
            feasibilityScore = 8.9,
            compoundingScore = 9.2,
            monthlyRevenue = 2750.0,
            annualRevenue = 33000.0,
            weeklyHours = 2.0,
            effectiveHourlyRate = 317.31,
            synergyWeight = 1.40,
            priorityWave = "Wave 2 (M02-M05)",
            complianceGate = "RESPA-safe flat ad fee; flag owner-occ vs LLC title",
            synergyScore = 77.6,
            forceMultiplierIndex = 99.9,
            ozRank = 7,
            rankIn122 = 26,
            activeY1Modeled = 14438.0
        ),
        OzMultiplierOpportunity(
            id = "OZ-12",
            action = "ADD",
            category = "B2B Deal-Room & Spatial Digital Twin",
            name = "3DGS / Matterport + STC-50+ Acoustic + Sensor-Proof Pack ($1.5k–$3k/asset)",
            benchmarkRef = "Physical proof layer vs static PDF pitch decks",
            feasibilityScore = 8.3,
            compoundingScore = 8.8,
            monthlyRevenue = 3500.0,
            annualRevenue = 42000.0,
            weeklyHours = 3.5,
            effectiveHourlyRate = 230.77,
            synergyWeight = 1.35,
            priorityWave = "Wave 2 (M04-M09)",
            complianceGate = "Non-securities production fee; cross-sells EvoProof / HaaS",
            synergyScore = 76.8,
            forceMultiplierIndex = 91.2,
            ozRank = 8,
            rankIn122 = 32,
            activeY1Modeled = 18375.0
        ),
        OzMultiplierOpportunity(
            id = "OZ-04",
            action = "DUPLICATE",
            category = "Events & Pitch Showcases",
            name = "Quarterly Virtual 'Chicago OZ 2.0 Pitch Day' (Flat-Fee Sponsor Slots, 4x/yr)",
            benchmarkRef = "OZ Pitch Day (Mar/Nov free investor registration)",
            feasibilityScore = 8.2,
            compoundingScore = 8.9,
            monthlyRevenue = 3200.0,
            annualRevenue = 38400.0,
            weeklyHours = 2.5,
            effectiveHourlyRate = 295.38,
            synergyWeight = 1.35,
            priorityWave = "Wave 2 (M04-M08)",
            complianceGate = "Flat-fee slot; no % raise fee; 506(c) verified decks",
            synergyScore = 76.6,
            forceMultiplierIndex = 92.0,
            ozRank = 9,
            rankIn122 = 34,
            activeY1Modeled = 16800.0
        ),
        OzMultiplierOpportunity(
            id = "OZ-03",
            action = "DUPLICATE",
            category = "Paid Playbook & Info Products",
            name = "Chicago OZ 2.0 + Multi-Unit House-Hack Playbook ($14 eBook / $20 PB / $99 Kit)",
            benchmarkRef = "OZ Playbook $14 Kindle / $19.95 PB",
            feasibilityScore = 9.2,
            compoundingScore = 9.4,
            monthlyRevenue = 2200.0,
            annualRevenue = 26400.0,
            weeklyHours = 1.5,
            effectiveHourlyRate = 338.46,
            synergyWeight = 1.40,
            priorityWave = "Wave 1 (M00-M02)",
            complianceGate = "Amazon KDP + direct Gumroad; CPA disclaimer required",
            synergyScore = 76.5,
            forceMultiplierIndex = 100.7,
            ozRank = 10,
            rankIn122 = 35,
            activeY1Modeled = 11550.0
        )
    )

    val top136Opportunities = listOf(
        OpportunityMatrixItem("OPP-085", "Banks, Lenders & Financing", "DSCR Lender Referral & Broker Partnership Network", 8.7, 5200.0, 62400.0, 9.0, 3.0, 400.00, 89.1, "EXISTING_108", 1, true),
        OpportunityMatrixItem("OPP-086", "Banks, Lenders & Financing", "0% APR Business Credit Card Optimization Affiliate Stack", 8.9, 4400.0, 52800.0, 9.3, 2.0, 507.69, 87.3, "EXISTING_108", 2, true),
        OpportunityMatrixItem("OPP-088", "Banks, Lenders & Financing", "International Student Loan Refinance/Origination Referrals", 8.8, 4600.0, 55200.0, 9.1, 2.5, 424.62, 86.9, "EXISTING_108", 3, true),
        OpportunityMatrixItem("OPP-063", "APIs, Tokens, SaaS & Mobile", "Decibel/Noise Telemetry Dashboard SaaS for Landlords", 8.6, 4800.0, 57600.0, 9.4, 4.5, 246.15, 85.2, "EXISTING_108", 4, true),
        OpportunityMatrixItem("OZ-09", "SaaS, Data APIs & Underwriting", "Chicago Address-Level OZ 2.0 + Class 6b + DOB Violation Check API", 8.7, 4100.0, 49200.0, 9.6, 3.0, 315.38, 84.3, "ADD", 5, true),
        OpportunityMatrixItem("OPP-087", "Banks, Lenders & Financing", "Student Guarantor Service Affiliate (Leap/TheGuarantors)", 9.1, 3800.0, 45600.0, 9.2, 2.0, 438.46, 84.2, "EXISTING_108", 6, true),
        OpportunityMatrixItem("OPP-107", "Tax-Advantaged Simulations", "Knowledge Monetization: Cohorted Operator Playbook Vault", 9.0, 3900.0, 46800.0, 9.5, 3.0, 300.00, 83.8, "EXISTING_108", 7, true),
        OpportunityMatrixItem("OZ-10", "Tax-Stack & Compliance Ops", "QOZ 2.0 + §41 R&D + §168(k) + §1031 Dual-Mode Modeler", 8.8, 3800.0, 45600.0, 9.4, 2.5, 350.77, 83.1, "ADD", 8, true),
        OpportunityMatrixItem("OPP-106", "Tax-Advantaged Simulations", "Skills-Arbitrage Freelance Agency Pod (VA + AI Automation)", 8.6, 4500.0, 54000.0, 9.1, 4.5, 230.77, 82.8, "EXISTING_108", 9, true),
        OpportunityMatrixItem("OPP-097", "Tax-Advantaged Simulations", "Tax-Advantaged Cost-Segregation & Depreciation Simulator", 8.6, 4100.0, 49200.0, 9.1, 3.0, 315.38, 82.7, "EXISTING_108", 10, true),
        OpportunityMatrixItem("OPP-062", "APIs, Tokens, SaaS & Mobile", "Automated Visa/Arrival Checklist Micro-SaaS ($19/mo)", 8.7, 4200.0, 50400.0, 9.3, 4.0, 242.31, 82.6, "EXISTING_108", 11, true),
        OpportunityMatrixItem("OPP-068", "APIs, Tokens, SaaS & Mobile", "IP Licensing: Co-Living SOPs, CAD & Acoustic Blueprints", 8.8, 3500.0, 42000.0, 9.6, 2.0, 403.85, 82.6, "EXISTING_108", 12, true),
        OpportunityMatrixItem("OPP-096", "Banks, Lenders & Financing", "Business Banking & Treasury Account Affiliate (Mercury/Relay)", 8.7, 3500.0, 42000.0, 9.1, 1.5, 538.46, 81.8, "EXISTING_108", 13, true),
        OpportunityMatrixItem("OPP-091", "Banks, Lenders & Financing", "Private Lender / Hard-Money Intro Fee & Deal Packaging", 8.0, 4800.0, 57600.0, 8.4, 4.0, 276.92, 81.7, "EXISTING_108", 14, true),
        OpportunityMatrixItem("OZ-01", "Marketplace Sponsorships", "Chicago OZ 2.0 Flat-Fee Sponsor Directory ($999–$3.6k)", 8.6, 3600.0, 43200.0, 9.4, 2.5, 332.31, 81.3, "DUPLICATE", 15, true),
        OpportunityMatrixItem("OPP-095", "Banks, Lenders & Financing", "Credit-Builder Secured Card Funnel (Discover/Chime)", 9.0, 3300.0, 39600.0, 9.3, 2.0, 380.77, 81.3, "EXISTING_108", 16, true),
        OpportunityMatrixItem("OPP-061", "APIs, Tokens, SaaS & Mobile", "Cost-of-Living Comparison API (City/Campus JSON Feed)", 8.9, 3400.0, 40800.0, 9.5, 3.0, 261.54, 80.6, "EXISTING_108", 17, true),
        OpportunityMatrixItem("OZ-14", "Physical-Asset Synergy", "Own-Balance-Sheet Chicago OZ 2.0 Co-Living + §41 Lab", 8.1, 4150.0, 49800.0, 9.7, 5.0, 191.54, 80.0, "ADD", 18, true),
        OpportunityMatrixItem("OPP-066", "APIs, Tokens, SaaS & Mobile", "Programmatic SEO Landing-Page Generator SaaS", 8.5, 3900.0, 46800.0, 9.2, 4.0, 225.00, 80.0, "EXISTING_108", 19, true),
        OpportunityMatrixItem("OZ-11", "Marketplace Syndication", "24-Hub Wildcard Corridor Microsites (57 Chicago OZ 2.0)", 9.1, 2900.0, 34800.0, 9.6, 2.0, 334.62, 80.0, "ADD", 20, true),
        OpportunityMatrixItem("OPP-123", "Agentic Protocols & MCP", "Agentic Protocol Gateway (A2A 1.0 / AG-UI / A2UI API Bridge)", 8.9, 4500.0, 54000.0, 9.5, 3.0, 346.15, 85.5, "ADD", 21, true),
        OpportunityMatrixItem("OPP-124", "Agentic Protocols & MCP", "CoPaw 1.0 & AgentScope Edge Multi-Agent Enclave Kit", 8.8, 4200.0, 50400.0, 9.4, 2.5, 387.69, 84.8, "ADD", 22, true),
        OpportunityMatrixItem("OPP-125", "Cloud Infra & DNS Arbitrage", "Cloudflare R2 vs S3 Storage Arbitrage & Egress Minimizer", 9.2, 3600.0, 43200.0, 9.6, 2.0, 415.38, 84.5, "ADD", 23, true),
        OpportunityMatrixItem("OPP-126", "Real Estate & Tax Sale Radar", "Cook County Annual Tax Sale Scraper & Lien Radar (PA 104-0460)", 8.7, 4800.0, 57600.0, 9.0, 3.5, 316.48, 83.9, "ADD", 24, true),
        OpportunityMatrixItem("OPP-127", "Compliance & Construction", "Chicago Phase 3 Construction Code Smart Compliance Linter", 8.9, 3900.0, 46800.0, 9.2, 2.5, 360.00, 83.2, "ADD", 25, true),
        OpportunityMatrixItem("OPP-128", "Tax-Advantaged Simulations", "IRS Notice 2026-66 Solo 401(k) Max-Contribution Tool ($75k limit)", 9.1, 3500.0, 42000.0, 9.5, 2.0, 403.85, 83.0, "ADD", 26, true),
        OpportunityMatrixItem("OPP-129", "Tax-Advantaged Simulations", "OBBBA §168(k) 100% Bonus Depreciation First-Year Cost Seg Pod", 8.8, 4400.0, 52800.0, 9.3, 3.0, 338.46, 82.5, "ADD", 27, true),
        OpportunityMatrixItem("OPP-130", "Edge AI & Multimodal SDKs", "HF Transformers v5.23 + Diffusers v0.43 WebGPU Deployment Hub", 8.6, 3800.0, 45600.0, 9.1, 3.0, 292.31, 81.2, "ADD", 28, true),
        OpportunityMatrixItem("OPP-131", "Edge AI & Multimodal SDKs", "Open WebUI v0.14.3 Private Local LLM Deployment Template ($49 kit)", 9.3, 3100.0, 37200.0, 9.5, 1.5, 476.92, 81.0, "ADD", 29, true),
        OpportunityMatrixItem("OPP-132", "Agentic Protocols & MCP", "MCP 2026-07-28 High-Dimensional Agentic Tool Index & Registry", 9.0, 3400.0, 40800.0, 9.4, 2.0, 392.31, 80.8, "ADD", 30, true),
        OpportunityMatrixItem("OPP-133", "BioROI & Edge Sensing", "BioVLM Multimodal Edge Inspection Swarm License ($199/site)", 8.5, 4100.0, 49200.0, 9.2, 3.5, 270.33, 80.5, "ADD", 31, true),
        OpportunityMatrixItem("OPP-134", "Hardware & Edge Power", "Goal Zero 1,500Wh LiFePO4 Winter/Summer Solar Shed Automator", 8.8, 2800.0, 33600.0, 9.0, 2.0, 323.08, 79.5, "ADD", 32, true),
        OpportunityMatrixItem("OPP-135", "BioROI & Edge Sensing", "Utility-Tokenized Biophilic Wellness Incentive Protocol", 8.4, 3200.0, 38400.0, 8.9, 2.5, 295.38, 78.8, "ADD", 33, true),
        OpportunityMatrixItem("OPP-136", "Corporate Firewall & Legal", "Dual-LLC AssetCo/OpCo Firewall Legal & Tax Bundle ($299 kit)", 9.2, 3300.0, 39600.0, 9.4, 1.5, 507.69, 78.5, "ADD", 34, true)
    )

    val top122Opportunities = top136Opportunities

    val taxShieldMechanisms = listOf(
        TaxShieldMechanism("§41 R&D Credit (Fed 10% + IL 6.5%)", 4585.0, 6355.0, 20625.0, "OpCo LLC #2", "444 dev hrs + cloud GPU + BOM"),
        TaxShieldMechanism("Cook County Class 6b Prop. Tax Cut", 2500.0, 3500.0, 4500.0, "AssetCo LLC #1", "50-60% annual property tax reduction"),
        TaxShieldMechanism("§168(k) Cost Segregation & Bonus Dep.", 1320.0, 10080.0, 28000.0, "AssetCo LLC #1", "25-35% accelerated personal property"),
        TaxShieldMechanism("§280A Augusta Rule (14-Day Board Rental)", 550.0, 924.0, 1344.0, "OpCo LLC #2", "OpCo board meetings at primary residence"),
        TaxShieldMechanism("§1256 Futures 60/40 Blended Tax Spread", 504.0, 1620.0, 7650.0, "OpCo / Personal", "60% LTCG / 40% STCG hedge tax savings"),
        TaxShieldMechanism("Solo 401(k) + HSA Pre-Tax Contributions", 3113.0, 6672.0, 23488.0, "OpCo / Personal", "Maximum deductible deferred compensation"),
        TaxShieldMechanism("MEMO: QOZ 10-Yr 0% Cap Gains PV Savings", 3500.0, 6000.0, 8500.0, "AssetCo LLC #1", "Post-OBBBA rolling 5-yr + 10-yr zero gains"),
        TaxShieldMechanism("MEMO: FHLBank DPP / CHA Forgivable Grant", 6000.0, 8000.0, 10000.0, "AssetCo LLC #1", "Non-stacked single-program down payment aid")
    )

    val sampleCompoundingRamp = listOf(
        CompoundingRampMonth(1, "2027-01", "Y1", 1067.0, 621.0, 1689.0, 1.5, 1714.0, 2429.0, 4143.0, 4143.0),
        CompoundingRampMonth(3, "2027-03", "Y1", 2031.0, 1215.0, 3247.0, 2.4, 3324.0, 2429.0, 5753.0, 14721.0),
        CompoundingRampMonth(6, "2027-06", "Y1", 4827.0, 3139.0, 7965.0, 4.6, 8329.0, 2429.0, 10758.0, 41128.0),
        CompoundingRampMonth(9, "2027-09", "Y1", 9310.0, 7034.0, 16344.0, 8.0, 17655.0, 2429.0, 20085.0, 91101.0),
        CompoundingRampMonth(12, "2027-12", "Y1", 13793.0, 12436.0, 26230.0, 12.5, 29508.0, 2429.0, 31937.0, 175005.0),
        CompoundingRampMonth(18, "2028-06", "Y2", 17855.0, 19516.0, 37371.0, 20.4, 45009.0, 2429.0, 47438.0, 428718.0),
        CompoundingRampMonth(24, "2028-12", "Y2", 20066.0, 22727.0, 42793.0, 23.8, 52984.0, 2429.0, 55413.0, 744070.0),
        CompoundingRampMonth(30, "2029-06", "Y3", 21709.0, 24701.0, 46411.0, 24.7, 57886.0, 2429.0, 60315.0, 1094285.0),
        CompoundingRampMonth(36, "2029-12", "Y3", 23273.0, 26496.0, 49769.0, 24.9, 62180.0, 2429.0, 64610.0, 1471317.0)
    )

    val sampleBioTasks = listOf(
        BioTaskItem(
            id = "BIO-TSK-01",
            title = "Evo 2 Genomics Sequence Screening",
            category = "GENOMICS",
            description = "Run genomic sequence variant parsing across 25,000 bp FASTA buffer for cellular longevity biomarkers.",
            estimatedMinutes = 8,
            status = "PENDING",
            impactKpi = "+3.4% Target BioScore",
            automatedTool = "BioinformaticsEngine.parseSequence"
        ),
        BioTaskItem(
            id = "BIO-TSK-02",
            title = "SCD41 CO2 & TVOC Sensor Calibration",
            category = "SENSORS",
            description = "Calibrate I2C 7Semi sensors across Rooms 1–4 to maintain ambient CO2 below 450 ppm and TVOC under 20.",
            estimatedMinutes = 5,
            status = "COMPLETED",
            impactKpi = "+12% Sleep Efficiency",
            automatedTool = "SensorsMesh.calibrateESP32"
        ),
        BioTaskItem(
            id = "BIO-TSK-03",
            title = "Micro-Algae Bioreactor Nutrient Inject",
            category = "BIOREACTOR",
            description = "Automate peristaltic pump injection of N-P-K mineral mix into photobioreactor tubes to sustain 98% O2 output.",
            estimatedMinutes = 12,
            status = "IN_PROGRESS",
            impactKpi = "+$280/mo Algae Extract Yield",
            automatedTool = "BioreactorController.inject"
        ),
        BioTaskItem(
            id = "BIO-TSK-04",
            title = "STC-50+ Acoustic Partition Attenuation Sweep",
            category = "ACOUSTICS",
            description = "Transmit 125 Hz–4000 Hz pink noise burst to verify 52 dB transmission loss across bedroom party walls.",
            estimatedMinutes = 15,
            status = "PENDING",
            impactKpi = "Zero Tenant Noise Disputes",
            automatedTool = "AudioTelemetry.sweepAcoustics"
        ),
        BioTaskItem(
            id = "BIO-TSK-05",
            title = "BioToken Circadian Wellness Sync",
            category = "WELLNESS",
            description = "Reconcile resident wearable telemetry (Oura/Android Health) to mint 45 BioTokens for 2200K night lighting adherence.",
            estimatedMinutes = 2,
            status = "PENDING",
            impactKpi = "+$50/mo HaaS Surcharge Value",
            automatedTool = "BioTokenLedger.mintReward"
        )
    )

    val sampleBioTokens = listOf(
        BioTokenTransaction("TX-901", "10:14:02 UTC", "res_room_1_dr", "CIRCADIAN_COMPLIANCE", 25.0, 25.00, "SHA256:8f2a..1b4c"),
        BioTokenTransaction("TX-902", "09:42:15 UTC", "res_room_3_ct", "BIOPHILIC_PLANT_CARE", 15.0, 15.00, "SHA256:3c19..9e0d"),
        BioTokenTransaction("TX-903", "08:11:30 UTC", "res_room_4_uw", "QUIET_HOURS_HONORED", 30.0, 30.00, "SHA256:a7d4..44fe"),
        BioTokenTransaction("TX-904", "07:05:12 UTC", "res_room_2_civ", "E_BIKE_TRANSIT_COMMUTE", 20.0, 20.00, "SHA256:6e11..f29a")
    )

    val sampleBioVlmInferences = listOf(
        BioVlmInferencePrompt(
            id = "VLM-01",
            modelTarget = "BioVLM-7B (LiteRT)",
            visualSource = "Bioreactor Algae Tube Cam #1",
            query = "Analyze micro-algae density and check for biofilm wall adherence.",
            detectedAnomalies = listOf("Dense optical absorption (OD680 = 2.4)", "Minor edge clumping on upper manifold"),
            confidence = 0.94,
            recommendedAction = "Trigger ultrasonic cleaning burst for 45s; increase circulation flow by 12%.",
            latencyMs = 142
        ),
        BioVlmInferencePrompt(
            id = "VLM-02",
            modelTarget = "BioVAM-Spatial-3B",
            visualSource = "Room 4 Biophilic Vertical Wall",
            query = "Evaluate foliage transpiration and detect any dry root zones.",
            detectedAnomalies = listOf("Leaves healthy turgor", "No chlorosis detected", "Top-left moss zone moisture 42% (low)"),
            confidence = 0.96,
            recommendedAction = "Pulse micro-mist nozzle #3 for 20 seconds.",
            latencyMs = 98
        ),
        BioVlmInferencePrompt(
            id = "VLM-03",
            modelTarget = "TinyML-ESP32 Edge VAM",
            visualSource = "Goal Zero Battery Storage Bay",
            query = "Thermal camera check on LiFePO4 cells during peak 1,800W inverter load.",
            detectedAnomalies = listOf("Peak cell temp 31.4°C (Safe < 45°C)", "No delta-T hotspots across terminals"),
            confidence = 0.99,
            recommendedAction = "Maintain standard cooling fan speed; solar charge rate steady at 375W.",
            latencyMs = 38
        )
    )
}

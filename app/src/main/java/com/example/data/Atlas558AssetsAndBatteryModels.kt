package com.example.data

import com.example.workflow.WorkflowEnvelope
import com.example.workflow.WorkflowHandoff
import com.example.workflow.WorkflowPayload
import java.time.Instant
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt

data class RankedAssetCategory(
    val rank: Int,
    val name: String,
    val assetCount: Int,
    val avgRoi: Double,
    val avgCompounding: Double,
    val avgFeasibility: Double,
    val avgFmX: Double,
    val priority: Double
)

data class CoreOpenCorePillar(
    val index: Int,
    val layer: String,
    val assetName: String,
    val freeTier: String,
    val paidTier: String,
    val pricing: String
)

data class OpCoBudgetEnvelope(
    val optionId: String,
    val label: String,
    val totalCapUsd: Double,
    val apiCapUsd: Double,
    val burstComputeUsd: Double,
    val day1OpsUsd: Double,
    val batteryReserveUsd: Double = 0.00,
    val notes: String
)

data class ExecutionGateStep(
    val gateId: String,
    val window: String,
    val title: String,
    val summary: String,
    val precondition: String
)

data class BatteryReserveStatus(
    val dailyConsumptionWh: Double,
    val totalPackCapacityWh: Double,
    val rawBufferRatio: Double,
    val winterDeratePct: Double,
    val effectiveCapacityWh: Double,
    val effectiveBufferRatio: Double,
    val isBufferSafe: Boolean
)

/**
 * Deterministic scoring formulas, 558-asset portfolio data, Jan 2027 OpCo budget caps,
 * and Endless Battery Reserve continuity model reconciled from the attached Master Report
 * and Endless Battery Reserve Update (Dec 2026).
 */
object Atlas558AndBatteryRepository {

    const val TOTAL_ASSETS = 558
    const val CORE_CATALOG_COUNT = 58
    const val EXPANSION_ASSETS_COUNT = 500
    const val WEEKLY_OPCO_DEPOSIT_FLOOR_USD = 1150.00
    const val JAN_2027_BATTERY_CAPEX_LOCK_USD = 0.00

    const val ENTITY_TAG_RD = "key_rd_exp_*"
    const val ENTITY_TAG_OPS = "key_prod_ops_*"

    // Unified Scoring Formulas
    fun effectiveForceMultiplier(compounding: Double, feasibility: Double): Double =
        1.0 + (compounding / 5.0) * (feasibility / 8.0)

    fun synergyScore(roi: Double, compounding: Double, feasibility: Double): Double =
        (0.45 * roi) + (0.35 * compounding) + (0.20 * feasibility)

    fun priorityScore(roi: Double, compounding: Double, feasibility: Double): Double {
        val syn = synergyScore(roi, compounding, feasibility)
        return syn * (0.85 + 0.15 * (feasibility / 10.0))
    }

    fun arenaScore(
        roi: Double,
        stability: Double,
        safety: Double,
        proof: Double,
        shipping: Double
    ): Double = (0.30 * roi) + (0.25 * stability) + (0.15 * safety) + (0.15 * proof) + (0.15 * shipping)

    fun arenaGateAction(score: Double): String = when {
        score >= 8.50 -> "SCALE"
        score >= 6.50 -> "TUNE"
        else -> "HALT_AND_SIMPLIFY"
    }

    val rankedCategories: List<RankedAssetCategory> = listOf(
        RankedAssetCategory(1, "E-Bike HUD / Gig / Delivery", 50, 9.59, 9.20, 9.10, 3.09, 9.23),
        RankedAssetCategory(2, "Prompt Forge / FIM / Contexts", 50, 9.39, 9.50, 8.90, 3.11, 9.18),
        RankedAssetCategory(3, "Atlas Godmode / Digital Twin / LLCs", 50, 9.49, 9.70, 8.50, 3.06, 9.16),
        RankedAssetCategory(4, "Skills / Tasks / SOPs / Reviews", 50, 9.19, 9.10, 9.30, 3.12, 9.09),
        RankedAssetCategory(5, "RAG / MCP / Agentic Connectors", 50, 9.29, 9.60, 8.30, 2.99, 8.97),
        RankedAssetCategory(6, "How-Tos / Guides / Glossaries", 50, 8.99, 9.00, 9.20, 3.07, 8.93),
        RankedAssetCategory(7, "Ads / Leads / Growth / Media", 50, 9.09, 9.30, 8.60, 3.00, 8.88),
        RankedAssetCategory(8, "Inference / VLMs / VAMs / Diffusers", 50, 8.89, 9.30, 7.40, 2.72, 8.40),
        RankedAssetCategory(9, "DNA / Bio / Chem / Evo Science", 50, 9.09, 8.80, 7.60, 2.67, 8.38),
        RankedAssetCategory(10, "Hardware / Storage / Camera / Video", 50, 8.59, 8.70, 7.20, 2.57, 8.00)
    )

    val coreOpenCorePillars: List<CoreOpenCorePillar> = listOf(
        CoreOpenCorePillar(1, "Extensions", "VS Code / Cursor / OpenCode", "Local snippet macros", "Team sync & R&D auto-tag", "$19–$49/mo"),
        CoreOpenCorePillar(2, "Add-Ons", "Sheets & Drive Proofstack Add-On", "Manual CSV import", "Form 6765 Sec G workpapers", "$29–$79/mo"),
        CoreOpenCorePillar(3, "Workflows", "n8n / Dify / CrewAI Nodes", "Starter webhooks", "FrugalGPT & WAL 60/85% nodes", "$19–$49"),
        CoreOpenCorePillar(4, "Notebooks", "Colab / Kaggle / Binder Packs", "Locked-seed notebooks", "Managed GPU templates & SLAs", "$0–$99"),
        CoreOpenCorePillar(5, "APIs", "Benchmark & Scoring API", "Rate-limited ArenaScore", "Bulk batch API keys", "$29–$199/mo"),
        CoreOpenCorePillar(6, "APKs", "NFC / EXIF Proof Scanner APK", "Local SHA-256 scanner", "Encrypted relay & alerts", "$4.99–$9.99/mo"),
        CoreOpenCorePillar(7, "Diffusers", "ComfyUI / FLUX / SDXL Graphs", "Open JSON graphs", "Metered cloud SPU bursts", "Pay-as-you-go"),
        CoreOpenCorePillar(8, "IP & Specs", "Promptbook & Bioprompt Library", "Reference schemas", "Commercial SOW/DNA kits", "$99–$299")
    )

    val opCoBudgetEnvelopes: List<OpCoBudgetEnvelope> = listOf(
        OpCoBudgetEnvelope(
            optionId = "OPTION_A",
            label = "Option A (\$500)",
            totalCapUsd = 500.00,
            apiCapUsd = 500.00,
            burstComputeUsd = 0.00,
            day1OpsUsd = 0.00,
            batteryReserveUsd = 0.00,
            notes = "API-inclusive cap • \$0 battery reserve • \$0 Firebase Spark baseline"
        ),
        OpCoBudgetEnvelope(
            optionId = "OPTION_B",
            label = "Option B (\$620)",
            totalCapUsd = 620.00,
            apiCapUsd = 500.00,
            burstComputeUsd = 120.00,
            day1OpsUsd = 0.00,
            batteryReserveUsd = 0.00,
            notes = "Split compute (\$500 API + \$120 ephemeral burst GPU/CPU) • \$0 battery reserve"
        ),
        OpCoBudgetEnvelope(
            optionId = "OPTION_C",
            label = "Option C (\$700)",
            totalCapUsd = 700.00,
            apiCapUsd = 500.00,
            burstComputeUsd = 120.00,
            day1OpsUsd = 80.00,
            batteryReserveUsd = 0.00,
            notes = "Full Day-1 ceiling (+\$80 Day-1 ops) • \$0 battery reserve"
        )
    )

    val executionGates: List<ExecutionGateStep> = listOf(
        ExecutionGateStep(
            gateId = "GATE-1",
            window = "Weeks 2–4, Jan 2027",
            title = "Deploy HUD, Prompt Forge & Spark Baseline",
            summary = "Category 6 (E-Bike HUD / Gig) + Category 2 (Prompt Forge / FIM) + one read-first MCP connector.",
            precondition = "\$0 Firebase Spark baseline & \$0 battery CapEx lock."
        ),
        ExecutionGateStep(
            gateId = "GATE-2",
            window = "Feb 2027",
            title = "Expand Firewall, SOPs & OAuth 2.1 MCP",
            summary = "Category 10 (Entity Firewall), Category 7 (SOPs), Category 3 (OAuth 2.1 MCP connectors).",
            precondition = "Consecutive \$1,150/week OpCo deposits cleared."
        ),
        ExecutionGateStep(
            gateId = "GATE-3",
            window = "Mar 2027+",
            title = "Monetize Media Lead Magnets & Science DOIs",
            summary = "Category 8 (Glossaries/Guides) & Category 9 (Faceless Media) feeding Category 4 (VLMs/Diffusers) & Category 1 (EvoBio/EvoChem DOIs).",
            precondition = "Gate 2 ArenaScore >= 8.50."
        )
    )

    val continuityTiers: List<Triple<String, String, String>> = listOf(
        Triple(
            "Tier 1 • Hardware Cadence",
            "Staggered 80–90% Pack Swaps",
            "Two 500 Wh swappable packs (1,000 Wh total); keep spare topped to 80–90% for longevity while active pack runs shift."
        ),
        Triple(
            "Tier 2 • Phone / HUD Continuity",
            "Pass-Through PD Bank (Thermal-Safe)",
            "Phone 1 (capture) & Phone 2 (3-Card HUD) stay on PD bank; never charge hot cells immediately after rides."
        ),
        Triple(
            "Tier 3 • Tier 0 Compute Fallback",
            "Zero-API Local Continuity",
            "At 75% alert / 100% cap stop, route to llama.cpp / whisper.cpp + static CSV & WAL snapshots so logging never stalls."
        )
    )

    fun evaluateBatteryReserve(
        whPerMile: Double = 18.0,
        milesPerDay: Double = 45.0,
        packCount: Int = 2,
        packWh: Double = 500.0,
        winterDeratePct: Double = 0.0
    ): BatteryReserveStatus {
        val dailyWh = (whPerMile.coerceAtLeast(0.0) * milesPerDay.coerceAtLeast(0.0))
        val totalWh = (packCount.coerceAtLeast(0) * packWh.coerceAtLeast(0.0))
        val rawRatio = if (dailyWh > 0.0) totalWh / dailyWh else 0.0
        val derateFactor = (1.0 - (winterDeratePct.coerceIn(0.0, 60.0) / 100.0))
        val effectiveWh = totalWh * derateFactor
        val effectiveRatio = if (dailyWh > 0.0) effectiveWh / dailyWh else 0.0
        return BatteryReserveStatus(
            dailyConsumptionWh = dailyWh,
            totalPackCapacityWh = totalWh,
            rawBufferRatio = rawRatio,
            winterDeratePct = winterDeratePct.coerceIn(0.0, 60.0),
            effectiveCapacityWh = effectiveWh,
            effectiveBufferRatio = effectiveRatio,
            isBufferSafe = effectiveRatio >= 1.0
        )
    }

    fun buildProofstackBatteryManifestJson(
        selectedOption: OpCoBudgetEnvelope,
        status: BatteryReserveStatus,
        packSwapCount: Int,
        walFlushPct: Double,
        coldDeratingNote: String,
        dateIso: String = LocalDate.now().toString()
    ): String {
        val roundedRaw = ((status.rawBufferRatio * 100.0).roundToInt() / 100.0)
        val roundedEff = ((status.effectiveBufferRatio * 100.0).roundToInt() / 100.0)
        val path = "/Proofstack/$dateIso/manifest.json"
        val envelope = WorkflowEnvelope(
            schemaVersion = "1.0.0",
            status = if (status.isBufferSafe) WorkflowEnvelope.STATUS_NEEDS_CONFIRMATION else WorkflowEnvelope.STATUS_DEGRADED,
            intentOrMode = WorkflowEnvelope.MODE_EXPORT,
            timestampUtc = DateTimeFormatter.ISO_INSTANT.format(Instant.now()),
            payload = WorkflowPayload(
                nowSummary = "Endless Battery Reserve (${selectedOption.label}): ${status.totalPackCapacityWh.toInt()} Wh total vs ${status.dailyConsumptionWh.toInt()} Wh/day (${roundedRaw}x raw / ${roundedEff}x winter-adjusted).",
                whyRationale = "Maintain \$0.00 Jan 2027 battery CapEx lock via staggered 80-90% swaps, thermal-safe PD bank, and Tier 0 local fallback.",
                proofTelemetry = mapOf(
                    "daily_consumption_wh" to status.dailyConsumptionWh,
                    "total_pack_capacity_wh" to status.totalPackCapacityWh,
                    "raw_buffer_ratio" to roundedRaw,
                    "winter_derate_pct" to status.winterDeratePct,
                    "effective_buffer_ratio" to roundedEff,
                    "swap_count" to packSwapCount.coerceAtLeast(0),
                    "wal_buffer_flush_pct" to walFlushPct.coerceIn(0.0, 100.0),
                    "cold_weather_note" to coldDeratingNote.ifBlank { "Chicago winter derating active; thermal-safe delay before charge." }
                ),
                skuLaneTags = listOf(
                    "#endless-battery-reserve",
                    "#battery-capex-lock-0",
                    "#key_rd_exp_opco",
                    "#proofstack",
                    "#tier-0-fallback"
                ),
                targetArtifactPath = path,
                telemetryKpis = mapOf(
                    "opco_option" to selectedOption.optionId,
                    "opco_total_cap_usd" to selectedOption.totalCapUsd,
                    "battery_capex_usd" to JAN_2027_BATTERY_CAPEX_LOCK_USD,
                    "total_assets_catalog" to TOTAL_ASSETS
                ),
                operationalData = mapOf(
                    "hardware_capex_exception_requires_confirmation" to true,
                    "wal_buffer_file" to "wal_buffer.json",
                    "entity_firewall" to "OpCo isolates 100% API/R&D spend from AssetCo"
                )
            ),
            workflowHandoff = WorkflowHandoff(
                targetSurface = WorkflowEnvelope.SURFACE_PROOFSTACK,
                suggestedPathOrEndpoint = path,
                requiresHumanConfirmation = true,
                confirmedByHuman = false
            ),
            error = null
        )
        return envelope.toJsonString(indentSpaces = 2)
    }
}

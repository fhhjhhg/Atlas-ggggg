package com.example

import com.example.data.Atlas558AndBatteryRepository
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(manifest = Config.NONE)
class Atlas558AndBatteryUnitTest {

    @Test
    fun catalogCountsAndOpCoBatteryCapexLockMatchReport() {
        assertEquals(558, Atlas558AndBatteryRepository.TOTAL_ASSETS)
        assertEquals(
            558,
            Atlas558AndBatteryRepository.CORE_CATALOG_COUNT + Atlas558AndBatteryRepository.EXPANSION_ASSETS_COUNT
        )
        assertEquals(10, Atlas558AndBatteryRepository.rankedCategories.size)
        assertEquals(500, Atlas558AndBatteryRepository.rankedCategories.sumOf { it.assetCount })
        assertEquals(8, Atlas558AndBatteryRepository.coreOpenCorePillars.size)
        assertEquals(3, Atlas558AndBatteryRepository.opCoBudgetEnvelopes.size)
        assertEquals(
            listOf(500.0, 620.0, 700.0),
            Atlas558AndBatteryRepository.opCoBudgetEnvelopes.map { it.totalCapUsd }
        )
        assertTrue(Atlas558AndBatteryRepository.opCoBudgetEnvelopes.all { it.batteryReserveUsd == 0.0 })
        assertEquals(1150.0, Atlas558AndBatteryRepository.WEEKLY_OPCO_DEPOSIT_FLOOR_USD, 0.001)
    }

    @Test
    fun unifiedScoringFormulasAndArenaGatesAreAccurate() {
        val fm = Atlas558AndBatteryRepository.effectiveForceMultiplier(compounding = 5.0, feasibility = 8.0)
        assertEquals(2.0, fm, 0.001)

        val syn = Atlas558AndBatteryRepository.synergyScore(roi = 10.0, compounding = 10.0, feasibility = 10.0)
        assertEquals(10.0, syn, 0.001)

        val priority = Atlas558AndBatteryRepository.priorityScore(roi = 10.0, compounding = 10.0, feasibility = 10.0)
        assertEquals(10.0, priority, 0.001)

        val scaleArena = Atlas558AndBatteryRepository.arenaScore(9.0, 9.0, 9.0, 9.0, 9.0)
        assertEquals("SCALE", Atlas558AndBatteryRepository.arenaGateAction(scaleArena))
        assertEquals("TUNE", Atlas558AndBatteryRepository.arenaGateAction(7.50))
        assertEquals("HALT_AND_SIMPLIFY", Atlas558AndBatteryRepository.arenaGateAction(6.49))
    }

    @Test
    fun endlessBatteryDutyCycleAndWinterDeratingMatchSpec() {
        val raw = Atlas558AndBatteryRepository.evaluateBatteryReserve(
            whPerMile = 18.0,
            milesPerDay = 45.0,
            packCount = 2,
            packWh = 500.0,
            winterDeratePct = 0.0
        )
        assertEquals(810.0, raw.dailyConsumptionWh, 0.001)
        assertEquals(1000.0, raw.totalPackCapacityWh, 0.001)
        assertEquals(1.2346, raw.rawBufferRatio, 0.001)
        assertTrue(raw.isBufferSafe)

        val cold = Atlas558AndBatteryRepository.evaluateBatteryReserve(
            whPerMile = 18.0,
            milesPerDay = 45.0,
            packCount = 2,
            packWh = 500.0,
            winterDeratePct = 25.0
        )
        assertEquals(750.0, cold.effectiveCapacityWh, 0.001)
        assertFalse(cold.isBufferSafe)
    }

    @Test
    fun proofstackBatteryManifestUsesStrictJsonWithHumanConfirmationGate() {
        val optB = Atlas558AndBatteryRepository.opCoBudgetEnvelopes.first { it.optionId == "OPTION_B" }
        val status = Atlas558AndBatteryRepository.evaluateBatteryReserve(winterDeratePct = 10.0)
        val rawJson = Atlas558AndBatteryRepository.buildProofstackBatteryManifestJson(
            selectedOption = optB,
            status = status,
            packSwapCount = 2,
            walFlushPct = 95.0,
            coldDeratingNote = "Chicago 10% winter derate",
            dateIso = "2026-12-29"
        )
        val root = JSONObject(rawJson)
        assertEquals("1.0.0", root.getString("schema_version"))
        assertEquals("NEEDS_CONFIRMATION", root.getString("status"))
        val handoff = root.getJSONObject("workflow_handoff")
        assertEquals("/Proofstack/2026-12-29/manifest.json", handoff.getString("suggested_path_or_endpoint"))
        assertTrue(handoff.getBoolean("requires_human_confirmation"))
        val kpis = root.getJSONObject("payload").getJSONObject("telemetry_kpis")
        assertEquals(0.0, kpis.getDouble("battery_capex_usd"), 0.001)
        assertEquals(620.0, kpis.getDouble("opco_total_cap_usd"), 0.001)
    }
}

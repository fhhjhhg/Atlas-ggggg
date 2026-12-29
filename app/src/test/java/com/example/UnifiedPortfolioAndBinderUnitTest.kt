package com.example

import com.example.data.AgentStackLiftMode
import com.example.data.PortfolioEcosystemMode
import com.example.data.UnifiedPortfolioAndBinderRepository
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
class UnifiedPortfolioAndBinderUnitTest {

    @Test
    fun defaultDeduplicatedPortfolioRollupMatchesCsvToExactPenny() {
        val r = UnifiedPortfolioAndBinderRepository.calculatePortfolioRollup(
            ecosystemMode = PortfolioEcosystemMode.DEDUPLICATED,
            agentStackMode = AgentStackLiftMode.PHASE_1,
            strDormHaircutPct = 25.0,
            frictionReservePct = 4.0
        )
        assertEquals(9_753.21, r.assetCoActiveMonthly, 0.001)
        assertEquals(117_038.52, r.assetCoActiveAnnual, 0.001)
        assertEquals(52_342.50, r.opCoActiveMonthly, 0.001)
        assertEquals(628_110.00, r.opCoActiveAnnual, 0.001)
        assertEquals(52_085.71, r.unifiedDedupBaseMonthly, 0.001)
        assertEquals(62_095.71, r.unifiedGrossMonthly, 0.001)
        assertEquals(745_148.52, r.unifiedGrossAnnual, 0.001)
        assertEquals(1_723.30, r.strHaircutMonthly, 0.001)
        assertEquals(2_483.83, r.frictionReserveMonthly, 0.001)
        assertEquals(57_888.58, r.stressAdjustedNetMonthly, 0.001)
        assertEquals(694_662.95, r.stressAdjustedNetAnnual, 0.001)
        assertEquals(2_528.50, r.assetCo2DormUpsideDeltaMonthly, 0.001)
    }

    @Test
    fun additiveFullStackModeScalesCorrectly() {
        val r = UnifiedPortfolioAndBinderRepository.calculatePortfolioRollup(
            ecosystemMode = PortfolioEcosystemMode.ADDITIVE,
            agentStackMode = AgentStackLiftMode.FULL_STACK,
            strDormHaircutPct = 25.0,
            frictionReservePct = 4.0
        )
        assertEquals(71_122.50, r.opCoActiveMonthly, 0.001)
        assertEquals(80_875.71, r.unifiedGrossMonthly, 0.001)
    }

    @Test
    fun dualEngineDiffusionRouterMatchesBlueprintSpec() {
        val hud = UnifiedPortfolioAndBinderRepository.dispatchDiffusion("hud_card", maxLatencyMs = 400, edgeRamAvailableGb = 1.4)
        assertEquals("TIER_1_DISCRETE_BLOCK", hud.tier)
        assertEquals("DiffusionGemma-26B-A4B-it", hud.engine)
        assertEquals(256, hud.canvasTokens)
        assertEquals(32, hud.steps)
        assertTrue(hud.edgeSafe)

        val vision = UnifiedPortfolioAndBinderRepository.dispatchDiffusion("vision_render", maxLatencyMs = 1500, edgeRamAvailableGb = 1.5)
        assertEquals("TIER_2A_CONTINUOUS_VISION", vision.tier)
        assertEquals(8, vision.steps)
        assertFalse(vision.edgeSafe)

        val bio = UnifiedPortfolioAndBinderRepository.dispatchDiffusion("protein_backbone", maxLatencyMs = 1500, edgeRamAvailableGb = 1.5)
        assertEquals("TIER_2B_SE3_BIOMOLECULAR", bio.tier)
        assertFalse(bio.edgeSafe)

        // Latency <= 800 ms overrides to Tier 1 discrete block-diffusion
        val lowLatencyOverride = UnifiedPortfolioAndBinderRepository.dispatchDiffusion("vision_render", maxLatencyMs = 500, edgeRamAvailableGb = 2.5)
        assertEquals("TIER_1_DISCRETE_BLOCK", lowLatencyOverride.tier)
        assertFalse(lowLatencyOverride.edgeSafe)
    }

    @Test
    fun biopromptGenomeStoryboardAndJsonExportAreValid() {
        assertEquals(5, UnifiedPortfolioAndBinderRepository.biopromptGenomeLayers.size)
        assertEquals(6, UnifiedPortfolioAndBinderRepository.storyboardFrames.size)
        assertEquals(4, UnifiedPortfolioAndBinderRepository.dualEngineMatrix.size)

        val r = UnifiedPortfolioAndBinderRepository.calculatePortfolioRollup()
        val raw = UnifiedPortfolioAndBinderRepository.buildRollupWorkflowJson(r)
        val obj = JSONObject(raw)
        assertEquals("1.0.0", obj.getString("schema_version"))
        assertEquals("NEEDS_CONFIRMATION", obj.getString("status"))
        assertTrue(obj.getJSONObject("workflow_handoff").getBoolean("requires_human_confirmation"))
    }
}

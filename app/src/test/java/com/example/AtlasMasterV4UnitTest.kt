package com.example

import com.example.data.AtlasCockpitRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AtlasMasterV4UnitTest {

    @Test
    fun testExecutiveSummaryV4FinancialMetrics() {
        val v4 = AtlasCockpitRepository.executiveSummaryV4

        assertEquals("M16_Apr2028", v4.buildingClosePlan)
        assertEquals(16, v4.preCloseBuildWindowMonths)
        assertEquals(75855.0, v4.preCloseExtRev, 0.01)
        assertEquals(4217.64, v4.preCloseInfraOpEx, 0.01)
        assertEquals(5.56, v4.preCloseOpExPercentOfRev, 0.01)
        assertTrue("Pre-close OpEx must pass 12.5% ceiling", v4.preCloseOpExPercentOfRev < 12.5)

        assertEquals(71371.43, v4.preClosePreTaxNetCf, 0.01)
        assertEquals(53293.94, v4.afterTaxWarChestM01M15, 0.01)
        assertEquals(45313.75, v4.stageAbBomPlusPitia, 0.01)
        assertTrue("War chest must exceed Stage A+B BOM + PITIA requirement", v4.afterTaxWarChestM01M15 > v4.stageAbBomPlusPitia)

        assertEquals(221625.0, v4.consolidated25MoExtRev, 0.01)
        assertEquals(162209.0, v4.consolidated25MoPreTaxNetCf, 0.01)

        assertEquals(15570.76, v4.ty2027TaxShieldBase, 0.01)
        assertEquals(29150.76, v4.ty2028TaxShieldBase, 0.01)
        assertEquals(19.23, v4.ty2028RepsWeeklyTargetHours, 0.01)

        assertEquals(0.0, v4.preCloseDebtService, 0.001)
        assertEquals(265.93, v4.preCloseDeskSensorKitOnly, 0.01)
    }

    @Test
    fun testStrategicShiftComparisonRows() {
        val shiftRows = AtlasCockpitRepository.strategicShiftComparison
        assertEquals(9, shiftRows.size)

        val runwayRow = shiftRows.first { it.metric.contains("Pre-Close Build Window") }
        assertEquals("4 mos (M00–M03)", runwayRow.oldM04Model)
        assertEquals("16 mos (M00–M15)", runwayRow.newM16Plan)
        assertEquals("GAIN", runwayRow.flag)

        val revRow = shiftRows.first { it.metric.contains("Core Digital Revenue") }
        assertEquals("$52,785.00", revRow.oldM04Model)
        assertEquals("$75,855.00", revRow.newM16Plan)
        assertEquals("+$23,070.00", revRow.deltaShift)
        assertEquals("GAIN", revRow.flag)

        val opexRow = shiftRows.first { it.metric.contains("Infra OpEx") }
        assertEquals("SAVED", opexRow.flag)

        val cfRow = shiftRows.first { it.metric.contains("Pre-Tax Net Cash Flow") }
        assertEquals("HIGHER", cfRow.flag)
        assertEquals("+$2,990.47", cfRow.deltaShift)

        val debtRow = shiftRows.first { it.metric.contains("Debt + 0% APR") }
        assertEquals("$265.93", debtRow.newM16Plan)
        assertEquals("SAVED", debtRow.flag)
    }

    @Test
    fun testStatutoryAndAgenticStackAlerts() {
        val alerts = AtlasCockpitRepository.statutoryAlerts
        assertEquals(8, alerts.size)

        assertTrue("Alert #1 must cover Chicago Phase 3 codes", alerts.any { it.alertNumber == 1 && it.title.contains("Chicago Phase 3") })
        assertTrue("Alert #2 must cover Cook County Tax Sale", alerts.any { it.alertNumber == 2 && it.details.contains("PA 104-0460") })
        assertTrue("Alert #3 must cover IRS Notice 2026-66", alerts.any { it.alertNumber == 3 && it.details.contains("25,500") })
        assertTrue("Alert #4 must cover OBBBA §168(k)", alerts.any { it.alertNumber == 4 && it.details.contains("168(k)") })
        assertTrue("Alert #5 must cover Cloudflare R2 price adjustment", alerts.any { it.alertNumber == 5 && it.details.contains("0.0185") })
        assertTrue("Alert #6 must cover Agentic Protocol Stack 1.0", alerts.any { it.alertNumber == 6 && it.details.contains("A2A 1.0") })
        assertTrue("Alert #7 must cover CoPaw & Diffusers", alerts.any { it.alertNumber == 7 && it.details.contains("CoPaw") })
        assertTrue("Alert #8 must cover CPA QRE notice", alerts.any { it.alertNumber == 8 && it.details.contains("sweat equity") })
    }

    @Test
    fun testExpanded136OpportunityMatrix() {
        val matrix = AtlasCockpitRepository.top136Opportunities
        assertTrue("Curated matrix list should contain at least 34 top items", matrix.size >= 34)
        assertEquals(72.79, AtlasCockpitRepository.executiveSummaryV4.matrix136MeanScore, 0.01)
        assertEquals(4248600.0, AtlasCockpitRepository.executiveSummaryV4.matrix136TotalAnnual, 0.01)

        // Verify net-new Agentic and Protocol opportunities are present
        assertNotNull(matrix.find { it.id == "OPP-123" })
        assertEquals("Agentic Protocol Gateway (A2A 1.0 / AG-UI / A2UI API Bridge)", matrix.find { it.id == "OPP-123" }?.opportunity)

        assertNotNull(matrix.find { it.id == "OPP-124" })
        assertEquals("CoPaw 1.0 & AgentScope Edge Multi-Agent Enclave Kit", matrix.find { it.id == "OPP-124" }?.opportunity)

        assertNotNull(matrix.find { it.id == "OPP-125" })
        assertEquals("Cloudflare R2 vs S3 Storage Arbitrage & Egress Minimizer", matrix.find { it.id == "OPP-125" }?.opportunity)

        assertNotNull(matrix.find { it.id == "OPP-126" })
        assertEquals("Cook County Annual Tax Sale Scraper & Lien Radar (PA 104-0460)", matrix.find { it.id == "OPP-126" }?.opportunity)
    }
}

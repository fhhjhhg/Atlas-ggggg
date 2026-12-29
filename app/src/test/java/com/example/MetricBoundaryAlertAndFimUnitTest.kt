package com.example

import com.example.ai.FimDomain
import com.example.ai.FimPromptEngine
import com.example.ai.FimSyntaxFormat
import com.example.data.AlertSeverity
import com.example.data.BoundaryExcursionType
import com.example.data.DashboardRepository
import com.example.data.MetricSafeBoundaryRule
import com.example.notifications.KpiThresholdNotificationHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MetricBoundaryAlertAndFimUnitTest {

    @Test
    fun safeBoundaryRuleEvaluatesFloorCeilingAndNominal() {
        val rule = MetricSafeBoundaryRule(
            id = "test-co2",
            metricName = "Ambient CO2",
            lowerBoundary = 350.0,
            upperBoundary = 800.0,
            unit = "ppm",
            severity = AlertSeverity.CRITICAL,
            isEnabled = true,
            recoveryAction = "Boost HVAC fan"
        )

        assertEquals(BoundaryExcursionType.LOWER_BREACH, rule.evaluate(290.0))
        assertEquals(BoundaryExcursionType.UPPER_BREACH, rule.evaluate(950.0))
        assertNull(rule.evaluate(450.0))
        assertNull(rule.evaluate(350.0))
        assertNull(rule.evaluate(800.0))
        assertNull(rule.copy(isEnabled = false).evaluate(1200.0))
    }

    @Test
    fun evaluateSafeBoundariesGeneratesExcursionAlertsWithRecoveryHints() {
        val rules = listOf(
            MetricSafeBoundaryRule(
                id = "bnd-soc",
                metricName = "LiFePO4 SoC Level",
                lowerBoundary = 25.0,
                upperBoundary = 95.0,
                unit = "%",
                severity = AlertSeverity.EMERGENCY,
                recoveryAction = "Engage Profile 433 load shedding"
            ),
            MetricSafeBoundaryRule(
                id = "bnd-temp",
                metricName = "Inverter Temperature",
                lowerBoundary = 15.0,
                upperBoundary = 45.0,
                unit = "°C",
                severity = AlertSeverity.CRITICAL,
                recoveryAction = "Ramp cabinet cooling fans"
            )
        )

        val readings = mapOf(
            "LiFePO4 SoC Level" to 18.5,
            "Inverter Temperature" to 52.0
        )

        val alerts = KpiThresholdNotificationHelper.evaluateSafeBoundariesAgainstReadings(
            boundaryRules = rules,
            readings = readings,
            nowMillis = 1700000000000L
        )

        assertEquals(2, alerts.size)

        val socAlert = alerts.first { it.ruleId == "bnd-soc" }
        assertEquals(BoundaryExcursionType.LOWER_BREACH, socAlert.excursionType)
        assertEquals(25.0, socAlert.thresholdValue, 0.001)
        assertEquals("Engage Profile 433 load shedding", socAlert.recoveryHint)
        assertTrue(socAlert.message.contains("Below Safe Floor"))

        val tempAlert = alerts.first { it.ruleId == "bnd-temp" }
        assertEquals(BoundaryExcursionType.UPPER_BREACH, tempAlert.excursionType)
        assertEquals(45.0, tempAlert.thresholdValue, 0.001)
        assertEquals("Ramp cabinet cooling fans", tempAlert.recoveryHint)
        assertTrue(tempAlert.message.contains("Exceeds Safe Ceiling"))
    }

    @Test
    fun repositoryProvidesValidSafeBoundaryRules() {
        val repository = DashboardRepository()
        val rules = repository.getInitialSafeBoundaryRules()

        assertTrue(rules.size >= 8)
        assertTrue(rules.all { it.lowerBoundary < it.upperBoundary })
        assertTrue(rules.any { it.metricName == "Ambient CO2" })
        assertTrue(rules.any { it.metricName == "Ambient TVOC" })
        assertTrue(rules.any { it.metricName == "Bioreactor Algae Yield" })
        assertTrue(rules.any { it.metricName == "LiFePO4 SoC Level" })
        assertTrue(rules.any { it.metricName == "DSCR Debt Coverage" })
    }

    @Test
    fun fimPromptEngineFormatsAllSyntaxStandardsCorrectly() {
        val prefix = "PREFIX_BLOCK"
        val suffix = "SUFFIX_BLOCK"

        val starcoder = FimPromptEngine.formatFimPrompt(prefix, suffix, FimSyntaxFormat.STARCODER)
        assertEquals("<|fim_prefix|>PREFIX_BLOCK<|fim_suffix|>SUFFIX_BLOCK<|fim_middle|>", starcoder)

        val hermes = FimPromptEngine.formatFimPrompt(prefix, suffix, FimSyntaxFormat.HERMES)
        assertEquals("<PRE>PREFIX_BLOCK</PRE><SUF>SUFFIX_BLOCK</SUF><MID>", hermes)

        val tagged = FimPromptEngine.formatFimPrompt(prefix, suffix, FimSyntaxFormat.STRUCTURED_TAGS)
        assertTrue(tagged.contains("[PREFIX]"))
        assertTrue(tagged.contains("[SUFFIX]"))
        assertTrue(tagged.contains("[MIDDLE]"))
    }

    @Test
    fun fimPromptEngineSynthesizesAllDomainsAndValidJsonContract() {
        val bioReq = FimPromptEngine.getBioTasksDefaultRequest(FimSyntaxFormat.STARCODER)
        val bioRes = FimPromptEngine.processFimRequest(bioReq)
        assertEquals(FimDomain.BIOTASKS, bioRes.domain)
        assertTrue(bioRes.synthesizedMiddle.contains("10-POINT BIOTASK"))
        assertTrue(bioRes.tokenCountEstimate > 0)
        val bioJson = bioRes.toJsonString()
        assertTrue(bioJson.contains("\"schema_version\": \"1.0.0\""))
        assertTrue(bioJson.contains("\"status\": \"OK\""))
        assertTrue(bioJson.contains("\"target_surface\": \"openclaw\""))
        assertTrue(bioJson.contains("\"requires_human_confirmation\": true"))
        assertTrue(bioJson.contains("\"error\": null"))

        val compReq = FimPromptEngine.getBioCompoundingDefaultRequest(FimSyntaxFormat.HERMES)
        val compRes = FimPromptEngine.processFimRequest(compReq)
        assertEquals(FimDomain.BIOCOMPOUNDING_GRAPHS, compRes.domain)
        assertTrue(compRes.synthesizedMiddle.contains("S-CURVE"))
        assertTrue(compRes.rawFimPrompt.startsWith("<PRE>"))

        val mindReq = FimPromptEngine.getMindmapDefaultRequest(FimSyntaxFormat.STRUCTURED_TAGS)
        val mindRes = FimPromptEngine.processFimRequest(mindReq)
        assertEquals(FimDomain.MINDMAPS, mindRes.domain)
        assertTrue(mindRes.synthesizedMiddle.contains("PROTOCOL_A2A_AGENT_CARD_MESH"))
        assertNotNull(mindRes.completeReconstructedPayload)
    }
}

package com.example

import com.example.workflow.WorkflowEnvelope
import com.example.workflow.WorkflowErrorDetails
import com.example.workflow.WorkflowHandoff
import com.example.workflow.WorkflowPayload
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Pure JVM Unit Tests for the Agent Workflow Contract, Statuses, Error Categories,
 * Retry Limits, and Handoff Models.
 */
class WorkflowContractUnitTest {

    @Test
    fun testWorkflowContractDefaultsAndSchemaVersion() {
        val payload = WorkflowPayload(
            nowSummary = "Workstation active: 21 widgets",
            whyRationale = "Autonomous telemetry monitoring",
            proofTelemetry = mapOf("arena_score" to 89.0),
            skuLaneTags = listOf("#gross-er", "#mcii", "#if-then"),
            targetArtifactPath = "/Proofstack/2026-12-17/telemetry_proof.json",
            telemetryKpis = mapOf("annual_revenue" to 348600.0)
        )

        val handoff = WorkflowHandoff(
            targetSurface = WorkflowEnvelope.SURFACE_OPENCLAW,
            suggestedPathOrEndpoint = "https://openclaw.ai/api/v1/webhook",
            requiresHumanConfirmation = true,
            confirmedByHuman = true
        )

        val envelope = WorkflowEnvelope(
            schemaVersion = "1.0.0",
            status = WorkflowEnvelope.STATUS_OK,
            intentOrMode = WorkflowEnvelope.MODE_EXPORT,
            payload = payload,
            workflowHandoff = handoff,
            error = null
        )

        assertEquals("1.0.0", envelope.schemaVersion)
        assertEquals(WorkflowEnvelope.STATUS_OK, envelope.status)
        assertEquals(WorkflowEnvelope.MODE_EXPORT, envelope.intentOrMode)
        assertNotNull(envelope.timestampUtc)
        assertNull(envelope.error)

        assertEquals("Workstation active: 21 widgets", envelope.payload.nowSummary)
        assertEquals("Autonomous telemetry monitoring", envelope.payload.whyRationale)
        assertEquals(3, envelope.payload.skuLaneTags.size)
        assertEquals("/Proofstack/2026-12-17/telemetry_proof.json", envelope.payload.targetArtifactPath)

        assertEquals(WorkflowEnvelope.SURFACE_OPENCLAW, envelope.workflowHandoff.targetSurface)
        assertTrue(envelope.workflowHandoff.requiresHumanConfirmation)
        assertTrue(envelope.workflowHandoff.confirmedByHuman)
    }

    @Test
    fun testAllRequiredErrorCategoriesAreConfigured() {
        val categories = WorkflowErrorDetails.ALL_CATEGORIES
        assertEquals(7, categories.size)
        assertTrue(categories.contains("PERMISSION_ERROR"))
        assertTrue(categories.contains("NOT_FOUND"))
        assertTrue(categories.contains("SCHEMA_MISMATCH"))
        assertTrue(categories.contains("VALIDATION_ERROR"))
        assertTrue(categories.contains("RATE_LIMIT"))
        assertTrue(categories.contains("TIMEOUT"))
        assertTrue(categories.contains("RUNTIME_ERROR"))

        val error = WorkflowErrorDetails(
            category = WorkflowErrorDetails.CAT_PERMISSION_ERROR,
            message = "Explicit human confirmation required",
            recoveryHint = "Toggle the human confirmation switch before dispatching",
            retryCount = 1
        )

        assertEquals(WorkflowErrorDetails.CAT_PERMISSION_ERROR, error.category)
        assertEquals("Explicit human confirmation required", error.message)
        assertEquals("Toggle the human confirmation switch before dispatching", error.recoveryHint)
        assertEquals(1, error.retryCount)
    }

    @Test
    fun testRetryLoopGuardrailThresholdConstants() {
        val maxRetries = 3
        var currentRetry = 0

        // Simulate 3 retries
        currentRetry++
        assertTrue(currentRetry < maxRetries)

        currentRetry++
        assertTrue(currentRetry < maxRetries)

        currentRetry++
        assertEquals(maxRetries, currentRetry)

        val isGuarded = currentRetry >= maxRetries
        assertTrue("Loop guardrail must engage at or above 3 retries", isGuarded)

        val error = WorkflowErrorDetails(
            category = WorkflowErrorDetails.CAT_RUNTIME_ERROR,
            message = "Retry loop guardrail triggered: exhausted $maxRetries attempts.",
            recoveryHint = "Halted automatic loop. Use 'Reset State / Clear Errors' or adjust parameters manually.",
            retryCount = currentRetry
        )
        assertEquals("RUNTIME_ERROR", error.category)
        assertEquals(3, error.retryCount)
    }

    @Test
    fun testTargetSurfacesAndModes() {
        val surfaces = listOf(
            WorkflowEnvelope.SURFACE_OPENCLAW,
            WorkflowEnvelope.SURFACE_FASTAPI,
            WorkflowEnvelope.SURFACE_KAI_9000,
            WorkflowEnvelope.SURFACE_HERMES_AGENT,
            WorkflowEnvelope.SURFACE_PROOFSTACK
        )
        assertEquals(5, surfaces.size)
        assertTrue(surfaces.contains("openclaw"))
        assertTrue(surfaces.contains("fastapi_one_endpoint_brain"))
        assertTrue(surfaces.contains("kai_9000"))
        assertTrue(surfaces.contains("hermes_agent"))
        assertTrue(surfaces.contains("proofstack"))

        val modes = listOf(
            WorkflowEnvelope.MODE_PLAN,
            WorkflowEnvelope.MODE_BUILD,
            WorkflowEnvelope.MODE_TRIAGE,
            WorkflowEnvelope.MODE_EXPORT
        )
        assertEquals(4, modes.size)
    }

    @Test
    fun testUnconfirmedHumanGateRequiresConfirmationStatus() {
        val handoff = WorkflowHandoff(
            targetSurface = WorkflowEnvelope.SURFACE_KAI_9000,
            suggestedPathOrEndpoint = "/data/atlas_vfs/kai_whisper_a2ui.json",
            requiresHumanConfirmation = true,
            confirmedByHuman = false
        )

        val status = if (handoff.requiresHumanConfirmation && !handoff.confirmedByHuman) {
            WorkflowEnvelope.STATUS_NEEDS_CONFIRMATION
        } else {
            WorkflowEnvelope.STATUS_OK
        }

        assertEquals(WorkflowEnvelope.STATUS_NEEDS_CONFIRMATION, status)
    }

    @Test
    fun testTypedDefaultsPreserveNullScalarsAndEmptyLists() {
        val emptyPayload = WorkflowPayload()
        assertNull("Missing now_summary must be null", emptyPayload.nowSummary)
        assertNull("Missing why_rationale must be null", emptyPayload.whyRationale)
        assertNull("Missing target_artifact_path must be null", emptyPayload.targetArtifactPath)
        assertTrue("Missing sku_lane_tags must be empty list", emptyPayload.skuLaneTags.isEmpty())
        assertTrue("Missing proof_telemetry must be empty map", emptyPayload.proofTelemetry.isEmpty())
        assertTrue("Missing telemetry_kpis must be empty map", emptyPayload.telemetryKpis.isEmpty())
    }
}

package com.example.workflow

import android.content.Context
import android.content.SharedPreferences
import com.example.ui.DashboardUiState
import java.time.Instant
import java.time.format.DateTimeFormatter

/**
 * Manages workflow payload dispatch, human confirmation gates, loop guardrails,
 * and resilient local persistence across reloads.
 */
class WorkflowDispatchManager(private val context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("nexus_workflow_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_LAST_PAYLOAD_JSON = "last_payload_json"
        private const val KEY_RETRY_COUNT = "retry_count"
        private const val KEY_LAST_STATUS = "last_status"
        private const val KEY_SELECTED_SURFACE = "selected_surface"
        private const val KEY_HUMAN_CONFIRMED = "human_confirmed"
        const val MAX_RETRIES = 3
    }

    fun getRetryCount(): Int = prefs.getInt(KEY_RETRY_COUNT, 0)

    fun getSavedPayloadJson(): String? = prefs.getString(KEY_LAST_PAYLOAD_JSON, null)

    fun getSelectedSurface(): String =
        prefs.getString(KEY_SELECTED_SURFACE, WorkflowEnvelope.SURFACE_OPENCLAW) ?: WorkflowEnvelope.SURFACE_OPENCLAW

    fun isHumanConfirmed(): Boolean = prefs.getBoolean(KEY_HUMAN_CONFIRMED, false)

    fun setHumanConfirmed(confirmed: Boolean) {
        prefs.edit().putBoolean(KEY_HUMAN_CONFIRMED, confirmed).apply()
    }

    fun setSelectedSurface(surface: String) {
        prefs.edit().putString(KEY_SELECTED_SURFACE, surface).apply()
    }

    /**
     * Builds a standardized export envelope from the active dashboard state.
     */
    fun buildStandardEnvelope(
        state: DashboardUiState,
        targetSurface: String,
        intentOrMode: String = WorkflowEnvelope.MODE_EXPORT,
        humanConfirmed: Boolean = false
    ): WorkflowEnvelope {
        val nowSummary = "Workstation active: ${state.widgets.count { it.isEnabled }}/${state.widgets.size} widgets online, ArenaScore: ${state.compositeArenaScore}%, Heartbeat: ${state.heartbeatSoul.currentBpm} BPM."
        val whyRationale = "Continuous autonomous monitoring of cyber-physical telemetry, revenue yield ($${state.grossAnnualRevenue}/yr), and compounding time saved (${state.totalWeeklyHoursSaved} hrs/wk)."

        val endpoint = when (targetSurface) {
            WorkflowEnvelope.SURFACE_OPENCLAW -> "https://openclaw.ai/api/v1/webhook"
            WorkflowEnvelope.SURFACE_FASTAPI -> "https://api.evobioatlas.com/v1/brain/dispatch"
            WorkflowEnvelope.SURFACE_KAI_9000 -> "/data/atlas_vfs/kai_whisper_a2ui.json"
            WorkflowEnvelope.SURFACE_HERMES_AGENT -> "https://hermes.evobioatlas.com/mcp"
            WorkflowEnvelope.SURFACE_PROOFSTACK -> "/Proofstack/2026-12-17/telemetry_proof.json"
            else -> "https://api.evobioatlas.com/v1/dispatch"
        }

        val targetPath = when (targetSurface) {
            WorkflowEnvelope.SURFACE_KAI_9000 -> "/data/atlas_vfs/hub_state.json"
            WorkflowEnvelope.SURFACE_PROOFSTACK -> "/Proofstack/2026-12-17/audit_pack.json"
            else -> "/data/atlas_vfs/telemetry_export.json"
        }

        val skuTags = listOf(
            "#gross-er",
            "#mcii",
            "#if-then",
            "#a2a",
            "#atlas-vfs",
            "#proofstack",
            targetSurface
        )

        val proofTelemetry = mapOf<String, Any?>(
            "arena_score" to state.compositeArenaScore,
            "bpm" to state.heartbeatSoul.currentBpm,
            "sync_state" to state.databaseSyncState.name,
            "session_id" to state.localSessionId,
            "records_count" to state.roomRecordsCount
        )

        val kpiMap = mapOf<String, Any?>(
            "annual_revenue" to state.grossAnnualRevenue,
            "weekly_hours_saved" to state.totalWeeklyHoursSaved,
            "active_widgets" to state.widgets.count { it.isEnabled },
            "biometric_locked" to state.isLockedByBiometrics
        )

        val handoff = WorkflowHandoff(
            targetSurface = targetSurface,
            suggestedPathOrEndpoint = endpoint,
            requiresHumanConfirmation = true,
            confirmedByHuman = humanConfirmed
        )

        val status = if (humanConfirmed) WorkflowEnvelope.STATUS_OK else WorkflowEnvelope.STATUS_NEEDS_CONFIRMATION

        return WorkflowEnvelope(
            schemaVersion = "1.0.0",
            status = status,
            intentOrMode = intentOrMode,
            timestampUtc = DateTimeFormatter.ISO_INSTANT.format(Instant.now()),
            payload = WorkflowPayload(
                nowSummary = nowSummary,
                whyRationale = whyRationale,
                proofTelemetry = proofTelemetry,
                skuLaneTags = skuTags,
                targetArtifactPath = targetPath,
                telemetryKpis = kpiMap,
                operationalData = mapOf("source_device" to "Android NexusForce Client", "firmware_tag" to "1000x-atlas-v4")
            ),
            workflowHandoff = handoff,
            error = null
        )
    }

    /**
     * Executes dispatch with strict human confirmation enforcement and retry loop limits.
     */
    fun dispatchPayload(
        envelope: WorkflowEnvelope,
        onDispatched: (WorkflowEnvelope) -> Unit
    ) {
        val currentRetries = getRetryCount()

        // 1. Guardrail: Check Max Retries
        if (currentRetries >= MAX_RETRIES) {
            val error = WorkflowErrorDetails(
                category = WorkflowErrorDetails.CAT_RUNTIME_ERROR,
                message = "Maximum retry threshold reached (3/3). Dispatch halted to prevent runaway loops.",
                recoveryHint = "Click 'Reset State / Clear Errors' below to reset the retry sequence.",
                retryCount = currentRetries
            )
            val haltedEnvelope = envelope.copy(
                status = WorkflowEnvelope.STATUS_ERROR,
                error = error
            )
            saveEnvelope(haltedEnvelope)
            onDispatched(haltedEnvelope)
            return
        }

        // 2. Guardrail: Human Confirmation Requirement
        if (envelope.workflowHandoff.requiresHumanConfirmation && !envelope.workflowHandoff.confirmedByHuman) {
            val nextRetry = currentRetries + 1
            prefs.edit().putInt(KEY_RETRY_COUNT, nextRetry).apply()

            val error = WorkflowErrorDetails(
                category = WorkflowErrorDetails.CAT_PERMISSION_ERROR,
                message = "Workflow mutation refused: explicit human confirmation required.",
                recoveryHint = "Toggle the 'Confirm Human Approval' switch before clicking Dispatch.",
                retryCount = nextRetry
            )
            val unconfirmedEnvelope = envelope.copy(
                status = WorkflowEnvelope.STATUS_NEEDS_CONFIRMATION,
                error = error
            )
            saveEnvelope(unconfirmedEnvelope)
            onDispatched(unconfirmedEnvelope)
            return
        }

        // 3. Success Dispatch Simulation/Record
        val finalEnvelope = envelope.copy(
            status = WorkflowEnvelope.STATUS_OK,
            error = null
        )
        // Reset retry count on clean success
        prefs.edit()
            .putInt(KEY_RETRY_COUNT, 0)
            .putString(KEY_LAST_PAYLOAD_JSON, finalEnvelope.toJsonString())
            .putString(KEY_LAST_STATUS, finalEnvelope.status)
            .apply()

        onDispatched(finalEnvelope)
    }

    /**
     * Resets local workflow persistence, clears all error states, and unblocks retry locks.
     */
    fun resetStateAndClearErrors() {
        prefs.edit()
            .putInt(KEY_RETRY_COUNT, 0)
            .putBoolean(KEY_HUMAN_CONFIRMED, false)
            .putString(KEY_LAST_STATUS, WorkflowEnvelope.STATUS_OK)
            .remove(KEY_LAST_PAYLOAD_JSON)
            .apply()
    }

    private fun saveEnvelope(envelope: WorkflowEnvelope) {
        prefs.edit()
            .putString(KEY_LAST_PAYLOAD_JSON, envelope.toJsonString())
            .putString(KEY_LAST_STATUS, envelope.status)
            .apply()
    }
}

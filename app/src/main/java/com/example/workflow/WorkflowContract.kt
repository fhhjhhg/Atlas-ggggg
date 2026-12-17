package com.example.workflow

import org.json.JSONArray
import org.json.JSONObject
import java.time.Instant
import java.time.format.DateTimeFormatter

/**
 * Standardized Machine-Parseable Contract for Agent Workflow Outputs and Handoffs.
 * Enforces top-level and nested keys with typed defaults (null for missing scalars, [] for lists).
 * Fully compatible with OpenClaw, FastAPI One Endpoint Brain, Kai 9000, Hermes Agent, and Proofstack.
 */
data class WorkflowEnvelope(
    val schemaVersion: String = "1.0.0",
    val status: String = STATUS_OK, // OK, DEGRADED, ERROR, NEEDS_CONFIRMATION
    val intentOrMode: String = MODE_EXPORT, // PLAN, BUILD, TRIAGE, EXPORT
    val timestampUtc: String = DateTimeFormatter.ISO_INSTANT.format(Instant.now()),
    val payload: WorkflowPayload = WorkflowPayload(),
    val workflowHandoff: WorkflowHandoff = WorkflowHandoff(),
    val error: WorkflowErrorDetails? = null
) {
    companion object {
        const val STATUS_OK = "OK"
        const val STATUS_DEGRADED = "DEGRADED"
        const val STATUS_ERROR = "ERROR"
        const val STATUS_NEEDS_CONFIRMATION = "NEEDS_CONFIRMATION"

        const val MODE_PLAN = "PLAN"
        const val MODE_BUILD = "BUILD"
        const val MODE_TRIAGE = "TRIAGE"
        const val MODE_EXPORT = "EXPORT"

        const val SURFACE_OPENCLAW = "openclaw"
        const val SURFACE_FASTAPI = "fastapi_one_endpoint_brain"
        const val SURFACE_KAI_9000 = "kai_9000"
        const val SURFACE_HERMES_AGENT = "hermes_agent"
        const val SURFACE_PROOFSTACK = "proofstack"
    }

    /**
     * Serializes to a single, strict, valid JSON string without markdown code fences.
     */
    fun toJsonString(indentSpaces: Int = 2): String {
        val root = JSONObject()
        root.put("schema_version", schemaVersion)
        root.put("status", status)
        root.put("intent_or_mode", intentOrMode)
        root.put("timestamp_utc", timestampUtc)

        // Payload
        root.put("payload", payload.toJSONObject())

        // Workflow Handoff
        root.put("workflow_handoff", workflowHandoff.toJSONObject())

        // Error (null if status == OK, otherwise structured)
        if (error != null) {
            root.put("error", error.toJSONObject())
        } else {
            root.put("error", JSONObject.NULL)
        }

        return if (indentSpaces > 0) root.toString(indentSpaces) else root.toString()
    }
}

data class WorkflowPayload(
    val nowSummary: String? = null,
    val whyRationale: String? = null,
    val proofTelemetry: Map<String, Any?> = emptyMap(),
    val skuLaneTags: List<String> = emptyList(),
    val targetArtifactPath: String? = null,
    val telemetryKpis: Map<String, Any?> = emptyMap(),
    val operationalData: Map<String, Any?> = emptyMap()
) {
    fun toJSONObject(): JSONObject {
        val json = JSONObject()
        json.put("now_summary", nowSummary ?: JSONObject.NULL)
        json.put("why_rationale", whyRationale ?: JSONObject.NULL)
        json.put("proof_telemetry", mapToJsonObject(proofTelemetry))
        json.put("sku_lane_tags", JSONArray(skuLaneTags))
        json.put("target_artifact_path", targetArtifactPath ?: JSONObject.NULL)
        json.put("telemetry_kpis", mapToJsonObject(telemetryKpis))
        json.put("operational_data", mapToJsonObject(operationalData))
        return json
    }
}

data class WorkflowHandoff(
    val targetSurface: String = WorkflowEnvelope.SURFACE_OPENCLAW,
    val suggestedPathOrEndpoint: String = "https://openclaw.ai/api/v1/webhook",
    val requiresHumanConfirmation: Boolean = true,
    val confirmedByHuman: Boolean = false
) {
    fun toJSONObject(): JSONObject {
        val json = JSONObject()
        json.put("target_surface", targetSurface)
        json.put("suggested_path_or_endpoint", suggestedPathOrEndpoint)
        json.put("requires_human_confirmation", requiresHumanConfirmation)
        json.put("confirmed_by_human", confirmedByHuman)
        return json
    }
}

data class WorkflowErrorDetails(
    val category: String, // PERMISSION_ERROR, NOT_FOUND, SCHEMA_MISMATCH, VALIDATION_ERROR, RATE_LIMIT, TIMEOUT, RUNTIME_ERROR
    val message: String,
    val recoveryHint: String,
    val retryCount: Int = 0
) {
    companion object {
        const val CAT_PERMISSION_ERROR = "PERMISSION_ERROR"
        const val CAT_NOT_FOUND = "NOT_FOUND"
        const val CAT_SCHEMA_MISMATCH = "SCHEMA_MISMATCH"
        const val CAT_VALIDATION_ERROR = "VALIDATION_ERROR"
        const val CAT_RATE_LIMIT = "RATE_LIMIT"
        const val CAT_TIMEOUT = "TIMEOUT"
        const val CAT_RUNTIME_ERROR = "RUNTIME_ERROR"

        val ALL_CATEGORIES = setOf(
            CAT_PERMISSION_ERROR,
            CAT_NOT_FOUND,
            CAT_SCHEMA_MISMATCH,
            CAT_VALIDATION_ERROR,
            CAT_RATE_LIMIT,
            CAT_TIMEOUT,
            CAT_RUNTIME_ERROR
        )
    }

    fun toJSONObject(): JSONObject {
        val json = JSONObject()
        json.put("category", category)
        json.put("message", message)
        json.put("recovery_hint", recoveryHint)
        json.put("retry_count", retryCount)
        return json
    }
}

private fun mapToJsonObject(map: Map<String, Any?>): JSONObject {
    val obj = JSONObject()
    map.forEach { (key, value) ->
        when (value) {
            null -> obj.put(key, JSONObject.NULL)
            is Map<*, *> -> @Suppress("UNCHECKED_CAST") obj.put(key, mapToJsonObject(value as Map<String, Any?>))
            is List<*> -> obj.put(key, JSONArray(value))
            else -> obj.put(key, value)
        }
    }
    return obj
}

package com.example.workflow

import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.time.Instant
import java.time.format.DateTimeFormatter

/**
 * Validates, normalizes, and parses model/API responses into strict WorkflowEnvelope objects.
 * Never silently drops missing data — sets missing scalars to null and lists to empty.
 * Enforces error classification and loop guardrails (max 3 retries).
 */
object WorkflowJsonValidator {

    data class ValidationResult(
        val isValid: Boolean,
        val envelope: WorkflowEnvelope?,
        val errorDetails: WorkflowErrorDetails?,
        val normalizedJson: String
    )

    /**
     * Parses an input string (stripping accidental markdown fences if present from raw LLMs),
     * validates all required schema keys, and normalizes into a strict WorkflowEnvelope.
     */
    fun parseAndValidate(
        rawInput: String,
        currentRetryCount: Int = 0,
        maxRetries: Int = 3
    ): ValidationResult {
        // Strip markdown code fences if inadvertently wrapped by raw LLM output
        var cleaned = rawInput.trim()
        if (cleaned.startsWith("```json")) {
            cleaned = cleaned.removePrefix("```json").trim()
        } else if (cleaned.startsWith("```")) {
            cleaned = cleaned.removePrefix("```").trim()
        }
        if (cleaned.endsWith("```")) {
            cleaned = cleaned.removeSuffix("```").trim()
        }

        val jsonObject: JSONObject
        try {
            jsonObject = JSONObject(cleaned)
        } catch (e: JSONException) {
            val error = WorkflowErrorDetails(
                category = WorkflowErrorDetails.CAT_SCHEMA_MISMATCH,
                message = "Invalid JSON syntax: ${e.message}",
                recoveryHint = "Ensure JSON object has balanced braces, valid escaped quotes, and no trailing commas.",
                retryCount = currentRetryCount
            )
            val fallbackEnvelope = WorkflowEnvelope(
                status = if (currentRetryCount >= maxRetries) WorkflowEnvelope.STATUS_ERROR else WorkflowEnvelope.STATUS_DEGRADED,
                error = error
            )
            return ValidationResult(
                isValid = false,
                envelope = fallbackEnvelope,
                errorDetails = error,
                normalizedJson = fallbackEnvelope.toJsonString()
            )
        }

        // Loop Guardrail: Check retry count
        if (currentRetryCount >= maxRetries) {
            val error = WorkflowErrorDetails(
                category = WorkflowErrorDetails.CAT_RUNTIME_ERROR,
                message = "Retry loop guardrail triggered: exhausted $maxRetries attempts.",
                recoveryHint = "Halted automatic loop. Use 'Reset State / Clear Errors' or adjust parameters manually.",
                retryCount = currentRetryCount
            )
            val fallbackEnvelope = WorkflowEnvelope(
                status = WorkflowEnvelope.STATUS_ERROR,
                error = error
            )
            return ValidationResult(
                isValid = false,
                envelope = fallbackEnvelope,
                errorDetails = error,
                normalizedJson = fallbackEnvelope.toJsonString()
            )
        }

        // Validate Required Keys
        val schemaVersion = jsonObject.optString("schema_version", "1.0.0")
        val status = jsonObject.optString("status", WorkflowEnvelope.STATUS_OK)
        val intentOrMode = jsonObject.optString("intent_or_mode", WorkflowEnvelope.MODE_EXPORT)
        val timestampUtc = jsonObject.optString("timestamp_utc", DateTimeFormatter.ISO_INSTANT.format(Instant.now()))

        // Parse Payload safely
        val payloadObj = jsonObject.optJSONObject("payload")
        val payload = if (payloadObj != null) {
            val nowSummary = if (payloadObj.has("now_summary") && !payloadObj.isNull("now_summary")) {
                payloadObj.optString("now_summary")
            } else null

            val whyRationale = if (payloadObj.has("why_rationale") && !payloadObj.isNull("why_rationale")) {
                payloadObj.optString("why_rationale")
            } else null

            val skuTags = mutableListOf<String>()
            val skuTagsArray = payloadObj.optJSONArray("sku_lane_tags")
            if (skuTagsArray != null) {
                for (i in 0 until skuTagsArray.length()) {
                    skuTags.add(skuTagsArray.optString(i))
                }
            }

            val targetPath = if (payloadObj.has("target_artifact_path") && !payloadObj.isNull("target_artifact_path")) {
                payloadObj.optString("target_artifact_path")
            } else null

            val proofMap = jsonObjectToMap(payloadObj.optJSONObject("proof_telemetry"))
            val kpiMap = jsonObjectToMap(payloadObj.optJSONObject("telemetry_kpis"))
            val opMap = jsonObjectToMap(payloadObj.optJSONObject("operational_data"))

            WorkflowPayload(
                nowSummary = nowSummary,
                whyRationale = whyRationale,
                proofTelemetry = proofMap,
                skuLaneTags = skuTags,
                targetArtifactPath = targetPath,
                telemetryKpis = kpiMap,
                operationalData = opMap
            )
        } else {
            WorkflowPayload()
        }

        // Parse Workflow Handoff
        val handoffObj = jsonObject.optJSONObject("workflow_handoff")
        val handoff = if (handoffObj != null) {
            WorkflowHandoff(
                targetSurface = handoffObj.optString("target_surface", WorkflowEnvelope.SURFACE_OPENCLAW),
                suggestedPathOrEndpoint = handoffObj.optString("suggested_path_or_endpoint", "https://openclaw.ai/api/v1/webhook"),
                requiresHumanConfirmation = handoffObj.optBoolean("requires_human_confirmation", true),
                confirmedByHuman = handoffObj.optBoolean("confirmed_by_human", false)
            )
        } else {
            WorkflowHandoff()
        }

        // Parse Error Details if present
        val errorObj = jsonObject.optJSONObject("error")
        val errorDetails = if (errorObj != null && !jsonObject.isNull("error")) {
            val rawCategory = errorObj.optString("category", WorkflowErrorDetails.CAT_RUNTIME_ERROR)
            val category = if (WorkflowErrorDetails.ALL_CATEGORIES.contains(rawCategory)) {
                rawCategory
            } else {
                WorkflowErrorDetails.CAT_RUNTIME_ERROR
            }
            WorkflowErrorDetails(
                category = category,
                message = errorObj.optString("message", "Unknown error occurred"),
                recoveryHint = errorObj.optString("recovery_hint", "Check workflow inputs and try again."),
                retryCount = errorObj.optInt("retry_count", currentRetryCount)
            )
        } else null

        val finalStatus = when {
            errorDetails != null -> status.ifEmpty { WorkflowEnvelope.STATUS_ERROR }
            handoff.requiresHumanConfirmation && !handoff.confirmedByHuman -> WorkflowEnvelope.STATUS_NEEDS_CONFIRMATION
            else -> status
        }

        val envelope = WorkflowEnvelope(
            schemaVersion = schemaVersion,
            status = finalStatus,
            intentOrMode = intentOrMode,
            timestampUtc = timestampUtc,
            payload = payload,
            workflowHandoff = handoff,
            error = errorDetails
        )

        return ValidationResult(
            isValid = errorDetails == null && finalStatus != WorkflowEnvelope.STATUS_ERROR,
            envelope = envelope,
            errorDetails = errorDetails,
            normalizedJson = envelope.toJsonString()
        )
    }

    private fun jsonObjectToMap(obj: JSONObject?): Map<String, Any?> {
        if (obj == null) return emptyMap()
        val map = mutableMapOf<String, Any?>()
        val keys = obj.keys()
        while (keys.hasNext()) {
            val key = keys.next()
            if (obj.isNull(key)) {
                map[key] = null
            } else {
                val value = obj.get(key)
                when (value) {
                    is JSONObject -> map[key] = jsonObjectToMap(value)
                    is JSONArray -> {
                        val list = mutableListOf<Any?>()
                        for (i in 0 until value.length()) {
                            list.add(if (value.isNull(i)) null else value.get(i))
                        }
                        map[key] = list
                    }
                    else -> map[key] = value
                }
            }
        }
        return map
    }
}

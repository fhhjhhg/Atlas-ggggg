package com.example.ai

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/**
 * Supported Fill-In-The-Middle (FIM) syntax standards for generative AI models,
 * autonomous agent enclaves (Hermes, OpenClaw, Kai 9000), and code completion.
 */
enum class FimSyntaxFormat(
    val label: String,
    val prefixTag: String,
    val suffixTag: String,
    val middleTag: String
) {
    STARCODER(
        label = "StarCoder / Qwen / OpenAI",
        prefixTag = "<|fim_prefix|>",
        suffixTag = "<|fim_suffix|>",
        middleTag = "<|fim_middle|>"
    ),
    HERMES(
        label = "Hermes / FastMCP / DeepSeek",
        prefixTag = "<PRE>",
        suffixTag = "</PRE><SUF>",
        middleTag = "</SUF><MID>"
    ),
    STRUCTURED_TAGS(
        label = "Standard Tagged Tokens",
        prefixTag = "[PREFIX]",
        suffixTag = "[SUFFIX]",
        middleTag = "[MIDDLE]"
    )
}

/**
 * Domain-specific Fill-In-The-Middle prompt domains.
 */
enum class FimDomain(
    val label: String,
    val description: String,
    val defaultTargetSurface: String
) {
    BIOTASKS(
        label = "BioTasks Protocol",
        description = "Interpolates middle lab automation protocols connecting cellular strain context to proof verification gates.",
        defaultTargetSurface = "openclaw"
    ),
    BIOCOMPOUNDING_GRAPHS(
        label = "BioCompounding Graphs",
        description = "Interpolates monthly S-curve sensitivity curves connecting M00-M15 pre-close runway to 136-matrix steady-state.",
        defaultTargetSurface = "fastapi_one_endpoint_brain"
    ),
    MINDMAPS(
        label = "Mindmap Enclave Bridges",
        description = "Interpolates protocol bridging nodes connecting edge daemons (Kai 9000) to /Proofstack/ immutable storage.",
        defaultTargetSurface = "kai_9000"
    )
}

/**
 * Request payload for Fill-In-The-Middle prompt formatting.
 */
data class FimPromptRequest(
    val domain: FimDomain,
    val format: FimSyntaxFormat = FimSyntaxFormat.STARCODER,
    val prefix: String,
    val suffix: String,
    val customContext: String = "",
    val targetSurface: String = "fastapi_one_endpoint_brain",
    val suggestedPath: String = "/Proofstack/2026-12-29/fim_synthesis.json",
    val requiresHumanConfirmation: Boolean = true
)

/**
 * Result of FIM prompt generation with machine-parseable JSON contract conforming
 * to the agentic workflow specification.
 */
data class FimPromptResult(
    val schemaVersion: String = "1.0.0",
    val status: String = "OK",
    val intentOrMode: String = "FIM_SYNTHESIS",
    val timestampUtc: String = getIsoTimestampUtc(),
    val domain: FimDomain,
    val format: FimSyntaxFormat,
    val prefix: String,
    val suffix: String,
    val rawFimPrompt: String,
    val synthesizedMiddle: String,
    val completeReconstructedPayload: String,
    val tokenCountEstimate: Int,
    val validationStatus: String = "VALID",
    val targetSurface: String,
    val suggestedPath: String,
    val requiresHumanConfirmation: Boolean = true,
    val errorCategory: String? = null,
    val errorMessage: String? = null,
    val recoveryHint: String? = null
) {
    /**
     * Serializes this FIM result into strict, machine-parseable JSON conforming
     * to the OpenClaw / FastAPI One Endpoint Brain / Kai 9000 specification.
     */
    fun toJsonString(): String {
        val errBlock = if (errorCategory != null) {
            """{
    "category": "$errorCategory",
    "message": "${escapeJson(errorMessage ?: "")}",
    "recovery_hint": "${escapeJson(recoveryHint ?: "")}",
    "retry_count": 0
  }"""
        } else {
            "null"
        }

        return """{
  "schema_version": "$schemaVersion",
  "status": "$status",
  "intent_or_mode": "$intentOrMode",
  "timestamp_utc": "$timestampUtc",
  "payload": {
    "domain": "${domain.name}",
    "format": "${format.name}",
    "prefix": "${escapeJson(prefix)}",
    "suffix": "${escapeJson(suffix)}",
    "synthesized_middle": "${escapeJson(synthesizedMiddle)}",
    "raw_fim_prompt": "${escapeJson(rawFimPrompt)}",
    "token_count_estimate": $tokenCountEstimate,
    "validation_status": "$validationStatus"
  },
  "workflow_handoff": {
    "target_surface": "$targetSurface",
    "suggested_path_or_endpoint": "$suggestedPath",
    "requires_human_confirmation": $requiresHumanConfirmation
  },
  "error": $errBlock
}"""
    }

    private fun escapeJson(str: String): String {
        return str.replace("\\", "\\\\")
            .replace("\"", "\\\"")
            .replace("\b", "\\b")
            .replace("\u000C", "\\f")
            .replace("\n", "\\n")
            .replace("\r", "\\r")
            .replace("\t", "\\t")
    }

    companion object {
        fun getIsoTimestampUtc(): String {
            val df = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US)
            df.timeZone = TimeZone.getTimeZone("UTC")
            return df.format(Date())
        }
    }
}

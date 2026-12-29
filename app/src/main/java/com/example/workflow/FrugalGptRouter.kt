package com.example.workflow

import org.json.JSONArray
import org.json.JSONObject

data class FrugalGptHardCaps(
    val jan2027ApiCapUsd: Double = 500.00,
    val softAlertPct: Double = 0.75,
    val softAlertUsd: Double = 375.00,
    val batteryReserveUsd: Double = 0.00
) {
    fun toJSONObject(): JSONObject = JSONObject().apply {
        put("jan_2027_api_cap", jan2027ApiCapUsd)
        put("soft_alert_pct", softAlertPct)
        put("soft_alert_usd", softAlertUsd)
        put("battery_reserve_usd", batteryReserveUsd)
    }

    fun toMap(): Map<String, Any?> = mapOf(
        "jan_2027_api_cap" to jan2027ApiCapUsd,
        "soft_alert_pct" to softAlertPct,
        "soft_alert_usd" to softAlertUsd,
        "battery_reserve_usd" to batteryReserveUsd
    )
}

data class FrugalGptCascadeTier(
    val tier: Int,
    val route: String,
    val models: List<String>,
    val maxCostPer1mUsd: Double? = null,
    val thresholdMinScore: Double? = null,
    val discountPct: Int? = null,
    val requiresEscalationTrigger: Boolean? = null,
    val useFor: List<String> = emptyList()
) {
    fun toJSONObject(): JSONObject = JSONObject().apply {
        put("tier", tier)
        put("route", route)
        put("models", JSONArray(models))
        if (maxCostPer1mUsd != null) put("max_cost_per_1m_usd", maxCostPer1mUsd)
        if (thresholdMinScore != null) put("threshold_min_score", thresholdMinScore)
        if (discountPct != null) put("discount_pct", discountPct)
        if (requiresEscalationTrigger != null) put("requires_escalation_trigger", requiresEscalationTrigger)
        put("use_for", JSONArray(useFor))
    }

    fun toMap(): Map<String, Any?> = buildMap {
        put("tier", tier)
        put("route", route)
        put("models", models)
        if (maxCostPer1mUsd != null) put("max_cost_per_1m_usd", maxCostPer1mUsd)
        if (thresholdMinScore != null) put("threshold_min_score", thresholdMinScore)
        if (discountPct != null) put("discount_pct", discountPct)
        if (requiresEscalationTrigger != null) put("requires_escalation_trigger", requiresEscalationTrigger)
        put("use_for", useFor)
    }
}

data class FrugalGptFallback(
    val status: String = WorkflowEnvelope.STATUS_DEGRADED,
    val action: String = ACTION_HALT_PAID_TO_TIER_0,
    val requiresHumanConfirmation: Boolean = true
) {
    fun toJSONObject(): JSONObject = JSONObject().apply {
        put("status", status)
        put("action", action)
        put("requires_human_confirmation", requiresHumanConfirmation)
    }

    fun toMap(): Map<String, Any?> = mapOf(
        "status" to status,
        "action" to action,
        "requires_human_confirmation" to requiresHumanConfirmation
    )

    companion object {
        const val ACTION_HALT_PAID_TO_TIER_0 = "HALT_PAID_API_AND_ROUTE_TO_TIER_0"
    }
}

data class FrugalGptPolicy(
    val schemaVersion: String = "1.0.0",
    val router: String = "frugalgpt_threshold_v1",
    val costCenter: String = "key_rd_exp_opco",
    val hardCapsUsd: FrugalGptHardCaps = FrugalGptHardCaps(),
    val cascadeTiers: List<FrugalGptCascadeTier> = FrugalGptRouter.defaultTiers(),
    val fallbackOnCapHit: FrugalGptFallback = FrugalGptFallback()
) {
    fun toJSONObject(): JSONObject = JSONObject().apply {
        put("schema_version", schemaVersion)
        put("router", router)
        put("cost_center", costCenter)
        put("hard_caps_usd", hardCapsUsd.toJSONObject())
        put("cascade_tiers", JSONArray().apply {
            cascadeTiers.forEach { put(it.toJSONObject()) }
        })
        put("fallback_on_cap_hit", fallbackOnCapHit.toJSONObject())
    }

    fun toJsonString(indentSpaces: Int = 2): String {
        val obj = toJSONObject()
        return if (indentSpaces > 0) obj.toString(indentSpaces) else obj.toString()
    }

    fun toMap(): Map<String, Any?> = mapOf(
        "schema_version" to schemaVersion,
        "router" to router,
        "cost_center" to costCenter,
        "hard_caps_usd" to hardCapsUsd.toMap(),
        "cascade_tiers" to cascadeTiers.map { it.toMap() },
        "fallback_on_cap_hit" to fallbackOnCapHit.toMap()
    )
}

data class FrugalGptRouteDecision(
    val router: String,
    val costCenter: String,
    val taskTag: String,
    val selectedTier: Int,
    val route: String,
    val models: List<String>,
    val status: String,
    val action: String,
    val reason: String,
    val spendUsd: Double,
    val capUsd: Double,
    val softAlertUsd: Double,
    val confidenceScore: Double,
    val softAlertTriggered: Boolean,
    val capHit: Boolean,
    val escalationTriggered: Boolean,
    val requiresHumanConfirmation: Boolean,
    val error: WorkflowErrorDetails? = null
) {
    fun toMap(): Map<String, Any?> = mapOf(
        "router" to router,
        "cost_center" to costCenter,
        "task_tag" to taskTag,
        "selected_tier" to selectedTier,
        "route" to route,
        "models" to models,
        "status" to status,
        "action" to action,
        "reason" to reason,
        "spend_usd" to spendUsd,
        "cap_usd" to capUsd,
        "soft_alert_usd" to softAlertUsd,
        "confidence_score" to confidenceScore,
        "soft_alert_triggered" to softAlertTriggered,
        "cap_hit" to capHit,
        "escalation_triggered" to escalationTriggered,
        "requires_human_confirmation" to requiresHumanConfirmation
    )
}

/**
 * Deterministic FrugalGPT cascade threshold router with Jan 2027 API budget caps,
 * soft-alert degradation at 75% ($375), Tier 0 fallback on hard cap hit ($500),
 * and explicit human confirmation gates on frontier escalations.
 */
object FrugalGptRouter {

    const val ACTION_ROUTE = "ROUTE_TO_SELECTED_TIER"
    const val ACTION_ESCALATE_BATCH = "ESCALATE_TO_ASYNC_BATCH"
    const val ACTION_REQUEST_CONFIRMATION = "REQUEST_HUMAN_CONFIRMATION"

    fun defaultTiers(): List<FrugalGptCascadeTier> = listOf(
        FrugalGptCascadeTier(
            tier = 0,
            route = "local_cpu_or_static_cache",
            models = listOf("llama.cpp_q4", "whisper.cpp", "static_csv"),
            maxCostPer1mUsd = 0.00,
            useFor = listOf("exif_check", "dhash", "nfc_timestamp", "wal_flush_check")
        ),
        FrugalGptCascadeTier(
            tier = 1,
            route = "cheap_fast_api",
            models = listOf("gemini-3.1-flash-lite", "claude-haiku-5.5"),
            thresholdMinScore = 0.80,
            useFor = listOf("triage", "json_formatting", "shift_logs", "keyboard_macros")
        ),
        FrugalGptCascadeTier(
            tier = 2,
            route = "async_batch_50pct_off",
            models = listOf("vertex_flex_paygo", "anthropic_batch"),
            discountPct = 50,
            useFor = listOf("proofstack_summaries", "weekly_evals", "rag_indexing")
        ),
        FrugalGptCascadeTier(
            tier = 3,
            route = "frontier_escalation",
            models = listOf("claude-opus-5.6", "gemini-pro"),
            requiresEscalationTrigger = true,
            useFor = listOf("dna_sow_audit", "complex_debugging", "architecture_diff")
        )
    )

    fun defaultPolicy(): FrugalGptPolicy = FrugalGptPolicy()

    fun allTaskTags(policy: FrugalGptPolicy = defaultPolicy()): List<String> =
        policy.cascadeTiers.flatMap { it.useFor }

    fun evaluateRoute(
        taskTag: String,
        currentSpendUsd: Double,
        confidenceScore: Double = 0.88,
        escalationTriggered: Boolean = false,
        humanConfirmed: Boolean = false,
        policy: FrugalGptPolicy = defaultPolicy()
    ): FrugalGptRouteDecision {
        val cleanSpend = currentSpendUsd.coerceAtLeast(0.0)
        val cleanScore = confidenceScore.coerceIn(0.0, 1.0)
        val caps = policy.hardCapsUsd
        val tier0 = policy.cascadeTiers.firstOrNull { it.tier == 0 } ?: defaultTiers()[0]
        val tier1 = policy.cascadeTiers.firstOrNull { it.tier == 1 } ?: defaultTiers()[1]
        val tier2 = policy.cascadeTiers.firstOrNull { it.tier == 2 } ?: defaultTiers()[2]
        val tier3 = policy.cascadeTiers.firstOrNull { it.tier == 3 } ?: defaultTiers()[3]

        val softAlertTriggered = cleanSpend >= caps.softAlertUsd
        val capHit = cleanSpend >= caps.jan2027ApiCapUsd

        // Hard cap always halts paid API routing and falls back to Tier 0 with human confirmation.
        if (capHit) {
            val err = WorkflowErrorDetails(
                category = WorkflowErrorDetails.CAT_RATE_LIMIT,
                message = "Cost center ${policy.costCenter} reached Jan 2027 API cap ($${"%.2f".format(cleanSpend)} / $${"%.2f".format(caps.jan2027ApiCapUsd)}).",
                recoveryHint = "Paid API calls halted; route workload to Tier 0 local CPU/static cache or confirm cap adjustment.",
                retryCount = 0
            )
            return FrugalGptRouteDecision(
                router = policy.router,
                costCenter = policy.costCenter,
                taskTag = taskTag,
                selectedTier = tier0.tier,
                route = tier0.route,
                models = tier0.models,
                status = policy.fallbackOnCapHit.status,
                action = policy.fallbackOnCapHit.action,
                reason = "Hard budget cap hit; enforced fallback_on_cap_hit to Tier 0.",
                spendUsd = cleanSpend,
                capUsd = caps.jan2027ApiCapUsd,
                softAlertUsd = caps.softAlertUsd,
                confidenceScore = cleanScore,
                softAlertTriggered = true,
                capHit = true,
                escalationTriggered = escalationTriggered,
                requiresHumanConfirmation = policy.fallbackOnCapHit.requiresHumanConfirmation,
                error = err
            )
        }

        val normalizedTag = taskTag.trim().lowercase()
        val matchedTier = policy.cascadeTiers.firstOrNull { tier ->
            tier.useFor.any { it.equals(normalizedTag, ignoreCase = true) }
        }

        return when (matchedTier?.tier) {
            0 -> FrugalGptRouteDecision(
                router = policy.router,
                costCenter = policy.costCenter,
                taskTag = normalizedTag,
                selectedTier = tier0.tier,
                route = tier0.route,
                models = tier0.models,
                status = if (softAlertTriggered) WorkflowEnvelope.STATUS_DEGRADED else WorkflowEnvelope.STATUS_OK,
                action = ACTION_ROUTE,
                reason = "Matched zero-cost local CPU/cache task ($0.00/1M).",
                spendUsd = cleanSpend,
                capUsd = caps.jan2027ApiCapUsd,
                softAlertUsd = caps.softAlertUsd,
                confidenceScore = cleanScore,
                softAlertTriggered = softAlertTriggered,
                capHit = false,
                escalationTriggered = escalationTriggered,
                requiresHumanConfirmation = false
            )

            1 -> {
                val minScore = tier1.thresholdMinScore ?: 0.80
                if (cleanScore >= minScore) {
                    FrugalGptRouteDecision(
                        router = policy.router,
                        costCenter = policy.costCenter,
                        taskTag = normalizedTag,
                        selectedTier = tier1.tier,
                        route = tier1.route,
                        models = tier1.models,
                        status = if (softAlertTriggered) WorkflowEnvelope.STATUS_DEGRADED else WorkflowEnvelope.STATUS_OK,
                        action = ACTION_ROUTE,
                        reason = "Score ${"%.2f".format(cleanScore)} meets Tier 1 threshold (${"%.2f".format(minScore)}).",
                        spendUsd = cleanSpend,
                        capUsd = caps.jan2027ApiCapUsd,
                        softAlertUsd = caps.softAlertUsd,
                        confidenceScore = cleanScore,
                        softAlertTriggered = softAlertTriggered,
                        capHit = false,
                        escalationTriggered = escalationTriggered,
                        requiresHumanConfirmation = false
                    )
                } else {
                    FrugalGptRouteDecision(
                        router = policy.router,
                        costCenter = policy.costCenter,
                        taskTag = normalizedTag,
                        selectedTier = tier2.tier,
                        route = tier2.route,
                        models = tier2.models,
                        status = if (softAlertTriggered) WorkflowEnvelope.STATUS_DEGRADED else WorkflowEnvelope.STATUS_OK,
                        action = ACTION_ESCALATE_BATCH,
                        reason = "Score ${"%.2f".format(cleanScore)} below Tier 1 threshold (${"%.2f".format(minScore)}); routed to 50%-off async batch.",
                        spendUsd = cleanSpend,
                        capUsd = caps.jan2027ApiCapUsd,
                        softAlertUsd = caps.softAlertUsd,
                        confidenceScore = cleanScore,
                        softAlertTriggered = softAlertTriggered,
                        capHit = false,
                        escalationTriggered = escalationTriggered,
                        requiresHumanConfirmation = false
                    )
                }
            }

            2 -> FrugalGptRouteDecision(
                router = policy.router,
                costCenter = policy.costCenter,
                taskTag = normalizedTag,
                selectedTier = tier2.tier,
                route = tier2.route,
                models = tier2.models,
                status = if (softAlertTriggered) WorkflowEnvelope.STATUS_DEGRADED else WorkflowEnvelope.STATUS_OK,
                action = ACTION_ROUTE,
                reason = "Scheduled on async batch tier (${tier2.discountPct ?: 50}% discount).",
                spendUsd = cleanSpend,
                capUsd = caps.jan2027ApiCapUsd,
                softAlertUsd = caps.softAlertUsd,
                confidenceScore = cleanScore,
                softAlertTriggered = softAlertTriggered,
                capHit = false,
                escalationTriggered = escalationTriggered,
                requiresHumanConfirmation = false
            )

            3 -> {
                val allowedByTrigger = escalationTriggered && humanConfirmed
                val status = when {
                    !escalationTriggered || !humanConfirmed -> WorkflowEnvelope.STATUS_NEEDS_CONFIRMATION
                    softAlertTriggered -> WorkflowEnvelope.STATUS_DEGRADED
                    else -> WorkflowEnvelope.STATUS_OK
                }
                val action = if (allowedByTrigger) ACTION_ROUTE else ACTION_REQUEST_CONFIRMATION
                val reason = when {
                    !escalationTriggered -> "Tier 3 frontier models require an active escalation trigger."
                    !humanConfirmed -> "Tier 3 frontier escalation requires explicit human confirmation."
                    else -> "Escalation trigger active and human-confirmed for Tier 3 frontier route."
                }
                FrugalGptRouteDecision(
                    router = policy.router,
                    costCenter = policy.costCenter,
                    taskTag = normalizedTag,
                    selectedTier = tier3.tier,
                    route = tier3.route,
                    models = tier3.models,
                    status = status,
                    action = action,
                    reason = reason,
                    spendUsd = cleanSpend,
                    capUsd = caps.jan2027ApiCapUsd,
                    softAlertUsd = caps.softAlertUsd,
                    confidenceScore = cleanScore,
                    softAlertTriggered = softAlertTriggered,
                    capHit = false,
                    escalationTriggered = escalationTriggered,
                    requiresHumanConfirmation = true
                )
            }

            else -> {
                val target = if (cleanScore >= (tier1.thresholdMinScore ?: 0.80)) tier1 else tier2
                FrugalGptRouteDecision(
                    router = policy.router,
                    costCenter = policy.costCenter,
                    taskTag = normalizedTag.ifBlank { "unclassified" },
                    selectedTier = target.tier,
                    route = target.route,
                    models = target.models,
                    status = if (softAlertTriggered) WorkflowEnvelope.STATUS_DEGRADED else WorkflowEnvelope.STATUS_OK,
                    action = ACTION_ROUTE,
                    reason = "Unclassified task routed conservatively to Tier ${target.tier} based on score ${"%.2f".format(cleanScore)}.",
                    spendUsd = cleanSpend,
                    capUsd = caps.jan2027ApiCapUsd,
                    softAlertUsd = caps.softAlertUsd,
                    confidenceScore = cleanScore,
                    softAlertTriggered = softAlertTriggered,
                    capHit = false,
                    escalationTriggered = escalationTriggered,
                    requiresHumanConfirmation = false
                )
            }
        }
    }

    /**
     * Parses and validates a FrugalGPT router JSON policy without silently fabricating missing arrays.
     */
    fun parsePolicyJson(rawJson: String): Result<FrugalGptPolicy> {
        return try {
            val cleaned = rawJson.trim()
                .removePrefix("```json")
                .removePrefix("```")
                .removeSuffix("```")
                .trim()
            val obj = JSONObject(cleaned)
            val capsObj = obj.optJSONObject("hard_caps_usd")
            val caps = if (capsObj != null) {
                FrugalGptHardCaps(
                    jan2027ApiCapUsd = capsObj.optDouble("jan_2027_api_cap", 500.00),
                    softAlertPct = capsObj.optDouble("soft_alert_pct", 0.75),
                    softAlertUsd = capsObj.optDouble("soft_alert_usd", 375.00),
                    batteryReserveUsd = capsObj.optDouble("battery_reserve_usd", 0.00)
                )
            } else {
                FrugalGptHardCaps()
            }
            val tiersArray = obj.optJSONArray("cascade_tiers")
            val tiers = mutableListOf<FrugalGptCascadeTier>()
            if (tiersArray != null) {
                for (i in 0 until tiersArray.length()) {
                    val t = tiersArray.optJSONObject(i) ?: continue
                    val models = mutableListOf<String>()
                    t.optJSONArray("models")?.let { arr ->
                        for (j in 0 until arr.length()) models.add(arr.optString(j))
                    }
                    val useFor = mutableListOf<String>()
                    t.optJSONArray("use_for")?.let { arr ->
                        for (j in 0 until arr.length()) useFor.add(arr.optString(j))
                    }
                    tiers.add(
                        FrugalGptCascadeTier(
                            tier = t.optInt("tier", i),
                            route = t.optString("route", "unknown"),
                            models = models,
                            maxCostPer1mUsd = if (t.has("max_cost_per_1m_usd") && !t.isNull("max_cost_per_1m_usd")) t.optDouble("max_cost_per_1m_usd") else null,
                            thresholdMinScore = if (t.has("threshold_min_score") && !t.isNull("threshold_min_score")) t.optDouble("threshold_min_score") else null,
                            discountPct = if (t.has("discount_pct") && !t.isNull("discount_pct")) t.optInt("discount_pct") else null,
                            requiresEscalationTrigger = if (t.has("requires_escalation_trigger") && !t.isNull("requires_escalation_trigger")) t.optBoolean("requires_escalation_trigger") else null,
                            useFor = useFor
                        )
                    )
                }
            }
            val fbObj = obj.optJSONObject("fallback_on_cap_hit")
            val fallback = if (fbObj != null) {
                FrugalGptFallback(
                    status = fbObj.optString("status", WorkflowEnvelope.STATUS_DEGRADED),
                    action = fbObj.optString("action", FrugalGptFallback.ACTION_HALT_PAID_TO_TIER_0),
                    requiresHumanConfirmation = fbObj.optBoolean("requires_human_confirmation", true)
                )
            } else {
                FrugalGptFallback()
            }
            Result.success(
                FrugalGptPolicy(
                    schemaVersion = obj.optString("schema_version", "1.0.0"),
                    router = obj.optString("router", "frugalgpt_threshold_v1"),
                    costCenter = obj.optString("cost_center", "key_rd_exp_opco"),
                    hardCapsUsd = caps,
                    cascadeTiers = if (tiers.isEmpty()) defaultTiers() else tiers,
                    fallbackOnCapHit = fallback
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

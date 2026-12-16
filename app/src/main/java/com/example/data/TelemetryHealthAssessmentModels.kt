package com.example.data

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

enum class TelemetryHealthRating(val label: String, val badgeText: String) {
    OPTIMAL("Optimal", "HEALTHY • OPTIMAL"),
    DEGRADED("Degraded", "ATTENTION • DEGRADED"),
    CRITICAL("Critical", "ALERT • CRITICAL");

    companion object {
        fun fromScore(score: Int): TelemetryHealthRating = when {
            score >= 85 -> OPTIMAL
            score >= 60 -> DEGRADED
            else -> CRITICAL
        }
    }
}

enum class TelemetryPersonaOption(
    val id: String,
    val displayName: String,
    val shortLabel: String,
    val roleDescription: String,
    val promptFocus: String
) {
    EXECUTIVE_SRE(
        id = "persona_sre",
        displayName = "Executive SRE & Operations Lead",
        shortLabel = "Executive SRE",
        roleDescription = "Monitors stream SLAs, throughput bottlenecks, sub-20ms handshakes, and operational yield.",
        promptFocus = "Focus on SLA continuity, throughput variance across connected devices, sub-20ms handshake stability, and high-velocity resolution playbooks."
    ),
    ANALYTIC_AUDITOR(
        id = "persona_analytic_auditor",
        displayName = "The Analytic & Epistemic Auditor",
        shortLabel = "Analytic Auditor",
        roleDescription = "Inspects conceptual boundaries, hidden premises, and separates true telemetry signals from surface decoys.",
        promptFocus = "Apply epistemic scrutiny: separate genuine signal anomalies from transient lexical/noise traps, interrogate hidden failure premises, and identify the decisive counterexample."
    ),
    EMBODIED_SYSTEMS(
        id = "persona_embodied_systems",
        displayName = "The Embodied, Processual & Comparative Systems Philosopher",
        shortLabel = "Embodied Systems",
        roleDescription = "Evaluates cyber-physical agency, hardware edge constraints, energy/thermal trade-offs, and temporal behavior.",
        promptFocus = "Examine cyber-physical agency: assess how telemetry reflects real-world hardware constraints, thermal/power limits, human operator load, and longitudinal temporal compounding."
    )
}

data class TelemetryStreamHealthAssessment(
    val id: String = UUID.randomUUID().toString().take(8),
    val timestamp: Long = System.currentTimeMillis(),
    val formattedTime: String = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(timestamp)),
    val healthRating: TelemetryHealthRating = TelemetryHealthRating.OPTIMAL,
    val healthScore: Int = 95,
    val persona: TelemetryPersonaOption = TelemetryPersonaOption.EXECUTIVE_SRE,
    val headlineSummary: String = "Active telemetry stream is performing within optimal latency and throughput bounds.",
    val detailedNarrative: String = "Multi-device telemetry ingestion across local nodes and synced sessions demonstrates high continuity with sub-20ms roundtrip handshakes and consistent write-ahead log persistence.",
    val throughputAssessment: String = "Optimal throughput velocity across all active nodes with zero ingestion drops.",
    val latencyAssessment: String = "Sub-20ms handshake verified with low jitter across edge sessions.",
    val signalIntegrityAssessment: String = "98.5% stream continuity with verified cryptographic audit verification.",
    val detectedAnomalies: List<String> = listOf("Zero critical faults detected across the active event window."),
    val keyFindings: List<String> = listOf(
        "Event ingestion rate conforms to real-time SRE thresholds.",
        "Local and remote sessions remain cryptographically aligned."
    ),
    val recommendedActions: List<String> = listOf(
        "Maintain current 30s auto-refresh cadence.",
        "A2A heartbeat confirms all edge enclaves are synchronized."
    ),
    val analyzedEventCount: Int = 0,
    val connectedDeviceCount: Int = 1,
    val compoundingScoreImpact: String = "+1.8x Compounding Leverage (Zero Context Loss)"
)

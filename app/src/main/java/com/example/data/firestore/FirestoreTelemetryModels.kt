package com.example.data.firestore

import com.example.data.TelemetryEvent
import com.example.data.TelemetrySeverity
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@IgnoreExtraProperties
data class FirestoreDeviceSession(
    @DocumentId val id: String = "",
    val sessionId: String = "",
    val userId: String = "",
    val deviceName: String = "",
    val platform: String = "android",
    val status: String = "ONLINE",
    val appVersion: String = "1.0",
    @ServerTimestamp val lastHeartbeatAt: Timestamp? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@IgnoreExtraProperties
data class FirestoreTelemetryEvent(
    @DocumentId val id: String = "",
    val eventId: String = "",
    val userId: String = "",
    val sourceSessionId: String = "",
    val deviceLabel: String = "",
    val pillarId: String = "",
    val nodeName: String = "",
    val message: String = "",
    val deltaImpact: String = "",
    val severity: String = "INFO",
    val clientTimestampMs: Long = 0L,
    val timeLabel: String = "",
    @ServerTimestamp val syncedAt: Timestamp? = null,
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    fun toDomainTelemetryEvent(): TelemetryEvent {
        val parsedSeverity = try {
            TelemetrySeverity.valueOf(severity)
        } catch (_: Exception) {
            TelemetrySeverity.INFO
        }
        return TelemetryEvent(
            id = eventId.ifBlank { id },
            timestamp = clientTimestampMs,
            timeLabel = timeLabel,
            pillarId = pillarId,
            nodeName = if (deviceLabel.isNotBlank() && !nodeName.contains(deviceLabel)) {
                "$nodeName ($deviceLabel)"
            } else {
                nodeName
            },
            message = message,
            deltaImpact = deltaImpact,
            severity = parsedSeverity
        )
    }
}

@IgnoreExtraProperties
data class FirestoreTelemetrySnapshot(
    @DocumentId val id: String = "",
    val snapshotId: String = "live_kpis",
    val userId: String = "",
    val sourceSessionId: String = "",
    val grossRevenue: Double = 0.0,
    val hoursSaved: Double = 0.0,
    val swarmThroughput: Double = 0.0,
    val arenaScore: Double = 0.0,
    val activeWidgetsCount: Int = 0,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

package com.example.data.firestore

import androidx.annotation.Keep
import com.example.data.TelemetryEvent
import com.example.data.TelemetrySeverity
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class FirestoreDeviceSession(
    @DocumentId val id: String = "",
    val sessionId: String = "",
    val userId: String = "",
    val deviceName: String = "",
    val platform: String = "android",
    val status: String = "ONLINE",
    val appVersion: String = "7.0",
    @ServerTimestamp val lastHeartbeatAt: Timestamp? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    companion object {
        fun fromSnapshot(doc: DocumentSnapshot): FirestoreDeviceSession {
            val behavior = DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            return FirestoreDeviceSession(
                id = doc.id,
                sessionId = doc.getString("sessionId") ?: doc.id,
                userId = doc.getString("userId").orEmpty(),
                deviceName = doc.getString("deviceName").orEmpty(),
                platform = doc.getString("platform") ?: "android",
                status = doc.getString("status") ?: "ONLINE",
                appVersion = doc.getString("appVersion") ?: "7.0",
                lastHeartbeatAt = doc.getTimestamp("lastHeartbeatAt", behavior),
                createdAt = doc.getTimestamp("createdAt", behavior),
                updatedAt = doc.getTimestamp("updatedAt", behavior)
            )
        }
    }
}

@Keep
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
        val parsedSeverity = TelemetrySeverity.entries.firstOrNull { it.name == severity }
            ?: TelemetrySeverity.INFO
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

    companion object {
        fun fromSnapshot(doc: DocumentSnapshot): FirestoreTelemetryEvent {
            val behavior = DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            return FirestoreTelemetryEvent(
                id = doc.id,
                eventId = doc.getString("eventId") ?: doc.id,
                userId = doc.getString("userId").orEmpty(),
                sourceSessionId = doc.getString("sourceSessionId").orEmpty(),
                deviceLabel = doc.getString("deviceLabel").orEmpty(),
                pillarId = doc.getString("pillarId").orEmpty(),
                nodeName = doc.getString("nodeName").orEmpty(),
                message = doc.getString("message").orEmpty(),
                deltaImpact = doc.getString("deltaImpact").orEmpty(),
                severity = doc.getString("severity") ?: "INFO",
                clientTimestampMs = doc.getLong("clientTimestampMs") ?: 0L,
                timeLabel = doc.getString("timeLabel").orEmpty(),
                syncedAt = doc.getTimestamp("syncedAt", behavior),
                createdAt = doc.getTimestamp("createdAt", behavior)
            )
        }
    }
}

@Keep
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
) {
    companion object {
        fun fromSnapshot(doc: DocumentSnapshot): FirestoreTelemetrySnapshot {
            val behavior = DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            return FirestoreTelemetrySnapshot(
                id = doc.id,
                snapshotId = doc.getString("snapshotId") ?: doc.id,
                userId = doc.getString("userId").orEmpty(),
                sourceSessionId = doc.getString("sourceSessionId").orEmpty(),
                grossRevenue = doc.getDouble("grossRevenue") ?: 0.0,
                hoursSaved = doc.getDouble("hoursSaved") ?: 0.0,
                swarmThroughput = doc.getDouble("swarmThroughput") ?: 0.0,
                arenaScore = doc.getDouble("arenaScore") ?: 0.0,
                activeWidgetsCount = (doc.getLong("activeWidgetsCount") ?: 0L).toInt(),
                createdAt = doc.getTimestamp("createdAt", behavior),
                updatedAt = doc.getTimestamp("updatedAt", behavior)
            )
        }
    }
}

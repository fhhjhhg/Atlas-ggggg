package com.example.data.firestore

import android.content.Context
import android.os.Build
import com.example.R
import com.example.data.TelemetryEvent
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

/**
 * Real-time Cloud Firestore synchronization service for multi-session DashMetric telemetry.
 * Broadcasts device heartbeats, live telemetry events, and aggregated KPI snapshots under
 * `/users/{userId}/...` scoped strictly to the authenticated Google user.
 */
class FirestoreTelemetrySyncService(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    val localSessionId: String = generateSessionId(),
    val localDeviceName: String = defaultDeviceLabel()
) {
    // CRITICAL: Always initialize with R.string.firestore_database_id
    constructor(context: Context) : this(
        db = FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        ),
        auth = FirebaseAuth.getInstance(),
        localSessionId = getOrCreateInstallSessionId(context.applicationContext),
        localDeviceName = defaultDeviceLabel()
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before syncing telemetry.")
    }

    /**
     * Registers this device session or refreshes its heartbeat status atomically,
     * preserving createdAt immutability for existing sessions.
     */
    suspend fun registerOrHeartbeatSession(
        status: String = STATUS_ONLINE,
        appVersion: String = "1.0"
    ): Result<String> {
        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val cleanStatus = if (status in VALID_SESSION_STATUSES) status else STATUS_ONLINE
        val cleanSessionId = sanitizeDocumentId(localSessionId)
        val docRef = db.collection("users").document(uid)
            .collection("deviceSessions").document(cleanSessionId)

        return try {
            db.runTransaction { tx ->
                val existing = tx.get(docRef)
                if (!existing.exists()) {
                    val createPayload = mapOf(
                        "sessionId" to cleanSessionId,
                        "userId" to uid,
                        "deviceName" to localDeviceName.take(100).ifBlank { "Android Device" },
                        "platform" to "android",
                        "status" to cleanStatus,
                        "appVersion" to appVersion.take(32).ifBlank { "1.0" },
                        "lastHeartbeatAt" to FieldValue.serverTimestamp(),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    tx.set(docRef, createPayload)
                } else {
                    val updatePayload = mapOf(
                        "deviceName" to localDeviceName.take(100).ifBlank { "Android Device" },
                        "platform" to "android",
                        "status" to cleanStatus,
                        "appVersion" to appVersion.take(32).ifBlank { "1.0" },
                        "lastHeartbeatAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    tx.update(docRef, updatePayload)
                }
            }.await()
            Result.success(cleanSessionId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    /**
     * Observes all registered device sessions for the signed-in user in real time.
     */
    fun observeDeviceSessions(): Flow<List<FirestoreDeviceSession>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/deviceSessions"
        val ref = db.collection("users").document(uid)
            .collection("deviceSessions")
            .orderBy("lastHeartbeatAt", Query.Direction.DESCENDING)
            .limit(20)

        emitAll(
            ref.snapshots()
                .map { snapshot -> snapshot.toObjects(FirestoreDeviceSession::class.java) }
                .catch { error ->
                    if (error is Exception && auth.currentUser?.uid == uid) {
                        handleFirestoreError(error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    /**
     * Publishes a real-time telemetry event stamped with the originating device session.
     */
    suspend fun publishTelemetryEvent(event: TelemetryEvent): Result<String> {
        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val docId = sanitizeDocumentId(event.id.ifBlank { "evt_${UUID.randomUUID().toString().take(12)}" })
        val sessionId = sanitizeDocumentId(localSessionId)
        val docRef = db.collection("users").document(uid)
            .collection("telemetryEvents").document(docId)

        val payload = mapOf(
            "eventId" to docId,
            "userId" to uid,
            "sourceSessionId" to sessionId,
            "deviceLabel" to localDeviceName.take(100).ifBlank { "Android Device" },
            "pillarId" to event.pillarId.take(64).ifBlank { "nexus_core" },
            "nodeName" to event.nodeName.take(100).ifBlank { "DashMetric-Node" },
            "message" to event.message.take(500).ifBlank { "Telemetry heartbeat" },
            "deltaImpact" to event.deltaImpact.take(120).ifBlank { "+0.0" },
            "severity" to event.severity.name,
            "clientTimestampMs" to event.timestamp.coerceAtLeast(0L),
            "timeLabel" to event.timeLabel.take(32),
            "syncedAt" to FieldValue.serverTimestamp(),
            "createdAt" to FieldValue.serverTimestamp()
        )

        return try {
            docRef.set(payload).await()
            Result.success(docId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    /**
     * Streams recent telemetry events across all sessions for the authenticated user.
     */
    fun observeTelemetryEvents(limit: Long = 40L): Flow<List<FirestoreTelemetryEvent>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/telemetryEvents"
        val query = db.collection("users").document(uid)
            .collection("telemetryEvents")
            .orderBy("clientTimestampMs", Query.Direction.DESCENDING)
            .limit(limit.coerceIn(1L, 100L))

        emitAll(
            query.snapshots()
                .map { snapshot -> snapshot.toObjects(FirestoreTelemetryEvent::class.java) }
                .catch { error ->
                    if (error is Exception && auth.currentUser?.uid == uid) {
                        handleFirestoreError(error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    /**
     * Reads a specific telemetry event by ID (used for targeted verification & audit).
     */
    suspend fun getTelemetryEvent(ownerUid: String, eventId: String): Result<FirestoreTelemetryEvent?> {
        val cleanId = sanitizeDocumentId(eventId)
        val docRef = db.collection("users").document(ownerUid)
            .collection("telemetryEvents").document(cleanId)
        return try {
            val snap = docRef.get().await()
            Result.success(snap.toObject(FirestoreTelemetryEvent::class.java))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, docRef.path)
            Result.failure(e)
        }
    }

    /**
     * Publishes the latest aggregated live KPI metrics snapshot across sessions.
     */
    suspend fun publishTelemetrySnapshot(
        grossRevenue: Double,
        hoursSaved: Double,
        swarmThroughput: Double,
        arenaScore: Double,
        activeWidgetsCount: Int,
        snapshotId: String = DEFAULT_SNAPSHOT_ID
    ): Result<Unit> {
        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val cleanSnapId = sanitizeDocumentId(snapshotId)
        val cleanSessionId = sanitizeDocumentId(localSessionId)
        val docRef = db.collection("users").document(uid)
            .collection("telemetrySnapshots").document(cleanSnapId)

        return try {
            db.runTransaction { tx ->
                val existing = tx.get(docRef)
                val boundedArena = arenaScore.coerceIn(0.0, 100.0)
                val boundedWidgets = activeWidgetsCount.coerceIn(0, 500)
                if (!existing.exists()) {
                    tx.set(
                        docRef,
                        mapOf(
                            "snapshotId" to cleanSnapId,
                            "userId" to uid,
                            "sourceSessionId" to cleanSessionId,
                            "grossRevenue" to grossRevenue.coerceAtLeast(0.0),
                            "hoursSaved" to hoursSaved.coerceAtLeast(0.0),
                            "swarmThroughput" to swarmThroughput.coerceAtLeast(0.0),
                            "arenaScore" to boundedArena,
                            "activeWidgetsCount" to boundedWidgets,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                } else {
                    tx.update(
                        docRef,
                        mapOf(
                            "sourceSessionId" to cleanSessionId,
                            "grossRevenue" to grossRevenue.coerceAtLeast(0.0),
                            "hoursSaved" to hoursSaved.coerceAtLeast(0.0),
                            "swarmThroughput" to swarmThroughput.coerceAtLeast(0.0),
                            "arenaScore" to boundedArena,
                            "activeWidgetsCount" to boundedWidgets,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    /**
     * Observes the live KPI telemetry snapshot document in real time across device sessions.
     */
    fun observeTelemetrySnapshot(snapshotId: String = DEFAULT_SNAPSHOT_ID): Flow<FirestoreTelemetrySnapshot?> = flow {
        val uid = requireUserId()
        val cleanSnapId = sanitizeDocumentId(snapshotId)
        val docRef = db.collection("users").document(uid)
            .collection("telemetrySnapshots").document(cleanSnapId)

        emitAll(
            docRef.snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) snapshot.toObject(FirestoreTelemetrySnapshot::class.java) else null
                }
                .catch { error ->
                    if (error is Exception && auth.currentUser?.uid == uid) {
                        handleFirestoreError(error, OperationType.GET, docRef.path)
                    }
                    throw error
                }
        )
    }

    companion object {
        const val STATUS_ONLINE = "ONLINE"
        const val STATUS_BACKGROUND = "BACKGROUND"
        const val STATUS_OFFLINE = "OFFLINE"
        const val DEFAULT_SNAPSHOT_ID = "live_kpis"
        private const val PREFS_NAME = "dashmetric_sync_session_prefs"
        private const val KEY_SESSION_ID = "device_session_id"
        private val VALID_SESSION_STATUSES = setOf(STATUS_ONLINE, STATUS_BACKGROUND, STATUS_OFFLINE)

        fun generateSessionId(prefix: String = "sess"): String {
            return "${prefix}_${UUID.randomUUID().toString().replace("-", "").take(12)}"
        }

        fun sanitizeDocumentId(raw: String): String {
            val cleaned = raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(128)
            return cleaned.ifBlank { generateSessionId("doc") }
        }

        fun defaultDeviceLabel(): String {
            val manufacturer = Build.MANUFACTURER?.trim().orEmpty()
            val model = Build.MODEL?.trim().orEmpty()
            val combined = listOf(manufacturer, model).filter { it.isNotBlank() }.joinToString(" ")
            return combined.ifBlank { "Android Session" }.take(100)
        }

        fun getOrCreateInstallSessionId(context: Context): String {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val existing = prefs.getString(KEY_SESSION_ID, null)
            if (!existing.isNullOrBlank()) return existing
            val created = generateSessionId("sess")
            prefs.edit().putString(KEY_SESSION_ID, created).apply()
            return created
        }
    }
}

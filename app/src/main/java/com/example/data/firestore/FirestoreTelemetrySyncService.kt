package com.example.data.firestore

import android.content.Context
import android.os.Build
import com.example.R
import com.example.data.TelemetryEvent
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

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

    // Tracks initialized session/snapshot IDs so repeated heartbeats & pulses use direct
    // updates or atomic WriteBatches without incurring extra read-before-write transactions.
    private val knownSessionKeys = ConcurrentHashMap.newKeySet<String>()
    private val knownSnapshotKeys = ConcurrentHashMap.newKeySet<String>()

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before syncing telemetry.")
    }

    private fun cacheKey(uid: String, id: String): String = "$uid:$id"

    private fun sessionCreatePayload(
        uid: String,
        sessionId: String,
        status: String,
        appVersion: String
    ): Map<String, Any> = mapOf(
        "sessionId" to sessionId,
        "userId" to uid,
        "deviceName" to localDeviceName.take(100).ifBlank { "Android Device" },
        "platform" to "android",
        "status" to status,
        "appVersion" to appVersion.take(32).ifBlank { DEFAULT_APP_VERSION },
        "lastHeartbeatAt" to FieldValue.serverTimestamp(),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    private fun sessionUpdatePayload(status: String, appVersion: String): Map<String, Any> = mapOf(
        "deviceName" to localDeviceName.take(100).ifBlank { "Android Device" },
        "platform" to "android",
        "status" to status,
        "appVersion" to appVersion.take(32).ifBlank { DEFAULT_APP_VERSION },
        "lastHeartbeatAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    private fun eventCreatePayload(uid: String, docId: String, sessionId: String, event: TelemetryEvent): Map<String, Any> = mapOf(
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

    private fun snapshotCreatePayload(
        uid: String,
        snapshotId: String,
        sessionId: String,
        grossRevenue: Double,
        hoursSaved: Double,
        swarmThroughput: Double,
        arenaScore: Double,
        activeWidgetsCount: Int
    ): Map<String, Any> = mapOf(
        "snapshotId" to snapshotId,
        "userId" to uid,
        "sourceSessionId" to sessionId,
        "grossRevenue" to grossRevenue.coerceAtLeast(0.0),
        "hoursSaved" to hoursSaved.coerceAtLeast(0.0),
        "swarmThroughput" to swarmThroughput.coerceAtLeast(0.0),
        "arenaScore" to arenaScore.coerceIn(0.0, 100.0),
        "activeWidgetsCount" to activeWidgetsCount.coerceIn(0, 500),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    private fun snapshotUpdatePayload(
        sessionId: String,
        grossRevenue: Double,
        hoursSaved: Double,
        swarmThroughput: Double,
        arenaScore: Double,
        activeWidgetsCount: Int
    ): Map<String, Any> = mapOf(
        "sourceSessionId" to sessionId,
        "grossRevenue" to grossRevenue.coerceAtLeast(0.0),
        "hoursSaved" to hoursSaved.coerceAtLeast(0.0),
        "swarmThroughput" to swarmThroughput.coerceAtLeast(0.0),
        "arenaScore" to arenaScore.coerceIn(0.0, 100.0),
        "activeWidgetsCount" to activeWidgetsCount.coerceIn(0, 500),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    /**
     * Atomically batches the device session heartbeat, optional telemetry event creation, and
     * KPI snapshot update into a single WriteBatch with zero extra read transactions on warm writes.
     */
    suspend fun syncTelemetryBundle(
        event: TelemetryEvent? = null,
        grossRevenue: Double,
        hoursSaved: Double,
        swarmThroughput: Double,
        arenaScore: Double,
        activeWidgetsCount: Int,
        status: String = STATUS_ONLINE,
        appVersion: String = DEFAULT_APP_VERSION,
        snapshotId: String = DEFAULT_SNAPSHOT_ID
    ): Result<String> {
        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val cleanStatus = if (status in VALID_SESSION_STATUSES) status else STATUS_ONLINE
        val cleanSessionId = sanitizeDocumentId(localSessionId)
        val cleanSnapId = sanitizeDocumentId(snapshotId)
        val eventDocId = event?.let {
            sanitizeDocumentId(it.id.ifBlank { "evt_${UUID.randomUUID().toString().take(12)}" })
        }

        val userRef = db.collection("users").document(uid)
        val sessionRef = userRef.collection("deviceSessions").document(cleanSessionId)
        val snapshotRef = userRef.collection("telemetrySnapshots").document(cleanSnapId)
        val eventRef = eventDocId?.let { userRef.collection("telemetryEvents").document(it) }

        return try {
            try {
                commitTelemetryBatch(
                    uid = uid,
                    cleanSessionId = cleanSessionId,
                    cleanSnapId = cleanSnapId,
                    cleanStatus = cleanStatus,
                    appVersion = appVersion,
                    event = event,
                    eventDocId = eventDocId,
                    sessionRef = sessionRef,
                    snapshotRef = snapshotRef,
                    eventRef = eventRef,
                    grossRevenue = grossRevenue,
                    hoursSaved = hoursSaved,
                    swarmThroughput = swarmThroughput,
                    arenaScore = arenaScore,
                    activeWidgetsCount = activeWidgetsCount
                )
            } catch (e: FirebaseFirestoreException) {
                if (e.code != FirebaseFirestoreException.Code.PERMISSION_DENIED &&
                    e.code != FirebaseFirestoreException.Code.NOT_FOUND
                ) {
                    throw e
                }
                // Cold-start or remote deletion: sync cache with server existence once, then retry.
                refreshExistenceCaches(uid, cleanSessionId, cleanSnapId, sessionRef, snapshotRef)
                commitTelemetryBatch(
                    uid = uid,
                    cleanSessionId = cleanSessionId,
                    cleanSnapId = cleanSnapId,
                    cleanStatus = cleanStatus,
                    appVersion = appVersion,
                    event = event,
                    eventDocId = eventDocId,
                    sessionRef = sessionRef,
                    snapshotRef = snapshotRef,
                    eventRef = eventRef,
                    grossRevenue = grossRevenue,
                    hoursSaved = hoursSaved,
                    swarmThroughput = swarmThroughput,
                    arenaScore = arenaScore,
                    activeWidgetsCount = activeWidgetsCount
                )
            }
            Result.success(eventDocId ?: cleanSessionId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/$uid/telemetrySyncBatch")
            Result.failure(e)
        }
    }

    private suspend fun commitTelemetryBatch(
        uid: String,
        cleanSessionId: String,
        cleanSnapId: String,
        cleanStatus: String,
        appVersion: String,
        event: TelemetryEvent?,
        eventDocId: String?,
        sessionRef: DocumentReference,
        snapshotRef: DocumentReference,
        eventRef: DocumentReference?,
        grossRevenue: Double,
        hoursSaved: Double,
        swarmThroughput: Double,
        arenaScore: Double,
        activeWidgetsCount: Int
    ) {
        val batch = db.batch()
        val sessionKey = cacheKey(uid, cleanSessionId)
        val snapKey = cacheKey(uid, cleanSnapId)

        if (knownSessionKeys.contains(sessionKey)) {
            batch.update(sessionRef, sessionUpdatePayload(cleanStatus, appVersion))
        } else {
            batch.set(sessionRef, sessionCreatePayload(uid, cleanSessionId, cleanStatus, appVersion))
        }

        if (knownSnapshotKeys.contains(snapKey)) {
            batch.update(
                snapshotRef,
                snapshotUpdatePayload(
                    sessionId = cleanSessionId,
                    grossRevenue = grossRevenue,
                    hoursSaved = hoursSaved,
                    swarmThroughput = swarmThroughput,
                    arenaScore = arenaScore,
                    activeWidgetsCount = activeWidgetsCount
                )
            )
        } else {
            batch.set(
                snapshotRef,
                snapshotCreatePayload(
                    uid = uid,
                    snapshotId = cleanSnapId,
                    sessionId = cleanSessionId,
                    grossRevenue = grossRevenue,
                    hoursSaved = hoursSaved,
                    swarmThroughput = swarmThroughput,
                    arenaScore = arenaScore,
                    activeWidgetsCount = activeWidgetsCount
                )
            )
        }

        if (event != null && eventDocId != null && eventRef != null) {
            batch.set(eventRef, eventCreatePayload(uid, eventDocId, cleanSessionId, event))
        }

        batch.commit().await()
        knownSessionKeys.add(sessionKey)
        knownSnapshotKeys.add(snapKey)
    }

    private suspend fun refreshExistenceCaches(
        uid: String,
        cleanSessionId: String,
        cleanSnapId: String,
        sessionRef: DocumentReference,
        snapshotRef: DocumentReference
    ) = coroutineScope {
        val sessionCheck = async { sessionRef.get().await().exists() }
        val snapCheck = async { snapshotRef.get().await().exists() }
        if (sessionCheck.await()) knownSessionKeys.add(cacheKey(uid, cleanSessionId))
        else knownSessionKeys.remove(cacheKey(uid, cleanSessionId))
        if (snapCheck.await()) knownSnapshotKeys.add(cacheKey(uid, cleanSnapId))
        else knownSnapshotKeys.remove(cacheKey(uid, cleanSnapId))
    }

    /**
     * Registers this device session or refreshes its heartbeat status while preserving createdAt.
     * Avoids an extra read transaction on warm heartbeats.
     */
    suspend fun registerOrHeartbeatSession(
        status: String = STATUS_ONLINE,
        appVersion: String = DEFAULT_APP_VERSION
    ): Result<String> {
        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val cleanStatus = if (status in VALID_SESSION_STATUSES) status else STATUS_ONLINE
        val cleanSessionId = sanitizeDocumentId(localSessionId)
        val sessionKey = cacheKey(uid, cleanSessionId)
        val docRef = db.collection("users").document(uid)
            .collection("deviceSessions").document(cleanSessionId)

        return try {
            if (knownSessionKeys.contains(sessionKey)) {
                try {
                    docRef.update(sessionUpdatePayload(cleanStatus, appVersion)).await()
                    return Result.success(cleanSessionId)
                } catch (e: FirebaseFirestoreException) {
                    if (e.code != FirebaseFirestoreException.Code.NOT_FOUND) throw e
                    knownSessionKeys.remove(sessionKey)
                }
            }
            try {
                docRef.set(sessionCreatePayload(uid, cleanSessionId, cleanStatus, appVersion)).await()
                knownSessionKeys.add(sessionKey)
            } catch (e: FirebaseFirestoreException) {
                if (e.code != FirebaseFirestoreException.Code.PERMISSION_DENIED) throw e
                docRef.update(sessionUpdatePayload(cleanStatus, appVersion)).await()
                knownSessionKeys.add(sessionKey)
            }
            Result.success(cleanSessionId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    /**
     * Observes the most recent device sessions for the signed-in user (default limit 10).
     */
    fun observeDeviceSessions(limit: Long = DEFAULT_SESSIONS_LIMIT): Flow<List<FirestoreDeviceSession>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/deviceSessions"
        val ref = db.collection("users").document(uid)
            .collection("deviceSessions")
            .orderBy("lastHeartbeatAt", Query.Direction.DESCENDING)
            .limit(limit.coerceIn(1L, 50L))

        emitAll(
            ref.snapshots()
                .map { snapshot ->
                    snapshot.documents.map { doc ->
                        knownSessionKeys.add(cacheKey(uid, doc.id))
                        FirestoreDeviceSession.fromSnapshot(doc)
                    }
                }
                .catch { error ->
                    if (error is Exception && auth.currentUser?.uid == uid) {
                        handleFirestoreError(error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    /**
     * Observes device sessions filtered by status (backed by composite index: status ASC, lastHeartbeatAt DESC).
     */
    fun observeDeviceSessionsByStatus(
        status: String = STATUS_ONLINE,
        limit: Long = DEFAULT_SESSIONS_LIMIT
    ): Flow<List<FirestoreDeviceSession>> = flow {
        val uid = requireUserId()
        val cleanStatus = if (status in VALID_SESSION_STATUSES) status else STATUS_ONLINE
        val path = "users/$uid/deviceSessions"
        val ref = db.collection("users").document(uid)
            .collection("deviceSessions")
            .whereEqualTo("status", cleanStatus)
            .orderBy("lastHeartbeatAt", Query.Direction.DESCENDING)
            .limit(limit.coerceIn(1L, 50L))

        emitAll(
            ref.snapshots()
                .map { snapshot ->
                    snapshot.documents.map { doc ->
                        knownSessionKeys.add(cacheKey(uid, doc.id))
                        FirestoreDeviceSession.fromSnapshot(doc)
                    }
                }
                .catch { error ->
                    if (error is Exception && auth.currentUser?.uid == uid) {
                        handleFirestoreError(error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    /**
     * Publishes an immutable, append-only telemetry event stamped with the originating device session.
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

        return try {
            docRef.set(eventCreatePayload(uid, docId, sessionId, event)).await()
            Result.success(docId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    /**
     * Streams the latest telemetry events across sessions (default limit 30 matches UI retention cap).
     */
    fun observeTelemetryEvents(limit: Long = DEFAULT_EVENTS_LIMIT): Flow<List<FirestoreTelemetryEvent>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/telemetryEvents"
        val query = db.collection("users").document(uid)
            .collection("telemetryEvents")
            .orderBy("clientTimestampMs", Query.Direction.DESCENDING)
            .limit(limit.coerceIn(1L, 100L))

        emitAll(
            query.snapshots()
                .map { snapshot -> snapshot.documents.map { FirestoreTelemetryEvent.fromSnapshot(it) } }
                .catch { error ->
                    if (error is Exception && auth.currentUser?.uid == uid) {
                        handleFirestoreError(error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    /**
     * Streams telemetry events filtered by severity (backed by composite index: severity ASC, clientTimestampMs DESC).
     */
    fun observeTelemetryEventsBySeverity(
        severity: String,
        limit: Long = DEFAULT_EVENTS_LIMIT
    ): Flow<List<FirestoreTelemetryEvent>> = flow {
        val uid = requireUserId()
        val cleanSeverity = if (severity in VALID_SEVERITIES) severity else "INFO"
        val path = "users/$uid/telemetryEvents"
        val query = db.collection("users").document(uid)
            .collection("telemetryEvents")
            .whereEqualTo("severity", cleanSeverity)
            .orderBy("clientTimestampMs", Query.Direction.DESCENDING)
            .limit(limit.coerceIn(1L, 100L))

        emitAll(
            query.snapshots()
                .map { snapshot -> snapshot.documents.map { FirestoreTelemetryEvent.fromSnapshot(it) } }
                .catch { error ->
                    if (error is Exception && auth.currentUser?.uid == uid) {
                        handleFirestoreError(error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    /**
     * Cursor-paginates older telemetry events strictly before [beforeTimestampMs].
     */
    suspend fun loadOlderTelemetryEvents(
        beforeTimestampMs: Long,
        limit: Long = DEFAULT_EVENTS_LIMIT
    ): Result<List<FirestoreTelemetryEvent>> {
        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val query = db.collection("users").document(uid)
            .collection("telemetryEvents")
            .orderBy("clientTimestampMs", Query.Direction.DESCENDING)
            .startAfter(beforeTimestampMs)
            .limit(limit.coerceIn(1L, 100L))
        return try {
            val snap = query.get().await()
            Result.success(snap.documents.map { FirestoreTelemetryEvent.fromSnapshot(it) })
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, "users/$uid/telemetryEvents")
            Result.failure(e)
        }
    }

    /**
     * Reads a single telemetry event scoped strictly to the signed-in user.
     */
    suspend fun getOwnTelemetryEvent(eventId: String): Result<FirestoreTelemetryEvent?> {
        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        return getTelemetryEvent(uid, eventId)
    }

    /**
     * Reads a specific telemetry event by owner UID and ID (retained for cross-user rules tests).
     * Application callers should prefer [getOwnTelemetryEvent].
     */
    suspend fun getTelemetryEvent(ownerUid: String, eventId: String): Result<FirestoreTelemetryEvent?> {
        val cleanId = sanitizeDocumentId(eventId)
        val docRef = db.collection("users").document(ownerUid)
            .collection("telemetryEvents").document(cleanId)
        return try {
            val snap = docRef.get().await()
            Result.success(if (snap.exists()) FirestoreTelemetryEvent.fromSnapshot(snap) else null)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, docRef.path)
            Result.failure(e)
        }
    }

    /**
     * Publishes the latest aggregated live KPI metrics snapshot across sessions,
     * preserving createdAt without extra read transactions on warm updates.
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
        val snapKey = cacheKey(uid, cleanSnapId)
        val docRef = db.collection("users").document(uid)
            .collection("telemetrySnapshots").document(cleanSnapId)

        return try {
            if (knownSnapshotKeys.contains(snapKey)) {
                try {
                    docRef.update(
                        snapshotUpdatePayload(
                            sessionId = cleanSessionId,
                            grossRevenue = grossRevenue,
                            hoursSaved = hoursSaved,
                            swarmThroughput = swarmThroughput,
                            arenaScore = arenaScore,
                            activeWidgetsCount = activeWidgetsCount
                        )
                    ).await()
                    return Result.success(Unit)
                } catch (e: FirebaseFirestoreException) {
                    if (e.code != FirebaseFirestoreException.Code.NOT_FOUND) throw e
                    knownSnapshotKeys.remove(snapKey)
                }
            }
            try {
                docRef.set(
                    snapshotCreatePayload(
                        uid = uid,
                        snapshotId = cleanSnapId,
                        sessionId = cleanSessionId,
                        grossRevenue = grossRevenue,
                        hoursSaved = hoursSaved,
                        swarmThroughput = swarmThroughput,
                        arenaScore = arenaScore,
                        activeWidgetsCount = activeWidgetsCount
                    )
                ).await()
                knownSnapshotKeys.add(snapKey)
            } catch (e: FirebaseFirestoreException) {
                if (e.code != FirebaseFirestoreException.Code.PERMISSION_DENIED) throw e
                docRef.update(
                    snapshotUpdatePayload(
                        sessionId = cleanSessionId,
                        grossRevenue = grossRevenue,
                        hoursSaved = hoursSaved,
                        swarmThroughput = swarmThroughput,
                        arenaScore = arenaScore,
                        activeWidgetsCount = activeWidgetsCount
                    )
                ).await()
                knownSnapshotKeys.add(snapKey)
            }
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
                    if (snapshot.exists()) {
                        knownSnapshotKeys.add(cacheKey(uid, cleanSnapId))
                        FirestoreTelemetrySnapshot.fromSnapshot(snapshot)
                    } else {
                        knownSnapshotKeys.remove(cacheKey(uid, cleanSnapId))
                        null
                    }
                }
                .catch { error ->
                    if (error is Exception && auth.currentUser?.uid == uid) {
                        handleFirestoreError(error, OperationType.GET, docRef.path)
                    }
                    throw error
                }
        )
    }

    fun clearSessionCache() {
        knownSessionKeys.clear()
        knownSnapshotKeys.clear()
    }

    companion object {
        const val STATUS_ONLINE = "ONLINE"
        const val STATUS_BACKGROUND = "BACKGROUND"
        const val STATUS_OFFLINE = "OFFLINE"
        const val DEFAULT_SNAPSHOT_ID = "live_kpis"
        const val DEFAULT_APP_VERSION = "7.0"
        const val DEFAULT_SESSIONS_LIMIT = 10L
        const val DEFAULT_EVENTS_LIMIT = 30L
        private const val PREFS_NAME = "dashmetric_sync_session_prefs"
        private const val KEY_SESSION_ID = "device_session_id"
        private val VALID_SESSION_STATUSES = setOf(STATUS_ONLINE, STATUS_BACKGROUND, STATUS_OFFLINE)
        private val VALID_SEVERITIES = setOf("INFO", "YIELD", "SYNC", "AUDIT")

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

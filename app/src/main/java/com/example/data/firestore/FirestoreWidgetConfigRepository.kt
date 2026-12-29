package com.example.data.firestore

import android.content.Context
import com.example.R
import com.example.data.DashboardWidget
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.concurrent.ConcurrentHashMap

class FirestoreWidgetConfigRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) {
    // CRITICAL: Always initialize with R.string.firestore_database_id
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    // Tracks documents already known to exist in Firestore so updates preserve immutable createdAt
    // without spending an extra read-before-write transaction on every toggle/reorder.
    private val knownWidgetKeys = ConcurrentHashMap.newKeySet<String>()

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    private fun widgetCacheKey(uid: String, widgetId: String): String = "$uid:$widgetId"

    private fun sanitizeWidgetId(raw: String): String {
        return raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(100).ifBlank { "widget_item" }
    }

    private fun buildCreatePayload(widget: DashboardWidget, uid: String, orderOverride: Int = widget.order): Map<String, Any> {
        val cleanId = sanitizeWidgetId(widget.id)
        return mapOf(
            "widgetId" to cleanId,
            "title" to widget.title.trim().take(100).ifBlank { "Widget" },
            "subtitle" to widget.subtitle.trim().take(300),
            "category" to widget.category.name.take(100),
            "widgetType" to widget.widgetType.name.take(100),
            "isEnabled" to widget.isEnabled,
            "order" to orderOverride.coerceIn(0, MAX_ORDER_INDEX),
            "userId" to uid,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
    }

    private fun buildUpdatePayload(widget: DashboardWidget, orderOverride: Int = widget.order): Map<String, Any> {
        return mapOf(
            "title" to widget.title.trim().take(100).ifBlank { "Widget" },
            "subtitle" to widget.subtitle.trim().take(300),
            "category" to widget.category.name.take(100),
            "widgetType" to widget.widgetType.name.take(100),
            "isEnabled" to widget.isEnabled,
            "order" to orderOverride.coerceIn(0, MAX_ORDER_INDEX),
            "updatedAt" to FieldValue.serverTimestamp()
        )
    }

    /**
     * Observes the user's dashboard widget configurations ordered server-side and bounded to 100 docs.
     */
    fun observeWidgetConfigs(limit: Long = MAX_WIDGET_CONFIGS): Flow<List<FirestoreWidgetConfig>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/widgetConfigs"
        val query = db.collection("users").document(uid)
            .collection("widgetConfigs")
            .orderBy("order", Query.Direction.ASCENDING)
            .limit(limit.coerceIn(1L, MAX_WIDGET_CONFIGS))

        emitAll(
            query.snapshots()
                .map { snapshot ->
                    snapshot.documents.map { doc ->
                        knownWidgetKeys.add(widgetCacheKey(uid, doc.id))
                        FirestoreWidgetConfig.fromSnapshot(doc)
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
     * Observes only enabled widgets ordered server-side (backed by composite index: isEnabled ASC, order ASC).
     */
    fun observeEnabledWidgetConfigs(limit: Long = MAX_WIDGET_CONFIGS): Flow<List<FirestoreWidgetConfig>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/widgetConfigs"
        val query = db.collection("users").document(uid)
            .collection("widgetConfigs")
            .whereEqualTo("isEnabled", true)
            .orderBy("order", Query.Direction.ASCENDING)
            .limit(limit.coerceIn(1L, MAX_WIDGET_CONFIGS))

        emitAll(
            query.snapshots()
                .map { snapshot ->
                    snapshot.documents.map { doc ->
                        knownWidgetKeys.add(widgetCacheKey(uid, doc.id))
                        FirestoreWidgetConfig.fromSnapshot(doc)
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
     * Saves or updates a single widget configuration while keeping createdAt immutable.
     */
    suspend fun saveWidgetConfig(widget: DashboardWidget) {
        val uid = requireUserId()
        val cleanId = sanitizeWidgetId(widget.id)
        val cacheKey = widgetCacheKey(uid, cleanId)
        val docRef = db.collection("users").document(uid).collection("widgetConfigs").document(cleanId)

        try {
            if (knownWidgetKeys.contains(cacheKey)) {
                try {
                    docRef.update(buildUpdatePayload(widget)).await()
                    return
                } catch (e: FirebaseFirestoreException) {
                    if (e.code != FirebaseFirestoreException.Code.NOT_FOUND) throw e
                    knownWidgetKeys.remove(cacheKey)
                }
            }

            try {
                docRef.set(buildCreatePayload(widget, uid)).await()
                knownWidgetKeys.add(cacheKey)
            } catch (e: FirebaseFirestoreException) {
                if (e.code != FirebaseFirestoreException.Code.PERMISSION_DENIED) throw e
                // Document may already exist from another device or cold start; retry once as update.
                docRef.update(buildUpdatePayload(widget)).await()
                knownWidgetKeys.add(cacheKey)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            throw e
        }
    }

    /**
     * Partially updates only isEnabled and updatedAt on a single widget document.
     */
    suspend fun updateWidgetEnabled(widgetId: String, isEnabled: Boolean) {
        val uid = requireUserId()
        val cleanId = sanitizeWidgetId(widgetId)
        val docRef = db.collection("users").document(uid).collection("widgetConfigs").document(cleanId)
        try {
            docRef.update(
                mapOf(
                    "isEnabled" to isEnabled,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            knownWidgetKeys.add(widgetCacheKey(uid, cleanId))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            throw e
        }
    }

    /**
     * Atomically updates order indices for only the affected subset of widgets (e.g., 2 swapped cards).
     */
    suspend fun updateWidgetOrders(ordersByWidgetId: Map<String, Int>) {
        if (ordersByWidgetId.isEmpty()) return
        val uid = requireUserId()
        val collectionRef = db.collection("users").document(uid).collection("widgetConfigs")

        try {
            ordersByWidgetId.entries.chunked(MAX_BATCH_OPS).forEach { chunk ->
                val batch = db.batch()
                chunk.forEach { (rawId, order) ->
                    val cleanId = sanitizeWidgetId(rawId)
                    batch.update(
                        collectionRef.document(cleanId),
                        mapOf(
                            "order" to order.coerceIn(0, MAX_ORDER_INDEX),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                batch.commit().await()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/$uid/widgetConfigs/reorderBatch")
            throw e
        }
    }

    /**
     * Saves all widget configurations using chunked atomic batch writes (<= 450 ops per batch),
     * preserving createdAt immutability on existing documents.
     */
    suspend fun saveAllWidgetConfigs(widgets: List<DashboardWidget>) {
        if (widgets.isEmpty()) return
        val uid = requireUserId()
        val collectionRef = db.collection("users").document(uid).collection("widgetConfigs")

        try {
            val indexed = widgets.mapIndexed { index, widget -> index to widget }
            indexed.chunked(MAX_BATCH_OPS).forEach { chunk ->
                try {
                    commitWidgetChunk(collectionRef, uid, chunk)
                } catch (e: FirebaseFirestoreException) {
                    if (e.code != FirebaseFirestoreException.Code.PERMISSION_DENIED &&
                        e.code != FirebaseFirestoreException.Code.NOT_FOUND
                    ) {
                        throw e
                    }
                    // Refresh server existence once and retry the chunk so createdAt stays immutable.
                    refreshKnownWidgetIds(collectionRef, uid)
                    commitWidgetChunk(collectionRef, uid, chunk)
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/$uid/widgetConfigs/batch")
            throw e
        }
    }

    private suspend fun commitWidgetChunk(
        collectionRef: com.google.firebase.firestore.CollectionReference,
        uid: String,
        chunk: List<Pair<Int, DashboardWidget>>
    ) {
        val batch = db.batch()
        val newlyCreatedKeys = mutableListOf<String>()
        chunk.forEach { (index, widget) ->
            val cleanId = sanitizeWidgetId(widget.id)
            val cacheKey = widgetCacheKey(uid, cleanId)
            val docRef = collectionRef.document(cleanId)
            if (knownWidgetKeys.contains(cacheKey)) {
                batch.update(docRef, buildUpdatePayload(widget, orderOverride = index))
            } else {
                batch.set(docRef, buildCreatePayload(widget, uid, orderOverride = index))
                newlyCreatedKeys.add(cacheKey)
            }
        }
        batch.commit().await()
        knownWidgetKeys.addAll(newlyCreatedKeys)
    }

    private suspend fun refreshKnownWidgetIds(
        collectionRef: com.google.firebase.firestore.CollectionReference,
        uid: String
    ) {
        val snapshot = collectionRef
            .orderBy("order", Query.Direction.ASCENDING)
            .limit(MAX_WIDGET_CONFIGS)
            .get()
            .await()
        val prefix = "$uid:"
        knownWidgetKeys.removeIf { it.startsWith(prefix) }
        snapshot.documents.forEach { doc ->
            knownWidgetKeys.add(widgetCacheKey(uid, doc.id))
        }
    }

    /**
     * Initializes default widget configurations in Firestore for a new user.
     */
    suspend fun seedDefaultConfigsIfEmpty(defaultWidgets: List<DashboardWidget>) {
        val uid = requireUserId()
        val collectionRef = db.collection("users").document(uid).collection("widgetConfigs")
        try {
            val existing = collectionRef.limit(1).get().await()
            if (existing.isEmpty) {
                saveAllWidgetConfigs(defaultWidgets)
            } else {
                existing.documents.forEach { doc ->
                    knownWidgetKeys.add(widgetCacheKey(uid, doc.id))
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, collectionRef.path)
            throw e
        }
    }

    fun clearSessionCache() {
        knownWidgetKeys.clear()
    }

    companion object {
        const val MAX_WIDGET_CONFIGS = 100L
        const val MAX_ORDER_INDEX = 100
        private const val MAX_BATCH_OPS = 450
    }
}

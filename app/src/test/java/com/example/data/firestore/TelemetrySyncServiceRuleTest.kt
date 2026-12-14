package com.example.data.firestore

import com.example.base.FirestoreEmulatorTestBase
import com.example.data.TelemetryEvent
import com.example.data.TelemetrySeverity
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.UUID

class TelemetrySyncServiceRuleTest : FirestoreEmulatorTestBase() {

    private fun unwrapFirestoreError(t: Throwable): FirebaseFirestoreException? {
        var cur: Throwable? = t
        while (cur != null) {
            if (cur is FirebaseFirestoreException) return cur
            cur = cur.cause
        }
        return null
    }

    @Test
    fun multiDeviceSessions_syncTelemetryEventsAndSnapshotsInRealTime() = runBlocking {
        val uid = signInTestUser(ALICE_EMAIL)

        val sessionA = "sess_alpha_${UUID.randomUUID().toString().take(8)}"
        val sessionB = "sess_beta_${UUID.randomUUID().toString().take(8)}"

        val serviceA = FirestoreTelemetrySyncService(
            db = firestore,
            auth = auth,
            localSessionId = sessionA,
            localDeviceName = "Pixel 9 Pro"
        )
        val serviceB = FirestoreTelemetrySyncService(
            db = firestore,
            auth = auth,
            localSessionId = sessionB,
            localDeviceName = "Galaxy Tab S10"
        )

        val regA = withTimeout(OP_TIMEOUT_MS) { serviceA.registerOrHeartbeatSession("ONLINE") }
        val regB = withTimeout(OP_TIMEOUT_MS) { serviceB.registerOrHeartbeatSession("ONLINE") }
        assertTrue(regA.isSuccess)
        assertTrue(regB.isSuccess)

        val sessions = withTimeout(FLOW_TIMEOUT_MS) {
            serviceB.observeDeviceSessions().first { list ->
                list.any { it.sessionId == sessionA } && list.any { it.sessionId == sessionB }
            }
        }
        assertEquals(uid, sessions.first { it.sessionId == sessionA }.userId)

        val eventId = "evt_${UUID.randomUUID().toString().take(10)}"
        val event = TelemetryEvent(
            id = eventId,
            timestamp = System.currentTimeMillis(),
            timeLabel = "03:35:10",
            pillarId = "pillar_sync",
            nodeName = "SwarmRouter",
            message = "Multi-session sync telemetry pulse",
            deltaImpact = "+19.4 ops/s",
            severity = TelemetrySeverity.SYNC
        )

        val pubResult = withTimeout(OP_TIMEOUT_MS) { serviceA.publishTelemetryEvent(event) }
        assertTrue(pubResult.isSuccess)

        // Device Session B observes event published by Device Session A
        val remoteEvents = withTimeout(FLOW_TIMEOUT_MS) {
            serviceB.observeTelemetryEvents().first { list -> list.any { it.eventId == eventId } }
        }
        val observed = remoteEvents.first { it.eventId == eventId }
        assertEquals(sessionA, observed.sourceSessionId)
        assertEquals("Pixel 9 Pro", observed.deviceLabel)
        assertEquals("Multi-session sync telemetry pulse", observed.message)

        // Session A publishes live KPI snapshot, Session B observes it
        val snapId = "snap_${UUID.randomUUID().toString().take(8)}"
        val snapRes = withTimeout(OP_TIMEOUT_MS) {
            serviceA.publishTelemetrySnapshot(
                grossRevenue = 152400.0,
                hoursSaved = 44.5,
                swarmThroughput = 92.8,
                arenaScore = 97.1,
                activeWidgetsCount = 9,
                snapshotId = snapId
            )
        }
        assertTrue(snapRes.isSuccess)

        val observedSnap = withTimeout(FLOW_TIMEOUT_MS) {
            serviceB.observeTelemetrySnapshot(snapId).first { it != null }
        }
        assertNotNull(observedSnap)
        assertEquals(sessionA, observedSnap?.sourceSessionId)
        assertEquals(97.1, observedSnap?.arenaScore ?: 0.0, 0.01)
    }

    @Test
    fun telemetrySync_unauthenticatedUser_isRejected() = runBlocking {
        auth.signOut()
        val service = FirestoreTelemetrySyncService(
            db = firestore,
            auth = auth,
            localSessionId = "sess_unauth",
            localDeviceName = "Unauth Device"
        )

        val res = withTimeout(OP_TIMEOUT_MS) { service.registerOrHeartbeatSession("ONLINE") }
        assertTrue(res.isFailure)

        var failed = false
        try {
            withTimeout(FLOW_TIMEOUT_MS) { service.observeTelemetryEvents().first() }
        } catch (_: IllegalStateException) {
            failed = true
        }
        assertTrue("Expected unauthenticated observer failure", failed)
    }

    @Test
    fun telemetrySync_crossUserAccess_failsWithPermissionDenied() = runBlocking {
        val aliceUid = signInTestUser(ALICE_EMAIL)
        val aliceService = FirestoreTelemetrySyncService(
            db = firestore,
            auth = auth,
            localSessionId = "sess_alice",
            localDeviceName = "Alice Pixel"
        )
        val eventId = "evt_private_${UUID.randomUUID().toString().take(8)}"
        val pub = withTimeout(OP_TIMEOUT_MS) {
            aliceService.publishTelemetryEvent(
                TelemetryEvent(
                    id = eventId,
                    timestamp = System.currentTimeMillis(),
                    timeLabel = "03:36:00",
                    pillarId = "pillar_sec",
                    nodeName = "VaultNode",
                    message = "Alice private telemetry",
                    deltaImpact = "+1.0%",
                    severity = TelemetrySeverity.AUDIT
                )
            )
        }
        assertTrue(pub.isSuccess)

        // Switch to Bob and verify PERMISSION_DENIED on reading Alice's event
        signInTestUser(BOB_EMAIL)
        val bobService = FirestoreTelemetrySyncService(
            db = firestore,
            auth = auth,
            localSessionId = "sess_bob",
            localDeviceName = "Bob Tablet"
        )
        val readRes = withTimeout(OP_TIMEOUT_MS) { bobService.getTelemetryEvent(aliceUid, eventId) }
        assertTrue(readRes.isFailure)
        val fsEx = unwrapFirestoreError(readRes.exceptionOrNull()!!)
        assertNotNull(fsEx)
        assertEquals(FirebaseFirestoreException.Code.PERMISSION_DENIED, fsEx?.code)
    }

    @Test
    fun viewModel_attachTelemetrySyncService_receivesRemoteSessionTelemetry() = runBlocking {
        signInTestUser(ALICE_EMAIL)
        val localSession = "sess_vm_local_${UUID.randomUUID().toString().take(8)}"
        val peerSession = "sess_vm_peer_${UUID.randomUUID().toString().take(8)}"

        val localService = FirestoreTelemetrySyncService(
            db = firestore,
            auth = auth,
            localSessionId = localSession,
            localDeviceName = "Local Workstation"
        )
        val peerService = FirestoreTelemetrySyncService(
            db = firestore,
            auth = auth,
            localSessionId = peerSession,
            localDeviceName = "Peer Field Tablet"
        )

        withTimeout(OP_TIMEOUT_MS) { peerService.registerOrHeartbeatSession("ONLINE") }
        val peerEventId = "evt_vm_peer_${UUID.randomUUID().toString().take(8)}"
        withTimeout(OP_TIMEOUT_MS) {
            peerService.publishTelemetryEvent(
                TelemetryEvent(
                    id = peerEventId,
                    timestamp = System.currentTimeMillis() + 5000L,
                    timeLabel = "03:40:00",
                    pillarId = "pillar_mesh",
                    nodeName = "EdgeMesh",
                    message = "Peer tablet synced telemetry event",
                    deltaImpact = "+33.0 req/s",
                    severity = TelemetrySeverity.SYNC
                )
            )
        }

        val vm = com.example.ui.NexusDashboardViewModel()
        vm.stopTimersForTesting()
        vm.attachTelemetrySyncService(localService)

        try {
            val synced = withTimeout(FLOW_TIMEOUT_MS) {
                vm.uiState.first { state ->
                    state.localSessionId == localSession &&
                        state.syncedDeviceSessions.any { it.sessionId == peerSession } &&
                        state.telemetryFeed.any { it.id == peerEventId }
                }
            }
            assertTrue(synced.syncedTelemetryEventsCount >= 1)
            assertTrue(synced.telemetryFeed.any { it.message == "Peer tablet synced telemetry event" })
        } finally {
            vm.stopTimersForTesting()
        }
    }

    private companion object {
        const val ALICE_EMAIL = "alice.telemetry@test.com"
        const val BOB_EMAIL = "bob.telemetry@test.com"
        const val OP_TIMEOUT_MS = 5000L
        const val FLOW_TIMEOUT_MS = 5000L
    }
}

package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.example.data.DatabaseSyncState
import com.example.data.firestore.FirestoreDeviceSession
import com.example.ui.components.SyncDetailsDialog
import com.example.ui.theme.MyApplicationTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SyncDetailsDialogUiTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun syncDetailsDialog_displaysMultiSessionTelemetryAndTriggersForceSync() {
        var syncTriggered = false
        val sessions = listOf(
            FirestoreDeviceSession(
                sessionId = "sess_pixel9_a1",
                deviceName = "Pixel 9 Pro",
                platform = "android",
                status = "ONLINE"
            ),
            FirestoreDeviceSession(
                sessionId = "sess_tab_s10",
                deviceName = "Galaxy Tab S10",
                platform = "android",
                status = "BACKGROUND"
            )
        )

        composeTestRule.setContent {
            MyApplicationTheme {
                SyncDetailsDialog(
                    syncState = DatabaseSyncState.SYNCED,
                    lastSyncTimestamp = System.currentTimeMillis(),
                    roomRecordsCount = 42,
                    currentUserEmail = "operator@dashmetric.io",
                    localSessionId = "sess_pixel9_a1",
                    syncedDeviceSessions = sessions,
                    syncedTelemetryEventsCount = 14,
                    lastTelemetryPushSource = "Galaxy Tab S10 (sess_tab_s)",
                    onForceSync = { syncTriggered = true },
                    onDismiss = {}
                )
            }
        }

        composeTestRule.onNodeWithTag("sync_details_dialog").assertIsDisplayed()
        composeTestRule.onNodeWithText("MULTI-SESSION TELEMETRY SYNC").assertIsDisplayed()
        composeTestRule.onNodeWithText("Firestore Named DB (14 events)").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("SYNCED DEVICE SESSIONS (2)").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Pixel 9 Pro (This Device)").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Galaxy Tab S10").performScrollTo().assertIsDisplayed()

        composeTestRule.onNodeWithTag("force_sync_button").performScrollTo().performClick()
        assertTrue("Expected force sync callback to invoke", syncTriggered)
    }
}

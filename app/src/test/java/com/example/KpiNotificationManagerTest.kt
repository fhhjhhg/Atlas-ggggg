package com.example

import android.Manifest
import android.app.Application
import android.app.Notification
import android.app.NotificationManager
import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.core.app.NotificationManagerCompat
import androidx.test.core.app.ApplicationProvider
import com.example.data.AlertSeverity
import com.example.data.MetricThresholdRule
import com.example.data.ThresholdCondition
import com.example.data.TriggeredThresholdAlert
import com.example.notifications.KpiThresholdNotificationHelper
import com.example.ui.NexusDashboardViewModel
import com.example.ui.components.ThresholdAlertsDialog
import com.example.ui.theme.MyApplicationTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class KpiNotificationManagerTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `ensureNotificationChannels registers critical and warning channels`() {
        val context = ApplicationProvider.getApplicationContext<Application>()
        KpiThresholdNotificationHelper.ensureNotificationChannels(context)

        val compatManager = NotificationManagerCompat.from(context)
        val criticalChannel = compatManager.getNotificationChannel(KpiThresholdNotificationHelper.CHANNEL_KPI_CRITICAL)
        val warningChannel = compatManager.getNotificationChannel(KpiThresholdNotificationHelper.CHANNEL_KPI_WARNINGS)

        assertNotNull(criticalChannel)
        assertNotNull(warningChannel)
        assertEquals(NotificationManagerCompat.IMPORTANCE_HIGH, criticalChannel?.importance)
        assertEquals(NotificationManagerCompat.IMPORTANCE_DEFAULT, warningChannel?.importance)
    }

    @Test
    fun `dispatchThresholdAlert posts notification via NotificationManagerCompat when permitted`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        Shadows.shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)

        val alert = TriggeredThresholdAlert(
            id = "breach-cpu-1",
            ruleId = "rule-cpu",
            metricName = "Edge Node CPU Load",
            currentValue = 94.5,
            thresholdValue = 85.0,
            unit = "%",
            severity = AlertSeverity.CRITICAL,
            message = "Critical KPI Breach: Edge Node CPU Load = 94.50 % (> 85.00 %)"
        )

        val posted = KpiThresholdNotificationHelper.dispatchThresholdAlert(app, alert)
        assertTrue(posted)

        val systemNm = app.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val notifications = Shadows.shadowOf(systemNm).allNotifications
        assertTrue(notifications.isNotEmpty())

        val latest = notifications.last()
        val title = latest.extras.getString(Notification.EXTRA_TITLE) ?: ""
        val text = latest.extras.getString(Notification.EXTRA_TEXT) ?: ""
        assertTrue(title.contains("Edge Node CPU Load"))
        assertTrue(text.contains("94.50 %"))
    }

    @Test
    fun `dispatchThresholdAlert returns false cleanly when POST_NOTIFICATIONS is denied`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        Shadows.shadowOf(app).denyPermissions(Manifest.permission.POST_NOTIFICATIONS)

        val alert = TriggeredThresholdAlert(
            id = "breach-denied",
            ruleId = "rule-latency",
            metricName = "WebSocket Latency",
            currentValue = 160.0,
            thresholdValue = 120.0,
            unit = "ms",
            severity = AlertSeverity.WARNING,
            message = "Warning KPI Breach: WebSocket Latency = 160.00 ms"
        )

        val posted = KpiThresholdNotificationHelper.dispatchThresholdAlert(app, alert)
        assertFalse(posted)
    }

    @Test
    fun `evaluateRulesAgainstKpis detects greater than and less than breaches only for enabled rules`() {
        val rules = listOf(
            MetricThresholdRule("r1", "Edge Node CPU Load", ThresholdCondition.GREATER_THAN, 85.0, "%", AlertSeverity.CRITICAL, isEnabled = true),
            MetricThresholdRule("r2", "Coliving Occupancy Rate", ThresholdCondition.LESS_THAN, 85.0, "%", AlertSeverity.WARNING, isEnabled = true),
            MetricThresholdRule("r3", "Disabled Metric", ThresholdCondition.GREATER_THAN, 10.0, "x", AlertSeverity.INFO, isEnabled = false)
        )

        val readings = mapOf(
            "Edge Node CPU Load" to 92.3,
            "Coliving Occupancy Rate" to 78.0,
            "Disabled Metric" to 99.0
        )

        val breaches = KpiThresholdNotificationHelper.evaluateRulesAgainstKpis(rules, readings, nowMillis = 123456L)
        assertEquals(2, breaches.size)
        assertEquals("r1", breaches[0].ruleId)
        assertEquals("r2", breaches[1].ruleId)
    }

    @Test
    fun `viewModel evaluateKpiThresholdsAndNotify posts local notifications on breaches`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        Shadows.shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)

        val vm = NexusDashboardViewModel()
        vm.stopTimersForTesting()
        vm.refreshNotificationPermissionStatus(app)
        assertTrue(vm.uiState.value.notificationPermissionGranted)

        val initialCount = vm.uiState.value.triggeredAlerts.size
        val breaches = vm.evaluateKpiThresholdsAndNotify(
            context = app,
            customReadings = mapOf(
                "Edge Node CPU Load" to 96.4,
                "DSCR Debt Coverage" to 2.1
            )
        )

        assertTrue(breaches.size >= 2)
        assertEquals(initialCount + breaches.size, vm.uiState.value.triggeredAlerts.size)
        val systemNm = app.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        assertTrue(Shadows.shadowOf(systemNm).allNotifications.isNotEmpty())
    }

    @Test
    fun `thresholdAlertsDialog renders local notification controls and triggers scan`() {
        val vm = NexusDashboardViewModel()
        vm.stopTimersForTesting()
        var requestedPermission = false
        var scannedAll = false

        composeTestRule.setContent {
            MyApplicationTheme {
                ThresholdAlertsDialog(
                    rules = vm.uiState.value.thresholdRules,
                    alerts = vm.uiState.value.triggeredAlerts,
                    onToggleRule = { vm.toggleThresholdRule(it) },
                    onTriggerTestFcm = { vm.triggerSimulatedFcmAlert(it) },
                    onDismiss = {},
                    localNotificationsEnabled = vm.uiState.value.localNotificationsEnabled,
                    hasNotificationPermission = false,
                    onRequestNotificationPermission = { requestedPermission = true },
                    onToggleLocalNotifications = { vm.toggleLocalNotifications(it) },
                    onScanAllKpisNow = { scannedAll = true }
                )
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("local_notification_control_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("switch_local_notifications").assertIsDisplayed()
        composeTestRule.onNodeWithTag("btn_request_notification_permission").performClick()
        assertTrue(requestedPermission)

        composeTestRule.onNodeWithTag("btn_scan_kpi_thresholds").performClick()
        assertTrue(scannedAll)
    }
}

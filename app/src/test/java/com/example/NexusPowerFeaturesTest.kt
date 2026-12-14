package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.AlertSeverity
import com.example.data.DashboardTemplate
import com.example.data.DatabaseSyncState
import com.example.data.MetricHistoryPoint
import com.example.data.MetricThresholdRule
import com.example.data.ThresholdCondition
import com.example.data.TrendDirection
import com.example.data.WidgetType
import com.example.data.WorkspaceType
import com.example.ui.NexusDashboardViewModel
import com.example.util.LinearRegressionCalculator
import com.example.util.PdfReportGenerator
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class NexusPowerFeaturesTest {

    @Test
    fun testLinearRegressionCalculator() {
        val now = System.currentTimeMillis()
        val historicalPoints = (0 until 5).map { idx ->
            MetricHistoryPoint(
                index = idx,
                timestamp = now + (idx * 60000L),
                timeLabel = "T+$idx",
                metricValue = 100.0 + (idx * 20.0)
            )
        }

        val forecast = LinearRegressionCalculator.calculateForecast(
            metricName = "Compounding Yield",
            historicalData = historicalPoints,
            forecastStepsCount = 5
        )

        // Points are (0,100), (1,120), (2,140), (3,160), (4,180) -> slope = 20.0, intercept = 100.0, R2 = 1.0
        assertEquals(20.0, forecast.slope, 0.01)
        assertEquals(100.0, forecast.intercept, 0.01)
        assertEquals(1.0, forecast.rSquared, 0.01)
        assertEquals(TrendDirection.BULLISH, forecast.trendDirection)
        assertEquals(5, forecast.forecastedPoints.size)

        // Step 1 forecast -> 100 + 20 * 5 = 200.0
        val firstProjected = forecast.forecastedPoints.first()
        assertEquals(200.0, firstProjected.predictedValue, 0.1)
        assertTrue(firstProjected.upperConfidenceBound >= firstProjected.predictedValue)
        assertTrue(firstProjected.lowerConfidenceBound <= firstProjected.predictedValue)
    }

    @Test
    fun testPdfReportGenerator() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val vm = NexusDashboardViewModel()
        vm.stopTimersForTesting()

        val reportResult = PdfReportGenerator.generateDashboardReport(
            context = context,
            state = vm.uiState.value
        )

        assertTrue(reportResult.isSuccess)
        val report = reportResult.getOrThrow()
        assertNotNull(report)
        assertTrue(report.fileSizeBytes > 0)
        assertTrue(report.absoluteFilePath.endsWith(".pdf"))
        assertTrue(report.fileName.endsWith(".pdf"))
    }

    @Test
    fun testDashboardTemplatesApplication() = runTest {
        val vm = NexusDashboardViewModel()
        vm.stopTimersForTesting()

        // Apply ANALYST template
        vm.applyDashboardTemplate(DashboardTemplate.ANALYST)
        val analystState = vm.uiState.value
        val enabledWidgets = analystState.widgets.filter { it.isEnabled }.map { it.widgetType }

        assertTrue(enabledWidgets.contains(WidgetType.METRIC_FORECASTING))
        assertTrue(enabledWidgets.contains(WidgetType.EXECUTIVE_METRICS))
        assertTrue(enabledWidgets.contains(WidgetType.COMPOUNDING_CHART))

        // Apply DEVELOPER template
        vm.applyDashboardTemplate(DashboardTemplate.DEVELOPER)
        val devState = vm.uiState.value
        val devWidgets = devState.widgets.filter { it.isEnabled }.map { it.widgetType }

        assertTrue(devWidgets.contains(WidgetType.LIVE_TELEMETRY))
        assertTrue(devWidgets.contains(WidgetType.AGENTIC_ENCLAVE))
        assertTrue(devWidgets.contains(WidgetType.SCIENTIFIC_PROVER))
    }

    @Test
    fun testFcmThresholdAlertsTrigger() = runTest {
        val vm = NexusDashboardViewModel()
        vm.stopTimersForTesting()

        val rule = MetricThresholdRule(
            id = "test-rule-cpu",
            metricName = "Cluster CPU",
            condition = ThresholdCondition.GREATER_THAN,
            thresholdValue = 90.0,
            unit = "%",
            severity = AlertSeverity.CRITICAL,
            fcmTopic = "test_topic"
        )

        val initialAlertsCount = vm.uiState.value.triggeredAlerts.size
        vm.triggerSimulatedFcmAlert(rule)

        val updatedState = vm.uiState.value
        assertEquals(initialAlertsCount + 1, updatedState.triggeredAlerts.size)
        assertNotNull(updatedState.lastFcmAlertBanner)
        assertTrue(updatedState.lastFcmAlertBanner!!.contains("Cluster CPU"))
    }

    @Test
    fun testWidgetStoreInstallation() = runTest {
        val vm = NexusDashboardViewModel()
        vm.stopTimersForTesting()

        val storeWidget = vm.uiState.value.storeWidgets.first()
        vm.installStoreWidget(storeWidget.id)

        val updated = vm.uiState.value
        val installed = updated.storeWidgets.first { it.id == storeWidget.id }
        assertTrue(installed.isInstalled)
        assertTrue(updated.widgets.any { it.widgetType == storeWidget.targetWidgetType && it.isEnabled })
    }

    @Test
    fun testWorkspacesAndVoiceCommands() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val vm = NexusDashboardViewModel()
        vm.stopTimersForTesting()

        // Workspaces filtering
        vm.setWorkspace(WorkspaceType.EXECUTIVE)
        assertEquals(WorkspaceType.EXECUTIVE, vm.uiState.value.currentWorkspace)

        // Voice Command execution
        vm.executeVoiceCommand("open customize widgets", context)
        assertTrue(vm.uiState.value.isCustomizerOpen)

        // Demo Mode toggle
        vm.toggleDemoMode()
        assertTrue(vm.uiState.value.isDemoModeActive)
        vm.toggleDemoMode()
        org.junit.Assert.assertFalse(vm.uiState.value.isDemoModeActive)
    }

    @Test
    fun testDatabaseSyncState() = runTest {
        val vm = NexusDashboardViewModel()
        vm.stopTimersForTesting()

        assertEquals(DatabaseSyncState.SYNCED, vm.uiState.value.databaseSyncState)
        assertEquals(42, vm.uiState.value.roomRecordsCount)
    }

    @Test
    fun testBiometricSecurityLifecycle() = runTest {
        val vm = NexusDashboardViewModel()
        vm.stopTimersForTesting()

        // 1. Initial State: Protected by biometrics and initially locked
        assertTrue(vm.uiState.value.biometricSecurity.isBiometricSecurityEnabled)
        assertEquals(com.example.data.BiometricAuthState.LOCKED, vm.uiState.value.biometricSecurity.authState)
        assertTrue(vm.uiState.value.isLockedByBiometrics)

        // 2. Hardware Status Probe
        val context = ApplicationProvider.getApplicationContext<Context>()
        val hardwareStatus = com.example.util.BiometricAuthHelper.checkHardwareStatus(context)
        vm.updateBiometricHardwareStatus(hardwareStatus)
        assertNotNull(vm.uiState.value.biometricSecurity.hardwareStatus)

        // 3. Biometric Prompt Success Callback
        vm.onBiometricAuthSuccess("Fingerprint verified in automated test")
        org.junit.Assert.assertFalse(vm.uiState.value.isLockedByBiometrics)
        assertEquals(com.example.data.BiometricAuthState.AUTHENTICATED, vm.uiState.value.biometricSecurity.authState)
        assertTrue(vm.uiState.value.biometricSecurity.biometricAuditLog.any { it.eventType == "BIOMETRIC_AUTH_SUCCESS" })

        // 4. Lock Dashboard Now
        vm.lockDashboardNow()
        assertTrue(vm.uiState.value.isLockedByBiometrics)
        assertEquals(com.example.data.BiometricAuthState.LOCKED, vm.uiState.value.biometricSecurity.authState)

        // 5. Biometric Failure & Error Handling
        vm.onBiometricAuthFailed()
        assertEquals(1, vm.uiState.value.biometricSecurity.failedAttemptsCount)
        assertNotNull(vm.uiState.value.biometricSecurity.lastAuthErrorMessage)

        // 6. Workstation Fallback PIN Verification
        val wrongPinSuccess = vm.unlockWithFallbackPin("9999")
        org.junit.Assert.assertFalse(wrongPinSuccess)
        assertTrue(vm.uiState.value.isLockedByBiometrics)

        val correctPinSuccess = vm.unlockWithFallbackPin("2026")
        assertTrue(correctPinSuccess)
        org.junit.Assert.assertFalse(vm.uiState.value.isLockedByBiometrics)
        assertEquals(com.example.data.BiometricAuthState.AUTHENTICATED, vm.uiState.value.biometricSecurity.authState)

        // 7. Dialog and Configuration Toggles
        vm.openBiometricSettingsDialog()
        assertTrue(vm.uiState.value.isBiometricSettingsDialogOpen)
        vm.dismissBiometricSettingsDialog()
        org.junit.Assert.assertFalse(vm.uiState.value.isBiometricSettingsDialogOpen)

        vm.toggleMaskFinancialsWhenLocked(false)
        org.junit.Assert.assertFalse(vm.uiState.value.biometricSecurity.maskSensitiveFinancialsWhenLocked)

        vm.toggleBiometricSecurityEnabled(false)
        org.junit.Assert.assertFalse(vm.uiState.value.biometricSecurity.isBiometricSecurityEnabled)
        org.junit.Assert.assertFalse(vm.uiState.value.isLockedByBiometrics)
    }
}

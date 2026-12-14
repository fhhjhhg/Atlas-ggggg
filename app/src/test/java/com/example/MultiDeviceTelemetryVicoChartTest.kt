package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.example.data.MultiDeviceTelemetryAggregator
import com.example.data.TelemetryChartMetric
import com.example.data.TelemetryChartWindow
import com.example.data.TelemetryEvent
import com.example.data.TelemetrySeverity
import com.example.data.firestore.FirestoreDeviceSession
import com.example.ui.NexusDashboardViewModel
import com.example.ui.components.MultiDeviceTelemetryVicoChart
import com.example.ui.theme.MyApplicationTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class MultiDeviceTelemetryVicoChartTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `aggregator builds distinct device series from connected Firestore sessions`() {
        val now = System.currentTimeMillis()
        val sessions = listOf(
            FirestoreDeviceSession(
                id = "sess_pixel",
                sessionId = "sess_pixel",
                deviceName = "Pixel 9 Pro",
                platform = "android",
                status = "ONLINE"
            ),
            FirestoreDeviceSession(
                id = "sess_tablet",
                sessionId = "sess_tablet",
                deviceName = "Galaxy Tab Ultra",
                platform = "android",
                status = "BACKGROUND"
            )
        )
        val events = listOf(
            TelemetryEvent(
                id = "e1",
                timestamp = now - 2000L,
                timeLabel = "12:00:00",
                pillarId = "P1",
                nodeName = "Pixel 9 Pro",
                message = "Edge inference pulse",
                deltaImpact = "+$12",
                severity = TelemetrySeverity.YIELD
            ),
            TelemetryEvent(
                id = "e2",
                timestamp = now - 1000L,
                timeLabel = "12:00:01",
                pillarId = "P7",
                nodeName = "Galaxy Tab Ultra",
                message = "Background telemetry sync",
                deltaImpact = "SYNC",
                severity = TelemetrySeverity.SYNC
            )
        )

        val history = MultiDeviceTelemetryAggregator.appendLiveSamples(
            existingHistory = emptyMap(),
            localSessionId = "sess_pixel",
            syncedDeviceSessions = sessions,
            telemetryFeed = events,
            openInferenceSpans = emptyList(),
            nowMs = now
        )
        val series = MultiDeviceTelemetryAggregator.buildSeriesList(
            history = history,
            localSessionId = "sess_pixel",
            syncedDeviceSessions = sessions,
            telemetryFeed = events,
            openInferenceSpans = emptyList(),
            metric = TelemetryChartMetric.THROUGHPUT,
            window = TelemetryChartWindow.LAST_20,
            nowMs = now
        )

        assertEquals(2, series.size)
        assertTrue(series.any { it.deviceName.contains("Pixel 9 Pro") && it.isLocalDevice })
        assertTrue(series.any { it.deviceName == "Galaxy Tab Ultra" && !it.isLocalDevice })
        assertTrue(series.all { it.samples.size >= 2 })
    }

    @Test
    fun `aggregator falls back cleanly to local device and active telemetry nodes offline`() {
        val now = System.currentTimeMillis()
        val events = listOf(
            TelemetryEvent(
                id = "ev1",
                timestamp = now - 3000L,
                timeLabel = "12:01:00",
                pillarId = "P10",
                nodeName = "AlgoVoi-x402-Gateway",
                message = "Settlement ok",
                deltaImpact = "+$45",
                severity = TelemetrySeverity.YIELD
            )
        )

        val history = MultiDeviceTelemetryAggregator.appendLiveSamples(
            existingHistory = emptyMap(),
            localSessionId = "local_session",
            syncedDeviceSessions = emptyList(),
            telemetryFeed = events,
            openInferenceSpans = emptyList(),
            nowMs = now
        )
        val series = MultiDeviceTelemetryAggregator.buildSeriesList(
            history = history,
            localSessionId = "local_session",
            syncedDeviceSessions = emptyList(),
            telemetryFeed = events,
            openInferenceSpans = emptyList(),
            metric = TelemetryChartMetric.SIGNAL_QUALITY,
            window = TelemetryChartWindow.LAST_10,
            nowMs = now
        )

        assertTrue(series.isNotEmpty())
        assertTrue(series.any { it.isLocalDevice && it.deviceName == "This Device (Local)" })
    }

    @Test
    fun `viewModel controls update telemetry metric window live flag and sample tick`() {
        val vm = NexusDashboardViewModel()
        val initialState = vm.uiState.value
        assertTrue(initialState.deviceTelemetrySeries.isNotEmpty())
        val initialEventsCount = initialState.totalLiveEventsCount

        vm.selectTelemetryChartMetric(TelemetryChartMetric.LATENCY)
        assertEquals(TelemetryChartMetric.LATENCY, vm.uiState.value.selectedTelemetryChartMetric)

        vm.selectTelemetryChartWindow(TelemetryChartWindow.LAST_10)
        assertEquals(TelemetryChartWindow.LAST_10, vm.uiState.value.selectedTelemetryChartWindow)

        vm.toggleMultiDeviceTelemetryLive()
        assertFalse(vm.uiState.value.isMultiDeviceTelemetryLive)

        val targetDeviceId = vm.uiState.value.deviceTelemetrySeries.first().deviceId
        vm.toggleTelemetryDeviceFilter(targetDeviceId)
        assertTrue(targetDeviceId in vm.uiState.value.selectedTelemetryDeviceIds)

        vm.triggerMultiDeviceTelemetrySampleTick()
        assertEquals(initialEventsCount + 1, vm.uiState.value.totalLiveEventsCount)

        vm.stopTimersForTesting()
    }

    @Test
    fun `vico chart composable renders multi-device host and responds to metric chips`() {
        val series = MultiDeviceTelemetryAggregator.buildSeriesList(
            history = emptyMap(),
            localSessionId = "local_a",
            syncedDeviceSessions = listOf(
                FirestoreDeviceSession(
                    id = "local_a",
                    sessionId = "local_a",
                    deviceName = "Pixel 9",
                    platform = "android",
                    status = "ONLINE"
                ),
                FirestoreDeviceSession(
                    id = "remote_b",
                    sessionId = "remote_b",
                    deviceName = "Workstation Edge",
                    platform = "linux",
                    status = "ONLINE"
                )
            ),
            telemetryFeed = emptyList(),
            openInferenceSpans = emptyList(),
            metric = TelemetryChartMetric.THROUGHPUT,
            window = TelemetryChartWindow.LAST_20
        )

        var chosenMetric = TelemetryChartMetric.THROUGHPUT
        var toggleCount = 0

        composeRule.setContent {
            MyApplicationTheme {
                MultiDeviceTelemetryVicoChart(
                    series = series,
                    selectedMetric = chosenMetric,
                    selectedWindow = TelemetryChartWindow.LAST_20,
                    selectedDeviceIds = emptySet(),
                    isLive = true,
                    isCloudMultiDevice = true,
                    onSelectMetric = { chosenMetric = it },
                    onSelectWindow = {},
                    onToggleDeviceFilter = {},
                    onToggleLive = { toggleCount++ },
                    onTriggerSampleTick = {}
                )
            }
        }

        composeRule.onNodeWithTag("multi_device_telemetry_vico_card").assertIsDisplayed()
        composeRule.onNodeWithTag("multi_device_vico_chart_host").assertIsDisplayed()
        composeRule.onNodeWithTag("vico_metric_chip_latency").performClick()
        assertEquals(TelemetryChartMetric.LATENCY, chosenMetric)
        composeRule.onNodeWithTag("btn_vico_toggle_live").performClick()
        assertEquals(1, toggleCount)
    }
}

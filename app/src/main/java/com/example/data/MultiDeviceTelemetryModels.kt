package com.example.data

import com.example.data.firestore.FirestoreDeviceSession
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

enum class TelemetryChartMetric(
    val label: String,
    val unit: String,
    val description: String
) {
    THROUGHPUT(
        label = "Throughput",
        unit = "evt/s",
        description = "Real-time telemetry ingestion velocity per connected device"
    ),
    LATENCY(
        label = "Latency",
        unit = "ms",
        description = "Sync heartbeat & AI inference response latency across devices"
    ),
    SIGNAL_QUALITY(
        label = "Signal",
        unit = "%",
        description = "Stream continuity and heartbeat health score"
    )
}

enum class TelemetryChartWindow(val label: String, val maxPoints: Int) {
    LAST_10("10 Samples", 10),
    LAST_20("20 Samples", 20),
    LAST_30("30 Samples", 30)
}

data class DeviceTelemetrySeries(
    val deviceId: String,
    val deviceName: String,
    val status: String,
    val isLocalDevice: Boolean,
    val latestValue: Double,
    val avgValue: Double,
    val peakValue: Double,
    val samples: List<Double>,
    val eventCount: Int,
    val lastUpdatedLabel: String
)

object MultiDeviceTelemetryAggregator {
    private val timeFormat = SimpleDateFormat("HH:mm:ss", Locale.getDefault())

    fun computeSampleForDevice(
        deviceId: String,
        deviceName: String,
        status: String,
        isLocalDevice: Boolean,
        metric: TelemetryChartMetric,
        telemetryFeed: List<TelemetryEvent>,
        openInferenceSpans: List<OpenInferenceSpanItem>,
        nowMs: Long = System.currentTimeMillis()
    ): Double {
        val matchingEvents = telemetryFeed.filter { ev ->
            if (isLocalDevice) {
                !ev.nodeName.contains("(") || ev.nodeName.contains(deviceName, ignoreCase = true)
            } else {
                ev.nodeName.contains(deviceName, ignoreCase = true) ||
                    ev.nodeName.contains(deviceId.take(8), ignoreCase = true)
            }
        }
        val activePool = if (matchingEvents.isNotEmpty()) matchingEvents else telemetryFeed.take(5)
        val recentCount = activePool.count { (nowMs - it.timestamp) <= 60_000L }.coerceAtLeast(1)
        val yieldCount = activePool.count { it.severity == TelemetrySeverity.YIELD }
        val auditCount = activePool.count { it.severity == TelemetrySeverity.AUDIT }

        return when (metric) {
            TelemetryChartMetric.THROUGHPUT -> {
                val statusBase = when (status.uppercase(Locale.US)) {
                    "ONLINE", "LOCAL" -> 24.0
                    "BACKGROUND" -> 11.0
                    else -> 2.0
                }
                val burst = recentCount * 3.2 + yieldCount * 2.5 + auditCount * 1.4
                (statusBase + burst).coerceIn(1.0, 120.0)
            }
            TelemetryChartMetric.LATENCY -> {
                val baseLatency = if (isLocalDevice) {
                    val avgSpan = openInferenceSpans.take(5).map { it.latencyMs }.average()
                    if (avgSpan.isNaN()) 18.0 else (avgSpan / 25.0).coerceIn(12.0, 95.0)
                } else {
                    when (status.uppercase(Locale.US)) {
                        "ONLINE" -> 22.0
                        "BACKGROUND" -> 48.0
                        else -> 110.0
                    }
                }
                val jitter = (abs(activePool.firstOrNull()?.id.hashCode()) % 9).toDouble()
                (baseLatency + jitter).coerceIn(5.0, 250.0)
            }
            TelemetryChartMetric.SIGNAL_QUALITY -> {
                val statusScore = when (status.uppercase(Locale.US)) {
                    "ONLINE" -> 98.5
                    "LOCAL" -> 96.0
                    "BACKGROUND" -> 84.0
                    else -> 42.0
                }
                val penalty = (auditCount * 0.5).coerceAtMost(8.0)
                (statusScore - penalty).coerceIn(10.0, 100.0)
            }
        }
    }

    fun appendLiveSamples(
        existingHistory: Map<String, List<Double>>,
        localSessionId: String,
        syncedDeviceSessions: List<FirestoreDeviceSession>,
        telemetryFeed: List<TelemetryEvent>,
        openInferenceSpans: List<OpenInferenceSpanItem>,
        maxWindow: Int = 30,
        nowMs: Long = System.currentTimeMillis()
    ): Map<String, List<Double>> {
        val updated = existingHistory.toMutableMap()
        val descriptors = resolveDeviceDescriptors(localSessionId, syncedDeviceSessions, telemetryFeed)

        descriptors.forEach { desc ->
            TelemetryChartMetric.entries.forEach { metric ->
                val key = historyKey(desc.deviceId, metric)
                val currentList = updated[key].orEmpty()
                val nextValue = computeSampleForDevice(
                    deviceId = desc.deviceId,
                    deviceName = desc.deviceName,
                    status = desc.status,
                    isLocalDevice = desc.isLocalDevice,
                    metric = metric,
                    telemetryFeed = telemetryFeed,
                    openInferenceSpans = openInferenceSpans,
                    nowMs = nowMs
                )
                val seeded = if (currentList.isEmpty()) {
                    List(6) { idx ->
                        val offset = ((idx - 3) * 1.1)
                        (nextValue + offset).coerceAtLeast(1.0)
                    }
                } else {
                    currentList + nextValue
                }
                updated[key] = seeded.takeLast(maxWindow.coerceIn(10, 60))
            }
        }
        return updated
    }

    fun buildSeriesList(
        history: Map<String, List<Double>>,
        localSessionId: String,
        syncedDeviceSessions: List<FirestoreDeviceSession>,
        telemetryFeed: List<TelemetryEvent>,
        openInferenceSpans: List<OpenInferenceSpanItem>,
        metric: TelemetryChartMetric,
        window: TelemetryChartWindow,
        nowMs: Long = System.currentTimeMillis()
    ): List<DeviceTelemetrySeries> {
        val descriptors = resolveDeviceDescriptors(localSessionId, syncedDeviceSessions, telemetryFeed)
        return descriptors.map { desc ->
            val key = historyKey(desc.deviceId, metric)
            val rawSamples = history[key].orEmpty().takeLast(window.maxPoints)
            val samples = if (rawSamples.size >= 2) {
                rawSamples
            } else {
                val base = computeSampleForDevice(
                    deviceId = desc.deviceId,
                    deviceName = desc.deviceName,
                    status = desc.status,
                    isLocalDevice = desc.isLocalDevice,
                    metric = metric,
                    telemetryFeed = telemetryFeed,
                    openInferenceSpans = openInferenceSpans,
                    nowMs = nowMs
                )
                if (rawSamples.size == 1) listOf(rawSamples.first(), base) else listOf(base, base)
            }
            val latest = samples.lastOrNull() ?: 0.0
            val avg = if (samples.isNotEmpty()) samples.average() else 0.0
            val peak = samples.maxOrNull() ?: 0.0
            val matchingCount = telemetryFeed.count { ev ->
                if (desc.isLocalDevice) !ev.nodeName.contains("(") else ev.nodeName.contains(desc.deviceName, ignoreCase = true)
            }
            DeviceTelemetrySeries(
                deviceId = desc.deviceId,
                deviceName = desc.deviceName,
                status = desc.status,
                isLocalDevice = desc.isLocalDevice,
                latestValue = latest,
                avgValue = avg,
                peakValue = peak,
                samples = samples,
                eventCount = matchingCount,
                lastUpdatedLabel = timeFormat.format(Date(nowMs))
            )
        }
    }

    fun historyKey(deviceId: String, metric: TelemetryChartMetric): String = "$deviceId::${metric.name}"

    private data class DeviceDescriptor(
        val deviceId: String,
        val deviceName: String,
        val status: String,
        val isLocalDevice: Boolean
    )

    private fun resolveDeviceDescriptors(
        localSessionId: String,
        syncedDeviceSessions: List<FirestoreDeviceSession>,
        telemetryFeed: List<TelemetryEvent>
    ): List<DeviceDescriptor> {
        if (syncedDeviceSessions.isNotEmpty()) {
            return syncedDeviceSessions.take(5).map { session ->
                val isLocal = session.sessionId == localSessionId
                val label = session.deviceName.ifBlank { session.platform.uppercase(Locale.US) }
                DeviceDescriptor(
                    deviceId = session.sessionId.ifBlank { session.id },
                    deviceName = if (isLocal) "$label (This Device)" else label,
                    status = session.status.ifBlank { "ONLINE" },
                    isLocalDevice = isLocal
                )
            }
        }
        val localDesc = DeviceDescriptor(
            deviceId = localSessionId.ifBlank { "local_session" },
            deviceName = "This Device (Local)",
            status = "LOCAL",
            isLocalDevice = true
        )
        val distinctNodes = telemetryFeed
            .map { it.nodeName.substringBefore(" (").trim() }
            .filter { it.isNotBlank() }
            .distinct()
            .take(3)
            .map { node ->
                DeviceDescriptor(
                    deviceId = "node_$node",
                    deviceName = node,
                    status = "ONLINE",
                    isLocalDevice = false
                )
            }
        return listOf(localDesc) + distinctNodes
    }
}

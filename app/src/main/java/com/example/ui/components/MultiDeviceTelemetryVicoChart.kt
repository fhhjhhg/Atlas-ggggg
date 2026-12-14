package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DeviceTelemetrySeries
import com.example.data.TelemetryChartMetric
import com.example.data.TelemetryChartWindow
import com.example.ui.theme.CyberBg
import com.example.ui.theme.CyberSurface
import com.example.ui.theme.CyberSurfaceBorder
import com.example.ui.theme.CyberSurfaceVariant
import com.example.ui.theme.NeonAmber
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonRose
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.patrykandpatrick.vico.compose.cartesian.CartesianChartHost
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberAxisLabelComponent
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberAxisLineComponent
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberBottomAxis
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberStartAxis
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberLine
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberLineCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.rememberCartesianChart
import com.patrykandpatrick.vico.core.cartesian.data.CartesianChartModel
import com.patrykandpatrick.vico.core.cartesian.data.LineCartesianLayerModel
import com.patrykandpatrick.vico.core.cartesian.layer.LineCartesianLayer
import com.patrykandpatrick.vico.core.common.Fill
import java.util.Locale

private val DEVICE_SERIES_PALETTE = listOf(
    NeonCyan,
    NeonEmerald,
    NeonViolet,
    NeonAmber,
    NeonRose
)

@Composable
fun MultiDeviceTelemetryVicoChart(
    series: List<DeviceTelemetrySeries>,
    selectedMetric: TelemetryChartMetric,
    selectedWindow: TelemetryChartWindow,
    selectedDeviceIds: Set<String>,
    isLive: Boolean,
    isCloudMultiDevice: Boolean,
    onSelectMetric: (TelemetryChartMetric) -> Unit,
    onSelectWindow: (TelemetryChartWindow) -> Unit,
    onToggleDeviceFilter: (String) -> Unit,
    onToggleLive: () -> Unit,
    onTriggerSampleTick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val safeSeries = remember(series) {
        if (series.isEmpty()) {
            listOf(
                DeviceTelemetrySeries(
                    deviceId = "local_fallback",
                    deviceName = "This Device (Local)",
                    status = "LOCAL",
                    isLocalDevice = true,
                    latestValue = 24.0,
                    avgValue = 22.0,
                    peakValue = 26.0,
                    samples = listOf(20.0, 22.0, 24.0),
                    eventCount = 0,
                    lastUpdatedLabel = "--:--:--"
                )
            )
        } else {
            series
        }
    }

    val visibleSeries = remember(safeSeries, selectedDeviceIds) {
        if (selectedDeviceIds.isEmpty()) {
            safeSeries
        } else {
            safeSeries.filter { it.deviceId in selectedDeviceIds }.ifEmpty { safeSeries }
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "multi_device_pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )

    val paletteLines = DEVICE_SERIES_PALETTE.map { color ->
        rememberLine(
            fill = LineCartesianLayer.LineFill.single(Fill(color.toArgb())),
            areaFill = LineCartesianLayer.AreaFill.single(Fill(color.copy(alpha = 0.14f).toArgb()))
        )
    }

    val activeLines = remember(visibleSeries, safeSeries, paletteLines) {
        visibleSeries.map { dev ->
            val idx = safeSeries.indexOfFirst { it.deviceId == dev.deviceId }.coerceAtLeast(0)
            paletteLines[idx % paletteLines.size]
        }
    }

    val chartModel = remember(visibleSeries) {
        val lineModel = LineCartesianLayerModel.build {
            visibleSeries.forEach { dev ->
                val bounded = if (dev.samples.size >= 2) dev.samples else listOf(dev.latestValue, dev.latestValue)
                series(bounded)
            }
        }
        CartesianChartModel(lineModel)
    }

    val lineLayer = rememberLineCartesianLayer(
        lineProvider = remember(activeLines) {
            LineCartesianLayer.LineProvider.series(activeLines)
        }
    )

    val labelComponent = rememberAxisLabelComponent(color = TextSecondary)
    val lineComponent = rememberAxisLineComponent(color = CyberSurfaceBorder)

    val startAxis = rememberStartAxis(
        label = labelComponent,
        line = lineComponent,
        guideline = null
    )
    val bottomAxis = rememberBottomAxis(
        label = labelComponent,
        line = lineComponent,
        guideline = null
    )

    val chart = rememberCartesianChart(
        lineLayer,
        startAxis = startAxis,
        bottomAxis = bottomAxis
    )

    val fleetLatest = visibleSeries.maxOfOrNull { it.latestValue } ?: 0.0
    val fleetAvg = visibleSeries.map { it.avgValue }.average().let { if (it.isNaN()) 0.0 else it }
    val fleetPeak = visibleSeries.maxOfOrNull { it.peakValue } ?: 0.0

    Card(
        colors = CardDefaults.cardColors(containerColor = CyberSurface),
        border = BorderStroke(1.dp, CyberSurfaceBorder),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("multi_device_telemetry_vico_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(if (isLive) NeonEmerald.copy(alpha = pulseAlpha) else NeonAmber)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Devices,
                                contentDescription = "Connected Devices",
                                tint = NeonCyan,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "CONNECTED DEVICES TELEMETRY",
                                color = TextPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 0.6.sp
                            )
                        }
                        Text(
                            text = if (isCloudMultiDevice) {
                                "Cloud Sync • ${safeSeries.size} connected devices • ${selectedMetric.label}"
                            } else {
                                "Local Stream • ${safeSeries.size} active nodes • ${selectedMetric.label}"
                            },
                            color = TextSecondary,
                            fontSize = 10.sp
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    IconButton(
                        onClick = onTriggerSampleTick,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("btn_vico_sample_tick")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Sample Telemetry Now",
                            tint = NeonCyan,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Surface(
                        color = if (isLive) NeonEmerald.copy(alpha = 0.16f) else NeonAmber.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, if (isLive) NeonEmerald else NeonAmber),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clickable(onClick = onToggleLive)
                            .testTag("btn_vico_toggle_live")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (isLive) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = if (isLive) "Pause Live Telemetry" else "Resume Live Telemetry",
                                tint = if (isLive) NeonEmerald else NeonAmber,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isLive) "LIVE" else "PAUSED",
                                color = if (isLive) NeonEmerald else NeonAmber,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TelemetryChartMetric.entries.forEach { metric ->
                    val selected = metric == selectedMetric
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectMetric(metric) },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("vico_metric_chip_${metric.name.lowercase()}"),
                        label = {
                            Text(
                                text = "${metric.label} (${metric.unit})",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NeonCyan.copy(alpha = 0.2f),
                            selectedLabelColor = NeonCyan
                        )
                    )
                }

                TelemetryChartWindow.entries.forEach { window ->
                    val selected = window == selectedWindow
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectWindow(window) },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("vico_window_chip_${window.name.lowercase()}"),
                        label = {
                            Text(
                                text = window.label,
                                fontSize = 10.sp
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NeonViolet.copy(alpha = 0.2f),
                            selectedLabelColor = NeonViolet
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                DeviceMetricPill(
                    label = "DEVICES",
                    value = "${visibleSeries.size}/${safeSeries.size}",
                    color = NeonCyan,
                    modifier = Modifier.weight(1f)
                )
                DeviceMetricPill(
                    label = "LATEST",
                    value = String.format(Locale.US, "%.1f%s", fleetLatest, selectedMetric.unit),
                    color = NeonEmerald,
                    modifier = Modifier.weight(1f)
                )
                DeviceMetricPill(
                    label = "AVG",
                    value = String.format(Locale.US, "%.1f%s", fleetAvg, selectedMetric.unit),
                    color = TextPrimary,
                    modifier = Modifier.weight(1f)
                )
                DeviceMetricPill(
                    label = "PEAK",
                    value = String.format(Locale.US, "%.1f%s", fleetPeak, selectedMetric.unit),
                    color = NeonAmber,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(186.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(CyberBg)
                    .border(BorderStroke(1.dp, CyberSurfaceBorder), RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp, vertical = 8.dp)
                    .testTag("multi_device_vico_chart_host")
            ) {
                CartesianChartHost(
                    chart = chart,
                    model = chartModel,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "CONNECTED DEVICE SERIES (TAP TO ISOLATE)",
                color = TextMuted,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                safeSeries.forEachIndexed { idx, dev ->
                    val seriesColor = DEVICE_SERIES_PALETTE[idx % DEVICE_SERIES_PALETTE.size]
                    val isSelected = selectedDeviceIds.isEmpty() || dev.deviceId in selectedDeviceIds
                    val statusColor = when (dev.status.uppercase(Locale.US)) {
                        "ONLINE", "LOCAL" -> NeonEmerald
                        "BACKGROUND" -> NeonAmber
                        else -> TextMuted
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isSelected) seriesColor.copy(alpha = 0.12f) else CyberSurfaceVariant.copy(alpha = 0.5f),
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) seriesColor.copy(alpha = 0.7f) else CyberSurfaceBorder
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clickable { onToggleDeviceFilter(dev.deviceId) }
                            .testTag("device_series_chip_${dev.deviceId}")
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(if (isSelected) seriesColor else TextMuted)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = dev.deviceName,
                                    color = if (isSelected) TextPrimary else TextMuted,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(statusColor.copy(alpha = 0.16f))
                                        .padding(horizontal = 4.dp, vertical = 1.dp)
                                ) {
                                    Text(
                                        text = dev.status,
                                        color = statusColor,
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = String.format(
                                    Locale.US,
                                    "Now %.1f%s • Avg %.1f%s",
                                    dev.latestValue,
                                    selectedMetric.unit,
                                    dev.avgValue,
                                    selectedMetric.unit
                                ),
                                color = if (isSelected) seriesColor else TextMuted,
                                fontSize = 9.5.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DeviceMetricPill(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = CyberBg,
        border = BorderStroke(1.dp, CyberSurfaceBorder),
        shape = RoundedCornerShape(6.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                color = TextMuted,
                fontSize = 8.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = value,
                color = color,
                fontSize = 10.5.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

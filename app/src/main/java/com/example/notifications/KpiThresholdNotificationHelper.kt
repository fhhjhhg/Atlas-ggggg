package com.example.notifications

import android.Manifest
import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.AlertSeverity
import com.example.data.BoundaryExcursionType
import com.example.data.MetricSafeBoundaryRule
import com.example.data.MetricThresholdRule
import com.example.data.ThresholdCondition
import com.example.data.TriggeredThresholdAlert
import java.util.Locale

/**
 * Manages Android local system notifications via [NotificationManagerCompat]
 * whenever KPI or telemetry thresholds are breached.
 */
object KpiThresholdNotificationHelper {

    const val CHANNEL_KPI_CRITICAL = "nexus_kpi_critical"
    const val CHANNEL_KPI_WARNINGS = "nexus_kpi_warnings"

    /**
     * Registers high-priority and standard notification channels using
     * [NotificationManagerCompat] (safe no-op on API < 26).
     */
    fun ensureNotificationChannels(context: Context) {
        val manager = NotificationManagerCompat.from(context)

        val criticalChannel = NotificationChannelCompat.Builder(
            CHANNEL_KPI_CRITICAL,
            NotificationManagerCompat.IMPORTANCE_HIGH
        )
            .setName("Critical KPI Breaches")
            .setDescription("Immediate local alerts for critical & emergency KPI threshold excursions.")
            .setVibrationEnabled(true)
            .setShowBadge(true)
            .build()

        val warningChannel = NotificationChannelCompat.Builder(
            CHANNEL_KPI_WARNINGS,
            NotificationManagerCompat.IMPORTANCE_DEFAULT
        )
            .setName("KPI Threshold Warnings")
            .setDescription("Local alerts when monitored metrics cross configured warning thresholds.")
            .setShowBadge(true)
            .build()

        manager.createNotificationChannelsCompat(listOf(criticalChannel, warningChannel))
    }

    /**
     * Verifies both OS-level notification enablement and runtime POST_NOTIFICATIONS
     * grant on Android 13 (API 33) and higher.
     */
    fun hasPostNotificationsPermission(context: Context): Boolean {
        val manager = NotificationManagerCompat.from(context)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return false
        }
        return manager.areNotificationsEnabled()
    }

    /**
     * Evaluates all enabled [MetricThresholdRule]s against current KPI readings.
     */
    fun evaluateRulesAgainstKpis(
        rules: List<MetricThresholdRule>,
        kpiReadings: Map<String, Double>,
        nowMillis: Long = System.currentTimeMillis()
    ): List<TriggeredThresholdAlert> {
        return rules.mapNotNull { rule ->
            if (!rule.isEnabled) return@mapNotNull null
            val reading = kpiReadings[rule.metricName] ?: return@mapNotNull null

            val isBreached = when (rule.condition) {
                ThresholdCondition.GREATER_THAN -> reading > rule.thresholdValue
                ThresholdCondition.LESS_THAN -> reading < rule.thresholdValue
            }
            if (!isBreached) return@mapNotNull null

            val formattedVal = String.format(Locale.US, "%.2f", reading)
            val formattedThreshold = String.format(Locale.US, "%.2f", rule.thresholdValue)

            TriggeredThresholdAlert(
                id = "kpi_breach_${rule.id}_$nowMillis",
                ruleId = rule.id,
                metricName = rule.metricName,
                currentValue = reading,
                thresholdValue = rule.thresholdValue,
                unit = rule.unit,
                severity = rule.severity,
                timestamp = nowMillis,
                message = "${rule.severity.label} KPI Breach: ${rule.metricName} = $formattedVal ${rule.unit} (${rule.condition.symbol} $formattedThreshold ${rule.unit})",
                fcmMessageId = "local_notif_${rule.id}_${nowMillis % 100000}"
            )
        }
    }

    /**
     * Posts a local system notification via [NotificationManagerCompat] for the breached KPI alert.
     * Returns `true` if dispatched, or `false` if permission/notifications are disabled.
     */
    @SuppressLint("MissingPermission")
    fun dispatchThresholdAlert(
        context: Context,
        alert: TriggeredThresholdAlert
    ): Boolean {
        ensureNotificationChannels(context)
        if (!hasPostNotificationsPermission(context)) {
            return false
        }

        val isHighSeverity = alert.severity == AlertSeverity.CRITICAL ||
            alert.severity == AlertSeverity.EMERGENCY
        val channelId = if (isHighSeverity) CHANNEL_KPI_CRITICAL else CHANNEL_KPI_WARNINGS
        val priority = if (isHighSeverity) {
            NotificationCompat.PRIORITY_HIGH
        } else {
            NotificationCompat.PRIORITY_DEFAULT
        }

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("extra_breached_rule_id", alert.ruleId)
        }
        val contentIntent = PendingIntent.getActivity(
            context,
            alert.ruleId.hashCode(),
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val formattedValue = String.format(Locale.US, "%.2f", alert.currentValue)
        val formattedLimit = String.format(Locale.US, "%.2f", alert.thresholdValue)
        val title = "${alert.severity.label.uppercase(Locale.US)} KPI Alert: ${alert.metricName}"
        val shortBody = "Measured $formattedValue ${alert.unit} (Threshold $formattedLimit ${alert.unit})"

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_kpi_alert)
            .setContentTitle(title)
            .setContentText(shortBody)
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText("${alert.message}\nTap to inspect live KPI telemetry & threshold rules.")
            )
            .setPriority(priority)
            .setCategory(
                if (isHighSeverity) NotificationCompat.CATEGORY_ALARM
                else NotificationCompat.CATEGORY_STATUS
            )
            .setContentIntent(contentIntent)
            .setAutoCancel(true)
            .setOnlyAlertOnce(false)
            .build()

        val notificationId = (alert.ruleId.hashCode() and 0x7FFFFFFF).coerceAtLeast(1001)
        NotificationManagerCompat.from(context).notify(notificationId, notification)
        return true
    }

    /**
     * Evaluates all enabled [MetricSafeBoundaryRule]s against current KPI and sensor readings.
     * Triggers an excursion if the metric drops below safe floor (< lowerBoundary) or
     * exceeds safe ceiling (> upperBoundary).
     */
    fun evaluateSafeBoundariesAgainstReadings(
        boundaryRules: List<MetricSafeBoundaryRule>,
        readings: Map<String, Double>,
        nowMillis: Long = System.currentTimeMillis()
    ): List<TriggeredThresholdAlert> {
        return boundaryRules.mapNotNull { rule ->
            if (!rule.isEnabled) return@mapNotNull null
            val reading = readings[rule.metricName] ?: return@mapNotNull null
            val breach = rule.evaluate(reading) ?: return@mapNotNull null

            val thresholdBreached = if (breach == BoundaryExcursionType.LOWER_BREACH) rule.lowerBoundary else rule.upperBoundary
            val breachSymbol = if (breach == BoundaryExcursionType.LOWER_BREACH) "<" else ">"
            val formattedVal = String.format(Locale.US, "%.2f", reading)
            val formattedThreshold = String.format(Locale.US, "%.2f", thresholdBreached)
            val formattedMin = String.format(Locale.US, "%.2f", rule.lowerBoundary)
            val formattedMax = String.format(Locale.US, "%.2f", rule.upperBoundary)

            val recoverySuffix = if (rule.recoveryAction.isNotBlank()) "\nRecovery Action: ${rule.recoveryAction}" else ""
            val message = "${rule.severity.label} Boundary Excursion: ${rule.metricName} = $formattedVal ${rule.unit} (${breach.label} $breachSymbol $formattedThreshold ${rule.unit})\nSafe Envelope: [$formattedMin .. $formattedMax ${rule.unit}]$recoverySuffix"

            TriggeredThresholdAlert(
                id = "boundary_excursion_${rule.id}_$nowMillis",
                ruleId = rule.id,
                metricName = rule.metricName,
                currentValue = reading,
                thresholdValue = thresholdBreached,
                unit = rule.unit,
                severity = rule.severity,
                timestamp = nowMillis,
                message = message,
                fcmMessageId = "fcm_boundary_${rule.id}_${nowMillis % 100000}",
                excursionType = breach,
                safeFloor = rule.lowerBoundary,
                safeCeiling = rule.upperBoundary,
                recoveryHint = rule.recoveryAction
            )
        }
    }

    /**
     * Dispatches a local system notification for a safe boundary excursion.
     */
    @SuppressLint("MissingPermission")
    fun dispatchBoundaryAlert(
        context: Context,
        alert: TriggeredThresholdAlert
    ): Boolean {
        ensureNotificationChannels(context)
        if (!hasPostNotificationsPermission(context)) {
            return false
        }

        val isHighSeverity = alert.severity == AlertSeverity.CRITICAL ||
            alert.severity == AlertSeverity.EMERGENCY
        val channelId = if (isHighSeverity) CHANNEL_KPI_CRITICAL else CHANNEL_KPI_WARNINGS
        val priority = if (isHighSeverity) {
            NotificationCompat.PRIORITY_HIGH
        } else {
            NotificationCompat.PRIORITY_DEFAULT
        }

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("extra_breached_boundary_id", alert.ruleId)
        }
        val contentIntent = PendingIntent.getActivity(
            context,
            alert.ruleId.hashCode() xor 0x55AA,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val formattedValue = String.format(Locale.US, "%.2f", alert.currentValue)
        val excursionLabel = alert.excursionType?.label ?: "Envelope Breach"
        val title = "${alert.severity.label.uppercase(Locale.US)}: ${alert.metricName} ($excursionLabel)"
        val shortBody = "Reading $formattedValue ${alert.unit} is outside safe operating envelope"

        val bigTextContent = buildString {
            append(alert.message)
            if (!alert.recoveryHint.isNullOrBlank()) {
                append("\n\nRecommended Recovery:\n• ")
                append(alert.recoveryHint)
            }
        }

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_kpi_alert)
            .setContentTitle(title)
            .setContentText(shortBody)
            .setStyle(NotificationCompat.BigTextStyle().bigText(bigTextContent))
            .setPriority(priority)
            .setCategory(
                if (isHighSeverity) NotificationCompat.CATEGORY_ALARM
                else NotificationCompat.CATEGORY_STATUS
            )
            .setContentIntent(contentIntent)
            .setAutoCancel(true)
            .setOnlyAlertOnce(false)
            .build()

        val notificationId = (alert.ruleId.hashCode() and 0x7FFFFFFF) + 2000
        NotificationManagerCompat.from(context).notify(notificationId, notification)
        return true
    }
}

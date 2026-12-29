package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Tune
import com.example.data.AlertSeverity
import com.example.data.BoundaryExcursionType
import com.example.data.MetricSafeBoundaryRule
import com.example.data.MetricThresholdRule
import com.example.data.TriggeredThresholdAlert
import com.example.ui.theme.CyberBg
import com.example.ui.theme.CyberSurface
import com.example.ui.theme.CyberSurfaceBorder
import com.example.ui.theme.CyberSurfaceVariant
import com.example.ui.theme.NeonAmber
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonRose
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ThresholdAlertsDialog(
    rules: List<MetricThresholdRule>,
    safeBoundaryRules: List<MetricSafeBoundaryRule> = emptyList(),
    alerts: List<TriggeredThresholdAlert>,
    onToggleRule: (String) -> Unit,
    onToggleSafeBoundary: (String) -> Unit = {},
    onUpdateSafeBoundary: (String, Double, Double) -> Unit = { _, _, _ -> },
    onTriggerTestFcm: (MetricThresholdRule) -> Unit,
    onTriggerTestBoundaryBreach: (MetricSafeBoundaryRule, BoundaryExcursionType) -> Unit = { _, _ -> },
    onDismiss: () -> Unit,
    localNotificationsEnabled: Boolean = true,
    hasNotificationPermission: Boolean = true,
    onRequestNotificationPermission: () -> Unit = {},
    onToggleLocalNotifications: (Boolean) -> Unit = {},
    onScanAllKpisNow: () -> Unit = {}
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val haptic = LocalHapticFeedback.current
    val timeFormat = remember { SimpleDateFormat("HH:mm:ss", Locale.getDefault()) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.96f)
                .fillMaxHeight(0.88f)
                .clip(RoundedCornerShape(20.dp))
                .testTag("threshold_alerts_dialog"),
            color = CyberBg,
            border = BorderStroke(1.dp, CyberSurfaceBorder)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .fillMaxHeight()
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(NeonRose.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.NotificationsActive,
                                contentDescription = "Safe Boundary & FCM Alerts",
                                tint = NeonRose,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "SAFE BOUNDARIES & NOTIFICATION ALERTS",
                                color = TextPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 0.5.sp
                            )
                            Text(
                                text = "Operating envelope [min..max] • Excursion triggers • Local & FCM alerts",
                                color = TextSecondary,
                                fontSize = 11.sp
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("close_threshold_alerts_button")
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = TextMuted)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Tabs: 0 -> Safe Boundaries (Envelope), 1 -> Single Threshold Rules, 2 -> Excursion Log
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = CyberSurface,
                    contentColor = NeonCyan,
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                            color = NeonCyan
                        )
                    }
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            selectedTab = 0
                        },
                        text = {
                            Text(
                                "Safe Boundaries (${safeBoundaryRules.count { it.isEnabled }}/${safeBoundaryRules.size})",
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = if (selectedTab == 0) NeonCyan else TextSecondary
                            )
                        }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            selectedTab = 1
                        },
                        text = {
                            Text(
                                "Rules (${rules.count { it.isEnabled }}/${rules.size})",
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = if (selectedTab == 1) NeonEmerald else TextSecondary
                            )
                        }
                    )
                    Tab(
                        selected = selectedTab == 2,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            selectedTab = 2
                        },
                        text = {
                            Text(
                                "Excursions (${alerts.size})",
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = if (selectedTab == 2) NeonRose else TextSecondary
                            )
                        }
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // NotificationManagerCompat System Banner & Controls (Always accessible)
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CyberSurface,
                    border = BorderStroke(
                        1.dp,
                        if (hasNotificationPermission) NeonEmerald.copy(alpha = 0.45f) else NeonAmber.copy(alpha = 0.65f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("local_notification_control_card")
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "LOCAL SYSTEM NOTIFICATIONS (NotificationManagerCompat)",
                                    color = if (hasNotificationPermission) NeonEmerald else NeonAmber,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Black,
                                    fontFamily = FontFamily.Monospace
                                )
                                Text(
                                    text = if (hasNotificationPermission) {
                                        "Channels ready • OS permission granted • Audio/Vibration active"
                                    } else {
                                        "Android 13+ POST_NOTIFICATIONS permission required"
                                    },
                                    color = TextSecondary,
                                    fontSize = 11.sp
                                )
                            }
                            Switch(
                                checked = localNotificationsEnabled,
                                onCheckedChange = onToggleLocalNotifications,
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = NeonEmerald,
                                    checkedTrackColor = CyberSurfaceVariant,
                                    uncheckedThumbColor = TextMuted,
                                    uncheckedTrackColor = CyberBg
                                ),
                                modifier = Modifier.testTag("switch_local_notifications")
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (!hasNotificationPermission) {
                                Button(
                                    onClick = onRequestNotificationPermission,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = NeonAmber,
                                        contentColor = Color.Black
                                    ),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("btn_request_notification_permission")
                                ) {
                                    Text("Enable Alerts", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            Button(
                                onClick = onScanAllKpisNow,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = NeonCyan,
                                    contentColor = Color.Black
                                ),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("btn_scan_kpi_thresholds")
                            ) {
                                Text("Scan All Live Boundaries", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                when (selectedTab) {
                    0 -> {
                        // Safe Boundaries List (Upper & Lower Operating Envelope)
                        if (safeBoundaryRules.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("No safe boundary rules configured.", color = TextMuted, fontSize = 13.sp)
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(safeBoundaryRules, key = { it.id }) { safeRule ->
                                    SafeBoundaryCard(
                                        rule = safeRule,
                                        onToggle = {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            onToggleSafeBoundary(safeRule.id)
                                        },
                                        onUpdateBounds = { newLower, newUpper ->
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            onUpdateSafeBoundary(safeRule.id, newLower, newUpper)
                                        },
                                        onTestBreach = { breachType ->
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            onTriggerTestBoundaryBreach(safeRule, breachType)
                                        }
                                    )
                                }
                            }
                        }
                    }
                    1 -> {
                        // Single Threshold Rules List
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(rules, key = { it.id }) { rule ->
                                RuleCard(
                                    rule = rule,
                                    onToggle = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        onToggleRule(rule.id)
                                    },
                                    onTestFcm = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        onTriggerTestFcm(rule)
                                    }
                                )
                            }
                        }
                    }
                    2 -> {
                        // Triggered FCM & Boundary Alerts Log
                        if (alerts.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "No threshold or boundary excursions recorded yet.",
                                    color = TextMuted,
                                    fontSize = 13.sp
                                )
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(alerts, key = { it.id }) { alert ->
                                    AlertLogCard(alert = alert, timeFormat = timeFormat)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SafeBoundaryCard(
    rule: MetricSafeBoundaryRule,
    onToggle: () -> Unit,
    onUpdateBounds: (Double, Double) -> Unit,
    onTestBreach: (BoundaryExcursionType) -> Unit
) {
    var isEditing by remember { mutableStateOf(false) }
    var lowerInput by remember(rule.lowerBoundary) { mutableStateOf(rule.lowerBoundary.toString()) }
    var upperInput by remember(rule.upperBoundary) { mutableStateOf(rule.upperBoundary.toString()) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val severityColor = when (rule.severity) {
        AlertSeverity.EMERGENCY -> NeonRose
        AlertSeverity.CRITICAL -> NeonRose
        AlertSeverity.WARNING -> NeonAmber
        AlertSeverity.INFO -> NeonCyan
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("safe_boundary_card_${rule.id}"),
        colors = CardDefaults.cardColors(containerColor = CyberSurface),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, if (rule.isEnabled) CyberSurfaceBorder else CyberSurfaceBorder.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Header Row: Metric Name & Toggle Switch
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(if (rule.isEnabled) severityColor else TextMuted)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = rule.metricName,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }

                Switch(
                    checked = rule.isEnabled,
                    onCheckedChange = { onToggle() },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = NeonCyan,
                        checkedTrackColor = CyberSurfaceVariant,
                        uncheckedThumbColor = TextMuted,
                        uncheckedTrackColor = CyberSurface
                    ),
                    modifier = Modifier.testTag("switch_boundary_${rule.id}")
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Safe Operating Envelope Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = CyberSurfaceVariant,
                    border = BorderStroke(1.dp, severityColor.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Security,
                            contentDescription = "Safe Operating Envelope",
                            tint = severityColor,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = "Safe Envelope: [${String.format(Locale.US, "%.1f", rule.lowerBoundary)} .. ${String.format(Locale.US, "%.1f", rule.upperBoundary)} ${rule.unit}]",
                            color = severityColor,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = rule.severity.label.uppercase(Locale.US),
                        color = severityColor,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace
                    )
                    IconButton(
                        onClick = {
                            validationError = null
                            isEditing = !isEditing
                        },
                        modifier = Modifier.testTag("btn_edit_boundary_${rule.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Tune,
                            contentDescription = "Edit Safe Boundaries",
                            tint = if (isEditing) NeonCyan else TextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            if (isEditing) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = CyberBg,
                    border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "CONFIGURE SAFE BOUNDS (${rule.unit})",
                            color = NeonCyan,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = lowerInput,
                                onValueChange = { lowerInput = it; validationError = null },
                                label = { Text("Lower Min", fontSize = 10.sp) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = NeonAmber,
                                    unfocusedBorderColor = CyberSurfaceBorder,
                                    focusedTextColor = TextPrimary,
                                    unfocusedTextColor = TextPrimary
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("input_lower_bound_${rule.id}")
                            )
                            OutlinedTextField(
                                value = upperInput,
                                onValueChange = { upperInput = it; validationError = null },
                                label = { Text("Upper Max", fontSize = 10.sp) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = NeonRose,
                                    unfocusedBorderColor = CyberSurfaceBorder,
                                    focusedTextColor = TextPrimary,
                                    unfocusedTextColor = TextPrimary
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("input_upper_bound_${rule.id}")
                            )
                        }
                        if (validationError != null) {
                            Text(
                                text = validationError!!,
                                color = NeonRose,
                                fontSize = 10.sp
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(onClick = {
                                lowerInput = rule.lowerBoundary.toString()
                                upperInput = rule.upperBoundary.toString()
                                validationError = null
                                isEditing = false
                            }) {
                                Text("Cancel", color = TextSecondary, fontSize = 11.sp)
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Button(
                                onClick = {
                                    val minVal = lowerInput.toDoubleOrNull()
                                    val maxVal = upperInput.toDoubleOrNull()
                                    if (minVal == null || maxVal == null) {
                                        validationError = "Enter valid numeric values."
                                    } else if (minVal >= maxVal) {
                                        validationError = "Lower bound must be strictly less than upper bound."
                                    } else {
                                        onUpdateBounds(minVal, maxVal)
                                        isEditing = false
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = NeonCyan,
                                    contentColor = Color.Black
                                ),
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier.testTag("btn_save_boundary_${rule.id}")
                            ) {
                                Text("Save Bounds", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            if (rule.safeEnvelopeDescription.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = rule.safeEnvelopeDescription,
                    color = TextSecondary,
                    fontSize = 11.sp,
                    lineHeight = 15.sp
                )
            }

            if (rule.recoveryAction.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = CyberBg,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("🛠", fontSize = 11.sp)
                        Text(
                            text = "Recovery: ${rule.recoveryAction}",
                            color = NeonAmber,
                            fontSize = 10.sp,
                            lineHeight = 14.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Lower & Upper Excursion Trigger Test Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { onTestBreach(BoundaryExcursionType.LOWER_BREACH) },
                    enabled = rule.isEnabled,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CyberSurfaceVariant,
                        contentColor = NeonAmber
                    ),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, NeonAmber.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("btn_sim_lower_${rule.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowDownward,
                        contentDescription = "Simulate Floor Breach",
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Floor (< min)", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = { onTestBreach(BoundaryExcursionType.UPPER_BREACH) },
                    enabled = rule.isEnabled,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CyberSurfaceVariant,
                        contentColor = NeonRose
                    ),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, NeonRose.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("btn_sim_upper_${rule.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowUpward,
                        contentDescription = "Simulate Ceiling Breach",
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Ceiling (> max)", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun RuleCard(
    rule: MetricThresholdRule,
    onToggle: () -> Unit,
    onTestFcm: () -> Unit
) {
    val severityColor = when (rule.severity) {
        AlertSeverity.EMERGENCY -> NeonRose
        AlertSeverity.CRITICAL -> NeonRose
        AlertSeverity.WARNING -> NeonAmber
        AlertSeverity.INFO -> NeonCyan
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("rule_card_${rule.id}"),
        colors = CardDefaults.cardColors(containerColor = CyberSurface),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, CyberSurfaceBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(if (rule.isEnabled) severityColor else TextMuted)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = rule.metricName,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }

                Switch(
                    checked = rule.isEnabled,
                    onCheckedChange = { onToggle() },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = NeonCyan,
                        checkedTrackColor = CyberSurfaceVariant,
                        uncheckedThumbColor = TextMuted,
                        uncheckedTrackColor = CyberSurface
                    ),
                    modifier = Modifier.testTag("switch_rule_${rule.id}")
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Trigger Condition: ${rule.condition.symbol} ${rule.thresholdValue} ${rule.unit}",
                    color = severityColor,
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.SemiBold
                )

                Text(
                    text = "Topic: ${rule.fcmTopic}",
                    color = TextMuted,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = onTestFcm,
                enabled = rule.isEnabled,
                colors = ButtonDefaults.buttonColors(
                    containerColor = CyberSurfaceVariant,
                    contentColor = NeonCyan
                ),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.3f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("test_fcm_button_${rule.id}")
            ) {
                Icon(
                    imageVector = Icons.Default.Send,
                    contentDescription = "Simulate Breach & Notify",
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Simulate Breach & Notify Locally", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun AlertLogCard(
    alert: TriggeredThresholdAlert,
    timeFormat: SimpleDateFormat
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = CyberSurface),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, NeonRose.copy(alpha = 0.4f))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Warning,
                        contentDescription = "Warning",
                        tint = NeonRose,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = alert.metricName,
                        color = NeonRose,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }

                Text(
                    text = timeFormat.format(Date(alert.timestamp)),
                    color = TextMuted,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Excursion Type Badge
            alert.excursionType?.let { excursion ->
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = NeonRose.copy(alpha = 0.15f),
                    border = BorderStroke(1.dp, NeonRose.copy(alpha = 0.35f)),
                    modifier = Modifier.padding(bottom = 6.dp)
                ) {
                    Text(
                        text = "${excursion.label.uppercase(Locale.US)} (${excursion.symbol})",
                        color = NeonRose,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Text(
                text = alert.message,
                color = TextPrimary,
                fontSize = 12.sp,
                lineHeight = 16.sp
            )

            // Recovery Action Callout
            if (!alert.recoveryHint.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = CyberBg,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("🛠", fontSize = 11.sp)
                        Text(
                            text = "Recovery Action: ${alert.recoveryHint}",
                            color = NeonAmber,
                            fontSize = 10.sp,
                            lineHeight = 14.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "FCM ID: ${alert.fcmMessageId}",
                color = TextMuted,
                fontSize = 9.sp,
                fontFamily = FontFamily.Monospace
            )
        }
    }
}

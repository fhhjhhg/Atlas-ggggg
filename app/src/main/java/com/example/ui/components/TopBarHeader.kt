package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.DashboardCustomize
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.ViewQuilt
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DashboardTemplate
import com.example.data.DatabaseSyncState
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

@Composable
fun TopBarHeader(
    activeWidgetsCount: Int,
    totalWidgetsCount: Int,
    secondsUntilNextRefresh: Int,
    refreshIntervalSeconds: Int,
    isAutoRefreshEnabled: Boolean,
    isRefreshing: Boolean,
    currentUserEmail: String? = null,
    cloudSyncStatus: String = "Local Storage",
    databaseSyncState: DatabaseSyncState = DatabaseSyncState.SYNCED,
    isScrollMinimized: Boolean = false,
    onSignInGoogle: () -> Unit = {},
    onSignOut: () -> Unit = {},
    onTriggerRefresh: () -> Unit,
    onToggleAutoRefresh: () -> Unit,
    onSelectInterval: (Int) -> Unit,
    onOpenCustomizer: () -> Unit,
    onTriggerShakeReport: () -> Unit = {},
    onOpenActivityLog: () -> Unit = {},
    onOpenSyncDetails: () -> Unit = {},
    onApplyTemplate: (DashboardTemplate) -> Unit = {},
    onOpenWidgetStore: () -> Unit = {},
    onOpenThresholdAlerts: () -> Unit = {},
    onOpenVoiceCommands: () -> Unit = {},
    onOpenPdfExport: () -> Unit = {},
    onOpenAiAssistant: () -> Unit = {},
    onOpenGeminiAnalyzerSettings: () -> Unit = {},
    onOpenMindmapCanvas: () -> Unit = {},
    onOpenShortcutsCheatSheet: () -> Unit = {},
    onOpenWorkflowDispatch: () -> Unit = {},
    onOpenFimPrompt: () -> Unit = {},
    isDemoModeActive: Boolean = false,
    onToggleDemoMode: () -> Unit = {},
    isBiometricLocked: Boolean = false,
    onOpenBiometricSettings: () -> Unit = {},
    onTriggerBiometricUnlock: () -> Unit = {},
    onStartCoachTour: () -> Unit = {},
    onVoiceButtonBoundsChanged: (Rect) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var intervalMenuOpen by remember { mutableStateOf(false) }
    var templateMenuOpen by remember { mutableStateOf(false) }
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current

    // Resizable Header State: Default is compact (small), with continuous drag, 1-tap expansion, or scroll minimize/enlarge
    var isExpanded by remember { mutableStateOf(false) }
    var currentHeightDp by remember { mutableFloatStateOf(48f) }

    // React to scroll behaviors: minimize on scroll-down, enlarge on scroll-up
    LaunchedEffect(isScrollMinimized) {
        if (isScrollMinimized) {
            isExpanded = false
            currentHeightDp = 46f
        } else {
            // Restore comfortable view when enlarged by scrolling up
            if (currentHeightDp <= 46f) {
                currentHeightDp = if (isExpanded) 180f else 52f
            }
        }
    }

    // Pulsating animation for live telemetry indicator
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )

    val rotation by animateFloatAsState(
        targetValue = if (isRefreshing) 360f else 0f,
        animationSpec = tween(durationMillis = 600),
        label = "refreshRotation"
    )

    val syncColor = when (databaseSyncState) {
        DatabaseSyncState.SYNCED -> NeonEmerald
        DatabaseSyncState.SYNCING -> NeonAmber
        DatabaseSyncState.LOCAL_CACHE -> NeonCyan
        DatabaseSyncState.SYNC_ERROR -> NeonRose
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("top_bar_header_surface"),
        color = CyberSurface,
        border = BorderStroke(1.dp, CyberSurfaceBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            // Main Top Bar: Single clean, non-wrapping row with brand on left and scrollable action cluster on right
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Brand Title with live pulse dot
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable {
                        isExpanded = !isExpanded
                        currentHeightDp = if (isExpanded) 180f else 52f
                    }
                ) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(if (isAutoRefreshEnabled) NeonEmerald.copy(alpha = pulseAlpha) else NeonAmber)
                    )
                    Spacer(modifier = Modifier.width(7.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "NEXUS",
                                color = TextPrimary,
                                fontWeight = FontWeight.Black,
                                fontSize = 15.sp,
                                letterSpacing = 0.8.sp
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = "FORCE",
                                color = NeonCyan,
                                fontWeight = FontWeight.Black,
                                fontSize = 15.sp,
                                letterSpacing = 0.8.sp
                            )
                        }
                        if (isExpanded || currentHeightDp > 80f) {
                            Text(
                                text = "ATLAS GODMODE • 1000x ENGINE",
                                color = TextSecondary,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 0.4.sp
                            )
                        }
                    }
                }

                // Action controls: Non-wrapping, horizontally scrollable action cluster to prevent icon collisions
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    // Connectivity feedback: Status icon that changes color based on Room <-> Firestore sync
                    IconButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onOpenSyncDetails()
                        },
                        modifier = Modifier
                            .size(30.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(syncColor.copy(alpha = 0.15f))
                            .border(1.dp, syncColor.copy(alpha = 0.4f), RoundedCornerShape(6.dp))
                            .testTag("sync_status_icon")
                    ) {
                        Icon(
                            imageVector = when (databaseSyncState) {
                                DatabaseSyncState.SYNCED -> Icons.Default.CloudDone
                                DatabaseSyncState.SYNCING -> Icons.Default.CloudSync
                                else -> Icons.Default.Cloud
                            },
                            contentDescription = "Sync Status: ${databaseSyncState.label}",
                            tint = syncColor,
                            modifier = Modifier.size(15.dp)
                        )
                    }

                    // Auto-refresh countdown badge
                    Box {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .height(30.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(CyberSurfaceVariant)
                                .border(1.dp, CyberSurfaceBorder, RoundedCornerShape(6.dp))
                                .clickable { intervalMenuOpen = true }
                                .padding(horizontal = 6.dp)
                                .testTag("interval_selector_button")
                        ) {
                            Icon(
                                imageVector = if (isAutoRefreshEnabled) Icons.Default.Timer else Icons.Default.Pause,
                                contentDescription = "Auto Refresh Timer",
                                tint = if (isAutoRefreshEnabled) NeonCyan else NeonAmber,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = if (isAutoRefreshEnabled) "${secondsUntilNextRefresh}s" else "PAUSED",
                                color = TextPrimary,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }

                        DropdownMenu(
                            expanded = intervalMenuOpen,
                            onDismissRequest = { intervalMenuOpen = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("5 Seconds (Ultra-Fast)") },
                                onClick = {
                                    onSelectInterval(5)
                                    intervalMenuOpen = false
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("15 Seconds (Fast)") },
                                onClick = {
                                    onSelectInterval(15)
                                    intervalMenuOpen = false
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("30 Seconds (Default)") },
                                onClick = {
                                    onSelectInterval(30)
                                    intervalMenuOpen = false
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("60 Seconds (Standard)") },
                                onClick = {
                                    onSelectInterval(60)
                                    intervalMenuOpen = false
                                }
                            )
                            DropdownMenuItem(
                                text = {
                                    Text(if (isAutoRefreshEnabled) "Pause Auto-Refresh" else "Resume Auto-Refresh")
                                },
                                onClick = {
                                    onToggleAutoRefresh()
                                    intervalMenuOpen = false
                                }
                            )
                        }
                    }

                    // Manual refresh button
                    IconButton(
                        onClick = onTriggerRefresh,
                        modifier = Modifier
                            .size(30.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(CyberSurfaceVariant)
                            .testTag("manual_refresh_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Manual Refresh",
                            tint = NeonCyan,
                            modifier = Modifier
                                .size(15.dp)
                                .rotate(rotation)
                        )
                    }

                    // Customize widgets button
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .height(30.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(NeonViolet.copy(alpha = 0.15f))
                            .border(1.dp, NeonViolet.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
                            .clickable(onClick = onOpenCustomizer)
                            .padding(horizontal = 6.dp)
                            .testTag("customize_widgets_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.DashboardCustomize,
                            contentDescription = "Customize Widgets",
                            tint = NeonViolet,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "$activeWidgetsCount/$totalWidgetsCount",
                            color = NeonViolet,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            maxLines = 1,
                            softWrap = false
                        )
                    }

                    // Shake / Diagnostic Bug Report Button
                    IconButton(
                        onClick = onTriggerShakeReport,
                        modifier = Modifier
                            .size(30.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(NeonRose.copy(alpha = 0.15f))
                            .border(1.dp, NeonRose.copy(alpha = 0.4f), RoundedCornerShape(6.dp))
                            .testTag("shake_report_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.BugReport,
                            contentDescription = "Shake to Report Bug",
                            tint = NeonRose,
                            modifier = Modifier.size(15.dp)
                        )
                    }

                    // Biometric Security Gateway Button
                    IconButton(
                        onClick = onOpenBiometricSettings,
                        modifier = Modifier
                            .size(30.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(
                                if (isBiometricLocked) NeonRose.copy(alpha = 0.2f) else NeonEmerald.copy(alpha = 0.15f)
                            )
                            .border(
                                1.dp,
                                if (isBiometricLocked) NeonRose.copy(alpha = 0.5f) else NeonEmerald.copy(alpha = 0.4f),
                                RoundedCornerShape(6.dp)
                            )
                            .testTag("biometric_topbar_icon_button")
                    ) {
                        Icon(
                            imageVector = if (isBiometricLocked) Icons.Default.Lock else Icons.Default.Fingerprint,
                            contentDescription = "Biometric Security",
                            tint = if (isBiometricLocked) NeonRose else NeonEmerald,
                            modifier = Modifier.size(15.dp)
                        )
                    }

                    // 1-Tap Toggle to make header bigger or smaller
                    IconButton(
                        onClick = {
                            isExpanded = !isExpanded
                            currentHeightDp = if (isExpanded) 180f else 52f
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        },
                        modifier = Modifier
                            .size(30.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(NeonCyan.copy(alpha = 0.12f))
                            .border(1.dp, NeonCyan.copy(alpha = 0.4f), RoundedCornerShape(6.dp))
                            .testTag("btn_toggle_header_expand")
                    ) {
                        Icon(
                            imageVector = if (isExpanded || currentHeightDp > 80f) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = if (isExpanded) "Make Header Smaller" else "Make Header Bigger",
                            tint = NeonCyan,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }
            }

            // Expanded Secondary Content (Action Ribbon Toolbar + Sub-Status + Google Auth)
            AnimatedVisibility(
                visible = isExpanded || currentHeightDp > 80f,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Action Ribbon Toolbar: Predefined Templates, Widget Store, FCM Alerts, Voice, PDF, AI Assistant, Demo Mode, Shortcuts
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // 1-Click Layout Templates Dropdown
                        Box {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(NeonCyan.copy(alpha = 0.15f))
                                    .border(1.dp, NeonCyan.copy(alpha = 0.4f), RoundedCornerShape(6.dp))
                                    .clickable { templateMenuOpen = true }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                                    .testTag("layout_templates_button")
                            ) {
                                Icon(Icons.Default.ViewQuilt, contentDescription = "Templates", tint = NeonCyan, modifier = Modifier.size(13.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Templates", color = NeonCyan, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }

                            DropdownMenu(
                                expanded = templateMenuOpen,
                                onDismissRequest = { templateMenuOpen = false }
                            ) {
                                DashboardTemplate.values().forEach { template ->
                                    DropdownMenuItem(
                                        text = {
                                            Column {
                                                Text(template.title, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                                Text(template.description, color = TextMuted, fontSize = 9.sp)
                                            }
                                        },
                                        onClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            templateMenuOpen = false
                                            onApplyTemplate(template)
                                        }
                                    )
                                }
                            }
                        }

                        // Widget Store Button
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(NeonViolet.copy(alpha = 0.15f))
                                .border(1.dp, NeonViolet.copy(alpha = 0.4f), RoundedCornerShape(6.dp))
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onOpenWidgetStore()
                                }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                .testTag("open_widget_store_button")
                        ) {
                            Icon(Icons.Default.Storefront, contentDescription = "Store", tint = NeonViolet, modifier = Modifier.size(13.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Store", color = NeonViolet, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }

                        // FCM Threshold Alerts Button
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(NeonRose.copy(alpha = 0.15f))
                                .border(1.dp, NeonRose.copy(alpha = 0.4f), RoundedCornerShape(6.dp))
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onOpenThresholdAlerts()
                                }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                .testTag("open_threshold_alerts_button")
                        ) {
                            Icon(Icons.Default.NotificationsActive, contentDescription = "FCM Alerts", tint = NeonRose, modifier = Modifier.size(13.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("FCM Alerts", color = NeonRose, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }

                        // AI Assistant Persistent Chat
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(NeonCyan.copy(alpha = 0.15f))
                                .border(1.dp, NeonCyan.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onOpenAiAssistant()
                                }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                .testTag("open_ai_assistant_button")
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = "AI", tint = NeonCyan, modifier = Modifier.size(13.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("AI Chat", color = NeonCyan, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }

                        // Gemini Telemetry Analyzer Settings Button
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(NeonViolet.copy(alpha = 0.16f))
                                .border(1.dp, NeonViolet.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onOpenGeminiAnalyzerSettings()
                                }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                .testTag("open_gemini_analyzer_settings_button")
                        ) {
                            Icon(Icons.Default.Tune, contentDescription = "AI Config", tint = NeonViolet, modifier = Modifier.size(13.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("AI Config", color = NeonViolet, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }

                        // Agent Workflow Handoff & Export Payload Button
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(NeonCyan.copy(alpha = 0.18f))
                                .border(1.dp, NeonCyan.copy(alpha = 0.6f), RoundedCornerShape(6.dp))
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onOpenWorkflowDispatch()
                                }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                .testTag("open_workflow_dispatch_button")
                        ) {
                            Icon(Icons.Default.Send, contentDescription = "Export Payload", tint = NeonCyan, modifier = Modifier.size(13.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Export Payload", color = NeonCyan, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }

                        // Atlas Godmode Mindmap Canvas Button
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(NeonEmerald.copy(alpha = 0.16f))
                                .border(1.dp, NeonEmerald.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onOpenMindmapCanvas()
                                }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                .testTag("open_mindmap_canvas_button")
                        ) {
                            Icon(Icons.Default.Hub, contentDescription = "Mindmap Canvas", tint = NeonEmerald, modifier = Modifier.size(13.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Mindmap", color = NeonEmerald, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }

                        // Fill-In-The-Middle (FIM) Prompt Formatting Engine Button
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(NeonCyan.copy(alpha = 0.18f))
                                .border(1.dp, NeonCyan.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onOpenFimPrompt()
                                }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                .testTag("open_fim_prompt_button")
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = "FIM Prompt Engine", tint = NeonCyan, modifier = Modifier.size(13.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("FIM Engine", color = NeonCyan, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }

                        // Voice Commands Recorder Button
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .onGloballyPositioned { coords ->
                                    onVoiceButtonBoundsChanged(coords.boundsInRoot())
                                }
                                .clip(RoundedCornerShape(6.dp))
                                .background(CyberSurfaceVariant)
                                .border(1.dp, CyberSurfaceBorder, RoundedCornerShape(6.dp))
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onOpenVoiceCommands()
                                }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                .testTag("open_voice_commands_button")
                        ) {
                            Icon(Icons.Default.Mic, contentDescription = "Voice", tint = NeonAmber, modifier = Modifier.size(13.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Voice", color = TextPrimary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }

                        // PDF Export Report Button
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(CyberSurfaceVariant)
                                .border(1.dp, CyberSurfaceBorder, RoundedCornerShape(6.dp))
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onOpenPdfExport()
                                }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                .testTag("open_pdf_export_button")
                        ) {
                            Icon(Icons.Default.PictureAsPdf, contentDescription = "PDF", tint = NeonRose, modifier = Modifier.size(13.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("PDF Report", color = TextPrimary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }

                        // Demo Mode Toggle
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (isDemoModeActive) NeonAmber.copy(alpha = 0.25f) else CyberSurfaceVariant)
                                .border(1.dp, if (isDemoModeActive) NeonAmber else CyberSurfaceBorder, RoundedCornerShape(6.dp))
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onToggleDemoMode()
                                }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                .testTag("toggle_demo_mode_button")
                        ) {
                            Icon(
                                Icons.Default.Science,
                                contentDescription = "Demo Mode",
                                tint = if (isDemoModeActive) NeonAmber else TextSecondary,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                if (isDemoModeActive) "DEMO ON" else "Demo",
                                color = if (isDemoModeActive) NeonAmber else TextSecondary,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // Biometric Security Hub Ribbon Button
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(
                                    if (isBiometricLocked) NeonRose.copy(alpha = 0.22f) else NeonEmerald.copy(alpha = 0.18f)
                                )
                                .border(
                                    1.dp,
                                    if (isBiometricLocked) NeonRose.copy(alpha = 0.5f) else NeonEmerald.copy(alpha = 0.45f),
                                    RoundedCornerShape(6.dp)
                                )
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    if (isBiometricLocked) {
                                        onTriggerBiometricUnlock()
                                    } else {
                                        onOpenBiometricSettings()
                                    }
                                }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                .testTag("biometric_ribbon_button")
                        ) {
                            Icon(
                                imageVector = if (isBiometricLocked) Icons.Default.Lock else Icons.Default.Fingerprint,
                                contentDescription = "Biometrics",
                                tint = if (isBiometricLocked) NeonRose else NeonEmerald,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isBiometricLocked) "LOCKED" else "Biometrics",
                                color = if (isBiometricLocked) NeonRose else NeonEmerald,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // Activity Log Troubleshooting
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(CyberSurfaceVariant)
                                .clickable(onClick = onOpenActivityLog)
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                .testTag("activity_log_button")
                        ) {
                            Icon(Icons.Default.History, contentDescription = "Activity Log", tint = NeonCyan, modifier = Modifier.size(13.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Activity", color = TextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }

                        // Interactive Coach-Mark Tour Button
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(NeonCyan.copy(alpha = 0.14f))
                                .border(1.dp, NeonCyan.copy(alpha = 0.45f), RoundedCornerShape(6.dp))
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onStartCoachTour()
                                }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                .testTag("start_coach_tour_button")
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = "Interactive Tour", tint = NeonCyan, modifier = Modifier.size(13.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Tour", color = NeonCyan, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }

                        // Shortcuts Cheat Sheet Button (?)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(CyberSurfaceVariant)
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onOpenShortcutsCheatSheet()
                                }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                .testTag("keyboard_shortcuts_button")
                        ) {
                            Icon(Icons.Default.Keyboard, contentDescription = "Shortcuts", tint = NeonCyan, modifier = Modifier.size(13.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("?", color = NeonCyan, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    // Sub-status bar: Google Auth & Telemetry status with guaranteed non-wrapping pill
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f, fill = false)
                        ) {
                            Text(
                                text = "WS: CONNECTED",
                                color = NeonEmerald,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                            Text(
                                text = " • 18ms",
                                color = TextMuted,
                                fontSize = 9.sp,
                                fontFamily = FontFamily.Monospace
                            )
                            Text(
                                text = " • ${databaseSyncState.label}",
                                color = syncColor,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.SemiBold,
                                fontFamily = FontFamily.Monospace,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        // Google Auth Pill - Guaranteed to never wrap vertically into single characters
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = NeonCyan.copy(alpha = 0.12f),
                            border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.4f)),
                            modifier = Modifier
                                .clickable(onClick = if (currentUserEmail != null) onSignOut else onSignInGoogle)
                                .testTag("google_sign_in_button")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = "User Account",
                                    tint = NeonCyan,
                                    modifier = Modifier.size(11.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = currentUserEmail?.let { email ->
                                        email.take(16) + (if (email.length > 16) "..." else "")
                                    } ?: "Sign in",
                                    color = NeonCyan,
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(3.dp))

            // DRAG HANDLE: Drag vertically to resize the top part bigger/smaller, or tap to toggle
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(20.dp)
                    .testTag("top_bar_drag_handle")
                    .pointerInput(Unit) {
                        detectVerticalDragGestures(
                            onDragEnd = {
                                if (currentHeightDp < 90f) {
                                    currentHeightDp = 52f
                                    isExpanded = false
                                } else {
                                    currentHeightDp = 180f
                                    isExpanded = true
                                }
                            },
                            onVerticalDrag = { change, dragAmount ->
                                change.consume()
                                val deltaDp = dragAmount / density.density
                                val newHeight = (currentHeightDp + deltaDp).coerceIn(48f, 240f)
                                currentHeightDp = newHeight
                                isExpanded = currentHeightDp > 90f
                            }
                        )
                    }
                    .clickable {
                        isExpanded = !isExpanded
                        currentHeightDp = if (isExpanded) 180f else 52f
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    },
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(CyberSurfaceVariant.copy(alpha = 0.7f))
                        .padding(horizontal = 14.dp, vertical = 2.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .width(26.dp)
                            .height(3.5.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(if (isExpanded || currentHeightDp > 80f) NeonCyan else TextMuted.copy(alpha = 0.8f))
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = if (isExpanded || currentHeightDp > 80f) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                        contentDescription = if (isExpanded) "Collapse Top Bar" else "Drag or Tap to Expand Top Bar",
                        tint = if (isExpanded || currentHeightDp > 80f) NeonCyan else TextMuted,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        text = if (isExpanded || currentHeightDp > 80f) "DRAG TO SHRINK" else "DRAG TO RESIZE",
                        color = if (isExpanded || currentHeightDp > 80f) NeonCyan else TextMuted,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 0.4.sp
                    )
                }
            }
        }
    }
}

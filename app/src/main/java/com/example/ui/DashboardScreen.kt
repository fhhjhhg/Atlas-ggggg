package com.example.ui

import android.Manifest
import android.os.Build
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Biotech
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Dataset
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.ViewAgenda
import androidx.compose.material.icons.filled.ViewKanban
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import android.content.Context
import android.hardware.SensorManager
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.IconButton
import androidx.compose.runtime.DisposableEffect
import com.example.data.WidgetType
import com.example.ui.components.ActivityLogDialog
import com.example.ui.components.AtlasGodmodeCockpitView
import com.example.ui.components.DiagnosticReportDialog
import com.example.ui.components.MetricDataStreamChart
import com.example.ui.components.MetricEditorDialog
import com.example.ui.components.TopBarHeader
import com.example.ui.components.WidgetContainer
import com.example.ui.components.WidgetCustomizerDialog
import com.example.util.ShakeDetector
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
import com.example.ui.widgets.ActionSimulatorWidget
import com.example.ui.widgets.AgentEnclaveWidget
import com.example.ui.widgets.ArenaScoreWidget
import com.example.ui.widgets.AssetRegistryTableWidget
import com.example.ui.widgets.BioCommonsWidget
import com.example.ui.widgets.CompoundingChartWidget
import com.example.ui.widgets.ExecutiveMetricsWidget
import com.example.ui.widgets.LiveTelemetryWidget
import com.example.ui.widgets.MegaPillarsWidget
import com.example.auth.GoogleAuthManager
import com.example.ui.widgets.DiffusersTransformersWidget
import com.example.ui.widgets.HaradaHabitWidget
import com.example.ui.widgets.HistoricalTrendChartWidget
import com.example.ui.widgets.ScientificProverWidget
import com.example.bioscience.ui.BioscienceHubScreen
import com.example.ui.widgets.BioscienceHubWidget
import com.example.ui.components.ColivingLeaseHubDialog
import com.example.ui.widgets.ColivingDigitalTwinWidget
import com.example.ui.components.BookMyColivingDialog
import com.example.ui.widgets.BookMyColivingWidget
import com.example.data.TelemetryPersonaOption
import com.example.ui.components.EmergentResearchDialog
import com.example.ui.components.MindmapCanvasScreen
import com.example.ui.components.MultiDeviceTelemetryVicoChart
import com.example.ui.components.TelemetryHealthAssessmentCard
import com.example.ui.widgets.EcosystemMindmapWidget
import com.example.ui.widgets.EmergentResearchWidget
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.HomeWork
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.CredentialManager
import java.text.NumberFormat
import java.util.Locale

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.focusable
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalHapticFeedback
import com.example.data.WorkspaceType
import com.example.ui.components.AiAssistantChatSheet
import com.example.ui.components.DashboardFeatureTour
import com.example.ui.components.GeminiPromptSettingsDialog
import com.example.ui.components.KeyboardShortcutsDialog
import com.example.ui.components.PdfReportExportDialog
import com.example.ui.components.SyncDetailsDialog
import com.example.ui.components.ThresholdAlertsDialog
import com.example.ui.components.VoiceCommandRecorderDialog
import com.example.ui.components.WidgetFocusOverlay
import com.example.ui.components.WidgetStoreDialog
import com.example.ui.widgets.ForecastingWidget
import androidx.fragment.app.FragmentActivity
import com.example.ui.components.BiometricSecurityGateway
import com.example.ui.components.BiometricSettingsDialog
import com.example.util.BiometricAuthHelper
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Hub
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import com.example.ui.components.CoachMarkTourOverlay
import com.example.ui.components.CreateFolderDialog
import com.example.ui.components.FolderManagementBar
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import com.example.ui.screens.GeminiAnalyzerSettingsScreen
import com.example.ui.widgets.AddKpiCardDialog
import com.example.ui.widgets.GodmodeSynergyWidget
import com.example.ui.widgets.KpiGridDashboardWidget

@Composable
fun DashboardScreen(
    viewModel: NexusDashboardViewModel,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }
    val focusRequester = remember { FocusRequester() }
    val haptic = LocalHapticFeedback.current
    var widgetDragBounds by remember { mutableStateOf<Rect?>(null) }
    var folderButtonBounds by remember { mutableStateOf<Rect?>(null) }
    var voiceButtonBounds by remember { mutableStateOf<Rect?>(null) }
    var hasCheckedOnboarding by remember { mutableStateOf(false) }
    var hasCheckedBiometricsOnLaunch by remember { mutableStateOf(false) }
    var hasAutoPromptedOnLaunch by remember { mutableStateOf(false) }
    val lifecycleOwner = LocalLifecycleOwner.current

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        viewModel.onNotificationPermissionResult(granted)
        viewModel.refreshNotificationPermissionStatus(context)
    }

    LaunchedEffect(context) {
        viewModel.refreshNotificationPermissionStatus(context)
    }

    // Register hardware accelerometer shake detector with lifecycle cleanup
    DisposableEffect(context) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val shakeDetector = ShakeDetector(
            shakeThresholdGForce = 2.7f,
            debounceMillis = 800L,
            onShake = {
                viewModel.triggerShakeReport(context)
            }
        )
        if (sensorManager != null) {
            shakeDetector.start(sensorManager)
        }
        onDispose {
            shakeDetector.stop()
        }
    }

    val fragmentActivity = context as? FragmentActivity
    val isDeviceCredentialAvailable = remember(context) {
        BiometricAuthHelper.isDeviceCredentialAvailable(context)
    }

    val launchBiometricPrompt: (Boolean) -> Unit = { allowDeviceCredential ->
        if (fragmentActivity != null) {
            BiometricAuthHelper.promptBiometrics(
                activity = fragmentActivity,
                title = "NexusForce Security Gateway",
                subtitle = "Biometric Verification Required",
                description = "Scan fingerprint or verify facial recognition to access confidential dashboard financials and telemetry.",
                negativeButtonText = "Use Workstation PIN",
                allowDeviceCredentialFallback = allowDeviceCredential,
                onPromptStarted = {
                    viewModel.onBiometricPromptOpened()
                },
                onSuccess = { result ->
                    val method = if (result.cryptoObject != null) {
                        "Class 3 Strong Keystore CryptoObject Verified"
                    } else {
                        "AndroidX BiometricPrompt Verified"
                    }
                    viewModel.onBiometricAuthSuccess(method)
                },
                onError = { errorCode, errString ->
                    viewModel.onBiometricAuthError(errorCode, errString.toString())
                },
                onFailed = {
                    viewModel.onBiometricAuthFailed()
                }
            )
        } else {
            viewModel.onBiometricAuthSuccess("Biometrics Verified (Dev Environment)")
        }
    }

    val triggerBiometricPrompt: () -> Unit = { launchBiometricPrompt(false) }
    val triggerDeviceCredentialPrompt: () -> Unit = { launchBiometricPrompt(true) }

    // Keep window visible on Streaming Emulator / virtual displays while BiometricSecurityGateway masks vaulted financials
    DisposableEffect(fragmentActivity) {
        val window = fragmentActivity?.window
        window?.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
        onDispose { }
    }

    // Auto re-lock dashboard when app transitions to background (ON_STOP)
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) {
                val isPrompting = viewModel.uiState.value.biometricSecurity.authState ==
                    com.example.data.BiometricAuthState.PROMPTING
                viewModel.onAppBackgrounded()
                if (!isPrompting) {
                    hasAutoPromptedOnLaunch = false
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    LaunchedEffect(Unit) {
        runCatching { focusRequester.requestFocus() }
        viewModel.loadBiometricPreferences(context)
        viewModel.loadGeminiAnalyzerSettings(context)
        val hardwareStatus = BiometricAuthHelper.checkHardwareStatus(context)
        viewModel.updateBiometricHardwareStatus(hardwareStatus)
        hasCheckedBiometricsOnLaunch = true

        viewModel.initLocalMetrics(context)
        GoogleAuthManager.attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = { user ->
                viewModel.initFirestore(context, user)
            },
            onUnauthenticated = {
                viewModel.initFirestore(context, null)
            },
            scope = coroutineScope
        )
    }

    // Automatically launch AndroidX BiometricPrompt upon app launch when locked & hardware/credential ready
    LaunchedEffect(
        hasCheckedBiometricsOnLaunch,
        state.isLockedByBiometrics,
        state.biometricSecurity.hardwareStatus
    ) {
        if (hasCheckedBiometricsOnLaunch &&
            state.isLockedByBiometrics &&
            !hasAutoPromptedOnLaunch &&
            fragmentActivity != null
        ) {
            val hwReady = state.biometricSecurity.hardwareStatus.isAvailable
            if (hwReady) {
                hasAutoPromptedOnLaunch = true
                launchBiometricPrompt(false)
            } else if (isDeviceCredentialAvailable) {
                hasAutoPromptedOnLaunch = true
                launchBiometricPrompt(true)
            }
        }
    }

    LaunchedEffect(state.isLockedByBiometrics) {
        if (!state.isLockedByBiometrics && !hasCheckedOnboarding) {
            hasCheckedOnboarding = true
            viewModel.checkFirstLaunchOnboarding(context)
        }
    }

    var isBarsMinimizedByScroll by remember { mutableStateOf(false) }
    val nestedScrollConnection = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                val delta = available.y
                if (delta < -10f) {
                    isBarsMinimizedByScroll = true
                } else if (delta > 10f) {
                    isBarsMinimizedByScroll = false
                }
                return Offset.Zero
            }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .nestedScroll(nestedScrollConnection)
            .focusRequester(focusRequester)
            .focusable()
            .onPreviewKeyEvent { event ->
                if (event.type == KeyEventType.KeyDown) {
                    val isCtrl = event.isCtrlPressed || event.isMetaPressed
                    when {
                        isCtrl && event.key == Key.S -> {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel.saveLayoutShortcut()
                            true
                        }
                        isCtrl && event.key == Key.F -> {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel.openWidgetStore()
                            true
                        }
                        isCtrl && event.key == Key.P -> {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel.openPdfExportDialog()
                            true
                        }
                        isCtrl && event.key == Key.R -> {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel.triggerManualRefresh()
                            true
                        }
                        isCtrl && event.key == Key.T -> {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel.startCoachMarkTour()
                            true
                        }
                        isCtrl && event.key == Key.D -> {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel.toggleDemoMode()
                            true
                        }
                        isCtrl && event.key == Key.L -> {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel.lockDashboardNow()
                            true
                        }
                        isCtrl && event.key == Key.Spacebar -> {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel.openAiAssistant()
                            true
                        }
                        event.key == Key.Slash || event.key == Key.Backslash -> {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel.openKeyboardShortcutsCheatSheet()
                            true
                        }
                        else -> false
                    }
                } else false
            },
        containerColor = CyberBg,
        topBar = {
            TopBarHeader(
                activeWidgetsCount = state.widgets.count { it.isEnabled },
                totalWidgetsCount = state.widgets.size,
                secondsUntilNextRefresh = state.secondsUntilNextRefresh,
                refreshIntervalSeconds = state.refreshIntervalSeconds,
                isAutoRefreshEnabled = state.isAutoRefreshEnabled,
                isRefreshing = state.isRefreshing,
                currentUserEmail = state.currentUserEmail,
                cloudSyncStatus = state.cloudSyncStatus,
                databaseSyncState = state.databaseSyncState,
                onSignInGoogle = {
                    GoogleAuthManager.signInWithGoogle(
                        context = context,
                        credentialManager = credentialManager,
                        onAuthSuccess = { user ->
                            viewModel.initFirestore(context, user)
                        },
                        onAuthError = { /* non-fatal, logged */ },
                        scope = coroutineScope
                    )
                },
                onSignOut = {
                    GoogleAuthManager.signOut(
                        context = context,
                        credentialManager = credentialManager,
                        scope = coroutineScope,
                        onSignOutComplete = {
                            viewModel.initFirestore(context, null)
                        }
                    )
                },
                isScrollMinimized = isBarsMinimizedByScroll,
                onOpenWorkflowDispatch = { viewModel.openWorkflowDispatchDialog() },
                onTriggerRefresh = { viewModel.triggerManualRefresh() },
                onToggleAutoRefresh = { viewModel.toggleAutoRefresh() },
                onSelectInterval = { viewModel.setRefreshInterval(it) },
                onOpenCustomizer = { viewModel.setCustomizerOpen(true) },
                onTriggerShakeReport = { viewModel.triggerShakeReport(context) },
                onOpenActivityLog = { viewModel.openActivityLog() },
                onOpenSyncDetails = { viewModel.openSyncDetailsDialog() },
                onApplyTemplate = { viewModel.applyDashboardTemplate(it) },
                onOpenWidgetStore = { viewModel.openWidgetStore() },
                onOpenThresholdAlerts = { viewModel.openAlertThresholdsDialog() },
                onOpenVoiceCommands = { viewModel.openVoiceRecordingDialog() },
                onOpenPdfExport = { viewModel.openPdfExportDialog() },
                onOpenAiAssistant = { viewModel.openAiAssistant() },
                onOpenGeminiAnalyzerSettings = { viewModel.openGeminiAnalyzerSettings() },
                onOpenMindmapCanvas = { viewModel.openMindmapCanvas() },
                onOpenShortcutsCheatSheet = { viewModel.openKeyboardShortcutsCheatSheet() },
                onOpenFimPrompt = { viewModel.openFimPromptDialog() },
                isDemoModeActive = state.isDemoModeActive,
                onToggleDemoMode = { viewModel.toggleDemoMode() },
                isBiometricLocked = state.isLockedByBiometrics,
                onOpenBiometricSettings = { viewModel.openBiometricSettingsDialog() },
                onTriggerBiometricUnlock = triggerBiometricPrompt,
                onStartCoachTour = { viewModel.startCoachMarkTour() },
                onVoiceButtonBoundsChanged = { voiceButtonBounds = it }
            )
        },
        bottomBar = {
            val density = LocalDensity.current
            val navBarHeightPx = with(density) { 96.dp.toPx() }
            val bottomBarTranslationY by animateFloatAsState(
                targetValue = if (isBarsMinimizedByScroll) navBarHeightPx else 0f,
                animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing),
                label = "bottomBarTranslation"
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer { translationY = bottomBarTranslationY }
            ) {
                NavigationBar(
                    containerColor = CyberSurface,
                    tonalElevation = 8.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .testTag("bottom_nav_bar")
                ) {
                    NavigationBarItem(
                        selected = state.activeTab == 0,
                        onClick = { viewModel.setActiveTab(0) },
                        icon = { Icon(Icons.Default.Dashboard, contentDescription = "Dashboard") },
                        label = { Text("Dashboard", fontSize = 10.sp, fontWeight = FontWeight.SemiBold) },
                        colors = navigationBarItemColors()
                    )
                    NavigationBarItem(
                        selected = state.activeTab == 1,
                        onClick = { viewModel.setActiveTab(1) },
                        icon = { Icon(Icons.Default.Biotech, contentDescription = "Bioscience Hub") },
                        label = { Text("Bioscience", fontSize = 10.sp, fontWeight = FontWeight.SemiBold) },
                        colors = navigationBarItemColors()
                    )
                    NavigationBarItem(
                        selected = state.activeTab == 2,
                        onClick = { viewModel.setActiveTab(2) },
                        icon = { Icon(Icons.Default.Dataset, contentDescription = "Asset Registry") },
                        label = { Text("Registry", fontSize = 10.sp, fontWeight = FontWeight.SemiBold) },
                        colors = navigationBarItemColors()
                    )
                    NavigationBarItem(
                        selected = state.activeTab == 3,
                        onClick = { viewModel.setActiveTab(3) },
                        icon = { Icon(Icons.Default.ShowChart, contentDescription = "Compounding Engine") },
                        label = { Text("Compound", fontSize = 10.sp, fontWeight = FontWeight.SemiBold) },
                        colors = navigationBarItemColors()
                    )
                    NavigationBarItem(
                        selected = state.activeTab == 4,
                        onClick = { viewModel.setActiveTab(4) },
                        icon = { Icon(Icons.Default.Terminal, contentDescription = "Telemetry Stream") },
                        label = { Text("Telemetry", fontSize = 10.sp, fontWeight = FontWeight.SemiBold) },
                        colors = navigationBarItemColors()
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(CyberBg)
        ) {
            when (state.activeTab) {
                0 -> CustomizableWidgetsView(
                    state = state,
                    viewModel = viewModel,
                    onFirstWidgetBoundsChanged = { widgetDragBounds = it },
                    onCreateFolderBoundsChanged = { folderButtonBounds = it }
                )
                1 -> BioscienceHubScreen()
                2 -> FullAssetRegistryView(
                    state = state,
                    viewModel = viewModel
                )
                3 -> InteractiveCompoundingView(
                    state = state,
                    viewModel = viewModel
                )
                4 -> FullTelemetryLogView(
                    state = state,
                    onOpenAnalyzerSettings = { viewModel.openGeminiAnalyzerSettings() },
                    onSelectTelemetryMetric = { viewModel.selectTelemetryChartMetric(it) },
                    onSelectTelemetryWindow = { viewModel.selectTelemetryChartWindow(it) },
                    onToggleTelemetryDeviceFilter = { viewModel.toggleTelemetryDeviceFilter(it) },
                    onToggleTelemetryLive = { viewModel.toggleMultiDeviceTelemetryLive() },
                    onTriggerTelemetrySampleTick = { viewModel.triggerMultiDeviceTelemetrySampleTick() },
                    onRunTelemetryAssessment = { viewModel.analyzeActiveTelemetryStream() },
                    onSelectTelemetryPersona = { viewModel.selectTelemetryAssessmentPersona(it) },
                    onToggleAutoTelemetryAssessment = { viewModel.toggleAutoTelemetryAssessment() },
                    onToggleTelemetryHealthExpanded = { viewModel.toggleTelemetryHealthCardExpanded() },
                    onDismissTelemetryAssessmentError = { viewModel.dismissTelemetryAssessmentError() }
                )
            }

            // Widget Customizer Dialog
            if (state.isCustomizerOpen) {
                WidgetCustomizerDialog(
                    widgets = state.widgets,
                    onToggleWidget = { viewModel.toggleWidget(it) },
                    onMoveUp = { viewModel.moveWidgetUp(it) },
                    onMoveDown = { viewModel.moveWidgetDown(it) },
                    onResetToDefault = { viewModel.resetWidgetsToDefault() },
                    onDismiss = { viewModel.setCustomizerOpen(false) }
                )
            }

            // Diagnostic Shake-to-Report Dialog
            if (state.isReportDialogOpen && state.capturedDiagnostics != null) {
                DiagnosticReportDialog(
                    diagnostics = state.capturedDiagnostics!!,
                    isSubmitting = state.isSubmittingReport,
                    onSubmit = { severity, userNotes ->
                        viewModel.submitBugReport(severity, userNotes)
                    },
                    onDismiss = { viewModel.dismissReportDialog() }
                )
            }

            // Activity Log Troubleshooting Dialog
            if (state.isActivityLogDialogOpen) {
                ActivityLogDialog(
                    activities = state.activityLog,
                    isAnalyzing = state.isAnalyzingActivityLog,
                    analysis = state.activityLogAnalysis,
                    analysisError = state.activityLogAnalysisError,
                    onAnalyzeWithGemini = { viewModel.analyzeActivityLogWithGemini() },
                    onOpenAnalyzerSettings = {
                        viewModel.dismissActivityLog()
                        viewModel.openGeminiAnalyzerSettings()
                    },
                    onDismiss = { viewModel.dismissActivityLog() }
                )
            }

            // User-Defined Performance Metrics Editor Dialog (Room Database)
            if (state.isMetricEditorDialogOpen) {
                MetricEditorDialog(
                    metrics = state.userPerformanceMetrics,
                    onAddMetric = { name, value, unit, cat ->
                        viewModel.addUserPerformanceMetric(name, value, unit, cat)
                    },
                    onDeleteMetric = { id ->
                        viewModel.deleteUserPerformanceMetric(id)
                    },
                    onDismiss = { viewModel.dismissMetricEditor() }
                )
            }

            // Everything Coliving Legal Hub & Digital Twin Dialog
            if (state.isColivingLeaseDialogOpen) {
                ColivingLeaseHubDialog(
                    selectedBed = state.selectedColivingBed,
                    config = state.colivingContractConfig,
                    contractText = state.generatedColivingLease,
                    isAuditing = state.isAuditingColivingLease,
                    auditSummary = state.colivingLegalAuditSummary,
                    onConfigChange = { viewModel.updateColivingContractConfig(it) },
                    onDeployTwin = { bedId, resident, type ->
                        viewModel.deployColivingTwin(bedId, resident, type)
                    },
                    onAuditWithGemini = { viewModel.auditColivingLeaseWithGemini() },
                    onDismiss = { viewModel.dismissColivingLeaseDialog() }
                )
            }

            // BookMyColiving Global Platform & Stack Workstation Dialog
            if (state.isBookMyColivingDialogOpen) {
                BookMyColivingDialog(
                    spaces = state.filteredColivingListings,
                    domains = state.domainAssets,
                    artifacts = state.softwareArtifacts,
                    hardwareBom = state.hardwareBom,
                    sowPhases = state.sowPhases,
                    operatingSops = state.operatingSops,
                    mcpServers = state.mcpServers,
                    ragDocs = state.ragDocs,
                    tokenomics = state.tokenomics,
                    dxiMetrics = state.dxiMetrics,
                    selectedVibe = state.selectedColivingVibeFilter,
                    searchQuery = state.bookMyColivingSearchQuery,
                    onFilterChange = { vibe, q -> viewModel.filterBookMyColivingSpaces(vibe, q) },
                    onDirectInquire = { id, email, name -> viewModel.submitDirectColivingInquiry(id, email, name) },
                    onDismiss = { viewModel.dismissBookMyColivingDialog() }
                )
            }

            // Emergent Research & PocketFlow Workstation Dialog
            if (state.isEmergentResearchDialogOpen) {
                EmergentResearchDialog(
                    state = state,
                    viewModel = viewModel,
                    onDismiss = { viewModel.dismissEmergentResearchDialog() }
                )
            }

            // Report submission confirmation feedback banner
            AnimatedVisibility(
                visible = state.reportSubmitSuccessBanner != null,
                enter = fadeIn() + slideInVertically(initialOffsetY = { -it }),
                exit = fadeOut() + slideOutVertically(targetOffsetY = { -it }),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(16.dp)
            ) {
                state.reportSubmitSuccessBanner?.let { message ->
                    Surface(
                        color = CyberSurface,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, NeonEmerald),
                        shadowElevation = 8.dp,
                        modifier = Modifier
                            .fillMaxWidth(0.92f)
                            .testTag("report_success_banner")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "Success",
                                    tint = NeonEmerald,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = message,
                                    color = TextPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            IconButton(
                                onClick = { viewModel.dismissSuccessBanner() },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Dismiss",
                                    tint = TextMuted,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }

            // FCM Excursion Alert Banner
            AnimatedVisibility(
                visible = state.lastFcmAlertBanner != null,
                enter = fadeIn() + slideInVertically(initialOffsetY = { -it }),
                exit = fadeOut() + slideOutVertically(targetOffsetY = { -it }),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 70.dp, start = 16.dp, end = 16.dp)
            ) {
                state.lastFcmAlertBanner?.let { alertMsg ->
                    Surface(
                        color = CyberSurface,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, NeonRose),
                        shadowElevation = 10.dp,
                        modifier = Modifier
                            .fillMaxWidth(0.92f)
                            .testTag("fcm_alert_banner")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.NotificationsActive,
                                    contentDescription = "FCM Alert",
                                    tint = NeonRose,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = alertMsg,
                                    color = TextPrimary,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    lineHeight = 15.sp
                                )
                            }
                            IconButton(
                                onClick = { viewModel.dismissFcmAlertBanner() },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Dismiss",
                                    tint = TextMuted,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }

            // PDF Report Export Dialog
            if (state.isPdfExportDialogOpen) {
                PdfReportExportDialog(
                    state = state,
                    onGenerate = { viewModel.generatePdfReport(context) },
                    onDismiss = { viewModel.dismissPdfExportDialog() }
                )
            }

            // Multi-Step Onboarding Feature Tour
            if (state.isFeatureTourActive) {
                DashboardFeatureTour(
                    currentStep = state.featureTourStepIndex,
                    onNext = { viewModel.nextTourStep() },
                    onPrevious = { viewModel.previousTourStep() },
                    onDismiss = { viewModel.dismissFeatureTour() }
                )
            }

            // Custom Gemini System Prompt & Testing Sandbox Dialog
            if (state.isGeminiPromptSettingsOpen) {
                GeminiPromptSettingsDialog(
                    state = state,
                    viewModel = viewModel,
                    onDismiss = { viewModel.dismissGeminiPromptSettings() }
                )
            }

            // Voice Command Recorder & Audio Trigger Dialog
            if (state.isVoiceRecordingDialogOpen) {
                VoiceCommandRecorderDialog(
                    state = state,
                    viewModel = viewModel,
                    onDismiss = { viewModel.dismissVoiceRecordingDialog() }
                )
            }

            // Persistent AI Assistant Natural Language Chat Sheet
            if (state.isAiAssistantOpen) {
                AiAssistantChatSheet(
                    state = state,
                    viewModel = viewModel,
                    onOpenAnalyzerSettings = {
                        viewModel.dismissAiAssistant()
                        viewModel.openGeminiAnalyzerSettings()
                    },
                    onDismiss = { viewModel.dismissAiAssistant() }
                )
            }

            // Power-User Keyboard Shortcuts Dialog
            if (state.isKeyboardShortcutsCheatSheetOpen) {
                KeyboardShortcutsDialog(
                    onDismiss = { viewModel.dismissKeyboardShortcutsCheatSheet() }
                )
            }

            // Threshold Alerts, Safe Boundaries & Local NotificationManagerCompat Dialog
            if (state.isAlertThresholdsDialogOpen) {
                ThresholdAlertsDialog(
                    rules = state.thresholdRules,
                    safeBoundaryRules = state.safeBoundaryRules,
                    alerts = state.triggeredAlerts,
                    onToggleRule = { viewModel.toggleThresholdRule(it) },
                    onToggleSafeBoundary = { viewModel.toggleSafeBoundaryRule(it) },
                    onUpdateSafeBoundary = { id, lower, upper ->
                        viewModel.updateSafeBoundaryValues(id, lower, upper)
                    },
                    onTriggerTestFcm = { viewModel.triggerSimulatedFcmAlert(it, context) },
                    onTriggerTestBoundaryBreach = { rule, breachType ->
                        viewModel.triggerSimulatedBoundaryBreach(rule, breachType, context)
                    },
                    onDismiss = { viewModel.dismissAlertThresholdsDialog() },
                    localNotificationsEnabled = state.localNotificationsEnabled,
                    hasNotificationPermission = state.notificationPermissionGranted,
                    onRequestNotificationPermission = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            viewModel.refreshNotificationPermissionStatus(context)
                        }
                    },
                    onToggleLocalNotifications = { viewModel.toggleLocalNotifications(it) },
                    onScanAllKpisNow = { viewModel.evaluateKpiThresholdsAndNotify(context) }
                )
            }

            // Fill-In-The-Middle (FIM) Prompt Engine & Domain Synthesis Dialog
            if (state.isFimPromptDialogOpen) {
                com.example.ui.components.FimPromptFormattingDialog(
                    initialDomain = com.example.ai.FimDomain.BIOTASKS,
                    onDismiss = { viewModel.dismissFimPromptDialog() },
                    onDispatchHandoff = { targetSurface, path ->
                        viewModel.recordActivity("Dispatched FIM payload to $targetSurface ($path)", "AI")
                    }
                )
            }

            // Internal 'Widget Store' Marketplace Dialog
            if (state.isWidgetStoreDialogOpen) {
                WidgetStoreDialog(
                    widgets = state.storeWidgets,
                    selectedCategory = state.selectedStoreCategory,
                    searchQuery = state.storeSearchQuery,
                    onCategorySelect = { viewModel.setStoreCategory(it) },
                    onSearchChange = { viewModel.setStoreSearchQuery(it) },
                    onInstallWidget = { viewModel.installStoreWidget(it) },
                    onDismiss = { viewModel.dismissWidgetStore() }
                )
            }

            // Database Connectivity & Room <-> Firestore Sync Details Dialog
            if (state.isSyncDetailsDialogOpen) {
                SyncDetailsDialog(
                    syncState = state.databaseSyncState,
                    lastSyncTimestamp = state.lastSyncTimestamp,
                    roomRecordsCount = state.roomRecordsCount,
                    currentUserEmail = state.currentUserEmail,
                    localSessionId = state.localSessionId,
                    syncedDeviceSessions = state.syncedDeviceSessions,
                    syncedTelemetryEventsCount = state.syncedTelemetryEventsCount,
                    lastTelemetryPushSource = state.lastTelemetryPushSource,
                    onForceSync = { viewModel.forceCloudSync() },
                    onDismiss = { viewModel.dismissSyncDetailsDialog() }
                )
            }

            // Biometric Security & Hardware Telemetry Hub Dialog
            if (state.isBiometricSettingsDialogOpen) {
                BiometricSettingsDialog(
                    config = state.biometricSecurity,
                    onDismiss = { viewModel.dismissBiometricSettingsDialog() },
                    onToggleBiometricSecurity = { viewModel.toggleBiometricSecurityEnabled(it, context) },
                    onToggleMaskFinancials = { viewModel.toggleMaskFinancialsWhenLocked(it, context) },
                    onToggleReLockOnBackground = { viewModel.toggleReLockOnBackground(it, context) },
                    onLockNow = { viewModel.lockDashboardNow() },
                    onTriggerVerifyPrompt = triggerBiometricPrompt
                )
            }

            // Focus Mode Full-Screen Overlay
            state.focusedWidget?.let { focusedWidget ->
                WidgetFocusOverlay(
                    widget = focusedWidget,
                    savedNote = state.widgetNotes[focusedWidget.id],
                    onSaveNote = { note -> viewModel.updateWidgetNote(focusedWidget.id, note) },
                    onDismiss = { viewModel.dismissWidgetFocus() }
                ) {
                    when (focusedWidget.widgetType) {
                        WidgetType.KPI_GRID_DASHBOARD -> KpiGridDashboardWidget(
                            state = state,
                            onSelectCategory = { viewModel.selectKpiCategory(it) },
                            onMoveKpi = { id, delta -> viewModel.moveKpiCard(id, delta) },
                            onSwapKpis = { src, tgt -> viewModel.swapKpiCards(src, tgt) },
                            onOpenAddKpi = { viewModel.openAddKpiDialog() },
                            isFullScreen = true
                        )
                        WidgetType.GODMODE_SYNERGY_ATLAS -> GodmodeSynergyWidget(
                            state = state,
                            onEmitSpan = { kind, svc, model, cost -> viewModel.emitOpenInferenceSpan(kind, svc, model, cost) },
                            onToggleKillSwitch = { viewModel.toggleKillSwitch(it) },
                            onToggleTask = { viewModel.toggleSynergyTask(it) },
                            onAddTask = { title, desc, cadence, stage, cat, tags, color, cost, roi, url ->
                                viewModel.addSynergyTask(title, desc, cadence, stage, cat, tags, color, cost, roi, url)
                            },
                            onSelectSynergyCategory = { viewModel.selectSynergyCategory(it) },
                            onSelectSynergySortMode = { viewModel.selectSynergySortMode(it) },
                            onToggleSuperPrompterItem = { viewModel.toggleSuperPrompterItem(it) },
                            onSuperPrompterRoleChanged = { viewModel.updateSuperPrompterRole(it) },
                            onSuperPrompterGoalChanged = { viewModel.updateSuperPrompterGoal(it) },
                            onBuildSuperPrompt = { viewModel.buildSuperPrompterBlueprint() },
                            onEnhanceSuperPromptWithGemini = { viewModel.enhanceSuperPromptWithGemini() },
                            onApplySuperPromptSystem = { viewModel.applySuperPromptAsSystemPrompt(it) },
                            onSelectOperationalProfileCategory = { viewModel.selectOperationalProfileCategory(it) },
                            onActivateOperationalProfile = { viewModel.activateOperationalProfile(it) },
                            onPluginQueryChanged = { viewModel.filterOperationalPlugins(it) },
                            onToggleOperationalWorkflow = { viewModel.toggleOperationalWorkflow(it) },
                            onAddOperationalProfile = { name, summary, cat, algo, roi, url ->
                                viewModel.addOperationalProfile(name, summary, cat, algo, roi, url)
                            },
                            onToggleOasfSkillCategory = { viewModel.toggleOasfSkillCategory(it) }
                        )
                        WidgetType.METRIC_FORECASTING -> ForecastingWidget(state = state)
                        WidgetType.ECOSYSTEM_MINDMAP -> EcosystemMindmapWidget(
                            state = state,
                            onOpenFullMindmap = { viewModel.openMindmapCanvas() },
                            onSelectClusterAndOpen = { cluster -> viewModel.openMindmapCanvas(cluster) }
                        )
                        WidgetType.LIVE_TELEMETRY -> LiveTelemetryWidget(
                            state = state,
                            onSelectMetric = { viewModel.selectTelemetryChartMetric(it) },
                            onSelectWindow = { viewModel.selectTelemetryChartWindow(it) },
                            onToggleDeviceFilter = { viewModel.toggleTelemetryDeviceFilter(it) },
                            onToggleLive = { viewModel.toggleMultiDeviceTelemetryLive() },
                            onTriggerSampleTick = { viewModel.triggerMultiDeviceTelemetrySampleTick() },
                            onRunTelemetryAssessment = { viewModel.analyzeActiveTelemetryStream() },
                            onSelectTelemetryPersona = { viewModel.selectTelemetryAssessmentPersona(it) },
                            onToggleAutoTelemetryAssessment = { viewModel.toggleAutoTelemetryAssessment() },
                            onToggleTelemetryHealthExpanded = { viewModel.toggleTelemetryHealthCardExpanded() },
                            onDismissTelemetryAssessmentError = { viewModel.dismissTelemetryAssessmentError() }
                        )
                        WidgetType.HISTORICAL_TREND_CHART -> HistoricalTrendChartWidget(
                            state = state,
                            onSelectMetric = { viewModel.setSelectedHistoricalMetric(it) },
                            onSelectRange = { viewModel.setSelectedHistoricalRange(it) },
                            onToggleLive = { viewModel.toggleHistoricalTrendLive() },
                            onSimulateTick = { viewModel.simulateHistoricalTrendTick() }
                        )
                        WidgetType.COMPOUNDING_CHART -> CompoundingChartWidget(
                            state = state,
                            onUpdateInputs = { beds, rent, cagr, market ->
                                viewModel.updateCompoundingInputs(beds, rent, cagr, market)
                            }
                        )
                        WidgetType.EXECUTIVE_METRICS -> ExecutiveMetricsWidget(
                            state = state,
                            onOpenMetricEditor = { viewModel.openMetricEditor() }
                        )
                        else -> LiveTelemetryWidget(
                            state = state,
                            onSelectMetric = { viewModel.selectTelemetryChartMetric(it) },
                            onSelectWindow = { viewModel.selectTelemetryChartWindow(it) },
                            onToggleDeviceFilter = { viewModel.toggleTelemetryDeviceFilter(it) },
                            onToggleLive = { viewModel.toggleMultiDeviceTelemetryLive() },
                            onTriggerSampleTick = { viewModel.triggerMultiDeviceTelemetrySampleTick() },
                            onRunTelemetryAssessment = { viewModel.analyzeActiveTelemetryStream() },
                            onSelectTelemetryPersona = { viewModel.selectTelemetryAssessmentPersona(it) },
                            onToggleAutoTelemetryAssessment = { viewModel.toggleAutoTelemetryAssessment() },
                            onToggleTelemetryHealthExpanded = { viewModel.toggleTelemetryHealthCardExpanded() },
                            onDismissTelemetryAssessmentError = { viewModel.dismissTelemetryAssessmentError() }
                        )
                    }
                }
            }

            // Create Folder Dialog
            if (state.isCreateFolderDialogOpen) {
                CreateFolderDialog(
                    widgets = state.widgets,
                    onCreateFolder = { name, colorHex, widgetIds, category, tags, budget, url ->
                        viewModel.createFolder(name, colorHex, widgetIds, category, tags, budget, url)
                    },
                    onDismiss = { viewModel.dismissCreateFolderDialog() }
                )
            }

            // Add KPI Card Dialog
            if (state.isAddKpiDialogOpen) {
                AddKpiCardDialog(
                    onAddKpi = { title, value, unit, trend, cat, tags, colorHex, cost, roi, url ->
                        viewModel.addKpiCard(title, value, unit, trend, cat, tags, colorHex, cost, roi, url)
                    },
                    onDismiss = { viewModel.dismissAddKpiDialog() }
                )
            }

            // First-Launch & On-Demand Interactive Spotlight Coach-Mark Overlay
            CoachMarkTourOverlay(
                isVisible = state.isCoachMarkTourActive && !state.isLockedByBiometrics,
                currentStep = state.coachTourStep,
                widgetDragBounds = widgetDragBounds,
                folderButtonBounds = folderButtonBounds,
                voiceButtonBounds = voiceButtonBounds,
                simulationMessage = state.coachMarkSimulationMessage,
                onNext = { viewModel.nextCoachTourStep() },
                onPrevious = { viewModel.previousCoachTourStep() },
                onSkip = { viewModel.dismissCoachMarkTour(context, markCompleted = true) },
                onFinish = { viewModel.dismissCoachMarkTour(context, markCompleted = true) },
                onTryWidgetSwap = {
                    val active = state.widgets.filter { it.isEnabled }.sortedBy { it.order }
                    if (active.size >= 2) {
                        viewModel.moveWidgetDown(active.first().id)
                    }
                },
                onTryOpenCreateFolder = {
                    viewModel.dismissCoachMarkTour(context, markCompleted = true)
                    viewModel.openCreateFolderDialog()
                },
                onExecuteVoiceCommand = { cmd ->
                    viewModel.executeTourVoiceCommand(cmd, context)
                }
            )
        }
    }

    // Floating Restore Pill when Navigation & Header are minimized by scrolling
    AnimatedVisibility(
        visible = isBarsMinimizedByScroll,
        enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
        modifier = Modifier
            .align(Alignment.BottomCenter)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(bottom = 12.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = CyberSurface.copy(alpha = 0.94f),
            border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.6f)),
            shadowElevation = 8.dp,
            modifier = Modifier
                .clickable { isBarsMinimizedByScroll = false }
                .testTag("btn_restore_bottom_nav")
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.KeyboardArrowUp,
                    contentDescription = "Enlarge Navigation",
                    tint = NeonCyan,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "ENLARGE TABS",
                    color = NeonCyan,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
            }
        }
    }

    // Machine-Parseable Agent Workflow Handoff & Dispatch Dialog
    if (state.isWorkflowDispatchDialogOpen) {
        com.example.ui.components.WorkflowDispatchDialog(
            state = state,
            onDismiss = { viewModel.dismissWorkflowDispatchDialog() }
        )
    }

    // Dedicated Full-Screen Gemini Telemetry Analyzer Settings Screen
    if (state.isGeminiAnalyzerSettingsOpen) {
        GeminiAnalyzerSettingsScreen(
            settings = state.geminiAnalyzerSettings,
            testScenarios = state.testScenarios,
            selectedScenario = state.selectedTestScenario,
            isTestingProbe = state.isTestingPrompt,
            lastEvaluation = state.lastPromptEvaluation,
            onUpdateSettings = { viewModel.updateGeminiAnalyzerSettings(it) },
            onSelectPreset = { viewModel.applyAnalyzerPreset(it) },
            onResetPromptText = { viewModel.resetGeminiSystemPromptToDefault() },
            onSelectScenario = { viewModel.selectTestScenario(it) },
            onRunProbe = { viewModel.runPromptTestSimulation() },
            onResetDefaults = { viewModel.resetGeminiAnalyzerSettings(context) },
            onSaveAndApply = { viewModel.saveGeminiAnalyzerSettings(context) },
            onNavigateBack = { viewModel.dismissGeminiAnalyzerSettings() }
        )
    }

    // Full-Screen Interactive Atlas Godmode Mindmap Canvas
    if (state.isMindmapCanvasOpen) {
        MindmapCanvasScreen(
            graphState = state.mindmapGraph,
            onSelectNode = { viewModel.selectMindmapNode(it) },
            onSelectCluster = { viewModel.selectMindmapCluster(it) },
            onSelectLayoutMode = { viewModel.setMindmapLayoutMode(it) },
            onSearchQueryChange = { viewModel.setMindmapSearchQuery(it) },
            onMoveNode = { nodeId, dx, dy -> viewModel.moveMindmapNode(nodeId, dx, dy) },
            onAddNode = { title, subtitle, cluster, badge, url, parentId, rel ->
                viewModel.addMindmapNode(title, subtitle, cluster, badge, url, parentId, rel)
            },
            onConnectNodes = { fromId, toId, rel ->
                viewModel.connectMindmapNodes(fromId, toId, rel)
            },
            onEmitNodeTelemetry = { node -> viewModel.emitTelemetryFromMindmapNode(node) },
            onNavigateBack = { viewModel.dismissMindmapCanvas() }
        )
    }

    // Full-screen Biometric Security Gateway covering TopBar, NavigationBar, and all Dashboard tabs
    if (state.isLockedByBiometrics) {
        BackHandler(enabled = true) {
            fragmentActivity?.moveTaskToBack(true)
        }
        BiometricSecurityGateway(
            config = state.biometricSecurity,
            onTriggerBiometricPrompt = triggerBiometricPrompt,
            onTriggerDeviceCredentialPrompt = triggerDeviceCredentialPrompt,
            isDeviceCredentialAvailable = isDeviceCredentialAvailable,
            onUnlockWithPin = { pin -> viewModel.unlockWithFallbackPin(pin) },
            onBypassForTesting = {
                viewModel.onBiometricAuthSuccess("Bypassed via Debug Mode")
            }
        )
    }
    }
}

@Composable
private fun CustomizableWidgetsView(
    state: DashboardUiState,
    viewModel: NexusDashboardViewModel,
    onFirstWidgetBoundsChanged: (Rect) -> Unit = {},
    onCreateFolderBoundsChanged: (Rect) -> Unit = {}
) {
    val haptic = LocalHapticFeedback.current
    val selectedFolder = remember(state.folders, state.selectedFolderId) {
        state.folders.find { it.id == state.selectedFolderId }
    }
    val activeWidgets = state.widgets.filter { widget ->
        val matchesWorkspace = state.currentWorkspace == WorkspaceType.ALL ||
            widget.widgetType in state.currentWorkspace.includedWidgetTypes
        val matchesFolder = selectedFolder == null || widget.id in selectedFolder.widgetIds
        widget.isEnabled && matchesWorkspace && matchesFolder
    }.sortedBy { it.order }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("customizable_widgets_list"),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                // Workspace Selector Chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "WORKSPACE:",
                        color = TextSecondary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                    WorkspaceType.values().forEach { ws ->
                        FilterChip(
                            selected = state.currentWorkspace == ws,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                viewModel.setWorkspace(ws)
                            },
                            label = { Text(ws.label, fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NeonCyan.copy(alpha = 0.2f),
                                selectedLabelColor = NeonCyan,
                                containerColor = CyberSurface,
                                labelColor = TextSecondary
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = state.currentWorkspace == ws,
                                borderColor = CyberSurfaceBorder,
                                selectedBorderColor = NeonCyan
                            ),
                            modifier = Modifier.testTag("workspace_chip_${ws.name}")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Folder Management Strip
                FolderManagementBar(
                    folders = state.folders,
                    selectedFolderId = state.selectedFolderId,
                    onSelectFolder = { viewModel.selectFolder(it) },
                    onOpenCreateFolder = { viewModel.openCreateFolderDialog() },
                    onDeleteFolder = { viewModel.deleteFolder(it) },
                    onCreateFolderBoundsChanged = onCreateFolderBoundsChanged
                )

                if (state.isDemoModeActive) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("demo_mode_banner"),
                        shape = RoundedCornerShape(8.dp),
                        color = NeonAmber.copy(alpha = 0.15f),
                        border = BorderStroke(1.dp, NeonAmber.copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Science, contentDescription = null, tint = NeonAmber, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "DEMO SIMULATION ACTIVE (Randomized Synthetic Data)",
                                    color = NeonAmber,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = "Exit Demo",
                                color = TextPrimary,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    viewModel.toggleDemoMode()
                                }
                            )
                        }
                    }
                }
            }
        }

        itemsIndexed(activeWidgets, key = { _, item -> item.id }) { index, widget ->
            val isFirst = index == 0
            val isLast = index == activeWidgets.size - 1
            val itemBoundsModifier = if (isFirst) {
                Modifier.onGloballyPositioned { coords ->
                    onFirstWidgetBoundsChanged(coords.boundsInRoot())
                }
            } else {
                Modifier
            }

            when (widget.widgetType) {
                WidgetType.EXECUTIVE_METRICS -> {
                    WidgetContainer(
                        widget = widget,
                        icon = Icons.Default.Analytics,
                        accentColor = NeonCyan,
                        onMoveUp = { viewModel.moveWidgetUp(widget.id) },
                        onMoveDown = { viewModel.moveWidgetDown(widget.id) },
                        onHide = { viewModel.toggleWidget(widget.id) },
                        onFocus = { viewModel.openWidgetFocus(widget) },
                        isFirst = isFirst,
                        isLast = isLast,
                        modifier = itemBoundsModifier
                    ) {
                        ExecutiveMetricsWidget(
                            state = state,
                            onOpenMetricEditor = { viewModel.openMetricEditor() }
                        )
                    }
                }
                WidgetType.KPI_GRID_DASHBOARD -> {
                    WidgetContainer(
                        widget = widget,
                        icon = Icons.Default.GridView,
                        accentColor = NeonEmerald,
                        onMoveUp = { viewModel.moveWidgetUp(widget.id) },
                        onMoveDown = { viewModel.moveWidgetDown(widget.id) },
                        onHide = { viewModel.toggleWidget(widget.id) },
                        onFocus = { viewModel.openWidgetFocus(widget) },
                        isFirst = isFirst,
                        isLast = isLast,
                        modifier = itemBoundsModifier
                    ) {
                        KpiGridDashboardWidget(
                            state = state,
                            onSelectCategory = { viewModel.selectKpiCategory(it) },
                            onMoveKpi = { id, delta -> viewModel.moveKpiCard(id, delta) },
                            onSwapKpis = { src, tgt -> viewModel.swapKpiCards(src, tgt) },
                            onOpenAddKpi = { viewModel.openAddKpiDialog() }
                        )
                    }
                }
                WidgetType.GODMODE_SYNERGY_ATLAS -> {
                    WidgetContainer(
                        widget = widget,
                        icon = Icons.Default.Hub,
                        accentColor = NeonViolet,
                        onMoveUp = { viewModel.moveWidgetUp(widget.id) },
                        onMoveDown = { viewModel.moveWidgetDown(widget.id) },
                        onHide = { viewModel.toggleWidget(widget.id) },
                        onFocus = { viewModel.openWidgetFocus(widget) },
                        isFirst = isFirst,
                        isLast = isLast,
                        modifier = itemBoundsModifier
                    ) {
                        GodmodeSynergyWidget(
                            state = state,
                            onEmitSpan = { kind, svc, model, cost -> viewModel.emitOpenInferenceSpan(kind, svc, model, cost) },
                            onToggleKillSwitch = { viewModel.toggleKillSwitch(it) },
                            onToggleTask = { viewModel.toggleSynergyTask(it) },
                            onAddTask = { title, desc, cadence, stage, cat, tags, color, cost, roi, url ->
                                viewModel.addSynergyTask(title, desc, cadence, stage, cat, tags, color, cost, roi, url)
                            },
                            onSelectSynergyCategory = { viewModel.selectSynergyCategory(it) },
                            onSelectSynergySortMode = { viewModel.selectSynergySortMode(it) },
                            onToggleSuperPrompterItem = { viewModel.toggleSuperPrompterItem(it) },
                            onSuperPrompterRoleChanged = { viewModel.updateSuperPrompterRole(it) },
                            onSuperPrompterGoalChanged = { viewModel.updateSuperPrompterGoal(it) },
                            onBuildSuperPrompt = { viewModel.buildSuperPrompterBlueprint() },
                            onEnhanceSuperPromptWithGemini = { viewModel.enhanceSuperPromptWithGemini() },
                            onApplySuperPromptSystem = { viewModel.applySuperPromptAsSystemPrompt(it) },
                            onSelectOperationalProfileCategory = { viewModel.selectOperationalProfileCategory(it) },
                            onActivateOperationalProfile = { viewModel.activateOperationalProfile(it) },
                            onPluginQueryChanged = { viewModel.filterOperationalPlugins(it) },
                            onToggleOperationalWorkflow = { viewModel.toggleOperationalWorkflow(it) },
                            onAddOperationalProfile = { name, summary, cat, algo, roi, url ->
                                viewModel.addOperationalProfile(name, summary, cat, algo, roi, url)
                            },
                            onToggleOasfSkillCategory = { viewModel.toggleOasfSkillCategory(it) }
                        )
                    }
                }
                WidgetType.ARENA_SCORE -> {
                    WidgetContainer(
                        widget = widget,
                        icon = Icons.Default.AutoAwesome,
                        accentColor = NeonEmerald,
                        onMoveUp = { viewModel.moveWidgetUp(widget.id) },
                        onMoveDown = { viewModel.moveWidgetDown(widget.id) },
                        onHide = { viewModel.toggleWidget(widget.id) },
                        isFirst = isFirst,
                        isLast = isLast
                    ) {
                        ArenaScoreWidget(state = state)
                    }
                }
                WidgetType.LIVE_TELEMETRY -> {
                    WidgetContainer(
                        widget = widget,
                        icon = Icons.Default.Terminal,
                        accentColor = NeonCyan,
                        onMoveUp = { viewModel.moveWidgetUp(widget.id) },
                        onMoveDown = { viewModel.moveWidgetDown(widget.id) },
                        onHide = { viewModel.toggleWidget(widget.id) },
                        isFirst = isFirst,
                        isLast = isLast
                    ) {
                        LiveTelemetryWidget(
                            state = state,
                            onSelectMetric = { viewModel.selectTelemetryChartMetric(it) },
                            onSelectWindow = { viewModel.selectTelemetryChartWindow(it) },
                            onToggleDeviceFilter = { viewModel.toggleTelemetryDeviceFilter(it) },
                            onToggleLive = { viewModel.toggleMultiDeviceTelemetryLive() },
                            onTriggerSampleTick = { viewModel.triggerMultiDeviceTelemetrySampleTick() },
                            onRunTelemetryAssessment = { viewModel.analyzeActiveTelemetryStream() },
                            onSelectTelemetryPersona = { viewModel.selectTelemetryAssessmentPersona(it) },
                            onToggleAutoTelemetryAssessment = { viewModel.toggleAutoTelemetryAssessment() },
                            onToggleTelemetryHealthExpanded = { viewModel.toggleTelemetryHealthCardExpanded() },
                            onDismissTelemetryAssessmentError = { viewModel.dismissTelemetryAssessmentError() }
                        )
                    }
                }
                WidgetType.COMPOUNDING_CHART -> {
                    WidgetContainer(
                        widget = widget,
                        icon = Icons.Default.ShowChart,
                        accentColor = NeonAmber,
                        onMoveUp = { viewModel.moveWidgetUp(widget.id) },
                        onMoveDown = { viewModel.moveWidgetDown(widget.id) },
                        onHide = { viewModel.toggleWidget(widget.id) },
                        isFirst = isFirst,
                        isLast = isLast
                    ) {
                        CompoundingChartWidget(
                            state = state,
                            onUpdateInputs = { beds, rent, cagr, market ->
                                viewModel.updateCompoundingInputs(beds, rent, cagr, market)
                            }
                        )
                    }
                }
                WidgetType.HISTORICAL_TREND_CHART -> {
                    WidgetContainer(
                        widget = widget,
                        icon = Icons.Default.TrendingUp,
                        accentColor = NeonCyan,
                        onMoveUp = { viewModel.moveWidgetUp(widget.id) },
                        onMoveDown = { viewModel.moveWidgetDown(widget.id) },
                        onHide = { viewModel.toggleWidget(widget.id) },
                        isFirst = isFirst,
                        isLast = isLast
                    ) {
                        HistoricalTrendChartWidget(
                            state = state,
                            onSelectMetric = { viewModel.setSelectedHistoricalMetric(it) },
                            onSelectRange = { viewModel.setSelectedHistoricalRange(it) },
                            onToggleLive = { viewModel.toggleHistoricalTrendLive() },
                            onSimulateTick = { viewModel.simulateHistoricalTrendTick() }
                        )
                    }
                }
                WidgetType.ASSET_REGISTRY -> {
                    WidgetContainer(
                        widget = widget,
                        icon = Icons.Default.Dataset,
                        accentColor = NeonViolet,
                        onMoveUp = { viewModel.moveWidgetUp(widget.id) },
                        onMoveDown = { viewModel.moveWidgetDown(widget.id) },
                        onHide = { viewModel.toggleWidget(widget.id) },
                        isFirst = isFirst,
                        isLast = isLast
                    ) {
                        AssetRegistryTableWidget(
                            state = state,
                            onSearchChange = { viewModel.filterAssets(it) }
                        )
                    }
                }
                WidgetType.MEGA_PILLARS -> {
                    WidgetContainer(
                        widget = widget,
                        icon = Icons.Default.ViewKanban,
                        accentColor = NeonCyan,
                        onMoveUp = { viewModel.moveWidgetUp(widget.id) },
                        onMoveDown = { viewModel.moveWidgetDown(widget.id) },
                        onHide = { viewModel.toggleWidget(widget.id) },
                        isFirst = isFirst,
                        isLast = isLast
                    ) {
                        MegaPillarsWidget(state = state)
                    }
                }
                WidgetType.BIOCOMMONS_MATRIX -> {
                    WidgetContainer(
                        widget = widget,
                        icon = Icons.Default.Biotech,
                        accentColor = NeonEmerald,
                        onMoveUp = { viewModel.moveWidgetUp(widget.id) },
                        onMoveDown = { viewModel.moveWidgetDown(widget.id) },
                        onHide = { viewModel.toggleWidget(widget.id) },
                        isFirst = isFirst,
                        isLast = isLast
                    ) {
                        BioCommonsWidget(state = state)
                    }
                }
                WidgetType.DIFFUSERS_TRANSFORMERS -> {
                    WidgetContainer(
                        widget = widget,
                        icon = Icons.Default.Science,
                        accentColor = NeonCyan,
                        onMoveUp = { viewModel.moveWidgetUp(widget.id) },
                        onMoveDown = { viewModel.moveWidgetDown(widget.id) },
                        onHide = { viewModel.toggleWidget(widget.id) },
                        isFirst = isFirst,
                        isLast = isLast
                    ) {
                        DiffusersTransformersWidget(state = state)
                    }
                }
                WidgetType.SCIENTIFIC_PROVER -> {
                    WidgetContainer(
                        widget = widget,
                        icon = Icons.Default.Calculate,
                        accentColor = NeonAmber,
                        onMoveUp = { viewModel.moveWidgetUp(widget.id) },
                        onMoveDown = { viewModel.moveWidgetDown(widget.id) },
                        onHide = { viewModel.toggleWidget(widget.id) },
                        isFirst = isFirst,
                        isLast = isLast
                    ) {
                        ScientificProverWidget(state = state)
                    }
                }
                WidgetType.HARADA_HABIT_MATRIX -> {
                    WidgetContainer(
                        widget = widget,
                        icon = Icons.Default.CheckCircle,
                        accentColor = NeonEmerald,
                        onMoveUp = { viewModel.moveWidgetUp(widget.id) },
                        onMoveDown = { viewModel.moveWidgetDown(widget.id) },
                        onHide = { viewModel.toggleWidget(widget.id) },
                        isFirst = isFirst,
                        isLast = isLast
                    ) {
                        HaradaHabitWidget(state = state)
                    }
                }
                WidgetType.ACTION_SIMULATOR -> {
                    WidgetContainer(
                        widget = widget,
                        icon = Icons.Default.PlayCircle,
                        accentColor = NeonRose,
                        onMoveUp = { viewModel.moveWidgetUp(widget.id) },
                        onMoveDown = { viewModel.moveWidgetDown(widget.id) },
                        onHide = { viewModel.toggleWidget(widget.id) },
                        isFirst = isFirst,
                        isLast = isLast
                    ) {
                        ActionSimulatorWidget(
                            state = state,
                            onExecuteWin = { viewModel.executeActionWin(it) }
                        )
                    }
                }
                WidgetType.AGENTIC_ENCLAVE -> {
                    WidgetContainer(
                        widget = widget,
                        icon = Icons.Default.Hub,
                        accentColor = NeonViolet,
                        onMoveUp = { viewModel.moveWidgetUp(widget.id) },
                        onMoveDown = { viewModel.moveWidgetDown(widget.id) },
                        onHide = { viewModel.toggleWidget(widget.id) },
                        isFirst = isFirst,
                        isLast = isLast
                    ) {
                        AgentEnclaveWidget(state = state)
                    }
                }
                WidgetType.BIOSCIENCE_HUB -> {
                    WidgetContainer(
                        widget = widget,
                        icon = Icons.Default.Biotech,
                        accentColor = NeonCyan,
                        onMoveUp = { viewModel.moveWidgetUp(widget.id) },
                        onMoveDown = { viewModel.moveWidgetDown(widget.id) },
                        onHide = { viewModel.toggleWidget(widget.id) },
                        isFirst = isFirst,
                        isLast = isLast
                    ) {
                        BioscienceHubWidget(
                            state = state,
                            onOpenBioscience = { viewModel.setActiveTab(1) }
                        )
                    }
                }
                WidgetType.COLIVING_DIGITAL_TWIN -> {
                    WidgetContainer(
                        widget = widget,
                        icon = Icons.Default.HomeWork,
                        accentColor = NeonCyan,
                        onMoveUp = { viewModel.moveWidgetUp(widget.id) },
                        onMoveDown = { viewModel.moveWidgetDown(widget.id) },
                        onHide = { viewModel.toggleWidget(widget.id) },
                        isFirst = isFirst,
                        isLast = isLast
                    ) {
                        ColivingDigitalTwinWidget(
                            state = state,
                            onOpenBedContract = { bed -> viewModel.openColivingLeaseDialog(bed) },
                            onOpenHub = { viewModel.openColivingLeaseDialog(null) }
                        )
                    }
                }
                WidgetType.BOOK_MY_COLIVING -> {
                    WidgetContainer(
                        widget = widget,
                        icon = Icons.Default.Apartment,
                        accentColor = NeonEmerald,
                        onMoveUp = { viewModel.moveWidgetUp(widget.id) },
                        onMoveDown = { viewModel.moveWidgetDown(widget.id) },
                        onHide = { viewModel.toggleWidget(widget.id) },
                        isFirst = isFirst,
                        isLast = isLast
                    ) {
                        BookMyColivingWidget(
                            state = state,
                            onOpenHub = { viewModel.openBookMyColivingDialog() }
                        )
                    }
                }
                WidgetType.EMERGENT_RESEARCH_KNOWLEDGE -> {
                    WidgetContainer(
                        widget = widget,
                        icon = Icons.Default.MenuBook,
                        accentColor = NeonCyan,
                        onMoveUp = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel.moveWidgetUp(widget.id)
                        },
                        onMoveDown = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel.moveWidgetDown(widget.id)
                        },
                        onHide = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel.toggleWidget(widget.id)
                        },
                        onFocus = { viewModel.openWidgetFocus(widget) },
                        isFirst = isFirst,
                        isLast = isLast
                    ) {
                        EmergentResearchWidget(
                            state = state,
                            onOpenHub = { viewModel.openEmergentResearchDialog() }
                        )
                    }
                }
                WidgetType.METRIC_FORECASTING -> {
                    WidgetContainer(
                        widget = widget,
                        icon = Icons.Default.TrendingUp,
                        accentColor = NeonCyan,
                        onMoveUp = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel.moveWidgetUp(widget.id)
                        },
                        onMoveDown = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel.moveWidgetDown(widget.id)
                        },
                        onHide = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel.toggleWidget(widget.id)
                        },
                        onFocus = { viewModel.openWidgetFocus(widget) },
                        isFirst = isFirst,
                        isLast = isLast
                    ) {
                        ForecastingWidget(state = state)
                    }
                }
                WidgetType.ECOSYSTEM_MINDMAP -> {
                    WidgetContainer(
                        widget = widget,
                        icon = Icons.Default.Hub,
                        accentColor = NeonEmerald,
                        onMoveUp = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel.moveWidgetUp(widget.id)
                        },
                        onMoveDown = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel.moveWidgetDown(widget.id)
                        },
                        onHide = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel.toggleWidget(widget.id)
                        },
                        onFocus = { viewModel.openWidgetFocus(widget) },
                        isFirst = isFirst,
                        isLast = isLast
                    ) {
                        EcosystemMindmapWidget(
                            state = state,
                            onOpenFullMindmap = { viewModel.openMindmapCanvas() },
                            onSelectClusterAndOpen = { cluster -> viewModel.openMindmapCanvas(cluster) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FullAssetRegistryView(
    state: DashboardUiState,
    viewModel: NexusDashboardViewModel
) {
    val currencyFormat = NumberFormat.getCurrencyInstance(Locale.US).apply {
        maximumFractionDigits = 0
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("full_asset_registry_view"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text(
                text = "MASTER ASSET & SKU REGISTRY",
                color = TextPrimary,
                fontWeight = FontWeight.Black,
                fontSize = 18.sp
            )
            Text(
                text = "${state.assets.size} Assets • Real Estate, APIs, Mobile APKs & Tool SDKs",
                color = TextSecondary,
                fontSize = 12.sp
            )
            Spacer(modifier = Modifier.height(10.dp))
            AssetRegistryTableWidget(
                state = state,
                onSearchChange = { viewModel.filterAssets(it) }
            )
            Spacer(modifier = Modifier.height(10.dp))
        }

        items(state.filteredAssets) { asset ->
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = CyberSurface,
                border = androidx.compose.foundation.BorderStroke(1.dp, CyberSurfaceBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = asset.id,
                            color = NeonCyan,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                        Box(
                            modifier = Modifier
                                .background(NeonEmerald.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = asset.status,
                                color = NeonEmerald,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = asset.name,
                        color = TextPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "${asset.assetType} • ${asset.category}",
                        color = TextSecondary,
                        fontSize = 11.sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("MONETIZATION STREAM", color = TextMuted, fontSize = 9.sp)
                            Text(asset.monetization, color = NeonViolet, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("MONTHLY YIELD / VAL", color = TextMuted, fontSize = 9.sp)
                            Text(
                                text = "${currencyFormat.format(asset.monthlyYieldUsd)} / ${currencyFormat.format(asset.valuationUsd)}",
                                color = TextPrimary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InteractiveCompoundingView(
    state: DashboardUiState,
    viewModel: NexusDashboardViewModel
) {
    var compoundingMode by remember { mutableIntStateOf(0) }
    val currencyFormat = NumberFormat.getCurrencyInstance(Locale.US).apply {
        maximumFractionDigits = 0
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("interactive_compounding_view")
    ) {
        Surface(
            color = CyberSurface,
            border = BorderStroke(1.dp, CyberSurfaceBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (compoundingMode == 0) NeonCyan.copy(alpha = 0.2f) else CyberSurfaceVariant,
                    border = BorderStroke(1.dp, if (compoundingMode == 0) NeonCyan else CyberSurfaceBorder),
                    modifier = Modifier
                        .weight(1.2f)
                        .clickable { compoundingMode = 0 }
                        .testTag("btn_mode_master_cockpit")
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 8.dp)) {
                        Text(
                            text = "ATLAS MASTER COCKPIT",
                            color = if (compoundingMode == 0) NeonCyan else TextSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (compoundingMode == 1) NeonViolet.copy(alpha = 0.2f) else CyberSurfaceVariant,
                    border = BorderStroke(1.dp, if (compoundingMode == 1) NeonViolet else CyberSurfaceBorder),
                    modifier = Modifier
                        .weight(1f)
                        .clickable { compoundingMode = 1 }
                        .testTag("btn_mode_15yr_velocity")
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 8.dp)) {
                        Text(
                            text = "15-YR VELOCITY",
                            color = if (compoundingMode == 1) NeonViolet else TextSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }
        }

        if (compoundingMode == 0) {
            AtlasGodmodeCockpitView(modifier = Modifier.fillMaxSize())
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Text(
                        text = "15-YEAR WEALTH VELOCITY ENGINE",
                color = TextPrimary,
                fontWeight = FontWeight.Black,
                fontSize = 18.sp
            )
            Text(
                text = "Dual-LLC AssetCo & OpCo Compounding Cash Flow Simulator",
                color = TextSecondary,
                fontSize = 12.sp
            )

            Spacer(modifier = Modifier.height(14.dp))

            CompoundingChartWidget(
                state = state,
                onUpdateInputs = { beds, rent, cagr, market ->
                    viewModel.updateCompoundingInputs(beds, rent, cagr, market)
                }
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Interactive Sliders for Sensitivity Analysis
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = CyberSurface,
                border = androidx.compose.foundation.BorderStroke(1.dp, CyberSurfaceBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "SENSITIVITY PARAMETERS",
                        color = NeonCyan,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Beds slider
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Co-Living Beds Count", color = TextSecondary, fontSize = 11.sp)
                        Text("${state.bedCount} Beds", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    }
                    Slider(
                        value = state.bedCount.toFloat(),
                        onValueChange = { viewModel.updateCompoundingInputs(beds = it.toInt()) },
                        valueRange = 10f..80f,
                        steps = 14,
                        colors = sliderColors()
                    )

                    // Rent per bed slider
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Monthly Rent Per Bed", color = TextSecondary, fontSize = 11.sp)
                        Text("$${state.rentPerBed.toInt()}/bed", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    }
                    Slider(
                        value = state.rentPerBed.toFloat(),
                        onValueChange = { viewModel.updateCompoundingInputs(rent = it.toDouble()) },
                        valueRange = 500f..1500f,
                        steps = 20,
                        colors = sliderColors()
                    )
                }
            }
        }

        item {
            Text(
                text = "15-YEAR MILESTONE SCHEDULE",
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
        }

        items(state.compoundingYears) { milestone ->
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                color = CyberSurfaceVariant,
                border = androidx.compose.foundation.BorderStroke(1.dp, CyberSurfaceBorder.copy(alpha = 0.6f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "YEAR ${milestone.year}",
                            color = NeonAmber,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = "Gross: ${currencyFormat.format(milestone.grossRevenue)}",
                            color = TextMuted,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = currencyFormat.format(milestone.liquidPortfolio),
                            color = NeonCyan,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = "Net: ${currencyFormat.format(milestone.netCashFlow)}/yr",
                            color = NeonEmerald,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }
        }
    }
}
}
}

@Composable
private fun FullTelemetryLogView(
    state: DashboardUiState,
    onOpenAnalyzerSettings: () -> Unit = {},
    onSelectTelemetryMetric: (com.example.data.TelemetryChartMetric) -> Unit = {},
    onSelectTelemetryWindow: (com.example.data.TelemetryChartWindow) -> Unit = {},
    onToggleTelemetryDeviceFilter: (String) -> Unit = {},
    onToggleTelemetryLive: () -> Unit = {},
    onTriggerTelemetrySampleTick: () -> Unit = {},
    onRunTelemetryAssessment: () -> Unit = {},
    onSelectTelemetryPersona: (TelemetryPersonaOption) -> Unit = {},
    onToggleAutoTelemetryAssessment: () -> Unit = {},
    onToggleTelemetryHealthExpanded: () -> Unit = {},
    onDismissTelemetryAssessmentError: () -> Unit = {}
) {
    val analyzerSettings = state.geminiAnalyzerSettings
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("full_telemetry_log_view"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Text(
                text = "LIVE SYSTEM TELEMETRY LEDGER",
                color = TextPrimary,
                fontWeight = FontWeight.Black,
                fontSize = 18.sp
            )
            Text(
                text = "Real-time subagent task traces, Ed25519 commercial signatures, and WAL checkpoints",
                color = TextSecondary,
                fontSize = 12.sp
            )
            Spacer(modifier = Modifier.height(10.dp))

            // Gemini Telemetry Analyzer Configuration Banner
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("telemetry_analyzer_config_card"),
                shape = RoundedCornerShape(12.dp),
                color = CyberSurface,
                border = BorderStroke(1.dp, NeonViolet.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "GEMINI TELEMETRY ANALYZER",
                            color = NeonViolet,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = "${analyzerSettings.inferenceParams.primaryModel.displayName} • " +
                                "Weights ${analyzerSettings.weights.anomalyPct}/${analyzerSettings.weights.rootCausePct}/" +
                                "${analyzerSettings.weights.financialPct}/${analyzerSettings.weights.remediationPct} • " +
                                "Safety ${analyzerSettings.safetyFilters.activeFilterProfileLabel}",
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = onOpenAnalyzerSettings,
                        modifier = Modifier.testTag("btn_telemetry_open_ai_settings"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NeonViolet.copy(alpha = 0.22f),
                            contentColor = NeonCyan
                        ),
                        border = BorderStroke(1.dp, NeonViolet),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Tune,
                            contentDescription = "Configure Gemini Analyzer",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Tune AI", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            MultiDeviceTelemetryVicoChart(
                series = state.deviceTelemetrySeries,
                selectedMetric = state.selectedTelemetryChartMetric,
                selectedWindow = state.selectedTelemetryChartWindow,
                selectedDeviceIds = state.selectedTelemetryDeviceIds,
                isLive = state.isMultiDeviceTelemetryLive,
                isCloudMultiDevice = state.syncedDeviceSessions.isNotEmpty(),
                onSelectMetric = onSelectTelemetryMetric,
                onSelectWindow = onSelectTelemetryWindow,
                onToggleDeviceFilter = onToggleTelemetryDeviceFilter,
                onToggleLive = onToggleTelemetryLive,
                onTriggerSampleTick = onTriggerTelemetrySampleTick
            )

            Spacer(modifier = Modifier.height(10.dp))

            TelemetryHealthAssessmentCard(
                assessment = state.latestTelemetryHealthAssessment,
                isAnalyzing = state.isAnalyzingTelemetryStream,
                errorMessage = state.telemetryAssessmentError,
                selectedPersona = state.selectedTelemetryAssessmentPersona,
                isAutoAssessmentEnabled = state.isAutoTelemetryAssessmentEnabled,
                isExpanded = state.isTelemetryHealthCardExpanded,
                onRunAssessment = onRunTelemetryAssessment,
                onSelectPersona = onSelectTelemetryPersona,
                onToggleAutoAssessment = onToggleAutoTelemetryAssessment,
                onToggleExpanded = onToggleTelemetryHealthExpanded,
                onDismissError = onDismissTelemetryAssessmentError,
                modifier = Modifier.padding(bottom = 6.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))
        }

        items(state.telemetryFeed) { event ->
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                color = CyberSurface,
                border = androidx.compose.foundation.BorderStroke(1.dp, CyberSurfaceBorder)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = event.timeLabel,
                                color = TextMuted,
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "[${event.pillarId}]",
                                color = NeonViolet,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = event.nodeName,
                                color = NeonCyan,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                fontFamily = FontFamily.Monospace
                            )
                        }

                        Text(
                            text = event.deltaImpact,
                            color = NeonEmerald,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = event.message,
                        color = TextPrimary,
                        fontSize = 12.sp,
                        lineHeight = 16.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun navigationBarItemColors() = NavigationBarItemDefaults.colors(
    selectedIconColor = Color.Black,
    selectedTextColor = NeonCyan,
    indicatorColor = NeonCyan,
    unselectedIconColor = TextSecondary,
    unselectedTextColor = TextSecondary
)

@Composable
private fun sliderColors() = SliderDefaults.colors(
    thumbColor = NeonCyan,
    activeTrackColor = NeonCyan,
    inactiveTrackColor = CyberSurfaceBorder
)

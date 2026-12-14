package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AnalyzerSettingsPreset
import com.example.data.GeminiAnalyzerSettingsState
import com.example.data.PromptTestEvaluation
import com.example.data.PromptTestScenario

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GeminiAnalyzerSettingsScreen(
    settings: GeminiAnalyzerSettingsState,
    testScenarios: List<PromptTestScenario>,
    selectedScenario: PromptTestScenario?,
    isTestingProbe: Boolean,
    lastEvaluation: PromptTestEvaluation?,
    onUpdateSettings: (GeminiAnalyzerSettingsState) -> Unit,
    onSelectPreset: (AnalyzerSettingsPreset) -> Unit,
    onResetPromptText: () -> Unit,
    onSelectScenario: (PromptTestScenario) -> Unit,
    onRunProbe: () -> Unit,
    onResetDefaults: () -> Unit,
    onSaveAndApply: () -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(enabled = true) {
        onNavigateBack()
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .testTag("gemini_analyzer_settings_screen"),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = stringResource(R.string.gemini_analyzer_settings_title),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = stringResource(R.string.gemini_analyzer_settings_subtitle),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("btn_analyzer_settings_back")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.gemini_analyzer_navigate_back),
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                tonalElevation = 6.dp
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 760.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = onResetDefaults,
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("btn_analyzer_reset_defaults"),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Icon(
                                imageVector = Icons.Default.RestartAlt,
                                contentDescription = stringResource(R.string.gemini_analyzer_reset_defaults),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.gemini_analyzer_reset_defaults),
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Button(
                            onClick = onSaveAndApply,
                            modifier = Modifier
                                .weight(1.3f)
                                .minimumInteractiveComponentSize()
                                .testTag("btn_analyzer_save_apply"),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = stringResource(R.string.gemini_analyzer_save_apply),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.gemini_analyzer_save_apply),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 760.dp)
                    .testTag("analyzer_settings_list"),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item(key = "presets") {
                    AnalyzerPresetsSection(
                        settings = settings,
                        onSelectPreset = onSelectPreset
                    )
                }

                item(key = "weights_and_prompt") {
                    SystemPromptWeightsSection(
                        settings = settings,
                        onWeightsChange = { updatedWeights ->
                            onUpdateSettings(
                                settings.copy(
                                    weights = updatedWeights,
                                    activePresetName = "Custom"
                                )
                            )
                        },
                        onPromptChange = { updatedPrompt ->
                            onUpdateSettings(
                                settings.copy(
                                    customSystemPrompt = updatedPrompt,
                                    activePresetName = "Custom"
                                )
                            )
                        },
                        onResetPromptText = onResetPromptText
                    )
                }

                item(key = "safety_filters") {
                    SafetyFiltersSection(
                        safetyFilters = settings.safetyFilters,
                        onSafetyChange = { updatedFilters ->
                            onUpdateSettings(
                                settings.copy(
                                    safetyFilters = updatedFilters,
                                    activePresetName = "Custom"
                                )
                            )
                        }
                    )
                }

                item(key = "inference_params") {
                    InferenceParamsSection(
                        params = settings.inferenceParams,
                        onParamsChange = { updatedParams ->
                            onUpdateSettings(
                                settings.copy(
                                    inferenceParams = updatedParams,
                                    activePresetName = "Custom"
                                )
                            )
                        }
                    )
                }

                if (testScenarios.isNotEmpty()) {
                    item(key = "live_probe") {
                        LiveTelemetryProbeSection(
                            scenarios = testScenarios,
                            selectedScenario = selectedScenario,
                            isTesting = isTestingProbe,
                            lastEvaluation = lastEvaluation,
                            onSelectScenario = onSelectScenario,
                            onRunProbe = onRunProbe
                        )
                    }
                }
            }
        }
    }
}

package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AnalyzerSettingsPreset
import com.example.data.GeminiAnalyzerSettingsState
import com.example.data.GeminiModelOption
import com.example.data.GeminiSafetyFiltersConfig
import com.example.data.GeminiSafetyThreshold
import com.example.data.GeminiThinkingLevelOption
import com.example.data.LlmInferenceParamsConfig
import com.example.data.PromptTestEvaluation
import com.example.data.PromptTestScenario
import com.example.data.SystemPromptWeightsConfig
import com.example.ui.theme.NeonAmber
import java.util.Locale
import kotlin.math.roundToInt

@Composable
internal fun AnalyzerSectionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(accentColor.copy(alpha = 0.14f))
                        .border(1.dp, accentColor.copy(alpha = 0.45f), RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = accentColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            content()
        }
    }
}

@Composable
internal fun AnalyzerPresetsSection(
    settings: GeminiAnalyzerSettingsState,
    onSelectPreset: (AnalyzerSettingsPreset) -> Unit
) {
    AnalyzerSectionCard(
        title = stringResource(R.string.gemini_analyzer_presets_header),
        subtitle = "One-tap telemetry profiles tuning weights, safety, and latency",
        icon = Icons.Default.AutoAwesome,
        accentColor = MaterialTheme.colorScheme.primary
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AnalyzerSettingsPreset.entries.forEach { preset ->
                val selected = settings.activePresetName == preset.displayName
                FilterChip(
                    selected = selected,
                    onClick = { onSelectPreset(preset) },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("preset_chip_${preset.name.lowercase()}"),
                    label = {
                        Column(modifier = Modifier.padding(vertical = 2.dp)) {
                            Text(
                                text = preset.displayName,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                            Text(
                                text = preset.inferenceParams.primaryModel.displayName,
                                fontSize = 10.sp,
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.18f),
                        selectedLabelColor = MaterialTheme.colorScheme.primary
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Active: ${settings.activePresetName} • ${settings.inferenceParams.primaryModel.modelId} " +
                    "(${settings.inferenceParams.effectiveThinkingLevel.label}) • Safety: ${settings.safetyFilters.activeFilterProfileLabel}",
                style = MaterialTheme.typography.labelSmall,
                fontFamily = FontFamily.Monospace,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
            )
        }
    }
}

@Composable
internal fun SystemPromptWeightsSection(
    settings: GeminiAnalyzerSettingsState,
    onWeightsChange: (SystemPromptWeightsConfig) -> Unit,
    onPromptChange: (String) -> Unit,
    onResetPromptText: () -> Unit
) {
    var showPreview by remember { mutableStateOf(false) }
    val weights = settings.weights

    AnalyzerSectionCard(
        title = stringResource(R.string.gemini_analyzer_weights_header),
        subtitle = "Adjust normalized focus ratios & core telemetry instructions",
        icon = Icons.Default.Tune,
        accentColor = MaterialTheme.colorScheme.secondary
    ) {
        // Normalized stacked weight distribution bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(5.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            if (weights.anomalyPct > 0) {
                Box(
                    modifier = Modifier
                        .weight(weights.anomalyPct.toFloat())
                        .height(10.dp)
                        .background(MaterialTheme.colorScheme.error)
                )
            }
            if (weights.rootCausePct > 0) {
                Box(
                    modifier = Modifier
                        .weight(weights.rootCausePct.toFloat())
                        .height(10.dp)
                        .background(MaterialTheme.colorScheme.primary)
                )
            }
            if (weights.financialPct > 0) {
                Box(
                    modifier = Modifier
                        .weight(weights.financialPct.toFloat())
                        .height(10.dp)
                        .background(NeonAmber)
                )
            }
            if (weights.remediationPct > 0) {
                Box(
                    modifier = Modifier
                        .weight(weights.remediationPct.toFloat())
                        .height(10.dp)
                        .background(MaterialTheme.colorScheme.tertiary)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        WeightSliderRow(
            label = "Anomaly & Breach Sensitivity",
            pct = weights.anomalyPct,
            value = weights.anomalySensitivityWeight,
            accent = MaterialTheme.colorScheme.error,
            testTag = "slider_weight_anomaly",
            onValueChange = { onWeightsChange(weights.copy(anomalySensitivityWeight = it)) }
        )
        WeightSliderRow(
            label = "SRE Root-Cause & Latency Depth",
            pct = weights.rootCausePct,
            value = weights.rootCauseDepthWeight,
            accent = MaterialTheme.colorScheme.primary,
            testTag = "slider_weight_root_cause",
            onValueChange = { onWeightsChange(weights.copy(rootCauseDepthWeight = it)) }
        )
        WeightSliderRow(
            label = "Financial ROI & Cloud Cost Impact",
            pct = weights.financialPct,
            value = weights.financialRoiImpactWeight,
            accent = NeonAmber,
            testTag = "slider_weight_financial",
            onValueChange = { onWeightsChange(weights.copy(financialRoiImpactWeight = it)) }
        )
        WeightSliderRow(
            label = "Actionable Remediation Playbook",
            pct = weights.remediationPct,
            value = weights.remediationActionWeight,
            accent = MaterialTheme.colorScheme.tertiary,
            testTag = "slider_weight_remediation",
            onValueChange = { onWeightsChange(weights.copy(remediationActionWeight = it)) }
        )

        HorizontalDivider(
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
            modifier = Modifier.padding(vertical = 10.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "CUSTOM SYSTEM INSTRUCTION",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary,
                fontWeight = FontWeight.Bold
            )
            TextButton(
                onClick = onResetPromptText,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("btn_reset_prompt_text")
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Reset prompt text",
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Reset Prompt", fontSize = 11.sp)
            }
        }

        OutlinedTextField(
            value = settings.customSystemPrompt,
            onValueChange = onPromptChange,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 136.dp, max = 220.dp)
                .testTag("input_analyzer_system_prompt"),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.secondary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                focusedContainerColor = MaterialTheme.colorScheme.background,
                unfocusedContainerColor = MaterialTheme.colorScheme.background
            ),
            textStyle = TextStyle(
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp,
                lineHeight = 17.sp
            ),
            shape = RoundedCornerShape(10.dp)
        )

        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(8.dp))
                .clickable { showPreview = !showPreview }
                .padding(horizontal = 6.dp, vertical = 6.dp)
                .testTag("btn_toggle_compiled_prompt_preview"),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (showPreview) "Hide Compiled Instruction Preview" else "Preview Compiled Weighted Instruction",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Icon(
                imageVector = if (showPreview) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                contentDescription = "Toggle compiled instruction preview",
                tint = MaterialTheme.colorScheme.primary
            )
        }

        AnimatedVisibility(visible = showPreview) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.background,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("compiled_prompt_preview_box")
            ) {
                Text(
                    text = settings.buildWeightedSystemInstruction(),
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    lineHeight = 16.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(10.dp)
                )
            }
        }
    }
}

@Composable
private fun WeightSliderRow(
    label: String,
    pct: Int,
    value: Float,
    accent: Color,
    testTag: String,
    onValueChange: (Float) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Medium
            )
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = accent.copy(alpha = 0.16f)
            ) {
                Text(
                    text = "$pct%",
                    color = accent,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }
        Slider(
            value = value.coerceIn(0f, 1f),
            onValueChange = onValueChange,
            valueRange = 0f..1f,
            modifier = Modifier.testTag(testTag),
            colors = SliderDefaults.colors(
                thumbColor = accent,
                activeTrackColor = accent,
                inactiveTrackColor = MaterialTheme.colorScheme.surfaceVariant
            )
        )
    }
}

@Composable
internal fun SafetyFiltersSection(
    safetyFilters: GeminiSafetyFiltersConfig,
    onSafetyChange: (GeminiSafetyFiltersConfig) -> Unit
) {
    AnalyzerSectionCard(
        title = stringResource(R.string.gemini_analyzer_safety_header),
        subtitle = "HarmCategory block thresholds & PII telemetry scrubbing",
        icon = Icons.Default.Shield,
        accentColor = MaterialTheme.colorScheme.tertiary
    ) {
        // Quick profile row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = {
                    onSafetyChange(
                        safetyFilters.copy(
                            harassment = GeminiSafetyThreshold.LOW_AND_ABOVE,
                            hateSpeech = GeminiSafetyThreshold.LOW_AND_ABOVE,
                            sexuallyExplicit = GeminiSafetyThreshold.LOW_AND_ABOVE,
                            dangerousContent = GeminiSafetyThreshold.LOW_AND_ABOVE
                        )
                    )
                },
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .testTag("btn_safety_strict")
            ) {
                Text("Strict", fontSize = 11.sp)
            }
            OutlinedButton(
                onClick = {
                    onSafetyChange(
                        safetyFilters.copy(
                            harassment = GeminiSafetyThreshold.MEDIUM_AND_ABOVE,
                            hateSpeech = GeminiSafetyThreshold.MEDIUM_AND_ABOVE,
                            sexuallyExplicit = GeminiSafetyThreshold.MEDIUM_AND_ABOVE,
                            dangerousContent = GeminiSafetyThreshold.ONLY_HIGH
                        )
                    )
                },
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .testTag("btn_safety_balanced")
            ) {
                Text("Balanced", fontSize = 11.sp)
            }
            OutlinedButton(
                onClick = {
                    onSafetyChange(
                        safetyFilters.copy(
                            harassment = GeminiSafetyThreshold.ONLY_HIGH,
                            hateSpeech = GeminiSafetyThreshold.ONLY_HIGH,
                            sexuallyExplicit = GeminiSafetyThreshold.MEDIUM_AND_ABOVE,
                            dangerousContent = GeminiSafetyThreshold.NONE
                        )
                    )
                },
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .testTag("btn_safety_log_mode")
            ) {
                Text("SRE Logs", fontSize = 11.sp)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        SafetyCategorySelectorRow(
            categoryName = "Harassment",
            categoryKey = "harassment",
            selected = safetyFilters.harassment,
            onSelect = { onSafetyChange(safetyFilters.copy(harassment = it)) }
        )
        SafetyCategorySelectorRow(
            categoryName = "Hate Speech",
            categoryKey = "hate",
            selected = safetyFilters.hateSpeech,
            onSelect = { onSafetyChange(safetyFilters.copy(hateSpeech = it)) }
        )
        SafetyCategorySelectorRow(
            categoryName = "Sexually Explicit",
            categoryKey = "sexual",
            selected = safetyFilters.sexuallyExplicit,
            onSelect = { onSafetyChange(safetyFilters.copy(sexuallyExplicit = it)) }
        )
        SafetyCategorySelectorRow(
            categoryName = "Dangerous Content",
            categoryKey = "dangerous",
            selected = safetyFilters.dangerousContent,
            onSelect = { onSafetyChange(safetyFilters.copy(dangerousContent = it)) }
        )

        HorizontalDivider(
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
            modifier = Modifier.padding(vertical = 8.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Redact Emails, Tokens & Session IDs",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "Scrub sensitive identifiers before sending logs to Gemini",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Switch(
                checked = safetyFilters.redactPiiAndSessionIds,
                onCheckedChange = { onSafetyChange(safetyFilters.copy(redactPiiAndSessionIds = it)) },
                modifier = Modifier.testTag("switch_redact_pii"),
                colors = SwitchDefaults.colors(checkedThumbColor = MaterialTheme.colorScheme.tertiary)
            )
        }
    }
}

@Composable
private fun SafetyCategorySelectorRow(
    categoryName: String,
    categoryKey: String,
    selected: GeminiSafetyThreshold,
    onSelect: (GeminiSafetyThreshold) -> Unit
) {
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = categoryName,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = selected.label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.tertiary,
                fontFamily = FontFamily.Monospace
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            GeminiSafetyThreshold.entries.forEach { threshold ->
                val isSelected = selected == threshold
                FilterChip(
                    selected = isSelected,
                    onClick = { onSelect(threshold) },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("chip_safety_${categoryKey}_${threshold.name.lowercase()}"),
                    label = { Text(threshold.label, fontSize = 11.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.2f),
                        selectedLabelColor = MaterialTheme.colorScheme.tertiary
                    )
                )
            }
        }
    }
}

@Composable
internal fun InferenceParamsSection(
    params: LlmInferenceParamsConfig,
    onParamsChange: (LlmInferenceParamsConfig) -> Unit
) {
    AnalyzerSectionCard(
        title = stringResource(R.string.gemini_analyzer_inference_header),
        subtitle = "Model selection, ThinkingLevel budget, sampling & failover",
        icon = Icons.Default.Memory,
        accentColor = MaterialTheme.colorScheme.primary
    ) {
        Text(
            text = "PRIMARY GEMINI MODEL",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            GeminiModelOption.entries.forEach { model ->
                val isSelected = params.primaryModel == model
                FilterChip(
                    selected = isSelected,
                    onClick = {
                        onParamsChange(
                            params.copy(
                                primaryModel = model,
                                thinkingLevel = params.thinkingLevel.coerceFor(model)
                            )
                        )
                    },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("chip_model_${model.name.lowercase()}"),
                    label = {
                        Column(modifier = Modifier.padding(vertical = 2.dp)) {
                            Text(model.displayName, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text(model.badge, fontSize = 10.sp)
                        }
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                        selectedLabelColor = MaterialTheme.colorScheme.primary
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "THINKING LEVEL BUDGET",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            GeminiThinkingLevelOption.entries.forEach { level ->
                val supported = level != GeminiThinkingLevelOption.MINIMAL || params.primaryModel.supportsMinimalThinking
                val isSelected = params.effectiveThinkingLevel == level
                FilterChip(
                    selected = isSelected,
                    enabled = supported,
                    onClick = { onParamsChange(params.copy(thinkingLevel = level)) },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("chip_thinking_${level.name.lowercase()}"),
                    label = { Text(level.label, fontSize = 11.sp) }
                )
            }
        }
        if (!params.primaryModel.supportsMinimalThinking) {
            Text(
                text = "${params.primaryModel.displayName} requires Low, Medium, or High thinking (Minimal is reserved for Flash-Lite).",
                style = MaterialTheme.typography.bodySmall,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        ParameterSliderRow(
            label = "Temperature",
            valueLabel = String.format(Locale.US, "%.2f", params.temperature),
            value = params.temperature,
            range = 0f..2f,
            testTag = "slider_temperature",
            onValueChange = { onParamsChange(params.copy(temperature = (it * 20f).roundToInt() / 20f)) }
        )
        ParameterSliderRow(
            label = "Top-P Nucleus",
            valueLabel = String.format(Locale.US, "%.2f", params.topP),
            value = params.topP,
            range = 0.05f..1f,
            testTag = "slider_top_p",
            onValueChange = { onParamsChange(params.copy(topP = (it * 20f).roundToInt() / 20f)) }
        )
        ParameterSliderRow(
            label = "Top-K Sampling",
            valueLabel = "${params.topK}",
            value = params.topK.toFloat(),
            range = 1f..64f,
            testTag = "slider_top_k",
            onValueChange = { onParamsChange(params.copy(topK = it.roundToInt().coerceIn(1, 64))) }
        )
        ParameterSliderRow(
            label = "Max Output Tokens",
            valueLabel = "${params.maxOutputTokens}",
            value = params.maxOutputTokens.toFloat(),
            range = 256f..8192f,
            testTag = "slider_max_tokens",
            onValueChange = {
                val snapped = ((it / 256f).roundToInt() * 256).coerceIn(256, 8192)
                onParamsChange(params.copy(maxOutputTokens = snapped))
            }
        )
        ParameterSliderRow(
            label = "Request Timeout",
            valueLabel = "${params.timeoutSeconds}s",
            value = params.timeoutSeconds.toFloat(),
            range = 10f..60f,
            testTag = "slider_timeout_seconds",
            onValueChange = { onParamsChange(params.copy(timeoutSeconds = it.roundToInt().coerceIn(10, 60))) }
        )

        HorizontalDivider(
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
            modifier = Modifier.padding(vertical = 8.dp)
        )

        InferenceToggleRow(
            title = "Stream Telemetry Tokens",
            subtitle = "Use generateContentStream for lower Time-To-First-Token",
            checked = params.streamResponses,
            testTag = "switch_stream_responses",
            onCheckedChange = { onParamsChange(params.copy(streamResponses = it)) }
        )
        InferenceToggleRow(
            title = "Auto-Failover to Flash-Lite",
            subtitle = "Fallback to gemini-3.5-flash-lite on timeouts or 429/503 outages",
            checked = params.autoFallbackToFlashLite,
            testTag = "switch_auto_fallback",
            onCheckedChange = { onParamsChange(params.copy(autoFallbackToFlashLite = it)) }
        )
    }
}

@Composable
private fun ParameterSliderRow(
    label: String,
    valueLabel: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    testTag: String,
    onValueChange: (Float) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = valueLabel,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Slider(
            value = value.coerceIn(range.start, range.endInclusive),
            onValueChange = onValueChange,
            valueRange = range,
            modifier = Modifier.testTag(testTag)
        )
    }
}

@Composable
private fun InferenceToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag)
        )
    }
}

@Composable
internal fun LiveTelemetryProbeSection(
    scenarios: List<PromptTestScenario>,
    selectedScenario: PromptTestScenario?,
    isTesting: Boolean,
    lastEvaluation: PromptTestEvaluation?,
    onSelectScenario: (PromptTestScenario) -> Unit,
    onRunProbe: () -> Unit
) {
    AnalyzerSectionCard(
        title = stringResource(R.string.gemini_analyzer_probe_header),
        subtitle = "Validate active prompt weights & LLM parameters against telemetry",
        icon = Icons.Default.PlayArrow,
        accentColor = NeonAmber
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            scenarios.forEach { scenario ->
                val isSelected = selectedScenario?.id == scenario.id
                FilterChip(
                    selected = isSelected,
                    onClick = { onSelectScenario(scenario) },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("probe_scenario_${scenario.id}"),
                    label = { Text(scenario.name, fontSize = 11.sp) }
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Button(
            onClick = onRunProbe,
            enabled = !isTesting,
            modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .testTag("btn_run_analyzer_probe"),
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.secondary,
                contentColor = MaterialTheme.colorScheme.onSecondary
            )
        ) {
            if (isTesting) {
                CircularProgressIndicator(
                    color = MaterialTheme.colorScheme.onSecondary,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Running Gemini Probe...", fontWeight = FontWeight.Bold)
            } else {
                Icon(Icons.Default.PlayArrow, contentDescription = "Run Telemetry Probe", modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Run Telemetry Probe", fontWeight = FontWeight.Bold)
            }
        }

        if (lastEvaluation != null) {
            Spacer(modifier = Modifier.height(12.dp))
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.background,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("probe_evaluation_result")
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${lastEvaluation.scenarioName} • ${lastEvaluation.healthRating}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = if (lastEvaluation.healthRating == "ERROR") {
                                MaterialTheme.colorScheme.error
                            } else {
                                MaterialTheme.colorScheme.tertiary
                            }
                        )
                        Text(
                            text = "${lastEvaluation.executionLatencyMs}ms • ~${lastEvaluation.estimatedTokens} tok",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = lastEvaluation.analysisExecutiveSummary,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        lineHeight = 16.sp
                    )
                }
            }
        }
    }
}

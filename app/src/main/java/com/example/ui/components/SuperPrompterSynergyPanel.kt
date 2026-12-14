package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.SynergyForceItem
import com.example.data.SynergyMatrixCategory
import com.example.data.SynergySortMode
import com.example.ui.DashboardUiState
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
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SuperPrompterSynergyPanel(
    state: DashboardUiState,
    onSelectCategory: (SynergyMatrixCategory) -> Unit,
    onSelectSortMode: (SynergySortMode) -> Unit,
    onToggleItemSelection: (String) -> Unit,
    onRoleChanged: (String) -> Unit,
    onGoalChanged: (String) -> Unit,
    onBuildDeterministicPrompt: () -> Unit,
    onEnhanceWithGemini: () -> Unit,
    onApplyAsSystemPrompt: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    val filteredAndSorted = remember(
        state.synergyForceMatrix,
        state.selectedSynergyCategory,
        state.synergySortMode
    ) {
        val base = if (state.selectedSynergyCategory == SynergyMatrixCategory.ALL) {
            state.synergyForceMatrix
        } else {
            state.synergyForceMatrix.filter { it.category == state.selectedSynergyCategory }
        }
        when (state.synergySortMode) {
            SynergySortMode.COMPOSITE_RANK -> base.sortedByDescending { it.compositeRankScore }
            SynergySortMode.FORCE_MULTIPLIER -> base.sortedByDescending { it.forceMultiplierX }
            SynergySortMode.FEASIBILITY -> base.sortedByDescending { it.feasibilityScore }
            SynergySortMode.TIME_SAVED -> base.sortedByDescending { it.weeklyHoursSaved }
            SynergySortMode.ARENA_SCORE -> base.sortedByDescending { it.arenaScore }
        }
    }

    val selectedCount = state.selectedSuperPrompterItemIds.size
    val totalWeeklySaved = remember(filteredAndSorted) { filteredAndSorted.sumOf { it.weeklyHoursSaved } }
    val avgFeasibility = remember(filteredAndSorted) {
        if (filteredAndSorted.isEmpty()) 0.0 else filteredAndSorted.map { it.feasibilityScore }.average()
    }
    val peakMultiplier = remember(filteredAndSorted) {
        filteredAndSorted.maxOfOrNull { it.forceMultiplierX } ?: 0.0
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("superprompter_synergy_panel"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // 1. Summary Force-Multiplier KPI Ribbon
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = CyberSurfaceVariant,
            border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SummaryBadge("PEAK MULTIPLIER", "${String.format(Locale.US, "%.1f", peakMultiplier)}x", NeonEmerald)
                SummaryBadge("AVG FEASIBILITY", "${String.format(Locale.US, "%.1f", avgFeasibility)}%", NeonCyan)
                SummaryBadge("TIME GAINED", "${String.format(Locale.US, "%.1f", totalWeeklySaved)} h/wk", NeonAmber)
            }
        }

        // 2. Category Filter Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            SynergyMatrixCategory.entries.forEach { cat ->
                val selected = state.selectedSynergyCategory == cat
                FilterChip(
                    selected = selected,
                    onClick = { onSelectCategory(cat) },
                    label = { Text(cat.label, fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = NeonCyan.copy(alpha = 0.2f),
                        selectedLabelColor = NeonCyan,
                        containerColor = CyberSurface,
                        labelColor = TextSecondary
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = selected,
                        borderColor = CyberSurfaceBorder,
                        selectedBorderColor = NeonCyan
                    ),
                    modifier = Modifier.testTag("synergy_cat_${cat.name.lowercase()}")
                )
            }
        }

        // 3. Ranking & Prioritization Sort Selector
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "RANK BY:",
                color = TextMuted,
                fontSize = 9.5.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace
            )
            SynergySortMode.entries.forEach { mode ->
                val active = state.synergySortMode == mode
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (active) NeonViolet.copy(alpha = 0.25f) else CyberSurface,
                    border = BorderStroke(1.dp, if (active) NeonViolet else CyberSurfaceBorder),
                    modifier = Modifier
                        .clickable { onSelectSortMode(mode) }
                        .testTag("synergy_sort_${mode.name.lowercase()}")
                ) {
                    Text(
                        text = mode.label,
                        color = if (active) NeonViolet else TextSecondary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                    )
                }
            }
        }

        // 4. Ranked Force-Multiplier Matrix Cards (Tap to select context for SuperPrompter)
        Text(
            text = "RANKED FORCE-MULTIPLIER MATRIX (TAP ITEMS TO INCLUDE IN SUPERPROMPTER • $selectedCount SELECTED)",
            color = NeonAmber,
            fontSize = 9.5.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace
        )

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            filteredAndSorted.forEachIndexed { displayIdx, item ->
                val isSelected = item.id in state.selectedSuperPrompterItemIds
                ForceMultiplierMatrixCard(
                    displayRank = displayIdx + 1,
                    item = item,
                    isSelected = isSelected,
                    onToggleSelect = { onToggleItemSelection(item.id) },
                    onOpenUrl = { url ->
                        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
                    }
                )
            }
        }

        // 5. SuperPrompter GPT Builder (Role + Goal + 5-Section Grounded Synthesis)
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = CyberSurfaceVariant,
            border = BorderStroke(1.5.dp, NeonViolet.copy(alpha = 0.6f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("superprompter_builder_card")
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
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Psychology,
                            contentDescription = "SuperPrompter GPT",
                            tint = NeonViolet,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Column {
                            Text(
                                text = "SUPERPROMPTER GPT SYNTHESIZER",
                                color = NeonViolet,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.Monospace
                            )
                            Text(
                                text = "5-Section Grounded Spec (Input • Context • Rules • Steps • Examples)",
                                color = TextMuted,
                                fontSize = 9.5.sp
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = state.superPrompterRole,
                    onValueChange = onRoleChanged,
                    label = { Text("Prompt Role", fontSize = 11.sp) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonViolet,
                        unfocusedBorderColor = CyberSurfaceBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedContainerColor = CyberBg,
                        unfocusedContainerColor = CyberBg
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_superprompter_role")
                )

                OutlinedTextField(
                    value = state.superPrompterTaskGoal,
                    onValueChange = onGoalChanged,
                    label = { Text("Task / Goal", fontSize = 11.sp) },
                    minLines = 2,
                    maxLines = 3,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonCyan,
                        unfocusedBorderColor = CyberSurfaceBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedContainerColor = CyberBg,
                        unfocusedContainerColor = CyberBg
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_superprompter_goal")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onBuildDeterministicPrompt,
                        colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = Color.Black),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("btn_build_superprompt")
                    ) {
                        Icon(Icons.Default.RocketLaunch, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text("Build Prompt", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = onEnhanceWithGemini,
                        enabled = !state.isSynthesizingSuperPrompt,
                        border = BorderStroke(1.dp, NeonViolet),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("btn_gemini_polish_superprompt")
                    ) {
                        if (state.isSynthesizingSuperPrompt) {
                            CircularProgressIndicator(color = NeonViolet, strokeWidth = 2.dp, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("Streaming...", color = NeonViolet, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        } else {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = NeonViolet, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("Gemini Polish", color = NeonViolet, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                if (!state.superPrompterError.isNullOrBlank()) {
                    Text(
                        text = state.superPrompterError,
                        color = NeonRose,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                if (state.generatedSuperPrompt.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = CyberBg,
                        border = BorderStroke(1.dp, NeonEmerald.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("superprompter_output_box")
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "GENERATED SUPER PROMPT",
                                    color = NeonEmerald,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Black,
                                    fontFamily = FontFamily.Monospace
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    OutlinedButton(
                                        onClick = {
                                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                            clipboard.setPrimaryClip(ClipData.newPlainText("SuperPrompter Spec", state.generatedSuperPrompt))
                                            Toast.makeText(context, "Super Prompt copied", Toast.LENGTH_SHORT).show()
                                        },
                                        border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.5f)),
                                        modifier = Modifier.testTag("btn_copy_superprompt")
                                    ) {
                                        Icon(Icons.Default.ContentCopy, contentDescription = "Copy prompt", tint = NeonCyan, modifier = Modifier.size(13.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Copy", color = NeonCyan, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                    Button(
                                        onClick = { onApplyAsSystemPrompt(state.generatedSuperPrompt) },
                                        colors = ButtonDefaults.buttonColors(containerColor = NeonEmerald, contentColor = Color.Black),
                                        modifier = Modifier.testTag("btn_apply_superprompt_system")
                                    ) {
                                        Text("Use Prompt", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                            Text(
                                text = state.generatedSuperPrompt,
                                color = TextPrimary,
                                fontSize = 11.sp,
                                lineHeight = 16.sp,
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
private fun SummaryBadge(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            color = TextMuted,
            fontSize = 8.5.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace
        )
        Text(
            text = value,
            color = color,
            fontSize = 13.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ForceMultiplierMatrixCard(
    displayRank: Int,
    item: SynergyForceItem,
    isSelected: Boolean,
    onToggleSelect: () -> Unit,
    onOpenUrl: (String) -> Unit
) {
    val itemColor = remember(item.colorHex) {
        runCatching { Color(android.graphics.Color.parseColor(item.colorHex)) }.getOrDefault(NeonCyan)
    }
    val priorityColor = remember(item.priority.colorHex) {
        runCatching { Color(android.graphics.Color.parseColor(item.priority.colorHex)) }.getOrDefault(NeonEmerald)
    }

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = CyberSurfaceVariant,
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) NeonCyan else itemColor.copy(alpha = 0.4f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggleSelect() }
            .testTag("synergy_force_card_${item.id}")
    ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(priorityColor.copy(alpha = 0.18f))
                            .padding(horizontal = 6.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "#$displayRank",
                            color = priorityColor,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${item.sku} • ${item.priority.label}",
                            color = priorityColor,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = item.name,
                            color = TextPrimary,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Selected for SuperPrompter",
                            tint = NeonCyan,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    IconButton(
                        onClick = { onOpenUrl(item.url) },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                            contentDescription = "Open ${item.name} URL",
                            tint = NeonCyan,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }

            Text(
                text = item.bioAndStackSpec,
                color = TextSecondary,
                fontSize = 11.sp,
                lineHeight = 15.sp
            )

            // Feasibility & Force Multiplier Gauges
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Feasibility: ${item.feasibilityScore.toInt()}% • Force: ${item.forceMultiplierX}x • Arena: ${item.arenaScore} • ${item.bpmCadence} BPM",
                    color = NeonEmerald,
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
            }
            LinearProgressIndicator(
                progress = { (item.feasibilityScore / 100.0).toFloat().coerceIn(0f, 1f) },
                color = itemColor,
                trackColor = CyberBg,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
            )

            Text(
                text = "Compounding: ${item.compoundingCagrNote} • +${item.weeklyHoursSaved}h/wk (${item.roiRatio})",
                color = NeonAmber,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                item.protocolsAndFormats.forEach { proto ->
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = itemColor.copy(alpha = 0.14f),
                        border = BorderStroke(0.5.dp, itemColor.copy(alpha = 0.4f))
                    ) {
                        Text(
                            text = proto,
                            color = itemColor,
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                        )
                    }
                }
            }
        }
    }
}

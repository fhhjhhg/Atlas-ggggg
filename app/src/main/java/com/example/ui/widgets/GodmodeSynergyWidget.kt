package com.example.ui.widgets

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AddTask
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.OpenInferenceSpanKind
import com.example.ui.DashboardUiState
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
fun GodmodeSynergyWidget(
    state: DashboardUiState,
    onEmitSpan: (OpenInferenceSpanKind, String, String, Double) -> Unit,
    onToggleKillSwitch: (Boolean) -> Unit,
    onToggleTask: (String) -> Unit,
    onAddTask: (
        title: String,
        description: String,
        cadenceMinutes: Int,
        grossErStage: String,
        category: String,
        tags: List<String>,
        colorHex: String,
        estimatedCostUsd: Double,
        roiImpactLabel: String,
        url: String
    ) -> Unit,
    onSelectSynergyCategory: (com.example.data.SynergyMatrixCategory) -> Unit = {},
    onSelectSynergySortMode: (com.example.data.SynergySortMode) -> Unit = {},
    onToggleSuperPrompterItem: (String) -> Unit = {},
    onSuperPrompterRoleChanged: (String) -> Unit = {},
    onSuperPrompterGoalChanged: (String) -> Unit = {},
    onBuildSuperPrompt: () -> Unit = {},
    onEnhanceSuperPromptWithGemini: () -> Unit = {},
    onApplySuperPromptSystem: (String) -> Unit = {},
    onSelectOperationalProfileCategory: (com.example.data.OperationalProfileCategory) -> Unit = {},
    onActivateOperationalProfile: (String) -> Unit = {},
    onPluginQueryChanged: (String) -> Unit = {},
    onToggleOperationalWorkflow: (String) -> Unit = {},
    onAddOperationalProfile: (
        name: String,
        roleSummary: String,
        category: com.example.data.OperationalProfileCategory,
        algoPipeline: String,
        roiForecast: String,
        url: String
    ) -> Unit = { _, _, _, _, _, _ -> },
    onToggleOasfSkillCategory: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedSubTab by remember { mutableIntStateOf(0) }
    var isAddTaskOpen by remember { mutableStateOf(false) }

    val subTabs = listOf(
        "ROI & Stack",
        "SKU Atlas",
        "OpenInference",
        "Knowledge",
        "Tasks (${state.synergyTasks.count { !it.isCompleted }})",
        "Synergy & SuperPrompter",
        "Profiles & Plugins (${state.operationalProfiles.size})",
        "Scoreboards & Glossary",
        "Arbitrage & VLMs",
        "1000DXI & Corpus"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("godmode_synergy_widget")
    ) {
        // Sub-Tab Selector Ribbon
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            subTabs.forEachIndexed { idx, label ->
                val selected = selectedSubTab == idx
                FilterChip(
                    selected = selected,
                    onClick = { selectedSubTab = idx },
                    label = { Text(label, fontSize = 10.5.sp, fontWeight = FontWeight.Bold) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = NeonViolet.copy(alpha = 0.22f),
                        selectedLabelColor = NeonCyan,
                        containerColor = CyberSurfaceVariant,
                        labelColor = TextSecondary
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = selected,
                        borderColor = CyberSurfaceBorder,
                        selectedBorderColor = NeonCyan
                    ),
                    modifier = Modifier.testTag("synergy_tab_$idx")
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        when (selectedSubTab) {
            // TAB 0: ROI Synergy, RE:SELF Gross ER Formula & $30/day Elastic Stack
            0 -> {
                val spendProgress = (state.dailyCloudSpendUsd / 30.0).toFloat().coerceIn(0f, 1f)
                val creditUsed = 300.0 - state.month1GcpCreditRemainingUsd

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CyberSurfaceVariant,
                    border = BorderStroke(1.dp, CyberSurfaceBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "$0–$30/DAY ELASTIC STACK & $300 GCP CAP",
                                    color = NeonAmber,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Black,
                                    fontFamily = FontFamily.Monospace
                                )
                                Text(
                                    text = "Daily: $${String.format(Locale.US, "%.2f", state.dailyCloudSpendUsd)} / $30.00 • GCP Left: $${String.format(Locale.US, "%.2f", state.month1GcpCreditRemainingUsd)}",
                                    color = TextPrimary,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.PowerSettingsNew,
                                    contentDescription = "Kill Switch",
                                    tint = if (state.isKillSwitchEngaged) NeonEmerald else NeonAmber,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Switch(
                                    checked = state.isKillSwitchEngaged,
                                    onCheckedChange = onToggleKillSwitch,
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = Color.Black,
                                        checkedTrackColor = NeonEmerald
                                    ),
                                    modifier = Modifier.testTag("switch_budget_killswitch")
                                )
                            }
                        }

                        LinearProgressIndicator(
                            progress = { spendProgress },
                            color = if (state.isKillSwitchEngaged) NeonEmerald else if (spendProgress > 0.8f) NeonRose else NeonCyan,
                            trackColor = CyberSurface,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp))
                        )

                        Text(
                            text = if (state.isKillSwitchEngaged) {
                                "opencode.json KILL-SWITCH ACTIVE: Fallback = local-kai-litert (TCL 50 XL <1.5GB RAM, $0.00/d)"
                            } else {
                                "Active Baseline: $39.98/mo (Google AI Pro $19.99 + Claude Pro $20) • Month 1 GCP Used: $${String.format(Locale.US, "%.2f", creditUsed)}"
                            },
                            color = TextSecondary,
                            fontSize = 10.5.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // RE:SELF & Gross 5-Stage ER Synergy Metrics
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CyberSurfaceVariant,
                    border = BorderStroke(1.dp, NeonEmerald.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "SYNERGY & COMPOUNDING EQUATIONS (RE:SELF + EVO)",
                            color = NeonEmerald,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace
                        )
                        MetricFormulaRow("Sovereign ArenaScore", "9.30 / 10.0", "0.30 ROI + 0.25 Stab + 0.15 Safe/Proof/Ship")
                        MetricFormulaRow("R2A Efficiency (η_R2A)", "89.0 vs 32.0 art/hr", "2.78x Gross-Guided vs Free-Form")
                        MetricFormulaRow("Force Multiplier (M_CF)", "4.15x Direct", "14.2x Multi-Sprint Compounding")
                        MetricFormulaRow("Annual Time ROI", "7.46x Net ROI", "157.6 net hrs reclaimed/yr • 2.36x obstacles")
                    }
                }
            }

            // TAB 1: Digital Twin, Evo Bio & Application SKU Atlas
            1 -> {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    state.godmodeModuleSkus.forEach { mod ->
                        val modColor = remember(mod.colorHex) {
                            runCatching { Color(android.graphics.Color.parseColor(mod.colorHex)) }.getOrDefault(NeonCyan)
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = CyberSurfaceVariant,
                            border = BorderStroke(1.dp, modColor.copy(alpha = 0.4f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("sku_module_${mod.id}")
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${mod.sku} • ${mod.appId}",
                                            color = modColor,
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = FontFamily.Monospace,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = mod.name,
                                            color = TextPrimary,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            runCatching {
                                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(mod.url)))
                                            }
                                        },
                                        modifier = Modifier.size(30.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                            contentDescription = "Open ${mod.name} URL",
                                            tint = NeonCyan,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                }

                                Text(
                                    text = mod.role,
                                    color = TextSecondary,
                                    fontSize = 11.sp,
                                    lineHeight = 15.sp
                                )

                                Spacer(modifier = Modifier.height(6.dp))

                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    TagPill(mod.tier.label, modColor)
                                    TagPill(mod.category, TextSecondary)
                                    TagPill(mod.releaseDate, TextMuted)
                                    TagPill(
                                        if (mod.dailyCostUsd == 0.0) "$0.00/d" else "$${String.format(Locale.US, "%.2f", mod.dailyCostUsd)}/d",
                                        NeonAmber
                                    )
                                    mod.tags.take(3).forEach { TagPill("#$it", TextSecondary) }
                                }
                            }
                        }
                    }
                }
            }

            // TAB 2: OpenTelemetry & OpenInference Multimodal Spans
            2 -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "OTLP :4318 • Phoenix :6006 • Langfuse :3000",
                        color = NeonViolet,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                    Button(
                        onClick = {
                            onEmitSpan(
                                OpenInferenceSpanKind.LLM,
                                "evo-one-endpoint-brain",
                                if (state.isKillSwitchEngaged) "gemma-4-e2b-q4_k_m" else "gemini-3.8-flash",
                                if (state.isKillSwitchEngaged) 0.0 else 0.02
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = Color.Black),
                        modifier = Modifier.testTag("btn_emit_openinference_span")
                    ) {
                        Icon(Icons.Default.Sensors, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Emit Span", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                com.example.ui.components.OpenInferenceCollectorCard()

                Spacer(modifier = Modifier.height(8.dp))

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    state.openInferenceSpans.take(6).forEach { span ->
                        val kindColor = remember(span.spanKind) {
                            runCatching { Color(android.graphics.Color.parseColor(span.spanKind.colorHex)) }.getOrDefault(NeonCyan)
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = CyberSurfaceVariant,
                            border = BorderStroke(1.dp, kindColor.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        TagPill(span.spanKind.label, kindColor)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = span.serviceName,
                                            color = TextPrimary,
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Text(
                                        text = "${span.latencyMs}ms • ${span.status}",
                                        color = NeonEmerald,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = "Model: ${span.modelName} | Tokens: ${span.promptTokens}p/${span.completionTokens}c | Cost: $${String.format(Locale.US, "%.4f", span.costUsd)}",
                                    color = TextSecondary,
                                    fontSize = 10.5.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                                Text(
                                    text = "${span.traceId} • ${span.timestampDate}",
                                    color = TextMuted,
                                    fontSize = 9.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                    }
                }
            }

            // TAB 3: Research Knowledge Synthesis
            3 -> {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    state.researchKnowledgeEntries.forEach { entry ->
                        val entryColor = remember(entry.colorHex) {
                            runCatching { Color(android.graphics.Color.parseColor(entry.colorHex)) }.getOrDefault(NeonCyan)
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = CyberSurfaceVariant,
                            border = BorderStroke(1.dp, entryColor.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${entry.arxivId} • ${entry.sku}",
                                        color = entryColor,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Monospace
                                    )
                                    IconButton(
                                        onClick = {
                                            runCatching {
                                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(entry.url)))
                                            }
                                        },
                                        modifier = Modifier.size(26.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                            contentDescription = "Open paper URL",
                                            tint = NeonCyan,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = entry.title,
                                    color = TextPrimary,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = entry.keyFormulaOrFinding,
                                    color = TextSecondary,
                                    fontSize = 11.sp,
                                    lineHeight = 15.sp
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    TagPill(entry.empiricalGain, NeonEmerald)
                                    TagPill(entry.category, entryColor)
                                    TagPill(entry.publishedDate, TextMuted)
                                    entry.tags.take(3).forEach { TagPill("#$it", TextSecondary) }
                                }
                            }
                        }
                    }
                }
            }

            // TAB 4: Synergy Tasks & Add Task Engine
            4 -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${state.synergyTasks.count { it.isCompleted }}/${state.synergyTasks.size} TASKS COMPLETED",
                        color = NeonEmerald,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                    Button(
                        onClick = { isAddTaskOpen = true },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonEmerald, contentColor = Color.Black),
                        modifier = Modifier.testTag("btn_open_add_synergy_task")
                    ) {
                        Icon(Icons.Default.AddTask, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text("Add Task", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    state.synergyTasks.forEach { task ->
                        val taskColor = remember(task.colorHex) {
                            runCatching { Color(android.graphics.Color.parseColor(task.colorHex)) }.getOrDefault(NeonCyan)
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = CyberSurfaceVariant,
                            border = BorderStroke(
                                1.dp,
                                if (task.isCompleted) NeonEmerald.copy(alpha = 0.6f) else taskColor.copy(alpha = 0.4f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onToggleTask(task.id) }
                                .testTag("synergy_task_card_${task.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = if (task.isCompleted) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                    contentDescription = if (task.isCompleted) "Completed" else "Mark completed",
                                    tint = if (task.isCompleted) NeonEmerald else taskColor,
                                    modifier = Modifier
                                        .padding(top = 2.dp)
                                        .size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${task.cadenceMinutes}m • ${task.grossErStage}",
                                            color = taskColor,
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = FontFamily.Monospace
                                        )
                                        Text(
                                            text = task.roiImpactLabel,
                                            color = NeonEmerald,
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Text(
                                        text = task.title,
                                        color = if (task.isCompleted) TextMuted else TextPrimary,
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                                    )
                                    Text(
                                        text = task.description,
                                        color = TextSecondary,
                                        fontSize = 11.sp,
                                        lineHeight = 15.sp
                                    )
                                    Spacer(modifier = Modifier.height(5.dp))
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        TagPill(task.sku, TextSecondary)
                                        TagPill(task.dueDate, TextMuted)
                                        TagPill(if (task.estimatedCostUsd == 0.0) "$0" else "$${task.estimatedCostUsd}", NeonAmber)
                                        task.tags.take(3).forEach { TagPill("#$it", TextSecondary) }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // TAB 5: Ranked Force-Multiplier Matrix & SuperPrompter GPT Synthesizer
            5 -> {
                com.example.ui.components.SuperPrompterSynergyPanel(
                    state = state,
                    onSelectCategory = onSelectSynergyCategory,
                    onSelectSortMode = onSelectSynergySortMode,
                    onToggleItemSelection = onToggleSuperPrompterItem,
                    onRoleChanged = onSuperPrompterRoleChanged,
                    onGoalChanged = onSuperPrompterGoalChanged,
                    onBuildDeterministicPrompt = onBuildSuperPrompt,
                    onEnhanceWithGemini = onEnhanceSuperPromptWithGemini,
                    onApplyAsSystemPrompt = onApplySuperPromptSystem
                )
            }

            // TAB 6: Operational Profiles, Plugins, Templates, Workflows & Calendar Forecasts
            6 -> {
                com.example.ui.components.OperationalProfilesPanel(
                    state = state,
                    onSelectCategory = onSelectOperationalProfileCategory,
                    onActivateProfile = onActivateOperationalProfile,
                    onPluginQueryChanged = onPluginQueryChanged,
                    onToggleWorkflow = onToggleOperationalWorkflow,
                    onAddProfile = onAddOperationalProfile,
                    onToggleOasfSkillCategory = onToggleOasfSkillCategory,
                    onQueueBundleTask = onAddTask
                )
            }

            // TAB 7: Standards, Rules, Formulas, Scoreboards, Vibe Coding Glossary & Projects
            7 -> {
                com.example.ui.components.StandardsScoreboardsPanel(
                    onQueueProjectTask = onAddTask
                )
            }

            // TAB 8: Platform Arbitrage, 100TB Storage/Tokenomics, VLMs, Diffusers, DSPy/TextGrad/Arize & 7-Day Sprint
            8 -> {
                com.example.ui.components.ArbitrageTokenomicsPanel(
                    onQueueTask = onAddTask
                )
            }

            // TAB 9: 1000DXI Force Multipliers, Research Benchmarks, SASE/NotebookLM/Colab/Bio/APK Templates & Glossary
            else -> {
                com.example.ui.components.ResearchCorpusSynthesisPanel(
                    onQueueTask = onAddTask,
                    onApplySystemPrompt = onApplySuperPromptSystem
                )
            }
        }
    }

    if (isAddTaskOpen) {
        AddSynergyTaskDialog(
            onAddTask = { title, desc, cadence, stage, category, tags, colorHex, cost, roi, url ->
                onAddTask(title, desc, cadence, stage, category, tags, colorHex, cost, roi, url)
                isAddTaskOpen = false
            },
            onDismiss = { isAddTaskOpen = false }
        )
    }
}

@Composable
private fun MetricFormulaRow(label: String, value: String, detail: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = label, color = TextPrimary, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
            Text(text = detail, color = TextMuted, fontSize = 9.5.sp)
        }
        Text(
            text = value,
            color = NeonCyan,
            fontSize = 12.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace
        )
    }
}

@Composable
private fun TagPill(text: String, color: Color) {
    Surface(
        shape = RoundedCornerShape(4.dp),
        color = color.copy(alpha = 0.14f),
        border = BorderStroke(0.5.dp, color.copy(alpha = 0.4f))
    ) {
        Text(
            text = text,
            color = color,
            fontSize = 8.5.sp,
            fontWeight = FontWeight.SemiBold,
            fontFamily = FontFamily.Monospace,
            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
        )
    }
}

@Composable
private fun AddSynergyTaskDialog(
    onAddTask: (
        title: String,
        description: String,
        cadenceMinutes: Int,
        grossErStage: String,
        category: String,
        tags: List<String>,
        colorHex: String,
        estimatedCostUsd: Double,
        roiImpactLabel: String,
        url: String
    ) -> Unit,
    onDismiss: () -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var cadenceText by remember { mutableStateOf("15") }
    var erStage by remember { mutableStateOf("Cognitive Change") }
    var category by remember { mutableStateOf("Synergy & Knowledge") }
    var tagsText by remember { mutableStateOf("synergy, twin, otel") }
    var costText by remember { mutableStateOf("0.00") }
    var roiImpact by remember { mutableStateOf("+2.78x R2A") }
    var url by remember { mutableStateOf("https://arxiv.org/abs/2604.06477") }
    var selectedColorHex by remember { mutableStateOf("#00FFA3") }

    val stages = listOf(
        "Situation Selection",
        "Situation Modification",
        "Attentional Deployment",
        "Cognitive Change",
        "Response Modulation"
    )
    val colors = listOf("#00FFA3", "#00F0FF", "#BD00FF", "#FFB800", "#FF3B6B")

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CyberSurface,
        title = {
            Text(
                text = "Add Synergy & Knowledge Task",
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Task Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("input_synergy_task_title")
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Execution Details / Proof Gate") },
                    modifier = Modifier.fillMaxWidth().testTag("input_synergy_task_desc")
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = cadenceText,
                        onValueChange = { cadenceText = it },
                        label = { Text("Cadence (min)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = costText,
                        onValueChange = { costText = it },
                        label = { Text("Est. Cost ($)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text("Category") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = tagsText,
                    onValueChange = { tagsText = it },
                    label = { Text("Tags (comma separated)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = roiImpact,
                    onValueChange = { roiImpact = it },
                    label = { Text("ROI Impact") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = url,
                    onValueChange = { url = it },
                    label = { Text("Reference URL") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Gross ER Scaffold Stage", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    stages.forEach { st ->
                        FilterChip(
                            selected = erStage == st,
                            onClick = { erStage = st },
                            label = { Text(st, fontSize = 10.sp) }
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    colors.forEach { hex ->
                        val c = Color(android.graphics.Color.parseColor(hex))
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(CircleShape)
                                .background(c)
                                .clickable { selectedColorHex = hex }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cadence = cadenceText.toIntOrNull() ?: 15
                    val cost = costText.toDoubleOrNull() ?: 0.0
                    val tags = tagsText.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                    onAddTask(title, description, cadence, erStage, category, tags, selectedColorHex, cost, roiImpact, url)
                },
                enabled = title.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = NeonEmerald, contentColor = Color.Black),
                modifier = Modifier.testTag("confirm_add_synergy_task_button")
            ) {
                Text("Add Task", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextMuted)
            }
        }
    )
}

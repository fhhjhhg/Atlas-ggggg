package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AddTask
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CorpusSortMode
import com.example.data.CorpusSynthesisTab
import com.example.data.DxiForceEvaluation
import com.example.data.ResearchCorpusSynthesisCatalog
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
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ResearchCorpusSynthesisPanel(
    onQueueTask: (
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
    onApplySystemPrompt: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableStateOf(CorpusSynthesisTab.FORCE_1000DXI) }
    var blueprintQuery by remember { mutableStateOf("") }
    var glossaryQuery by remember { mutableStateOf("") }
    var sortMode by remember { mutableStateOf(CorpusSortMode.COMPOUNDING_SCORE) }
    var selectedBlueprintIds by remember { mutableStateOf(setOf("bp_sase_1000dxi_master", "bp_notebooklm_icml_editor")) }

    var activeProfiles by remember { mutableIntStateOf(650) }
    var structuredContextPct by remember { mutableFloatStateOf(88f) }
    var frictionPct by remember { mutableFloatStateOf(16f) }
    var prestoPins by remember { mutableIntStateOf(200) }

    val evaluation = remember(activeProfiles, structuredContextPct, frictionPct, prestoPins) {
        ResearchCorpusSynthesisCatalog.evaluate1000Dxi(
            activeProfiles = activeProfiles,
            structuredContextPct = structuredContextPct.toDouble(),
            frictionPct = frictionPct.toDouble(),
            prestoPinsTarget = prestoPins
        )
    }
    val rankedBlueprints = remember(blueprintQuery, sortMode) {
        ResearchCorpusSynthesisCatalog.rankAndFilterBlueprints(blueprintQuery, sortMode)
    }
    val synergySummary = remember(rankedBlueprints, selectedBlueprintIds) {
        ResearchCorpusSynthesisCatalog.synergizeSelection(rankedBlueprints, selectedBlueprintIds)
    }
    val ecosystemNodes = remember { ResearchCorpusSynthesisCatalog.getBioMultimodalAndApkNodes() }
    val papers = remember { ResearchCorpusSynthesisCatalog.getResearchPaperBenchmarks() }
    val glossary = remember(glossaryQuery) {
        val q = glossaryQuery.trim()
        val all = ResearchCorpusSynthesisCatalog.getNlpCorpusGlossary()
        if (q.isBlank()) all else all.filter {
            it.term.contains(q, ignoreCase = true) ||
                it.definition.contains(q, ignoreCase = true) ||
                it.linkedTags.any { tag -> tag.contains(q, ignoreCase = true) }
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("research_corpus_synthesis_panel"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("corpus_tab_bar"),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            CorpusSynthesisTab.entries.forEach { tab ->
                val selected = selectedTab == tab
                FilterChip(
                    selected = selected,
                    onClick = { selectedTab = tab },
                    label = { Text(tab.label, fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = NeonCyan.copy(alpha = 0.22f),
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
                    modifier = Modifier.testTag("corpus_tab_${tab.name.lowercase()}")
                )
            }
        }

        when (selectedTab) {
            CorpusSynthesisTab.FORCE_1000DXI -> {
                DxiCalculatorSection(
                    evaluation = evaluation,
                    activeProfiles = activeProfiles,
                    structuredContextPct = structuredContextPct,
                    frictionPct = frictionPct,
                    prestoPins = prestoPins,
                    onProfilesChange = { activeProfiles = it },
                    onContextChange = { structuredContextPct = it },
                    onFrictionChange = { frictionPct = it },
                    onPinsChange = { prestoPins = it },
                    onQueueStack = {
                        onQueueTask(
                            "1000DXI Stack (${evaluation.activeProfiles} Profiles)",
                            "${evaluation.gateVerdict} — ${evaluation.recommendationSummary}",
                            30,
                            "Cognitive Change",
                            "1000DXI & SASE",
                            listOf("1000dxi", "sase", "wal", "ossep"),
                            "#00F0FF",
                            1.25,
                            "${String.format(Locale.US, "%.1f", evaluation.dxiMultiplierX)}x DXI • ${String.format(Locale.US, "%.1f", evaluation.weeklyHoursSaved)}h/wk",
                            "https://arxiv.org/abs/2606.12231"
                        )
                    },
                    onApplyPrompt = {
                        val prompt = "1000DXI PROFILE MATRIX: Active=${evaluation.activeProfiles}, Context=${evaluation.structuredContextPct.roundToInt()}%, Friction=${evaluation.frictionPct.roundToInt()}%, ArenaScore=${String.format(Locale.US, "%.2f", evaluation.arenaScore)}. ${evaluation.recommendationSummary}"
                        onApplySystemPrompt(prompt)
                        Toast.makeText(context, "1000DXI system prompt applied", Toast.LENGTH_SHORT).show()
                    }
                )
            }

            CorpusSynthesisTab.TEMPLATES_PROMPTS -> {
                OutlinedTextField(
                    value = blueprintQuery,
                    onValueChange = { blueprintQuery = it },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Filter blueprints", tint = NeonCyan) },
                    placeholder = { Text("Filter specs, NotebookLM, Colab, Kaggle, Diffusers...", fontSize = 11.sp, color = TextMuted) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonCyan,
                        unfocusedBorderColor = CyberSurfaceBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_corpus_search")
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CorpusSortMode.entries.forEach { mode ->
                        val selected = sortMode == mode
                        FilterChip(
                            selected = selected,
                            onClick = { sortMode = mode },
                            label = { Text("Rank: ${mode.label}", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NeonViolet.copy(alpha = 0.22f),
                                selectedLabelColor = NeonCyan,
                                containerColor = CyberSurface,
                                labelColor = TextSecondary
                            ),
                            modifier = Modifier.testTag("corpus_sort_${mode.name.lowercase()}")
                        )
                    }
                }

                // Synergy Composer & Summary Card
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CyberSurfaceVariant,
                    border = BorderStroke(1.dp, NeonEmerald.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("corpus_synergy_summary_card")
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "ONE-TAP SYNERGY SYNTHESIZER (${synergySummary.selectedCount} STACKED)",
                            color = NeonEmerald,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = "Compounding ${String.format(Locale.US, "%.1f", synergySummary.combinedCompoundingScore)} • Saved ${String.format(Locale.US, "%.1f", synergySummary.totalWeeklyHoursSaved)} h/wk • Arena ${String.format(Locale.US, "%.2f", synergySummary.avgArenaScore)} • $${String.format(Locale.US, "%.2f", synergySummary.totalDailyCostUsd)}/d",
                            color = TextPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = synergySummary.synthesizedFormula,
                            color = NeonCyan,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    onApplySystemPrompt(synergySummary.synthesizedPrompt)
                                    Toast.makeText(context, "Synergy prompt applied to SuperPrompter", Toast.LENGTH_SHORT).show()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = NeonEmerald, contentColor = Color.Black),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("btn_synergize_apply_prompt")
                            ) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = "Apply synergy prompt", modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Synergize & Apply", fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = {
                                    copyToClipboard(context, "Nexus Synergy Stack", synergySummary.synthesizedPrompt)
                                },
                                border = BorderStroke(1.dp, NeonCyan),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("btn_copy_synergy_summary")
                            ) {
                                Icon(Icons.Default.ContentCopy, contentDescription = "Copy synergy summary", tint = NeonCyan, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Copy", color = NeonCyan, fontSize = 10.5.sp)
                            }
                        }
                    }
                }

                rankedBlueprints.forEach { bp ->
                    val isSelected = bp.id in selectedBlueprintIds
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = CyberSurface,
                        border = BorderStroke(1.dp, if (isSelected) NeonCyan else CyberSurfaceBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("corpus_blueprint_${bp.id}")
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .clickable {
                                            selectedBlueprintIds = if (isSelected) selectedBlueprintIds - bp.id else selectedBlueprintIds + bp.id
                                        }
                                        .testTag("corpus_select_${bp.id}")
                                ) {
                                    Icon(
                                        imageVector = if (isSelected) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                        contentDescription = if (isSelected) "Deselect ${bp.title}" else "Select ${bp.title}",
                                        tint = if (isSelected) NeonEmerald else TextMuted,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Column {
                                        Text("${bp.sku} • ${bp.assetType}", color = NeonAmber, fontSize = 9.5.sp, fontFamily = FontFamily.Monospace)
                                        Text(bp.title, color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                                IconButton(
                                    onClick = { openExternalUrl(context, bp.referenceUrl) },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = "Open ${bp.title}", tint = NeonCyan, modifier = Modifier.size(16.dp))
                                }
                            }
                            Text(
                                text = "Compounding ${bp.compoundingScore} • ${bp.roiMultiplierX}x ROI • ${bp.weeklyHoursSaved}h/wk • Arena ${bp.arenaScore} • ${bp.bpmCadence} BPM",
                                color = NeonEmerald,
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace
                            )
                            Text(bp.synergyFormula, color = TextSecondary, fontSize = 10.5.sp)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                bp.stackComponents.forEach { tag -> CorpusTagChip(tag, NeonCyan) }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                OutlinedButton(
                                    onClick = { copyToClipboard(context, bp.sku, bp.zeroTouchPrompt) },
                                    border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.6f)),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("btn_copy_${bp.id}")
                                ) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = "Copy prompt for ${bp.sku}", tint = NeonCyan, modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("One-Tap Copy", color = NeonCyan, fontSize = 10.sp)
                                }
                                OutlinedButton(
                                    onClick = {
                                        onApplySystemPrompt(bp.zeroTouchPrompt)
                                        Toast.makeText(context, "Applied ${bp.sku} prompt", Toast.LENGTH_SHORT).show()
                                    },
                                    border = BorderStroke(1.dp, NeonViolet.copy(alpha = 0.7f)),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("btn_apply_${bp.id}")
                                ) {
                                    Text("Apply", color = NeonViolet, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                                Button(
                                    onClick = {
                                        onQueueTask(
                                            bp.title,
                                            bp.zeroTouchPrompt,
                                            bp.bpmCadence / 4,
                                            "Cognitive Change",
                                            bp.domainLane,
                                            bp.stackComponents,
                                            "#00F0FF",
                                            bp.estCostUsdPerDay,
                                            "${bp.roiMultiplierX}x ROI • ${bp.weeklyHoursSaved}h/wk",
                                            bp.referenceUrl
                                        )
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = Color.Black),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("btn_queue_${bp.id}")
                                ) {
                                    Icon(Icons.Default.AddTask, contentDescription = "Queue ${bp.sku}", modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(3.dp))
                                    Text("Queue", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            CorpusSynthesisTab.ECOSYSTEMS_APKS -> {
                ecosystemNodes.forEach { node ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = CyberSurface,
                        border = BorderStroke(1.dp, NeonViolet.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ecosystem_node_${node.id}")
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(node.layerGroup.uppercase(Locale.US), color = NeonViolet, fontSize = 9.5.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                                    Text(node.name, color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                                IconButton(
                                    onClick = { openExternalUrl(context, node.referenceUrl) },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = "Open ${node.name}", tint = NeonCyan, modifier = Modifier.size(16.dp))
                                }
                            }
                            Text(node.capabilities, color = TextSecondary, fontSize = 10.5.sp)
                            Text("BioSpec / Context: ${node.bioSpecContext}", color = NeonCyan, fontSize = 10.sp)
                            Text("Runtime & Gate: ${node.runtimeTarget} | ${node.gateRule}", color = NeonEmerald, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                            Button(
                                onClick = {
                                    onQueueTask(
                                        node.name,
                                        "${node.capabilities} Gate: ${node.gateRule}",
                                        25,
                                        "Situation Modification",
                                        node.layerGroup,
                                        listOf("apk", "bio", "vlm", "runtime"),
                                        "#BD00FF",
                                        0.85,
                                        node.gateRule,
                                        node.referenceUrl
                                    )
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = NeonViolet, contentColor = Color.White),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("btn_queue_node_${node.id}")
                            ) {
                                Icon(Icons.Default.Bolt, contentDescription = "Queue ${node.name}", modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Queue Ecosystem Stack", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            CorpusSynthesisTab.BENCHMARKS_GLOSSARY -> {
                OutlinedTextField(
                    value = glossaryQuery,
                    onValueChange = { glossaryQuery = it },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Filter glossary", tint = NeonCyan) },
                    placeholder = { Text("Search SASE, WAL, QTE, LAT, BioPrompts, Dual-LLC...", fontSize = 11.sp, color = TextMuted) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonCyan,
                        unfocusedBorderColor = CyberSurfaceBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_glossary_filter")
                )

                Text("ATTACHED RESEARCH CORPUS & CIAA / QTE BENCHMARKS", color = NeonAmber, fontSize = 10.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Black)
                papers.forEach { paper ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = CyberSurface,
                        border = BorderStroke(1.dp, CyberSurfaceBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("paper_benchmark_${paper.id}")
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${paper.citationTag} • ${paper.roiBoostLabel}", color = NeonAmber, fontSize = 9.5.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                                    Text(paper.title, color = TextPrimary, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                                }
                                IconButton(
                                    onClick = { openExternalUrl(context, paper.referenceUrl) },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = "Open ${paper.citationTag}", tint = NeonCyan, modifier = Modifier.size(16.dp))
                                }
                            }
                            Text(paper.corpusScale, color = NeonCyan, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                            Text(paper.keyMetrics, color = TextSecondary, fontSize = 10.5.sp)
                            Text("Action: ${paper.operationalTakeaway}", color = NeonEmerald, fontSize = 10.5.sp, fontWeight = FontWeight.Medium)
                            OutlinedButton(
                                onClick = {
                                    onQueueTask(
                                        paper.title,
                                        "${paper.keyMetrics} -> ${paper.operationalTakeaway}",
                                        30,
                                        "Cognitive Change",
                                        "Research Benchmark",
                                        paper.stackTags,
                                        "#FFB800",
                                        0.0,
                                        paper.roiBoostLabel,
                                        paper.referenceUrl
                                    )
                                },
                                border = BorderStroke(1.dp, NeonAmber),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("btn_queue_paper_${paper.id}")
                            ) {
                                Text("Queue Benchmark Action", color = NeonAmber, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                Text("NLP CORPUS • MONETIZATION • TOPIC GLOSSARY (${glossary.size})", color = NeonCyan, fontSize = 10.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Black)
                glossary.forEach { item ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = CyberSurfaceVariant,
                        border = BorderStroke(1.dp, CyberSurfaceBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("glossary_item_${item.id}")
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("${item.topicGroup.uppercase(Locale.US)} • ${item.term}", color = TextPrimary, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                            Text(item.definition, color = TextSecondary, fontSize = 10.5.sp)
                            Text(item.formulaOrSpec, color = NeonCyan, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                item.linkedTags.forEach { tag -> CorpusTagChip(tag, NeonEmerald) }
                            }
                        }
                    }
                }
            }

            CorpusSynthesisTab.MULTI_PLATFORM_INGEST -> {
                MultiPlatformIngestionSubPanel(
                    onQueueTask = onQueueTask,
                    onApplySystemPrompt = onApplySystemPrompt
                )
            }

            CorpusSynthesisTab.TRI_LLC_R10 -> {
                TriLlcSovereignPanel(
                    onQueueTask = onQueueTask,
                    onApplySystemPrompt = onApplySystemPrompt
                )
            }
        }
    }
}

@Composable
private fun DxiCalculatorSection(
    evaluation: DxiForceEvaluation,
    activeProfiles: Int,
    structuredContextPct: Float,
    frictionPct: Float,
    prestoPins: Int,
    onProfilesChange: (Int) -> Unit,
    onContextChange: (Float) -> Unit,
    onFrictionChange: (Float) -> Unit,
    onPinsChange: (Int) -> Unit,
    onQueueStack: () -> Unit,
    onApplyPrompt: () -> Unit
) {
    val gateColor = when {
        evaluation.arenaScore >= 8.5 -> NeonEmerald
        evaluation.arenaScore >= 6.5 -> NeonAmber
        else -> NeonRose
    }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = CyberSurfaceVariant,
        border = BorderStroke(1.dp, gateColor.copy(alpha = 0.6f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("dxi_calculator_card")
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "1000DXI FORCE MULTIPLIER & ARENASCORE ENGINE",
                color = NeonCyan,
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Black
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                MetricTile("LEVERAGE", "${String.format(Locale.US, "%.1f", evaluation.dxiMultiplierX)}x", NeonCyan)
                MetricTile("COMPOUND", String.format(Locale.US, "%.1f", evaluation.compoundingScore), NeonViolet)
                MetricTile("SAVED/WK", "${String.format(Locale.US, "%.1f", evaluation.weeklyHoursSaved)}h", NeonEmerald)
                MetricTile("ARENA", String.format(Locale.US, "%.2f", evaluation.arenaScore), gateColor)
            }
            Text(
                text = "Payback: ${String.format(Locale.US, "%.2f", evaluation.paybackWeeks)} wks • OSSEP Presto Yield (${prestoPins} pins @ $30): $${String.format(Locale.US, "%,.0f", evaluation.corridorRevenueUsd)}",
                color = NeonAmber,
                fontSize = 10.5.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold
            )

            SliderRow(
                label = "Active Profiles: $activeProfiles / 1000",
                value = activeProfiles.toFloat(),
                range = 10f..1000f,
                onValueChange = { onProfilesChange(it.roundToInt()) },
                testTag = "slider_dxi_profiles"
            )
            SliderRow(
                label = "SASE Structured Context: ${structuredContextPct.roundToInt()}%",
                value = structuredContextPct,
                range = 20f..100f,
                onValueChange = onContextChange,
                testTag = "slider_dxi_context"
            )
            SliderRow(
                label = "Manual Friction: ${frictionPct.roundToInt()}%",
                value = frictionPct,
                range = 5f..80f,
                onValueChange = onFrictionChange,
                testTag = "slider_dxi_friction"
            )
            SliderRow(
                label = "Chicago/MKE Presto Purple Pins: $prestoPins",
                value = prestoPins.toFloat(),
                range = 0f..882f,
                onValueChange = { onPinsChange(it.roundToInt()) },
                testTag = "slider_presto_pins"
            )

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = CyberBg,
                border = BorderStroke(1.dp, gateColor.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(evaluation.gateVerdict, color = gateColor, fontSize = 10.5.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Black)
                    Text(evaluation.recommendationSummary, color = TextSecondary, fontSize = 10.5.sp)
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onQueueStack,
                    colors = ButtonDefaults.buttonColors(containerColor = NeonEmerald, contentColor = Color.Black),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("btn_queue_1000dxi_stack")
                ) {
                    Icon(Icons.Default.AddTask, contentDescription = "Queue 1000DXI Stack", modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Queue Stack", fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = onApplyPrompt,
                    border = BorderStroke(1.dp, NeonCyan),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("btn_apply_1000dxi_prompt")
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = "Apply 1000DXI Prompt", tint = NeonCyan, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Apply Prompt", color = NeonCyan, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun SliderRow(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    testTag: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
        Text(label, color = TextPrimary, fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold)
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = NeonCyan,
                activeTrackColor = NeonCyan,
                inactiveTrackColor = CyberSurface
            ),
            modifier = Modifier.testTag(testTag)
        )
    }
}

@Composable
private fun MetricTile(label: String, value: String, accent: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, color = TextMuted, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
        Text(value, color = accent, fontSize = 13.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace)
    }
}

@Composable
private fun CorpusTagChip(text: String, color: Color) {
    Surface(
        shape = RoundedCornerShape(4.dp),
        color = color.copy(alpha = 0.14f),
        border = BorderStroke(0.5.dp, color.copy(alpha = 0.45f))
    ) {
        Text(
            text = text,
            color = color,
            fontSize = 8.5.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
        )
    }
}

private fun copyToClipboard(context: Context, label: String, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    clipboard?.setPrimaryClip(ClipData.newPlainText(label, text))
    Toast.makeText(context, "Copied $label prompt", Toast.LENGTH_SHORT).show()
}

private fun openExternalUrl(context: Context, url: String) {
    runCatching {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    }
}

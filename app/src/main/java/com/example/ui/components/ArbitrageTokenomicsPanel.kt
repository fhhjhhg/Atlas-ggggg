package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.Biotech
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import com.example.data.ArbitrageSectionTab
import com.example.data.ArbitrageTokenomicsCatalog
import com.example.data.StorageCloudOption
import com.example.ui.theme.CyberBg
import com.example.ui.theme.CyberSurface
import com.example.ui.theme.CyberSurfaceBorder
import com.example.ui.theme.CyberSurfaceVariant
import com.example.ui.theme.NeonAmber
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ArbitrageTokenomicsPanel(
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
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableStateOf(ArbitrageSectionTab.ARBITRAGE_TOKENOMICS) }
    var onlineCloudTb by remember { mutableIntStateOf(50) }
    var localZfsTb by remember { mutableIntStateOf(50) }
    var selectedProvider by remember { mutableStateOf(StorageCloudOption.BACKBLAZE_B2) }
    var edgeOffloadPct by remember { mutableFloatStateOf(0.80f) }

    val summary = remember(localZfsTb, onlineCloudTb, selectedProvider, edgeOffloadPct) {
        ArbitrageTokenomicsCatalog.computeArbitrageSummary(
            localZfsTb = localZfsTb,
            onlineCloudTb = onlineCloudTb,
            cloudProvider = selectedProvider,
            baselineCloudApiUsdPerDay = 24.0,
            edgeOffloadFraction = edgeOffloadPct.toDouble()
        )
    }

    val opportunities = remember { ArbitrageTokenomicsCatalog.getRankedArbitrageOpportunities() }
    val pipelines = remember { ArbitrageTokenomicsCatalog.getMultimodalPipelines() }
    val optimizers = remember { ArbitrageTokenomicsCatalog.getPromptOptimizers() }
    val sprintDays = remember { ArbitrageTokenomicsCatalog.getSevenDaySprintBlueprint() }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("arbitrage_tokenomics_panel"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Section Mode Switcher
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ArbitrageSectionTab.entries.forEach { tab ->
                val selected = selectedTab == tab
                FilterChip(
                    selected = selected,
                    onClick = { selectedTab = tab },
                    label = { Text(tab.label, fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = NeonAmber.copy(alpha = 0.2f),
                        selectedLabelColor = NeonAmber,
                        containerColor = CyberSurface,
                        labelColor = TextSecondary
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = selected,
                        borderColor = CyberSurfaceBorder,
                        selectedBorderColor = NeonAmber
                    ),
                    modifier = Modifier.testTag("arb_tab_${tab.name.lowercase()}")
                )
            }
        }

        when (selectedTab) {
            ArbitrageSectionTab.ARBITRAGE_TOKENOMICS -> {
                // Interactive 100TB Storage + Edge Tokenomics Arbitrage Simulator
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CyberSurfaceVariant,
                    border = BorderStroke(1.dp, NeonEmerald.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("arbitrage_calculator_card")
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.TrendingUp, contentDescription = null, tint = NeonEmerald, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "100TB HYBRID STORAGE & TOKENOMICS ARBITRAGE",
                                color = NeonEmerald,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.Monospace
                            )
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            StorageCloudOption.entries.forEach { opt ->
                                val isSel = selectedProvider == opt
                                FilterChip(
                                    selected = isSel,
                                    onClick = { selectedProvider = opt },
                                    label = { Text("${opt.label} ($${opt.rateUsdPerTbMonth}/TB)", fontSize = 9.5.sp) },
                                    modifier = Modifier.testTag("arb_storage_${opt.name.lowercase()}")
                                )
                            }
                        }

                        Text(
                            text = "Local ZFS RAIDZ2: ${localZfsTb}TB • Online S3 (${selectedProvider.label}): ${onlineCloudTb}TB • Total: ${localZfsTb + onlineCloudTb}TB",
                            color = TextPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Slider(
                            value = onlineCloudTb.toFloat(),
                            onValueChange = {
                                val c = it.toInt().coerceIn(0, 100)
                                onlineCloudTb = c
                                localZfsTb = 100 - c
                            },
                            valueRange = 0f..100f,
                            colors = SliderDefaults.colors(thumbColor = NeonCyan, activeTrackColor = NeonCyan),
                            modifier = Modifier.testTag("slider_hybrid_tb_split")
                        )

                        Text(
                            text = "Edge Offload (llama.cpp / Kai 9000): ${(edgeOffloadPct * 100).toInt()}% • ${selectedProvider.egressNote}",
                            color = TextSecondary,
                            fontSize = 10.5.sp
                        )
                        Slider(
                            value = edgeOffloadPct,
                            onValueChange = { edgeOffloadPct = it },
                            valueRange = 0.1f..0.95f,
                            colors = SliderDefaults.colors(thumbColor = NeonEmerald, activeTrackColor = NeonEmerald),
                            modifier = Modifier.testTag("slider_edge_offload")
                        )

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = CyberBg,
                            border = BorderStroke(0.5.dp, CyberSurfaceBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(
                                    text = "Cloud S3 Run-Rate: ${ArbitrageTokenomicsCatalog.formatUsd(summary.monthlyCloudStorageUsd)}/mo • API Spend: ${ArbitrageTokenomicsCatalog.formatUsd(summary.dailyApiSpendWithOffloadUsd)}/d",
                                    color = NeonCyan,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )
                                Text(
                                    text = "Arbitrage Savings: +${ArbitrageTokenomicsCatalog.formatUsd(summary.netMonthlyArbitrageSavingsUsd)}/mo • Force Multiplier: ${String.format(java.util.Locale.US, "%.2f", summary.compoundingForceMultiplier)}x",
                                    color = NeonAmber,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                    }
                }

                // Ranked Arbitrage Opportunities
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    opportunities.forEach { opp ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = CyberSurfaceVariant,
                            border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.4f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("arb_opp_${opp.id}")
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "#${opp.rank} • ${opp.sku} • Arena ${opp.arenaScore} • ${opp.feasibilityPercent.toInt()}% Feasible",
                                            color = NeonCyan,
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = FontFamily.Monospace
                                        )
                                        Text(
                                            text = opp.title,
                                            color = TextPrimary,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(opp.referenceUrl))) }
                                        },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                            contentDescription = "Open ${opp.title}",
                                            tint = NeonCyan,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                }
                                Text(text = opp.summary, color = TextSecondary, fontSize = 10.5.sp, lineHeight = 14.sp)
                                Text(
                                    text = "${opp.roiMultiplierLabel} • +${opp.weeklyHoursSaved}h/wk",
                                    color = NeonEmerald,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        opp.stackTags.take(4).forEach { ArbChip(it, NeonAmber) }
                                    }
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Button(
                                        onClick = {
                                            onQueueTask(
                                                opp.title,
                                                opp.summary,
                                                30,
                                                "Cognitive Change",
                                                opp.category,
                                                opp.stackTags,
                                                "#00FFA3",
                                                opp.dailyCostUsd,
                                                opp.roiMultiplierLabel,
                                                opp.referenceUrl
                                            )
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = NeonEmerald, contentColor = Color.Black),
                                        modifier = Modifier.testTag("btn_queue_arb_${opp.id}")
                                    ) {
                                        Icon(Icons.Default.AddTask, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Queue", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            ArbitrageSectionTab.VLMS_DIFFUSERS_BIO -> {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Biotech, contentDescription = null, tint = NeonViolet, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "OPEN INFERENCE: VLMs • GANs • STABLE DIFFUSERS • EVO BIO",
                        color = NeonViolet,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    pipelines.forEach { pipe ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = CyberSurfaceVariant,
                            border = BorderStroke(1.dp, NeonViolet.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("mm_pipeline_${pipe.id}")
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = pipe.modality.uppercase(),
                                            color = NeonViolet,
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = FontFamily.Monospace
                                        )
                                        Text(
                                            text = pipe.name,
                                            color = TextPrimary,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(pipe.referenceUrl))) }
                                        },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                            contentDescription = "Open ${pipe.name}",
                                            tint = NeonCyan,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                }
                                Text(text = "Models: ${pipe.modelsAndTools}", color = TextSecondary, fontSize = 10.5.sp)
                                Text(text = "Flow: ${pipe.biopromptLayerFlow}", color = NeonCyan, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                                Text(text = "Gate: ${pipe.gateThreshold}", color = NeonEmerald, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }

            ArbitrageSectionTab.DSPY_TEXTGRAD_ARIZE -> {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "PROMPT OPTIMIZATION & TELEMETRY: DSPy • TextGrad • Arize",
                        color = NeonCyan,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    optimizers.forEach { opt ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = CyberSurfaceVariant,
                            border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("opt_card_${opt.id}")
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = opt.role,
                                            color = NeonEmerald,
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = FontFamily.Monospace
                                        )
                                        Text(
                                            text = opt.toolName,
                                            color = TextPrimary,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(opt.url))) }
                                        },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                            contentDescription = "Open ${opt.toolName}",
                                            tint = NeonCyan,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                }
                                Text(text = opt.mechanism, color = TextSecondary, fontSize = 10.5.sp, lineHeight = 14.sp)
                                Text(text = opt.empiricalGain, color = NeonAmber, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    opt.tags.forEach { ArbChip("#$it", NeonCyan) }
                                }
                            }
                        }
                    }
                }
            }

            ArbitrageSectionTab.SPRINT_AND_RESOURCES -> {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CalendarToday, contentDescription = null, tint = NeonAmber, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "7-DAY MULTI-CITY SPRINT & SHARED GEMINI BRIEF",
                        color = NeonAmber,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace
                    )
                }

                Button(
                    onClick = {
                        runCatching {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://share.gemini.google/Ty0PdKPDCiHN")))
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonViolet, contentColor = Color.White),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("btn_open_shared_gemini_brief")
                ) {
                    Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Open Shared Brief (share.gemini.google)", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    sprintDays.forEach { day ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = CyberBg,
                            border = BorderStroke(1.dp, NeonAmber.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("sprint_day_${day.dayNumber}")
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "DAY ${day.dayNumber} • ${day.focusArea} • [${day.outputArtifactDelta}]",
                                    color = NeonAmber,
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )
                                Text(text = day.operationalBlock, color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                                Text(text = "Module: ${day.deployedModule}", color = NeonEmerald, fontSize = 10.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ArbChip(text: String, color: Color) {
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

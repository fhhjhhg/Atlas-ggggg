package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AgentStackLiftMode
import com.example.data.PortfolioEcosystemMode
import com.example.data.UnifiedPortfolioAndBinderRepository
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
import java.text.NumberFormat
import java.util.Locale

@Composable
fun UnifiedPortfolioAndBinderSection(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val money = remember { NumberFormat.getCurrencyInstance(Locale.US) }

    // Unified Portfolio Controls
    var ecosystemMode by remember { mutableStateOf(PortfolioEcosystemMode.DEDUPLICATED) }
    var agentStackMode by remember { mutableStateOf(AgentStackLiftMode.PHASE_1) }
    var strHaircutPct by remember { mutableDoubleStateOf(25.0) }
    var frictionReservePct by remember { mutableDoubleStateOf(4.0) }

    val rollup = remember(ecosystemMode, agentStackMode, strHaircutPct, frictionReservePct) {
        UnifiedPortfolioAndBinderRepository.calculatePortfolioRollup(
            ecosystemMode = ecosystemMode,
            agentStackMode = agentStackMode,
            strDormHaircutPct = strHaircutPct,
            frictionReservePct = frictionReservePct
        )
    }

    // Dual-Engine Diffusion Router Controls
    var selectedTaskType by remember { mutableStateOf("hud_card") }
    var maxLatencyMs by remember { mutableIntStateOf(400) }
    var edgeRamGb by remember { mutableDoubleStateOf(1.4) }
    val dispatchResult = remember(selectedTaskType, maxLatencyMs, edgeRamGb) {
        UnifiedPortfolioAndBinderRepository.dispatchDiffusion(
            taskType = selectedTaskType,
            maxLatencyMs = maxLatencyMs,
            edgeRamAvailableGb = edgeRamGb
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("unified_portfolio_binder_section"),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Unified Portfolio Master Rollup Card
        item {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = CyberSurface,
                border = BorderStroke(1.dp, NeonEmerald.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.AccountBalance,
                            contentDescription = "Unified Portfolio",
                            tint = NeonEmerald,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "UNIFIED PORTFOLIO ROLLUP (ASSETCO + OPCO)",
                            color = NeonEmerald,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "${money.format(rollup.stressAdjustedNetMonthly)}/mo • ${money.format(rollup.stressAdjustedNetAnnual)}/yr",
                        color = NeonEmerald,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = "Stress-Adjusted Net (${ecosystemMode.label} + ${agentStackMode.label})",
                        color = TextSecondary,
                        fontSize = 10.sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                    // Ecosystem mode toggle
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PortfolioEcosystemMode.entries.forEach { mode ->
                            val active = ecosystemMode == mode
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = if (active) NeonCyan.copy(alpha = 0.2f) else CyberSurfaceVariant,
                                border = BorderStroke(1.dp, if (active) NeonCyan else CyberSurfaceBorder),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .clickable { ecosystemMode = mode }
                                    .testTag("portfolio_mode_${mode.name}")
                            ) {
                                Text(
                                    text = "${mode.label} (${money.format(mode.monthlyBaseUsd)})",
                                    color = if (active) NeonCyan else TextSecondary,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    // Agent stack mode toggle
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AgentStackLiftMode.entries.forEach { mode ->
                            val active = agentStackMode == mode
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = if (active) NeonViolet.copy(alpha = 0.2f) else CyberSurfaceVariant,
                                border = BorderStroke(1.dp, if (active) NeonViolet else CyberSurfaceBorder),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .clickable { agentStackMode = mode }
                                    .testTag("agent_stack_${mode.name}")
                            ) {
                                Text(
                                    text = "${mode.label} (+${money.format(mode.monthlyLiftUsd)})",
                                    color = if (active) NeonViolet else TextSecondary,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text("STR / Dorm Haircut: ${"%.1f".format(strHaircutPct)}% (-${money.format(rollup.strHaircutMonthly)}/mo)", color = TextSecondary, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                    Slider(
                        value = strHaircutPct.toFloat(),
                        onValueChange = { strHaircutPct = it.toDouble() },
                        valueRange = 0f..50f,
                        colors = SliderDefaults.colors(thumbColor = NeonAmber, activeTrackColor = NeonAmber, inactiveTrackColor = CyberBg)
                    )
                    Text("Friction Reserve: ${"%.1f".format(frictionReservePct)}% (-${money.format(rollup.frictionReserveMonthly)}/mo)", color = TextSecondary, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                    Slider(
                        value = frictionReservePct.toFloat(),
                        onValueChange = { frictionReservePct = it.toDouble() },
                        valueRange = 0f..15f,
                        colors = SliderDefaults.colors(thumbColor = NeonRose, activeTrackColor = NeonRose, inactiveTrackColor = CyberBg)
                    )

                    Spacer(modifier = Modifier.height(6.dp))
                    RollupLine("AssetCo Active (SS + 1-Dorm)", "${money.format(rollup.assetCoActiveMonthly)}/mo", "${money.format(rollup.assetCoActiveAnnual)}/yr", NeonCyan)
                    RollupLine("AssetCo 2-Dorm Upside Memo", "+${money.format(rollup.assetCo2DormUpsideDeltaMonthly)}/mo", "Ref only", TextMuted)
                    RollupLine("OpCo Active (Eco + Lift)", "${money.format(rollup.opCoActiveMonthly)}/mo", "${money.format(rollup.opCoActiveAnnual)}/yr", NeonViolet)
                    RollupLine("Unified Gross Total", "${money.format(rollup.unifiedGrossMonthly)}/mo", "${money.format(rollup.unifiedGrossAnnual)}/yr", TextPrimary)

                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = {
                            val json = UnifiedPortfolioAndBinderRepository.buildRollupWorkflowJson(rollup)
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            clipboard.setPrimaryClip(ClipData.newPlainText("Unified Portfolio JSON", json))
                            Toast.makeText(context, "Copied Unified Portfolio JSON payload", Toast.LENGTH_SHORT).show()
                        },
                        border = BorderStroke(1.dp, NeonEmerald.copy(alpha = 0.6f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonEmerald),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("btn_copy_unified_portfolio_json")
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = "Copy JSON", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Copy Portfolio Rollup JSON", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // 2. Dual-Engine Diffusion Dispatch Router Simulator
        item {
            val tierAccent = when (dispatchResult.tier) {
                "TIER_1_DISCRETE_BLOCK" -> NeonEmerald
                "TIER_2A_CONTINUOUS_VISION" -> NeonCyan
                "TIER_2B_SE3_BIOMOLECULAR" -> NeonViolet
                else -> NeonAmber
            }
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = CyberSurface,
                border = BorderStroke(1.dp, tierAccent.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = "Dual-Engine Diffusion", tint = tierAccent, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "DUAL-ENGINE DIFFUSION ROUTER (/api/v1/diffusion/dispatch)",
                            color = tierAccent,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        UnifiedPortfolioAndBinderRepository.DIFFUSION_TASK_TYPES.forEach { task ->
                            val selected = selectedTaskType == task
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = if (selected) tierAccent.copy(alpha = 0.22f) else CyberSurfaceVariant,
                                border = BorderStroke(1.dp, if (selected) tierAccent else CyberSurfaceBorder),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clickable {
                                        selectedTaskType = task
                                        maxLatencyMs = if (task in listOf("hud_card", "whisper_script")) 400 else 1500
                                    }
                                    .testTag("diffusion_task_$task")
                            ) {
                                Text(
                                    text = task,
                                    color = if (selected) tierAccent else TextSecondary,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Max Latency: ${maxLatencyMs} ms (<= 800 ms overrides to Tier 1)", color = TextSecondary, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                    Slider(
                        value = maxLatencyMs.toFloat(),
                        onValueChange = { maxLatencyMs = it.toInt() },
                        valueRange = 50f..2000f,
                        colors = SliderDefaults.colors(thumbColor = tierAccent, activeTrackColor = tierAccent, inactiveTrackColor = CyberBg)
                    )
                    Text("Edge Available RAM: ${"%.1f".format(edgeRamGb)} GB (safe <= 2.0 GB)", color = TextSecondary, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                    Slider(
                        value = edgeRamGb.toFloat(),
                        onValueChange = { edgeRamGb = it.toDouble() },
                        valueRange = 0.5f..4.0f,
                        colors = SliderDefaults.colors(thumbColor = NeonCyan, activeTrackColor = NeonCyan, inactiveTrackColor = CyberBg)
                    )

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = CyberBg,
                        border = BorderStroke(1.dp, CyberSurfaceBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = dispatchResult.toJsonString(),
                            color = tierAccent,
                            fontSize = 9.sp,
                            fontFamily = FontFamily.Monospace,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }
        }

        // 3. 5-Layer Bioprompt Genome
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "5-LAYER BIOPROMPT GENOME (WAL 60% / 85%)",
                    color = NeonViolet,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace
                )
                OutlinedButton(
                    onClick = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(
                            ClipData.newPlainText("5-Layer Bioprompt", UnifiedPortfolioAndBinderRepository.CANONICAL_BIOPROMPT_HEADER)
                        )
                        Toast.makeText(context, "Copied canonical 5-Layer Bioprompt header", Toast.LENGTH_SHORT).show()
                    },
                    border = BorderStroke(1.dp, NeonViolet.copy(alpha = 0.5f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonViolet),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Text("Copy Header", fontSize = 9.sp)
                }
            }
        }
        items(UnifiedPortfolioAndBinderRepository.biopromptGenomeLayers) { layer ->
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = CyberSurfaceVariant,
                border = BorderStroke(1.dp, CyberSurfaceBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text(
                        text = "Layer ${layer.layerNumber} — ${layer.title} (${layer.subtitle})",
                        color = NeonViolet,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(text = layer.specification, color = TextSecondary, fontSize = 9.sp)
                }
            }
        }

        // 4. Dual-Engine Routing Matrix
        item {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "DUAL-ENGINE ROUTING MATRIX & OBSERVABILITY",
                color = NeonCyan,
                fontSize = 10.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace
            )
            Text(
                text = "Arize Phoenix (localhost:6006, Wasserstein > 0.25) • Langfuse (localhost:3000) • BrainRepo PARA",
                color = TextMuted,
                fontSize = 8.sp,
                fontFamily = FontFamily.Monospace
            )
        }
        items(UnifiedPortfolioAndBinderRepository.dualEngineMatrix) { row ->
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = CyberSurface,
                border = BorderStroke(1.dp, CyberSurfaceBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text(text = row.engineTier, color = NeonCyan, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Text(text = "${row.modelsAndEndpoints} • ${row.latencyOrSpeed}", color = TextPrimary, fontSize = 9.sp)
                    Text(text = "${row.artifacts} | Guardrail: ${row.ramGuardrail}", color = TextSecondary, fontSize = 9.sp)
                }
            }
        }

        // 5. 6-Frame Storyboard Blueprint
        item {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "6-FRAME STORYBOARD BLUEPRINT",
                color = NeonAmber,
                fontSize = 10.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace
            )
        }
        items(UnifiedPortfolioAndBinderRepository.storyboardFrames) { frame ->
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = CyberSurfaceVariant,
                border = BorderStroke(1.dp, NeonAmber.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text(text = "Frame ${frame.frameNumber}: ${frame.title}", color = NeonAmber, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Text(text = frame.visualElement, color = TextPrimary, fontSize = 9.sp)
                    Text(text = "Cue: ${frame.motionCue}", color = TextSecondary, fontSize = 9.sp)
                }
            }
        }
    }
}

@Composable
private fun RollupLine(
    label: String,
    monthly: String,
    annual: String,
    accent: androidx.compose.ui.graphics.Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, color = TextSecondary, fontSize = 9.sp, modifier = Modifier.weight(1f))
        Text(text = "$monthly ($annual)", color = accent, fontSize = 9.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
    }
}

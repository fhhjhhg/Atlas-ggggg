package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddTask
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.IngestionSubTab
import com.example.data.MultiPlatformIngestionCatalog
import com.example.ui.theme.CyberBg
import com.example.ui.theme.CyberSurface
import com.example.ui.theme.CyberSurfaceBorder
import com.example.ui.theme.CyberSurfaceVariant
import com.example.ui.theme.NeonAmber
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MultiPlatformIngestionSubPanel(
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
    var subTab by remember { mutableStateOf(IngestionSubTab.PLATFORM_MATRIX) }
    var appletQuery by remember { mutableStateOf("") }

    val routes = remember { MultiPlatformIngestionCatalog.getPlatformRoutes() }
    val timeboxes = remember { MultiPlatformIngestionCatalog.getTimeBoxedBlocks() }
    val next10 = remember { MultiPlatformIngestionCatalog.getNext10Actions() }
    val scoreboard = remember { MultiPlatformIngestionCatalog.getRankedScoreboard() }
    val forecasts = remember { MultiPlatformIngestionCatalog.getFiveYearProForma() }
    val hwPhases = remember { MultiPlatformIngestionCatalog.getNvidiaHardwarePhases() }
    val applets = remember(appletQuery) {
        val q = appletQuery.trim()
        val all = MultiPlatformIngestionCatalog.getAppletAccessHistory()
        if (q.isBlank()) all else all.filter {
            it.name.contains(q, ignoreCase = true) ||
                it.description.contains(q, ignoreCase = true) ||
                it.synergyRole.contains(q, ignoreCase = true) ||
                it.sourceType.contains(q, ignoreCase = true)
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("multi_platform_ingestion_panel"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("ingestion_subtab_bar"),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            IngestionSubTab.entries.forEach { tab ->
                val selected = subTab == tab
                FilterChip(
                    selected = selected,
                    onClick = { subTab = tab },
                    label = { Text(tab.label, fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = NeonViolet.copy(alpha = 0.24f),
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
                    modifier = Modifier.testTag("ingest_subtab_${tab.name.lowercase()}")
                )
            }
        }

        when (subTab) {
            IngestionSubTab.PLATFORM_MATRIX -> {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CyberSurfaceVariant,
                    border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("universal_ingestion_prompt_card")
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "UNIVERSAL MULTI-PLATFORM INGESTION SPEC (${MultiPlatformIngestionCatalog.SPEC_SKU})",
                            color = NeonCyan,
                            fontSize = 9.5.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Black
                        )
                        Text(
                            text = "Cross-platform grounding across Kotlin/F-Droid APKs, Gemini Notebook, Colab Evo 2 (40B), LM Studio, DSPy/TextGrad/Arize OTel, Claude/DeepSeek/Kimi & Diffusers. Gate: ArenaScore >= 8.0.",
                            color = TextSecondary,
                            fontSize = 10.5.sp
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    onApplySystemPrompt(MultiPlatformIngestionCatalog.UNIVERSAL_SYSTEM_PROMPT)
                                    Toast.makeText(context, "Universal Ingestion Directive applied", Toast.LENGTH_SHORT).show()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = NeonEmerald, contentColor = Color.Black),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("btn_apply_universal_ingestion_prompt")
                            ) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = "Apply Universal Spec Prompt", modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Apply Spec Directive", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = {
                                    copyClip(context, "Universal Spec", MultiPlatformIngestionCatalog.UNIVERSAL_SYSTEM_PROMPT)
                                },
                                border = BorderStroke(1.dp, NeonCyan),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("btn_copy_universal_ingestion_prompt")
                            ) {
                                Icon(Icons.Default.ContentCopy, contentDescription = "Copy Universal Spec Prompt", tint = NeonCyan, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Copy", color = NeonCyan, fontSize = 10.sp)
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { copyClip(context, "Wireless ADB Sidecar", MultiPlatformIngestionCatalog.WIRELESS_ADB_SIDECAR_SCRIPT) },
                                border = BorderStroke(1.dp, NeonViolet),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("btn_copy_adb_sidecar_script")
                            ) {
                                Text("Copy Sidecar ADB", color = NeonViolet, fontSize = 9.5.sp, fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = { copyClip(context, "Diffusers OTel Guardrails", MultiPlatformIngestionCatalog.DIFFUSERS_OTEL_GUARDRAILS) },
                                border = BorderStroke(1.dp, NeonAmber),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("btn_copy_diffusers_guardrails")
                            ) {
                                Text("Copy Diffusers Guard", color = NeonAmber, fontSize = 9.5.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                routes.forEach { route ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = CyberSurface,
                        border = BorderStroke(1.dp, CyberSurfaceBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("platform_route_${route.id}")
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(route.assignedRole, color = NeonAmber, fontSize = 9.5.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                            Text(route.platformRuntime, color = TextPrimary, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                            Text(route.executionScopeModels, color = TextSecondary, fontSize = 10.5.sp)
                            Text("Ingest: ${route.ingestionTargetFormat}", color = NeonCyan, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                            Text("Guard: ${route.ramOrCostConstraint}", color = NeonEmerald, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                        }
                    }
                }
            }

            IngestionSubTab.TIMEBOX_NEXT10 -> {
                Text("STEP-BY-STEP TIME-BOXED BLOCKS (1M -> 90M)", color = NeonCyan, fontSize = 10.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Black)
                timeboxes.forEach { block ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = CyberSurface,
                        border = BorderStroke(1.dp, CyberSurfaceBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("timebox_block_${block.id}")
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("${block.durationMin} MIN • DIFFICULTY ${block.difficultyOutOf5}/5 • ${block.arenaAndSynergyDelta}", color = NeonAmber, fontSize = 9.5.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                            Text("Trigger: ${block.humanTrigger}", color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text("Agent Action: ${block.autonomousAgentAction}", color = TextSecondary, fontSize = 10.5.sp)
                            Text("Proof: ${block.verifiedProofAndTimeSaved}", color = NeonEmerald, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                        }
                    }
                }

                Text("NEXT 10 PRIORITIZED ACTIONS (ROI & SPEED)", color = NeonEmerald, fontSize = 10.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Black)
                next10.forEach { step ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = CyberSurfaceVariant,
                        border = BorderStroke(1.dp, CyberSurfaceBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("next10_action_${step.stepNumber}")
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("#${step.stepNumber} [${step.durationMin} Min | Diff ${step.difficulty}] • ${step.arenaDelta}", color = NeonCyan, fontSize = 9.5.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                            Text(step.title, color = TextPrimary, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                            Text(step.commandOrProcedure, color = TextSecondary, fontSize = 10.sp)
                            Button(
                                onClick = {
                                    onQueueTask(
                                        "[${step.durationMin}m] ${step.title}",
                                        step.commandOrProcedure,
                                        step.durationMin.coerceAtLeast(5),
                                        "Situation Modification",
                                        "Ingestion Sprint",
                                        listOf("sase", "1000dxi", "next10"),
                                        "#00FFA3",
                                        0.0,
                                        step.arenaDelta,
                                        "https://notebooklm.google.com"
                                    )
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = Color.Black),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("btn_queue_next10_${step.stepNumber}")
                            ) {
                                Icon(Icons.Default.AddTask, contentDescription = "Queue ${step.title}", modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Queue Action", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            IngestionSubTab.SCOREBOARD_FORECAST -> {
                Text("1000X MONETIZATION & SYNERGY SCOREBOARD", color = NeonAmber, fontSize = 10.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Black)
                scoreboard.forEach { item ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = CyberSurface,
                        border = BorderStroke(1.dp, CyberSurfaceBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("scoreboard_rank_${item.rank}")
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text("#${item.rank} • ${item.bucket.uppercase()} • ${item.scaleOutOf1000}/1000 • Arena ${item.arenaScore}", color = NeonCyan, fontSize = 9.5.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                            Text(item.stackTitle, color = TextPrimary, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                            Text(item.monetizationMechanism, color = TextSecondary, fontSize = 10.sp)
                            Text("${item.weeklyHoursSaved} hrs/wk • Compounding M_CF ${item.compoundingMcf}x", color = NeonEmerald, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                        }
                    }
                }

                Text("YEAR 1–5 PRO FORMA & SEC. 41 TAX SHIELD", color = NeonEmerald, fontSize = 10.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Black)
                forecasts.forEach { yr ->
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = CyberBg,
                        border = BorderStroke(1.dp, NeonEmerald.copy(alpha = 0.4f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("forecast_${yr.yearLabel.lowercase().replace(" ", "_")}")
                    ) {
                        Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("${yr.yearLabel} (${yr.phaseName}) • Gross: ${yr.totalGrossRevenueUsd} • Outlay: ${yr.softwareSpendUsd}", color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text("Sec. 41: ${yr.sec41CreditUsd} | Total Shield: ${yr.totalTaxShieldUsd} | Time: ${yr.weeklyReclaimedTime} | ${yr.arenaAndCompounding}", color = NeonCyan, fontSize = 9.5.sp, fontFamily = FontFamily.Monospace)
                        }
                    }
                }

                Text("NVIDIA LADDER & 4-PHASE HARDWARE EXPANSION", color = NeonViolet, fontSize = 10.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Black)
                hwPhases.forEach { phase ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = CyberSurfaceVariant,
                        border = BorderStroke(1.dp, NeonViolet.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("nvidia_phase_${phase.phaseLabel.lowercase().replace(" ", "_")}")
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text("${phase.phaseLabel}: ${phase.window} (${phase.fundingAndCap})", color = NeonAmber, fontSize = 10.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                            Text("Cloud/Credits: ${phase.subscriptionsAndCredits}", color = TextSecondary, fontSize = 10.sp)
                            Text("Hardware: ${phase.hardwareAndSidecar}", color = NeonEmerald, fontSize = 10.sp)
                        }
                    }
                }
            }

            IngestionSubTab.APPLET_HISTORY -> {
                OutlinedTextField(
                    value = appletQuery,
                    onValueChange = { appletQuery = it },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Filter applet portfolio", tint = NeonCyan) },
                    placeholder = { Text("Search DashMetric, EchoPaths, Flash UI, SPANNER...", fontSize = 11.sp, color = TextMuted) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonCyan,
                        unfocusedBorderColor = CyberSurfaceBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_applet_history_search")
                )

                Text("AI STUDIO APPLET ACCESS HISTORY (${applets.size})", color = NeonCyan, fontSize = 10.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Black)
                applets.forEach { app ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = CyberSurface,
                        border = BorderStroke(1.dp, CyberSurfaceBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("applet_history_item_${app.name.lowercase().replace("[^a-z0-9]+".toRegex(), "_")}")
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("${app.sourceType} • Last: ${app.lastAccessIso} • First: ${app.firstAccessIso}", color = NeonAmber, fontSize = 9.5.sp, fontFamily = FontFamily.Monospace)
                            Text(app.name, color = TextPrimary, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                            Text(app.description, color = TextSecondary, fontSize = 10.sp)
                            Text("Synergy Hook: ${app.synergyRole}", color = NeonEmerald, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                            OutlinedButton(
                                onClick = {
                                    onQueueTask(
                                        "Integrate Applet: ${app.name}",
                                        "${app.synergyRole} — ${app.description}",
                                        20,
                                        "Situation Selection",
                                        "AI Studio Portfolio",
                                        listOf("applet", app.sourceType.lowercase(), "a2ui"),
                                        "#BD00FF",
                                        0.0,
                                        app.synergyRole,
                                        "https://aistudio.google.com"
                                    )
                                },
                                border = BorderStroke(1.dp, NeonCyan),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("btn_queue_applet_${app.name.lowercase().replace("[^a-z0-9]+".toRegex(), "_")}")
                            ) {
                                Text("Queue Synergy Integration", color = NeonCyan, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun copyClip(context: Context, label: String, text: String) {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    cm?.setPrimaryClip(ClipData.newPlainText(label, text))
    Toast.makeText(context, "Copied $label", Toast.LENGTH_SHORT).show()
}

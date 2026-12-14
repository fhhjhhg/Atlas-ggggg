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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.data.TriLlcScenarioTier
import com.example.data.TriLlcSovereignCatalog
import com.example.data.TriLlcSubTab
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
fun TriLlcSovereignPanel(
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
    var subTab by remember { mutableStateOf(TriLlcSubTab.TRI_LLC_SIM) }
    var selectedScenario by remember { mutableStateOf(TriLlcScenarioTier.MID) }
    var stackAmountUsd by remember { mutableIntStateOf(TriLlcScenarioTier.MID.defaultStackUsd) }
    var promoMonths by remember { mutableIntStateOf(TriLlcScenarioTier.MID.defaultPromoMonths) }
    var monthlyPoolUsd by remember { mutableIntStateOf(TriLlcScenarioTier.MID.defaultMonthlyPoolUsd) }

    val creditEval = remember(stackAmountUsd, promoMonths, monthlyPoolUsd) {
        TriLlcSovereignCatalog.evaluateCreditStackAmortization(
            combinedStackUsd = stackAmountUsd,
            promoMonths = promoMonths,
            monthlyPoolUsd = monthlyPoolUsd
        )
    }
    val engines = remember { TriLlcSovereignCatalog.getLiquidationEngines() }
    val rehabTiers = remember { TriLlcSovereignCatalog.getRehabTiers() }
    val underwritingRows = remember { TriLlcSovereignCatalog.getPortfolioUnderwriting() }
    val phases = remember { TriLlcSovereignCatalog.getTriLlcPhases() }
    val roleHabitatCards = remember { TriLlcSovereignCatalog.getRolesHabitatAndEvoStack() }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("tri_llc_sovereign_panel"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // R10 Apex Orchestrator System Directive Card
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = CyberSurfaceVariant,
            border = BorderStroke(1.dp, NeonAmber.copy(alpha = 0.65f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("r10_apex_directive_card")
        ) {
            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "R10 APEX ORCHESTRATOR • TRI-LLC (${TriLlcSovereignCatalog.INFOGRAPHIC_SKU})",
                    color = NeonAmber,
                    fontSize = 9.5.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Black
                )
                Text(
                    text = "Year 1 Two-LLC Rule (AssetCo 531110 + OpCo 541512 -> Outright Bldg 1 cash exception) -> Year 2 Phase 5 LLC #3 (Fleet & Tech 485999 +$40k–$50k). Hard retirement of QPython/Termux/Tasker -> MCP v1.0, A2A, OpenClaw/OpenCode, CoPaw, DSPy/Arize & Snap Specs CLAD.",
                    color = TextSecondary,
                    fontSize = 10.5.sp
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            onApplySystemPrompt(TriLlcSovereignCatalog.R10_APEX_SYSTEM_PROMPT)
                            Toast.makeText(context, "R10 Apex Directive applied", Toast.LENGTH_SHORT).show()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonAmber, contentColor = Color.Black),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("btn_apply_r10_apex_prompt")
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = "Apply R10 Apex Directive", modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Apply R10 Directive", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = {
                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                            cm?.setPrimaryClip(ClipData.newPlainText("R10 Tri-LLC Brief", TriLlcSovereignCatalog.R10_APEX_SYSTEM_PROMPT))
                            Toast.makeText(context, "Copied R10 Tri-LLC Brief", Toast.LENGTH_SHORT).show()
                        },
                        border = BorderStroke(1.dp, NeonCyan),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("btn_copy_r10_apex_prompt")
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = "Copy R10 Directive", tint = NeonCyan, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Copy", color = NeonCyan, fontSize = 10.sp)
                    }
                }
            }
        }

        // Sub-Tab Selector
        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("trillc_subtab_bar"),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            TriLlcSubTab.entries.forEach { tab ->
                val selected = subTab == tab
                FilterChip(
                    selected = selected,
                    onClick = { subTab = tab },
                    label = { Text(tab.label, fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = NeonAmber.copy(alpha = 0.22f),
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
                    modifier = Modifier.testTag("trillc_subtab_${tab.name.lowercase()}")
                )
            }
        }

        when (subTab) {
            TriLlcSubTab.TRI_LLC_SIM -> {
                // Scenario Tier Chips
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    TriLlcScenarioTier.entries.forEach { tier ->
                        val selected = selectedScenario == tier
                        FilterChip(
                            selected = selected,
                            onClick = {
                                selectedScenario = tier
                                stackAmountUsd = tier.defaultStackUsd
                                promoMonths = tier.defaultPromoMonths
                                monthlyPoolUsd = tier.defaultMonthlyPoolUsd
                            },
                            label = { Text(tier.shortLabel, fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NeonCyan.copy(alpha = 0.22f),
                                selectedLabelColor = NeonCyan,
                                containerColor = CyberSurface,
                                labelColor = TextSecondary
                            ),
                            modifier = Modifier.testTag("btn_tier_${tier.name.lowercase()}")
                        )
                    }
                }

                // Selected Scenario Card
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = CyberSurface,
                    border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("selected_scenario_card")
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(selectedScenario.badge, color = NeonAmber, fontSize = 9.5.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                        Text(selectedScenario.title, color = TextPrimary, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                        Text(selectedScenario.summary, color = TextSecondary, fontSize = 10.sp)
                        Text("Yr 1 OpCo: ${selectedScenario.yr1OpCoStack} | Yr 2 LLC #3: ${selectedScenario.yr2Llc3Gate}", color = NeonCyan, fontSize = 9.5.sp, fontFamily = FontFamily.Monospace)
                        Text("Exit: ${selectedScenario.exitHighlight}", color = NeonEmerald, fontSize = 9.5.sp, fontFamily = FontFamily.Monospace)
                    }
                }

                // Interactive 0% APR Amortization Simulator
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = CyberBg,
                    border = BorderStroke(1.dp, if (creditEval.selfLiquidatesBeforeCliff) NeonEmerald.copy(alpha = 0.55f) else NeonRose.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("credit_amortization_sim_card")
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("0% APR AMORTIZATION & DSCR REFI EXIT SIMULATOR", color = NeonEmerald, fontSize = 10.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Black)
                        Text(
                            text = "Stack: $${String.format(Locale.US, "%,d", creditEval.combinedStackUsd)} • Promo: ${creditEval.promoMonths}m • M_amort: $${String.format(Locale.US, "%,d", creditEval.monthlyRequiredPayoffUsd)}/mo • Net: ${if (creditEval.netMonthlySurplusUsd >= 0) "+" else "-"}$${String.format(Locale.US, "%,d", kotlin.math.abs(creditEval.netMonthlySurplusUsd))}/mo",
                            color = TextPrimary,
                            fontSize = 10.5.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Organic Payoff: ${String.format(Locale.US, "%.1f", creditEval.organicPayoffMonths)} mo — ${if (creditEval.selfLiquidatesBeforeCliff) "Self-liquidates before promo cliff" else "Pair with Mo 3–6 or Mo 12 DSCR Refi ($105k–$128k)"}",
                            color = if (creditEval.selfLiquidatesBeforeCliff) NeonCyan else NeonAmber,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace
                        )

                        Text("Combined 0% APR Stack ($${String.format(Locale.US, "%,d", stackAmountUsd)})", color = TextSecondary, fontSize = 10.sp)
                        Slider(
                            value = stackAmountUsd.toFloat(),
                            onValueChange = { stackAmountUsd = (it / 5000f).roundToInt() * 5000 },
                            valueRange = 45000f..320000f,
                            colors = SliderDefaults.colors(thumbColor = NeonAmber, activeTrackColor = NeonAmber),
                            modifier = Modifier.testTag("slider_trillc_stack")
                        )
                        Text("Liquidation Pool ($${String.format(Locale.US, "%,d", monthlyPoolUsd)}/mo)", color = TextSecondary, fontSize = 10.sp)
                        Slider(
                            value = monthlyPoolUsd.toFloat(),
                            onValueChange = { monthlyPoolUsd = (it / 250f).roundToInt() * 250 },
                            valueRange = 2500f..35000f,
                            colors = SliderDefaults.colors(thumbColor = NeonEmerald, activeTrackColor = NeonEmerald),
                            modifier = Modifier.testTag("slider_trillc_pool")
                        )
                        Text(creditEval.statementUtilCapNote, color = TextMuted, fontSize = 9.5.sp)
                    }
                }

                // 5 Liquidation Engines
                Text("5 LIQUIDATION ENGINES RETIRING 0% APR STACKS", color = NeonCyan, fontSize = 10.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Black)
                engines.forEach { eng ->
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = CyberSurface,
                        border = BorderStroke(1.dp, CyberSurfaceBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("liquidation_${eng.id}")
                    ) {
                        Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(eng.engineLabel, color = NeonEmerald, fontSize = 9.5.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                            Text(eng.title, color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text(eng.mechanism, color = TextSecondary, fontSize = 10.sp)
                        }
                    }
                }
            }

            TriLlcSubTab.REHAB_TIERS -> {
                Text("TIERED MONTHLY REHAB ARCHITECTURE ($1K–$50K/MO + 15% CONTINGENCY)", color = NeonAmber, fontSize = 10.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Black)
                rehabTiers.forEach { tier ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = CyberSurface,
                        border = BorderStroke(1.dp, NeonAmber.copy(alpha = 0.4f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("rehab_tier_${tier.id}")
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("${tier.tierName} • ${tier.monthlySpendRange}", color = NeonAmber, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                            Text("Target: ${tier.targetPhase} | 15% Contingency: $${String.format(Locale.US, "%,d", tier.contingency15PctUsd)} (on $${String.format(Locale.US, "%,d", tier.representativeSpendUsd)})", color = NeonCyan, fontSize = 9.5.sp, fontFamily = FontFamily.Monospace)
                            Text("SOW: ${tier.scopeOfWork}", color = TextSecondary, fontSize = 10.sp)
                            Text("Rail: ${tier.fundingRail} | Lift: ${tier.expectedNoiLift}", color = NeonEmerald, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                            OutlinedButton(
                                onClick = {
                                    onQueueTask(
                                        "Execute ${tier.tierName}",
                                        "${tier.scopeOfWork} (15% contingency = $${tier.contingency15PctUsd}).",
                                        30,
                                        "Situation Selection",
                                        "Rehab CapEx",
                                        listOf("rehab", "trillc", "15pct-contingency"),
                                        "#FFB800",
                                        tier.representativeSpendUsd.toDouble(),
                                        tier.expectedNoiLift,
                                        "https://evobioatlas.com"
                                    )
                                },
                                border = BorderStroke(1.dp, NeonAmber),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("btn_queue_${tier.id}")
                            ) {
                                Icon(Icons.Default.AddTask, contentDescription = "Queue ${tier.tierName}", tint = NeonAmber, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Queue Rehab Draw", color = NeonAmber, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            TriLlcSubTab.PORTFOLIO_35BED -> {
                Text("35-BED MULTI-PROPERTY UNDERWRITING ($710K / $23,689 NOI)", color = NeonEmerald, fontSize = 10.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Black)
                underwritingRows.forEach { row ->
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = CyberSurface,
                        border = BorderStroke(1.dp, CyberSurfaceBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("underwriting_${row.assetLabel.lowercase().replace("[^a-z0-9]+".toRegex(), "_")}")
                    ) {
                        Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("${row.assetLabel} • ${row.purchasePrice}", color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text("Loan/PITIA: ${row.loanAndPitia} | 6-Mo Reserve: ${row.reserveSixMo}", color = NeonCyan, fontSize = 9.5.sp, fontFamily = FontFamily.Monospace)
                            Text("${row.bedsAndGross} -> ${row.noiAndNetCashFlow}", color = NeonEmerald, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                        }
                    }
                }

                Text("5-PHASE TRI-LLC EXECUTION ROADMAP (YR 1 -> YR 2 LLC #3)", color = NeonViolet, fontSize = 10.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Black)
                phases.forEach { phase ->
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = CyberSurfaceVariant,
                        border = BorderStroke(1.dp, NeonViolet.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("trillc_${phase.phaseTag.lowercase().replace(" ", "_")}")
                    ) {
                        Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("${phase.phaseTag} (${phase.window}) • ${phase.title}", color = NeonViolet, fontSize = 10.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                            Text(phase.rulesAndActions, color = TextSecondary, fontSize = 10.sp)
                        }
                    }
                }
            }

            TriLlcSubTab.ROLES_HABITAT_STACK -> {
                Text("DEAL-DESK ROLES, BIOPHILIC STC-58+ HABITAT, 20D/XR & EVO MCP/RAG", color = NeonCyan, fontSize = 10.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Black)
                roleHabitatCards.forEach { card ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = CyberSurface,
                        border = BorderStroke(1.dp, CyberSurfaceBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("role_habitat_${card.id}")
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(card.groupTag, color = NeonAmber, fontSize = 9.5.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                            Text(card.title, color = TextPrimary, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                            Text(card.summary, color = TextSecondary, fontSize = 10.sp)
                            Text(card.specsAndTools, color = NeonCyan, fontSize = 9.5.sp, fontFamily = FontFamily.Monospace)
                            Button(
                                onClick = {
                                    onQueueTask(
                                        card.title,
                                        "${card.summary} [${card.specsAndTools}]",
                                        card.cadenceMin,
                                        "Situation Modification",
                                        card.groupTag,
                                        listOf("r10", "habitat", "mcp", "evo"),
                                        "#00F0FF",
                                        0.0,
                                        "STC 58+ / 1000DXI Synergy",
                                        "https://evobioatlas.com"
                                    )
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = Color.Black),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("btn_queue_${card.id}")
                            ) {
                                Icon(Icons.Default.AddTask, contentDescription = "Queue ${card.title}", modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Queue Stack Module", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

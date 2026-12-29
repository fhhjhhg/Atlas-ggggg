package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Biotech
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Dataset
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ai.FimDomain
import com.example.ai.FimPromptEngine
import com.example.ai.FimSyntaxFormat
import com.example.data.AtlasCockpitRepository
import com.example.data.BioRoiMetrics
import com.example.data.BioTaskItem
import com.example.data.BioTokenTransaction
import com.example.data.BioVlmInferencePrompt
import com.example.data.OzMultiplierOpportunity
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
fun AtlasGodmodeCockpitView(
    modifier: Modifier = Modifier
) {
    var activeSubTab by remember { mutableIntStateOf(0) }
    var selectedPlanMode by remember { mutableStateOf("M16_PLAN") } // M16_PLAN (v4) vs M04_MODEL (v3)

    val subTabs = listOf(
        "📊 M00–M16 Master P&L",
        "🚀 OZ 2.0 Ramp",
        "🎯 136-Matrix",
        "🧬 BioROI & Tasks",
        "👁️ BioVLM / BioVAM",
        "⚡ 558 & Battery",
        "📈 Rollup & Binder"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CyberBg)
            .testTag("atlas_godmode_cockpit_view")
    ) {
        // Master Cockpit Header Banner
        Surface(
            color = CyberSurface,
            border = BorderStroke(1.dp, CyberSurfaceBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(NeonCyan.copy(alpha = 0.18f))
                                .border(1.dp, NeonCyan.copy(alpha = 0.5f), RoundedCornerShape(6.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Speed,
                                contentDescription = "Atlas Cockpit",
                                tint = NeonCyan,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "ATLAS GODMODE",
                                    color = TextPrimary,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 0.8.sp
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = if (selectedPlanMode == "M16_PLAN") NeonEmerald.copy(alpha = 0.2f) else NeonAmber.copy(alpha = 0.2f),
                                    border = BorderStroke(1.dp, if (selectedPlanMode == "M16_PLAN") NeonEmerald else NeonAmber)
                                ) {
                                    Text(
                                        text = if (selectedPlanMode == "M16_PLAN") "v4 | M16 APR 2028 CLOSE" else "v3 | M04 APR 2027 CLOSE",
                                        color = if (selectedPlanMode == "M16_PLAN") NeonEmerald else NeonAmber,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Monospace,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(
                                text = if (selectedPlanMode == "M16_PLAN") 
                                    "16-Mo Pre-Close Runway • \$75,855 Rev • \$71,371 Net CF • 136-Opp Matrix" 
                                else 
                                    "M00–M12 Breakeven • Dual-LLC Tax • 122-Opp Matrix • \$129.3k Rev",
                                color = TextSecondary,
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }

                    // CFM Badge & Plan Switcher Pill
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = NeonViolet.copy(alpha = 0.18f),
                            border = BorderStroke(1.dp, NeonViolet.copy(alpha = 0.5f))
                        ) {
                            Text(
                                text = "CFM 41.62×",
                                color = NeonViolet,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.Monospace,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Plan Mode Toggle Ribbon
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = if (selectedPlanMode == "M16_PLAN") NeonEmerald.copy(alpha = 0.18f) else CyberSurfaceVariant,
                        border = BorderStroke(1.dp, if (selectedPlanMode == "M16_PLAN") NeonEmerald else CyberSurfaceBorder),
                        modifier = Modifier
                            .weight(1.2f)
                            .clickable { selectedPlanMode = "M16_PLAN" }
                            .testTag("toggle_plan_m16_v4")
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 6.dp)) {
                            Text(
                                text = "M16 PLAN (APR 2028 CLOSE | v4)",
                                color = if (selectedPlanMode == "M16_PLAN") NeonEmerald else TextSecondary,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = if (selectedPlanMode == "M04_MODEL") NeonAmber.copy(alpha = 0.18f) else CyberSurfaceVariant,
                        border = BorderStroke(1.dp, if (selectedPlanMode == "M04_MODEL") NeonAmber else CyberSurfaceBorder),
                        modifier = Modifier
                            .weight(1f)
                            .clickable { selectedPlanMode = "M04_MODEL" }
                            .testTag("toggle_model_m04_v3")
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 6.dp)) {
                            Text(
                                text = "M04 MODEL (v3 LEGACY)",
                                color = if (selectedPlanMode == "M04_MODEL") NeonAmber else TextSecondary,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Scrollable Sub-Tabs
                ScrollableTabRow(
                    selectedTabIndex = activeSubTab,
                    containerColor = CyberSurfaceVariant,
                    contentColor = NeonCyan,
                    edgePadding = 0.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                ) {
                    subTabs.forEachIndexed { index, title ->
                        Tab(
                            selected = activeSubTab == index,
                            onClick = { activeSubTab = index },
                            text = {
                                Text(
                                    text = title,
                                    fontSize = 11.sp,
                                    fontWeight = if (activeSubTab == index) FontWeight.Bold else FontWeight.Normal,
                                    color = if (activeSubTab == index) NeonCyan else TextSecondary
                                )
                            },
                            modifier = Modifier.testTag("cockpit_tab_$index")
                        )
                    }
                }
            }
        }

        // Active Section Content
        when (activeSubTab) {
            0 -> M00M16MasterCockpitSection(isV4Mode = selectedPlanMode == "M16_PLAN")
            1 -> OzCompoundingRampSection()
            2 -> OpportunityMatrixSection()
            3 -> BioRoiAndTasksSection()
            4 -> BioVlmMultimodalSection()
            5 -> Atlas558AndBatterySection()
            6 -> UnifiedPortfolioAndBinderSection()
        }
    }
}

// -----------------------------------------------------------------------------------------
// 1. M00–M16 Revenue, OpEx & Breakeven Master Cockpit
// -----------------------------------------------------------------------------------------
@Composable
private fun M00M16MasterCockpitSection(isV4Mode: Boolean) {
    val currencyFormat = remember { NumberFormat.getCurrencyInstance(Locale.US).apply { maximumFractionDigits = 0 } }
    val summaryV3 = AtlasCockpitRepository.executiveSummary
    val summaryV4 = AtlasCockpitRepository.executiveSummaryV4

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("m00_m16_master_cockpit_section"),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (isV4Mode) {
            // Master v4 Scorecard (M16 / April 2028 Close)
            item {
                Text(
                    text = "M16 PLAN LIVE EXECUTIVE SCOREBOARD (16-MO RUNWAY)",
                    color = NeonEmerald,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace
                )
                Text(
                    text = "Building 1 Acquisition Shifted to 15 Mos Post-Jan 2027 • Zero Debt Leverage",
                    color = TextSecondary,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CockpitMetricCard(
                        title = "M00–M15 Ext Rev",
                        value = currencyFormat.format(summaryV4.preCloseExtRev),
                        subtext = "16 mos pre-close (\$75.8k)",
                        accentColor = NeonCyan,
                        modifier = Modifier.weight(1f)
                    )
                    CockpitMetricCard(
                        title = "M00–M15 Infra OpEx",
                        value = currencyFormat.format(summaryV4.preCloseInfraOpEx),
                        subtext = "5.56% of rev • PASS 12.5% cap",
                        accentColor = NeonEmerald,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CockpitMetricCard(
                        title = "M00–M15 Pre-Tax Net CF",
                        value = currencyFormat.format(summaryV4.preClosePreTaxNetCf),
                        subtext = "+\$2,990 vs old • \$0 debt!",
                        accentColor = NeonEmerald,
                        modifier = Modifier.weight(1f)
                    )
                    CockpitMetricCard(
                        title = "After-Tax War Chest",
                        value = currencyFormat.format(summaryV4.afterTaxWarChestM01M15),
                        subtext = "117.6% covers BOM+PITIA",
                        accentColor = NeonCyan,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CockpitMetricCard(
                        title = "25-Mo Consolidated Rev",
                        value = currencyFormat.format(summaryV4.consolidated25MoExtRev),
                        subtext = "Full 2-yr runway (M00–M24)",
                        accentColor = NeonViolet,
                        modifier = Modifier.weight(1f)
                    )
                    CockpitMetricCard(
                        title = "25-Mo Pre-Tax Net CF",
                        value = currencyFormat.format(summaryV4.consolidated25MoPreTaxNetCf),
                        subtext = "\$162,209 cumulative surplus",
                        accentColor = NeonAmber,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Stage A+B Sensors BOM & 6-Mo PITIA Cushion
            item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CyberSurface,
                    border = BorderStroke(1.dp, NeonEmerald.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "WAR CHEST CAPITAL COVERAGE (ZERO DEBT)",
                                color = NeonEmerald,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.Monospace
                            )
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = NeonEmerald.copy(alpha = 0.2f),
                                border = BorderStroke(1.dp, NeonEmerald)
                            ) {
                                Text(
                                    text = "117.6% FUNDED",
                                    color = NeonEmerald,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("Stage A+B Sensors BOM", color = TextMuted, fontSize = 9.5.sp)
                                Text("\$40,393.75", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
                            }
                            Column {
                                Text("6-Mo PITIA Cushion", color = TextMuted, fontSize = 9.5.sp)
                                Text("\$4,920.00", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("Total Required", color = TextMuted, fontSize = 9.5.sp)
                                Text("\$45,313.75", color = NeonAmber, fontWeight = FontWeight.Black, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "• M01–M15 After-Tax War Chest accumulation of \$53,293.94 fully covers 100% of the \$45,313.75 hardware BOM and 6-month PITIA reserve, leaving +\$7,980.19 cash surplus buffer before closing Building 1.\n" +
                                   "• Eliminates reliance on 0% APR card stacks or debt service pre-close (\$0 leverage vs old \$52.4k debt).",
                            color = TextSecondary,
                            fontSize = 10.5.sp,
                            lineHeight = 15.sp
                        )
                    }
                }
            }

            // Strategic Shift Comparison Table (Old M04 vs New M16)
            item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CyberSurfaceVariant,
                    border = BorderStroke(1.dp, CyberSurfaceBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "STRATEGIC SHIFT: OLD M04 vs. NEW M16 (APR 2028 CLOSE)",
                            color = NeonCyan,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "+12 Months Pre-Close Runway • Flat M12 (\$7,690/mo) • Zero Mortgage Pre-Close",
                            color = TextSecondary,
                            fontSize = 9.5.sp,
                            fontFamily = FontFamily.Monospace
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        AtlasCockpitRepository.strategicShiftComparison.forEach { row ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = CyberSurface,
                                border = BorderStroke(1.dp, CyberSurfaceBorder.copy(alpha = 0.5f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp)
                            ) {
                                Column(modifier = Modifier.padding(8.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = row.metric,
                                            color = TextPrimary,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )

                                        val badgeColor = when (row.flag) {
                                            "GAIN", "HIGHER", "PASS" -> NeonEmerald
                                            "SAVED" -> NeonCyan
                                            "DEFERRED" -> NeonAmber
                                            else -> NeonViolet
                                        }

                                        Surface(
                                            shape = RoundedCornerShape(4.dp),
                                            color = badgeColor.copy(alpha = 0.18f),
                                            border = BorderStroke(1.dp, badgeColor)
                                        ) {
                                            Text(
                                                text = "${row.deltaShift} • ${row.flag}",
                                                color = badgeColor,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Black,
                                                fontFamily = FontFamily.Monospace,
                                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(4.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "Old M04: ${row.oldM04Model}",
                                            color = TextMuted,
                                            fontSize = 9.5.sp,
                                            fontFamily = FontFamily.Monospace
                                        )
                                        Text(
                                            text = "New M16: ${row.newM16Plan}",
                                            color = NeonCyan,
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            fontFamily = FontFamily.Monospace
                                        )
                                    }

                                    Text(
                                        text = row.note,
                                        color = TextSecondary,
                                        fontSize = 9.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 8 Live Statutory & Agentic Stack Alerts (Dec 28, 2026)
            item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CyberSurface,
                    border = BorderStroke(1.dp, NeonAmber.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "DEC 28, 2026 STATUTORY & AGENTIC STACK ALERTS",
                                color = NeonAmber,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.Monospace
                            )
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = NeonAmber.copy(alpha = 0.2f),
                                border = BorderStroke(1.dp, NeonAmber)
                            ) {
                                Text(
                                    text = "8 LIVE ALERTS",
                                    color = NeonAmber,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        AtlasCockpitRepository.statutoryAlerts.forEach { alert ->
                            val alertColor = when (alert.severity) {
                                "CRITICAL" -> NeonRose
                                "WARNING" -> NeonAmber
                                else -> NeonCyan
                            }

                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = CyberSurfaceVariant,
                                border = BorderStroke(1.dp, alertColor.copy(alpha = 0.4f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(8.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(4.dp),
                                        color = alertColor.copy(alpha = 0.2f),
                                        border = BorderStroke(1.dp, alertColor)
                                    ) {
                                        Text(
                                            text = "#${alert.alertNumber}",
                                            color = alertColor,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Black,
                                            fontFamily = FontFamily.Monospace,
                                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                        )
                                    }

                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Text(
                                                text = alert.title,
                                                color = TextPrimary,
                                                fontSize = 10.5.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Surface(
                                                shape = RoundedCornerShape(3.dp),
                                                color = CyberSurface,
                                                border = BorderStroke(1.dp, CyberSurfaceBorder)
                                            ) {
                                                Text(
                                                    text = alert.category,
                                                    color = TextMuted,
                                                    fontSize = 8.sp,
                                                    fontFamily = FontFamily.Monospace,
                                                    modifier = Modifier.padding(horizontal = 3.dp, vertical = 1.dp)
                                                )
                                            }
                                        }
                                        Text(
                                            text = alert.details,
                                            color = TextSecondary,
                                            fontSize = 9.sp,
                                            lineHeight = 13.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Direct Tax Shield Comparison (TY2027 vs TY2028)
            item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CyberSurface,
                    border = BorderStroke(1.dp, CyberSurfaceBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "2027 vs 2028 DIRECT TAX SHIELD EVOLUTION",
                            color = NeonViolet,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = CyberSurfaceVariant,
                                border = BorderStroke(1.dp, CyberSurfaceBorder),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text("TY2027 (Pre-Close, 0 Bldg)", color = TextMuted, fontSize = 9.sp)
                                    Text(
                                        text = currencyFormat.format(summaryV4.ty2027TaxShieldBase),
                                        color = NeonViolet,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Black,
                                        fontFamily = FontFamily.Monospace
                                    )
                                    Text("OpCo/Personal Only: §41 (\$6.35k) + §280A (\$924) + §1256 (\$1.6k) + 401(k)/HSA (\$6.6k)", color = TextSecondary, fontSize = 9.sp)
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = CyberSurfaceVariant,
                                border = BorderStroke(1.dp, NeonEmerald.copy(alpha = 0.5f)),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text("TY2028 (Bldg 1 Live, 5 Beds)", color = NeonEmerald, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = currencyFormat.format(summaryV4.ty2028TaxShieldBase),
                                        color = NeonEmerald,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Black,
                                        fontFamily = FontFamily.Monospace
                                    )
                                    Text("Activates Class 6b (\$3.5k) + §168(k) Cost Seg (\$10.08k) + REPS 750h (19.23 h/wk sprint)", color = TextSecondary, fontSize = 9.sp)
                                }
                            }
                        }
                    }
                }
            }

            // Dual-LLC Firewall
            item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CyberSurface,
                    border = BorderStroke(1.dp, CyberSurfaceBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "DUAL-LLC CORPORATE FIREWALL & NAICS STACK",
                            color = NeonCyan,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "• AssetCo LLC #1 (NAICS 531110): Title holder, clean DTI/LTV, co-living rent (\$830/bed post-M16), Class 6b tax cut, §168(k) cost seg, $0 card debt rule strictly maintained.\n" +
                                   "• OpCo LLC #2 (Atlas Ops, NAICS 541512): 10% intercompany property mgmt fee, HaaS (\$50/bed), SaaS, §41 dev QRE wages (\$75/hr), Solo 401(k) / HSA deferrals (\$75k defined contribution limit).\n" +
                                   "• Year 2 Fleet & Tech LLC #3 (NAICS 485999): Opens after personal guarantee inquiries age for e-bikes, 3D print farm, and acoustic audits.",
                            color = TextSecondary,
                            fontSize = 10.5.sp,
                            lineHeight = 15.sp
                        )
                    }
                }
            }

        } else {
            // Legacy Master v3 Scorecard (M04 / April 2027 Close)
            item {
                Text(
                    text = "M04 MODEL EXECUTIVE SCOREBOARD (v3 LEGACY)",
                    color = NeonAmber,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CockpitMetricCard(
                        title = "13-Mo Ext Rev",
                        value = currencyFormat.format(summaryV3.externalRevenue13Mo),
                        subtext = "OpCo + AssetCo (\$129.3k)",
                        accentColor = NeonCyan,
                        modifier = Modifier.weight(1f)
                    )
                    CockpitMetricCard(
                        title = "13-Mo Infra OpEx",
                        value = currencyFormat.format(summaryV3.infraOpEx13Mo),
                        subtext = "T1→T3 Tiers (\$87→\$1.3k)",
                        accentColor = NeonAmber,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CockpitMetricCard(
                        title = "13-Mo Net Cash Flow",
                        value = currencyFormat.format(summaryV3.netCashFlowPreTax13Mo),
                        subtext = "Pre-Tax Net Surplus",
                        accentColor = NeonEmerald,
                        modifier = Modifier.weight(1f)
                    )
                    CockpitMetricCard(
                        title = "2027 Direct Tax Shield",
                        value = currencyFormat.format(summaryV3.taxShieldBase),
                        subtext = "Low \$12.6k | High \$85.6k",
                        accentColor = NeonViolet,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CockpitMetricCard(
                        title = "REPS Hours (TY2027)",
                        value = "${summaryV3.repsHoursTY2027} hrs",
                        subtext = "52.2% (>50% & >=750h) PASS ✓",
                        accentColor = NeonEmerald,
                        modifier = Modifier.weight(1f)
                    )
                    CockpitMetricCard(
                        title = "Dev QRE (§41 Credit)",
                        value = "${summaryV3.devQreHoursTY2027} hrs",
                        subtext = "\$33.3k wage basis | \$6.35k credit",
                        accentColor = NeonCyan,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Dual-LLC Architecture & Self-Liquidating 0% APR Cascade
            item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CyberSurface,
                    border = BorderStroke(1.dp, CyberSurfaceBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "DUAL-LLC CORPORATE FIREWALL & \$45K 0% CASCADE",
                            color = NeonCyan,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "• AssetCo LLC #1 (NAICS 531110): Title holder, clean DTI/LTV, co-living rent (\$830/bed), Class 6b 50–60% property tax cut, §168(k) cost segregation, 0% card debt rule.\n" +
                                   "• OpCo LLC #2 (Atlas Ops, NAICS 541512): 10% intercompany property mgmt fee, HaaS (\$50/bed), Pathway concierge, SaaS, §41 dev QRE wages (\$75/hr).\n" +
                                   "• \$45,000 0% APR Cascade (Building 1, 5 Beds): \$2,715/mo inflows vs \$2,500/mo 18-mo amort = +\$215/mo net surplus (Self-liquidating before promo expires!).",
                            color = TextSecondary,
                            fontSize = 11.sp,
                            lineHeight = 16.sp
                        )
                    }
                }
            }

            // Tax Shield Mechanisms Table
            item {
                Text(
                    text = "2027 TAX-ADVANTAGED STRATEGY SIMULATIONS",
                    color = TextPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
            }

            items(AtlasCockpitRepository.taxShieldMechanisms) { taxItem ->
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = CyberSurfaceVariant,
                    border = BorderStroke(1.dp, CyberSurfaceBorder.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = taxItem.mechanism,
                                color = TextPrimary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${taxItem.entity} • ${taxItem.notes}",
                                color = TextSecondary,
                                fontSize = 9.5.sp
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = currencyFormat.format(taxItem.baseAmount),
                                color = NeonEmerald,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.Monospace
                            )
                            Text(
                                text = "Low ${currencyFormat.format(taxItem.lowAmount)} | High ${currencyFormat.format(taxItem.highAmount)}",
                                color = TextMuted,
                                fontSize = 9.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }
            }
        }
    }
}

// -----------------------------------------------------------------------------------------
// 2. OZ 2.0 Compounding Engine & 36-Mo Ramp
// -----------------------------------------------------------------------------------------
@Composable
private fun OzCompoundingRampSection() {
    val currencyFormat = remember { NumberFormat.getCurrencyInstance(Locale.US).apply { maximumFractionDigits = 0 } }
    var selectedScenarioId by remember { mutableStateOf("base_synergized") }
    val activeScenario = AtlasCockpitRepository.ozScenarios.find { it.id == selectedScenarioId }
        ?: AtlasCockpitRepository.ozScenarios[2]

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("oz_compounding_ramp_section"),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "ACTIVE SCENARIO CONTROLS (POST-OBBBA OZ 2.0)",
                color = NeonCyan,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
            Spacer(modifier = Modifier.height(6.dp))

            // Scenario Selector Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                AtlasCockpitRepository.ozScenarios.forEach { scenario ->
                    val isSelected = scenario.id == selectedScenarioId
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (isSelected) NeonCyan.copy(alpha = 0.2f) else CyberSurfaceVariant,
                        border = BorderStroke(1.dp, if (isSelected) NeonCyan else CyberSurfaceBorder),
                        modifier = Modifier.clickable { selectedScenarioId = scenario.id }
                    ) {
                        Text(
                            text = scenario.name,
                            color = if (isSelected) NeonCyan else TextSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }

        // Scenario Rollup Card
        item {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = CyberSurface,
                border = BorderStroke(1.dp, CyberSurfaceBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "SCENARIO: ${activeScenario.name}",
                                color = TextPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Black
                            )
                            Text(
                                text = "Ramp: ${activeScenario.y1RampPercent}% | Synergy: ${activeScenario.synergyMultiplier}× | Hours Saved: ${activeScenario.weeklyHoursSaved}h/wk",
                                color = TextSecondary,
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = NeonEmerald.copy(alpha = 0.15f),
                            border = BorderStroke(1.dp, NeonEmerald.copy(alpha = 0.5f))
                        ) {
                            Text(
                                text = "CFM: ${activeScenario.compoundingForceMultiplier}×",
                                color = NeonEmerald,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.Monospace,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Y1 Gross Modeled", color = TextMuted, fontSize = 9.sp)
                            Text(currencyFormat.format(activeScenario.y1Gross), color = NeonCyan, fontSize = 14.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Net After Infra (\$7,851)", color = TextMuted, fontSize = 9.sp)
                            Text(currencyFormat.format(activeScenario.netAfterInfra), color = NeonEmerald, fontSize = 14.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                        }
                    }
                }
            }
        }

        // 36-Month Logistic S-Curve Compounding Rollup Summary
        item {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = CyberSurfaceVariant,
                border = BorderStroke(1.dp, NeonViolet.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "36-MONTH COMPOUNDING MILESTONES (S-CURVE + FLYWHEEL)",
                        color = NeonViolet,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Year 1 (2027)", color = TextSecondary, fontSize = 10.sp)
                            Text("\$175,005", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
                        }
                        Column {
                            Text("Year 2 (2028)", color = TextSecondary, fontSize = 10.sp)
                            Text("\$569,065", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
                        }
                        Column {
                            Text("Year 3 (2029)", color = TextSecondary, fontSize = 10.sp)
                            Text("\$727,247", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("3-Yr Cumulative", color = NeonCyan, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Text("\$1,471,317", color = NeonCyan, fontWeight = FontWeight.Black, fontSize = 13.sp, fontFamily = FontFamily.Monospace)
                        }
                    }
                }
            }
        }

        // 14 Chicago OZ 2.0 Multipliers
        item {
            Text(
                text = "14 COMPOUNDING REVENUE MULTIPLIERS (8 DUP + 6 ADD)",
                color = TextPrimary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
            Text(
                text = "Total Steady-State: \$477,840/yr | 35.0 Wkly Hrs | Blended \$262.55/hr",
                color = TextMuted,
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace
            )
        }

        items(AtlasCockpitRepository.ozMultipliers) { oz ->
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = CyberSurface,
                border = BorderStroke(1.dp, CyberSurfaceBorder.copy(alpha = 0.8f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = if (oz.action == "ADD") NeonCyan.copy(alpha = 0.2f) else NeonViolet.copy(alpha = 0.2f),
                                border = BorderStroke(1.dp, if (oz.action == "ADD") NeonCyan else NeonViolet)
                            ) {
                                Text(
                                    text = oz.id,
                                    color = if (oz.action == "ADD") NeonCyan else NeonViolet,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Black,
                                    fontFamily = FontFamily.Monospace,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                )
                            }
                            Text(
                                text = "Rank #${oz.ozRank} (Top #${oz.rankIn122} in 122)",
                                color = NeonAmber,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }

                        Text(
                            text = "${currencyFormat.format(oz.monthlyRevenue)}/mo",
                            color = NeonEmerald,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = oz.name, color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(4.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Feas: ${oz.feasibilityScore} | Comp: ${oz.compoundingScore} | ${oz.weeklyHours}h/wk",
                            color = TextSecondary,
                            fontSize = 9.5.sp,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = "Score: ${oz.synergyScore} | Index: ${oz.forceMultiplierIndex}",
                            color = NeonViolet,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }
        }
    }
}

// -----------------------------------------------------------------------------------------
// 3. 136-Opportunity Master Matrix Explorer
// -----------------------------------------------------------------------------------------
@Composable
private fun OpportunityMatrixSection() {
    val currencyFormat = remember { NumberFormat.getCurrencyInstance(Locale.US).apply { maximumFractionDigits = 0 } }
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategoryFilter by remember { mutableStateOf("ALL") }

    val categories = listOf(
        "ALL",
        "Agentic Protocols & MCP",
        "Cloud Infra & DNS Arbitrage",
        "Compliance & Construction",
        "Edge AI & Multimodal SDKs",
        "Banks, Lenders & Financing",
        "Tax-Advantaged Simulations",
        "APIs, Tokens, SaaS & Mobile",
        "Physical-Asset Synergy",
        "BioROI & Edge Sensing"
    )

    val filteredList = remember(searchQuery, selectedCategoryFilter) {
        AtlasCockpitRepository.top136Opportunities.filter { item ->
            val matchesCategory = selectedCategoryFilter == "ALL" || item.category.contains(selectedCategoryFilter, ignoreCase = true)
            val matchesSearch = searchQuery.isBlank() || item.opportunity.contains(searchQuery, ignoreCase = true) || item.id.contains(searchQuery, ignoreCase = true)
            matchesCategory && matchesSearch
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp)
            .testTag("opportunity_matrix_section")
    ) {
        // Search & Category Filter
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search 136-Opportunity Matrix...", color = TextMuted, fontSize = 11.sp) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = NeonCyan, modifier = Modifier.size(16.dp)) },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(8.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = NeonCyan,
                unfocusedBorderColor = CyberSurfaceBorder,
                focusedContainerColor = CyberSurface,
                unfocusedContainerColor = CyberSurface,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary
            ),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Category Filter Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            categories.forEach { cat ->
                val isSelected = selectedCategoryFilter == cat
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (isSelected) NeonViolet.copy(alpha = 0.2f) else CyberSurfaceVariant,
                    border = BorderStroke(1.dp, if (isSelected) NeonViolet else CyberSurfaceBorder),
                    modifier = Modifier.clickable { selectedCategoryFilter = cat }
                ) {
                    Text(
                        text = cat,
                        color = if (isSelected) NeonViolet else TextSecondary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Matrix Header Stats
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "136-OPP PORTFOLIO: \$4,248,600/YR",
                color = TextPrimary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
            Text(
                text = "Mean Score: 72.79 | Blended: \$203.73/hr",
                color = NeonCyan,
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Opportunity List
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(filteredList) { opp ->
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = CyberSurface,
                    border = BorderStroke(1.dp, if (opp.isTop20) NeonAmber.copy(alpha = 0.5f) else CyberSurfaceBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "#${opp.liveRank}",
                                    color = NeonAmber,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Black,
                                    fontFamily = FontFamily.Monospace
                                )
                                Text(
                                    text = opp.id,
                                    color = NeonCyan,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )
                                if (opp.isTop20) {
                                    Surface(
                                        shape = RoundedCornerShape(4.dp),
                                        color = NeonEmerald.copy(alpha = 0.15f),
                                        border = BorderStroke(1.dp, NeonEmerald.copy(alpha = 0.5f))
                                    ) {
                                        Text(
                                            text = "TOP 20",
                                            color = NeonEmerald,
                                            fontSize = 8.5.sp,
                                            fontWeight = FontWeight.Black,
                                            fontFamily = FontFamily.Monospace,
                                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                        )
                                    }
                                }
                            }

                            Text(
                                text = "${currencyFormat.format(opp.estMonthlyRev)}/mo",
                                color = NeonEmerald,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.Monospace
                            )
                        }

                        Spacer(modifier = Modifier.height(3.dp))
                        Text(text = opp.opportunity, color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(4.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Feas: ${opp.feasibility} | Wkly: ${opp.weeklyHrs}h | Eff: ${currencyFormat.format(opp.effHourlyRate)}/h",
                                color = TextMuted,
                                fontSize = 9.sp,
                                fontFamily = FontFamily.Monospace
                            )
                            Text(
                                text = "Score: ${opp.synergyScore}",
                                color = NeonViolet,
                                fontSize = 10.sp,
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

// -----------------------------------------------------------------------------------------
// 4. BioROI & BioTasks Suite
// -----------------------------------------------------------------------------------------
@Composable
private fun BioRoiAndTasksSection() {
    val currencyFormat = remember { NumberFormat.getCurrencyInstance(Locale.US).apply { maximumFractionDigits = 0 } }
    var tasks by remember { mutableStateOf(AtlasCockpitRepository.sampleBioTasks) }
    val bioRoi = remember { BioRoiMetrics() }
    val tokens = remember { AtlasCockpitRepository.sampleBioTokens }

    var executedApiCallLog by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("bioroi_and_tasks_section"),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            // BioROI Metrics 4-Pack
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CockpitMetricCard(
                    title = "Biophilic Air Quality",
                    value = "${bioRoi.biophilicAirQualityScore}/100",
                    subtext = "CO2: 425 ppm | TVOC: 18",
                    accentColor = NeonEmerald,
                    modifier = Modifier.weight(1f)
                )
                CockpitMetricCard(
                    title = "Tenant Retention Boost",
                    value = "+18.0%",
                    subtext = "1.18× Lease Renewal Lift",
                    accentColor = NeonCyan,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CockpitMetricCard(
                    title = "Bioreactor Extract Yield",
                    value = "${currencyFormat.format(bioRoi.bioreactorYieldMonthlyUsd)}/mo",
                    subtext = "High-Value Algae Yield",
                    accentColor = NeonAmber,
                    modifier = Modifier.weight(1f)
                )
                CockpitMetricCard(
                    title = "Energy & HVAC Savings",
                    value = "${currencyFormat.format(bioRoi.energyHvacSavingsMonthlyUsd)}/mo",
                    subtext = "Smart Plant Transpiration",
                    accentColor = NeonViolet,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // BioAPI Gateway Simulation Console
        item {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = CyberSurface,
                border = BorderStroke(1.dp, CyberSurfaceBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "BIOAPI GATEWAY TEST CONSOLE",
                            color = NeonCyan,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = "REST & WebSocket /v1/bio",
                            color = TextMuted,
                            fontSize = 9.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Button(
                            onClick = {
                                executedApiCallLog = "POST /v1/bio/genomics/sequence -> 200 OK | Parsed 25,480 bp FASTA | Longevity motif 'ATG-GCAT' score 0.94"
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = Color.Black),
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.weight(1f).height(38.dp)
                        ) {
                            Text("Seq API", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = {
                                executedApiCallLog = "POST /v1/bio/bioreactor/telemetry -> 200 OK | OD680: 2.42 | pH: 7.2 | O2: 98.4% | Temp: 22.1°C"
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = NeonEmerald, contentColor = Color.Black),
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.weight(1f).height(38.dp)
                        ) {
                            Text("Reactor API", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = {
                                executedApiCallLog = "GET /v1/bio/token/balance?resident=res_room_1 -> 200 OK | Balance: 145 BioTokens (\$145.00 fiat credit)"
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = NeonViolet, contentColor = Color.Black),
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.weight(1f).height(38.dp)
                        ) {
                            Text("Token API", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    if (executedApiCallLog != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = CyberBg,
                            border = BorderStroke(1.dp, CyberSurfaceBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = executedApiCallLog!!,
                                color = NeonEmerald,
                                fontSize = 9.5.sp,
                                fontFamily = FontFamily.Monospace,
                                modifier = Modifier.padding(8.dp)
                            )
                        }
                    }
                }
            }
        }

        // Fill-In-The-Middle (FIM) Prompt Formatting Card
        item {
            var selectedFimDomain by remember { mutableStateOf(FimDomain.BIOTASKS) }
            var selectedFimFormat by remember { mutableStateOf(FimSyntaxFormat.STARCODER) }
            var showFimPromptPreview by remember { mutableStateOf(false) }
            val clipboard = LocalClipboardManager.current
            val haptic = LocalHapticFeedback.current

            val fimReq = remember(selectedFimDomain, selectedFimFormat) {
                when (selectedFimDomain) {
                    FimDomain.BIOTASKS -> FimPromptEngine.getBioTasksDefaultRequest(selectedFimFormat)
                    FimDomain.BIOCOMPOUNDING_GRAPHS -> FimPromptEngine.getBioCompoundingDefaultRequest(selectedFimFormat)
                    FimDomain.MINDMAPS -> FimPromptEngine.getMindmapDefaultRequest(selectedFimFormat)
                }
            }
            val fimRes = remember(fimReq) {
                FimPromptEngine.processFimRequest(fimReq)
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = CyberSurface,
                border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.5f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("card_fim_prompt_synthesizer")
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = "FIM", tint = NeonCyan, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "FILL-IN-THE-MIDDLE (FIM) PROMPTING",
                                color = NeonCyan,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.Monospace
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = NeonEmerald.copy(alpha = 0.15f),
                            border = BorderStroke(1.dp, NeonEmerald)
                        ) {
                            Text(
                                text = "AI ENGINE",
                                color = NeonEmerald,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Format model prompts to interpolate middle tasks, compounding S-curves, and mindmap node bridges.",
                        color = TextSecondary,
                        fontSize = 10.5.sp,
                        lineHeight = 14.sp
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Domain Switcher Chips
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FimDomain.values().forEach { d ->
                            val isSel = selectedFimDomain == d
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = if (isSel) NeonCyan.copy(alpha = 0.2f) else CyberBg,
                                border = BorderStroke(1.dp, if (isSel) NeonCyan else CyberSurfaceBorder),
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        selectedFimDomain = d
                                    }
                            ) {
                                Text(
                                    text = when (d) {
                                        FimDomain.BIOTASKS -> "BioTasks"
                                        FimDomain.BIOCOMPOUNDING_GRAPHS -> "Compounding"
                                        FimDomain.MINDMAPS -> "Mindmaps"
                                    },
                                    color = if (isSel) NeonCyan else TextSecondary,
                                    fontSize = 10.sp,
                                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                                    modifier = Modifier.padding(vertical = 6.dp),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Syntax & Quick Copy
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Syntax: ${selectedFimFormat.label}",
                            color = NeonAmber,
                            fontSize = 9.5.sp,
                            fontFamily = FontFamily.Monospace
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Button(
                                onClick = { showFimPromptPreview = !showFimPromptPreview },
                                colors = ButtonDefaults.buttonColors(containerColor = CyberSurfaceVariant, contentColor = TextPrimary),
                                shape = RoundedCornerShape(6.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                modifier = Modifier.height(30.dp)
                            ) {
                                Text(if (showFimPromptPreview) "Hide" else "Inspect", fontSize = 10.sp)
                            }

                            Button(
                                onClick = {
                                    clipboard.setText(AnnotatedString(fimRes.toJsonString()))
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = Color.Black),
                                shape = RoundedCornerShape(6.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                modifier = Modifier.height(30.dp).testTag("btn_copy_fim_cockpit")
                            ) {
                                Icon(Icons.Default.ContentCopy, contentDescription = "Copy JSON", modifier = Modifier.size(11.dp))
                                Spacer(modifier = Modifier.width(3.dp))
                                Text("Copy JSON", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    if (showFimPromptPreview) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = CyberBg,
                            border = BorderStroke(1.dp, CyberSurfaceBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = "SYNTHESIZED MIDDLE OUTPUT:",
                                    color = NeonEmerald,
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = fimRes.synthesizedMiddle,
                                    color = TextPrimary,
                                    fontSize = 9.5.sp,
                                    fontFamily = FontFamily.Monospace,
                                    lineHeight = 13.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        // Active BioTasks Execution Queue
        item {
            Text(
                text = "BIOTASKS AUTOMATION QUEUE",
                color = TextPrimary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
        }

        items(tasks) { task ->
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = CyberSurface,
                border = BorderStroke(1.dp, if (task.status == "COMPLETED") NeonEmerald.copy(alpha = 0.5f) else CyberSurfaceBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = NeonCyan.copy(alpha = 0.15f),
                                border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.4f))
                            ) {
                                Text(
                                    text = task.category,
                                    color = NeonCyan,
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                )
                            }
                            Text(
                                text = task.impactKpi,
                                color = NeonEmerald,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = task.title, color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text(text = task.description, color = TextSecondary, fontSize = 9.5.sp)
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Button(
                        onClick = {
                            tasks = tasks.map {
                                if (it.id == task.id) {
                                    val nextStatus = if (it.status == "COMPLETED") "PENDING" else "COMPLETED"
                                    it.copy(status = nextStatus)
                                } else it
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (task.status == "COMPLETED") NeonEmerald else CyberSurfaceVariant,
                            contentColor = if (task.status == "COMPLETED") Color.Black else TextPrimary
                        ),
                        border = BorderStroke(1.dp, if (task.status == "COMPLETED") NeonEmerald else CyberSurfaceBorder),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.height(34.dp)
                    ) {
                        Text(
                            text = if (task.status == "COMPLETED") "DONE ✓" else "RUN",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // BioToken Rewards Ledger
        item {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "BIOTOKEN WELLNESS REWARDS LEDGER",
                color = TextPrimary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
        }

        items(tokens) { tx ->
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = CyberSurfaceVariant,
                border = BorderStroke(1.dp, CyberSurfaceBorder.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "${tx.actionType} • ${tx.residentId}",
                            color = TextPrimary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "${tx.timestamp} • ${tx.verificationProof}",
                            color = TextMuted,
                            fontSize = 8.5.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    Text(
                        text = "+${tx.tokenAmount.toInt()} BIO (${currencyFormat.format(tx.fiatEquivalentUsd)})",
                        color = NeonCyan,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }
    }
}

// -----------------------------------------------------------------------------------------
// 5. BioVLM & BioVAM Multimodal Edge Playground
// -----------------------------------------------------------------------------------------
@Composable
private fun BioVlmMultimodalSection() {
    var selectedPrompt by remember { mutableStateOf(AtlasCockpitRepository.sampleBioVlmInferences[0]) }
    var liveActionDispatched by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("biovlm_multimodal_section"),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = CyberSurface,
                border = BorderStroke(1.dp, CyberSurfaceBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "BIOVLM & BIOVAM EDGE MULTIMODAL INFERENCE",
                            color = NeonCyan,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = "LiteRT / GGUF Edge Runtime",
                            color = NeonViolet,
                            fontSize = 9.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Real-time edge Vision-Language (VLM) and Vision-Action (VAM) processing of high-accuracy visual sensor streams, micro-algae growth tubes, and LiFePO4 battery power nodes.",
                        color = TextSecondary,
                        fontSize = 10.5.sp,
                        lineHeight = 15.sp
                    )
                }
            }
        }

        // Camera / Stream Selector
        item {
            Text(
                text = "ACTIVE SENSOR VISION FEED",
                color = TextPrimary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                AtlasCockpitRepository.sampleBioVlmInferences.forEach { prompt ->
                    val isSelected = prompt.id == selectedPrompt.id
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (isSelected) NeonEmerald.copy(alpha = 0.2f) else CyberSurfaceVariant,
                        border = BorderStroke(1.dp, if (isSelected) NeonEmerald else CyberSurfaceBorder),
                        modifier = Modifier.clickable {
                            selectedPrompt = prompt
                            liveActionDispatched = null
                        }
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                            Text(
                                text = prompt.visualSource,
                                color = if (isSelected) NeonEmerald else TextPrimary,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = prompt.modelTarget,
                                color = TextMuted,
                                fontSize = 8.5.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }
            }
        }

        // Simulated VLM Inference Result Card
        item {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = CyberSurface,
                border = BorderStroke(1.dp, NeonEmerald.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "VLM VISION-LANGUAGE ANALYSIS",
                            color = NeonEmerald,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = "${selectedPrompt.latencyMs}ms • ${(selectedPrompt.confidence * 100).toInt()}% CONF",
                            color = NeonCyan,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Query: \"${selectedPrompt.query}\"",
                        color = TextPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "Detected Observations:", color = TextSecondary, fontSize = 10.sp)
                    selectedPrompt.detectedAnomalies.forEach { anomaly ->
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 2.dp)) {
                            Box(modifier = Modifier.size(5.dp).clip(CircleShape).background(NeonAmber))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = anomaly, color = TextPrimary, fontSize = 10.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // BioVAM Vision-Action Recommended Action
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = CyberBg,
                        border = BorderStroke(1.dp, NeonViolet.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = "BIOVAM ACTIONABLE DIRECTIVE:",
                                color = NeonViolet,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = selectedPrompt.recommendedAction,
                                color = TextPrimary,
                                fontSize = 11.sp,
                                lineHeight = 15.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Dispatch Action Button
                    Button(
                        onClick = {
                            liveActionDispatched = "Executed BioVAM Action: '${selectedPrompt.recommendedAction}'"
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonEmerald, contentColor = Color.Black),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth().height(42.dp)
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = "Execute", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Execute BioVAM Action", fontSize = 11.sp, fontWeight = FontWeight.Black)
                    }

                    if (liveActionDispatched != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = NeonEmerald.copy(alpha = 0.15f),
                            border = BorderStroke(1.dp, NeonEmerald.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(8.dp)
                            ) {
                                Icon(Icons.Default.CheckCircle, contentDescription = "Success", tint = NeonEmerald, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(text = liveActionDispatched!!, color = NeonEmerald, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }

        // Portable Edge-Power Track: Goal Zero / LiFePO4
        item {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = CyberSurface,
                border = BorderStroke(1.dp, CyberSurfaceBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "PORTABLE EDGE-POWER TRACK (GOAL ZERO / LIFEPO4)",
                            color = NeonAmber,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = "4-Bldg Mesh",
                            color = TextMuted,
                            fontSize = 9.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "• PWR-B1-MAIN / B2-MAIN (Goal Zero 1500Wh LiFePO4): 25% SoC Shed Floor / 55% Restore, 195W Full Load (4.9h runtime), 48W Critical Load (19.9h runtime).\n" +
                                "• Solar Recharge: Winter 2.5 Peak Sun Hrs (375 Wh/day) vs Summer 5.0 Peak Sun Hrs (750 Wh/day).\n" +
                                "• TinyML Solar Predictor (PWR-SOLAR-01): 3,011-parameter MLP forecasting 15-min ahead PV voltage.",
                        color = TextSecondary,
                        fontSize = 10.5.sp,
                        lineHeight = 15.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun CockpitMetricCard(
    title: String,
    value: String,
    subtext: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = CyberSurface,
        border = BorderStroke(1.dp, CyberSurfaceBorder),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(text = title, color = TextMuted, fontSize = 9.5.sp, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = value,
                color = accentColor,
                fontSize = 14.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = subtext, color = TextSecondary, fontSize = 8.5.sp, fontFamily = FontFamily.Monospace)
        }
    }
}

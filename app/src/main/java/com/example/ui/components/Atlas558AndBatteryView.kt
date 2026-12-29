package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Atlas558AndBatteryRepository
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

@Composable
fun Atlas558AndBatterySection(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var selectedEnvelopeId by remember { mutableStateOf("OPTION_A") }
    val selectedEnvelope = remember(selectedEnvelopeId) {
        Atlas558AndBatteryRepository.opCoBudgetEnvelopes.first { it.optionId == selectedEnvelopeId }
    }

    // Scoring sandbox state
    var roiInput by remember { mutableDoubleStateOf(9.4) }
    var compInput by remember { mutableDoubleStateOf(9.3) }
    var feasInput by remember { mutableDoubleStateOf(9.0) }
    var stabInput by remember { mutableDoubleStateOf(8.8) }

    val fmX = Atlas558AndBatteryRepository.effectiveForceMultiplier(compInput, feasInput)
    val syn = Atlas558AndBatteryRepository.synergyScore(roiInput, compInput, feasInput)
    val priority = Atlas558AndBatteryRepository.priorityScore(roiInput, compInput, feasInput)
    val arena = Atlas558AndBatteryRepository.arenaScore(
        roi = roiInput,
        stability = stabInput,
        safety = 8.9,
        proof = 8.6,
        shipping = 8.5
    )
    val gateAction = Atlas558AndBatteryRepository.arenaGateAction(arena)

    // Endless Battery Reserve interactive duty-cycle state
    var winterDeratePct by remember { mutableDoubleStateOf(15.0) }
    var packSwaps by remember { mutableIntStateOf(2) }
    var walFlushPct by remember { mutableDoubleStateOf(92.0) }
    val batteryStatus = remember(winterDeratePct) {
        Atlas558AndBatteryRepository.evaluateBatteryReserve(
            whPerMile = 18.0,
            milesPerDay = 45.0,
            packCount = 2,
            packWh = 500.0,
            winterDeratePct = winterDeratePct
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("atlas_558_battery_section"),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Master Header KPIs
        item {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = CyberSurface,
                border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Layers,
                            contentDescription = "558 Assets Master Report",
                            tint = NeonCyan,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "558 HIGH-LEVERAGE ASSETS & WIN #3",
                            color = NeonCyan,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "58 Open-Core / Freemium (#1–#58) + 500 Ranked Expansion (#59–#558) across 10 lanes • Dec 2026–Jan 2027",
                        color = TextSecondary,
                        fontSize = 10.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MiniKpiTile("TOTAL", "558", NeonCyan, Modifier.weight(1f))
                        MiniKpiTile("OPCO FLOOR", "\$1,150/wk", NeonEmerald, Modifier.weight(1f))
                        MiniKpiTile("BATT CAPEX", "\$0.00", NeonAmber, Modifier.weight(1f))
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Entity Firewall: Route 100% API/R&D through OpCo (${Atlas558AndBatteryRepository.ENTITY_TAG_RD} §174A / Form 6765 Sec G vs ${Atlas558AndBatteryRepository.ENTITY_TAG_OPS} §162). AssetCo stays debt-free.",
                        color = TextMuted,
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }

        // 2. Jan 2027 OpCo Budget Envelopes (Options A / B / C)
        item {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = CyberSurface,
                border = BorderStroke(1.dp, CyberSurfaceBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "Capex Lock",
                            tint = NeonAmber,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "JAN 2027 OPCO ENVELOPES (\$0 BATTERY RESERVE)",
                            color = NeonAmber,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Atlas558AndBatteryRepository.opCoBudgetEnvelopes.forEach { env ->
                            val selected = env.optionId == selectedEnvelopeId
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (selected) NeonAmber.copy(alpha = 0.2f) else CyberSurfaceVariant,
                                border = BorderStroke(1.dp, if (selected) NeonAmber else CyberSurfaceBorder),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clickable { selectedEnvelopeId = env.optionId }
                                    .testTag("opco_envelope_${env.optionId}")
                            ) {
                                Text(
                                    text = env.label,
                                    color = if (selected) NeonAmber else TextSecondary,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "API \$${selectedEnvelope.apiCapUsd.toInt()} • Burst \$${selectedEnvelope.burstComputeUsd.toInt()} • Day-1 Ops \$${selectedEnvelope.day1OpsUsd.toInt()} • Battery \$${selectedEnvelope.batteryReserveUsd.toInt()}",
                        color = TextPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = selectedEnvelope.notes,
                        color = TextSecondary,
                        fontSize = 9.sp
                    )
                }
            }
        }

        // 3. Endless Battery Reserve Continuity Loop & Proofstack Manifest Export
        item {
            val battAccent = if (batteryStatus.isBufferSafe) NeonEmerald else NeonRose
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = CyberSurface,
                border = BorderStroke(1.dp, battAccent.copy(alpha = 0.5f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("endless_battery_reserve_card")
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.BatteryChargingFull,
                                contentDescription = "Endless Battery Reserve",
                                tint = battAccent,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "ENDLESS BATTERY RESERVE LOOP",
                                color = battAccent,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = battAccent.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, battAccent.copy(alpha = 0.5f))
                        ) {
                            Text(
                                text = "${"%.2f".format(batteryStatus.effectiveBufferRatio)}× EFF",
                                color = battAccent,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.Monospace,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "18 Wh/mi × 45 mi = ${batteryStatus.dailyConsumptionWh.toInt()} Wh/day • 2×500 Wh = ${batteryStatus.totalPackCapacityWh.toInt()} Wh (${"%.2f".format(batteryStatus.rawBufferRatio)}× raw buffer)",
                        color = TextPrimary,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { (batteryStatus.effectiveBufferRatio / 1.5).coerceIn(0.0, 1.0).toFloat() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = battAccent,
                        trackColor = CyberBg
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Chicago Winter Derating: ${winterDeratePct.toInt()}% (${batteryStatus.effectiveCapacityWh.toInt()} Wh usable)",
                        color = TextSecondary,
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace
                    )
                    Slider(
                        value = winterDeratePct.toFloat(),
                        onValueChange = { winterDeratePct = it.toDouble() },
                        valueRange = 0f..40f,
                        colors = SliderDefaults.colors(
                            thumbColor = battAccent,
                            activeTrackColor = battAccent,
                            inactiveTrackColor = CyberBg
                        ),
                        modifier = Modifier.testTag("slider_winter_derate")
                    )

                    Text(
                        text = "Daily Pack Swaps: $packSwaps • WAL Flush: ${walFlushPct.toInt()}%",
                        color = TextSecondary,
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace
                    )
                    Slider(
                        value = walFlushPct.toFloat(),
                        onValueChange = { walFlushPct = it.toDouble() },
                        valueRange = 0f..100f,
                        colors = SliderDefaults.colors(
                            thumbColor = NeonCyan,
                            activeTrackColor = NeonCyan,
                            inactiveTrackColor = CyberBg
                        ),
                        modifier = Modifier.testTag("slider_wal_flush")
                    )

                    Spacer(modifier = Modifier.height(6.dp))
                    Atlas558AndBatteryRepository.continuityTiers.forEach { (title, subtitle, detail) ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = CyberSurfaceVariant,
                            border = BorderStroke(1.dp, CyberSurfaceBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = "$title — $subtitle",
                                    color = NeonCyan,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(text = detail, color = TextSecondary, fontSize = 9.sp)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = {
                            val json = Atlas558AndBatteryRepository.buildProofstackBatteryManifestJson(
                                selectedOption = selectedEnvelope,
                                status = batteryStatus,
                                packSwapCount = packSwaps,
                                walFlushPct = walFlushPct,
                                coldDeratingNote = "Chicago winter derating ${winterDeratePct.toInt()}%; thermal-safe charge delay active."
                            )
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            clipboard.setPrimaryClip(ClipData.newPlainText("Proofstack Manifest", json))
                            Toast.makeText(context, "Copied /Proofstack/YYYY-MM-DD/manifest.json", Toast.LENGTH_SHORT).show()
                        },
                        border = BorderStroke(1.dp, battAccent.copy(alpha = 0.6f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = battAccent),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("btn_copy_proofstack_manifest")
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = "Copy Manifest", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Copy /Proofstack/YYYY-MM-DD/manifest.json", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // 4. Unified Scoring Formula Sandbox
        item {
            val gateColor = when (gateAction) {
                "SCALE" -> NeonEmerald
                "TUNE" -> NeonAmber
                else -> NeonRose
            }
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = CyberSurface,
                border = BorderStroke(1.dp, NeonViolet.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "UNIFIED SCORING SANDBOX",
                            color = NeonViolet,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = "GATE: $gateAction (${"%.2f".format(arena)})",
                            color = gateColor,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MiniKpiTile("FMx", "${"%.2f".format(fmX)}×", NeonCyan, Modifier.weight(1f))
                        MiniKpiTile("SYN", "${"%.2f".format(syn)}", NeonViolet, Modifier.weight(1f))
                        MiniKpiTile("PRIORITY", "${"%.2f".format(priority)}", gateColor, Modifier.weight(1f))
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("ROI ${"%.1f".format(roiInput)} • Comp ${"%.1f".format(compInput)} • Feas ${"%.1f".format(feasInput)} • Stab ${"%.1f".format(stabInput)}", color = TextSecondary, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                    Slider(value = roiInput.toFloat(), onValueChange = { roiInput = it.toDouble() }, valueRange = 4f..10f, colors = SliderDefaults.colors(thumbColor = NeonCyan, activeTrackColor = NeonCyan))
                    Slider(value = feasInput.toFloat(), onValueChange = { feasInput = it.toDouble() }, valueRange = 4f..10f, colors = SliderDefaults.colors(thumbColor = NeonViolet, activeTrackColor = NeonViolet))
                    Slider(value = stabInput.toFloat(), onValueChange = { stabInput = it.toDouble() }, valueRange = 4f..10f, colors = SliderDefaults.colors(thumbColor = gateColor, activeTrackColor = gateColor))
                }
            }
        }

        // 5. Ranked 10 Expansion Categories (500 Assets)
        item {
            Text(
                text = "RANKED 10 CATEGORIES (500 EXPANSION ASSETS • 50 EACH)",
                color = NeonCyan,
                fontSize = 10.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace
            )
        }
        items(Atlas558AndBatteryRepository.rankedCategories) { cat ->
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = CyberSurface,
                border = BorderStroke(1.dp, CyberSurfaceBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "#${cat.rank} ${cat.name}",
                            color = TextPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "${"%.2f".format(cat.priority)} • ${"%.2f".format(cat.avgFmX)}×",
                            color = if (cat.priority >= 9.0) NeonEmerald else NeonCyan,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "ROI ${"%.2f".format(cat.avgRoi)} • Comp ${"%.2f".format(cat.avgCompounding)} • Feas ${"%.2f".format(cat.avgFeasibility)} • ${cat.assetCount} assets",
                        color = TextSecondary,
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }

        // 6. Core 8 Open-Core Pillars (#1-#8 of 58 Catalog)
        item {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "CORE 8 OPEN-CORE & FREEMIUM PILLARS (#1–#8 OF 58)",
                color = NeonViolet,
                fontSize = 10.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace
            )
        }
        items(Atlas558AndBatteryRepository.coreOpenCorePillars) { pillar ->
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = CyberSurfaceVariant,
                border = BorderStroke(1.dp, CyberSurfaceBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "#${pillar.index} ${pillar.layer}: ${pillar.assetName}",
                            color = TextPrimary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = pillar.pricing,
                            color = NeonEmerald,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    Text(
                        text = "Free: ${pillar.freeTier} | Paid: ${pillar.paidTier}",
                        color = TextSecondary,
                        fontSize = 9.sp
                    )
                }
            }
        }

        // 7. Execution Sequence Gates 1-3
        item {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "EXECUTION SEQUENCE (GATES 1–3)",
                color = NeonEmerald,
                fontSize = 10.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace
            )
        }
        items(Atlas558AndBatteryRepository.executionGates) { gate ->
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = CyberSurface,
                border = BorderStroke(1.dp, NeonEmerald.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text(
                        text = "${gate.gateId} • ${gate.window} — ${gate.title}",
                        color = NeonEmerald,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(text = gate.summary, color = TextPrimary, fontSize = 9.sp)
                    Text(text = "Gate: ${gate.precondition}", color = TextMuted, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                }
            }
        }
    }
}

@Composable
private fun MiniKpiTile(
    label: String,
    value: String,
    accent: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = CyberSurfaceVariant,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                color = accent,
                fontSize = 13.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace
            )
            Text(
                text = label,
                color = TextMuted,
                fontSize = 8.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
        }
    }
}

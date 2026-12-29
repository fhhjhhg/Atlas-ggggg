package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Dangerous
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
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
import com.example.workflow.FrugalGptRouter
import com.example.workflow.WorkflowDispatchManager
import com.example.workflow.WorkflowEnvelope
import com.example.workflow.WorkflowErrorDetails
import com.example.workflow.WorkflowJsonValidator

@Composable
fun WorkflowDispatchDialog(
    state: DashboardUiState,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val dispatchManager = remember(context) { WorkflowDispatchManager(context) }
    val frugalPolicy = remember { FrugalGptRouter.defaultPolicy() }

    var selectedSurface by remember { mutableStateOf(dispatchManager.getSelectedSurface()) }
    var selectedMode by remember { mutableStateOf(WorkflowEnvelope.MODE_EXPORT) }
    var humanConfirmed by remember { mutableStateOf(dispatchManager.isHumanConfirmed()) }
    var retryCount by remember { mutableIntStateOf(dispatchManager.getRetryCount()) }

    var frugalTaskTag by remember { mutableStateOf(dispatchManager.getFrugalTaskTag()) }
    var frugalSpendUsd by remember { mutableStateOf(dispatchManager.getFrugalSpendUsd()) }
    var frugalConfidence by remember { mutableStateOf(dispatchManager.getFrugalConfidenceScore()) }
    var frugalEscalation by remember { mutableStateOf(dispatchManager.isFrugalEscalationTriggered()) }

    val routeDecision = remember(frugalTaskTag, frugalSpendUsd, frugalConfidence, frugalEscalation, humanConfirmed) {
        FrugalGptRouter.evaluateRoute(
            taskTag = frugalTaskTag,
            currentSpendUsd = frugalSpendUsd,
            confidenceScore = frugalConfidence,
            escalationTriggered = frugalEscalation,
            humanConfirmed = humanConfirmed,
            policy = frugalPolicy
        )
    }

    var currentEnvelope by remember(
        selectedSurface,
        selectedMode,
        humanConfirmed,
        frugalTaskTag,
        frugalSpendUsd,
        frugalConfidence,
        frugalEscalation
    ) {
        mutableStateOf(
            dispatchManager.buildStandardEnvelope(
                state = state,
                targetSurface = selectedSurface,
                intentOrMode = selectedMode,
                humanConfirmed = humanConfirmed,
                frugalTaskTag = frugalTaskTag,
                frugalSpendUsd = frugalSpendUsd,
                frugalConfidenceScore = frugalConfidence,
                frugalEscalationTriggered = frugalEscalation
            )
        )
    }

    var dispatchBannerMessage by remember { mutableStateOf<String?>(null) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .heightIn(max = 680.dp)
                .clip(RoundedCornerShape(16.dp))
                .border(1.dp, CyberSurfaceBorder, RoundedCornerShape(16.dp))
                .testTag("workflow_dispatch_dialog"),
            color = CyberSurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // Header Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(NeonCyan)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "AGENT WORKFLOW HANDOFF",
                                color = TextPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 0.8.sp
                            )
                            Text(
                                text = "Strict JSON Schemas • Error Recovery • Loop Guardrails",
                                color = TextSecondary,
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(36.dp)
                            .testTag("btn_close_workflow_dialog")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = TextMuted,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // FrugalGPT Threshold Router Panel (key_rd_exp_opco)
                val capUsd = frugalPolicy.hardCapsUsd.jan2027ApiCapUsd
                val softAlertUsd = frugalPolicy.hardCapsUsd.softAlertUsd
                val spendRatio = (frugalSpendUsd / capUsd).coerceIn(0.0, 1.0).toFloat()
                val routerAccent = when {
                    routeDecision.capHit -> NeonRose
                    routeDecision.softAlertTriggered -> NeonAmber
                    routeDecision.selectedTier == 0 -> NeonEmerald
                    routeDecision.selectedTier == 3 -> NeonViolet
                    else -> NeonCyan
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = CyberSurfaceVariant,
                    border = BorderStroke(1.dp, routerAccent.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("frugalgpt_router_panel")
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "FRUGALGPT ROUTER (${frugalPolicy.costCenter})",
                                    color = routerAccent,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Black,
                                    fontFamily = FontFamily.Monospace
                                )
                                Text(
                                    text = "Tier ${routeDecision.selectedTier} • ${routeDecision.route}",
                                    color = TextPrimary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = routerAccent.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, routerAccent.copy(alpha = 0.6f))
                            ) {
                                Text(
                                    text = if (routeDecision.capHit) "CAP HIT" else if (routeDecision.softAlertTriggered) "SOFT ALERT" else "T${routeDecision.selectedTier} ACTIVE",
                                    color = routerAccent,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Black,
                                    fontFamily = FontFamily.Monospace,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        LinearProgressIndicator(
                            progress = { spendRatio },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = routerAccent,
                            trackColor = CyberBg
                        )

                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Spend: $${"%.2f".format(frugalSpendUsd)} / $${"%.2f".format(capUsd)} (Soft $${"%.0f".format(softAlertUsd)})",
                                color = TextSecondary,
                                fontSize = 9.sp,
                                fontFamily = FontFamily.Monospace
                            )
                            Text(
                                text = "Reserve: $${"%.2f".format(frugalPolicy.hardCapsUsd.batteryReserveUsd)}",
                                color = TextMuted,
                                fontSize = 9.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            FrugalGptRouter.allTaskTags(frugalPolicy).forEach { tag ->
                                val isSelected = frugalTaskTag == tag
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = if (isSelected) routerAccent.copy(alpha = 0.22f) else CyberBg,
                                    border = BorderStroke(1.dp, if (isSelected) routerAccent else CyberSurfaceBorder),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clickable {
                                            frugalTaskTag = tag
                                            dispatchManager.setFrugalTaskTag(tag)
                                        }
                                        .testTag("frugal_task_$tag")
                                ) {
                                    Text(
                                        text = tag,
                                        color = if (isSelected) routerAccent else TextSecondary,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        fontFamily = FontFamily.Monospace,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "API Spend Guardrail ($${"%.0f".format(frugalSpendUsd)})",
                            color = TextSecondary,
                            fontSize = 9.sp,
                            fontFamily = FontFamily.Monospace
                        )
                        Slider(
                            value = frugalSpendUsd.toFloat().coerceIn(0f, 550f),
                            onValueChange = {
                                val next = it.toDouble()
                                frugalSpendUsd = next
                                dispatchManager.setFrugalSpendUsd(next)
                            },
                            valueRange = 0f..550f,
                            colors = SliderDefaults.colors(
                                thumbColor = routerAccent,
                                activeTrackColor = routerAccent,
                                inactiveTrackColor = CyberBg
                            ),
                            modifier = Modifier.testTag("slider_frugal_spend")
                        )

                        Text(
                            text = "Tier-1 Confidence Score: ${"%.2f".format(frugalConfidence)} (min 0.80)",
                            color = TextSecondary,
                            fontSize = 9.sp,
                            fontFamily = FontFamily.Monospace
                        )
                        Slider(
                            value = frugalConfidence.toFloat().coerceIn(0.5f, 1.0f),
                            onValueChange = {
                                val next = it.toDouble()
                                frugalConfidence = next
                                dispatchManager.setFrugalConfidenceScore(next)
                            },
                            valueRange = 0.5f..1.0f,
                            colors = SliderDefaults.colors(
                                thumbColor = NeonCyan,
                                activeTrackColor = NeonCyan,
                                inactiveTrackColor = CyberBg
                            ),
                            modifier = Modifier.testTag("slider_frugal_confidence")
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Tier 3 Escalation Trigger",
                                    color = TextPrimary,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Models: ${routeDecision.models.joinToString(", ")}",
                                    color = TextSecondary,
                                    fontSize = 9.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                            Switch(
                                checked = frugalEscalation,
                                onCheckedChange = {
                                    frugalEscalation = it
                                    dispatchManager.setFrugalEscalationTriggered(it)
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = NeonViolet,
                                    checkedTrackColor = NeonViolet.copy(alpha = 0.3f),
                                    uncheckedThumbColor = TextMuted,
                                    uncheckedTrackColor = CyberSurfaceBorder
                                ),
                                modifier = Modifier.testTag("switch_frugal_escalation")
                            )
                        }

                        Text(
                            text = "${routeDecision.action}: ${routeDecision.reason}",
                            color = routerAccent,
                            fontSize = 9.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Target Surface Selector
                Text(
                    text = "TARGET SURFACE",
                    color = NeonCyan,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
                Spacer(modifier = Modifier.height(6.dp))

                val surfaces = listOf(
                    WorkflowEnvelope.SURFACE_OPENCLAW to "OpenClaw",
                    WorkflowEnvelope.SURFACE_FASTAPI to "FastAPI Brain",
                    WorkflowEnvelope.SURFACE_KAI_9000 to "Kai 9000",
                    WorkflowEnvelope.SURFACE_HERMES_AGENT to "Hermes Fork",
                    WorkflowEnvelope.SURFACE_PROOFSTACK to "Proofstack"
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    surfaces.forEach { (surfaceKey, label) ->
                        val isSelected = selectedSurface == surfaceKey
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSelected) NeonCyan.copy(alpha = 0.2f) else CyberSurfaceVariant,
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) NeonCyan else CyberSurfaceBorder
                            ),
                            modifier = Modifier
                                .clickable {
                                    selectedSurface = surfaceKey
                                    dispatchManager.setSelectedSurface(surfaceKey)
                                }
                                .testTag("surface_chip_$surfaceKey")
                        ) {
                            Text(
                                text = label,
                                color = if (isSelected) NeonCyan else TextSecondary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Mode Selector
                Text(
                    text = "INTENT / MODE",
                    color = NeonViolet,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
                Spacer(modifier = Modifier.height(6.dp))

                val modes = listOf(
                    WorkflowEnvelope.MODE_PLAN,
                    WorkflowEnvelope.MODE_BUILD,
                    WorkflowEnvelope.MODE_TRIAGE,
                    WorkflowEnvelope.MODE_EXPORT
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    modes.forEach { mode ->
                        val isSelected = selectedMode == mode
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSelected) NeonViolet.copy(alpha = 0.2f) else CyberSurfaceVariant,
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) NeonViolet else CyberSurfaceBorder
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .clickable { selectedMode = mode }
                                .testTag("mode_chip_$mode")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(vertical = 8.dp)
                            ) {
                                Text(
                                    text = mode,
                                    color = if (isSelected) NeonViolet else TextSecondary,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Badges & Status Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val statusColor = when (currentEnvelope.status) {
                        WorkflowEnvelope.STATUS_OK -> NeonEmerald
                        WorkflowEnvelope.STATUS_DEGRADED -> NeonAmber
                        WorkflowEnvelope.STATUS_ERROR -> NeonRose
                        else -> NeonViolet
                    }

                    // Status Badge
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = statusColor.copy(alpha = 0.15f),
                        border = BorderStroke(1.dp, statusColor.copy(alpha = 0.5f))
                    ) {
                        Text(
                            text = "STATUS: ${currentEnvelope.status}",
                            color = statusColor,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }

                    // Retry Guardrail Badge
                    val retryColor = if (retryCount >= 3) NeonRose else if (retryCount > 0) NeonAmber else NeonCyan
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = retryColor.copy(alpha = 0.15f),
                        border = BorderStroke(1.dp, retryColor.copy(alpha = 0.5f))
                    ) {
                        Text(
                            text = "RETRIES: $retryCount/3 (${if (retryCount >= 3) "LOCKED" else "GUARDED"})",
                            color = retryColor,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                // Error Classification & Context Recovery HUD
                if (currentEnvelope.error != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    val err = currentEnvelope.error!!
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = NeonRose.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, NeonRose.copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth().testTag("workflow_error_banner")
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Dangerous, contentDescription = "Error", tint = NeonRose, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "ERROR CATEGORY: [${err.category}]",
                                    color = NeonRose,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Black,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = err.message,
                                color = TextPrimary,
                                fontSize = 11.sp
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(verticalAlignment = Alignment.Top) {
                                Text(
                                    text = "RECOVERY HINT: ",
                                    color = NeonAmber,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )
                                Text(
                                    text = err.recoveryHint,
                                    color = NeonAmber,
                                    fontSize = 10.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                    }
                }

                // Success Dispatch Notification
                if (dispatchBannerMessage != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = NeonEmerald.copy(alpha = 0.15f),
                        border = BorderStroke(1.dp, NeonEmerald.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth().testTag("workflow_success_banner")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(10.dp)
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = "Success", tint = NeonEmerald, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = dispatchBannerMessage ?: "",
                                color = NeonEmerald,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Human Confirmation Gate Switch
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = CyberSurfaceVariant,
                    border = BorderStroke(1.dp, CyberSurfaceBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Require Human Confirmation",
                                color = TextPrimary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Guards against unconfirmed dispatch or state mutation.",
                                color = TextSecondary,
                                fontSize = 9.sp
                            )
                        }
                        Switch(
                            checked = humanConfirmed,
                            onCheckedChange = {
                                humanConfirmed = it
                                dispatchManager.setHumanConfirmed(it)
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = NeonCyan,
                                checkedTrackColor = NeonCyan.copy(alpha = 0.3f),
                                uncheckedThumbColor = TextMuted,
                                uncheckedTrackColor = CyberSurfaceBorder
                            ),
                            modifier = Modifier.testTag("switch_human_confirmation")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Raw JSON Preview Box
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "STANDARDIZED JSON PAYLOAD",
                        color = TextSecondary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )

                    OutlinedButton(
                        onClick = {
                            val rawJson = currentEnvelope.toJsonString(indentSpaces = 2)
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            clipboard.setPrimaryClip(ClipData.newPlainText("Agent Workflow Payload", rawJson))
                            Toast.makeText(context, "Copied valid JSON payload to clipboard", Toast.LENGTH_SHORT).show()
                        },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonCyan),
                        border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.testTag("btn_copy_json_payload")
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = "Copy JSON", modifier = Modifier.size(13.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Copy Raw JSON", fontSize = 10.sp)
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = CyberBg,
                    border = BorderStroke(1.dp, CyberSurfaceBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                ) {
                    val rawJson = remember(currentEnvelope) { currentEnvelope.toJsonString(indentSpaces = 2) }
                    Text(
                        text = rawJson,
                        color = NeonCyan.copy(alpha = 0.9f),
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace,
                        lineHeight = 13.sp,
                        modifier = Modifier
                            .padding(10.dp)
                            .verticalScroll(rememberScrollState())
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Action Buttons: Dispatch & Reset State
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Reset State / Clear Errors Button
                    OutlinedButton(
                        onClick = {
                            dispatchManager.resetStateAndClearErrors()
                            humanConfirmed = false
                            retryCount = 0
                            frugalTaskTag = "triage"
                            frugalSpendUsd = 0.0
                            frugalConfidence = 0.88
                            frugalEscalation = false
                            dispatchBannerMessage = null
                            currentEnvelope = dispatchManager.buildStandardEnvelope(
                                state = state,
                                targetSurface = selectedSurface,
                                intentOrMode = selectedMode,
                                humanConfirmed = false,
                                frugalTaskTag = "triage",
                                frugalSpendUsd = 0.0,
                                frugalConfidenceScore = 0.88,
                                frugalEscalationTriggered = false
                            )
                            Toast.makeText(context, "Workflow state & error locks cleared.", Toast.LENGTH_SHORT).show()
                        },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonAmber),
                        border = BorderStroke(1.dp, NeonAmber.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("btn_reset_workflow_state")
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = "Reset", modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Reset / Clear", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }

                    // Dispatch Payload Button
                    Button(
                        onClick = {
                            dispatchManager.dispatchPayload(currentEnvelope) { updated ->
                                currentEnvelope = updated
                                retryCount = dispatchManager.getRetryCount()
                                if (updated.status == WorkflowEnvelope.STATUS_OK) {
                                    dispatchBannerMessage = "Successfully dispatched to $selectedSurface!"
                                } else {
                                    dispatchBannerMessage = null
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NeonCyan,
                            contentColor = Color.Black
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .weight(1.3f)
                            .height(48.dp)
                            .testTag("btn_dispatch_workflow_payload")
                    ) {
                        Icon(Icons.Default.Send, contentDescription = "Dispatch", modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Dispatch Payload", fontSize = 11.sp, fontWeight = FontWeight.Black)
                    }
                }
            }
        }
    }
}

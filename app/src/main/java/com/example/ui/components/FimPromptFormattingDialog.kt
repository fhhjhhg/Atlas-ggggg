package com.example.ui.components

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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ai.FimDomain
import com.example.ai.FimPromptEngine
import com.example.ai.FimPromptRequest
import com.example.ai.FimSyntaxFormat
import com.example.ui.theme.CyberBg
import com.example.ui.theme.CyberSurface
import com.example.ui.theme.CyberSurfaceBorder
import com.example.ui.theme.CyberSurfaceVariant
import com.example.ui.theme.NeonAmber
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonRose
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun FimPromptFormattingDialog(
    initialDomain: FimDomain = FimDomain.BIOTASKS,
    onDismiss: () -> Unit,
    onDispatchHandoff: (String, String) -> Unit = { _, _ -> }
) {
    var selectedDomain by remember { mutableStateOf(initialDomain) }
    var selectedFormat by remember { mutableStateOf(FimSyntaxFormat.STARCODER) }
    var selectedTab by remember { mutableIntStateOf(0) }
    var copyNotice by remember { mutableStateOf<String?>(null) }
    var humanConfirmed by remember { mutableStateOf(false) }

    val clipboard = LocalClipboardManager.current
    val haptic = LocalHapticFeedback.current

    val currentRequest = remember(selectedDomain, selectedFormat) {
        when (selectedDomain) {
            FimDomain.BIOTASKS -> FimPromptEngine.getBioTasksDefaultRequest(selectedFormat)
            FimDomain.BIOCOMPOUNDING_GRAPHS -> FimPromptEngine.getBioCompoundingDefaultRequest(selectedFormat)
            FimDomain.MINDMAPS -> FimPromptEngine.getMindmapDefaultRequest(selectedFormat)
        }
    }

    val fimResult = remember(currentRequest) {
        FimPromptEngine.processFimRequest(currentRequest)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.96f)
                .fillMaxHeight(0.90f)
                .clip(RoundedCornerShape(20.dp))
                .testTag("fim_prompt_dialog"),
            color = CyberBg,
            border = BorderStroke(1.dp, CyberSurfaceBorder)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .fillMaxHeight()
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(NeonCyan.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = "FIM Prompt Engine",
                                tint = NeonCyan,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "FILL-IN-THE-MIDDLE (FIM) PROMPT ENGINE",
                                color = TextPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 0.5.sp
                            )
                            Text(
                                text = "Domain synthesis for BioTasks, BioCompounding graphs & Mindmaps",
                                color = TextSecondary,
                                fontSize = 11.sp
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("close_fim_prompt_dialog_button")
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = TextMuted)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Domain Selection Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FimDomain.values().forEach { domain ->
                        val isSelected = selectedDomain == domain
                        val icon = when (domain) {
                            FimDomain.BIOTASKS -> Icons.Default.Psychology
                            FimDomain.BIOCOMPOUNDING_GRAPHS -> Icons.Default.ShowChart
                            FimDomain.MINDMAPS -> Icons.Default.Hub
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSelected) NeonCyan.copy(alpha = 0.2f) else CyberSurface,
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) NeonCyan else CyberSurfaceBorder
                            ),
                            modifier = Modifier
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    selectedDomain = domain
                                }
                                .testTag("fim_domain_${domain.name}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = domain.label,
                                    tint = if (isSelected) NeonCyan else TextSecondary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = domain.label,
                                    color = if (isSelected) NeonCyan else TextSecondary,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Syntax Format Chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "FORMAT:",
                        color = TextMuted,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                    FimSyntaxFormat.values().forEach { format ->
                        val isSelected = selectedFormat == format
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSelected) NeonEmerald.copy(alpha = 0.15f) else CyberSurface,
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) NeonEmerald else CyberSurfaceBorder
                            ),
                            modifier = Modifier
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    selectedFormat = format
                                }
                                .testTag("fim_format_${format.name}")
                        ) {
                            Text(
                                text = format.label,
                                color = if (isSelected) NeonEmerald else TextSecondary,
                                fontSize = 10.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Navigation Tabs
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = CyberSurface,
                    contentColor = NeonCyan,
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                            color = NeonCyan
                        )
                    }
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            selectedTab = 0
                        },
                        text = {
                            Text(
                                "FIM Prompt & Middle",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = if (selectedTab == 0) NeonCyan else TextSecondary
                            )
                        }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            selectedTab = 1
                        },
                        text = {
                            Text(
                                "JSON Contract",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = if (selectedTab == 1) NeonEmerald else TextSecondary
                            )
                        }
                    )
                    Tab(
                        selected = selectedTab == 2,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            selectedTab = 2
                        },
                        text = {
                            Text(
                                "Workflow Handoff",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = if (selectedTab == 2) NeonAmber else TextSecondary
                            )
                        }
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Tab Content
                Box(modifier = Modifier.weight(1f)) {
                    when (selectedTab) {
                        0 -> FimPromptAndMiddleView(
                            result = fimResult,
                            onCopyPrompt = {
                                clipboard.setText(AnnotatedString(fimResult.rawFimPrompt))
                                copyNotice = "FIM Prompt copied to clipboard!"
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            },
                            onCopyMiddle = {
                                clipboard.setText(AnnotatedString(fimResult.synthesizedMiddle))
                                copyNotice = "Synthesized Middle copied to clipboard!"
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            }
                        )
                        1 -> FimJsonContractView(
                            result = fimResult,
                            onCopyJson = {
                                clipboard.setText(AnnotatedString(fimResult.toJsonString()))
                                copyNotice = "JSON Contract copied to clipboard!"
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            }
                        )
                        2 -> FimWorkflowHandoffView(
                            result = fimResult,
                            humanConfirmed = humanConfirmed,
                            onToggleConfirm = { humanConfirmed = !humanConfirmed },
                            onDispatch = {
                                if (humanConfirmed) {
                                    onDispatchHandoff(fimResult.targetSurface, fimResult.suggestedPath)
                                    copyNotice = "Dispatched payload to ${fimResult.targetSurface}!"
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                }
                            }
                        )
                    }
                }

                // Copy Notice Toast Banner
                copyNotice?.let { notice ->
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = NeonEmerald.copy(alpha = 0.2f),
                        border = BorderStroke(1.dp, NeonEmerald),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = notice, color = NeonEmerald, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            IconButton(onClick = { copyNotice = null }, modifier = Modifier.size(24.dp)) {
                                Icon(Icons.Default.Close, contentDescription = "Dismiss", tint = NeonEmerald, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FimPromptAndMiddleView(
    result: com.example.ai.FimPromptResult,
    onCopyPrompt: () -> Unit,
    onCopyMiddle: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxHeight(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            // Metrics and Token Count
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "TOKENS: ~${result.tokenCountEstimate} • STATUS: ${result.validationStatus}",
                    color = NeonEmerald,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Button(
                        onClick = onCopyPrompt,
                        colors = ButtonDefaults.buttonColors(containerColor = CyberSurfaceVariant, contentColor = NeonCyan),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.testTag("btn_copy_fim_prompt")
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = "Copy Prompt", modifier = Modifier.size(12.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Copy Raw FIM", fontSize = 10.sp)
                    }
                    Button(
                        onClick = onCopyMiddle,
                        colors = ButtonDefaults.buttonColors(containerColor = CyberSurfaceVariant, contentColor = NeonEmerald),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.testTag("btn_copy_middle")
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = "Copy Middle", modifier = Modifier.size(12.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Copy Middle", fontSize = 10.sp)
                    }
                }
            }
        }

        item {
            // Prefix Block
            Card(
                colors = CardDefaults.cardColors(containerColor = CyberSurface),
                border = BorderStroke(1.dp, CyberSurfaceBorder),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "PREFIX (${result.format.prefixTag})",
                        color = NeonCyan,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = result.prefix,
                        color = TextPrimary,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        lineHeight = 15.sp
                    )
                }
            }
        }

        item {
            // Synthesized Middle Block
            Card(
                colors = CardDefaults.cardColors(containerColor = CyberSurface),
                border = BorderStroke(1.dp, NeonEmerald.copy(alpha = 0.6f)),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "SYNTHESIZED MIDDLE (${result.format.middleTag})",
                            color = NeonEmerald,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = "AUTO-INTERPOLATED",
                            color = NeonEmerald,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = result.synthesizedMiddle,
                        color = TextPrimary,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        lineHeight = 15.sp
                    )
                }
            }
        }

        item {
            // Suffix Block
            Card(
                colors = CardDefaults.cardColors(containerColor = CyberSurface),
                border = BorderStroke(1.dp, CyberSurfaceBorder),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "SUFFIX (${result.format.suffixTag})",
                        color = NeonAmber,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = result.suffix,
                        color = TextPrimary,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        lineHeight = 15.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun FimJsonContractView(
    result: com.example.ai.FimPromptResult,
    onCopyJson: () -> Unit
) {
    Column(modifier = Modifier.fillMaxHeight()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(NeonEmerald)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "MACHINE JSON SCHEMA v1.0.0 (STRICT CONTRACT)",
                    color = NeonEmerald,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
            }

            Button(
                onClick = onCopyJson,
                colors = ButtonDefaults.buttonColors(containerColor = NeonEmerald, contentColor = Color.Black),
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier.testTag("btn_copy_json_contract")
            ) {
                Icon(Icons.Default.ContentCopy, contentDescription = "Copy JSON", modifier = Modifier.size(12.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Copy Raw JSON", fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = CyberSurface),
            border = BorderStroke(1.dp, CyberSurfaceBorder),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            LazyColumn(modifier = Modifier.padding(12.dp)) {
                item {
                    Text(
                        text = result.toJsonString(),
                        color = TextPrimary,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        lineHeight = 15.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun FimWorkflowHandoffView(
    result: com.example.ai.FimPromptResult,
    humanConfirmed: Boolean,
    onToggleConfirm: () -> Unit,
    onDispatch: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxHeight(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CyberSurface),
                border = BorderStroke(1.dp, CyberSurfaceBorder),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "WORKFLOW TARGET DESTINATION",
                        color = NeonAmber,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Target Surface:", color = TextSecondary, fontSize = 12.sp)
                        Text(
                            result.targetSurface,
                            color = NeonCyan,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Suggested Path:", color = TextSecondary, fontSize = 12.sp)
                        Text(
                            result.suggestedPath,
                            color = TextPrimary,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Requires Confirmation:", color = TextSecondary, fontSize = 12.sp)
                        Text(
                            "${result.requiresHumanConfirmation}",
                            color = NeonRose,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        item {
            // Explicit Human Confirmation Gate
            Card(
                colors = CardDefaults.cardColors(containerColor = CyberSurface),
                border = BorderStroke(
                    1.dp,
                    if (humanConfirmed) NeonEmerald else NeonAmber
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggleConfirm() }
                    .testTag("gate_human_confirmation")
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(if (humanConfirmed) NeonEmerald else CyberSurfaceVariant)
                            .border(1.dp, if (humanConfirmed) NeonEmerald else TextMuted, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        if (humanConfirmed) {
                            Icon(Icons.Default.Check, contentDescription = "Confirmed", tint = Color.Black, modifier = Modifier.size(14.dp))
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "HUMAN-IN-THE-LOOP (HITL) CONFIRMATION",
                            color = if (humanConfirmed) NeonEmerald else NeonAmber,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "I explicitly approve state mutation and workflow dispatch to ${result.targetSurface}",
                            color = TextSecondary,
                            fontSize = 10.sp
                        )
                    }
                }
            }
        }

        item {
            Button(
                onClick = onDispatch,
                enabled = humanConfirmed,
                colors = ButtonDefaults.buttonColors(
                    containerColor = NeonEmerald,
                    disabledContainerColor = CyberSurfaceVariant,
                    contentColor = Color.Black,
                    disabledContentColor = TextMuted
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("btn_dispatch_fim_workflow")
            ) {
                Icon(Icons.Default.Send, contentDescription = "Dispatch", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Dispatch Standardized FIM Payload", fontSize = 12.sp, fontWeight = FontWeight.Black)
            }
        }
    }
}

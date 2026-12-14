package com.example.ui.components

import android.content.Intent
import android.net.Uri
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
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AgenticBundlesReaCatalog
import com.example.data.ReaTargetKind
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
fun AgenticBundlesReaSubPanel(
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
    val clipboard = LocalClipboardManager.current
    val bundles = remember { AgenticBundlesReaCatalog.getCuratedBundles() }

    var selectedBundleId by remember { mutableStateOf(bundles.first().id) }
    var selectedTargetKind by remember { mutableStateOf(ReaTargetKind.PROTOCOL_API) }
    var targetArtifact by remember { mutableStateOf("authorized-service-api / telemetry-bundle") }
    var copiedNotice by remember { mutableStateOf(false) }

    val selectedBundle = remember(selectedBundleId, bundles) {
        bundles.find { it.id == selectedBundleId } ?: bundles.first()
    }
    val reaPhases = remember(selectedTargetKind) {
        AgenticBundlesReaCatalog.getReaPhases(selectedTargetKind)
    }
    val generatedPrompt = remember(selectedBundle, selectedTargetKind, targetArtifact) {
        AgenticBundlesReaCatalog.buildBundleAndReaPrompt(selectedBundle, selectedTargetKind, targetArtifact)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("agentic_bundles_rea_panel"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Header Card: sickn33/agentic-awesome-skills bundles.md
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = CyberSurfaceVariant,
            border = BorderStroke(1.dp, NeonViolet.copy(alpha = 0.6f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("agentic_bundles_header_card")
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.Layers, contentDescription = null, tint = NeonViolet, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "AGENTIC-AWESOME-SKILLS BUNDLES & @REA",
                            color = NeonViolet,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    IconButton(
                        onClick = {
                            runCatching {
                                context.startActivity(
                                    Intent(Intent.ACTION_VIEW, Uri.parse(AgenticBundlesReaCatalog.BUNDLES_DOC_URL))
                                )
                            }
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("btn_open_bundles_doc")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                            contentDescription = "Open agentic-awesome-skills bundles.md",
                            tint = NeonCyan,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Text(
                    text = "Role-based skill bundles from sickn33/agentic-awesome-skills (2,900+ SKILL.md playbooks) prevent context bloat by activating only task-scoped skills like @reverse-engineer-anything.",
                    color = TextSecondary,
                    fontSize = 10.5.sp,
                    lineHeight = 14.sp
                )
            }
        }

        // Role Bundle Cards
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            bundles.forEach { bundle ->
                val isSelected = bundle.id == selectedBundle.id
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isSelected) NeonViolet.copy(alpha = 0.14f) else CyberSurfaceVariant,
                    border = BorderStroke(if (isSelected) 1.5.dp else 1.dp, if (isSelected) NeonViolet else CyberSurfaceBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            selectedBundleId = bundle.id
                            copiedNotice = false
                        }
                        .testTag("bundle_card_${bundle.id}")
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (isSelected) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                contentDescription = if (isSelected) "Selected ${bundle.bundleName}" else "Select ${bundle.bundleName}",
                                tint = if (isSelected) NeonEmerald else TextMuted,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${bundle.skillCount} Skills • ${bundle.contextBudgetGain}",
                                    color = NeonAmber,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )
                                Text(
                                    text = bundle.bundleName,
                                    color = TextPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Text(text = bundle.roleFocus, color = TextSecondary, fontSize = 10.5.sp, lineHeight = 14.sp)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            bundle.includedSkills.forEach { skill ->
                                BundleTagChip(skill, if (skill == "@reverse-engineer-anything") NeonEmerald else NeonCyan)
                            }
                        }
                    }
                }
            }
        }

        // @reverse-engineer-anything Interactive Workbench
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = CyberSurfaceVariant,
            border = BorderStroke(1.dp, NeonEmerald.copy(alpha = 0.55f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("rea_workbench_card")
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Build, contentDescription = null, tint = NeonEmerald, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "USE @reverse-engineer-anything WORKBENCH",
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
                    ReaTargetKind.entries.forEach { kind ->
                        val isSel = selectedTargetKind == kind
                        FilterChip(
                            selected = isSel,
                            onClick = {
                                selectedTargetKind = kind
                                copiedNotice = false
                            },
                            label = { Text(kind.label, fontSize = 9.5.sp, fontWeight = FontWeight.Bold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NeonEmerald.copy(alpha = 0.2f),
                                selectedLabelColor = NeonEmerald,
                                containerColor = CyberSurface,
                                labelColor = TextSecondary
                            ),
                            modifier = Modifier.testTag("rea_target_${kind.name.lowercase()}")
                        )
                    }
                }

                OutlinedTextField(
                    value = targetArtifact,
                    onValueChange = {
                        targetArtifact = it
                        copiedNotice = false
                    },
                    label = { Text("Authorized Target Artifact / Endpoint", fontSize = 10.5.sp) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonEmerald,
                        unfocusedBorderColor = CyberSurfaceBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedContainerColor = CyberBg,
                        unfocusedContainerColor = CyberBg
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_rea_target_artifact")
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    reaPhases.forEach { phase ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = CyberBg,
                            border = BorderStroke(0.5.dp, CyberSurfaceBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("rea_phase_${phase.step}")
                        ) {
                            Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(
                                    text = phase.phaseTitle,
                                    color = NeonCyan,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )
                                Text(text = phase.objective, color = TextSecondary, fontSize = 10.sp)
                                Text(
                                    text = "Tools: ${phase.toolchain.joinToString(" • ")} -> ${phase.deliverable}",
                                    color = NeonAmber,
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = CyberBg,
                    border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("rea_prompt_preview_card")
                ) {
                    Text(
                        text = generatedPrompt,
                        color = TextPrimary,
                        fontSize = 9.5.sp,
                        fontFamily = FontFamily.Monospace,
                        lineHeight = 13.sp,
                        modifier = Modifier.padding(10.dp)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            clipboard.setText(AnnotatedString(generatedPrompt))
                            copiedNotice = true
                        },
                        border = BorderStroke(1.dp, NeonCyan),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("btn_copy_rea_prompt")
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (copiedNotice) "Copied CLI + @REA" else "Copy Prompt",
                            color = NeonCyan,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Button(
                        onClick = {
                            onQueueTask(
                                "${selectedBundle.bundleName} • @reverse-engineer-anything",
                                "Execute ${selectedTargetKind.label} inspection on $targetArtifact using ${selectedBundle.includedSkills.joinToString(", ")}.",
                                35,
                                "Cognitive Change",
                                "Bundles & @REA",
                                listOf("agentic-awesome-skills", "bundles.md", "reverse-engineer-anything", selectedTargetKind.name.lowercase()),
                                "#00FFA3",
                                0.0,
                                selectedBundle.contextBudgetGain,
                                AgenticBundlesReaCatalog.BUNDLES_DOC_URL
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonEmerald, contentColor = Color.Black),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("btn_queue_bundle_rea_task")
                    ) {
                        Icon(Icons.Default.AddTask, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Queue Task", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun BundleTagChip(text: String, color: Color) {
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

package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.OperationalProfileCategory
import com.example.data.OperationalProfileItem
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OperationalProfilesPanel(
    state: DashboardUiState,
    onSelectCategory: (OperationalProfileCategory) -> Unit,
    onActivateProfile: (String) -> Unit,
    onPluginQueryChanged: (String) -> Unit,
    onToggleWorkflow: (String) -> Unit,
    onAddProfile: (
        name: String,
        roleSummary: String,
        category: OperationalProfileCategory,
        algoPipeline: String,
        roiForecast: String,
        url: String
    ) -> Unit,
    onToggleOasfSkillCategory: (String) -> Unit = {},
    onQueueBundleTask: (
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
    ) -> Unit = { _, _, _, _, _, _, _, _, _, _ -> },
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var viewMode by remember { mutableIntStateOf(0) } // 0: Profiles, 1: Plugins & SDKs, 2: Workflows & Calendar, 3: OASF & HCS-14, 4: Bundles & @REA
    var isAddProfileOpen by remember { mutableStateOf(false) }

    val activeProfile = remember(state.operationalProfiles, state.activeOperationalProfileId) {
        state.operationalProfiles.find { it.id == state.activeOperationalProfileId }
            ?: state.operationalProfiles.firstOrNull()
    }

    val filteredProfiles = remember(state.operationalProfiles, state.selectedOperationalProfileCategory) {
        if (state.selectedOperationalProfileCategory == OperationalProfileCategory.ALL) {
            state.operationalProfiles
        } else {
            state.operationalProfiles.filter { it.category == state.selectedOperationalProfileCategory }
        }
    }

    val filteredPlugins = remember(state.operationalPlugins, state.operationalPluginSearchQuery) {
        val q = state.operationalPluginSearchQuery.trim()
        if (q.isBlank()) {
            state.operationalPlugins
        } else {
            state.operationalPlugins.filter { plugin ->
                plugin.name.contains(q, ignoreCase = true) ||
                    plugin.ecosystem.contains(q, ignoreCase = true) ||
                    plugin.category.contains(q, ignoreCase = true) ||
                    plugin.tags.any { it.contains(q, ignoreCase = true) }
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("operational_profiles_panel"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Active Profile Banner
        if (activeProfile != null) {
            val activeColor = remember(activeProfile.colorHex) {
                runCatching { Color(android.graphics.Color.parseColor(activeProfile.colorHex)) }.getOrDefault(NeonCyan)
            }
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = CyberSurfaceVariant,
                border = BorderStroke(1.5.dp, activeColor.copy(alpha = 0.65f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.Hub, contentDescription = null, tint = activeColor, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "ACTIVE PROFILE • ${activeProfile.heartbeatSoulState} (${activeProfile.bpmCadence} BPM)",
                                color = activeColor,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                        OutlinedButton(
                            onClick = { isAddProfileOpen = true },
                            border = BorderStroke(1.dp, NeonEmerald.copy(alpha = 0.7f)),
                            modifier = Modifier.testTag("btn_add_operational_profile")
                        ) {
                            Icon(Icons.Default.AddCircleOutline, contentDescription = null, tint = NeonEmerald, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Add Profile", color = NeonEmerald, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Text(
                        text = activeProfile.name,
                        color = TextPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Score: ${activeProfile.softwareScore}/100 • Feasibility: ${activeProfile.feasibilityPercent.toInt()}% • ${activeProfile.forceMultiplierX}x Multiplier • ${activeProfile.deltasLabel}",
                        color = NeonAmber,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }

        // Section Mode Switcher (Profiles / Plugins & SDKs / Workflows & Calendar)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(
                Triple(0, "Profiles (${state.operationalProfiles.size})", Icons.Default.Hub),
                Triple(1, "Plugins & SDKs (${state.operationalPlugins.size})", Icons.Default.Extension),
                Triple(2, "Workflows & Calendar", Icons.Default.CalendarMonth),
                Triple(3, "OASF & HCS-14 (${state.oasfSkillCategories.size})", Icons.Default.Verified),
                Triple(4, "Bundles & @REA", Icons.Default.Hub)
            ).forEach { (idx, label, icon) ->
                val selected = viewMode == idx
                FilterChip(
                    selected = selected,
                    onClick = { viewMode = idx },
                    leadingIcon = {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = if (selected) NeonCyan else TextMuted,
                            modifier = Modifier.size(14.dp)
                        )
                    },
                    label = { Text(label, fontSize = 10.5.sp, fontWeight = FontWeight.Bold) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = NeonCyan.copy(alpha = 0.2f),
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
                    modifier = Modifier.testTag("profile_mode_tab_$idx")
                )
            }
        }

        when (viewMode) {
            // VIEW 0: Operational Profiles
            0 -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    OperationalProfileCategory.entries.forEach { cat ->
                        val selected = state.selectedOperationalProfileCategory == cat
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectCategory(cat) },
                            label = { Text(cat.label, fontSize = 9.5.sp, fontWeight = FontWeight.Bold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NeonViolet.copy(alpha = 0.2f),
                                selectedLabelColor = NeonViolet,
                                containerColor = CyberSurface,
                                labelColor = TextSecondary
                            ),
                            modifier = Modifier.testTag("profile_cat_${cat.name.lowercase()}")
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    filteredProfiles.forEach { profile ->
                        OperationalProfileCard(
                            profile = profile,
                            isActive = profile.id == state.activeOperationalProfileId,
                            onActivate = { onActivateProfile(profile.id) },
                            onOpenUrl = { url ->
                                runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
                            }
                        )
                    }
                }
            }

            // VIEW 1: Plugins, MCPs, RAG/Embeddings, F-Droid APKs, SDKs
            1 -> {
                OutlinedTextField(
                    value = state.operationalPluginSearchQuery,
                    onValueChange = onPluginQueryChanged,
                    placeholder = { Text("Filter plugins, HOL, MCP, RAG, Kai, Diffusers, Binder...", fontSize = 11.sp) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(16.dp)) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonCyan,
                        unfocusedBorderColor = CyberSurfaceBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedContainerColor = CyberBg,
                        unfocusedContainerColor = CyberBg
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_plugin_search")
                )

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    filteredPlugins.forEach { plugin ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = CyberSurfaceVariant,
                            border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("plugin_card_${plugin.id}")
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${plugin.ecosystem} • Trust ${plugin.trustScore}%",
                                            color = NeonEmerald,
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = FontFamily.Monospace
                                        )
                                        Text(
                                            text = plugin.name,
                                            color = TextPrimary,
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(plugin.url))) }
                                        },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                            contentDescription = "Open ${plugin.name}",
                                            tint = NeonCyan,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = plugin.description,
                                    color = TextSecondary,
                                    fontSize = 11.sp,
                                    lineHeight = 15.sp
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    SmallProfileChip(plugin.deltaGain, NeonAmber)
                                    SmallProfileChip(plugin.category, NeonViolet)
                                    plugin.tags.take(4).forEach { SmallProfileChip("#$it", TextSecondary) }
                                }
                            }
                        }
                    }
                }
            }

            // VIEW 2: Workflows, Templates, Hackathons & Calendar Forecasts
            2 -> {
                Text(
                    text = "WORKFLOWS, TEMPLATES & ZERO-TO-HERO TRACKS",
                    color = NeonEmerald,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    state.operationalWorkflows.forEach { wf ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = CyberSurfaceVariant,
                            border = BorderStroke(
                                1.dp,
                                if (wf.isCompleted) NeonEmerald.copy(alpha = 0.65f) else CyberSurfaceBorder
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onToggleWorkflow(wf.id) }
                                .testTag("workflow_card_${wf.id}")
                        ) {
                            Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.Top) {
                                Icon(
                                    imageVector = if (wf.isCompleted) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                    contentDescription = if (wf.isCompleted) "Workflow completed" else "Toggle workflow",
                                    tint = if (wf.isCompleted) NeonEmerald else NeonCyan,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text(
                                        text = "${wf.workflowType} • ${wf.cadenceLabel} • ${wf.bpmTarget} BPM",
                                        color = NeonCyan,
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Monospace
                                    )
                                    Text(
                                        text = wf.title,
                                        color = if (wf.isCompleted) TextMuted else TextPrimary,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        textDecoration = if (wf.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                                    )
                                    Text(
                                        text = "${wf.algoAndDelta} • Forecast: ${wf.roiForecast}",
                                        color = TextSecondary,
                                        fontSize = 10.5.sp
                                    )
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        SmallProfileChip("${wf.feasibilityPercent.toInt()}% Feasible", NeonEmerald)
                                        wf.stackRefs.take(4).forEach { SmallProfileChip(it, TextSecondary) }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "OPERATIONAL CALENDAR & ROI FORECASTS",
                    color = NeonAmber,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    state.operationalCalendar.forEach { cal ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = CyberBg,
                            border = BorderStroke(1.dp, NeonAmber.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${cal.dateLabel} • [${cal.moduleTag}]",
                                        color = NeonAmber,
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Monospace
                                    )
                                    Text(
                                        text = cal.title,
                                        color = TextPrimary,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                Text(
                                    text = cal.forecastImpact,
                                    color = NeonEmerald,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                    }
                }
            }

            // VIEW 3: OASF Skill Categories, HOL Standards (HCS-10/11/14) & SF Compound Engineering
            3 -> {
                OasfStandardsSubPanel(
                    state = state,
                    onToggleOasfSkillCategory = onToggleOasfSkillCategory
                )
            }

            // VIEW 4: sickn33/agentic-awesome-skills Role Bundles & @reverse-engineer-anything
            else -> {
                AgenticBundlesReaSubPanel(
                    onQueueTask = onQueueBundleTask
                )
            }
        }
    }

    if (isAddProfileOpen) {
        AddOperationalProfileDialog(
            onAdd = { name, summary, cat, algo, roi, url ->
                onAddProfile(name, summary, cat, algo, roi, url)
                isAddProfileOpen = false
            },
            onDismiss = { isAddProfileOpen = false }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OperationalProfileCard(
    profile: OperationalProfileItem,
    isActive: Boolean,
    onActivate: () -> Unit,
    onOpenUrl: (String) -> Unit
) {
    val cardColor = remember(profile.colorHex) {
        runCatching { Color(android.graphics.Color.parseColor(profile.colorHex)) }.getOrDefault(NeonCyan)
    }

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = CyberSurfaceVariant,
        border = BorderStroke(if (isActive) 1.5.dp else 1.dp, if (isActive) cardColor else cardColor.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onActivate() }
            .testTag("operational_profile_card_${profile.id}")
    ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(5.dp))
                            .background(cardColor.copy(alpha = 0.2f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = if (isActive) "ACTIVE #${profile.rank}" else "#${profile.rank}",
                            color = cardColor,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${profile.sku} • Score ${profile.softwareScore}/100 • ${profile.bpmCadence} BPM",
                            color = cardColor,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = profile.name,
                            color = TextPrimary,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                IconButton(
                    onClick = { onOpenUrl(profile.url) },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                        contentDescription = "Open ${profile.name} link",
                        tint = NeonCyan,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }

            Text(
                text = profile.roleSummary,
                color = TextPrimary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = profile.architectureNotes,
                color = TextSecondary,
                fontSize = 10.5.sp,
                lineHeight = 14.sp
            )

            LinearProgressIndicator(
                progress = { (profile.feasibilityPercent / 100.0).toFloat().coerceIn(0f, 1f) },
                color = cardColor,
                trackColor = CyberBg,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
            )

            Text(
                text = "Algo: ${profile.algoPipeline}",
                color = NeonViolet,
                fontSize = 9.5.sp,
                fontFamily = FontFamily.Monospace
            )
            Text(
                text = "ROI Forecast: ${profile.roiForecastLabel} • Delta: ${profile.deltasLabel}",
                color = NeonAmber,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                profile.mcpAndRagStack.take(4).forEach { SmallProfileChip(it, cardColor) }
                profile.skillsAndTemplates.take(2).forEach { SmallProfileChip(it, NeonEmerald) }
            }
        }
    }
}

@Composable
private fun SmallProfileChip(text: String, color: Color) {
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

@Composable
private fun AddOperationalProfileDialog(
    onAdd: (
        name: String,
        roleSummary: String,
        category: OperationalProfileCategory,
        algoPipeline: String,
        roiForecast: String,
        url: String
    ) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var summary by remember { mutableStateOf("") }
    var algo by remember { mutableStateOf("MCP -> Agentic RAG -> OTel Eval -> Verified Action") }
    var roi by remember { mutableStateOf("8.5x Compounding Lift") }
    var url by remember { mutableStateOf("https://hol.org/plugins") }
    var selectedCategory by remember { mutableStateOf(OperationalProfileCategory.PLUGIN_ECOSYSTEM) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CyberSurface,
        title = {
            Text(
                text = "Add Operational Profile",
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Profile Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("input_op_profile_name")
                )
                OutlinedTextField(
                    value = summary,
                    onValueChange = { summary = it },
                    label = { Text("Role & Architecture Summary") },
                    modifier = Modifier.fillMaxWidth().testTag("input_op_profile_summary")
                )
                OutlinedTextField(
                    value = algo,
                    onValueChange = { algo = it },
                    label = { Text("Algo / Pipeline") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = roi,
                    onValueChange = { roi = it },
                    label = { Text("ROI Forecast") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = url,
                    onValueChange = { url = it },
                    label = { Text("Source URL") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Category", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    OperationalProfileCategory.entries.filter { it != OperationalProfileCategory.ALL }.forEach { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat.label, fontSize = 10.sp) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onAdd(name, summary, selectedCategory, algo, roi, url) },
                enabled = name.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = NeonEmerald, contentColor = Color.Black),
                modifier = Modifier.testTag("confirm_add_operational_profile")
            ) {
                Text("Create Profile", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextMuted)
            }
        }
    )
}

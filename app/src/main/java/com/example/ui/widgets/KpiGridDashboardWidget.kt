package com.example.ui.widgets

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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.KpiDomainCategory
import com.example.ui.DashboardUiState
import com.example.ui.components.KpiSummaryCard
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
fun KpiGridDashboardWidget(
    state: DashboardUiState,
    onSelectCategory: (KpiDomainCategory) -> Unit,
    onMoveKpi: (String, Int) -> Unit,
    onSwapKpis: (String, String) -> Unit,
    onOpenAddKpi: () -> Unit,
    isFullScreen: Boolean = false,
    modifier: Modifier = Modifier
) {
    var swapSourceId by remember { mutableStateOf<String?>(null) }

    val filteredKpis = remember(state.kpiCards, state.selectedKpiCategory) {
        if (state.selectedKpiCategory == KpiDomainCategory.ALL) {
            state.kpiCards
        } else {
            state.kpiCards.filter { it.category == state.selectedKpiCategory }
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("kpi_grid_dashboard_widget")
    ) {
        // Header Action Bar: Category Filter + Tap-to-Swap hint + Add KPI button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.SwapHoriz,
                    contentDescription = "Arrange grid cards",
                    tint = if (swapSourceId != null) NeonAmber else NeonCyan,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (swapSourceId != null) {
                        "Tap another KPI card to swap positions"
                    } else {
                        "Tap card to swap • Use arrows to arrange (${filteredKpis.size} KPIs)"
                    },
                    color = if (swapSourceId != null) NeonAmber else TextSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = NeonEmerald.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, NeonEmerald.copy(alpha = 0.5f)),
                modifier = Modifier
                    .clickable(onClick = onOpenAddKpi)
                    .testTag("btn_add_kpi_card")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add KPI Card",
                        tint = NeonEmerald,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Add KPI",
                        color = NeonEmerald,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Category Filter Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            KpiDomainCategory.values().forEach { cat ->
                val isSelected = state.selectedKpiCategory == cat
                FilterChip(
                    selected = isSelected,
                    onClick = { onSelectCategory(cat) },
                    label = {
                        Text(
                            text = cat.label,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = NeonCyan.copy(alpha = 0.2f),
                        selectedLabelColor = NeonCyan,
                        containerColor = CyberSurfaceVariant,
                        labelColor = TextSecondary
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = isSelected,
                        borderColor = CyberSurfaceBorder,
                        selectedBorderColor = NeonCyan
                    ),
                    modifier = Modifier.testTag("kpi_filter_${cat.name}")
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Adaptive LazyVerticalGrid for KPI Summary Cards
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 156.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(if (isFullScreen) 580.dp else 430.dp)
                .testTag("kpi_lazy_vertical_grid"),
            contentPadding = PaddingValues(2.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            itemsIndexed(
                items = filteredKpis,
                key = { _, item -> item.id }
            ) { index, kpi ->
                KpiSummaryCard(
                    kpi = kpi,
                    canMoveLeft = index > 0,
                    canMoveRight = index < filteredKpis.size - 1,
                    isBiometricMasked = state.isLockedByBiometrics && state.biometricSecurity.maskSensitiveFinancialsWhenLocked,
                    isSwapSource = swapSourceId == kpi.id,
                    onMoveLeft = { onMoveKpi(kpi.id, -1) },
                    onMoveRight = { onMoveKpi(kpi.id, 1) },
                    onSelectForSwap = {
                        val currentSource = swapSourceId
                        if (currentSource == null) {
                            swapSourceId = kpi.id
                        } else if (currentSource == kpi.id) {
                            swapSourceId = null
                        } else {
                            onSwapKpis(currentSource, kpi.id)
                            swapSourceId = null
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun AddKpiCardDialog(
    onAddKpi: (
        title: String,
        value: Double,
        unit: String,
        trendPercentage: Double,
        category: KpiDomainCategory,
        tags: List<String>,
        colorHex: String,
        costUsd: Double,
        roiMultiplier: String,
        url: String
    ) -> Unit,
    onDismiss: () -> Unit
) {
    var title by remember { mutableStateOf("") }
    var valueText by remember { mutableStateOf("") }
    var unit by remember { mutableStateOf("%") }
    var trendText by remember { mutableStateOf("14.5") }
    var tagsText by remember { mutableStateOf("kpi, synergy, telemetry") }
    var costText by remember { mutableStateOf("0.00") }
    var roiLabel by remember { mutableStateOf("2.5x ROI") }
    var urlText by remember { mutableStateOf("https://dashmetric.yourcompany.com") }
    var selectedCategory by remember { mutableStateOf(KpiDomainCategory.EXECUTIVE) }
    var selectedColorHex by remember { mutableStateOf("#00F0FF") }

    val colorOptions = listOf("#00F0FF", "#00FFA3", "#BD00FF", "#FFB800", "#FF3B6B")

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CyberSurface,
        title = {
            Text(
                text = "Create KPI Summary Card",
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp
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
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Metric Title / Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("input_kpi_title")
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = valueText,
                        onValueChange = { valueText = it },
                        label = { Text("Current Value") },
                        singleLine = true,
                        modifier = Modifier.weight(1f).testTag("input_kpi_value")
                    )
                    OutlinedTextField(
                        value = unit,
                        onValueChange = { unit = it },
                        label = { Text("Unit") },
                        singleLine = true,
                        modifier = Modifier.weight(0.7f).testTag("input_kpi_unit")
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = trendText,
                        onValueChange = { trendText = it },
                        label = { Text("Trend % (+/-)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f).testTag("input_kpi_trend")
                    )
                    OutlinedTextField(
                        value = costText,
                        onValueChange = { costText = it },
                        label = { Text("Cost ($)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f).testTag("input_kpi_cost")
                    )
                }
                OutlinedTextField(
                    value = tagsText,
                    onValueChange = { tagsText = it },
                    label = { Text("Tags (comma separated)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("input_kpi_tags")
                )
                OutlinedTextField(
                    value = roiLabel,
                    onValueChange = { roiLabel = it },
                    label = { Text("ROI Impact Label") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = urlText,
                    onValueChange = { urlText = it },
                    label = { Text("Reference URL") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("input_kpi_url")
                )

                Text("Category", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    KpiDomainCategory.values().filter { it != KpiDomainCategory.ALL }.forEach { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat.label, fontSize = 10.sp) }
                        )
                    }
                }

                Text("Accent Color", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    colorOptions.forEach { hex ->
                        val c = Color(android.graphics.Color.parseColor(hex))
                        val isSel = selectedColorHex == hex
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(c)
                                .clickable { selectedColorHex = hex }
                                .padding(2.dp)
                        ) {
                            if (isSel) {
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .align(Alignment.Center)
                                        .clip(CircleShape)
                                        .background(Color.Black)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val parsedVal = valueText.toDoubleOrNull() ?: 0.0
                    val parsedTrend = trendText.toDoubleOrNull() ?: 0.0
                    val parsedCost = costText.toDoubleOrNull() ?: 0.0
                    val parsedTags = tagsText.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                    onAddKpi(
                        title,
                        parsedVal,
                        unit,
                        parsedTrend,
                        selectedCategory,
                        parsedTags,
                        selectedColorHex,
                        parsedCost,
                        roiLabel,
                        urlText
                    )
                },
                enabled = title.isNotBlank() && valueText.toDoubleOrNull() != null,
                colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = Color.Black),
                modifier = Modifier.testTag("confirm_add_kpi_button")
            ) {
                Text("Add KPI Card", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextMuted)
            }
        }
    )
}

package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.TelemetryHealthRating
import com.example.data.TelemetryPersonaOption
import com.example.data.TelemetryStreamHealthAssessment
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
fun TelemetryHealthAssessmentCard(
    assessment: TelemetryStreamHealthAssessment?,
    isAnalyzing: Boolean,
    errorMessage: String?,
    selectedPersona: TelemetryPersonaOption,
    isAutoAssessmentEnabled: Boolean,
    isExpanded: Boolean,
    onRunAssessment: () -> Unit,
    onSelectPersona: (TelemetryPersonaOption) -> Unit,
    onToggleAutoAssessment: () -> Unit,
    onToggleExpanded: () -> Unit,
    onDismissError: () -> Unit,
    modifier: Modifier = Modifier
) {
    val rating = assessment?.healthRating ?: TelemetryHealthRating.OPTIMAL
    val ratingColor = when (rating) {
        TelemetryHealthRating.OPTIMAL -> NeonEmerald
        TelemetryHealthRating.DEGRADED -> NeonAmber
        TelemetryHealthRating.CRITICAL -> NeonRose
    }

    val infiniteTransition = rememberInfiniteTransition(label = "pulse_assessment")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )

    Card(
        colors = CardDefaults.cardColors(containerColor = CyberSurface),
        border = BorderStroke(1.dp, ratingColor.copy(alpha = 0.45f)),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("telemetry_health_assessment_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            // Top Header: AI Badge, Health Status Pill, and Action Controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(if (isAnalyzing) NeonCyan.copy(alpha = pulseAlpha) else ratingColor)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = "Firebase Gemini AI",
                                tint = NeonCyan,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "GEMINI TELEMETRY ASSESSMENT",
                                color = TextPrimary,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 0.6.sp
                            )
                        }
                        Text(
                            text = if (isAnalyzing) "Evaluating multi-device telemetry with Gemini..." else "Automated Stream Health • ${assessment?.persona?.shortLabel ?: "Executive SRE"}",
                            color = if (isAnalyzing) NeonCyan else TextSecondary,
                            fontSize = 9.5.sp
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    // Health score pill
                    Surface(
                        modifier = Modifier.testTag("telemetry_health_score_badge"),
                        shape = RoundedCornerShape(6.dp),
                        color = ratingColor.copy(alpha = 0.15f),
                        border = BorderStroke(1.dp, ratingColor.copy(alpha = 0.6f))
                    ) {
                        Text(
                            text = "${assessment?.healthScore ?: 95}/100",
                            color = ratingColor,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }

                    // Run assessment button
                    IconButton(
                        onClick = onRunAssessment,
                        enabled = !isAnalyzing,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("btn_run_telemetry_assessment")
                    ) {
                        if (isAnalyzing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                color = NeonCyan,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Re-analyze Telemetry Stream",
                                tint = NeonCyan,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    // Expand / Collapse Chevron
                    IconButton(
                        onClick = onToggleExpanded,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("btn_toggle_expand_assessment")
                    ) {
                        Icon(
                            imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = if (isExpanded) "Collapse Assessment" else "Expand Assessment",
                            tint = TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            if (isAnalyzing) {
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.dp),
                    color = NeonCyan,
                    trackColor = CyberSurfaceBorder
                )
            }

            // Error banner if any
            if (errorMessage != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = NeonRose.copy(alpha = 0.15f),
                    border = BorderStroke(1.dp, NeonRose.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onDismissError)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = errorMessage,
                            color = NeonRose,
                            fontSize = 10.sp,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "Dismiss",
                            color = TextSecondary,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Persona Filter Chips Strip
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TelemetryPersonaOption.entries.forEach { personaOption ->
                    val selected = personaOption == selectedPersona
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectPersona(personaOption) },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("chip_persona_${personaOption.id}"),
                        label = {
                            Text(
                                text = personaOption.shortLabel,
                                fontSize = 10.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NeonViolet.copy(alpha = 0.22f),
                            selectedLabelColor = NeonCyan
                        )
                    )
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isAutoAssessmentEnabled) NeonEmerald.copy(alpha = 0.14f) else CyberSurfaceVariant,
                    border = BorderStroke(
                        1.dp,
                        if (isAutoAssessmentEnabled) NeonEmerald.copy(alpha = 0.45f) else CyberSurfaceBorder
                    ),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable(onClick = onToggleAutoAssessment)
                        .testTag("btn_toggle_auto_assessment")
                ) {
                    Text(
                        text = if (isAutoAssessmentEnabled) "Auto-Assess: ON" else "Auto-Assess: OFF",
                        color = if (isAutoAssessmentEnabled) NeonEmerald else TextMuted,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                    )
                }
            }

            // Main Content Body (Visible or Expanded)
            if (assessment != null) {
                Spacer(modifier = Modifier.height(10.dp))

                // Headline summary
                Text(
                    text = assessment.headlineSummary,
                    color = TextPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 16.sp
                )

                AnimatedVisibility(visible = isExpanded) {
                    Column {
                        Spacer(modifier = Modifier.height(8.dp))

                        // Detailed Narrative
                        Text(
                            text = assessment.detailedNarrative,
                            color = TextSecondary,
                            fontSize = 11.sp,
                            lineHeight = 15.sp
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // Micro-Metric Status Cards
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            MetricAssessmentPill(
                                label = "THROUGHPUT",
                                statusText = assessment.throughputAssessment,
                                accentColor = NeonCyan,
                                modifier = Modifier.weight(1f)
                            )
                            MetricAssessmentPill(
                                label = "LATENCY",
                                statusText = assessment.latencyAssessment,
                                accentColor = NeonEmerald,
                                modifier = Modifier.weight(1f)
                            )
                            MetricAssessmentPill(
                                label = "SIGNAL",
                                statusText = assessment.signalIntegrityAssessment,
                                accentColor = NeonViolet,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Key Findings & Anomalies
                        if (assessment.detectedAnomalies.isNotEmpty()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (rating == TelemetryHealthRating.OPTIMAL) Icons.Default.CheckCircle else Icons.Default.Warning,
                                    contentDescription = "Anomalies",
                                    tint = ratingColor,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "ANOMALY & SIGNAL INTEGRITY SCAN",
                                    color = ratingColor,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            assessment.detectedAnomalies.forEach { anomaly ->
                                Text(
                                    text = "• $anomaly",
                                    color = TextPrimary,
                                    fontSize = 10.5.sp,
                                    lineHeight = 14.sp
                                )
                            }
                        }

                        if (assessment.recommendedActions.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "RECOMMENDED INTERVENTIONS",
                                color = NeonCyan,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            assessment.recommendedActions.forEach { action ->
                                Text(
                                    text = "→ $action",
                                    color = TextSecondary,
                                    fontSize = 10.5.sp,
                                    lineHeight = 14.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Compounding ROI & Metadata footer
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = CyberBg,
                            border = BorderStroke(1.dp, CyberSurfaceBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 9.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = assessment.compoundingScoreImpact,
                                    color = NeonEmerald,
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )
                                Text(
                                    text = "${assessment.analyzedEventCount} events • ${assessment.formattedTime}",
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
}

@Composable
private fun MetricAssessmentPill(
    label: String,
    statusText: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = CyberBg,
        border = BorderStroke(1.dp, CyberSurfaceBorder),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(7.dp)) {
            Text(
                text = label,
                color = accentColor,
                fontSize = 8.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = statusText,
                color = TextPrimary,
                fontSize = 9.5.sp,
                lineHeight = 12.sp,
                maxLines = 3
            )
        }
    }
}

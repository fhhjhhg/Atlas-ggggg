package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.DragIndicator
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CyberSurface
import com.example.ui.theme.CyberSurfaceVariant
import com.example.ui.theme.NeonAmber
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CoachMarkTourOverlay(
    isVisible: Boolean,
    currentStep: Int,
    widgetDragBounds: Rect?,
    folderButtonBounds: Rect?,
    voiceButtonBounds: Rect?,
    simulationMessage: String?,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onSkip: () -> Unit,
    onFinish: () -> Unit,
    onTryWidgetSwap: () -> Unit,
    onTryOpenCreateFolder: () -> Unit,
    onExecuteVoiceCommand: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = isVisible,
        enter = fadeIn(tween(260)) + scaleIn(initialScale = 0.96f, animationSpec = spring(stiffness = Spring.StiffnessMediumLow)),
        exit = fadeOut(tween(200)) + scaleOut(targetScale = 0.96f),
        modifier = modifier.fillMaxSize()
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = { /* Consume backdrop taps so user interacts intentionally */ }
                )
                .testTag("coach_mark_tour_overlay")
        ) {
            val density = LocalDensity.current
            val screenWidthPx = with(density) { maxWidth.toPx() }
            val screenHeightPx = with(density) { maxHeight.toPx() }
            val paddingPx = with(density) { 8.dp.toPx() }

            val fallbackRect = when (currentStep) {
                0 -> Rect(
                    left = screenWidthPx * 0.06f,
                    top = screenHeightPx * 0.28f,
                    right = screenWidthPx * 0.94f,
                    bottom = screenHeightPx * 0.44f
                )
                1 -> Rect(
                    left = screenWidthPx * 0.60f,
                    top = screenHeightPx * 0.21f,
                    right = screenWidthPx * 0.95f,
                    bottom = screenHeightPx * 0.28f
                )
                else -> Rect(
                    left = screenWidthPx * 0.45f,
                    top = screenHeightPx * 0.09f,
                    right = screenWidthPx * 0.72f,
                    bottom = screenHeightPx * 0.16f
                )
            }

            val rawTarget = when (currentStep) {
                0 -> widgetDragBounds?.takeIf { !it.isEmpty } ?: fallbackRect
                1 -> folderButtonBounds?.takeIf { !it.isEmpty } ?: fallbackRect
                else -> voiceButtonBounds?.takeIf { !it.isEmpty } ?: fallbackRect
            }

            val targetLeft by animateFloatAsState(
                targetValue = (rawTarget.left - paddingPx).coerceAtLeast(8f),
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                label = "spotLeft"
            )
            val targetTop by animateFloatAsState(
                targetValue = (rawTarget.top - paddingPx).coerceAtLeast(8f),
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                label = "spotTop"
            )
            val targetRight by animateFloatAsState(
                targetValue = (rawTarget.right + paddingPx).coerceAtMost(screenWidthPx - 8f),
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                label = "spotRight"
            )
            val targetBottom by animateFloatAsState(
                targetValue = (rawTarget.bottom + paddingPx).coerceAtMost(screenHeightPx - 8f),
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                label = "spotBottom"
            )

            val pulseTransition = rememberInfiniteTransition(label = "coachPulse")
            val pulseAlpha by pulseTransition.animateFloat(
                initialValue = 0.45f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(950, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "pulseAlpha"
            )

            val stepAccent = when (currentStep) {
                0 -> NeonCyan
                1 -> NeonEmerald
                else -> NeonAmber
            }

            val spotlightWidth = (targetRight - targetLeft).coerceAtLeast(48f)
            val spotlightHeight = (targetBottom - targetTop).coerceAtLeast(40f)

            // Semi-transparent backdrop with animated BlendMode.Clear cutout spotlight
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
            ) {
                drawRect(color = Color.Black.copy(alpha = 0.78f))

                drawRoundRect(
                    color = Color.Transparent,
                    topLeft = Offset(targetLeft, targetTop),
                    size = Size(spotlightWidth, spotlightHeight),
                    cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx()),
                    blendMode = BlendMode.Clear
                )

                drawRoundRect(
                    color = stepAccent.copy(alpha = pulseAlpha),
                    topLeft = Offset(targetLeft, targetTop),
                    size = Size(spotlightWidth, spotlightHeight),
                    cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx()),
                    style = Stroke(width = 2.5.dp.toPx())
                )
            }

            // Determine tooltip placement above or below spotlight cutout
            val placeBelow = targetBottom < screenHeightPx * 0.56f
            val tooltipOffsetYPx = if (placeBelow) {
                (targetBottom + with(density) { 14.dp.toPx() }).coerceAtMost(screenHeightPx * 0.62f)
            } else {
                (targetTop - with(density) { 290.dp.toPx() }).coerceAtLeast(with(density) { 24.dp.toPx() })
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .offset { IntOffset(0, tooltipOffsetYPx.roundToInt()) }
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.TopCenter
            ) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = CyberSurface,
                    border = BorderStroke(1.5.dp, stepAccent.copy(alpha = 0.85f)),
                    shadowElevation = 16.dp,
                    modifier = Modifier
                        .widthIn(max = 520.dp)
                        .fillMaxWidth()
                        .testTag("coach_mark_tooltip_card")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        // Top Row: Step Badge + Icon + Skip/Close
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(stepAccent.copy(alpha = 0.18f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = when (currentStep) {
                                            0 -> Icons.Default.DragIndicator
                                            1 -> Icons.Default.CreateNewFolder
                                            else -> Icons.Default.Mic
                                        },
                                        contentDescription = "Tour step icon",
                                        tint = stepAccent,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "STEP ${currentStep + 1} OF 3 • QUICK TOUR",
                                        color = stepAccent,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Black,
                                        fontFamily = FontFamily.Monospace
                                    )
                                    Text(
                                        text = when (currentStep) {
                                            0 -> "Widget Dragging & Grid Layout"
                                            1 -> "Folder Creation & Workspaces"
                                            else -> "Hands-Free Voice Commands"
                                        },
                                        color = TextPrimary,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            IconButton(
                                onClick = onSkip,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("coach_mark_close_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Skip onboarding tour",
                                    tint = TextMuted,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = when (currentStep) {
                                0 -> "Press and drag any widget's handle (or swap KPI cards in the LazyVerticalGrid) to arrange your command cockpit around priority telemetry."
                                1 -> "Tap 'New Folder' to group widgets into color-coded views with tags, budget caps, and reference URLs—instantly filtering your dashboard."
                                else -> "Tap the Voice button anytime to trigger automated operations by speech. Try one of the live voice macros below:"
                            },
                            color = TextSecondary,
                            fontSize = 12.5.sp,
                            lineHeight = 18.sp
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // Interactive Step Execution Action
                        when (currentStep) {
                            0 -> {
                                OutlinedButton(
                                    onClick = onTryWidgetSwap,
                                    border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.6f)),
                                    modifier = Modifier.testTag("coach_mark_try_drag_button")
                                ) {
                                    Icon(Icons.Default.DragIndicator, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(15.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Preview Widget Reorder", color = NeonCyan, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            1 -> {
                                OutlinedButton(
                                    onClick = onTryOpenCreateFolder,
                                    border = BorderStroke(1.dp, NeonEmerald.copy(alpha = 0.6f)),
                                    modifier = Modifier.testTag("coach_mark_try_folder_button")
                                ) {
                                    Icon(Icons.Default.CreateNewFolder, contentDescription = null, tint = NeonEmerald, modifier = Modifier.size(15.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Open Folder Creator", color = NeonEmerald, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            else -> {
                                val sampleCommands = listOf(
                                    "Run report",
                                    "Show forecasting",
                                    "Refresh telemetry"
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    sampleCommands.forEach { cmd ->
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = NeonAmber.copy(alpha = 0.16f),
                                            border = BorderStroke(1.dp, NeonAmber.copy(alpha = 0.5f)),
                                            modifier = Modifier
                                                .clickable { onExecuteVoiceCommand(cmd) }
                                                .testTag("coach_voice_cmd_${cmd.lowercase().replace(" ", "_")}")
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Mic,
                                                    contentDescription = "Run $cmd",
                                                    tint = NeonAmber,
                                                    modifier = Modifier.size(13.dp)
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    text = "\"$cmd\"",
                                                    color = NeonAmber,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        if (!simulationMessage.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = NeonEmerald.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, NeonEmerald.copy(alpha = 0.45f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = NeonEmerald, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = simulationMessage,
                                        color = NeonEmerald,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Step Indicator Dots + Navigation Buttons
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                (0..2).forEach { idx ->
                                    Box(
                                        modifier = Modifier
                                            .height(7.dp)
                                            .width(if (idx == currentStep) 20.dp else 7.dp)
                                            .clip(CircleShape)
                                            .background(if (idx == currentStep) stepAccent else CyberSurfaceVariant)
                                    )
                                }
                            }

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TextButton(
                                    onClick = onSkip,
                                    modifier = Modifier.testTag("coach_mark_skip_button")
                                ) {
                                    Text("Skip", color = TextMuted, fontSize = 12.sp)
                                }

                                if (currentStep > 0) {
                                    OutlinedButton(
                                        onClick = onPrevious,
                                        border = BorderStroke(1.dp, TextSecondary.copy(alpha = 0.4f)),
                                        modifier = Modifier.testTag("coach_mark_back_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                            contentDescription = "Previous step",
                                            tint = TextPrimary,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Back", color = TextPrimary, fontSize = 12.sp)
                                    }
                                }

                                Button(
                                    onClick = if (currentStep < 2) onNext else onFinish,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = stepAccent,
                                        contentColor = Color.Black
                                    ),
                                    modifier = Modifier.testTag(
                                        if (currentStep < 2) "coach_mark_next_button" else "coach_mark_finish_button"
                                    )
                                ) {
                                    Text(
                                        text = if (currentStep < 2) "Next" else "Get Started",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                    if (currentStep < 2) {
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                            contentDescription = "Next step",
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddLink
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CenterFocusStrong
import com.example.ai.FimDomain
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.MindmapCanvasSeed
import com.example.data.MindmapCluster
import com.example.data.MindmapGraphState
import com.example.data.MindmapLayoutMode
import com.example.data.MindmapNode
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
import kotlin.math.roundToInt

fun mindmapClusterColor(cluster: MindmapCluster): Color = when (cluster) {
    MindmapCluster.ALL -> NeonCyan
    MindmapCluster.AGENTS_PERSONAS -> NeonEmerald
    MindmapCluster.CLAW_DOCKER_SKILLS -> NeonAmber
    MindmapCluster.PROTOCOLS_UIS -> NeonCyan
    MindmapCluster.MULTIMODAL_GENAI -> NeonViolet
    MindmapCluster.RESEARCH_REPRO -> Color(0xFF38BDF8)
    MindmapCluster.ATLAS_OPS_LAYERS -> NeonRose
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MindmapCanvasScreen(
    graphState: MindmapGraphState,
    onSelectNode: (String) -> Unit,
    onSelectCluster: (MindmapCluster) -> Unit,
    onSelectLayoutMode: (MindmapLayoutMode) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onMoveNode: (String, Float, Float) -> Unit,
    onAddNode: (
        title: String,
        subtitle: String,
        cluster: MindmapCluster,
        tierBadge: String,
        endpointUrl: String,
        parentId: String,
        relationLabel: String
    ) -> Unit,
    onConnectNodes: (fromId: String, toId: String, relationLabel: String) -> Unit,
    onEmitNodeTelemetry: (MindmapNode) -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onNavigateBack() }

    val context = LocalContext.current
    val density = LocalDensity.current

    var zoom by remember { mutableFloatStateOf(0.72f) }
    var panOffset by remember { mutableStateOf(Offset.Zero) }
    var isAddNodeOpen by remember { mutableStateOf(false) }
    var isConnectEdgeOpen by remember { mutableStateOf(false) }
    var isSearchExpanded by remember { mutableStateOf(false) }
    var isInspectorExpanded by remember { mutableStateOf(true) }
    var isFimDialogOpen by remember { mutableStateOf(false) }

    val query = graphState.searchQuery.trim()
    val visibleNodes = remember(graphState.nodes, graphState.selectedCluster, query) {
        graphState.nodes.filter { node ->
            val clusterMatches = graphState.selectedCluster == MindmapCluster.ALL ||
                node.cluster == graphState.selectedCluster ||
                node.isCoreHub
            val searchMatches = query.isBlank() ||
                node.title.contains(query, ignoreCase = true) ||
                node.subtitle.contains(query, ignoreCase = true) ||
                node.tierBadge.contains(query, ignoreCase = true) ||
                node.operationalLayer.contains(query, ignoreCase = true) ||
                node.tags.any { it.contains(query, ignoreCase = true) }
            clusterMatches && searchMatches
        }
    }

    val visibleNodeIds = remember(visibleNodes) { visibleNodes.map { it.id }.toSet() }
    val visibleEdges = remember(graphState.edges, visibleNodeIds) {
        graphState.edges.filter { it.fromId in visibleNodeIds && it.toId in visibleNodeIds }
    }

    val nodePositions = remember(visibleNodes, graphState.nodes, graphState.layoutMode) {
        visibleNodes.associate { node ->
            val (wx, wy) = MindmapCanvasSeed.resolveNodePosition(node, graphState.nodes, graphState.layoutMode)
            node.id to Offset(wx, wy)
        }
    }

    val selectedNode = remember(graphState.nodes, graphState.selectedNodeId) {
        graphState.nodes.find { it.id == graphState.selectedNodeId } ?: graphState.nodes.firstOrNull()
    }

    val connectedNodeIds = remember(graphState.edges, selectedNode) {
        if (selectedNode == null) emptySet()
        else graphState.edges
            .filter { it.fromId == selectedNode.id || it.toId == selectedNode.id }
            .flatMap { listOf(it.fromId, it.toId) }
            .toSet()
    }

    val infiniteTransition = rememberInfiniteTransition(label = "mindmap_flow")
    val flowPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "flowPhase"
    )

    val focusCenterWorld = remember(graphState.layoutMode) {
        when (graphState.layoutMode) {
            MindmapLayoutMode.RADIAL_CONSTELLATION -> Offset(MindmapCanvasSeed.WORLD_CENTER_X, MindmapCanvasSeed.WORLD_CENTER_Y)
            MindmapLayoutMode.TEN_LAYER_PIPELINE -> Offset(1450f, 700f)
            MindmapLayoutMode.SIX_LEVEL_ASCENT -> Offset(1150f, 720f)
        }
    }

    Surface(
        modifier = modifier
            .fillMaxSize()
            .background(CyberBg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("mindmap_canvas_screen"),
        color = CyberBg
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Surface(
                color = CyberSurface,
                border = BorderStroke(1.dp, CyberSurfaceBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            IconButton(
                                onClick = onNavigateBack,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("btn_mindmap_back")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back to Dashboard",
                                    tint = NeonCyan
                                )
                            }
                            Column {
                                Text(
                                    text = "ATLAS GODMODE MINDMAP",
                                    color = TextPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 0.6.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${visibleNodes.size} nodes • ${visibleEdges.size} links • ${graphState.layoutMode.label}",
                                    color = NeonEmerald,
                                    fontSize = 9.5.sp,
                                    fontFamily = FontFamily.Monospace,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { isFimDialogOpen = true },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("btn_mindmap_open_fim")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = "FIM Node Bridge",
                                    tint = NeonCyan
                                )
                            }
                            IconButton(
                                onClick = { isSearchExpanded = !isSearchExpanded },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("btn_mindmap_toggle_search")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = "Toggle Search",
                                    tint = if (isSearchExpanded || graphState.searchQuery.isNotEmpty()) NeonEmerald else NeonCyan
                                )
                            }
                            Button(
                                onClick = { isAddNodeOpen = true },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = NeonCyan.copy(alpha = 0.18f),
                                    contentColor = NeonCyan
                                ),
                                border = BorderStroke(1.dp, NeonCyan),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("btn_mindmap_add_node")
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Add Node", modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Add Node", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    if (isSearchExpanded || graphState.searchQuery.isNotEmpty()) {
                        OutlinedTextField(
                            value = graphState.searchQuery,
                            onValueChange = onSearchQueryChange,
                            placeholder = {
                                Text(
                                    "Filter Hermes, A2A, A2UI, OpenClaw, VLM, Zenodo...",
                                    fontSize = 11.sp,
                                    color = TextMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = "Search Mindmap",
                                    tint = NeonCyan,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            trailingIcon = {
                                IconButton(onClick = {
                                    onSearchQueryChange("")
                                    isSearchExpanded = false
                                }) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Clear Search",
                                        tint = TextSecondary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = NeonCyan,
                                unfocusedBorderColor = CyberSurfaceBorder,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .testTag("mindmap_search_input")
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MindmapLayoutMode.entries.forEach { mode ->
                            val selected = mode == graphState.layoutMode
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    onSelectLayoutMode(mode)
                                    panOffset = Offset.Zero
                                },
                                label = { Text(mode.label, fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = NeonViolet.copy(alpha = 0.24f),
                                    selectedLabelColor = NeonCyan
                                ),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("mindmap_layout_${mode.name.lowercase()}")
                            )
                        }

                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(20.dp)
                                .background(CyberSurfaceBorder)
                        )

                        MindmapCluster.entries.forEach { cluster ->
                            val selected = cluster == graphState.selectedCluster
                            val cColor = mindmapClusterColor(cluster)
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectCluster(cluster) },
                                label = { Text(cluster.shortLabel, fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = cColor.copy(alpha = 0.22f),
                                    selectedLabelColor = cColor
                                ),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("mindmap_cluster_${cluster.name.lowercase()}")
                            )
                        }
                    }
                }
            }

            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clipToBounds()
                    .background(CyberBg)
                    .pointerInput(Unit) {
                        detectTransformGestures { _, pan, gestureZoom, _ ->
                            zoom = (zoom * gestureZoom).coerceIn(0.38f, 1.85f)
                            panOffset += pan
                        }
                    }
                    .testTag("mindmap_interactive_canvas")
            ) {
                val viewportWidthPx = with(density) { maxWidth.toPx() }
                val viewportHeightPx = with(density) { maxHeight.toPx() }
                val cardWidthDp = 152.dp
                val cardHeightDp = 76.dp
                val cardHalfW = with(density) { (cardWidthDp / 2).toPx() }
                val cardHalfH = with(density) { (cardHeightDp / 2).toPx() }

                fun worldToScreen(world: Offset): Offset {
                    val dx = (world.x - focusCenterWorld.x) * zoom
                    val dy = (world.y - focusCenterWorld.y) * zoom
                    return Offset(
                        x = viewportWidthPx / 2f + dx + panOffset.x,
                        y = viewportHeightPx / 2f + dy + panOffset.y
                    )
                }

                Canvas(modifier = Modifier.fillMaxSize()) {
                    val gridStep = 120f * zoom
                    val offsetX = ((panOffset.x + viewportWidthPx / 2f) % gridStep)
                    val offsetY = ((panOffset.y + viewportHeightPx / 2f) % gridStep)
                    val gridColor = CyberSurfaceBorder.copy(alpha = 0.35f)

                    var gx = offsetX
                    while (gx < size.width) {
                        drawLine(gridColor, Offset(gx, 0f), Offset(gx, size.height), strokeWidth = 1f)
                        gx += gridStep
                    }
                    var gy = offsetY
                    while (gy < size.height) {
                        drawLine(gridColor, Offset(0f, gy), Offset(size.width, gy), strokeWidth = 1f)
                        gy += gridStep
                    }

                    if (graphState.layoutMode == MindmapLayoutMode.RADIAL_CONSTELLATION) {
                        val centerScreen = worldToScreen(Offset(MindmapCanvasSeed.WORLD_CENTER_X, MindmapCanvasSeed.WORLD_CENTER_Y))
                        listOf(280f, 520f, 780f).forEach { radius ->
                            drawCircle(
                                color = NeonCyan.copy(alpha = 0.08f),
                                radius = radius * zoom,
                                center = centerScreen,
                                style = Stroke(
                                    width = 1.5f,
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 12f))
                                )
                            )
                        }
                    }

                    visibleEdges.forEach { edge ->
                        val fromWorld = nodePositions[edge.fromId] ?: return@forEach
                        val toWorld = nodePositions[edge.toId] ?: return@forEach
                        val p0 = worldToScreen(fromWorld)
                        val p3 = worldToScreen(toWorld)

                        val isHighlighted = selectedNode != null &&
                            (edge.fromId == selectedNode.id || edge.toId == selectedNode.id)

                        val fromNode = visibleNodes.find { it.id == edge.fromId }
                        val edgeBaseColor = fromNode?.let { mindmapClusterColor(it.cluster) } ?: NeonCyan

                        val midX = (p0.x + p3.x) / 2f
                        val c1 = Offset(midX, p0.y)
                        val c2 = Offset(midX, p3.y)

                        val path = Path().apply {
                            moveTo(p0.x, p0.y)
                            cubicTo(c1.x, c1.y, c2.x, c2.y, p3.x, p3.y)
                        }

                        drawPath(
                            path = path,
                            color = if (isHighlighted) edgeBaseColor.copy(alpha = 0.9f) else edgeBaseColor.copy(alpha = 0.34f),
                            style = Stroke(
                                width = if (isHighlighted) 3.4f else 1.8f,
                                cap = StrokeCap.Round
                            )
                        )

                        if (isHighlighted) {
                            val t = flowPhase
                            val inv = 1f - t
                            val px = (inv * inv * inv * p0.x) +
                                (3f * inv * inv * t * c1.x) +
                                (3f * inv * t * t * c2.x) +
                                (t * t * t * p3.x)
                            val py = (inv * inv * inv * p0.y) +
                                (3f * inv * inv * t * c1.y) +
                                (3f * inv * t * t * c2.y) +
                                (t * t * t * p3.y)
                            drawCircle(
                                color = edgeBaseColor,
                                radius = 5.5f,
                                center = Offset(px, py)
                            )
                        }
                    }
                }

                visibleNodes.forEach { node ->
                    val worldPos = nodePositions[node.id] ?: Offset(node.x, node.y)
                    val screenCenter = worldToScreen(worldPos)
                    val isSelected = selectedNode?.id == node.id
                    val isNeighbor = node.id in connectedNodeIds
                    val nodeColor = mindmapClusterColor(node.cluster)
                    val scale = zoom.coerceIn(0.65f, 1.15f)

                    Surface(
                        color = if (isSelected) CyberSurfaceVariant else CyberSurface,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(
                            width = if (isSelected) 2.dp else if (isNeighbor) 1.5.dp else 1.dp,
                            color = when {
                                isSelected -> nodeColor
                                isNeighbor -> nodeColor.copy(alpha = 0.7f)
                                else -> CyberSurfaceBorder
                            }
                        ),
                        shadowElevation = if (isSelected) 8.dp else 2.dp,
                        modifier = Modifier
                            .offset {
                                IntOffset(
                                    x = (screenCenter.x - cardHalfW).roundToInt(),
                                    y = (screenCenter.y - cardHalfH).roundToInt()
                                )
                            }
                            .size(width = cardWidthDp, height = cardHeightDp)
                            .graphicsLayer {
                                scaleX = scale
                                scaleY = scale
                            }
                            .pointerInput(node.id, graphState.layoutMode, zoom) {
                                detectDragGestures { change, dragAmount ->
                                    change.consume()
                                    if (graphState.layoutMode == MindmapLayoutMode.RADIAL_CONSTELLATION) {
                                        onMoveNode(node.id, dragAmount.x / zoom, dragAmount.y / zoom)
                                    }
                                }
                            }
                            .clickable { onSelectNode(node.id) }
                            .testTag("mindmap_node_${node.id}")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 9.dp, vertical = 7.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(nodeColor.copy(alpha = 0.2f))
                                        .padding(horizontal = 5.dp, vertical = 1.dp)
                                ) {
                                    Text(
                                        text = node.tierBadge,
                                        color = nodeColor,
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Black,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                                Text(
                                    text = node.operationalLayer.substringBefore(" "),
                                    color = TextMuted,
                                    fontSize = 8.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                            }

                            Text(
                                text = node.title,
                                color = TextPrimary,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )

                            Text(
                                text = node.subtitle,
                                color = TextSecondary,
                                fontSize = 9.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Surface(
                    color = CyberSurface.copy(alpha = 0.92f),
                    border = BorderStroke(1.dp, CyberSurfaceBorder),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        IconButton(
                            onClick = { zoom = (zoom + 0.15f).coerceAtMost(1.85f) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("btn_mindmap_zoom_in")
                        ) {
                            Icon(Icons.Default.ZoomIn, contentDescription = "Zoom In", tint = NeonCyan)
                        }
                        Text(
                            text = "${(zoom * 100).roundToInt()}%",
                            color = TextSecondary,
                            fontSize = 9.sp,
                            fontFamily = FontFamily.Monospace
                        )
                        IconButton(
                            onClick = { zoom = (zoom - 0.15f).coerceAtLeast(0.38f) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("btn_mindmap_zoom_out")
                        ) {
                            Icon(Icons.Default.ZoomOut, contentDescription = "Zoom Out", tint = NeonCyan)
                        }
                        IconButton(
                            onClick = {
                                zoom = 0.72f
                                panOffset = Offset.Zero
                            },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("btn_mindmap_reset_view")
                        ) {
                            Icon(Icons.Default.CenterFocusStrong, contentDescription = "Reset Canvas View", tint = NeonEmerald)
                        }
                    }
                }
            }

            if (selectedNode != null) {
                val selectedColor = mindmapClusterColor(selectedNode.cluster)
                val incidentEdges = remember(graphState.edges, selectedNode.id) {
                    graphState.edges.filter { it.fromId == selectedNode.id || it.toId == selectedNode.id }
                }

                Surface(
                    color = CyberSurface,
                    border = BorderStroke(1.dp, selectedColor.copy(alpha = 0.65f)),
                    shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("mindmap_node_inspector")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { isInspectorExpanded = !isInspectorExpanded },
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
                                        .background(selectedColor)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = selectedNode.title,
                                        color = TextPrimary,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Black,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${selectedNode.tierBadge} • ${selectedNode.operationalLayer} • ${selectedNode.masteryLevel}",
                                        color = selectedColor,
                                        fontSize = 9.5.sp,
                                        fontFamily = FontFamily.Monospace,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Text(
                                text = if (isInspectorExpanded) "Hide" else "Inspect",
                                color = NeonCyan,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        if (isInspectorExpanded) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = selectedNode.formulaOrSpec,
                                color = TextSecondary,
                                fontSize = 10.5.sp,
                                lineHeight = 14.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                incidentEdges.take(8).forEach { edge ->
                                    val otherId = if (edge.fromId == selectedNode.id) edge.toId else edge.fromId
                                    val otherNode = graphState.nodes.find { it.id == otherId }
                                    if (otherNode != null) {
                                        val arrow = if (edge.fromId == selectedNode.id) "→" else "←"
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = CyberSurfaceVariant,
                                            border = BorderStroke(1.dp, CyberSurfaceBorder),
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .clickable { onSelectNode(otherNode.id) }
                                        ) {
                                            Text(
                                                text = "$arrow ${otherNode.title} (${edge.relationLabel})",
                                                color = TextPrimary,
                                                fontSize = 9.5.sp,
                                                fontFamily = FontFamily.Monospace,
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 5.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { isConnectEdgeOpen = true },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = NeonViolet.copy(alpha = 0.2f),
                                        contentColor = NeonCyan
                                    ),
                                    border = BorderStroke(1.dp, NeonViolet),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .testTag("btn_mindmap_connect_node")
                                ) {
                                    Icon(Icons.Default.AddLink, contentDescription = "Connect Node", modifier = Modifier.size(15.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Connect", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }

                                Button(
                                    onClick = { onEmitNodeTelemetry(selectedNode) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = NeonEmerald.copy(alpha = 0.18f),
                                        contentColor = NeonEmerald
                                    ),
                                    border = BorderStroke(1.dp, NeonEmerald),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .testTag("btn_mindmap_emit_telemetry")
                                ) {
                                    Icon(Icons.Default.Sensors, contentDescription = "Emit A2A Telemetry", modifier = Modifier.size(15.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("A2A Ping", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }

                                if (selectedNode.endpointUrl.startsWith("https://")) {
                                    Button(
                                        onClick = {
                                            runCatching {
                                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(selectedNode.endpointUrl)))
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = CyberSurfaceVariant,
                                            contentColor = NeonCyan
                                        ),
                                        border = BorderStroke(1.dp, CyberSurfaceBorder),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("btn_mindmap_open_url")
                                    ) {
                                        Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = "Open Endpoint", modifier = Modifier.size(15.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (isAddNodeOpen) {
        var title by remember { mutableStateOf("") }
        var subtitle by remember { mutableStateOf("") }
        var tierBadge by remember { mutableStateOf("A2A") }
        var endpoint by remember { mutableStateOf("https://atlas.evobio.local/custom") }
        var relation by remember { mutableStateOf("MCP / A2A") }
        var chosenCluster by remember { mutableStateOf(MindmapCluster.AGENTS_PERSONAS) }
        val chosenParentId = selectedNode?.id ?: "atlas_godmode_core"

        AlertDialog(
            onDismissRequest = { isAddNodeOpen = false },
            containerColor = CyberSurface,
            title = {
                Text("Add Mindmap Stack Node", color = TextPrimary, fontWeight = FontWeight.Bold)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Node Name (e.g. Hermes Skill / APK / VLM)", fontSize = 11.sp) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("mindmap_add_title_input")
                    )
                    OutlinedTextField(
                        value = subtitle,
                        onValueChange = { subtitle = it },
                        label = { Text("Role / Spec Summary", fontSize = 11.sp) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(
                            value = tierBadge,
                            onValueChange = { tierBadge = it },
                            label = { Text("Badge", fontSize = 11.sp) },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = relation,
                            onValueChange = { relation = it },
                            label = { Text("Edge Label", fontSize = 11.sp) },
                            singleLine = true,
                            modifier = Modifier.weight(1.4f)
                        )
                    }
                    OutlinedTextField(
                        value = endpoint,
                        onValueChange = { endpoint = it },
                        label = { Text("HTTPS Endpoint / URI", fontSize = 11.sp) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("Cluster", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        MindmapCluster.entries.filter { it != MindmapCluster.ALL }.forEach { cluster ->
                            FilterChip(
                                selected = chosenCluster == cluster,
                                onClick = { chosenCluster = cluster },
                                label = { Text(cluster.shortLabel, fontSize = 9.sp) }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (title.isNotBlank()) {
                            onAddNode(
                                title.trim(),
                                subtitle.trim().ifBlank { "Custom Godmode Ecosystem Node" },
                                chosenCluster,
                                tierBadge.trim().ifBlank { "CUSTOM" },
                                endpoint.trim(),
                                chosenParentId,
                                relation.trim().ifBlank { "Linked" }
                            )
                            isAddNodeOpen = false
                        }
                    },
                    modifier = Modifier.testTag("btn_mindmap_confirm_add_node")
                ) {
                    Text("Add to Canvas")
                }
            },
            dismissButton = {
                TextButton(onClick = { isAddNodeOpen = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }

    if (isConnectEdgeOpen && selectedNode != null) {
        var targetId by remember {
            mutableStateOf(
                graphState.nodes.firstOrNull { it.id != selectedNode.id }?.id ?: selectedNode.id
            )
        }
        var edgeLabel by remember { mutableStateOf("A2A / Sync") }

        AlertDialog(
            onDismissRequest = { isConnectEdgeOpen = false },
            containerColor = CyberSurface,
            title = {
                Text("Connect ${selectedNode.title}", color = TextPrimary, fontWeight = FontWeight.Bold)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = edgeLabel,
                        onValueChange = { edgeLabel = it },
                        label = { Text("Connection Protocol / Label", fontSize = 11.sp) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("Select Target Node", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        graphState.nodes.filter { it.id != selectedNode.id }.take(12).forEach { candidate ->
                            FilterChip(
                                selected = targetId == candidate.id,
                                onClick = { targetId = candidate.id },
                                label = { Text(candidate.title, fontSize = 9.sp) }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (targetId != selectedNode.id) {
                            onConnectNodes(
                                selectedNode.id,
                                targetId,
                                edgeLabel.trim().ifBlank { "A2A Link" }
                            )
                        }
                        isConnectEdgeOpen = false
                    },
                    modifier = Modifier.testTag("btn_mindmap_confirm_connect")
                ) {
                    Text("Create Link")
                }
            },
            dismissButton = {
                TextButton(onClick = { isConnectEdgeOpen = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }

    if (isFimDialogOpen) {
        FimPromptFormattingDialog(
            initialDomain = FimDomain.MINDMAPS,
            onDismiss = { isFimDialogOpen = false }
        )
    }
}

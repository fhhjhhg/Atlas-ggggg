package com.example.ui.widgets

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.OpenInFull
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.MindmapCluster
import com.example.ui.DashboardUiState
import com.example.ui.components.mindmapClusterColor
import com.example.ui.theme.CyberBg
import com.example.ui.theme.CyberSurfaceBorder
import com.example.ui.theme.CyberSurfaceVariant
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun EcosystemMindmapWidget(
    state: DashboardUiState,
    onOpenFullMindmap: () -> Unit = {},
    onSelectClusterAndOpen: (MindmapCluster) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val graph = state.mindmapGraph

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("ecosystem_mindmap_widget")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "HERMES • OPENCLAW • A2A • DIFFUSERS • DOIs",
                    color = NeonCyan,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
                Text(
                    text = "${graph.nodes.size} Architecture Nodes • ${graph.edges.size} Live Links • 10 Layers (L0–L9)",
                    color = TextSecondary,
                    fontSize = 11.sp
                )
            }

            Button(
                onClick = onOpenFullMindmap,
                colors = ButtonDefaults.buttonColors(
                    containerColor = NeonCyan.copy(alpha = 0.2f),
                    contentColor = NeonCyan
                ),
                border = BorderStroke(1.dp, NeonCyan),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("btn_widget_open_mindmap")
            ) {
                Icon(Icons.Default.OpenInFull, contentDescription = "Open Mindmap Canvas", modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(5.dp))
                Text("Open Canvas", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Surface(
            color = CyberBg,
            border = BorderStroke(1.dp, CyberSurfaceBorder),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(145.dp)
                .clickable(onClick = onOpenFullMindmap)
                .testTag("mindmap_mini_preview")
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val minX = (graph.nodes.minOfOrNull { it.x } ?: 400f) - 80f
                    val maxX = (graph.nodes.maxOfOrNull { it.x } ?: 2000f) + 80f
                    val minY = (graph.nodes.minOfOrNull { it.y } ?: 100f) - 80f
                    val maxY = (graph.nodes.maxOfOrNull { it.y } ?: 1600f) + 80f
                    val spanX = (maxX - minX).coerceAtLeast(1f)
                    val spanY = (maxY - minY).coerceAtLeast(1f)

                    fun mapPos(wx: Float, wy: Float): Offset = Offset(
                        x = ((wx - minX) / spanX) * size.width,
                        y = ((wy - minY) / spanY) * size.height
                    )

                    graph.edges.forEach { edge ->
                        val from = graph.nodes.find { it.id == edge.fromId } ?: return@forEach
                        val to = graph.nodes.find { it.id == edge.toId } ?: return@forEach
                        drawLine(
                            color = mindmapClusterColor(from.cluster).copy(alpha = 0.32f),
                            start = mapPos(from.x, from.y),
                            end = mapPos(to.x, to.y),
                            strokeWidth = 1.6f
                        )
                    }

                    graph.nodes.forEach { node ->
                        val c = mindmapClusterColor(node.cluster)
                        val pt = mapPos(node.x, node.y)
                        drawCircle(
                            color = c.copy(alpha = 0.25f),
                            radius = if (node.isCoreHub) 11f else 7f,
                            center = pt
                        )
                        drawCircle(
                            color = c,
                            radius = if (node.isCoreHub) 6f else 3.8f,
                            center = pt
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(8.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(CyberSurfaceVariant.copy(alpha = 0.85f))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Hub, contentDescription = "Constellation", tint = NeonEmerald, modifier = Modifier.size(13.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "Tap canvas to pan, zoom, inspect equations & link stacks",
                        color = TextPrimary,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            MindmapCluster.entries.filter { it != MindmapCluster.ALL }.forEach { cluster ->
                val count = graph.nodes.count { it.cluster == cluster }
                val color = mindmapClusterColor(cluster)
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = color.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, color.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable { onSelectClusterAndOpen(cluster) }
                ) {
                    Text(
                        text = "${cluster.shortLabel} ($count)",
                        color = color,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                    )
                }
            }
        }
    }
}

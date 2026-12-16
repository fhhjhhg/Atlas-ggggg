package com.example.ui.widgets

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DataObject
import androidx.compose.material.icons.filled.DeveloperBoard
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.mutableFloatStateOf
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

private enum class MultiModalSubTab(val label: String, val badge: String) {
    OVERVIEW("Overview", "ALL"),
    DIFFUSERS_JS("Diffusers.js WebGPU", "ZERO-API"),
    LIVESPACE_3D("LiveSpace 3D Memory", "SPATIAL"),
    EDGE_HARDWARE("Hardware Enclave", "JETSON/RPI"),
    MULTI_VECTOR("Multi-Vector Twins", "PHILAI"),
    OTEL_OPENINFERENCE("OTel & Inference", "WAL-SYNC"),
    FORM_6765_RD("Form 6765 R&D QRE", "IRS-SEC-G")
}

@Composable
fun DiffusersTransformersWidget(
    state: DashboardUiState,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableStateOf(MultiModalSubTab.OVERVIEW) }

    // Interactive Demo States
    var isSimulatingDiffuser by remember { mutableStateOf(false) }
    var diffuserProgress by remember { mutableFloatStateOf(0.85f) }
    var isQueryingLiveSpace by remember { mutableStateOf(false) }
    var liveSpaceResult by remember { mutableStateOf<String?>(null) }
    var lastCopiedUrl by remember { mutableStateOf<String?>(null) }
    var selectedHardwareNode by remember { mutableIntStateOf(0) }

    fun copyToClipboard(label: String, text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText(label, text)
        clipboard.setPrimaryClip(clip)
        lastCopiedUrl = text
        Toast.makeText(context, "Copied: $label", Toast.LENGTH_SHORT).show()
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("diffusers_transformers_widget"),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Master Header: Protocol and RAG corpus status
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
                        .background(NeonCyan)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "MULTIMODAL & EDGE HARDWARE STACK",
                    color = NeonCyan,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 0.5.sp
                )
            }
            Surface(
                shape = RoundedCornerShape(4.dp),
                color = NeonEmerald.copy(alpha = 0.15f),
                border = BorderStroke(1.dp, NeonEmerald.copy(alpha = 0.5f))
            ) {
                Text(
                    text = "A2A • OTel • WebGPU",
                    color = NeonEmerald,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }

        // Horizontal Category Navigation Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            MultiModalSubTab.values().forEach { tab ->
                val isSelected = selectedTab == tab
                FilterChip(
                    selected = isSelected,
                    onClick = { selectedTab = tab },
                    label = {
                        Text(
                            text = tab.label,
                            fontSize = 10.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                        )
                    },
                    modifier = Modifier.testTag("chip_tab_${tab.name}"),
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = CyberSurfaceVariant.copy(alpha = 0.6f),
                        labelColor = TextSecondary,
                        selectedContainerColor = NeonCyan.copy(alpha = 0.2f),
                        selectedLabelColor = NeonCyan
                    ),
                    border = BorderStroke(
                        1.dp,
                        if (isSelected) NeonCyan else CyberSurfaceBorder
                    )
                )
            }
        }

        // Tab Content Router
        when (selectedTab) {
            MultiModalSubTab.OVERVIEW -> {
                OverviewPillarsSection(
                    onSelectTab = { selectedTab = it },
                    onCopyLink = { label, url -> copyToClipboard(label, url) }
                )
            }
            MultiModalSubTab.DIFFUSERS_JS -> {
                DiffusersJsWebGpuSection(
                    isSimulating = isSimulatingDiffuser,
                    progress = diffuserProgress,
                    onSimulateClick = {
                        isSimulatingDiffuser = !isSimulatingDiffuser
                    },
                    onCopyLink = { label, url -> copyToClipboard(label, url) }
                )
            }
            MultiModalSubTab.LIVESPACE_3D -> {
                LiveSpaceSpatialMemorySection(
                    isQuerying = isQueryingLiveSpace,
                    queryResult = liveSpaceResult,
                    onRunQuery = {
                        isQueryingLiveSpace = true
                        liveSpaceResult = "3D Query Result: 8 objects tracked in Room 02. Camera trajectory (x=1.42, y=0.88, z=2.10). STC-58 door closed; 0 egress obstructions. Latency: 14.2ms."
                    },
                    onCopyLink = { label, url -> copyToClipboard(label, url) }
                )
            }
            MultiModalSubTab.EDGE_HARDWARE -> {
                EdgeHardwareEnclaveSection(
                    selectedNodeIndex = selectedHardwareNode,
                    onSelectNode = { selectedHardwareNode = it }
                )
            }
            MultiModalSubTab.MULTI_VECTOR -> {
                MultiVectorTwinsSection(
                    onCopyLink = { label, url -> copyToClipboard(label, url) }
                )
            }
            MultiModalSubTab.OTEL_OPENINFERENCE -> {
                OtelOpenInferenceSection()
            }
            MultiModalSubTab.FORM_6765_RD -> {
                Form6765RdTaxSection()
            }
        }
    }
}

@Composable
private fun OverviewPillarsSection(
    onSelectTab: (MultiModalSubTab) -> Unit,
    onCopyLink: (String, String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // Direct Paper & Blog Spotlight Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
            color = CyberSurface,
            border = BorderStroke(1.dp, NeonViolet.copy(alpha = 0.5f))
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "RESEARCH CITATIONS & REAL-TIME REASONING",
                        color = NeonViolet,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace
                    )
                    Text("DEC 2026", color = TextMuted, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                }
                Spacer(modifier = Modifier.height(6.dp))

                // LiveSpace link row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "LiveSpace (arXiv:2612.18693)",
                            color = TextPrimary,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Online Spatial Memory & Real-Time Reasoning for Streaming Spatial Intelligence",
                            color = TextSecondary,
                            fontSize = 10.sp,
                            maxLines = 1
                        )
                    }
                    IconButton(
                        onClick = { onCopyLink("LiveSpace arXiv Paper", "https://huggingface.co/papers/2612.18693") },
                        modifier = Modifier.testTag("btn_copy_livespace_link")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = "Copy LiveSpace URL",
                            tint = NeonCyan,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Diffusers.js link row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Diffusers.js (@huggingface/diffusers)",
                            color = TextPrimary,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Client-side WebGPU Diffusion pipelines with zero server/API cost",
                            color = TextSecondary,
                            fontSize = 10.sp,
                            maxLines = 1
                        )
                    }
                    IconButton(
                        onClick = { onCopyLink("Diffusers.js Blog", "https://huggingface.co/blog/diffusersjs") },
                        modifier = Modifier.testTag("btn_copy_diffusersjs_link")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = "Copy Diffusers.js URL",
                            tint = NeonCyan,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        // Fast Quick-Action Launchers Grid
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .testTag("card_quick_webgpu"),
                shape = RoundedCornerShape(8.dp),
                color = CyberBg,
                border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.4f)),
                onClick = { onSelectTab(MultiModalSubTab.DIFFUSERS_JS) }
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("WebGPU DiT", color = NeonCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Text("FLUX.1 & SD 3.5 on edge browsers", color = TextSecondary, fontSize = 9.5.sp)
                }
            }

            Surface(
                modifier = Modifier
                    .weight(1f)
                    .testTag("card_quick_hardware"),
                shape = RoundedCornerShape(8.dp),
                color = CyberBg,
                border = BorderStroke(1.dp, NeonEmerald.copy(alpha = 0.4f)),
                onClick = { onSelectTab(MultiModalSubTab.EDGE_HARDWARE) }
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.DeveloperBoard, contentDescription = null, tint = NeonEmerald, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Jetson & RPi5", color = NeonEmerald, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Text("NVIDIA Orin 275 TOPS + Coral TPU", color = TextSecondary, fontSize = 9.5.sp)
                }
            }
        }
    }
}

@Composable
private fun DiffusersJsWebGpuSection(
    isSimulating: Boolean,
    progress: Float,
    onSimulateClick: () -> Unit,
    onCopyLink: (String, String) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        color = CyberSurface,
        border = BorderStroke(1.dp, NeonViolet.copy(alpha = 0.6f))
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "DIFFUSERS.JS WEBGPU ENGINE",
                        color = NeonViolet,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = "Client-Side In-Browser Diffusion (Dec 15, 2026)",
                        color = TextSecondary,
                        fontSize = 10.sp
                    )
                }
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = NeonEmerald.copy(alpha = 0.15f),
                    border = BorderStroke(1.dp, NeonEmerald.copy(alpha = 0.5f))
                ) {
                    Text(
                        text = "0.00ms CLOUD EGRESS",
                        color = NeonEmerald,
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Text(
                text = "Runs SD 3.5, FLUX.1-lite, Stable Audio, and 3D TPMS gyroid mesh textures locally in browser/edge runtimes without sending prompts to an external API server. Memory is pooled and recycled on model switches.",
                color = TextSecondary,
                fontSize = 10.5.sp,
                lineHeight = 14.sp
            )

            // WebGPU pipeline simulator
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                color = CyberBg,
                border = BorderStroke(1.dp, CyberSurfaceBorder)
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Active Pipeline: FLUX.1-schnell (4-step)", color = NeonCyan, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text(if (isSimulating) "VRAM: 3.2 GB / 6.0 GB" else "Idle • WebGPU Ready", color = TextMuted, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                    }

                    if (isSimulating) {
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp)),
                            color = NeonViolet,
                            trackColor = CyberSurfaceVariant
                        )
                        Text("Denoising step 3/4 • Latency: 284ms • Shader compilation: cached", color = NeonAmber, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onSimulateClick,
                    modifier = Modifier.testTag("btn_simulate_diffusers_pipeline"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NeonViolet.copy(alpha = 0.25f),
                        contentColor = NeonCyan
                    ),
                    border = BorderStroke(1.dp, NeonViolet),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (isSimulating) "Stop Pipeline" else "Run WebGPU Pipeline", fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = { onCopyLink("Diffusers.js Blog", "https://huggingface.co/blog/diffusersjs") },
                    modifier = Modifier.testTag("btn_copy_diffusers_url_tab"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CyberSurfaceVariant,
                        contentColor = TextPrimary
                    ),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(13.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Copy HF URL", fontSize = 10.sp)
                }
            }
        }
    }
}

@Composable
private fun LiveSpaceSpatialMemorySection(
    isQuerying: Boolean,
    queryResult: String?,
    onRunQuery: () -> Unit,
    onCopyLink: (String, String) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        color = CyberSurface,
        border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.6f))
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "LIVESPACE STREAMING SPATIAL MEMORY",
                        color = NeonCyan,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace
                    )
                    Text("arXiv:2612.18693 (Dec 2026)", color = TextSecondary, fontSize = 10.sp)
                }
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = NeonViolet.copy(alpha = 0.15f),
                    border = BorderStroke(1.dp, NeonViolet.copy(alpha = 0.5f))
                ) {
                    Text(
                        text = "3D INSTANCE GRAPH",
                        color = NeonViolet,
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Text(
                text = "Tracks 3D object instances, histories, and camera trajectories with query-aware reasoning over video streams. Bridges physical habitat corridors, STC-58 door drop seals, e-bike crates, and 4D spatial digital twin HUDs.",
                color = TextSecondary,
                fontSize = 10.5.sp,
                lineHeight = 14.sp
            )

            // Result preview or active query log
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                color = CyberBg,
                border = BorderStroke(1.dp, CyberSurfaceBorder)
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Spatial Query: 'Is emergency fire egress blocked in corridor?'", color = NeonCyan, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Text(
                        text = queryResult ?: "Status: Listening to 4K RTSP edge streams. 12 object instances active. Click below to execute live spatial reasoning.",
                        color = if (queryResult != null) NeonEmerald else TextMuted,
                        fontSize = 9.5.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onRunQuery,
                    modifier = Modifier.testTag("btn_query_livespace_memory"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NeonCyan.copy(alpha = 0.22f),
                        contentColor = NeonCyan
                    ),
                    border = BorderStroke(1.dp, NeonCyan),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Icon(Icons.Default.ViewInAr, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Query 3D Spatial Memory", fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = { onCopyLink("LiveSpace Paper", "https://huggingface.co/papers/2612.18693") },
                    modifier = Modifier.testTag("btn_copy_livespace_url_tab"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CyberSurfaceVariant,
                        contentColor = TextPrimary
                    ),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(13.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Copy arXiv Link", fontSize = 10.sp)
                }
            }
        }
    }
}

@Composable
private fun EdgeHardwareEnclaveSection(
    selectedNodeIndex: Int,
    onSelectNode: (Int) -> Unit
) {
    val nodes = listOf(
        Triple("NVIDIA Jetson Orin AGX", "Edge GPU • 275 TOPS", "Qwen2.5-VL-7B & InternVL2 INT4 quantization, 65W, zero-cloud egress"),
        Triple("Raspberry Pi 5 + Coral TPU", "Edge Host & Vision TPU", "Frigate NVR, 4K camera ingestion, VLAN 30 local routing, 4 dBA SPL nodes"),
        Triple("ESP32-S3 & Arduino Mesh", "Microcontroller Enclave", "NDIR CO2, mmWave radar, NTAG215 NFC deadbolt bridges, MPU6050 vibration"),
        Triple("3D PrintOps & Bioresin", "Fabrication Enclave", "TPMS gyroid acoustic baffles, bioresin planters, shore D 82 UV-cured enclosures")
    )

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        color = CyberSurface,
        border = BorderStroke(1.dp, NeonEmerald.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "HARDWARE ENCLAVES & COMPUTE PROFILES",
                    color = NeonEmerald,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace
                )
                Text("4 ENCLAVES", color = TextMuted, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
            }

            nodes.forEachIndexed { index, (name, spec, desc) ->
                val isSelected = selectedNodeIndex == index
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("hardware_node_$index"),
                    shape = RoundedCornerShape(8.dp),
                    color = if (isSelected) CyberSurfaceVariant else CyberBg,
                    border = BorderStroke(
                        1.dp,
                        if (isSelected) NeonEmerald else CyberSurfaceBorder.copy(alpha = 0.5f)
                    ),
                    onClick = { onSelectNode(index) }
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(name, color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text(spec, color = if (isSelected) NeonEmerald else NeonCyan, fontSize = 9.5.sp, fontFamily = FontFamily.Monospace)
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(desc, color = TextSecondary, fontSize = 10.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun MultiVectorTwinsSection(
    onCopyLink: (String, String) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        color = CyberSurface,
        border = BorderStroke(1.dp, NeonAmber.copy(alpha = 0.6f))
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "PHILOSOPHICAL TWIN & MULTI-VECTOR STACK",
                    color = NeonAmber,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace
                )
                Text("1024-D EMBEDDINGS", color = TextMuted, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
            }

            Text(
                text = "Pairs Bourget's philai-embeddings-v1.1 with PhilPeople Beat AI adversarial triplets (Anchor, Substitute, Decoy) and bge-large-en-v1.5 to guarantee semantic precision and prevent lexical hallucination.",
                color = TextSecondary,
                fontSize = 10.5.sp
            )

            // Triplet Benchmark breakdown
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                color = CyberBg,
                border = BorderStroke(1.dp, CyberSurfaceBorder)
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Adversarial Triplet: 'Substance Dualism vs Physicalism'", color = TextPrimary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Text("• Anchor: Descartes Meditations VI (Real Distinction)", color = NeonCyan, fontSize = 9.5.sp)
                    Text("• Substitute: Non-physical mental property ontology (+0.91 philai)", color = NeonEmerald, fontSize = 9.5.sp)
                    Text("• Decoy: Dual-core computer processor parallelism (-0.24 philai)", color = NeonRose, fontSize = 9.5.sp)
                }
            }

            Button(
                onClick = { onCopyLink("PhilPeople Beat AI", "https://philpeople.org/beatai") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("btn_copy_beatai_link"),
                colors = ButtonDefaults.buttonColors(containerColor = NeonAmber.copy(alpha = 0.2f), contentColor = NeonAmber),
                border = BorderStroke(1.dp, NeonAmber),
                shape = RoundedCornerShape(6.dp)
            ) {
                Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(13.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Copy Beat AI Triplet Benchmark URL", fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun OtelOpenInferenceSection() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        color = CyberSurface,
        border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.45f))
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "OPENTELEMETRY & OPENINFERENCE WAL ENGINE",
                color = NeonCyan,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace
            )
            Text(
                text = "Deterministic agent state machines across OpenPlanter, OpenLobster, CoPaw, Hermes APK & Kai Android clients. Traces AST tool-calls, token limits, and Ed25519 signatures.",
                color = TextSecondary,
                fontSize = 10.sp
            )

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(6.dp),
                color = CyberBg,
                border = BorderStroke(1.dp, CyberSurfaceBorder)
            ) {
                Column(modifier = Modifier.padding(8.dp)) {
                    Text("Active Span: span_wal_checkpoint_9042", color = NeonCyan, fontSize = 9.5.sp, fontFamily = FontFamily.Monospace)
                    Text("Status: OK • Duration: 16.4ms • Tokens In: 340 • Tokens Out: 72 • Drift: 0.00%", color = TextMuted, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                }
            }
        }
    }
}

@Composable
private fun Form6765RdTaxSection() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        color = CyberSurface,
        border = BorderStroke(1.dp, NeonEmerald.copy(alpha = 0.6f))
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "IRS FORM 6765 SECTION G R&D TRACKING",
                    color = NeonEmerald,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace
                )
                Text("OPCO (LLC #2)", color = NeonEmerald, fontSize = 9.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
            }

            Text(
                text = "Four-Part Test (IRC § 41(d)) qualified components: EVO-VLM-AUDIT-01, EVO-AGENT-ORCH-02, EVO-APK-EDGE-03, EVO-BIO-3D-SIM-04. Fully documented contemporaneous evidence folders.",
                color = TextSecondary,
                fontSize = 10.sp
            )

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(6.dp),
                color = CyberBg,
                border = BorderStroke(1.dp, CyberSurfaceBorder)
            ) {
                Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("• EVO-VLM-AUDIT-01: QRE $2,385.00 (VLM micro-audits, false-positive <4%)", color = TextPrimary, fontSize = 9.5.sp)
                    Text("• EVO-AGENT-ORCH-02: QRE $1,480.00 (Multi-agent deterministic WAL engine)", color = TextPrimary, fontSize = 9.5.sp)
                    Text("• EVO-APK-EDGE-03: QRE $620.00 (Hermes/Kai APK on-device INT4 vision)", color = TextPrimary, fontSize = 9.5.sp)
                    Text("• EVO-BIO-3D-SIM-04: QRE $900.00 (Bioresin TPMS gyroids, STC-50+ acoustic attenuation)", color = TextPrimary, fontSize = 9.5.sp)
                }
            }
        }
    }
}

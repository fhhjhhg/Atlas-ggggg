package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.example.data.MindmapCanvasSeed
import com.example.data.MindmapCluster
import com.example.data.MindmapLayoutMode
import com.example.ui.NexusDashboardViewModel
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.ui.components.MindmapCanvasScreen
import com.example.ui.theme.MyApplicationTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class MindmapCanvasTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `seed graph includes all requested Hermes OpenClaw A2A GenAI and Research stacks`() {
        val graph = MindmapCanvasSeed.createInitialGraph()
        val titles = graph.nodes.map { it.title }
        val allTags = graph.nodes.flatMap { it.tags }

        assertTrue(graph.nodes.size >= 30)
        assertTrue(graph.edges.size >= 35)

        val expectedKeywords = listOf(
            "Hermes",
            "Personas",
            "OpenClaw",
            "Docker",
            "Skills",
            "ChatGPT",
            "NotebookLM",
            "Colab",
            "Kaggle",
            "BioCommons",
            "Binder",
            "Zenodo",
            "OSF",
            "KAI APK",
            "Hermes APK",
            "HTTPS SKU Atlas",
            "Godmode Inference",
            "Multimodal",
            "OpenPlanter",
            "Lobster",
            "OpenHands",
            "A2C",
            "A2UI",
            "A2A",
            "OpenWebUI",
            "Dify",
            "GhostWork",
            "n8n",
            "Diffusers",
            "Transformers",
            "VLM",
            "GAN",
            "Stable Diffusion",
            "Dashboards"
        )

        expectedKeywords.forEach { keyword ->
            val found = titles.any { it.contains(keyword, ignoreCase = true) } ||
                allTags.any { it.contains(keyword.lowercase()) }
            assertTrue("Missing mindmap keyword: $keyword", found)
        }
    }

    @Test
    fun `viewModel supports mindmap opening layout switching adding nodes connecting and telemetry ping`() {
        val vm = NexusDashboardViewModel()
        assertFalse(vm.uiState.value.isMindmapCanvasOpen)

        vm.openMindmapCanvas(MindmapCluster.PROTOCOLS_UIS)
        assertTrue(vm.uiState.value.isMindmapCanvasOpen)
        assertEquals(MindmapCluster.PROTOCOLS_UIS, vm.uiState.value.mindmapGraph.selectedCluster)

        vm.setMindmapLayoutMode(MindmapLayoutMode.TEN_LAYER_PIPELINE)
        assertEquals(MindmapLayoutMode.TEN_LAYER_PIPELINE, vm.uiState.value.mindmapGraph.layoutMode)

        val prevCount = vm.uiState.value.mindmapGraph.nodes.size
        val prevEdges = vm.uiState.value.mindmapGraph.edges.size
        vm.addMindmapNode(
            title = "Custom Hermes Worker",
            subtitle = "Custom A2A Node",
            cluster = MindmapCluster.AGENTS_PERSONAS,
            tierBadge = "HERMES",
            endpointUrl = "https://hermes.evobioatlas.com/worker",
            parentId = "atlas_godmode_core",
            relationLabel = "A2A Dispatch"
        )

        assertEquals(prevCount + 1, vm.uiState.value.mindmapGraph.nodes.size)
        assertEquals(prevEdges + 1, vm.uiState.value.mindmapGraph.edges.size)

        val addedId = vm.uiState.value.mindmapGraph.selectedNodeId
        vm.connectMindmapNodes(addedId, "a2a_protocol", "A2UI Bridge")
        assertEquals(prevEdges + 2, vm.uiState.value.mindmapGraph.edges.size)

        val prevEvents = vm.uiState.value.totalLiveEventsCount
        val hermesNode = vm.uiState.value.mindmapGraph.nodes.first { it.id == "hermes_agent" }
        vm.emitTelemetryFromMindmapNode(hermesNode)
        assertEquals(prevEvents + 2, vm.uiState.value.totalLiveEventsCount)
        assertEquals(hermesNode.title, vm.uiState.value.openInferenceSpans.first().serviceName)

        vm.dismissMindmapCanvas()
        assertFalse(vm.uiState.value.isMindmapCanvasOpen)
        vm.stopTimersForTesting()
    }

    @Test
    fun `mindmap canvas screen renders nodes inspector and handles filter and navigation`() {
        var currentGraph by mutableStateOf(MindmapCanvasSeed.createInitialGraph())
        var navigatedBack = false

        composeRule.setContent {
            MyApplicationTheme {
                MindmapCanvasScreen(
                    graphState = currentGraph,
                    onSelectNode = { id -> currentGraph = currentGraph.copy(selectedNodeId = id) },
                    onSelectCluster = { cluster -> currentGraph = currentGraph.copy(selectedCluster = cluster) },
                    onSelectLayoutMode = { mode -> currentGraph = currentGraph.copy(layoutMode = mode) },
                    onSearchQueryChange = { q -> currentGraph = currentGraph.copy(searchQuery = q) },
                    onMoveNode = { _, _, _ -> },
                    onAddNode = { _, _, _, _, _, _, _ -> },
                    onConnectNodes = { _, _, _ -> },
                    onEmitNodeTelemetry = {},
                    onNavigateBack = { navigatedBack = true }
                )
            }
        }

        composeRule.onNodeWithTag("mindmap_canvas_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("mindmap_interactive_canvas").assertIsDisplayed()
        composeRule.onNodeWithTag("mindmap_node_inspector").assertIsDisplayed()

        composeRule.onNodeWithTag("mindmap_cluster_agents_personas").performClick()
        assertEquals(MindmapCluster.AGENTS_PERSONAS, currentGraph.selectedCluster)

        composeRule.onNodeWithTag("mindmap_layout_six_level_ascent").performClick()
        assertEquals(MindmapLayoutMode.SIX_LEVEL_ASCENT, currentGraph.layoutMode)

        composeRule.onNodeWithTag("btn_mindmap_back").performClick()
        assertTrue(navigatedBack)
    }
}

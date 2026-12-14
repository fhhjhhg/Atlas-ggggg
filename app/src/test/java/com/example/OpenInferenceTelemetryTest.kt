package com.example

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.test.core.app.ApplicationProvider
import com.example.data.OpenInferenceSpanKind
import com.example.telemetry.OpenInferenceTelemetryManager
import com.example.ui.components.OpenInferenceCollectorCard
import com.example.ui.theme.MyApplicationTheme
import io.opentelemetry.api.common.AttributeKey
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class OpenInferenceTelemetryTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun openInferenceTelemetryManager_emitsRealOtelSpansWithOpenInferenceAttributes() {
        val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()
        OpenInferenceTelemetryManager.initialize(ctx)

        val stateBefore = OpenInferenceTelemetryManager.runtimeState.value
        assertTrue(stateBefore.isInitialized)
        assertTrue(stateBefore.schemaAssetLoaded)

        val emitted = OpenInferenceTelemetryManager.recordOpenInferenceSpan(
            spanKind = OpenInferenceSpanKind.LLM,
            serviceName = "evo-one-endpoint-brain",
            modelName = "gemini-3.8-flash",
            promptTokens = 420,
            completionTokens = 160,
            costUsd = 0.02,
            latencyMs = 28,
            isLocalFallback = false
        )

        assertTrue(emitted.spanId.startsWith("sp_"))
        assertTrue(emitted.traceId.startsWith("tr_"))
        assertEquals("OTEL_OK", emitted.status)

        val captured = OpenInferenceTelemetryManager.getCapturedSpanData()
        assertTrue(captured.isNotEmpty())
        val latest = captured.first()
        assertEquals("LLM", latest.attributes.get(AttributeKey.stringKey("openinference.span.kind")))
        assertEquals("gemini-3.8-flash", latest.attributes.get(AttributeKey.stringKey("llm.model_name")))
        assertEquals(420L, latest.attributes.get(AttributeKey.longKey("llm.token_count.prompt")))
        assertEquals(160L, latest.attributes.get(AttributeKey.longKey("llm.token_count.completion")))
        assertTrue(OpenInferenceTelemetryManager.flushSpans())
    }

    @Test
    fun openInferenceCollectorCard_updatesEndpointAndExportsStateInUi() {
        val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()
        OpenInferenceTelemetryManager.initialize(ctx)

        composeTestRule.setContent {
            MyApplicationTheme {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    OpenInferenceCollectorCard()
                }
            }
        }

        composeTestRule.onNodeWithTag("openinference_otel_sdk_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("input_otlp_endpoint")
            .performScrollTo()
            .performTextReplacement("http://127.0.0.1:6006/v1/traces")
        composeTestRule.onNodeWithTag("btn_apply_otlp_endpoint").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        assertEquals(
            "http://127.0.0.1:6006/v1/traces",
            OpenInferenceTelemetryManager.runtimeState.value.otlpEndpoint
        )

        composeTestRule.onNodeWithTag("switch_otlp_export_enabled").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertTrue(OpenInferenceTelemetryManager.runtimeState.value.isOtlpExportEnabled)
        // Reset export toggle so background worker does not linger after test
        OpenInferenceTelemetryManager.updateCollectorConfig("http://127.0.0.1:4318/v1/traces", false)
    }
}

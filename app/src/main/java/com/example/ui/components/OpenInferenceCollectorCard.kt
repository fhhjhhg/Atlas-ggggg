package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.telemetry.OpenInferenceTelemetryManager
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

@Composable
fun OpenInferenceCollectorCard(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val runtime by OpenInferenceTelemetryManager.runtimeState.collectAsStateWithLifecycle()
    var endpointInput by remember(runtime.otlpEndpoint) { mutableStateOf(runtime.otlpEndpoint) }

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = CyberBg,
        border = BorderStroke(1.dp, NeonViolet.copy(alpha = 0.5f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("openinference_otel_sdk_card")
    ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "OPENTELEMETRY SDK 1.38 + OPENINFERENCE",
                        color = NeonCyan,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        text = "Captured Spans: ${runtime.exportedSpansCount} • Last Flush: ${runtime.lastExportTimestamp} • Schema JSON: ${if (runtime.schemaAssetLoaded) "Loaded" else "Fallback"}",
                        color = NeonEmerald,
                        fontSize = 9.5.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
                Switch(
                    checked = runtime.isOtlpExportEnabled,
                    onCheckedChange = { enabled ->
                        OpenInferenceTelemetryManager.updateCollectorConfig(endpointInput, enabled)
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.Black,
                        checkedTrackColor = NeonEmerald
                    ),
                    modifier = Modifier.testTag("switch_otlp_export_enabled")
                )
            }

            OutlinedTextField(
                value = endpointInput,
                onValueChange = { endpointInput = it },
                label = { Text("OTLP HTTP Traces Collector (Phoenix / Langfuse)", fontSize = 10.sp) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = NeonCyan,
                    unfocusedBorderColor = CyberSurfaceBorder,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_otlp_endpoint")
            )

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Button(
                    onClick = {
                        OpenInferenceTelemetryManager.updateCollectorConfig(endpointInput, runtime.isOtlpExportEnabled)
                        Toast.makeText(context, "OTLP collector endpoint updated", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonViolet, contentColor = Color.White),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("btn_apply_otlp_endpoint")
                ) {
                    Text("Save Endpoint", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = {
                        val ok = OpenInferenceTelemetryManager.flushSpans()
                        Toast.makeText(
                            context,
                            if (ok) "OTel BatchSpanProcessor flushed" else "Buffered locally (collector unreachable)",
                            Toast.LENGTH_SHORT
                        ).show()
                    },
                    border = BorderStroke(1.dp, NeonCyan),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("btn_flush_otel_spans")
                ) {
                    Icon(Icons.Default.Sensors, contentDescription = "Flush OpenTelemetry spans", tint = NeonCyan, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Flush", color = NeonCyan, fontSize = 10.sp)
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedButton(
                    onClick = {
                        copyText(context, "telemetry.py", OpenInferenceTelemetryManager.BACKEND_PYTHON_TELEMETRY_PY)
                    },
                    border = BorderStroke(1.dp, CyberSurfaceBorder),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("btn_copy_telemetry_py")
                ) {
                    Icon(Icons.Default.ContentCopy, contentDescription = "Copy FastAPI DSPy telemetry.py", tint = NeonAmber, modifier = Modifier.size(13.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("telemetry.py", color = TextPrimary, fontSize = 9.5.sp, fontFamily = FontFamily.Monospace)
                }
                OutlinedButton(
                    onClick = {
                        copyText(context, "docker-compose.yml", OpenInferenceTelemetryManager.DOCKER_COMPOSE_PHOENIX_YML)
                    },
                    border = BorderStroke(1.dp, CyberSurfaceBorder),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("btn_copy_phoenix_compose")
                ) {
                    Icon(Icons.Default.ContentCopy, contentDescription = "Copy Arize Phoenix docker-compose", tint = NeonCyan, modifier = Modifier.size(13.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Phoenix Compose", color = TextPrimary, fontSize = 9.5.sp, fontFamily = FontFamily.Monospace)
                }
            }
        }
    }
}

private fun copyText(context: Context, label: String, text: String) {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    cm?.setPrimaryClip(ClipData.newPlainText(label, text))
    Toast.makeText(context, "Copied $label blueprint", Toast.LENGTH_SHORT).show()
}

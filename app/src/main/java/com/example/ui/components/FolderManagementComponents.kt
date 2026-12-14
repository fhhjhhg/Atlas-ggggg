package com.example.ui.components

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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DashboardWidget
import com.example.data.WidgetFolder
import com.example.ui.theme.CyberSurface
import com.example.ui.theme.CyberSurfaceBorder
import com.example.ui.theme.CyberSurfaceVariant
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun FolderManagementBar(
    folders: List<WidgetFolder>,
    selectedFolderId: String?,
    onSelectFolder: (String?) -> Unit,
    onOpenCreateFolder: () -> Unit,
    onDeleteFolder: (String) -> Unit,
    onCreateFolderBoundsChanged: (Rect) -> Unit = {},
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "FOLDERS:",
            color = TextSecondary,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace
        )

        // All View Chip
        val isAllSelected = selectedFolderId == null
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = if (isAllSelected) NeonCyan.copy(alpha = 0.2f) else CyberSurface,
            border = BorderStroke(1.dp, if (isAllSelected) NeonCyan else CyberSurfaceBorder),
            modifier = Modifier
                .clickable { onSelectFolder(null) }
                .testTag("folder_chip_all")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (isAllSelected) Icons.Default.FolderOpen else Icons.Default.Folder,
                    contentDescription = "All folders",
                    tint = if (isAllSelected) NeonCyan else TextSecondary,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = "All Views",
                    color = if (isAllSelected) NeonCyan else TextSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // User & Preset Folders
        folders.forEach { folder ->
            val isSelected = selectedFolderId == folder.id
            val folderColor = remember(folder.colorHex) {
                runCatching { Color(android.graphics.Color.parseColor(folder.colorHex)) }.getOrDefault(NeonCyan)
            }

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = if (isSelected) folderColor.copy(alpha = 0.2f) else CyberSurface,
                border = BorderStroke(1.dp, if (isSelected) folderColor else CyberSurfaceBorder),
                modifier = Modifier
                    .clickable { onSelectFolder(if (isSelected) null else folder.id) }
                    .testTag("folder_chip_${folder.id}")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(folderColor)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "${folder.name} (${folder.widgetIds.size})",
                        color = if (isSelected) folderColor else TextPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (!folder.id.startsWith("folder_executive") &&
                        !folder.id.startsWith("folder_intelligence") &&
                        !folder.id.startsWith("folder_devops")
                    ) {
                        Spacer(modifier = Modifier.width(4.dp))
                        IconButton(
                            onClick = { onDeleteFolder(folder.id) },
                            modifier = Modifier
                                .size(18.dp)
                                .testTag("delete_folder_${folder.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Delete folder ${folder.name}",
                                tint = TextMuted,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }
                }
            }
        }

        // + Create Folder Button (Spotlight Target for Coach-Mark Step 2)
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = NeonEmerald.copy(alpha = 0.16f),
            border = BorderStroke(1.dp, NeonEmerald.copy(alpha = 0.55f)),
            modifier = Modifier
                .onGloballyPositioned { coords ->
                    onCreateFolderBoundsChanged(coords.boundsInRoot())
                }
                .clickable(onClick = onOpenCreateFolder)
                .testTag("btn_create_folder")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Create new folder",
                    tint = NeonEmerald,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "New Folder",
                    color = NeonEmerald,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun CreateFolderDialog(
    widgets: List<DashboardWidget>,
    onCreateFolder: (
        name: String,
        colorHex: String,
        widgetIds: List<String>,
        category: String,
        tags: List<String>,
        budgetCostUsd: Double,
        externalUrl: String
    ) -> Unit,
    onDismiss: () -> Unit
) {
    var folderName by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("DIGITAL_TWIN") }
    var tagsText by remember { mutableStateOf("custom, twin, telemetry") }
    var budgetText by remember { mutableStateOf("30.00") }
    var urlText by remember { mutableStateOf("https://dashmetric.yourcompany.com/folder") }
    var selectedColorHex by remember { mutableStateOf("#00F0FF") }
    val selectedWidgetIds = remember {
        mutableStateListOf<String>().apply {
            widgets.take(3).forEach { add(it.id) }
        }
    }

    val colorChoices = listOf("#00F0FF", "#00FFA3", "#BD00FF", "#FFB800", "#FF3B6B")

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CyberSurface,
        title = {
            Text(
                text = "Create Workspace Folder",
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
                    value = folderName,
                    onValueChange = { folderName = it },
                    label = { Text("Folder Name") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_folder_name")
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = category,
                        onValueChange = { category = it },
                        label = { Text("Category") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = budgetText,
                        onValueChange = { budgetText = it },
                        label = { Text("Budget ($)") },
                        singleLine = true,
                        modifier = Modifier.weight(0.75f)
                    )
                }
                OutlinedTextField(
                    value = tagsText,
                    onValueChange = { tagsText = it },
                    label = { Text("Tags (comma-separated)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = urlText,
                    onValueChange = { urlText = it },
                    label = { Text("External Link / Docs URL") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Folder Accent Color", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    colorChoices.forEach { hex ->
                        val color = Color(android.graphics.Color.parseColor(hex))
                        val isSelected = selectedColorHex == hex
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(color)
                                .border(
                                    width = if (isSelected) 2.dp else 0.dp,
                                    color = if (isSelected) Color.White else Color.Transparent,
                                    shape = CircleShape
                                )
                                .clickable { selectedColorHex = hex }
                        )
                    }
                }

                Text("Assign Widgets (${selectedWidgetIds.size} selected)", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 170.dp)
                        .verticalScroll(rememberScrollState())
                        .clip(RoundedCornerShape(8.dp))
                        .background(CyberSurfaceVariant)
                        .padding(6.dp)
                ) {
                    widgets.forEach { widget ->
                        val checked = widget.id in selectedWidgetIds
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (checked) selectedWidgetIds.remove(widget.id)
                                    else selectedWidgetIds.add(widget.id)
                                }
                                .padding(vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = checked,
                                onCheckedChange = {
                                    if (it) {
                                        if (widget.id !in selectedWidgetIds) selectedWidgetIds.add(widget.id)
                                    } else {
                                        selectedWidgetIds.remove(widget.id)
                                    }
                                }
                            )
                            Text(
                                text = widget.title,
                                color = TextPrimary,
                                fontSize = 11.sp,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val tags = tagsText.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                    val budget = budgetText.toDoubleOrNull() ?: 0.0
                    onCreateFolder(
                        folderName,
                        selectedColorHex,
                        selectedWidgetIds.toList(),
                        category,
                        tags,
                        budget,
                        urlText
                    )
                },
                enabled = folderName.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = NeonEmerald, contentColor = Color.Black),
                modifier = Modifier.testTag("confirm_create_folder_button")
            ) {
                Text("Create Folder", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextMuted)
            }
        }
    )
}

package net.jurirariyo.finalcompsweb.bookmarks

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp

@Composable
fun AddBookmarkDialog(
    initialTitle: String,
    initialUrl: String,
    initialTag: String?,
    availableTags: List<Tag>,
    onDismissRequest: () -> Unit,
    onConfirm: (title: String, url: String, tag: String) -> Unit
) {
    var title by remember { mutableStateOf(initialTitle) }
    var url by remember { mutableStateOf(initialUrl) }
    var tagName by remember { mutableStateOf(initialTag?: availableTags.firstOrNull()?.name ?: "") }
    var isDropdownExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismissRequest,
        title = { Text("Add Bookmark") },
        text = {
            Column {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title") },
                    singleLine = true
                )
                Spacer(Modifier.height(16.dp))
                OutlinedTextField(
                    value = url,
                    onValueChange = { url = it },
                    label = { Text("URL") },
                    singleLine = true
                )
                Spacer(Modifier.height(16.dp))
                // Tag selection field
                Box {
                    OutlinedTextField(
                        value = tagName,
                        onValueChange = { tagName = it },
                        label = { Text("Tag") },
                        trailingIcon = {
                            Icon(
                                Icons.Default.ArrowDropDown,
                                "Select Tag",
                                Modifier.clickable { isDropdownExpanded = true }
                            )
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                    DropdownMenu(
                        expanded = isDropdownExpanded,
                        onDismissRequest = { isDropdownExpanded = false },
                    ) {
                        availableTags.forEach { tag ->
                            DropdownMenuItem(
                                leadingIcon = {
                                    Box(Modifier
                                        .size(12.dp)
                                        .clip(CircleShape)
                                        .background(tag.color)
                                    ) },
                                text = { Text(tag.name) },
                                onClick = {
                                    tagName = tag.name
                                    isDropdownExpanded = false
                                }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    // Ensure a tag is provided, default to "General" if empty
                    val finalTag = tagName.takeIf { it.isNotBlank() } ?: "General"
                    onConfirm(title, url, finalTag)
                },
                enabled = title.isNotBlank() && url.isNotBlank()
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismissRequest) { Text("Cancel") }
        }
    )
}

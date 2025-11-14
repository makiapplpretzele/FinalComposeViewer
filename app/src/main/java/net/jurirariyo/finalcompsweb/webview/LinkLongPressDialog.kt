package net.jurirariyo.finalcompsweb.webview

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

@Composable
fun LinkLongPressDialog(
    url: String,
    onDismissRequest: () -> Unit,
    bookmarkEnabled: Boolean = true,
    copyEnabled: Boolean = true,
    onOpenLink: () -> Unit,
    onCopyLink: () -> Unit,
    onBookmarkLink: () -> Unit,
    onShareLink: () -> Unit,
    onSaveLink: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismissRequest,
        title = {
            Text(
                text = url,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        text = {
            Column {
                HorizontalDivider()
                ListItem(
                    leadingContent = { Icon(Icons.AutoMirrored.Default.OpenInNew, "Open in new tab") },
                    headlineContent = { Text("Open in new tab") },
                    modifier = Modifier.clickable {
                        onOpenLink()
                        onDismissRequest()
                    }
                )
                if(copyEnabled) {
                    ListItem(
                        leadingContent = { Icon(Icons.Default.ContentCopy, "Copy URL") },
                        headlineContent = { Text("Copy link address") },
                        modifier = Modifier.clickable {
                            onCopyLink()
                            onDismissRequest()
                        }
                    )
                }
                ListItem(
                    leadingContent = { Icon(Icons.Default.Download, "Save") },
                    headlineContent = { Text("Save") },
                    modifier = Modifier.clickable {
                        onSaveLink()
                        onDismissRequest()
                    }
                )
                if(bookmarkEnabled) {
                    ListItem(
                        leadingContent = { Icon(Icons.Default.Bookmark, "Bookmark") },
                        headlineContent = { Text("Bookmark") },
                        modifier = Modifier.clickable {
                            onBookmarkLink()
                            onDismissRequest()
                        }
                    )
                }
                ListItem(
                    leadingContent = { Icon(Icons.Default.Share, "Share") },
                    headlineContent = { Text("Share") },
                    modifier = Modifier.clickable {
                        onShareLink()
                        onDismissRequest()
                    }
                )
            }
        },
        confirmButton = { /* No confirm button needed for this style of dialog */ }
    )
}
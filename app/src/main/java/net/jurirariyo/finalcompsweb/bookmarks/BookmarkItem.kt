package net.jurirariyo.finalcompsweb.bookmarks

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

// Small, separated composable for a single bookmark item
@Composable
fun BookmarkItem(
    bookmark: Bookmark,
    tagColor: Color,
    onClicked: (Bookmark) -> Unit,
    onDelete: (Bookmark) -> Unit,
    onEdit: (Bookmark) -> Unit
) {
    ListItem(
        headlineContent = { Text(bookmark.title) },
        supportingContent = { Text(bookmark.url, maxLines = 1) },
        leadingContent = {
            Box(Modifier
                .size(12.dp)
                .clip(CircleShape)
                .background(tagColor))
        },
        trailingContent = {
            Row(verticalAlignment = Alignment.CenterVertically ) {
                IconButton(onClick = { onEdit(bookmark) }) {
                    Icon(Icons.Default.Edit, contentDescription = "Edit Bookmark")
                }
                Spacer(Modifier.width(5.dp))
                IconButton(onClick = { onDelete(bookmark) }) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete Bookmark")
                }
            }
        },
        modifier = Modifier.clickable { onClicked(bookmark) }
    )
}

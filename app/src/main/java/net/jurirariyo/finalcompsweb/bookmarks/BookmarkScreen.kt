package net.jurirariyo.finalcompsweb.bookmarks


import android.widget.Toast
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import net.jurirariyo.finalcompsweb.utils.GeneralConstants.GENERAL_TAG_NAME

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun BookmarkScreen(
    bookmarks: List<Bookmark>,
    tags: List<Tag>,
    // ADD: Pass the selectedTag state from the parent
    selectedTag: Tag?,
    onBookmarkClicked: (Bookmark) -> Unit,
    onEditBookmark: (Bookmark) -> Unit,
    onDeleteBookmark: (Bookmark) -> Unit,
    onSelectTag: (Tag?) -> Unit,
    onImportClicked: () -> Unit,
    onExportClicked: () -> Unit
) {
    // FIXED: Filter bookmarks based on the `selectedTag` object passed from the parent.
    val filteredBookmarks = remember(selectedTag) {
        if (selectedTag == null) bookmarks else bookmarks.filter { it.tag == selectedTag.name }
    }

    val tagColorMap = remember(tags) { tags.associate { it.name to it.color } }

    Column {
        // Tag filter chips
        LazyRow(
            modifier = Modifier.padding(vertical = 8.dp),
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // FIXED: Add a dedicated chip for the "All" filter state
            item {
                FilterChip(
                    selected = selectedTag == null,
                    onClick = { onSelectTag(null) },
                    label = { Text("All") }
                )
            }

            // TODO: MAKE A NO TAG BOOKMARK
            // HIDE "General" as ALL already exists
            items(tags.filter { it.name != GENERAL_TAG_NAME }, key = { it.name }) { tag ->
                val context = LocalContext.current

                FilterChip(
                    // FIXED: Compare with the tag object's name
                    selected = selectedTag?.name == tag.name,
                    label = { Text(tag.name) },
                    onClick = {
                        // Pass the entire tag object up to the parent
                        onSelectTag(tag)
                    },
                    leadingIcon = {
                        Box(
                            Modifier
                                .size(8.dp)
                                .background(tag.color, CircleShape)
                        )
                    }
                )
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.Center
        ) {
            Button(onClick = onImportClicked) { Text("Import") }
            Spacer(Modifier.width(16.dp))
            Button(onClick = onExportClicked) { Text("Export") }
        }
        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

        // List of bookmarks
        LazyColumn(modifier = Modifier.fillMaxWidth()) {
            items(filteredBookmarks, key = { it.url }) { bookmark ->
                val color = tagColorMap[bookmark.tag] ?: MaterialTheme.colorScheme.secondary
                BookmarkItem(bookmark, color, onBookmarkClicked, onDeleteBookmark, onEditBookmark)
            }
        }
    }
}

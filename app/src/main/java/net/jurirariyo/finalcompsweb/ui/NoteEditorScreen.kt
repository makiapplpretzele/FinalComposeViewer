package net.jurirariyo.finalcompsweb.ui

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteEditorScreen(
    initialText: String,
    initialBackground: ProceduralBackground?,
    initialTextSize: Float, // ADDED: Receive the initial text size
    onSelectedBackground: (ProceduralBackground) -> Unit,
    onTextChange: (String) -> Unit,
    onTextSizeChange: (Float) -> Unit // ADDED: Callback to report text size changes
) {
    // This composable no longer has its own Scaffold.
    // The state for text and text size is now managed by the caller.
    val painters = rememberPaintersForBackgrounds()
    val density = LocalDensity.current
    val backgrounds = remember(painters, density) { ProceduralBackgrounds.all(painters, density) }
    val selectedBackground = initialBackground ?: backgrounds.first()

    // REMOVED: This redundant `if` block is no longer needed.
    // The `selectedBackground` variable above handles the initialization correctly.

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        OutlinedTextField(
            value = initialText,
            onValueChange = onTextChange, // Directly use the callback
            label = { Text("Note Text (Markdown supported)") },
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        )

        Spacer(modifier = Modifier.height(24.dp))

        // --- NEW: Text Size Slider ---
        Text(
            text = "Text Size: ${initialTextSize.roundToInt()}",
            style = MaterialTheme.typography.titleMedium
        )
        Slider(
            value = initialTextSize,
            onValueChange = onTextSizeChange, // Report changes up to MainScreen
            valueRange = 24f..72f, // Define a min and max font size
            steps = 8 // Create discrete steps for the slider
        )
        // --- END OF NEW FEATURE ---

        Spacer(modifier = Modifier.height(16.dp))
        Text("Choose Background", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(backgrounds, key = { it.id }) { background ->
                val isSelected = background.id == selectedBackground.id

                val thumbnailBitmap = remember(background.id) {
                    Bitmap.createBitmap(128, 128, Bitmap.Config.ARGB_8888)
                }

                Canvas(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .border(
                            BorderStroke(
                                width = if (isSelected) 3.dp else 0.dp,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent
                            ),
                            CircleShape
                        )
                        .clickable { onSelectedBackground(background) }
                ) {
                    val canvas = drawContext.canvas.nativeCanvas
                    val painter = when (background.id) {
                        "quote" -> painters.getOrNull(0)
                        else -> null
                    }
                    background.draw(thumbnailBitmap, canvas, painter, density)
                }
            }
        }
    }
}

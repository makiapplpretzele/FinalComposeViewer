package net.jurirariyo.finalcompsweb.bookmarks

import androidx.compose.ui.graphics.Color
import kotlin.random.Random

// Represents a single bookmark
data class Bookmark(
    val title: String,
    val url: String,
    val tag: String
)

// Represents a Tag with a color
data class Tag(
    val name: String,
    // Store color as a hex string for easy serialization (e.g., in JSON or a database)
    val colorHex: String
) {
    // Computed property to get the Jetpack Compose Color
    val color: Color
        get() = Color(android.graphics.Color.parseColor(colorHex))

    companion object {
        // Generates a new Tag with a random, pleasant color
        fun newTag(name: String): Tag {
            val random = Random.Default
            // Generate a color with decent saturation and brightness
            val hsv = floatArrayOf(
                random.nextFloat() * 360, // Hue
                random.nextFloat() * 0.5f + 0.5f, // Saturation (0.5 to 1.0)
                random.nextFloat() * 0.3f + 0.7f  // Value/Brightness (0.7 to 1.0)
            )
            val colorInt = android.graphics.Color.HSVToColor(hsv)
            return Tag(name, String.format("#%06X", 0xFFFFFF and colorInt))
        }
    }
}

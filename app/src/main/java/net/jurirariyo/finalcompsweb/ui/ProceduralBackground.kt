package net.jurirariyo.finalcompsweb.ui

import android.graphics.Bitmap
import android.graphics.Canvas // Use the native Canvas throughout
import android.graphics.LinearGradient // Correct import for the Paint shader
import android.graphics.Paint
import android.graphics.Shader
import android.graphics.Color as AndroidColor
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.runtime.Composable
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas as ComposeCanvas // Alias for clarity
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import kotlin.random.Random

// Data class to represent our procedural backgrounds
data class ProceduralBackground(
    val id: String,
    val name: String,
    val darkOnLight: Boolean = true, // Does this background need dark text?
    // The draw lambda now consistently accepts the native android.graphics.Canvas
    val draw: (Bitmap, Canvas, Painter?, Density) -> Unit
)

// A composable function that will provide the list of painters we need.
@Composable
fun rememberPaintersForBackgrounds(): List<Painter> {
    return listOf(
        rememberVectorPainter(image = Icons.Default.FormatQuote)
    )
}

object ProceduralBackgrounds {

    fun get(id: String, painters: List<Painter>, density: Density): ProceduralBackground? {
        return all(painters, density).find { it.id == id }
    }

    // `all()` now requires the list of painters and a Density object.
    fun all(painters: List<Painter>, density: Density): List<ProceduralBackground> {
        return listOf(
            ProceduralBackground(
                id = "quote",
                name = "Quote",
                draw = { bitmap, nativeCanvas, painter, canvasDensity ->
                    nativeCanvas.drawColor(AndroidColor.rgb(220, 220, 220)) // Light grey
                    if (painter != null) {
                        val drawScope = CanvasDrawScope()
                        val composeCanvas = ComposeCanvas(nativeCanvas) // Correctly wrap the native canvas
                        val canvasSize = Size(bitmap.width.toFloat(), bitmap.height.toFloat())

                        drawScope.draw(canvasDensity, LayoutDirection.Ltr, composeCanvas, canvasSize) {
                            translate(
                                left = (canvasSize.width - painter.intrinsicSize.width) / 2f,
                                top = (canvasSize.height - painter.intrinsicSize.height) / 2f
                            ) {
                                with(painter) {
                                    draw(size = painter.intrinsicSize, alpha = 0.1f)
                                }
                            }
                        }
                    }
                }
            ),
            ProceduralBackground(
                id = "stripes",
                name = "Stripes",
                darkOnLight = false,
                draw = { _, nativeCanvas, _, _ -> // This pattern uses the native canvas directly
                    nativeCanvas.drawColor(AndroidColor.rgb(40, 40, 60)) // Dark blue
                    val paint = Paint().apply {
                        color = AndroidColor.argb(30, 255, 255, 255) // Faint white
                        strokeWidth = 60f
                    }
                    for (i in -nativeCanvas.height..nativeCanvas.width step 120) {
                        nativeCanvas.drawLine(i.toFloat(), nativeCanvas.height.toFloat(), (i + nativeCanvas.height).toFloat(), 0f, paint)
                    }
                }
            ),
            ProceduralBackground(
                id = "polka_dot",
                name = "Dots",
                draw = { _, nativeCanvas, _, _ -> // This pattern uses the native canvas directly
                    nativeCanvas.drawColor(AndroidColor.rgb(255, 228, 225)) // Misty Rose
                    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = AndroidColor.argb(60, 221, 160, 221) // Plum
                    }
                    val radius = 15f
                    val spacing = 80f
                    for (x in 0..nativeCanvas.width step spacing.toInt()) {
                        for (y in 0..nativeCanvas.height step spacing.toInt()) {
                            nativeCanvas.drawCircle(x.toFloat() + (spacing/2), y.toFloat() + (spacing/2), radius, paint)
                        }
                    }
                }
            ),
            ProceduralBackground(
                id = "gradient",
                name = "Gradient",
                darkOnLight = false,
                draw = { _, nativeCanvas, _, _ -> // This pattern uses the native canvas directly
                    val paint = Paint().apply {
                        shader = LinearGradient(
                            0f, 0f, 0f, nativeCanvas.height.toFloat(),
                            AndroidColor.rgb(25, 25, 112), // Midnight Blue
                            AndroidColor.rgb(138, 43, 226), // Blue Violet
                            Shader.TileMode.CLAMP
                        )
                    }
                    nativeCanvas.drawPaint(paint)
                }
            ),
            ProceduralBackground(
                id = "checkerboard",
                name = "Checkers",
                draw = { _, nativeCanvas, _, _ -> // This pattern uses the native canvas directly
                    nativeCanvas.drawColor(AndroidColor.WHITE)
                    val paint = Paint().apply { color = AndroidColor.LTGRAY }
                    val squareSize = 60f
                    for (i in 0 until (nativeCanvas.width / squareSize).toInt()) {
                        for (j in 0 until (nativeCanvas.height / squareSize).toInt()) {
                            if ((i + j) % 2 == 0) {
                                nativeCanvas.drawRect(
                                    i * squareSize,
                                    j * squareSize,
                                    (i + 1) * squareSize,
                                    (j + 1) * squareSize,
                                    paint
                                )
                            }
                        }
                    }
                }
            ),
            // --- NEW PATTERNS START HERE ---
            ProceduralBackground(
                id = "noise",
                name = "Noise",
                darkOnLight = false,
                draw = { _, nativeCanvas, _, _ ->
                    nativeCanvas.drawColor(AndroidColor.BLACK)
                    val paint = Paint()
                    val random = Random.Default
                    for (i in 0..10000) {
                        val x = random.nextFloat() * nativeCanvas.width
                        val y = random.nextFloat() * nativeCanvas.height
                        val alpha = random.nextInt(10, 50)
                        paint.color = AndroidColor.argb(alpha, 255, 255, 255)
                        nativeCanvas.drawPoint(x, y, paint)
                    }
                }
            ),
            ProceduralBackground(
                id = "grid",
                name = "Grid",
                draw = { _, nativeCanvas, _, _ ->
                    nativeCanvas.drawColor(AndroidColor.rgb(245, 245, 245)) // Off-white
                    val paint = Paint().apply {
                        color = AndroidColor.argb(80, 180, 180, 180) // Light grey lines
                        strokeWidth = 1f
                    }
                    val spacing = 40
                    for (i in 0..nativeCanvas.width step spacing) {
                        nativeCanvas.drawLine(i.toFloat(), 0f, i.toFloat(), nativeCanvas.height.toFloat(), paint)
                    }
                    for (i in 0..nativeCanvas.height step spacing) {
                        nativeCanvas.drawLine(0f, i.toFloat(), nativeCanvas.width.toFloat(), i.toFloat(), paint)
                    }
                }
            ),
            ProceduralBackground(
                id = "cross_hatch",
                name = "Hatch",
                darkOnLight = false,
                draw = { _, nativeCanvas, _, _ ->
                    nativeCanvas.drawColor(AndroidColor.rgb(50, 50, 50)) // Dark grey
                    val paint1 = Paint().apply {
                        color = AndroidColor.argb(40, 255, 255, 255)
                        strokeWidth = 3f
                    }
                    val paint2 = Paint().apply {
                        color = AndroidColor.argb(40, 255, 255, 255)
                        strokeWidth = 3f
                    }
                    val spacing = 30
                    // Diagonal lines (top-left to bottom-right)
                    for (i in -nativeCanvas.width..nativeCanvas.width step spacing) {
                        nativeCanvas.drawLine(i.toFloat(), 0f, (i + nativeCanvas.height).toFloat(), nativeCanvas.height.toFloat(), paint1)
                    }
                    // Diagonal lines (top-right to bottom-left)
                    for (i in 0..(nativeCanvas.width + nativeCanvas.height) step spacing) {
                        nativeCanvas.drawLine(i.toFloat(), 0f, (i - nativeCanvas.height).toFloat(), nativeCanvas.height.toFloat(), paint2)
                    }
                }
            ),
            // --- NEW PATTERNS END HERE ---
            ProceduralBackground(
                id = "parchment",
                name = "Parchment",
                draw = { _, nativeCanvas, _, _ ->
                    nativeCanvas.drawColor(AndroidColor.rgb(255, 250, 205)) // Light yellow
                }
            )
        )//.sortedBy { it.name } // Keep the list sorted alphabetically for a better UI
    }
}

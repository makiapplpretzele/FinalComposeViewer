package net.jurirariyo.finalcompsweb.utils

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.os.Build
import android.text.Html
import android.text.Layout
import android.text.Spanned
import android.text.StaticLayout
import android.text.TextPaint

object TextToBitmapGenerator {
    fun create(
        htmlText: String,
        textColor: Int,
        textSize: Float, // ADDED: Parameter for font size
        width: Int = 540,
        padding: Int = 40,
        drawBackground: (Bitmap, Canvas) -> Unit
    ): Bitmap {
        val textPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textColor
            this.textSize = textSize // Use the passed-in text size
        }

        val spannedText: Spanned = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            Html.fromHtml(htmlText, Html.FROM_HTML_MODE_LEGACY)
        } else {
            @Suppress("DEPRECATION")
            Html.fromHtml(htmlText)
        }

        val staticLayout = StaticLayout.Builder.obtain(
            spannedText, 0, spannedText.length, textPaint, width - (padding * 2)
        )
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setLineSpacing(0f, 1.0f)
            .setIncludePad(false)
            .build()

        val height = staticLayout.height + (padding * 2)
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        drawBackground(bitmap, canvas)

        canvas.save()
        canvas.translate(padding.toFloat(), padding.toFloat())
        staticLayout.draw(canvas)
        canvas.restore()

        return bitmap
    }
}

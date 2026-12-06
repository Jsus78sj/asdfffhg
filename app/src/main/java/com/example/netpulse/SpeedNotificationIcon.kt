package com.example.netpulse

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import androidx.core.graphics.drawable.IconCompat
import com.example.netpulse.ui.format.formatCompactSpeed

/** Renders speed text onto a compact monochrome bitmap for status bar notifications. */
object SpeedNotificationIcon {

    fun both(downloadBps: Double, uploadBps: Double): IconCompat =
        draw(listOf("↓" + formatCompactSpeed(downloadBps), "↑" + formatCompactSpeed(uploadBps)))

    fun single(arrow: String, bps: Double): IconCompat =
        draw(listOf(arrow + formatCompactSpeed(bps)))

    fun offline(): IconCompat = draw(listOf("--"))

    private fun draw(lines: List<String>): IconCompat {
        val size = 96
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
            textSize = 100f
        }

        val widest = lines.maxOf { paint.measureText(it) }.coerceAtLeast(1f)
        val fitWidth = size * 0.96f / widest * 100f
        val fitHeight = size * 0.9f / lines.size
        paint.textSize = minOf(fitWidth, fitHeight, 48f)

        val metrics = paint.fontMetrics
        val lineHeight = metrics.descent - metrics.ascent
        var y = (size - lineHeight * lines.size) / 2f - metrics.ascent
        for (line in lines) {
            canvas.drawText(line, size / 2f, y, paint)
            y += lineHeight
        }

        return IconCompat.createWithBitmap(bitmap)
    }
}

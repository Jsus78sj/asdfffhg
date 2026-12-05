package com.yourstudio.netpulse.util

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import java.util.Locale

/**
 * يُستدعى من الخيط الرئيسي فقط (الـ Bitmap مُعاد استخدامه).
 * الأرقام دائمًا لاتينية (Locale.US) حتى لا تظهر أرقام عربية مشوّهة في شريط الحالة.
 */
object SpeedIconRenderer {

    private const val SIZE = 96
    private const val MAX_TEXT_WIDTH = SIZE - 4f

    private val bitmap: Bitmap by lazy { Bitmap.createBitmap(SIZE, SIZE, Bitmap.Config.ARGB_8888) }
    private val canvas: Canvas by lazy { Canvas(bitmap) }

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }

    /** يرسم سرعة التنزيل: القيمة في السطر الأعلى والوحدة تحتها. */
    fun render(downBytesPerSec: Long): Bitmap {
        bitmap.eraseColor(Color.TRANSPARENT)
        val (value, unit) = compact(downBytesPerSec)
        drawFitted(value, 52f, 48f)
        drawFitted(unit, 40f, 92f)
        return bitmap
    }

    /** يصغّر الخط تلقائيًا لو النص أعرض من الأيقونة (بدل أن ينقصّ من الأطراف). */
    private fun drawFitted(text: String, textSize: Float, baseline: Float) {
        paint.textSize = textSize
        val width = paint.measureText(text)
        if (width > MAX_TEXT_WIDTH) paint.textSize = textSize * MAX_TEXT_WIDTH / width
        canvas.drawText(text, SIZE / 2f, baseline, paint)
    }

    /** قيمة قصيرة (3 خانات كحد أقصى) + وحدة من حرف واحد. */
    private fun compact(bytesPerSec: Long): Pair<String, String> {
        if (bytesPerSec < 1000) return bytesPerSec.toString() to "B"
        val kb = bytesPerSec / 1024.0
        if (kb < 1000) return short(kb) to "K"
        return short(kb / 1024.0) to "M"
    }

    private fun short(v: Double): String =
        if (v < 10) String.format(Locale.US, "%.1f", v) else v.toInt().toString()
}

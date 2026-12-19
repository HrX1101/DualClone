package com.dualclone.app.core.badge

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.drawable.Drawable

object BadgeIconFactory {
    fun create(source: Drawable, number: Int? = null): Bitmap {
        val size = 192
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        source.setBounds(0, 0, size, size); source.draw(canvas)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val radius = 38f; val cx = size - 43f; val cy = size - 43f
        paint.color = Color.WHITE; canvas.drawCircle(cx, cy, radius + 5f, paint)
        paint.color = Color.rgb(14, 159, 140); canvas.drawCircle(cx, cy, radius, paint)
        paint.color = Color.WHITE; paint.textAlign = Paint.Align.CENTER
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD); paint.textSize = if (number == null) 42f else 48f
        canvas.drawText(number?.toString() ?: "Ⅱ", cx, cy + 16f, paint)
        return bitmap
    }
}

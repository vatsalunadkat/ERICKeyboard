package com.vatoo.erick

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import kotlin.math.max

/** Fills the keyboard with the middle of the user's photo and draws the overlay on it. */
class KeyboardBackgroundView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
) : View(context, attrs) {

    private val photoPaint = Paint(Paint.FILTER_BITMAP_FLAG)
    private val photoBounds = RectF()
    private var photo: Bitmap? = null
    private var overlayColor = Color.TRANSPARENT

    fun show(photo: Bitmap?, overlayColor: Int) {
        this.photo = photo
        this.overlayColor = overlayColor
        visibility = if (photo == null) GONE else VISIBLE
        invalidate()
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        // Ask for no space: the dials decide the height of the keyboard, and the photo only fills it
        setMeasuredDimension(resolveSize(0, widthMeasureSpec), resolveSize(0, heightMeasureSpec))
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val photo = photo ?: return
        val scale = max(width / photo.width.toFloat(), height / photo.height.toFloat())
        val left = (width - photo.width * scale) / 2f
        val top = (height - photo.height * scale) / 2f
        photoBounds.set(left, top, left + photo.width * scale, top + photo.height * scale)
        canvas.clipRect(0, 0, width, height)
        canvas.drawBitmap(photo, null, photoBounds, photoPaint)
        canvas.drawColor(overlayColor)
    }
}

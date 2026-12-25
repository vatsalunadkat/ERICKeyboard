package com.vatoo.erick

import android.graphics.Color
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.LayerDrawable
import android.os.Build
import com.vatoo.erick.shared.KeyboardBackground

/** The almost solid color behind a text or a button that lies on the keyboard's background. */
internal fun raisedSurfaceColor(isDarkMode: Boolean, isPureBlack: Boolean): Int = when {
    isPureBlack -> AmoledColors.RAISED
    isDarkMode -> Color.argb(245, 50, 50, 50)
    else -> Color.argb(245, 255, 255, 255)
}

/** Whether Android must draw dark icons below the keyboard. Before Android 8 it has only white ones. */
internal fun hasLightNavigationBar(isDarkMode: Boolean, sdk: Int): Boolean = !isDarkMode && sdk >= Build.VERSION_CODES.O

/** A rounded surface with a space around it. Unlike an InsetDrawable, it does not change the padding of its view. */
internal fun insetSurface(color: Int, cornerRadius: Float, horizontalInset: Int, verticalInset: Int): Drawable {
    val surface = GradientDrawable().apply {
        this.cornerRadius = cornerRadius
        setColor(color)
    }
    return LayerDrawable(arrayOf(surface)).apply {
        setLayerInset(0, horizontalInset, verticalInset, horizontalInset, verticalInset)
    }
}

/** The see-through black or white between the photo and the keyboard. */
internal fun backgroundOverlayColor(settings: BackgroundImageSettings, isDarkMode: Boolean): Int {
    val brightness = if (KeyboardBackground.isOverlayDark(settings.overlayStyle, isDarkMode)) 0 else 255
    return Color.argb(settings.overlayPercent * 255 / 100, brightness, brightness, brightness)
}

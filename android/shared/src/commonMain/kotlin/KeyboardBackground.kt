package com.vatoo.erick.shared

import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/** The size of a photo in pixels. */
data class PhotoSize(val width: Int, val height: Int)

/** The photo behind the keyboard: the limits and defaults of its settings, and the rules that use them. */
object KeyboardBackground {
    const val MIN_OVERLAY_PERCENT = 0
    const val MAX_OVERLAY_PERCENT = 80
    const val OVERLAY_STEP_PERCENT = 5
    const val DEFAULT_OVERLAY_PERCENT = 40

    /** In pixels of a photo with a short side of [MAX_SHORT_SIDE], so a blur looks the same on every photo. */
    const val MIN_BLUR = 0
    const val MAX_BLUR = 20
    const val DEFAULT_BLUR = 0

    const val OVERLAY_AUTO = "auto"
    const val OVERLAY_DARK = "dark"
    const val OVERLAY_LIGHT = "light"

    private const val READABLE_OVERLAY_PERCENT = 20
    private const val MAX_SHORT_SIDE = 1080
    private const val MAX_LONG_SIDE = 2160

    fun overlayPercent(stored: Int?): Int =
        (stored ?: DEFAULT_OVERLAY_PERCENT).coerceIn(MIN_OVERLAY_PERCENT, MAX_OVERLAY_PERCENT)

    fun blur(stored: Int?): Int = (stored ?: DEFAULT_BLUR).coerceIn(MIN_BLUR, MAX_BLUR)

    fun overlayStyle(stored: String?): String = when (stored) {
        OVERLAY_DARK, OVERLAY_LIGHT -> stored
        else -> OVERLAY_AUTO
    }

    /** Auto takes the brightness of the theme: a dark overlay would hide the dark icons of a light theme. */
    fun isOverlayDark(style: String?, isDarkTheme: Boolean): Boolean = when (overlayStyle(style)) {
        OVERLAY_DARK -> true
        OVERLAY_LIGHT -> false
        else -> isDarkTheme
    }

    fun isHardToRead(overlayPercent: Int): Boolean = overlayPercent < READABLE_OVERLAY_PERCENT

    /** The size of the copy that ERICK keeps. It has the shape of the photo and is never larger. */
    fun storedSize(width: Int, height: Int): PhotoSize {
        val scale = min(
            1.0,
            min(MAX_SHORT_SIDE.toDouble() / min(width, height), MAX_LONG_SIDE.toDouble() / max(width, height)),
        )
        return PhotoSize(
            width = max(1, (width * scale).roundToInt()),
            height = max(1, (height * scale).roundToInt()),
        )
    }

    /** The standard deviation, in pixels, of the Gaussian blur for a stored photo of this size. */
    fun blurSigma(blur: Int, size: PhotoSize): Float =
        blur(blur) * min(size.width, size.height) / MAX_SHORT_SIDE.toFloat()
}

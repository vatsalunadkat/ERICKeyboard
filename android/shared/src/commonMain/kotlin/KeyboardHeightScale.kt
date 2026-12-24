package com.vatoo.erick.shared

import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/** The keyboard height setting: 1.0 is the default height, and the slider moves in steps of 5%. */
object KeyboardHeightScale {
    const val MIN = 0.75f
    const val MAX = 1.5f
    const val STEP = 0.05f
    const val DEFAULT = 1.0f

    /** A larger keyboard must leave room for the app above it, mostly in landscape. */
    private const val MAX_SCREEN_FRACTION = 0.6f

    fun normalize(scale: Float): Float = percentage(scale) / 100f

    fun percentage(scale: Float): Int {
        if (scale.isNaN()) return (DEFAULT * 100).roundToInt()
        val stepPercent = (STEP * 100).roundToInt()
        return (scale.coerceIn(MIN, MAX) * 100 / stepPercent).roundToInt() * stepPercent
    }

    /** All heights are for the whole keyboard with its top bar, in any unit, as long as it is the same one. */
    fun targetHeight(defaultHeight: Float, scale: Float, screenHeight: Float): Float {
        val validScale = normalize(scale)
        val scaledHeight = defaultHeight * validScale
        if (validScale <= DEFAULT) return scaledHeight
        return min(scaledHeight, max(defaultHeight, screenHeight * MAX_SCREEN_FRACTION))
    }
}

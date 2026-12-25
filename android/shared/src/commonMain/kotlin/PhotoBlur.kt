package com.vatoo.erick.shared

import kotlin.math.roundToInt
import kotlin.math.sqrt

private const val BOX_COUNT = 3
private const val OPAQUE = 0xFF shl 24

/**
 * Blurs opaque ARGB pixels in place. Three box blurs in a row look like a Gaussian blur with this [sigma],
 * and unlike RenderEffect they work on every Android version. The pixels at the edges repeat outward.
 *
 * Only Android uses it: iOS blurs with Core Image. It is here because CI runs the tests of this module only.
 */
fun blurPhoto(pixels: IntArray, width: Int, height: Int, sigma: Float) {
    val radii = boxRadii(sigma).filter { it > 0 }
    if (radii.isEmpty()) return
    val buffer = IntArray(pixels.size)
    // Each blur also swaps rows and columns, so two of them blur both directions and turn the photo back
    radii.forEach { radius ->
        blurRowsAndTranspose(pixels, buffer, width, height, radius)
        blurRowsAndTranspose(buffer, pixels, height, width, radius)
    }
}

/** The boxes whose variances add up to the one of the Gaussian blur, or come closest to it. */
private fun boxRadii(sigma: Float): List<Int> {
    val variance = 12 * sigma * sigma
    val idealWidth = sqrt(variance / BOX_COUNT + 1)
    val radius = ((idealWidth - 1) / 2).toInt()
    val width = 2 * radius + 1
    val smallerBoxes = ((BOX_COUNT * (width + 1) * (width + 3) - variance) / (4 * (width + 1))).roundToInt()
    return List(BOX_COUNT) { index -> if (index < smallerBoxes) radius else radius + 1 }
}

private fun blurRowsAndTranspose(source: IntArray, target: IntArray, width: Int, height: Int, radius: Int) {
    val boxSize = 2 * radius + 1
    val lastColumn = width - 1
    for (y in 0 until height) {
        val row = y * width
        var red = boxSize / 2
        var green = boxSize / 2
        var blue = boxSize / 2
        for (offset in -radius..radius) {
            val color = source[row + offset.coerceIn(0, lastColumn)]
            red += color shr 16 and 0xFF
            green += color shr 8 and 0xFF
            blue += color and 0xFF
        }
        for (x in 0 until width) {
            target[x * height + y] = OPAQUE or (red / boxSize shl 16) or (green / boxSize shl 8) or (blue / boxSize)
            val leaving = source[row + (x - radius).coerceAtLeast(0)]
            val entering = source[row + (x + radius + 1).coerceAtMost(lastColumn)]
            red += (entering shr 16 and 0xFF) - (leaving shr 16 and 0xFF)
            green += (entering shr 8 and 0xFF) - (leaving shr 8 and 0xFF)
            blue += (entering and 0xFF) - (leaving and 0xFF)
        }
    }
}

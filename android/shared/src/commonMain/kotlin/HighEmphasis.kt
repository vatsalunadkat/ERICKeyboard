package com.vatoo.erick.shared

import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

/**
 * High Emphasis Preview: the active character is larger where the bar has room, and the segments that are not active are dimmer
 * while a dial is in use. Their labels stay readable.
 */
object HighEmphasis {
    /** For the active character in the live preview. */
    const val ACTIVE_CHARACTER_SCALE = 1.25f

    private const val SEGMENT_BRIGHTNESS = 0.25f
    private const val MIN_LABEL_CONTRAST = 3.0
    private const val BLACK = 0

    // The dials ask again at each move of a thumb, and a palette has only a few colors
    private val dimmedLabels = mutableMapOf<String, String>()

    fun dimmedSegmentHex(segmentHex: String): String = toHex(dimmedSegment(segmentHex))

    /** The darkest gray tint that has a contrast of 3:1 on the dimmed segment. */
    fun dimmedLabelHex(segmentHex: String): String = dimmedLabels.getOrPut(segmentHex) { readableLabelHex(segmentHex) }

    private fun readableLabelHex(segmentHex: String): String {
        val segment = dimmedSegment(segmentHex)
        var tooDark = 0
        var readable = 255
        while (readable - tooDark > 1) {
            val middle = (readable + tooDark) / 2
            if (contrast(lighten(segment, middle), segment) >= MIN_LABEL_CONTRAST) readable = middle else tooDark = middle
        }
        return toHex(lighten(segment, readable))
    }

    private fun dimmedSegment(hex: String): Int {
        val color = hex.trimStart('#').takeIf { it.length == 6 }?.toIntOrNull(16) ?: BLACK
        return mapChannels(color) { (it * SEGMENT_BRIGHTNESS).toInt() }
    }

    /** [amount] is from 0, no change, to 255, white. */
    private fun lighten(color: Int, amount: Int): Int = mapChannels(color) { it + (255 - it) * amount / 255 }

    private fun mapChannels(color: Int, change: (Int) -> Int): Int =
        (change(color shr 16 and 0xFF) shl 16) or (change(color shr 8 and 0xFF) shl 8) or change(color and 0xFF)

    private fun toHex(color: Int): String = "#" + color.toString(16).uppercase().padStart(6, '0')

    /** The contrast ratio of WCAG 2. */
    private fun contrast(first: Int, second: Int): Double {
        val firstLuminance = luminance(first)
        val secondLuminance = luminance(second)
        return (max(firstLuminance, secondLuminance) + 0.05) / (min(firstLuminance, secondLuminance) + 0.05)
    }

    private fun luminance(color: Int): Double {
        fun linear(channel: Int): Double {
            val value = channel / 255.0
            return if (value <= 0.04045) value / 12.92 else ((value + 0.055) / 1.055).pow(2.4)
        }
        return 0.2126 * linear(color shr 16 and 0xFF) + 0.7152 * linear(color shr 8 and 0xFF) + 0.0722 * linear(color and 0xFF)
    }
}

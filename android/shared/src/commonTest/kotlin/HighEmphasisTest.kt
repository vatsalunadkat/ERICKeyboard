package com.vatoo.erick.shared

import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class HighEmphasisTest {

    private val everyDialColor = ColorPaletteType.entries.flatMap { palette ->
        (ColorPalettes.getPalette(palette) + ColorPalettes.getPalette6(palette)).map { it.hex }
    }.distinct() + listOf("#FFFFFF", "#808080") // a custom palette can have any color

    @Test
    fun dimmedLabelsAreReadableOnTheirSegmentInEveryPalette() {
        everyDialColor.forEach { color ->
            val segment = HighEmphasis.dimmedSegmentHex(color)
            val label = HighEmphasis.dimmedLabelHex(color)

            assertTrue(contrast(label, segment) >= 3.0, "$label on $segment has ${contrast(label, segment)}:1")
        }
    }

    @Test
    fun dimmedLabelsAndSegmentsAreDarkerThanTheActiveOnes() {
        everyDialColor.forEach { color ->
            val label = HighEmphasis.dimmedLabelHex(color)

            assertTrue(luminance(label) < 0.35, "$label is almost as bright as an active white label")
            assertTrue(luminance(HighEmphasis.dimmedSegmentHex(color)) <= luminance(color))
        }
    }

    @Test
    fun colorsStaySixDigitHex() {
        assertEquals("#000000", HighEmphasis.dimmedSegmentHex("#000000"))
        assertEquals("#3F3F3F", HighEmphasis.dimmedSegmentHex("#FFFFFF"))
        everyDialColor.forEach { assertTrue(Regex("#[0-9A-F]{6}").matches(HighEmphasis.dimmedLabelHex(it))) }
    }

    @Test
    fun unreadableColorIsTreatedAsBlack() {
        listOf("", "#12", "nothex").forEach { assertEquals("#000000", HighEmphasis.dimmedSegmentHex(it)) }
    }

    // The WCAG 2 formulas, written again here so that the test does not trust the code it checks
    private fun contrast(first: String, second: String): Double {
        val lighter = max(luminance(first), luminance(second))
        val darker = min(luminance(first), luminance(second))
        return (lighter + 0.05) / (darker + 0.05)
    }

    private fun luminance(hex: String): Double {
        val (red, green, blue) = listOf(1, 3, 5).map { start ->
            val channel = hex.substring(start, start + 2).toInt(16) / 255.0
            if (channel <= 0.04045) channel / 12.92 else ((channel + 0.055) / 1.055).pow(2.4)
        }
        return 0.2126 * red + 0.7152 * green + 0.0722 * blue
    }
}

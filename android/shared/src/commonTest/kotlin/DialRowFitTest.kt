package com.vatoo.erick.shared

import kotlin.math.max
import kotlin.math.min
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class DialRowFitTest {

    /** From a small phone at 75% to an iPad in landscape at 150%. */
    private val sizes = (300..1400 step 20).flatMap { width -> (150..620 step 10).map { width.toDouble() to it.toDouble() } }

    @Test
    fun defaultKeepsTheSizesFromBeforeTheSetting() {
        for ((width, height) in sizes) {
            val right = min(height - 60, (width - 50) / 2.08)
            val left = min(right * 1.08, (height - 60 + 16) / 0.98)

            assertEquals(
                DialRow(left, right, height - 60, 52.0, 8.0, 16.0, 18.0, -6.0),
                DialRowFit.place(width, height, DialSizePreset.DEFAULT),
            )
        }
        assertEquals(0.98, DialRowFit.fill(DialSizePreset.DEFAULT))
    }

    @Test
    fun aLargerDialSizeNeverMakesADialSmaller() {
        for ((width, height) in sizes) {
            DialSizePreset.entries.zipWithNext { smaller, larger ->
                val before = wheels(width, height, smaller)
                val after = wheels(width, height, larger)
                val case = "$larger after $smaller at $width x $height"

                assertTrue(after.first >= before.first - ROUNDING, "Left ${before.first} to ${after.first}: $case")
                assertTrue(after.second >= before.second - ROUNDING, "Right ${before.second} to ${after.second}: $case")
            }
        }
    }

    @Test
    fun largerDialsGrowWhereTheWidthIsTheLimit() {
        val wheels = DialSizePreset.entries.map { wheels(390.0, 280.0, it) }

        assertEquals(wheels.map { it.first }.sorted().distinct(), wheels.map { it.first })
        assertEquals(wheels.map { it.second }.sorted().distinct(), wheels.map { it.second })
        assertTrue(wheels.last().first > wheels.first().first * 1.05)
    }

    @Test
    fun leftDialStaysLargerThanTheRightOne() {
        for ((width, height) in sizes) for (dialSize in DialSizePreset.entries) {
            val (left, right) = wheels(width, height, dialSize)
            assertTrue(left > right, "$left and $right with $dialSize at $width x $height")
        }
    }

    @Test
    fun dialsStayInTheKeyboardAndBesideEachOther() {
        for ((width, height) in sizes) {
            val atDefault = DialRowFit.place(width, height, DialSizePreset.DEFAULT)
            val (topAtDefault, bottomAtDefault) = edges(atDefault, DialSizePreset.DEFAULT)
            for (dialSize in DialSizePreset.entries) {
                val row = DialRowFit.place(width, height, dialSize)
                val (top, bottom) = edges(row, dialSize)
                val case = "$dialSize at $width x $height"

                // At Default a part of the border can already be outside, when the height is the limit
                assertTrue(top >= min(TOP_BAR, topAtDefault) - ROUNDING, "Over the top bar, $top: $case")
                assertTrue(bottom <= max(height, bottomAtDefault) + ROUNDING, "Below the keyboard, $bottom: $case")
                assertTrue(
                    row.leftSize + row.rightSize + row.spacing + 2 * row.horizontalPadding <= width + ROUNDING,
                    "Too wide: $case",
                )
                assertTrue(row.spacing + row.rightOffset > 0, "The dials touch: $case")
                assertTrue(row.bottomInset >= 0, "SwiftUI has no room for the row: $case")
            }
        }
    }

    private fun wheels(width: Double, height: Double, dialSize: DialSizePreset): Pair<Double, Double> {
        val row = DialRowFit.place(width, height, dialSize)
        return row.leftSize * DialRowFit.fill(dialSize) to row.rightSize * DialRowFit.fill(dialSize)
    }

    /** The highest and the lowest point of the left dial with its border. */
    private fun edges(row: DialRow, dialSize: DialSizePreset): Pair<Double, Double> {
        val center = row.topInset + row.areaHeight / 2
        val radius = row.leftSize * DialRowFit.fill(dialSize) * (1 + DialRowFit.BORDER_RATIO) / 2
        return center - radius to center + radius
    }

    private companion object {
        const val TOP_BAR = 40.0
        const val ROUNDING = 0.0001
    }
}

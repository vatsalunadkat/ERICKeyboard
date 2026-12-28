package com.vatoo.erick.shared

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DialLabelFitTest {

    /** About the size of a capital letter at 28 units, as a full box: the worst case for a narrow segment. */
    private val letter = DialLabelFit.box(width = 16f, height = 20f)

    @Test
    fun labelGrowsToItsTargetInALargeSegmentAndStaysWhereItIs() {
        val segment = segment(inner = 100f, outer = 300f, angle = 0f, sweep = 60f)

        assertEquals(DialLabelPlacement(1.4f, segment.centerRadius), place(1.4f, letter, segment))
        assertEquals(DialLabelPlacement(1.2f, segment.centerRadius), place(1.2f, letter, segment))
    }

    @Test
    fun defaultTargetChangesNothing() {
        val segment = segment(inner = 100f, outer = 300f, angle = 0f, sweep = 60f)

        assertEquals(DialLabelPlacement(1f, segment.centerRadius), place(1f, letter, segment))
    }

    @Test
    fun labelIsNeverSmallerThanAtDefaultEvenInASegmentThatIsTooSmall() {
        val segment = segment(inner = 100f, outer = 110f, angle = 0f, sweep = 15f)

        assertEquals(DialLabelPlacement(1f, segment.centerRadius), place(1.4f, letter, segment))
    }

    @Test
    fun labelMovesOutwardWhenItsSegmentIsTooNarrowInTheMiddle() {
        // At the middle, 102, this segment is 27 wide, and the grown letter is 28 high
        val segment = segment(inner = 46f, outer = 158f, angle = 0f, sweep = 15f)
        val placement = place(1.4f, letter, segment)

        assertTrue(placement.centerRadius > segment.centerRadius)
        assertTrue(placement.centerRadius < segment.outerRadius)
        assertEquals(1.4f, placement.scale)
    }

    @Test
    fun grownLabelStaysInsideItsSegmentAtEveryAngle() {
        // The rings of an 8-section and a 6-section dial with a radius of 232
        val rings = listOf(
            Ring(inner = 170f, outer = 232f, sweep = 15f), Ring(inner = 108f, outer = 170f, sweep = 15f),
            Ring(inner = 46f, outer = 108f, sweep = 22.5f), Ring(inner = 158f, outer = 232f, sweep = 20f),
            Ring(inner = 46f, outer = 158f, sweep = 20f),
        )
        val labels = listOf(
            letter,
            box(left = -12f, top = -5f, right = 12f, bottom = 10f), // m
            box(left = -7f, top = -5f, right = 7f, bottom = 15f), // g
            box(left = -3f, top = -12f, right = 3f, bottom = -3f), // an apostrophe
            box(left = -7f, top = 11f, right = 7f, bottom = 14f), // an underscore
        )
        for (ring in rings) for (angle in 0 until 360 step 5) for (label in labels) for (target in listOf(1.2f, 1.4f)) {
            val segment = segment(ring.inner, ring.outer, angle.toFloat(), ring.sweep)
            val placement = place(target, label, segment)

            assertTrue(placement.scale in 1f..target)
            if (placement.scale > 1f) assertTrue(isInside(segment, label, placement), "$placement leaves $segment")
        }
    }

    @Test
    fun aLetterGrowsInEveryRingOfAnEightSectionDial() {
        for (angle in listOf(0f, 45f, 90f, 135f)) {
            assertTrue(place(1.4f, letter, segment(inner = 170f, outer = 232f, angle = angle, sweep = 15f)).scale > 1.2f)
            assertTrue(place(1.4f, letter, segment(inner = 108f, outer = 170f, angle = angle, sweep = 15f)).scale > 1.1f)
            assertTrue(place(1.4f, letter, segment(inner = 46f, outer = 108f, angle = angle, sweep = 22.5f)).scale > 1.1f)
        }
    }

    @Test
    fun sideGapKeepsTheLabelAwayFromTheSeparators() {
        val withoutGap = segment(inner = 108f, outer = 170f, angle = 0f, sweep = 12f)
        val withGap = DialSegment(108f, 170f, 0f, 12f, centerRadius = 139f, sideGap = 5f)

        assertTrue(place(1.4f, letter, withGap).scale < place(1.4f, letter, withoutGap).scale)
    }

    @Test
    fun labelWithoutInkStaysAsItIs() {
        val segment = segment(inner = 100f, outer = 300f, angle = 0f, sweep = 60f)

        assertEquals(DialLabelPlacement(1f, segment.centerRadius), place(1.4f, emptyList(), segment))
    }

    private data class Ring(val inner: Float, val outer: Float, val sweep: Float)

    @Test
    fun aLabelFitsOnlyWhenAllOfItIsInsideItsSegment() {
        // At a radius of 100, this segment is about 70 wide between its straight sides
        for (angle in listOf(0f, 45f, 90f, 210f)) {
            val segment = segment(inner = 60f, outer = 140f, angle = angle, sweep = 45f)
            fun fits(size: Float) = DialLabelFit.fits(DialLabelFit.box(size, size), segment)
            assertTrue(fits(40f), "at $angle")
            assertFalse(fits(100f), "at $angle")
        }
        // A box that is as deep as the ring touches both edges, and a gap leaves less space
        val ring = DialSegment(60f, 140f, 0f, 90f, centerRadius = 100f, sideGap = 0f)
        assertTrue(DialLabelFit.fits(DialLabelFit.box(width = 78f, height = 4f), ring))
        assertFalse(DialLabelFit.fits(DialLabelFit.box(width = 82f, height = 4f), ring))
        assertFalse(DialLabelFit.fits(DialLabelFit.box(width = 78f, height = 4f), ring.copy(innerRadius = 62f)))
    }

    private fun place(target: Float, label: List<LabelPoint>, segment: DialSegment) =
        DialLabelFit.place(targetScale = target, outline = label, segment = segment)

    private fun segment(inner: Float, outer: Float, angle: Float, sweep: Float) =
        DialSegment(inner, outer, angle, sweep, centerRadius = (inner + outer) / 2f, sideGap = 0f)

    private fun box(left: Float, top: Float, right: Float, bottom: Float): List<LabelPoint> {
        val middleX = (left + right) / 2
        val middleY = (top + bottom) / 2
        return DialLabelFit.box(right - left, bottom - top).map { LabelPoint(it.x + middleX, it.y + middleY) }
    }

    /** Works in the coordinates of the dial, to check the turned coordinates of the code it tests. */
    private fun isInside(segment: DialSegment, label: List<LabelPoint>, placement: DialLabelPlacement): Boolean {
        val center = segment.centerAngleDegrees * PI / 180
        return label.all { (x, y) ->
            val pointX = cos(center) * placement.centerRadius + x * placement.scale
            val pointY = sin(center) * placement.centerRadius + y * placement.scale
            val radius = hypot(pointX, pointY)
            var turn = abs(atan2(pointY, pointX) - center) % (2 * PI)
            if (turn > PI) turn = 2 * PI - turn
            radius >= segment.innerRadius - 0.01 && radius <= segment.outerRadius + 0.01 &&
                turn <= segment.sweepDegrees / 2 * PI / 180 + 0.0001
        }
    }
}

package com.vatoo.erick.shared

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

/** A point on the outline of a label at its Default size, measured from the center of the label. */
data class LabelPoint(val x: Float, val y: Float)

/**
 * The part of a dial that belongs to one label. Angles are in degrees, clockwise from the right.
 * [centerRadius] is where the label is at Default, and [sideGap] stays free along both straight sides.
 */
data class DialSegment(
    val innerRadius: Float,
    val outerRadius: Float,
    val centerAngleDegrees: Float,
    val sweepDegrees: Float,
    val centerRadius: Float,
    val sideGap: Float,
)

/** The size of a label as a factor of its Default size, and the distance of its center from the center of the dial. */
data class DialLabelPlacement(val scale: Float, val centerRadius: Float)

/** How much a label on a dial can grow before it leaves its own segment. */
object DialLabelFit {
    private const val SCALE_STEP = 0.01f
    private const val RADIUS_STEPS = 10

    /**
     * The largest scale up to [targetScale] that fits, and never less than 1. A segment is wider near the rim,
     * so a label that does not fit where it is may move outward.
     */
    fun place(targetScale: Float, outline: List<LabelPoint>, segment: DialSegment): DialLabelPlacement {
        val atDefault = DialLabelPlacement(1f, segment.centerRadius)
        if (outline.isEmpty()) return atDefault

        val label = TurnedLabel(outline, segment)
        var scale = targetScale
        while (scale > 1f) {
            for (step in 0 until RADIUS_STEPS) {
                val radius = segment.centerRadius + (segment.outerRadius - segment.centerRadius) * step / RADIUS_STEPS
                if (label.fits(scale, radius)) return DialLabelPlacement(scale, radius)
            }
            scale -= SCALE_STEP
        }
        return atDefault
    }

    /** Whether a label at its Default size and place stays inside its segment. */
    fun fits(outline: List<LabelPoint>, segment: DialSegment): Boolean =
        TurnedLabel(outline, segment).fits(1f, segment.centerRadius)

    /** The outline, turned so that the middle line of the segment is the first axis. */
    private class TurnedLabel(outline: List<LabelPoint>, private val segment: DialSegment) {
        private val angle = segment.centerAngleDegrees * PI / 180
        private val along = outline.map { it.x * cos(angle) + it.y * sin(angle) }
        private val across = outline.map { abs(it.y * cos(angle) - it.x * sin(angle)) }
        private val sine = sin(segment.sweepDegrees / 2 * PI / 180)
        private val cosine = cos(segment.sweepDegrees / 2 * PI / 180)

        fun fits(scale: Float, centerRadius: Float): Boolean = along.indices.all { index ->
            val x = centerRadius + along[index] * scale
            val y = across[index] * scale
            hypot(x, y) in segment.innerRadius.toDouble()..segment.outerRadius.toDouble() &&
                x * sine - y * cosine >= segment.sideGap
        }
    }

    /** The outline of a label with an icon or several lines, which fills a rectangle. */
    fun box(width: Float, height: Float): List<LabelPoint> {
        // The inner circle can touch the middle of an edge, so the corners alone are not enough
        val steps = listOf(-0.5f, -0.25f, 0f, 0.25f, 0.5f)
        return steps.flatMap { step ->
            listOf(
                LabelPoint(width * step, -height / 2), LabelPoint(width * step, height / 2),
                LabelPoint(-width / 2, height * step), LabelPoint(width / 2, height * step),
            )
        }
    }
}

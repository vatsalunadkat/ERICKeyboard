package com.vatoo.erick

import com.vatoo.erick.shared.DialSectionMode
import com.vatoo.erick.shared.Direction
import com.vatoo.erick.shared.KeyboardLogic
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

// Where the six fields of the phrase wheel and their labels are. All points start at the center of the wheel, y is down.

private const val HALF_FIELD_DEGREES = 30
private const val FIT_STEPS = 20

/** The left and the right field are much larger than the others, and without a limit Back would be the largest text. */
private const val MAX_SIZE_BESIDE_SMALLEST = 1.3f

/** The wheel has six fields at each setting of the dials. */
private val wheelDirections = KeyboardLogic().apply { dialSectionMode = DialSectionMode.SIX_SECTION }

internal data class WheelPoint(val x: Float, val y: Float)

/** A label on one or two [lines], and the box around it. A [textSize] of 0 means that there is no room for it. */
internal data class WheelLabel(
    val lines: List<String>,
    val textSize: Float,
    val centerX: Float,
    val centerY: Float,
    val width: Float,
    val height: Float,
)

/** The side of a line where a field is: the points with `x * normalX + y * normalY >= distance`. */
private class HalfPlane(degrees: Int, private val distance: Float) {
    private val normalX = cos(degrees * PI / 180).toFloat()
    private val normalY = sin(degrees * PI / 180).toFloat()

    fun depth(point: WheelPoint): Float = point.x * normalX + point.y * normalY - distance

    /** How far the middle of a box must be from the line, so that the whole box is on this side of it. */
    fun reachOfBox(width: Float, height: Float): Float = (abs(normalX) * width + abs(normalY) * height) / 2

    fun clip(shape: List<WheelPoint>, reach: Float = 0f): List<WheelPoint> = buildList {
        shape.forEachIndexed { index, to ->
            val from = shape[(index + shape.size - 1) % shape.size]
            val fromDepth = depth(from) - reach
            val toDepth = depth(to) - reach
            if ((fromDepth < 0) != (toDepth < 0)) {
                val part = fromDepth / (fromDepth - toDepth)
                add(WheelPoint(from.x + (to.x - from.x) * part, from.y + (to.y - from.y) * part))
            }
            if (toDepth >= 0) add(to)
        }
    }
}

/** The two lines from the center that a field lies between, each one moved into the field by [inset]. */
private fun sidesOf(centerDegrees: Int, inset: Float) = listOf(
    HalfPlane(centerDegrees + 90 - HALF_FIELD_DEGREES, inset),
    HalfPlane(centerDegrees - 90 + HALF_FIELD_DEGREES, inset),
)

private fun rectangle(width: Float, height: Float): List<WheelPoint> {
    if (width < 0f || height < 0f) return emptyList()
    val x = width / 2
    val y = height / 2
    return listOf(WheelPoint(-x, -y), WheelPoint(x, -y), WheelPoint(x, y), WheelPoint(-x, y))
}

/** The corners of a field in an area of [width] x [height], with [inset] on each side. The center is not cut out. */
internal fun wheelFieldShape(centerDegrees: Int, width: Float, height: Float, inset: Float): List<WheelPoint> =
    sidesOf(centerDegrees, inset).fold(rectangle(width - 2 * inset, height - 2 * inset)) { shape, side ->
        side.clip(shape)
    }

/** The direction of the field at a point, or null in the round center. */
internal fun wheelDirectionAt(x: Float, y: Float, centerRadius: Float): Direction? =
    if (hypot(x, y) <= centerRadius) null else wheelDirections.getDirectionFromXY(x, y)

/**
 * The labels of one page, each one as large as [fitWheelLabel] makes it, but none larger than
 * [MAX_SIZE_BESIDE_SMALLEST] times the smallest one. [centers] has the middle of the field of each label.
 */
internal fun fitWheelLabels(
    labels: List<String>,
    centers: List<Int>,
    width: Float,
    height: Float,
    inset: Float,
    centerRadius: Float,
    lineHeight: Float,
    measure: (String) -> Float,
): List<WheelLabel> {
    fun fit(maxTextSize: Float) = labels.zip(centers) { label, center ->
        fitWheelLabel(label, center, width, height, inset, centerRadius, lineHeight, maxTextSize, measure)
    }
    val smallest = fit(Float.MAX_VALUE).map { it.textSize }.filter { it > 0f }.minOrNull() ?: 0f
    return fit(smallest * MAX_SIZE_BESIDE_SMALLEST)
}

/**
 * The largest [label] that fits in its field, on one line or on two. It breaks only at a space,
 * and only when that makes it larger.
 * [lineHeight] and [measure] are for a text size of 1.
 */
internal fun fitWheelLabel(
    label: String,
    centerDegrees: Int,
    width: Float,
    height: Float,
    inset: Float,
    centerRadius: Float,
    lineHeight: Float,
    maxTextSize: Float = Float.MAX_VALUE,
    measure: (String) -> Float,
): WheelLabel {
    val twoLines = label.indices.filter { label[it] == ' ' }.map { listOf(label.take(it), label.drop(it + 1)) }
    return (listOf(listOf(label)) + twoLines)
        .map { lines ->
            fitLines(
                lines, centerDegrees, width, height, inset, centerRadius, lines.maxOf(measure), lineHeight, maxTextSize,
            )
        }
        .maxBy { it.textSize }
}

private fun fitLines(
    lines: List<String>,
    centerDegrees: Int,
    width: Float,
    height: Float,
    inset: Float,
    centerRadius: Float,
    unitWidth: Float,
    lineHeight: Float,
    maxTextSize: Float,
): WheelLabel {
    val unitHeight = lineHeight * lines.size
    // A straight line that touches the round center is close enough, and it keeps the shape simple
    val limits = sidesOf(centerDegrees, inset) + HalfPlane(centerDegrees, centerRadius)

    /** All places for the middle of the label at this size. */
    fun places(size: Float): List<WheelPoint> {
        val boxWidth = unitWidth * size
        val boxHeight = unitHeight * size
        return limits.fold(rectangle(width - 2 * inset - boxWidth, height - 2 * inset - boxHeight)) { shape, limit ->
            limit.clip(shape, limit.reachOfBox(boxWidth, boxHeight))
        }
    }

    var fits = 0f
    var tooLarge = height / unitHeight
    if (places(maxTextSize).isNotEmpty()) {
        fits = maxTextSize
    } else {
        repeat(FIT_STEPS) {
            val size = (fits + tooLarge) / 2
            if (places(size).isEmpty()) tooLarge = size else fits = size
        }
    }
    val places = places(fits)
    if (fits <= 0f || places.isEmpty()) return WheelLabel(lines, 0f, 0f, 0f, 0f, 0f)
    return WheelLabel(
        lines = lines,
        textSize = fits,
        centerX = places.map { it.x }.average().toFloat(),
        centerY = places.map { it.y }.average().toFloat(),
        width = unitWidth * fits,
        height = unitHeight * fits,
    )
}

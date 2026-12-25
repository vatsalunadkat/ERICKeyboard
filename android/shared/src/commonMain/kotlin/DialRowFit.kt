package com.vatoo.erick.shared

import kotlin.math.max
import kotlin.math.min

/** Where the two dials are on the iOS keyboard, in points. Each dial fills [DialRowFit.fill] of its square frame. */
data class DialRow(
    val leftSize: Double,
    val rightSize: Double,
    val areaHeight: Double,
    val topInset: Double,
    val bottomInset: Double,
    val horizontalPadding: Double,
    val spacing: Double,
    val rightOffset: Double,
)

/** The sizes of the dials on the iOS keyboard. On Android, the layout of the views decides them. */
object DialRowFit {
    /** The white border, as a part of the diameter of the wheel. Half of it is outside the wheel. */
    const val BORDER_RATIO = 0.024

    private const val DEFAULT_FILL = 0.98
    private const val TOP_BAR_HEIGHT = 40

    /** The part of its frame that a wheel fills. At the largest size its border ends at the edge of the frame. */
    fun fill(dialSize: DialSizePreset): Double {
        // Not through a Float, which is not exactly 0.98 and moves the edges of the wheel a little
        if (dialSize == DialSizePreset.DEFAULT) return DEFAULT_FILL
        return dialSize.fillFraction(DEFAULT_FILL.toFloat(), (1 / (1 + BORDER_RATIO)).toFloat()).toDouble()
    }

    /**
     * [width] and [height] are those of the whole keyboard, with its top bar. A dial is never smaller than at the
     * dial size before this one: where the height leaves no more room, it keeps that size.
     */
    fun place(width: Double, height: Double, dialSize: DialSizePreset): DialRow {
        val space = dialSize.emptySpaceScale.toDouble()
        val horizontalPadding = 16 * space
        val spacing = 18 * space
        // The insets shrink by the same amount, so the dials keep their center
        val topInset = TOP_BAR_HEIGHT + 2 + 10 * space
        val bottomInset = 10 * space - 2
        val areaHeight = height - topInset - bottomInset
        val rightSize = min(areaHeight, (width - horizontalPadding * 2 - spacing) / 2.08)
        // The left dial is a little taller than the dial area when the height is the limit. It may use the
        // bottom inset, but not more, or the keyboard's edge clips it.
        val fill = fill(dialSize)
        val drawnFraction = if (dialSize == DialSizePreset.DEFAULT) fill else fill * (1 + BORDER_RATIO)
        val leftSize = min(rightSize * 1.08, (areaHeight + bottomInset * 2) / drawnFraction)
        val row = DialRow(leftSize, rightSize, areaHeight, topInset, bottomInset, horizontalPadding, spacing, -6 * space)

        val smaller = DialSizePreset.entries.getOrNull(dialSize.ordinal - 1) ?: return row
        val before = place(width, height, smaller)
        val sameWheel = fill(smaller) / fill
        return row.copy(
            leftSize = max(leftSize, before.leftSize * sameWheel),
            rightSize = max(rightSize, before.rightSize * sameWheel),
        )
    }
}

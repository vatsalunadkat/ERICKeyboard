package com.vatoo.erick.shared

import kotlin.math.max
import kotlin.math.min

/** The sizes of the live preview, each one as a factor of its size at Default. */
data class PreviewBarFit(
    val textScale: Float,
    val highlightScale: Float,
    val cellScale: Float,
    val spacingScale: Float,
)

/**
 * How much a text in the top bar can grow. The bar keeps its height, so a text that does not fit grows less.
 * It can be smaller than at Default only with a `minScale` below 1. A suggestion uses 0, because a small word
 * is better than one that is cut off, and the block question has its own limit beside the wheel button.
 * A platform measures its texts at their Default size, in any unit.
 */
object TextFit {
    private const val PREVIEW_STEPS = 50
    private const val QUESTION_STEP = 0.01f

    /** The `minScale` of [question] while the wheel button takes a part of the bar. */
    const val MIN_NARROW_QUESTION_SCALE = 0.4f

    /** A preview with larger text may use half of the space between its characters. */
    private const val MIN_SPACING = 0.5f

    /** [minScale] is less than 1 when the text may be smaller than at Default, so that it fits. */
    fun scale(
        targetScale: Float,
        width: Float,
        height: Float,
        maxWidth: Float,
        maxHeight: Float,
        minScale: Float = 1f,
    ): Float {
        if (width <= 0f || height <= 0f || maxWidth <= 0f) return 1f
        return min(targetScale.coerceAtLeast(1f), min(maxWidth / width, maxHeight / height)).coerceAtLeast(minScale)
    }

    /**
     * [highlightIndex] is the active character, or a number outside the list. Its entry in [textWidths] has the
     * size of an active character at Default. At Default the preview shrinks as a whole when it is too wide.
     */
    fun previewBar(
        textWidths: List<Float>,
        highlightIndex: Int,
        textHeight: Float,
        highlightHeight: Float,
        cellWidth: Float,
        spacing: Float,
        maxWidth: Float,
        maxHeight: Float,
        preset: TextSizePreset,
        highEmphasis: Boolean,
    ): PreviewBarFit {
        if (textWidths.isEmpty() || maxWidth <= 0f) return PreviewBarFit(1f, 1f, 1f, 1f)

        val gaps = textWidths.size - 1
        val neededAtDefault = textWidths.map { max(cellWidth, it) }.sum() + spacing * gaps
        // A platform can round the width of each cell up, by less than one unit
        val available = (maxWidth - textWidths.size).coerceAtLeast(1f)
        val base = if (neededAtDefault <= maxWidth) 1f else available / neededAtDefault
        val atDefault = PreviewBarFit(base, base, base, base)
        if (preset == TextSizePreset.DEFAULT && !highEmphasis) return atDefault

        val textTarget = if (preset == TextSizePreset.DEFAULT) base else preset.previewScale
        val highlightTarget = textTarget * if (highEmphasis) HighEmphasis.ACTIVE_CHARACTER_SCALE else 1f
        val largestText = min(textTarget, maxHeight / textHeight).coerceAtLeast(base)
        val largestHighlight = min(highlightTarget, maxHeight / highlightHeight).coerceAtLeast(base)

        for (step in PREVIEW_STEPS downTo 1) {
            val progress = step.toFloat() / PREVIEW_STEPS
            val textScale = base + (largestText - base) * progress
            val highlightScale = base + (largestHighlight - base) * progress
            val cells = textWidths.mapIndexed { index, width ->
                max(cellWidth * base, width * if (index == highlightIndex) highlightScale else textScale)
            }.sum()
            val room = available - cells
            if (room >= spacing * base * MIN_SPACING * gaps) {
                val spacingScale = if (gaps == 0) base else min(base, room / (spacing * gaps))
                return PreviewBarFit(textScale, highlightScale, base, spacingScale)
            }
        }
        return atDefault
    }

    /**
     * How far a character moves down, or up when negative, so that its ink stays in the bar: by [wanted], or as near
     * to it as the bar allows. [inkTop] and [inkBottom] are measured down from the center of the bar.
     * Ink that is higher than the bar goes to the middle.
     */
    fun inkOffset(wanted: Float, inkTop: Float, inkBottom: Float, maxHeight: Float): Float {
        val highest = -maxHeight / 2 - inkTop
        val lowest = maxHeight / 2 - inkBottom
        return if (highest > lowest) (highest + lowest) / 2 else wanted.coerceIn(highest, lowest)
    }

    /**
     * For a text with buttons beside it, all in one size. The text can use one line or two:
     * [longestLineWidth] is the wider part when it breaks into two lines. [minScale] is as in [scale].
     */
    fun question(
        textWidth: Float,
        longestLineWidth: Float,
        lineHeight: Float,
        buttonTextWidths: List<Float>,
        buttonPadding: Float,
        minButtonWidth: Float,
        maxWidth: Float,
        maxHeight: Float,
        preset: TextSizePreset,
        minScale: Float = 1f,
    ): Float {
        var scale = preset.previewScale
        while (scale > minScale) {
            val buttons = buttonTextWidths.map { max(minButtonWidth, it * scale + buttonPadding) }.sum()
            val room = maxWidth - buttons
            val fitsOneLine = textWidth * scale <= room && lineHeight * scale <= maxHeight
            val fitsTwoLines = longestLineWidth * scale <= room && 2 * lineHeight * scale <= maxHeight
            if (fitsOneLine || fitsTwoLines) return scale
            scale -= QUESTION_STEP
        }
        return minScale
    }
}

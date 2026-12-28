package com.vatoo.erick

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import com.vatoo.erick.shared.ColorPaletteType
import com.vatoo.erick.shared.ColorPalettes
import com.vatoo.erick.shared.HighEmphasis

internal fun fittedTextSize(
    basePaint: Paint,
    lines: List<String>,
    maxWidth: Float,
    maxHeight: Float,
    preferredSizes: List<Float>
): Float {
    val measuringPaint = Paint(basePaint)
    return fittedTextSize(maxWidth, maxHeight, preferredSizes) { size ->
        measuringPaint.textSize = size
        val widestLine = lines.maxOfOrNull { measuringPaint.measureText(it) } ?: 0f
        widestLine to measuringPaint.fontSpacing * 0.9f * lines.size.coerceAtLeast(1)
    }
}

/**
 * The first of [preferredSizes] at which a text fits, or a smaller size when even the last one is too large.
 * [measure] gives the width and the height of the text at a size.
 */
internal fun fittedTextSize(
    maxWidth: Float,
    maxHeight: Float,
    preferredSizes: List<Float>,
    measure: (Float) -> Pair<Float, Float>
): Float {
    preferredSizes.firstOrNull { size ->
        val (width, height) = measure(size)
        width <= maxWidth && height <= maxHeight
    }?.let { return it }

    val smallest = preferredSizes.last()
    val (width, height) = measure(smallest)
    return smallest * minOf(maxWidth / width, maxHeight / height)
}

/**
 * One or two lines. The label breaks at the space or the soft hyphen that keeps its longest line the shortest,
 * see [com.vatoo.erick.shared.KeyboardLogic.getSingleSwipeLabel].
 */
internal fun getRightDialLabelLines(label: String): List<String> {
    if (label.isBlank()) return emptyList()
    // Without a hyphen, as English always had it
    if (label == "Backspace") return listOf("Back", "space")

    val text = label.trim()
    val twoLines = text.indices.filter { text[it] == ' ' || text[it] == SOFT_HYPHEN }.map { index ->
        val end = if (text[index] == SOFT_HYPHEN) "-" else ""
        listOf(text.take(index) + end, text.drop(index + 1)).map { it.replace(SOFT_HYPHEN.toString(), "") }
    }
    return twoLines.minByOrNull { lines -> lines.maxOf { it.length } } ?: listOf(text)
}

private const val SOFT_HYPHEN = '\u00AD'

internal fun fittedSingleLineTextSize(
    text: String,
    basePaint: Paint,
    maxWidth: Float,
    maxHeight: Float,
    preferredSizes: List<Float>
): Float {
    val measuringPaint = Paint(basePaint)

    for (size in preferredSizes) {
        measuringPaint.textSize = size
        val textWidth = measuringPaint.measureText(text)
        val textHeight = measuringPaint.fontSpacing
        if (textWidth <= maxWidth && textHeight <= maxHeight) {
            return size
        }
    }

    return preferredSizes.last()
}

internal fun drawProgrammaticIcon(
    canvas: Canvas,
    type: String,
    x: Float,
    y: Float,
    size: Float,
    alpha: Int,
    color: Int = Color.WHITE,
    strokePaint: Paint,
    fillPaint: Paint
) {
    strokePaint.color = color
    strokePaint.alpha = alpha
    fillPaint.color = color
    fillPaint.alpha = alpha
    strokePaint.strokeWidth = maxOf(3f, size * 0.16f)
    val halfSize = size / 2f

    when (type) {
        "home" -> {
            canvas.drawLine(x - halfSize, y - halfSize, x + halfSize, y - halfSize, strokePaint)
            val path = Path().apply {
                moveTo(x, y - halfSize + 5f)
                lineTo(x - halfSize, y + halfSize)
                lineTo(x + halfSize, y + halfSize)
                close()
            }
            canvas.drawPath(path, fillPaint)
        }
        "end" -> {
            canvas.drawLine(x - halfSize, y + halfSize, x + halfSize, y + halfSize, strokePaint)
            val path = Path().apply {
                moveTo(x, y + halfSize - 5f)
                lineTo(x - halfSize, y - halfSize)
                lineTo(x + halfSize, y - halfSize)
                close()
            }
            canvas.drawPath(path, fillPaint)
        }
        "space" -> {
            canvas.drawLine(x - halfSize, y + halfSize / 2f, x + halfSize, y + halfSize / 2f, strokePaint)
            canvas.drawLine(x - halfSize, y, x - halfSize, y + halfSize / 2f, strokePaint)
            canvas.drawLine(x + halfSize, y, x + halfSize, y + halfSize / 2f, strokePaint)
        }
        "enter" -> {
            canvas.drawLine(x + halfSize, y - halfSize, x + halfSize, y + halfSize, strokePaint)
            canvas.drawLine(x + halfSize, y + halfSize, x - halfSize, y + halfSize, strokePaint)
            canvas.drawLine(x - halfSize, y + halfSize, x - halfSize + 6f, y + halfSize - 6f, strokePaint)
            canvas.drawLine(x - halfSize, y + halfSize, x - halfSize + 6f, y + halfSize + 6f, strokePaint)
        }
        "shift" -> {
            val path = Path().apply {
                moveTo(x, y - halfSize)
                lineTo(x - halfSize, y + halfSize / 3f)
                lineTo(x - halfSize / 2f, y + halfSize / 3f)
                lineTo(x - halfSize / 2f, y + halfSize)
                lineTo(x + halfSize / 2f, y + halfSize)
                lineTo(x + halfSize / 2f, y + halfSize / 3f)
                lineTo(x + halfSize, y + halfSize / 3f)
                close()
            }
            canvas.drawPath(path, fillPaint)
        }
        "backspace" -> {
            val path = Path().apply {
                moveTo(x - halfSize * 0.82f, y)
                lineTo(x - halfSize * 0.22f, y - halfSize * 0.72f)
                lineTo(x + halfSize * 0.80f, y - halfSize * 0.72f)
                lineTo(x + halfSize * 0.80f, y + halfSize * 0.72f)
                lineTo(x - halfSize * 0.22f, y + halfSize * 0.72f)
                close()
            }
            canvas.drawPath(path, strokePaint)
            canvas.drawLine(x - halfSize * 0.02f, y - halfSize * 0.26f, x + halfSize * 0.42f, y + halfSize * 0.26f, strokePaint)
            canvas.drawLine(x + halfSize * 0.42f, y - halfSize * 0.26f, x - halfSize * 0.02f, y + halfSize * 0.26f, strokePaint)
        }
        "capslock" -> {
            val path = Path().apply {
                moveTo(x, y - halfSize + 5f)
                lineTo(x - halfSize, y + halfSize / 3f)
                lineTo(x - halfSize / 2f, y + halfSize / 3f)
                lineTo(x - halfSize / 2f, y + halfSize / 2f)
                lineTo(x + halfSize / 2f, y + halfSize / 2f)
                lineTo(x + halfSize / 2f, y + halfSize / 3f)
                lineTo(x + halfSize, y + halfSize / 3f)
                close()
            }
            canvas.drawPath(path, fillPaint)
            canvas.drawLine(x - halfSize, y + halfSize, x + halfSize, y + halfSize, strokePaint)
        }
    }
}

/** The color of a segment. [isInactive] is true while the dial is in use for another direction. */
internal fun segmentColor(colorHex: String, isInactive: Boolean, highEmphasis: Boolean): Int = when {
    !isInactive -> Color.parseColor(colorHex)
    highEmphasis -> Color.parseColor(HighEmphasis.dimmedSegmentHex(colorHex))
    else -> darkenColor(Color.parseColor(colorHex), 0.4f)
}

/** The color of a label on a segment from [segmentColor], with its alpha. */
internal fun labelColor(
    segmentHex: String,
    colorPaletteType: ColorPaletteType,
    isInactive: Boolean,
    highEmphasis: Boolean
): Int {
    if (isInactive && highEmphasis) return Color.parseColor(HighEmphasis.dimmedLabelHex(segmentHex))
    val color = Color.parseColor(ColorPalettes.contrastTextColor(segmentHex, colorPaletteType))
    return if (isInactive) color and 0x00FFFFFF or (INACTIVE_ALPHA shl 24) else color
}

internal const val INACTIVE_ALPHA = 60

internal fun darkenColor(color: Int, factor: Float): Int {
    val alpha = Color.alpha(color)
    val red = (Color.red(color) * factor).toInt().coerceIn(0, 255)
    val green = (Color.green(color) * factor).toInt().coerceIn(0, 255)
    val blue = (Color.blue(color) * factor).toInt().coerceIn(0, 255)
    return Color.argb(alpha, red, green, blue)
}
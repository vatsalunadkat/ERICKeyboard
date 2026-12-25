package com.vatoo.erick

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import com.vatoo.erick.shared.ColorPaletteType
import com.vatoo.erick.shared.ColorPalettes
import com.vatoo.erick.shared.DialLabelFit
import com.vatoo.erick.shared.DialSegment
import com.vatoo.erick.shared.Direction
import com.vatoo.erick.shared.KeyboardMode
import kotlin.math.cos
import kotlin.math.sin

private val rightDialLabelSizes = listOf(20f, 18f, 16f, 14f, 12f)

/** A larger label stays this far from the lines around its segment. */
private const val LABEL_GAP = 5f

internal fun drawRightDial(
    canvas: Canvas,
    centerX: Float,
    centerY: Float,
    baseRadius: Float,
    thumbRadius: Float,
    sixSectionMode: Boolean,
    directions: List<Direction>,
    directions6: List<Direction>,
    activeDirection: Direction,
    keyboardMode: KeyboardMode,
    colorPaletteType: ColorPaletteType,
    activeSegmentPaint: Paint,
    rightSegmentLinePaint: Paint,
    labelTextPaint: Paint,
    iconStrokePaint: Paint,
    iconFillPaint: Paint,
    labelScale: Float,
    highEmphasis: Boolean
) {
    val dialBounds = RectF(centerX - baseRadius, centerY - baseRadius, centerX + baseRadius, centerY + baseRadius)
    val directionOrder = if (sixSectionMode) directions6 else directions
    val sweepAngle = if (sixSectionMode) 60f else 45f
    val startOffset = if (sixSectionMode) -90f else -22.5f

    for (i in directionOrder.indices) {
        val direction = directionOrder[i]
        val startAngle = startOffset + i * sweepAngle
        val isInactive = activeDirection != Direction.NONE && activeDirection != direction
        val colorHex = if (sixSectionMode) {
            ColorPalettes.getColorForDirectionHex6(direction, colorPaletteType)
        } else {
            ColorPalettes.getColorForDirectionHex(direction, colorPaletteType)
        }

        activeSegmentPaint.color = segmentColor(colorHex, isInactive, highEmphasis)
        activeSegmentPaint.alpha = 255
        canvas.drawArc(dialBounds, startAngle, sweepAngle, true, activeSegmentPaint)

        rightSegmentLinePaint.alpha = if (isInactive) INACTIVE_ALPHA else 255
        canvas.drawArc(dialBounds, startAngle, sweepAngle, true, rightSegmentLinePaint)

        val (iconName, label) = if (sixSectionMode) {
            getInfoForDirection6(direction, keyboardMode)
        } else {
            getInfoForDirection(direction, keyboardMode)
        }
        val centerAngle = startAngle + sweepAngle / 2f
        val angleRad = Math.toRadians(centerAngle.toDouble())
        val contentCenterRadius = baseRadius * 0.66f
        val contentCenterX = centerX + cos(angleRad).toFloat() * contentCenterRadius
        val contentCenterY = centerY + sin(angleRad).toFloat() * contentCenterRadius

        drawRightDialContent(
            canvas = canvas,
            iconName = iconName,
            label = label,
            centerX = contentCenterX,
            centerY = contentCenterY,
            // Without high emphasis only the icon is dimmed here, and the text keeps its full color
            textColor = labelColor(colorHex, colorPaletteType, isInactive && highEmphasis, highEmphasis),
            iconAlpha = if (isInactive && !highEmphasis) INACTIVE_ALPHA else 255,
            baseRadius = baseRadius,
            labelScale = labelScale,
            segment = DialSegment(
                innerRadius = thumbRadius + LABEL_GAP,
                outerRadius = baseRadius - LABEL_GAP,
                centerAngleDegrees = centerAngle,
                sweepDegrees = sweepAngle,
                centerRadius = contentCenterRadius,
                sideGap = LABEL_GAP
            ),
            labelTextPaint = labelTextPaint,
            iconStrokePaint = iconStrokePaint,
            iconFillPaint = iconFillPaint
        )
    }
}

private fun drawRightDialContent(
    canvas: Canvas,
    iconName: String,
    label: String,
    centerX: Float,
    centerY: Float,
    textColor: Int,
    iconAlpha: Int,
    baseRadius: Float,
    labelScale: Float,
    segment: DialSegment,
    labelTextPaint: Paint,
    iconStrokePaint: Paint,
    iconFillPaint: Paint
) {
    if (iconName.isEmpty() && label.isEmpty()) return

    val hasIcon = iconName.isNotEmpty()
    val lines = getRightDialLabelLines(label)
    val availableWidth = if (hasIcon) baseRadius * 0.43f else baseRadius * 0.48f
    val availableHeight = if (hasIcon) baseRadius * 0.36f else baseRadius * 0.30f
    val isBigPunctuation = !hasIcon && lines.size == 1 && lines[0].length == 1 && lines[0][0] in ".,<>"
    val textPaint = Paint(labelTextPaint).apply {
        this.color = textColor
        textSize = if (isBigPunctuation) {
            minOf(baseRadius * 0.22f, availableHeight)
        } else {
            fittedTextSize(
                basePaint = labelTextPaint,
                lines = lines,
                maxWidth = availableWidth,
                maxHeight = availableHeight,
                preferredSizes = rightDialLabelSizes
            )
        }
    }

    var lineHeight = textPaint.fontSpacing * 0.9f
    var iconSize = if (hasIcon) minOf(baseRadius * 0.095f, availableHeight * 0.34f) else 0f
    var spacing = if (hasIcon && lines.isNotEmpty()) baseRadius * 0.024f else 0f

    // The icon and the lines grow together, as one block
    var blockCenterX = centerX
    var blockCenterY = centerY
    if (labelScale > 1f) {
        val key = LabelKey("$iconName/$label", textPaint.typeface, textPaint.textSize, labelScale, segment)
        val placement = labelPlacement(key) {
            DialLabelFit.box(
                width = maxOf(iconSize, lines.maxOfOrNull { textPaint.measureText(it) } ?: 0f),
                height = iconSize + spacing + lineHeight * lines.size
            )
        }
        textPaint.textSize *= placement.scale
        lineHeight *= placement.scale
        iconSize *= placement.scale
        spacing *= placement.scale
        val angle = Math.toRadians(segment.centerAngleDegrees.toDouble())
        val outward = placement.centerRadius - segment.centerRadius
        blockCenterX += cos(angle).toFloat() * outward
        blockCenterY += sin(angle).toFloat() * outward
    }

    val totalHeight = iconSize + spacing + lineHeight * lines.size
    var currentCenterY = blockCenterY - totalHeight / 2f

    if (hasIcon) {
        val iconCenterY = currentCenterY + iconSize / 2f
        drawProgrammaticIcon(
            canvas = canvas,
            type = iconName,
            x = blockCenterX,
            y = iconCenterY,
            size = iconSize,
            alpha = iconAlpha,
            color = textColor,
            strokePaint = iconStrokePaint,
            fillPaint = iconFillPaint
        )
        currentCenterY += iconSize + spacing
    }

    lines.forEachIndexed { index, line ->
        val lineCenterY = currentCenterY + lineHeight * index + lineHeight / 2f
        val baseline = lineCenterY - (textPaint.descent() + textPaint.ascent()) / 2f
        canvas.drawText(line, blockCenterX, baseline, textPaint)
    }
}

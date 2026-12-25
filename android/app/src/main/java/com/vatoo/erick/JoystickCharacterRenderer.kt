package com.vatoo.erick

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PathMeasure
import android.graphics.Typeface
import android.util.LruCache
import com.vatoo.erick.shared.ColorPaletteType
import com.vatoo.erick.shared.ColorPalettes
import com.vatoo.erick.shared.DialLabelFit
import com.vatoo.erick.shared.DialLabelPlacement
import com.vatoo.erick.shared.DialSegment
import com.vatoo.erick.shared.Direction
import com.vatoo.erick.shared.LabelPoint
import kotlin.math.cos
import kotlin.math.sin

private val characterPreferredTextSizes = listOf(34f, 32f, 30f, 28f, 26f, 24f, 22f, 20f, 18f)

// A larger label stays off the lines around its segment: half of the outer border, and half of a separator
private const val LABEL_RING_GAP = 5f
private const val LABEL_SIDE_GAP = 3f

/** The distance between the points on the edge of a character, in pixels. */
private const val OUTLINE_STEP = 2f

internal fun drawSixSectionCharacters(
    canvas: Canvas,
    centerX: Float,
    centerY: Float,
    thumbRadius: Float,
    innerHoleRadius: Float,
    splitRadius: Float,
    baseRadius: Float,
    directions: List<Direction>,
    paletteDirections: List<Direction>,
    currentCharsMap: Map<Direction, List<String>>,
    activeDirection: Direction,
    colorPaletteType: ColorPaletteType,
    charTextPaint: Paint,
    labelScale: Float,
    highEmphasis: Boolean
) {
    for (i in directions.indices) {
        val dir = directions[i]
        val startAngle = -90f + i * 60f
        val chars = currentCharsMap[dir] ?: emptyList()
        val isInactive = activeDirection != Direction.NONE && dir != activeDirection

        drawCharacterBand(
            canvas = canvas,
            chars = chars,
            startIndex = 0,
            count = 3,
            paletteDirections = paletteDirections,
            paletteStartIndex = 0,
            ringInnerRadius = splitRadius,
            ringOuterRadius = baseRadius,
            startAngle = startAngle,
            sweepAngle = 20f,
            isInactive = isInactive,
            colorPaletteType = colorPaletteType,
            charTextPaint = charTextPaint,
            labelScale = labelScale,
            highEmphasis = highEmphasis,
            centerX = centerX,
            centerY = centerY,
            useSixSectionPalette = true
        )
        drawCharacterBand(
            canvas = canvas,
            chars = chars,
            startIndex = 3,
            count = 3,
            paletteDirections = paletteDirections,
            paletteStartIndex = 3,
            ringInnerRadius = innerHoleRadius,
            ringOuterRadius = splitRadius,
            startAngle = startAngle,
            sweepAngle = 20f,
            isInactive = isInactive,
            colorPaletteType = colorPaletteType,
            charTextPaint = charTextPaint,
            labelScale = labelScale,
            highEmphasis = highEmphasis,
            centerX = centerX,
            centerY = centerY,
            useSixSectionPalette = true,
            radialBias = 0.58f,
            labelInnerRadius = thumbRadius
        )
    }
}

internal fun drawEightSectionCharacters(
    canvas: Canvas,
    centerX: Float,
    centerY: Float,
    thumbRadius: Float,
    innerHoleRadius: Float,
    innerRingOuterRadius: Float,
    middleRingOuterRadius: Float,
    baseRadius: Float,
    directions: List<Direction>,
    paletteDirections: List<Direction>,
    currentCharsMap: Map<Direction, List<String>>,
    activeDirection: Direction,
    colorPaletteType: ColorPaletteType,
    charTextPaint: Paint,
    labelScale: Float,
    highEmphasis: Boolean
) {
    for (i in directions.indices) {
        val dir = directions[i]
        val startAngle = -22.5f + i * 45f
        val chars = currentCharsMap[dir] ?: emptyList()
        val isInactive = activeDirection != Direction.NONE && dir != activeDirection

        drawCharacterBand(
            canvas = canvas,
            chars = chars,
            startIndex = 0,
            count = 3,
            paletteDirections = paletteDirections,
            paletteStartIndex = 0,
            ringInnerRadius = middleRingOuterRadius,
            ringOuterRadius = baseRadius,
            startAngle = startAngle,
            sweepAngle = 15f,
            isInactive = isInactive,
            colorPaletteType = colorPaletteType,
            charTextPaint = charTextPaint,
            labelScale = labelScale,
            highEmphasis = highEmphasis,
            centerX = centerX,
            centerY = centerY,
            useSixSectionPalette = false
        )
        drawCharacterBand(
            canvas = canvas,
            chars = chars,
            startIndex = 3,
            count = 3,
            paletteDirections = paletteDirections,
            paletteStartIndex = 3,
            ringInnerRadius = innerRingOuterRadius,
            ringOuterRadius = middleRingOuterRadius,
            startAngle = startAngle,
            sweepAngle = 15f,
            isInactive = isInactive,
            colorPaletteType = colorPaletteType,
            charTextPaint = charTextPaint,
            labelScale = labelScale,
            highEmphasis = highEmphasis,
            centerX = centerX,
            centerY = centerY,
            useSixSectionPalette = false
        )
        drawCharacterBand(
            canvas = canvas,
            chars = chars,
            startIndex = 6,
            count = 2,
            paletteDirections = paletteDirections,
            paletteStartIndex = 6,
            ringInnerRadius = innerHoleRadius,
            ringOuterRadius = innerRingOuterRadius,
            startAngle = startAngle,
            sweepAngle = 22.5f,
            isInactive = isInactive,
            colorPaletteType = colorPaletteType,
            charTextPaint = charTextPaint,
            labelScale = labelScale,
            highEmphasis = highEmphasis,
            centerX = centerX,
            centerY = centerY,
            useSixSectionPalette = false,
            labelInnerRadius = thumbRadius
        )
    }
}

private fun drawCharacterBand(
    canvas: Canvas,
    chars: List<String>,
    startIndex: Int,
    count: Int,
    paletteDirections: List<Direction>,
    paletteStartIndex: Int,
    ringInnerRadius: Float,
    ringOuterRadius: Float,
    startAngle: Float,
    sweepAngle: Float,
    isInactive: Boolean,
    colorPaletteType: ColorPaletteType,
    charTextPaint: Paint,
    labelScale: Float,
    highEmphasis: Boolean,
    centerX: Float,
    centerY: Float,
    useSixSectionPalette: Boolean,
    radialBias: Float = 0.5f,
    labelInnerRadius: Float = ringInnerRadius
) {
    for (j in 0 until count) {
        val charStr = chars.getOrNull(startIndex + j) ?: continue
        if (charStr.isBlank()) continue

        val bgDirection = paletteDirections[paletteStartIndex + j]
        val bgHex = if (useSixSectionPalette) {
            ColorPalettes.getColorForDirectionHex6(bgDirection, colorPaletteType)
        } else {
            ColorPalettes.getColorForDirectionHex(bgDirection, colorPaletteType)
        }

        drawCharacterText(
            canvas = canvas,
            charStr = charStr,
            ringInnerRadius = ringInnerRadius,
            ringOuterRadius = ringOuterRadius,
            startAngle = startAngle + (j * sweepAngle),
            sweepAngle = sweepAngle,
            isInactive = isInactive,
            bgHex = bgHex,
            colorPaletteType = colorPaletteType,
            charTextPaint = charTextPaint,
            labelScale = labelScale,
            highEmphasis = highEmphasis,
            labelInnerRadius = labelInnerRadius,
            centerX = centerX,
            centerY = centerY,
            radialBias = radialBias
        )
    }
}

private fun drawCharacterText(
    canvas: Canvas,
    charStr: String,
    ringInnerRadius: Float,
    ringOuterRadius: Float,
    startAngle: Float,
    sweepAngle: Float,
    isInactive: Boolean,
    bgHex: String,
    colorPaletteType: ColorPaletteType,
    charTextPaint: Paint,
    labelScale: Float,
    highEmphasis: Boolean,
    labelInnerRadius: Float,
    centerX: Float,
    centerY: Float,
    radialBias: Float = 0.5f
) {
    var centerRadius = ringInnerRadius + (ringOuterRadius - ringInnerRadius) * radialBias
    val centerAngle = startAngle + sweepAngle / 2f
    val angleRad = Math.toRadians(centerAngle.toDouble())

    val arcWidth = centerRadius * Math.toRadians(sweepAngle.toDouble()).toFloat()
    val ringHeight = ringOuterRadius - ringInnerRadius
    val fittedSize = fittedSingleLineTextSize(
        text = charStr,
        basePaint = charTextPaint,
        maxWidth = arcWidth * 0.72f,
        maxHeight = ringHeight * 0.54f,
        preferredSizes = characterPreferredTextSizes
    )

    val textPaint = Paint(charTextPaint).apply {
        color = labelColor(bgHex, colorPaletteType, isInactive, highEmphasis)
        textSize = fittedSize
    }
    if (labelScale > 1f) {
        val segment = DialSegment(
            innerRadius = labelInnerRadius + LABEL_RING_GAP,
            outerRadius = ringOuterRadius - LABEL_RING_GAP,
            centerAngleDegrees = centerAngle,
            sweepDegrees = sweepAngle,
            centerRadius = centerRadius,
            sideGap = LABEL_SIDE_GAP
        )
        val key = LabelKey(charStr, textPaint.typeface, fittedSize, labelScale, segment)
        val placement = labelPlacement(key) { labelOutline(charStr, textPaint) }
        textPaint.textSize = fittedSize * placement.scale
        centerRadius = placement.centerRadius
    }

    val charX = centerX + cos(angleRad).toFloat() * centerRadius
    val charY = centerY + sin(angleRad).toFloat() * centerRadius
    val baseline = charY - (textPaint.descent() + textPaint.ascent()) / 2f
    canvas.drawText(charStr, charX, baseline, textPaint)
}

internal data class LabelKey(
    val text: String,
    val typeface: Typeface?,
    val textSize: Float,
    val labelScale: Float,
    val segment: DialSegment
)

/** The dials draw all labels again at each move of a thumb, and the placement of a label changes only with its key. */
private val labelPlacements = LruCache<LabelKey, DialLabelPlacement>(500)

internal fun labelPlacement(key: LabelKey, outline: () -> List<LabelPoint>): DialLabelPlacement =
    labelPlacements.get(key) ?: DialLabelFit
        .place(targetScale = key.labelScale, outline = outline(), segment = key.segment)
        .also { labelPlacements.put(key, it) }

/** The edge of the drawn character, measured from the point it is centered on. */
private fun labelOutline(text: String, centeredPaint: Paint): List<LabelPoint> {
    val paint = Paint(centeredPaint).apply { textAlign = Paint.Align.LEFT }
    val path = Path()
    paint.getTextPath(text, 0, text.length, -paint.measureText(text) / 2f, 0f, path)
    val middleY = (paint.descent() + paint.ascent()) / 2f
    val measure = PathMeasure(path, false)
    val position = FloatArray(2)
    val points = mutableListOf<LabelPoint>()
    do {
        val steps = (measure.length / OUTLINE_STEP).toInt() + 1
        for (step in 0 until steps) {
            if (measure.getPosTan(measure.length * step / steps, position, null)) {
                points.add(LabelPoint(position[0], position[1] - middleY))
            }
        }
    } while (measure.nextContour())
    return points
}

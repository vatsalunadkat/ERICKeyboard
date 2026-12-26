package com.vatoo.erick

import android.graphics.Paint
import android.graphics.drawable.GradientDrawable
import android.text.Layout
import android.text.TextPaint
import android.util.TypedValue
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.view.isVisible
import androidx.core.view.marginEnd
import androidx.core.view.marginStart
import com.vatoo.erick.shared.TextFit
import com.vatoo.erick.shared.TextSizePreset
import kotlin.math.max
import kotlin.math.roundToInt

// The suggestions and the block question in the top bar. The preview in the settings shows the suggestions too.

private const val SUGGESTION_SP = 16f
private const val BLOCK_PROMPT_SP = 13f

/**
 * The bar has a surface of its own only in AMOLED Black and over a photo.
 * Its margins in the XML leave the buttons uncovered.
 */
internal fun applyBarSurface(bar: LinearLayout, isDark: Boolean, isPureBlack: Boolean, hasPhoto: Boolean) {
    bar.background = if (isPureBlack || hasPhoto) {
        GradientDrawable().apply {
            cornerRadius = 999f * bar.resources.displayMetrics.density
            setColor(raisedSurfaceColor(isDark, isPureBlack))
        }
    } else {
        null
    }
}

internal fun applySuggestionDividers(suggestionBar: LinearLayout, isPureBlack: Boolean) {
    val color = if (isPureBlack) AmoledColors.RAISED_BORDER else suggestionBar.context.getColor(R.color.suggestion_divider)
    for (index in 0 until suggestionBar.childCount) {
        val child = suggestionBar.getChildAt(index)
        if (child !is TextView) child.setBackgroundColor(color)
    }
}

/** Gives each suggestion the size of [preset], or less when the word does not fit in its third of the bar. */
internal fun fitSuggestions(
    suggestionBar: LinearLayout,
    suggestions: List<TextView>,
    preset: TextSizePreset,
) {
    val dividers = (0 until suggestionBar.childCount).map { suggestionBar.getChildAt(it) }.filter { it !is TextView }
    // One pixel less, because a text view rounds the width of its text up
    val cellWidth = (widthInBar(suggestionBar) - dividers.sumOf { it.layoutParams.width }) / suggestions.size - 1
    suggestions.forEach { view ->
        val paint = paintAtDefault(view, SUGGESTION_SP)
        val scale = TextFit.scale(
            targetScale = preset.previewScale,
            // The new letters of a completion are bold
            width = Layout.getDesiredWidth(view.text, paint),
            height = lineHeight(paint),
            maxWidth = cellWidth.toFloat(),
            maxHeight = barHeight(suggestionBar),
            minScale = 0f,
        )
        view.setTextSize(TypedValue.COMPLEX_UNIT_PX, paint.textSize * scale)
    }
}

/**
 * Gives the question and its visible buttons one size: that of [preset], or less when they do not fit.
 * [isNarrowBar] is true while the wheel button takes a part of the bar.
 */
internal fun fitBlockPrompt(
    prompt: LinearLayout,
    question: TextView,
    buttons: List<TextView>,
    preset: TextSizePreset,
    isNarrowBar: Boolean,
) {
    val visibleButtons = buttons.filter { it.isVisible }
    val text = question.text.toString()
    val questionPaint = paintAtDefault(question, BLOCK_PROMPT_SP)
    val longestLineWidth = max(
        questionPaint.measureText(text.substringBeforeLast(' ')),
        questionPaint.measureText(text.substringAfterLast(' ')),
    )
    val buttonTextWidths = visibleButtons.map { paintAtDefault(it, BLOCK_PROMPT_SP).measureText(it.text.toString()) }
    val scale = TextFit.question(
        textWidth = questionPaint.measureText(text),
        longestLineWidth = longestLineWidth,
        lineHeight = lineHeight(questionPaint),
        buttonTextWidths = buttonTextWidths,
        buttonPadding = (buttons.first().paddingLeft + buttons.first().paddingRight).toFloat(),
        minButtonWidth = buttons.first().minWidth.toFloat(),
        // A text view rounds the width of its text up
        maxWidth = (widthInBar(prompt) - visibleButtons.size - 1).toFloat(),
        maxHeight = barHeight(prompt),
        preset = preset,
        minScale = if (isNarrowBar) TextFit.MIN_NARROW_QUESTION_SCALE else 1f,
    )
    (buttons + question).forEach { it.setTextSize(TypedValue.COMPLEX_UNIT_PX, questionPaint.textSize * scale) }
}

/**
 * The size of a text in a box that keeps its size, such as a top bar button. Android makes the text larger with the
 * system text, but not larger than the box allows. [width] and [height] are those of the text at [defaultSize].
 */
internal fun textSizeInBox(
    defaultSize: Float,
    systemSize: Float,
    width: Float,
    height: Float,
    boxWidth: Float,
    boxHeight: Float,
): Float =
    if (systemSize <= defaultSize) {
        systemSize
    } else {
        defaultSize * TextFit.scale(systemSize / defaultSize, width, height, boxWidth, boxHeight)
    }

/** Android rounds a text size from the XML to whole pixels. A size that the code sets keeps its fraction. */
internal fun textPixels(pixels: Float, fromXml: Boolean): Float = if (fromXml) pixels.roundToInt().toFloat() else pixels

/**
 * Gives [view] the size [sizeSp], or less when its text does not fit in the box, which is in pixels.
 * [fromXml] is for a view whose size at normal system text was that of its XML.
 */
internal fun fitInBox(view: TextView, sizeSp: Float, boxWidth: Float, boxHeight: Float, fromXml: Boolean) {
    val metrics = view.resources.displayMetrics
    val defaultSize = textPixels(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, sizeSp, metrics), fromXml)
    val paint = Paint(view.paint).apply { textSize = defaultSize }
    val size = textSizeInBox(
        defaultSize = defaultSize,
        systemSize = textPixels(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, sizeSp, metrics), fromXml),
        width = paint.measureText(view.text.toString()),
        height = lineHeight(paint),
        boxWidth = boxWidth,
        boxHeight = boxHeight,
    )
    view.setTextSize(TypedValue.COMPLEX_UNIT_PX, size)
}

private fun widthInBar(content: View): Int =
    ((content.parent as? ViewGroup)?.width ?: 0) - content.marginStart - content.marginEnd

private fun barHeight(view: View): Float = view.resources.getDimension(R.dimen.keyboard_top_bar_height)

/** Android rounds a text size from the XML to whole pixels, so this does the same. */
private fun paintAtDefault(view: TextView, sizeSp: Float) = TextPaint(view.paint).apply {
    textSize = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, sizeSp, view.resources.displayMetrics)
        .roundToInt().toFloat()
}

/** A text view with its normal font padding uses this height for one line. */
private fun lineHeight(paint: Paint): Float = paint.fontMetrics.let { it.bottom - it.top }

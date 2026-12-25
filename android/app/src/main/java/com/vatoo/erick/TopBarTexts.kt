package com.vatoo.erick

import android.graphics.Paint
import android.graphics.drawable.GradientDrawable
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
internal fun fitSuggestions(suggestionBar: LinearLayout, suggestions: List<TextView>, preset: TextSizePreset) {
    val dividers = (0 until suggestionBar.childCount).map { suggestionBar.getChildAt(it) }.filter { it !is TextView }
    // One pixel less, because a text view rounds the width of its text up
    val cellWidth = (widthInBar(suggestionBar) - dividers.sumOf { it.layoutParams.width }) / suggestions.size - 1
    suggestions.forEach { view ->
        val paint = paintAtDefault(view, SUGGESTION_SP)
        val scale = TextFit.scale(
            targetScale = preset.previewScale,
            width = paint.measureText(view.text.toString()),
            height = lineHeight(paint),
            maxWidth = cellWidth.toFloat(),
            maxHeight = barHeight(suggestionBar),
        )
        view.setTextSize(TypedValue.COMPLEX_UNIT_PX, paint.textSize * scale)
    }
}

/** Gives the question and its visible buttons one size: that of [preset], or less when they do not fit. */
internal fun fitBlockPrompt(prompt: LinearLayout, question: TextView, buttons: List<TextView>, preset: TextSizePreset) {
    val visibleButtons = buttons.filter { it.isVisible }
    val text = question.text.toString()
    val questionPaint = paintAtDefault(question, BLOCK_PROMPT_SP)
    val scale = TextFit.question(
        textWidth = questionPaint.measureText(text),
        longestLineWidth = max(
            questionPaint.measureText(text.substringBeforeLast(' ')),
            questionPaint.measureText(text.substringAfterLast(' ')),
        ),
        lineHeight = lineHeight(questionPaint),
        buttonTextWidths = visibleButtons.map { paintAtDefault(it, BLOCK_PROMPT_SP).measureText(it.text.toString()) },
        buttonPadding = (buttons.first().paddingLeft + buttons.first().paddingRight).toFloat(),
        minButtonWidth = buttons.first().minWidth.toFloat(),
        // A text view rounds the width of its text up
        maxWidth = (widthInBar(prompt) - visibleButtons.size - 1).toFloat(),
        maxHeight = barHeight(prompt),
        preset = preset,
    )
    (buttons + question).forEach { it.setTextSize(TypedValue.COMPLEX_UNIT_PX, questionPaint.textSize * scale) }
}

private fun widthInBar(content: View): Int =
    ((content.parent as? ViewGroup)?.width ?: 0) - content.marginStart - content.marginEnd

private fun barHeight(view: View): Float = view.resources.getDimension(R.dimen.keyboard_top_bar_height)

/** Android rounds a text size from the XML to whole pixels, so this does the same. */
private fun paintAtDefault(view: TextView, sizeSp: Float) = Paint(view.paint).apply {
    textSize = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, sizeSp, view.resources.displayMetrics)
        .roundToInt().toFloat()
}

/** A text view with its normal font padding uses this height for one line. */
private fun lineHeight(paint: Paint): Float = paint.fontMetrics.let { it.bottom - it.top }

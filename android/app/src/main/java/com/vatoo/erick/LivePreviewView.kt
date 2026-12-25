package com.vatoo.erick

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.util.AttributeSet
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import android.widget.LinearLayout
import android.widget.TextView
import com.vatoo.erick.shared.PreviewBarFit
import com.vatoo.erick.shared.TextFit
import com.vatoo.erick.shared.TextSizePreset
import kotlin.math.ceil

/**
 * The capsule in the top bar with the characters that the dials can type now.
 * The keyboard and the preview in the settings both use it. Its parent is the top bar.
 */
class LivePreviewView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
) : LinearLayout(context, attrs) {

    data class Character(val text: String, val colorHex: String)

    // A change of the style removes the cells, and the next show() builds them again
    var previewSize: TextSizePreset = TextSizePreset.DEFAULT
        set(value) {
            field = value
            removeAllViews()
        }
    var highEmphasis: Boolean = false
        set(value) {
            field = value
            applyBackground()
        }
    var customTypeface: Typeface? = null
        set(value) {
            field = value
            removeAllViews()
        }
    private var isDarkMode = false
    private var isPureBlack = false
    private var lastHighlightedIndex = NO_HIGHLIGHT

    private val defaultVerticalPadding = paddingTop
    private val isDefaultStyle get() = previewSize == TextSizePreset.DEFAULT && !highEmphasis

    fun setTheme(isDarkMode: Boolean, isPureBlack: Boolean) {
        this.isDarkMode = isDarkMode
        this.isPureBlack = isPureBlack
        applyBackground()
    }

    private fun applyBackground() {
        background = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = dpToPx(999f)
            setColor(raisedSurfaceColor(isDarkMode, isPureBlack))
            if (highEmphasis) setStroke(dpToPx(EMPHASIS_BORDER_DP).toInt(), outlineColor())
        }
        removeAllViews()
    }

    private fun outlineColor() = if (isDarkMode) Color.WHITE else Color.BLACK

    fun hide() {
        visibility = View.GONE
        lastHighlightedIndex = NO_HIGHLIGHT
    }

    /** [highlightIndex] is the active character, or [NO_HIGHLIGHT]. */
    fun show(characters: List<Character>, highlightIndex: Int) {
        visibility = View.VISIBLE
        val boldTypeface = Typeface.create(customTypeface ?: Typeface.DEFAULT, Typeface.BOLD)
        val fit = fit(characters.map { it.text }, highlightIndex, boldTypeface)
        if (childCount != characters.size) buildCells(characters.size, boldTypeface)

        characters.forEachIndexed { index, character ->
            val cell = getChildAt(index) as TextView
            val isHighlighted = index == highlightIndex
            cell.text = character.text
            cell.setTextColor(Color.parseColor(character.colorHex))
            cell.minWidth = dpToPx(CELL_DP * fit.cellScale).toInt()
            val spacing = if (index > 0) dpToPx(SPACING_DP * fit.spacingScale).toInt() else 0
            val cellParams = cell.layoutParams as LayoutParams
            if (cellParams.marginStart != spacing) {
                cellParams.marginStart = spacing
                cell.layoutParams = cellParams
            }

            val scale = if (isHighlighted) HIGHLIGHT_ZOOM else 1f
            if ((index == lastHighlightedIndex || isHighlighted) && lastHighlightedIndex != highlightIndex) {
                cell.animate()
                    .scaleX(scale)
                    .scaleY(scale)
                    .setDuration(120)
                    .setInterpolator(AccelerateDecelerateInterpolator())
                    .start()
            } else {
                cell.scaleX = scale
                cell.scaleY = scale
            }
            val textSize = if (isHighlighted) {
                spToPx(HIGHLIGHT_SP) * fit.highlightScale
            } else {
                spToPx(TEXT_SP) * fit.textScale
            }
            cell.setTextSize(TypedValue.COMPLEX_UNIT_PX, textSize)
            cell.translationY = if (isDefaultStyle) 0f else -textSize * INK_OFFSET
        }

        if (!isDefaultStyle) useWholeBarHeight()
        lastHighlightedIndex = highlightIndex
    }

    private fun buildCells(count: Int, boldTypeface: Typeface) {
        removeAllViews()
        gravity = if (isDefaultStyle) Gravity.START or Gravity.TOP else Gravity.CENTER_VERTICAL
        setPadding(paddingLeft, defaultVerticalPadding, paddingRight, defaultVerticalPadding)
        repeat(count) {
            val cell = OutlinedTextView(context).apply {
                typeface = boldTypeface
                gravity = Gravity.CENTER
                includeFontPadding = isDefaultStyle
                strokeColor = outlineColor()
                strokeWidthPx = dpToPx(1.2f)
            }
            addView(cell, LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT))
        }
    }

    /**
     * Gives each cell the height of its line, and uses the padding of the capsule only as far as the bar has room.
     * With a large system font a line can be higher than the bar. A cell that keeps its full height
     * then loses nothing of its character, only the empty space above and below it.
     */
    private fun useWholeBarHeight() {
        var contentHeight = 0
        for (index in 0 until childCount) {
            val cell = getChildAt(index) as TextView
            val lineHeight = ceil(cell.paint.descent() - cell.paint.ascent()).toInt()
            contentHeight = maxOf(contentHeight, lineHeight)
            if (cell.layoutParams.height != lineHeight) {
                cell.layoutParams = cell.layoutParams.apply { height = lineHeight }
            }
        }
        val padding = ((barHeight() - contentHeight) / 2).coerceIn(0, defaultVerticalPadding)
        setPadding(paddingLeft, padding, paddingRight, padding)
    }

    /** The preview must fit between the top bar buttons, and larger text must also fit the height of the bar. */
    private fun fit(texts: List<String>, highlightIndex: Int, boldTypeface: Typeface): PreviewBarFit {
        val barWidth = (parent as? View)?.width ?: 0
        val paint = Paint().apply { typeface = boldTypeface }
        val widths = texts.mapIndexed { index, text ->
            paint.textSize = spToPx(if (index == highlightIndex) HIGHLIGHT_SP else TEXT_SP)
            paint.measureText(text)
        }
        paint.textSize = spToPx(TEXT_SP)
        val textHeight = paint.descent() - paint.ascent()
        paint.textSize = spToPx(HIGHLIGHT_SP)
        val highlightHeight = (paint.descent() - paint.ascent()) * HIGHLIGHT_ZOOM
        return TextFit.previewBar(
            textWidths = widths,
            highlightIndex = highlightIndex,
            textHeight = textHeight,
            highlightHeight = highlightHeight,
            cellWidth = dpToPx(CELL_DP),
            spacing = dpToPx(SPACING_DP),
            maxWidth = barWidth - dpToPx(START_LIMIT_DP + END_LIMIT_DP) - paddingLeft - paddingRight,
            maxHeight = barHeight().toFloat(),
            preset = previewSize,
            highEmphasis = highEmphasis,
        )
    }

    private fun barHeight(): Int = resources.getDimensionPixelSize(R.dimen.keyboard_top_bar_height)

    private fun dpToPx(dp: Float): Float =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dp, resources.displayMetrics)

    private fun spToPx(sp: Float): Float =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, sp, resources.displayMetrics)

    companion object {
        const val NO_HIGHLIGHT = -1
        private const val CELL_DP = 20f
        private const val SPACING_DP = 8f
        private const val TEXT_SP = 17f
        private const val HIGHLIGHT_SP = 21f
        private const val HIGHLIGHT_ZOOM = 1.08f
        private const val EMPHASIS_BORDER_DP = 2f
        // A line has more empty space above its letters than below them. A large character that uses the whole
        // height of the bar moves up by this part of its size, so that the tail of a "p" does not touch the border.
        private const val INK_OFFSET = 0.08f
        // The parts of the top bar that belong to the buttons
        private const val START_LIMIT_DP = 76f
        private const val END_LIMIT_DP = 40f
    }
}

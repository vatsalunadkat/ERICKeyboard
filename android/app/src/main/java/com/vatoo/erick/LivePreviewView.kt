package com.vatoo.erick

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.util.AttributeSet
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.animation.AccelerateDecelerateInterpolator
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.view.updateLayoutParams
import com.vatoo.erick.shared.PreviewBarFit
import com.vatoo.erick.shared.TextFit
import com.vatoo.erick.shared.TextSizePreset
import kotlin.math.ceil
import kotlin.math.roundToInt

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
    /** One more button at the start of the bar. The capsule stays in the middle between the buttons on both sides. */
    var hasWheelButton: Boolean = false
        set(value) {
            if (field == value) return
            field = value
            updateLayoutParams<ViewGroup.MarginLayoutParams> {
                marginStart = dpToPx((startLimitDp() - END_LIMIT_DP) / 2).roundToInt()
            }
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
                textSize(HIGHLIGHT_SP, fit.highlightScale, fit)
            } else {
                textSize(TEXT_SP, fit.textScale, fit)
            }
            cell.setTextSize(TypedValue.COMPLEX_UNIT_PX, textSize)
            cell.translationY = if (isDefaultStyle) 0f else inkOffset(cell, scale)
        }

        if (!isDefaultStyle) useWholeBarHeight()
        lastHighlightedIndex = highlightIndex
    }

    /**
     * Android can make a small sp size larger by a bigger factor than a large one, so the order matters:
     * at Default the scale applies to the sp size, and a larger text is never smaller than that.
     */
    private fun textSize(sizeSp: Float, scale: Float, fit: PreviewBarFit): Float {
        // The cells keep their scale from Default
        val atDefault = spToPx(sizeSp * fit.cellScale)
        return if (isDefaultStyle) atDefault else maxOf(atDefault, spToPx(sizeSp) * scale)
    }

    /** Where the character of [cell] is best to read, with all of its ink inside the bar. */
    private fun inkOffset(cell: TextView, zoom: Float): Float {
        val paint = cell.paint
        val ink = Rect().also { paint.getTextBounds(cell.text.toString(), 0, cell.text.length, it) }
        // The cell centers the line, and the ink is measured from the baseline
        val baseline = -(paint.ascent() + paint.descent()) / 2
        val outline = dpToPx(OUTLINE_DP) / 2
        val border = if (highEmphasis) dpToPx(EMPHASIS_BORDER_DP) else 0f
        return TextFit.inkOffset(
            wanted = -paint.textSize * INK_OFFSET,
            inkTop = (baseline + ink.top - outline) * zoom,
            inkBottom = (baseline + ink.bottom + outline) * zoom,
            maxHeight = barHeight() - 2 * border,
        )
    }

    private fun buildCells(count: Int, boldTypeface: Typeface) {
        removeAllViews()
        gravity = if (isDefaultStyle) Gravity.START or Gravity.TOP else Gravity.CENTER_VERTICAL
        isBaselineAligned = isDefaultStyle
        setPadding(paddingLeft, defaultVerticalPadding, paddingRight, defaultVerticalPadding)
        repeat(count) {
            val cell = OutlinedTextView(context).apply {
                typeface = boldTypeface
                gravity = Gravity.CENTER
                includeFontPadding = isDefaultStyle
                strokeColor = outlineColor()
                strokeWidthPx = dpToPx(OUTLINE_DP)
            }
            addView(cell, LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT))
        }
    }

    /**
     * Gives each cell the space of its line, and uses the padding of the capsule only as far as the bar has room.
     * A text view cuts off what is outside its bounds, such as an accent above its line, so a cell is
     * twice as high as its line, and negative margins take the extra height away again.
     */
    private fun useWholeBarHeight() {
        var contentHeight = 0
        for (index in 0 until childCount) {
            val cell = getChildAt(index) as TextView
            val halfLine = ceil((cell.paint.descent() - cell.paint.ascent()) / 2).toInt()
            val lineHeight = 2 * halfLine
            contentHeight = maxOf(contentHeight, lineHeight)
            val cellParams = cell.layoutParams as LayoutParams
            if (cellParams.height != 2 * lineHeight) {
                cellParams.height = 2 * lineHeight
                cellParams.topMargin = -halfLine
                cellParams.bottomMargin = -halfLine
                cell.layoutParams = cellParams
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
            maxWidth = barWidth - dpToPx(startLimitDp() + END_LIMIT_DP) - paddingLeft - paddingRight,
            maxHeight = barHeight().toFloat(),
            preset = previewSize,
            highEmphasis = highEmphasis,
        )
    }

    private fun startLimitDp(): Float = if (hasWheelButton) START_LIMIT_DP + BUTTON_DP else START_LIMIT_DP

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
        private const val OUTLINE_DP = 1.2f
        private const val EMPHASIS_BORDER_DP = 2f
        // A line has more empty space above its letters than below them. A large character that uses the whole
        // height of the bar moves up by this part of its size, so that the tail of a "p" does not touch the border.
        private const val INK_OFFSET = 0.08f
        // The parts of the top bar that belong to the buttons
        private const val START_LIMIT_DP = 76f
        private const val END_LIMIT_DP = 40f
        private const val BUTTON_DP = 36f
    }
}

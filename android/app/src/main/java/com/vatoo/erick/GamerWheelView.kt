package com.vatoo.erick

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.graphics.Typeface
import android.os.Bundle
import android.util.TypedValue
import android.view.MotionEvent
import android.view.View
import android.widget.Button
import androidx.core.view.ViewCompat
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import androidx.customview.widget.ExploreByTouchHelper
import com.vatoo.erick.shared.Direction
import com.vatoo.erick.shared.GamerField
import com.vatoo.erick.shared.GamerTouch
import com.vatoo.erick.shared.GamerWheelState
import kotlin.math.hypot
import kotlin.math.min

/** The phrase wheel of gamer mode. It fills the dial area, and the shared state machine owns its fields. */
@SuppressLint("ViewConstructor")
class GamerWheelView(context: Context, private val listener: Listener) : View(context) {

    interface Listener {
        /** [x] and [y] start at the center of the wheel, in dp, so that its center is as large as on iOS. */
        fun onTouch(x: Float, y: Float, touch: GamerTouch)

        /** A screen reader chose a field. */
        fun onFieldChosen(direction: Direction)
    }

    private class DrawnField(val field: GamerField, val shape: Path, val ring: Path, val label: WheelLabel)

    private var state = GamerWheelState(emptyList(), Direction.NONE)
    private var isDarkMode = false
    private var isPureBlack = false

    // Kept between draws, and null after a change of one of its inputs
    private var drawnFields: List<DrawnField>? = null

    private val firstFinger = FirstFinger()
    private val fieldPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = dp(RING_DP)
    }
    // Linear text has the same proportions at every size, so one measurement is enough
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.LINEAR_TEXT_FLAG or Paint.SUBPIXEL_TEXT_FLAG).apply {
        textAlign = Paint.Align.CENTER
        typeface = Typeface.DEFAULT_BOLD
    }
    private val screenReaderFields = ScreenReaderFields()

    init {
        ViewCompat.setAccessibilityDelegate(this, screenReaderFields)
    }

    fun show(newState: GamerWheelState) {
        if (newState == state) return
        val hasNewFields = newState.fields != state.fields
        state = newState
        invalidate()
        if (!hasNewFields) return
        drawnFields = null
        screenReaderFields.invalidateRoot()
        if (isShown) announceFields()
    }

    fun setTheme(isDarkMode: Boolean, isPureBlack: Boolean, hasPhoto: Boolean) {
        this.isDarkMode = isDarkMode
        this.isPureBlack = isPureBlack
        // The colors of NumpadPanelView
        setBackgroundColor(
            when {
                hasPhoto -> Color.TRANSPARENT
                isPureBlack -> AmoledColors.BACKGROUND
                isDarkMode -> Color.parseColor("#1C1E20")
                else -> Color.parseColor("#EEF2F4")
            },
        )
        invalidate()
    }

    fun setTextTypeface(typeface: Typeface?) {
        textPaint.typeface = typeface ?: Typeface.DEFAULT_BOLD
        drawnFields = null
        invalidate()
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        drawnFields = null
        screenReaderFields.invalidateRoot()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val fieldColor = when {
            isPureBlack -> AmoledColors.RAISED
            isDarkMode -> Color.parseColor("#3A3D40")
            else -> Color.WHITE
        }
        val textColor = if (isDarkMode) Color.WHITE else Color.parseColor("#1E1E1E")
        canvas.save()
        canvas.translate(width / 2f, height / 2f)
        fieldsToDraw().forEach { drawn ->
            // The highlight swaps light and dark and adds a ring, so it does not need a color
            val isHighlighted = drawn.field.direction == state.highlighted
            fieldPaint.color = if (isHighlighted) textColor else fieldColor
            canvas.drawPath(drawn.shape, fieldPaint)
            if (isHighlighted) {
                ringPaint.color = fieldColor
                canvas.drawPath(drawn.ring, ringPaint)
            }
            textPaint.color = if (isHighlighted) fieldColor else textColor
            drawLabel(canvas, drawn.label)
        }
        canvas.restore()
    }

    private fun drawLabel(canvas: Canvas, label: WheelLabel) {
        textPaint.textSize = label.textSize
        val lineHeight = label.height / label.lines.size
        label.lines.forEachIndexed { index, line ->
            val top = label.centerY - label.height / 2 + index * lineHeight
            canvas.drawText(line, label.centerX, top - textPaint.ascent(), textPaint)
        }
    }

    private fun fieldsToDraw(): List<DrawnField> = drawnFields ?: state.fields.zip(fitLabels()) { field, label ->
        DrawnField(
            field = field,
            shape = fieldPath(field, inset = dp(HALF_GAP_DP), centerRadius = dp(CENTER_RADIUS_DP)),
            ring = fieldPath(field, inset = dp(RING_INSET_DP), centerRadius = dp(CENTER_RADIUS_DP + RING_INSET_DP)),
            label = label,
        )
    }.also { drawnFields = it }

    private fun fitLabels(): List<WheelLabel> {
        textPaint.textSize = MEASURED_TEXT_SIZE
        return fitWheelLabels(
            labels = state.fields.map { it.label },
            centers = state.fields.map { it.centerDegrees },
            width = width.toFloat(),
            height = height.toFloat(),
            inset = dp(LABEL_INSET_DP),
            centerRadius = dp(CENTER_RADIUS_DP + LABEL_INSET_DP),
            lineHeight = (textPaint.descent() - textPaint.ascent()) / MEASURED_TEXT_SIZE,
            measure = { textPaint.measureText(it) / MEASURED_TEXT_SIZE },
        )
    }

    private fun fieldPath(field: GamerField, inset: Float, centerRadius: Float): Path {
        val corners = wheelFieldShape(field.centerDegrees, width.toFloat(), height.toFloat(), inset)
        val center = Path().apply { addCircle(0f, 0f, centerRadius, Path.Direction.CW) }
        return roundedPath(corners).apply { op(center, Path.Op.DIFFERENCE) }
    }

    private fun roundedPath(corners: List<WheelPoint>) = Path().apply {
        corners.forEachIndexed { index, corner ->
            val before = towards(corner, corners[(index + corners.size - 1) % corners.size])
            val after = towards(corner, corners[(index + 1) % corners.size])
            if (index == 0) moveTo(before.x, before.y) else lineTo(before.x, before.y)
            quadTo(corner.x, corner.y, after.x, after.y)
        }
        close()
    }

    /** The point where the round corner at [corner] ends, on the side to [next]. */
    private fun towards(corner: WheelPoint, next: WheelPoint): WheelPoint {
        val length = hypot(next.x - corner.x, next.y - corner.y)
        if (length == 0f) return corner
        val part = min(dp(CORNER_DP), length / 2) / length
        return WheelPoint(corner.x + (next.x - corner.x) * part, corner.y + (next.y - corner.y) * part)
    }

    // A touch here is a flick and not a click. Screen readers choose a field through ScreenReaderFields.
    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean {
        val touch = firstFinger.touchFor(event.actionMasked, event.getPointerId(event.actionIndex)) ?: return true
        val index = firstFinger.pointerId?.let(event::findPointerIndex) ?: event.actionIndex
        val density = resources.displayMetrics.density
        listener.onTouch((event.getX(index) - width / 2f) / density, (event.getY(index) - height / 2f) / density, touch)
        return true
    }

    override fun dispatchHoverEvent(event: MotionEvent): Boolean =
        screenReaderFields.dispatchHoverEvent(event) || super.dispatchHoverEvent(event)

    /** The focus of a screen reader stays on its field, so without this the user does not hear that the page changed. */
    @Suppress("DEPRECATION")
    private fun announceFields() = announceForAccessibility(state.fields.joinToString { it.spokenName })

    /** Makes each field a button for screen readers. The id of a field is its index. */
    private inner class ScreenReaderFields : ExploreByTouchHelper(this@GamerWheelView) {
        override fun getVirtualViewAt(x: Float, y: Float): Int =
            wheelDirectionAt(x - width / 2f, y - height / 2f, dp(CENTER_RADIUS_DP))
                ?.let { direction -> state.fields.indexOfFirst { it.direction == direction } }
                ?.takeIf { it >= 0 } ?: INVALID_ID

        override fun getVisibleVirtualViews(virtualViewIds: MutableList<Int>) {
            virtualViewIds += state.fields.indices
        }

        override fun onPopulateNodeForVirtualView(virtualViewId: Int, node: AccessibilityNodeInfoCompat) {
            val drawn = fieldsToDraw().getOrNull(virtualViewId)
            node.className = Button::class.java.name
            node.contentDescription = drawn?.field?.spokenName.orEmpty()
            node.addAction(AccessibilityNodeInfoCompat.ACTION_CLICK)
            @Suppress("DEPRECATION")
            node.setBoundsInParent(drawn?.let { labelBounds(it.label) } ?: Rect())
        }

        override fun onPerformActionForVirtualView(virtualViewId: Int, action: Int, arguments: Bundle?): Boolean {
            val field = state.fields.getOrNull(virtualViewId)
            if (action != AccessibilityNodeInfoCompat.ACTION_CLICK || field == null) return false
            listener.onFieldChosen(field.direction)
            return true
        }
    }

    /** The box of the label is always inside its field. A box around the whole field would cover the next field too. */
    private fun labelBounds(label: WheelLabel): Rect {
        val left = width / 2f + label.centerX - label.width / 2
        val top = height / 2f + label.centerY - label.height / 2
        return Rect(left.toInt(), top.toInt(), (left + label.width).toInt(), (top + label.height).toInt())
    }

    private fun dp(value: Float): Float =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value, resources.displayMetrics)

    private companion object {
        // The dead zone of the shared state machine
        const val CENTER_RADIUS_DP = 40f
        const val MEASURED_TEXT_SIZE = 100f
        const val HALF_GAP_DP = 2f
        const val CORNER_DP = 10f
        const val RING_DP = 3f
        const val RING_INSET_DP = 5.5f
        const val LABEL_INSET_DP = 9f
    }
}

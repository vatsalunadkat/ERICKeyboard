package com.vatoo.erick

import android.content.Context
import android.util.AttributeSet
import android.view.View
import android.widget.FrameLayout
import com.vatoo.erick.shared.KeyboardHeightScale
import kotlin.math.roundToInt

/**
 * The area below the top bar that holds the dials or the emoji panel.
 * Its height is the height the dials ask for, changed by the keyboard height setting.
 */
class DialAreaLayout @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
) : FrameLayout(context, attrs) {

    var heightScale: Float = KeyboardHeightScale.DEFAULT
        set(value) {
            if (field == value) return
            field = value
            requestLayout()
        }

    private companion object {
        val UNLIMITED_HEIGHT = MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED)
    }

    private lateinit var dialRow: View

    override fun onFinishInflate() {
        super.onFinishInflate()
        dialRow = findViewById(R.id.joystick_row)
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        // Measure the dials even while the emoji panel hides them, so both get the same height.
        // No height limit here: Android measures again inside the window that this height made,
        // and a limit would apply the scale a second time.
        measureChildWithMargins(dialRow, widthMeasureSpec, 0, UNLIMITED_HEIGHT, 0)
        val topBarHeight = resources.getDimensionPixelSize(R.dimen.keyboard_top_bar_height)
        val keyboardHeight = KeyboardHeightScale.targetHeight(
            defaultHeight = (dialRow.measuredHeight + topBarHeight).toFloat(),
            scale = heightScale,
            screenHeight = resources.displayMetrics.heightPixels.toFloat(),
        ).roundToInt()
        val height = resolveSize(keyboardHeight - topBarHeight, heightMeasureSpec)
        super.onMeasure(widthMeasureSpec, MeasureSpec.makeMeasureSpec(height, MeasureSpec.EXACTLY))
    }
}

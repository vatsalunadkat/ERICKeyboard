package com.vatoo.erick

import android.content.Context
import android.os.Build
import android.util.AttributeSet
import android.view.View
import android.view.WindowInsets
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.LinearLayout
import com.vatoo.erick.shared.DialSizePreset
import com.vatoo.erick.shared.KeyboardHeightScale
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * The area below the top bar that holds the dials, the emoji panel, the number pad or the phrase wheel.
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

    /** A larger size gives the dials a part of the empty space beside, between, above and below them. */
    var dialSize: DialSizePreset = DialSizePreset.DEFAULT
        set(value) {
            if (field == value) return
            field = value
            applyDialSpacing()
        }

    private companion object {
        val UNLIMITED_HEIGHT = MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED)

        /** The app above keeps the rest. In landscape, an app that has no room left closes the keyboard at once. */
        const val MAX_SHARE_OF_AVAILABLE_HEIGHT = 0.7f
    }

    private lateinit var dialRow: LinearLayout
    private var defaultPadding = 0
    private var defaultGap = 0

    override fun onFinishInflate() {
        super.onFinishInflate()
        dialRow = findViewById(R.id.joystick_row)
        defaultPadding = dialRow.paddingLeft
        defaultGap = leftDialParams().marginEnd
    }

    private fun leftDialParams() = dialRow.getChildAt(0).layoutParams as LinearLayout.LayoutParams

    private fun rightDialParams() = dialRow.getChildAt(1).layoutParams as LinearLayout.LayoutParams

    private fun applyDialSpacing() {
        val sidePadding = (defaultPadding * dialSize.emptySpaceScale).roundToInt()
        val gap = (defaultGap * dialSize.emptySpaceScale).roundToInt()
        val left = leftDialParams()
        val right = rightDialParams()
        left.marginEnd = gap
        right.marginStart = gap
        // The row is as high as the left dial is wide. Take what this dial gains from the padding above
        // and below it, so that the keyboard keeps its height.
        val freedWidth = 2 * (defaultPadding - sidePadding) + 2 * (defaultGap - gap)
        val leftGain = (freedWidth * left.weight / (left.weight + right.weight)).roundToInt()
        val top = defaultPadding - leftGain / 2
        val bottom = defaultPadding - (leftGain - leftGain / 2)
        dialRow.setPadding(sidePadding, top, sidePadding, bottom)
        dialRow.requestLayout()
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        // Measure the dials even while a panel hides them, so all of them get the same height.
        // No height limit here: Android measures again inside the window that this height made,
        // and a limit would apply the scale a second time.
        measureChildWithMargins(dialRow, widthMeasureSpec, 0, UNLIMITED_HEIGHT, 0)
        val topBarHeight = resources.getDimensionPixelSize(R.dimen.keyboard_top_bar_height)
        val availableHeight = availableHeight()
        val scaledHeight = KeyboardHeightScale.targetHeight(
            defaultHeight = min(dialRow.measuredHeight + topBarHeight, availableHeight).toFloat(),
            scale = heightScale,
            screenHeight = resources.displayMetrics.heightPixels.toFloat(),
        )
        val keyboardHeight = min(scaledHeight, availableHeight * MAX_SHARE_OF_AVAILABLE_HEIGHT).roundToInt()
        val height = resolveSize(keyboardHeight - topBarHeight, heightMeasureSpec)
        super.onMeasure(widthMeasureSpec, MeasureSpec.makeMeasureSpec(height, MeasureSpec.EXACTLY))
    }

    /**
     * The height the keyboard can get on this screen. In landscape the dials ask for more than that,
     * and a scale of the height they ask for would change nothing that the user can see.
     */
    private fun availableHeight(): Int {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return resources.displayMetrics.heightPixels
        val metrics = context.getSystemService(WindowManager::class.java).currentWindowMetrics
        val bars = metrics.windowInsets.getInsetsIgnoringVisibility(WindowInsets.Type.systemBars())
        // The bar with Android's hide and switch buttons is taller, and only the keyboard's own window knows it
        val keyboardBar = rootWindowInsets?.getInsets(WindowInsets.Type.captionBar())?.bottom ?: 0
        return metrics.bounds.height() - bars.top - max(bars.bottom, keyboardBar)
    }
}

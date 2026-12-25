package com.vatoo.erick

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.view.MotionEvent
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.view.isVisible
import com.vatoo.erick.shared.ColorPaletteType
import com.vatoo.erick.shared.ColorPalettes
import com.vatoo.erick.shared.CustomLayout
import com.vatoo.erick.shared.DialSectionMode
import com.vatoo.erick.shared.DialSizePreset
import com.vatoo.erick.shared.Direction
import com.vatoo.erick.shared.KeyboardLanguage
import com.vatoo.erick.shared.KeyboardLogic
import com.vatoo.erick.shared.KeyboardMode
import com.vatoo.erick.shared.LayoutType
import com.vatoo.erick.shared.TextSizePreset
import kotlin.math.hypot

/** Everything that changes how the keyboard looks in the preview. */
internal data class KeyboardPreviewStyle(
    val labelSize: TextSizePreset,
    val previewSize: TextSizePreset,
    val dialSize: DialSizePreset,
    val highEmphasis: Boolean,
    val themeMode: String,
    val fontPreference: String,
    val paletteType: ColorPaletteType,
    val customPaletteColors: String,
    val sixSectionMode: Boolean,
    val layoutType: LayoutType,
    val customLayout: CustomLayout?,
    val language: KeyboardLanguage,
    val leftHandedMode: Boolean,
    val heightScale: Float,
    val suggestions: List<String>,
)

/**
 * The top bar texts and the dials of the keyboard, to try the size settings. It uses the views of the keyboard,
 * but it has no state machine and no input connection, so a touch on a dial cannot type anything.
 */
@SuppressLint("ViewConstructor")
internal class KeyboardPreviewView(context: Context) : LinearLayout(context) {
    private val logic = KeyboardLogic()
    private var style: KeyboardPreviewStyle? = null

    // The preview keeps the last directions, so that it always shows a row with an active character
    private var letterDirection = Direction.N
    private var colorDirection = Direction.N

    private val capsule: LivePreviewView
    private val suggestionBar: LinearLayout
    private val suggestionViews: List<TextView>
    private val dialArea: DialAreaLayout
    private val leftJoystick: JoystickView
    private val rightJoystick: JoystickView

    init {
        orientation = VERTICAL
        inflate(context, R.layout.keyboard_preview, this)
        capsule = findViewById(R.id.live_preview_capsule)
        suggestionBar = findViewById(R.id.suggestion_bar)
        suggestionViews = listOf(R.id.suggestion_1, R.id.suggestion_2, R.id.suggestion_3).map { findViewById(it) }
        dialArea = findViewById(R.id.keyboard_content_container)
        leftJoystick = findViewById(R.id.left_joystick)
        rightJoystick = findViewById(R.id.right_joystick)

        suggestionBar.isVisible = true
        findViewById<View>(R.id.suggestion_label).isVisible = false
        suggestionViews.forEach {
            it.isClickable = false
            it.isFocusable = false
        }
        listOf(leftJoystick, rightJoystick).forEach { joystick ->
            joystick.setOnTouchListener { view, event ->
                view.performClick()
                moveThumb(joystick, event)
                true
            }
        }
        for (index in 0 until childCount) {
            getChildAt(index).importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS
        }
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_YES
    }

    fun show(newStyle: KeyboardPreviewStyle) {
        if (newStyle == style) return
        style = newStyle
        applyCustomPalette(newStyle.customPaletteColors)
        logic.activeLanguage = newStyle.language
        logic.dialSectionMode =
            if (newStyle.sixSectionMode) DialSectionMode.SIX_SECTION else DialSectionMode.EIGHT_SECTION
        if (letterDirection !in logic.getDirections()) letterDirection = Direction.N
        if (colorDirection !in logic.getDirections()) colorDirection = Direction.N

        val isDark = isDarkTheme(context, newStyle.themeMode)
        val isPureBlack = newStyle.themeMode == PreferencesManager.THEME_AMOLED
        val typeface = typefaceFor(context, newStyle.fontPreference)

        setBackgroundColor(keyboardBackgroundColor(isDark, isPureBlack))
        capsule.setTheme(isDark, isPureBlack)
        capsule.customTypeface = typeface
        capsule.previewSize = newStyle.previewSize
        capsule.highEmphasis = newStyle.highEmphasis

        applyBarSurface(suggestionBar, isDark, isPureBlack, hasPhoto = false)
        applySuggestionDividers(suggestionBar, isPureBlack)
        suggestionViews.forEachIndexed { index, view ->
            view.text = newStyle.suggestions.getOrElse(index) { "" }
            view.setTextColor(if (isDark) Color.WHITE else Color.parseColor("#333333"))
        }

        dialArea.heightScale = newStyle.heightScale
        dialArea.dialSize = newStyle.dialSize
        leftJoystick.isRightSide = newStyle.leftHandedMode
        rightJoystick.isRightSide = !newStyle.leftHandedMode
        listOf(leftJoystick, rightJoystick).forEach { joystick ->
            joystick.isDarkMode = isDark
            joystick.isPureBlack = isPureBlack
            joystick.customTypeface = typeface
            joystick.colorPaletteType = newStyle.paletteType
            joystick.sixSectionMode = newStyle.sixSectionMode
            joystick.layoutType = newStyle.layoutType
            joystick.keyboardLanguage = newStyle.language
            joystick.customLayout = newStyle.customLayout
            joystick.labelSize = newStyle.labelSize
            joystick.dialSize = newStyle.dialSize
            joystick.highEmphasis = newStyle.highEmphasis
            joystick.invalidate()
        }
        updateTexts()
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        // The texts are fitted to the width of the bar, and the bar gets its width after this call
        if (w != oldw) post { updateTexts() }
    }

    private fun moveThumb(joystick: JoystickView, event: MotionEvent) {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE -> {
                parent?.requestDisallowInterceptTouchEvent(true)
                val dx = event.x - joystick.width / 2f
                val dy = event.y - joystick.height / 2f
                joystick.updateThumb(dx, dy)
                val direction = if (hypot(dx, dy) > START_DISTANCE) logic.getDirectionFromXY(dx, dy) else Direction.NONE
                joystick.activeDirection = direction
                if (direction != Direction.NONE) {
                    if (joystick.isRightSide) colorDirection = direction else letterDirection = direction
                }
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                joystick.resetThumb()
                joystick.activeDirection = Direction.NONE
            }
        }
        updateTexts()
    }

    private fun updateTexts() {
        val style = style ?: return
        val letters = logic.getCharactersForDirection(
            letterDirection, KeyboardMode.NORMAL, style.layoutType, style.customLayout,
        )
        val shown = logic.getDirections()
            .mapIndexed { index, direction -> direction to letters.getOrNull(index).orEmpty() }
            .filter { (_, text) -> text.isNotBlank() }
        if (shown.isEmpty()) {
            capsule.hide()
        } else {
            capsule.show(
                characters = shown.map { (direction, text) ->
                    val color = if (style.sixSectionMode) {
                        ColorPalettes.getColorForDirectionHex6(direction, style.paletteType)
                    } else {
                        ColorPalettes.getColorForDirectionHex(direction, style.paletteType)
                    }
                    LivePreviewView.Character(text, color)
                },
                highlightIndex = shown.indexOfFirst { (direction, _) -> direction == colorDirection },
            )
        }
        fitSuggestions(suggestionBar, suggestionViews, style.previewSize)
    }

    private companion object {
        /** The keyboard ignores a touch closer to the center of the dial than this. */
        const val START_DISTANCE = 40f
    }
}

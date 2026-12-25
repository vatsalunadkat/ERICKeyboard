package com.vatoo.erick

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.InsetDrawable
import android.util.AttributeSet
import android.util.TypedValue
import android.view.Gravity
import android.view.MotionEvent
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.widget.TextViewCompat
import com.vatoo.erick.shared.NumpadAction
import com.vatoo.erick.shared.NumpadKey
import com.vatoo.erick.shared.NumpadLayout

/** The number pad. It fills the dial area, and the shared [NumpadLayout] owns its keys. */
class NumpadPanelView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : LinearLayout(context, attrs, defStyleAttr) {

    interface Listener {
        fun onKey(key: NumpadKey)
        fun onBackspacePressStarted()
        fun onBackspacePressEnded()
        fun onBackspacePressCancelled()
    }

    private var listener: Listener? = null
    private var currentLanguageKey: String = PreferencesManager.LANGUAGE_ENGLISH
    private var isDarkMode: Boolean = false
    private var isPureBlack: Boolean = false
    private var hasPhoto: Boolean = false
    private var currentTypeface: Typeface? = null
    private var pageIndex = 0
    private val keyViews = mutableListOf<Pair<NumpadKey, TextView>>()

    init {
        orientation = VERTICAL
        // Digits keep their order when the phone uses a right-to-left language
        layoutDirection = LAYOUT_DIRECTION_LTR
        rebuildKeys()
    }

    fun setListener(listener: Listener) {
        this.listener = listener
    }

    fun setLanguageKey(languageKey: String) {
        if (currentLanguageKey == languageKey) return
        currentLanguageKey = languageKey
        applyLabels()
    }

    fun setTheme(isDarkMode: Boolean, isPureBlack: Boolean, hasPhoto: Boolean) {
        this.isDarkMode = isDarkMode
        this.isPureBlack = isPureBlack
        this.hasPhoto = hasPhoto
        applyVisualStyle()
    }

    fun setTextTypeface(typeface: Typeface?) {
        currentTypeface = typeface
        applyVisualStyle()
    }

    fun showFirstPage() = showPage(0)

    private fun showPage(index: Int) {
        if (pageIndex == index) return
        pageIndex = index
        rebuildKeys()
    }

    private fun rebuildKeys() {
        removeAllViews()
        keyViews.clear()
        NumpadLayout.pages[pageIndex].forEach { row ->
            val rowView = LinearLayout(context)
            row.forEachIndexed { column, key ->
                val keyView = createKeyView(key)
                keyViews += key to keyView
                // The outer keys get the space at the edge too, so every touch on the pad belongs to a key
                val edgeWidth = if (column == 0 || column == row.lastIndex) dp(EDGE_DP) else 0
                rowView.addView(keyView, LayoutParams(edgeWidth, LayoutParams.MATCH_PARENT, 1f))
            }
            addView(rowView, LayoutParams(LayoutParams.MATCH_PARENT, 0, 1f))
        }
        applyLabels()
        applyVisualStyle()
    }

    private fun createKeyView(key: NumpadKey) = TextView(context).apply {
        gravity = Gravity.CENTER
        maxLines = 1
        includeFontPadding = false
        // The rows get low on a small keyboard, and a system font size can be large
        TextViewCompat.setAutoSizeTextTypeUniformWithConfiguration(
            this, MIN_TEXT_SP, MAX_TEXT_SP, 1, TypedValue.COMPLEX_UNIT_SP,
        )
        isFocusable = true
        // The keyboard has its own sound setting, so the system's click must not play too
        isSoundEffectsEnabled = false
        when (key.action) {
            NumpadAction.BACKSPACE -> setUpBackspace(this)
            NumpadAction.CHANGE_PAGE -> setOnClickListener {
                listener?.onKey(key)
                showPage((pageIndex + 1) % NumpadLayout.pages.size)
            }
            NumpadAction.SPACE, null -> setOnClickListener { listener?.onKey(key) }
        }
    }

    // The touch listener does not call performClick: a click is a second way in, for screen readers
    @SuppressLint("ClickableViewAccessibility")
    private fun setUpBackspace(view: TextView) {
        view.setOnClickListener {
            listener?.onBackspacePressStarted()
            listener?.onBackspacePressEnded()
        }
        view.setOnTouchListener { _, event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> listener?.onBackspacePressStarted()
                MotionEvent.ACTION_UP -> listener?.onBackspacePressEnded()
                MotionEvent.ACTION_CANCEL -> listener?.onBackspacePressCancelled()
            }
            true
        }
    }

    private fun applyLabels() {
        keyViews.forEach { (key, view) ->
            view.text = erickText(currentLanguageKey, key.label)
            view.contentDescription = erickText(currentLanguageKey, key.spokenName)
        }
    }

    private fun applyVisualStyle() {
        // The colors of the panel and of the buttons in EmojiPanelView
        setBackgroundColor(
            when {
                hasPhoto -> Color.TRANSPARENT
                isPureBlack -> AmoledColors.BACKGROUND
                isDarkMode -> Color.parseColor("#1C1E20")
                else -> Color.parseColor("#EEF2F4")
            },
        )
        val keyColor = when {
            isPureBlack -> AmoledColors.RAISED
            isDarkMode -> Color.parseColor("#3A3D40")
            else -> Color.WHITE
        }
        val textColor = if (isDarkMode) Color.WHITE else Color.parseColor("#1E1E1E")
        keyViews.forEachIndexed { index, (_, view) ->
            view.setTextColor(textColor)
            view.typeface = currentTypeface ?: Typeface.DEFAULT_BOLD
            val surface = GradientDrawable().apply {
                cornerRadius = dp(10).toFloat()
                setColor(keyColor)
            }
            // The space between two keys belongs to the keys, so a touch there still counts
            val column = index % NumpadLayout.COLUMNS
            val left = if (column == 0) dp(3) + dp(EDGE_DP) else dp(3)
            val right = if (column == NumpadLayout.COLUMNS - 1) dp(3) + dp(EDGE_DP) else dp(3)
            view.background = InsetDrawable(surface, left, dp(2), right, dp(2))
        }
    }

    private fun dp(value: Int): Int =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value.toFloat(), resources.displayMetrics).toInt()

    private companion object {
        const val MIN_TEXT_SP = 10
        const val MAX_TEXT_SP = 22
        const val EDGE_DP = 6
    }
}

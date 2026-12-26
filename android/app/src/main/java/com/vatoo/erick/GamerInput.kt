package com.vatoo.erick

import android.view.KeyEvent
import android.view.MotionEvent
import com.vatoo.erick.shared.ControllerButton
import com.vatoo.erick.shared.GamerTouch
import com.vatoo.erick.shared.KeyboardStateMachine

/** The user does not see the keyboard, so nothing that is held now may choose, type or delete. */
internal fun KeyboardStateMachine.endInputOfHiddenKeyboard() {
    closeGamerWheel()
    cancelSticks()
    cancelTouch(isLeft = true)
    cancelTouch(isLeft = false)
}

/** Follows the first finger on the phrase wheel. Any other finger does nothing. */
internal class FirstFinger {
    var pointerId: Int? = null
        private set

    /** [changedPointerId] is the finger that went down or up. Returns null when the wheel has nothing to do. */
    fun touchFor(actionMasked: Int, changedPointerId: Int): GamerTouch? {
        if (actionMasked == MotionEvent.ACTION_DOWN) pointerId = changedPointerId
        val first = pointerId ?: return null
        return when (actionMasked) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE -> GamerTouch.DOWN_OR_MOVE
            MotionEvent.ACTION_UP, MotionEvent.ACTION_POINTER_UP ->
                if (changedPointerId == first) GamerTouch.UP.also { pointerId = null } else null
            MotionEvent.ACTION_CANCEL -> GamerTouch.CANCEL.also { pointerId = null }
            else -> null
        }
    }
}

/**
 * Makes one press of a held controller button, and keeps the repeats and the release of a press from the app
 * when ERICK used it.
 */
internal class ControllerButtonPresses {
    private val usedKeyCodes = mutableSetOf<Int>()

    /** Returns whether ERICK keeps the event. [press] returns whether ERICK used the button. */
    fun onDown(
        keyCode: Int,
        repeatCount: Int,
        isKeyboardVisible: Boolean,
        press: (ControllerButton) -> Boolean,
    ): Boolean {
        val button = when (keyCode) {
            KeyEvent.KEYCODE_BUTTON_SELECT -> ControllerButton.SELECT
            KeyEvent.KEYCODE_BUTTON_A -> ControllerButton.A
            KeyEvent.KEYCODE_BUTTON_B -> ControllerButton.B
            else -> return false
        }
        if (repeatCount == 0) {
            // The release of the last press can get lost, for example when the user goes to another app
            usedKeyCodes -= keyCode
            if (isKeyboardVisible && press(button)) usedKeyCodes += keyCode
        }
        return keyCode in usedKeyCodes
    }

    fun onUp(keyCode: Int): Boolean = usedKeyCodes.remove(keyCode)
}

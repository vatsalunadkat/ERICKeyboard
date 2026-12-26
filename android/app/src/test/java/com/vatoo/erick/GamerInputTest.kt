package com.vatoo.erick

import android.view.KeyEvent
import android.view.MotionEvent
import com.vatoo.erick.shared.ControllerButton
import com.vatoo.erick.shared.GamerTouch
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GamerInputTest {
    private val finger = FirstFinger()
    private val presses = mutableListOf<ControllerButton>()
    private var isUsed = true
    private val buttons = ControllerButtonPresses()

    private fun down(keyCode: Int, repeatCount: Int = 0, isKeyboardVisible: Boolean = true) =
        buttons.onDown(keyCode, repeatCount, isKeyboardVisible) {
            presses += it
            isUsed
        }

    @Test
    fun aSecondFingerDoesNothing() {
        assertEquals(GamerTouch.DOWN_OR_MOVE, finger.touchFor(MotionEvent.ACTION_DOWN, 0))
        assertNull(finger.touchFor(MotionEvent.ACTION_POINTER_DOWN, 1))
        assertEquals(0, finger.pointerId)
        assertNull(finger.touchFor(MotionEvent.ACTION_POINTER_UP, 1))
        assertEquals(GamerTouch.DOWN_OR_MOVE, finger.touchFor(MotionEvent.ACTION_MOVE, 0))
        assertEquals(GamerTouch.UP, finger.touchFor(MotionEvent.ACTION_UP, 0))
    }

    @Test
    fun theFingerThatStaysAfterTheFirstOneDoesNothing() {
        finger.touchFor(MotionEvent.ACTION_DOWN, 0)
        finger.touchFor(MotionEvent.ACTION_POINTER_DOWN, 1)
        assertEquals(GamerTouch.UP, finger.touchFor(MotionEvent.ACTION_POINTER_UP, 0))
        assertNull(finger.touchFor(MotionEvent.ACTION_MOVE, 1))
        assertNull(finger.touchFor(MotionEvent.ACTION_UP, 1))
        assertEquals(GamerTouch.DOWN_OR_MOVE, finger.touchFor(MotionEvent.ACTION_DOWN, 0))
    }

    @Test
    fun aTouchThatTheSystemTakesIsCancelled() {
        finger.touchFor(MotionEvent.ACTION_DOWN, 0)
        assertEquals(GamerTouch.CANCEL, finger.touchFor(MotionEvent.ACTION_CANCEL, 0))
        assertNull(finger.touchFor(MotionEvent.ACTION_MOVE, 0))
    }

    @Test
    fun aHeldButtonIsOnePressAndItsReleaseStaysWithErick() {
        assertTrue(down(KeyEvent.KEYCODE_BUTTON_SELECT))
        assertTrue(down(KeyEvent.KEYCODE_BUTTON_SELECT, repeatCount = 1))
        assertTrue(down(KeyEvent.KEYCODE_BUTTON_SELECT, repeatCount = 2, isKeyboardVisible = false))
        assertTrue(buttons.onUp(KeyEvent.KEYCODE_BUTTON_SELECT))
        assertFalse(buttons.onUp(KeyEvent.KEYCODE_BUTTON_SELECT))
        assertEquals(listOf(ControllerButton.SELECT), presses)
    }

    @Test
    fun aButtonThatErickDoesNotUseGoesToTheApp() {
        isUsed = false
        assertFalse(down(KeyEvent.KEYCODE_BUTTON_A))
        // The wheel can open while the button is held
        isUsed = true
        assertFalse(down(KeyEvent.KEYCODE_BUTTON_A, repeatCount = 1))
        assertFalse(buttons.onUp(KeyEvent.KEYCODE_BUTTON_A))
        assertEquals(listOf(ControllerButton.A), presses)
    }

    @Test
    fun aHiddenKeyboardTakesNoButton() {
        assertFalse(down(KeyEvent.KEYCODE_BUTTON_B, isKeyboardVisible = false))
        assertFalse(buttons.onUp(KeyEvent.KEYCODE_BUTTON_B))
        assertTrue(presses.isEmpty())
    }

    @Test
    fun aPressAfterALostReleaseIsANewPress() {
        assertTrue(down(KeyEvent.KEYCODE_BUTTON_B))
        isUsed = false
        assertFalse(down(KeyEvent.KEYCODE_BUTTON_B))
        assertFalse(buttons.onUp(KeyEvent.KEYCODE_BUTTON_B))
    }

    @Test
    fun otherKeysAreNotForTheWheel() {
        for (keyCode in listOf(KeyEvent.KEYCODE_BACK, KeyEvent.KEYCODE_ENTER, KeyEvent.KEYCODE_BUTTON_X)) {
            assertFalse(down(keyCode))
            assertFalse(buttons.onUp(keyCode))
        }
        assertTrue(presses.isEmpty())
    }
}

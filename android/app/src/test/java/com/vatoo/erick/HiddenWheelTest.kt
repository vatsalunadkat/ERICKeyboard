package com.vatoo.erick

import com.vatoo.erick.shared.HapticType
import com.vatoo.erick.shared.InputAction
import com.vatoo.erick.shared.KeyboardActionDelegate
import com.vatoo.erick.shared.KeyboardMode
import com.vatoo.erick.shared.KeyboardStateMachine
import com.vatoo.erick.shared.Suggestion
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** What happens to the phrase wheel and to a held stick when the keyboard goes away. */
class HiddenWheelTest {
    private val typed = mutableListOf<String>()
    private val stateMachine = KeyboardStateMachine(
        object : KeyboardActionDelegate {
            override fun commitText(text: String) {
                typed += text
            }
            override fun sendInputAction(action: InputAction) {
                typed += action.name
            }
            override fun replaceTextBeforeCursor(charsToDelete: Int, text: String) = Unit
            override fun onModeChanged(mode: KeyboardMode) = Unit
            override fun onHapticFeedback(type: HapticType) = Unit
            override fun onSuggestionsUpdated(suggestions: List<Suggestion>) = Unit
            override fun getCurrentWordPrefix(): String = ""
            override fun loadPredictionProfile(): String = ""
            override fun savePredictionProfile(serializedProfile: String) = Unit
        },
        CoroutineScope(Dispatchers.Unconfined),
    ).apply { setGamerModeEnabled(true) }

    /** On the first page of the wheel this is Requests, and on the dials a space. */
    private fun pushRight() = stateMachine.handleControllerInput(0f, 0f, 1f, 0f)

    private fun release() = stateMachine.handleControllerInput(0f, 0f, 0f, 0f)

    @Test
    fun aStickThatIsPushedWhileTheKeyboardGoesAwayTypesNothing() {
        for (isWheelOpen in listOf(true, false)) {
            if (isWheelOpen) {
                stateMachine.toggleGamerWheel()
                pushRight()
                release()
            }
            pushRight()
            stateMachine.endInputOfHiddenKeyboard()
            assertEquals(KeyboardMode.NORMAL, stateMachine.currentMode)
            assertTrue(stateMachine.areBothDialsAtHome())
            // The keyboard is visible again, and the stick is still held
            pushRight()
            assertTrue(stateMachine.areBothDialsAtHome())
            release()
            assertTrue("$isWheelOpen: $typed", typed.isEmpty())
        }
        pushRight()
        release()
        assertEquals(listOf("SPACE"), typed)
    }
}

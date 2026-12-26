package com.vatoo.erick.shared

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.test.Test
import kotlin.test.assertEquals

/** What the dials and the preview show, against what the state machine types for the same swipes. */
@OptIn(ExperimentalCoroutinesApi::class)
class DialLabelsTest {

    private val delegate = TypedTextDelegate()
    private val logic = KeyboardLogic()

    @Test
    fun letterDialAndPreviewShowTheTypedCharacter() = runTest {
        val wrong = mutableListOf<String>()
        forEachDial { machine, name, mode, layout, custom ->
            for (left in logic.getDirections()) {
                val labels = logic.getCharactersForDirection(left, mode, layout, custom)
                logic.getDirections().forEachIndexed { index, right ->
                    enterMode(machine, mode, layout, custom)
                    hold(machine, left, isLeft = true)
                    hold(machine, right, isLeft = false)
                    val preview = machine.getPreviewText()
                    release(machine, isLeft = false)
                    release(machine, isLeft = true)

                    val label = labels.getOrNull(index).orEmpty()
                    val typed = delegate.takeTypedText()
                    if (label != typed || preview != typed) {
                        wrong += "$name $left+$right: dial '$label', preview '$preview', typed '$typed'"
                    }
                }
            }
        }
        assertEquals(emptyList(), wrong)
    }

    @Test
    fun actionDialShowsTheTypedCharacter() = runTest {
        val wrong = mutableListOf<String>()
        forEachDial { machine, name, mode, layout, custom ->
            for (dir in logic.getDirections()) {
                enterMode(machine, mode, layout, custom)
                hold(machine, dir, isLeft = false)
                release(machine, isLeft = false)

                val label = logic.getSingleSwipeLabel(dir, mode, custom)
                val typed = delegate.takeTypedText()
                // An action has a name, and never looks like a character
                val isRight = if (typed.isEmpty()) label.length > 1 else label == typed
                if (!isRight) wrong += "$name $dir: dial '$label', typed '$typed'"
            }
        }
        assertEquals(emptyList(), wrong)
    }

    @Test
    fun customLayoutNeedsItsOwnNumberOfSections() = runTest {
        forEachDial { _, name, mode, layout, custom ->
            if (custom == null) return@forEachDial
            val fits = custom.sectionCount == logic.getDirections().size
            for (dir in logic.getDirections()) {
                val isStandard = logic.getSingleSwipeLabel(dir, mode, custom) == logic.getSingleSwipeLabel(dir, mode) &&
                    logic.getSingleSwipeResult(dir, mode, custom) == logic.getSingleSwipeResult(dir, mode)
                assertEquals(!fits, isStandard, "$name swipe $dir")

                // The symbols are the same in every layout
                if (mode == KeyboardMode.SYMBOLS || mode == KeyboardMode.SYMBOLS_SHIFTED) continue
                val letters = logic.getCharactersForDirection(dir, mode, layout, custom)
                assertEquals(!fits, letters == logic.getCharactersForDirection(dir, mode, LayoutType.LOGICAL), "$name $dir")
            }
        }
    }

    @Test
    fun customLayoutWorksAgainAfterTheChangeBackToEightSections() = runTest {
        val machine = machine()
        machine.setLayoutType(LayoutType.CUSTOM)
        machine.activeCustomLayout = customLayout()

        fun typed(): Pair<String, String> {
            hold(machine, Direction.N, isLeft = true)
            hold(machine, Direction.N, isLeft = false)
            release(machine, isLeft = false)
            release(machine, isLeft = true)
            val chord = delegate.takeTypedText()
            hold(machine, Direction.S, isLeft = false)
            release(machine, isLeft = false)
            return chord to delegate.takeTypedText()
        }

        assertEquals("nNN" to "nS", typed())
        machine.setDialSectionMode(DialSectionMode.SIX_SECTION)
        assertEquals("a" to ".", typed())
        machine.setDialSectionMode(DialSectionMode.EIGHT_SECTION)
        assertEquals("nNN" to "nS", typed())
    }

    @Test
    fun actionDialNamesTheActions() {
        fun labels(mode: KeyboardMode) = logic.getDirections().map { logic.getSingleSwipeLabel(it, mode) }

        assertEquals(listOf("Home", ",", "Space", ".", "Enter", "Shift", "Backspace", "Caps"), labels(KeyboardMode.NORMAL))
        assertEquals(listOf("End", "<", "Space", ">", "New Line", "Shift", "Backspace", "Caps"), labels(KeyboardMode.SHIFTED))
        assertEquals(listOf("End", "<", "Space", ">", "New Line", "Shift", "Backspace", "Caps Off"), labels(KeyboardMode.CAPS_LOCKED))

        logic.dialSectionMode = DialSectionMode.SIX_SECTION
        assertEquals(listOf("#+=", "Shift", "Space", ".", "Enter", "Backspace"), labels(KeyboardMode.NORMAL))
        assertEquals(listOf("#+=", "Shift", "Space", ">", "New Line", "Backspace"), labels(KeyboardMode.SHIFTED))
        assertEquals(listOf("#+=", "Caps Off", "Space", ">", "New Line", "Backspace"), labels(KeyboardMode.CAPS_LOCKED))
        assertEquals(listOf("ABC", "Shift", "Space", ".", "Enter", "Backspace"), labels(KeyboardMode.SYMBOLS))
        assertEquals(listOf("ABC", "Shift", "Space", ".", "New Line", "Backspace"), labels(KeyboardMode.SYMBOLS_SHIFTED))
    }

    @Test
    fun actionDialShowsNothingForASwipeWithoutABinding() {
        val custom = customLayout().copy(singleSwipeNormalMap = emptyMap())
        assertEquals("", logic.getSingleSwipeLabel(Direction.N, KeyboardMode.NORMAL, custom))
    }

    @Test
    fun activeDirectionsFollowTouchAndController() = runTest {
        for (leftHanded in listOf(false, true)) {
            val machine = machine()
            machine.setLeftHandedMode(leftHanded)

            hold(machine, Direction.N, isLeft = !leftHanded)
            hold(machine, Direction.E, isLeft = leftHanded)
            assertEquals(Direction.N to Direction.E, machine.letterDirection to machine.actionDirection, "touch, $leftHanded")
            release(machine, isLeft = leftHanded)
            release(machine, isLeft = !leftHanded)
            assertEquals(Direction.NONE to Direction.NONE, machine.letterDirection to machine.actionDirection)

            // Up is a negative number here, as on a touch screen
            if (leftHanded) machine.handleControllerInput(1f, 0f, 0f, -1f) else machine.handleControllerInput(0f, -1f, 1f, 0f)
            assertEquals(Direction.N to Direction.E, machine.letterDirection to machine.actionDirection, "controller, $leftHanded")
            machine.handleControllerInput(0f, 0f, 0f, 0f)
            assertEquals(Direction.NONE to Direction.NONE, machine.letterDirection to machine.actionDirection)
        }
    }

    @Test
    fun lockedGroupIsTheLetterDirectionUntilTheChord() = runTest {
        val machine = machine()
        machine.setInputMode(InputMode.ASSISTED)

        hold(machine, Direction.NE, isLeft = true)
        release(machine, isLeft = true)
        assertEquals(Direction.NE, machine.letterDirection)

        hold(machine, Direction.N, isLeft = false)
        assertEquals(Direction.NE to Direction.N, machine.letterDirection to machine.actionDirection)

        release(machine, isLeft = false)
        assertEquals("f", delegate.takeTypedText())
        assertEquals(Direction.NONE, machine.letterDirection)
    }

    @Test
    fun cancelledTouchTypesNothing() = runTest {
        for (mode in InputMode.entries) for (leftHanded in listOf(false, true)) {
            val name = "$mode, left-handed $leftHanded"
            val machine = machine()
            machine.setInputMode(mode)
            machine.setLeftHandedMode(leftHanded)

            hold(machine, Direction.N, isLeft = !leftHanded)
            hold(machine, Direction.E, isLeft = leftHanded)
            machine.cancelTouch(isLeft = leftHanded)
            assertEquals(Direction.N to Direction.NONE, machine.letterDirection to machine.actionDirection, name)
            machine.cancelTouch(isLeft = !leftHanded)
            assertEquals(Direction.NONE to Direction.NONE, machine.letterDirection to machine.actionDirection, name)
            assertEquals("", delegate.takeTypedText(), name)

            // The letter group is gone, so this is a swipe of the action dial alone
            hold(machine, Direction.NE, isLeft = leftHanded)
            release(machine, isLeft = leftHanded)
            assertEquals(",", delegate.takeTypedText(), name)
        }
    }

    @Test
    fun cancelledTouchKeepsAnEarlierLock() = runTest {
        val machine = machine()
        machine.setInputMode(InputMode.ASSISTED)
        hold(machine, Direction.NE, isLeft = true)
        release(machine, isLeft = true)

        hold(machine, Direction.S, isLeft = true)
        machine.cancelTouch(isLeft = true)
        assertEquals(Direction.NE, machine.letterDirection)
    }

    @Test
    fun cancelledTouchInTheCenterEndsTheBlockAfterAChord() = runTest {
        val machine = machine()
        machine.setInputMode(InputMode.CONFIRM)
        hold(machine, Direction.N, isLeft = true)
        hold(machine, Direction.N, isLeft = false)
        release(machine, isLeft = false)
        assertEquals("a", delegate.takeTypedText())

        machine.handleTouch(0f, 0f, isLeft = true, actionDownOrMove = true, actionUp = false)
        machine.cancelTouch(isLeft = true)
        hold(machine, Direction.NE, isLeft = false)
        release(machine, isLeft = false)
        assertEquals(",", delegate.takeTypedText())
    }

    @Test
    fun cancelledTouchStopsAHeldBackspace() = runTest {
        val machine = machine()
        hold(machine, Direction.W, isLeft = false)
        advanceTimeBy(350)
        assertEquals(1, delegate.takeActions().size)

        // The letter dial has no touch, so its cancel changes nothing
        machine.cancelTouch(isLeft = true)
        advanceTimeBy(100)
        assertEquals(1, delegate.takeActions().size)

        machine.cancelTouch(isLeft = false)
        advanceTimeBy(1000)
        assertEquals(emptyList(), delegate.takeActions())
    }

    @Test
    fun previewHasNoActiveCharacterWhileChordsAreBlocked() = runTest {
        for (mode in InputMode.entries) {
            val machine = machine()
            machine.setInputMode(mode)
            hold(machine, Direction.N, isLeft = true)
            hold(machine, Direction.N, isLeft = false)
            assertEquals(Direction.N to "a", machine.activeCharacterDirection to machine.getPreviewText(), "$mode")
            release(machine, isLeft = false)
            delegate.takeTypedText()

            hold(machine, Direction.NE, isLeft = false)
            val active = machine.activeCharacterDirection
            val preview = machine.getPreviewText()
            release(machine, isLeft = false)
            val typed = delegate.takeTypedText()
            assertEquals(typed, preview, "$mode")
            assertEquals(typed.isEmpty(), active == Direction.NONE, "$mode")
            // Only Quick Type types more than one character for one hold
            assertEquals(mode == InputMode.INSTANT, typed.isNotEmpty(), "$mode")

            // Both dials went home, so the next chord shows its character again
            release(machine, isLeft = true)
            hold(machine, Direction.N, isLeft = true)
            hold(machine, Direction.NE, isLeft = false)
            assertEquals(Direction.NE to "b", machine.activeCharacterDirection to machine.getPreviewText(), "$mode")
        }
    }

    private fun TestScope.machine() = KeyboardStateMachine(delegate, backgroundScope).apply {
        setAutoCapitalizationEnabled(false)
        // Without suggestions, which take most of the time and change nothing here
        setPrivateField(true)
    }

    /** Runs [check] for each layout, number of sections and mode. [logic] has the same number of sections. */
    private fun TestScope.forEachDial(
        check: (KeyboardStateMachine, String, KeyboardMode, LayoutType, CustomLayout?) -> Unit
    ) {
        val machine = machine()
        val letterModes = listOf(KeyboardMode.NORMAL, KeyboardMode.SHIFTED, KeyboardMode.CAPS_LOCKED)
        val symbolModes = listOf(KeyboardMode.SYMBOLS, KeyboardMode.SYMBOLS_SHIFTED)
        for (sections in DialSectionMode.entries) {
            logic.dialSectionMode = sections
            // Only the 6-section dial has a symbols layer
            val modes = if (sections == DialSectionMode.SIX_SECTION) letterModes + symbolModes else letterModes
            for (layout in LayoutType.entries) {
                val customs = if (layout == LayoutType.CUSTOM) listOf(customLayout(), customLayout(KeyboardLogic.directions6)) else listOf(null)
                for (custom in customs) for (mode in modes) {
                    check(machine, "$sections $layout ${custom?.sectionCount ?: ""} $mode", mode, layout, custom)
                }
            }
        }
    }

    /** Swipes to [mode] on the built-in dial, and then sets the layout. */
    private fun enterMode(machine: KeyboardStateMachine, mode: KeyboardMode, layout: LayoutType, custom: CustomLayout?) {
        fun swipe(dir: Direction) {
            hold(machine, dir, isLeft = false)
            release(machine, isLeft = false)
        }

        val sections = logic.dialSectionMode
        machine.setLayoutType(LayoutType.LOGICAL)
        machine.activeCustomLayout = null
        // Also leaves the symbols
        setSections(machine, DialSectionMode.EIGHT_SECTION)
        if (machine.currentMode == KeyboardMode.SHIFTED) swipe(Direction.SW)
        if (machine.currentMode == KeyboardMode.CAPS_LOCKED) swipe(Direction.NW)
        if (mode == KeyboardMode.SHIFTED) swipe(Direction.SW)
        if (mode == KeyboardMode.CAPS_LOCKED) swipe(Direction.NW)
        setSections(machine, sections)
        if (mode == KeyboardMode.SYMBOLS || mode == KeyboardMode.SYMBOLS_SHIFTED) swipe(Direction.N)
        if (mode == KeyboardMode.SYMBOLS_SHIFTED) swipe(Direction.NE)
        assertEquals(mode, machine.currentMode)

        machine.setLayoutType(layout)
        machine.activeCustomLayout = custom
        delegate.takeTypedText()
    }

    private fun setSections(machine: KeyboardStateMachine, sections: DialSectionMode) {
        machine.setDialSectionMode(sections)
        logic.dialSectionMode = sections
    }

    private fun hold(machine: KeyboardStateMachine, dir: Direction, isLeft: Boolean) {
        val degrees = if (machine.getDialSectionMode() == DialSectionMode.SIX_SECTION) {
            mapOf(
                Direction.SE to 0, Direction.S to 60, Direction.SW to 120,
                Direction.NW to 180, Direction.N to 240, Direction.NE to 300
            )
        } else {
            mapOf(
                Direction.E to 0, Direction.SE to 45, Direction.S to 90, Direction.SW to 135,
                Direction.W to 180, Direction.NW to 225, Direction.N to 270, Direction.NE to 315
            )
        }.getValue(dir)
        val radians = degrees * PI / 180
        machine.handleTouch(
            x = (100 * cos(radians)).toFloat(),
            y = (100 * sin(radians)).toFloat(),
            isLeft = isLeft,
            actionDownOrMove = true,
            actionUp = false
        )
    }

    private fun release(machine: KeyboardStateMachine, isLeft: Boolean) =
        machine.handleTouch(0f, 0f, isLeft = isLeft, actionDownOrMove = false, actionUp = true)

    /** A different text in each place. The layout editors save 8 sections; no screen makes a layout with 6. */
    private fun customLayout(directions: List<Direction> = KeyboardLogic.directions8): CustomLayout {
        fun letters(prefix: String) = directions.associateWith { left ->
            directions.map { right -> "$prefix$left$right" }
        }
        fun swipes(prefix: String, action: InputAction): Map<Direction, SingleSwipeBinding> =
            directions.associateWith { SingleSwipeBinding.Character("$prefix$it") } +
                (Direction.NE to SingleSwipeBinding.Action(action))
        return CustomLayout(
            id = "id",
            name = "Test",
            normalChordMap = letters("n"),
            shiftedChordMap = letters("s"),
            singleSwipeNormalMap = swipes("n", InputAction.SPACE),
            singleSwipeShiftedMap = swipes("s", InputAction.DELETE_FORWARD),
            sectionCount = directions.size
        )
    }

    private class TypedTextDelegate : KeyboardActionDelegate {
        private var typedText = ""

        private val actions = mutableListOf<InputAction>()

        fun takeTypedText(): String = typedText.also { typedText = "" }

        fun takeActions(): List<InputAction> = actions.toList().also { actions.clear() }

        override fun commitText(text: String) {
            typedText += text
        }

        override fun sendInputAction(action: InputAction) {
            actions += action
        }

        override fun replaceTextBeforeCursor(charsToDelete: Int, text: String) {}
        override fun onModeChanged(mode: KeyboardMode) {}
        override fun onHapticFeedback(type: HapticType) {}
        override fun onSuggestionsUpdated(suggestions: List<Suggestion>) {}
        override fun getCurrentWordPrefix(): String = ""
        override fun loadPredictionProfile(): String = ""
        override fun savePredictionProfile(serializedProfile: String) {}
    }
}

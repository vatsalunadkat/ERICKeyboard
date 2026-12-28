package com.vatoo.erick

import com.vatoo.erick.shared.CustomLayout
import com.vatoo.erick.shared.DialSectionMode
import com.vatoo.erick.shared.KeyboardLanguage
import com.vatoo.erick.shared.KeyboardLogic
import com.vatoo.erick.shared.KeyboardMode
import com.vatoo.erick.shared.LayoutType
import com.vatoo.erick.shared.SingleSwipeBinding
import org.junit.Assert.assertEquals
import org.junit.Test

class DialLettersTest {

    @Test
    fun drawnLettersAreTheTypedLetters() {
        val typing = KeyboardLogic()
        val symbolModes = setOf(KeyboardMode.SYMBOLS, KeyboardMode.SYMBOLS_SHIFTED)
        for (sixSection in listOf(false, true)) {
            typing.dialSectionMode = if (sixSection) DialSectionMode.SIX_SECTION else DialSectionMode.EIGHT_SECTION
            val custom = customLayout(typing)
            for (language in KeyboardLanguage.entries) {
                typing.activeLanguage = language
                for (layout in LayoutType.entries) {
                    for (mode in KeyboardMode.entries) {
                        // Only the 6-section dial has a symbols layer
                        if (!sixSection && mode in symbolModes) continue
                        val drawn = dialLetters(KeyboardLogic(), sixSection, language, mode, layout, custom)
                        for (left in typing.getDirections()) {
                            val typed = typing.getDirections().map { right ->
                                typing.getChordResult(left, right, mode, layout, custom)
                            }
                            assertEquals("$sixSection $language $layout $mode $left", typed, drawn[left])
                        }
                    }
                }
            }
        }
    }

    @Test
    fun actionDialShowsTheTypedCharacter() {
        val typing = KeyboardLogic()
        for (sixSection in listOf(false, true)) {
            typing.dialSectionMode = if (sixSection) DialSectionMode.SIX_SECTION else DialSectionMode.EIGHT_SECTION
            val modes = listOf(KeyboardMode.NORMAL, KeyboardMode.SHIFTED, KeyboardMode.CAPS_LOCKED) +
                if (sixSection) listOf(KeyboardMode.SYMBOLS, KeyboardMode.SYMBOLS_SHIFTED) else emptyList()
            for (custom in listOf(null, customLayout(typing))) {
                for (mode in modes) {
                    for (direction in typing.getDirections()) {
                        val typed = typing.getSingleSwipeResult(direction, mode, custom) as? String ?: continue
                        val drawn = dialAction(KeyboardLogic(), sixSection, KeyboardLanguage.ENGLISH, direction, mode, custom)
                        assertEquals("$sixSection $mode $direction ${custom?.name}", "" to typed, drawn)
                    }
                }
            }
        }
    }

    @Test
    fun actionDialNamesTheActions() {
        fun drawn(sixSection: Boolean, mode: KeyboardMode) = drawn(sixSection, KeyboardLanguage.ENGLISH, mode)

        val shift = "shift" to "Shift"
        val space = "space" to "Space"
        val backspace = "backspace" to "Backspace"
        assertEquals(
            listOf("home" to "Home", "" to ",", space, "" to ".", "enter" to "Enter", shift, backspace, "capslock" to "Caps"),
            drawn(sixSection = false, KeyboardMode.NORMAL)
        )
        assertEquals(
            listOf("end" to "End", "" to "<", space, "" to ">", "enter" to "New Line", shift, backspace, "capslock" to "Caps Off"),
            drawn(sixSection = false, KeyboardMode.CAPS_LOCKED)
        )
        assertEquals(
            listOf("" to "#+=", shift, space, "" to ".", "enter" to "Enter", backspace),
            drawn(sixSection = true, KeyboardMode.NORMAL)
        )
    }

    @Test
    fun actionDialFollowsTheLanguageAndKeepsItsIcons() {
        val shown = drawn(sixSection = true, KeyboardLanguage.SPANISH, KeyboardMode.CAPS_LOCKED)
        assertEquals(
            listOf(
                "" to "#+=", "shift" to "Sin Bloq Mayús", "space" to "Espacio",
                "" to ">", "enter" to "Nueva línea", "backspace" to "Retro\u00ADceso"
            ),
            shown
        )
    }

    private fun drawn(sixSection: Boolean, language: KeyboardLanguage, mode: KeyboardMode): List<Pair<String, String>> {
        val directions = if (sixSection) KeyboardLogic.directions6 else KeyboardLogic.directions8
        // The view keeps one KeyboardLogic through a change of the language
        val logic = KeyboardLogic().apply { activeLanguage = KeyboardLanguage.FINNISH }
        return directions.map { dialAction(logic, sixSection, language, it, mode, customLayout = null) }
    }

    /** A different text in each place, so that a mix-up of two places or of the two maps shows. */
    private fun customLayout(typing: KeyboardLogic): CustomLayout {
        fun letters(prefix: String) = typing.getDirections().associateWith { left ->
            typing.getDirections().map { right -> "$prefix$left$right" }
        }
        fun swipes(prefix: String) = typing.getDirections().associateWith { SingleSwipeBinding.Character("$prefix$it") }
        return CustomLayout(
            "id", "Test", letters("n"), letters("s"), swipes("n"), swipes("s"), sectionCount = typing.getDirections().size
        )
    }
}

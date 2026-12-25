package com.vatoo.erick

import com.vatoo.erick.shared.DialSectionMode
import com.vatoo.erick.shared.Direction
import com.vatoo.erick.shared.KeyboardLanguage
import com.vatoo.erick.shared.KeyboardLogic
import com.vatoo.erick.shared.KeyboardMode
import com.vatoo.erick.shared.LayoutType
import org.junit.Assert.assertEquals
import org.junit.Test

class DialLettersTest {

    @Test
    fun drawnLettersAreTheTypedLetters() {
        val typing = KeyboardLogic()
        val symbolModes = setOf(KeyboardMode.SYMBOLS, KeyboardMode.SYMBOLS_SHIFTED)
        for (sixSection in listOf(false, true)) {
            for (language in KeyboardLanguage.entries) {
                typing.dialSectionMode =
                    if (sixSection) DialSectionMode.SIX_SECTION else DialSectionMode.EIGHT_SECTION
                typing.activeLanguage = language
                for (layout in LayoutType.entries) {
                    for (mode in KeyboardMode.entries) {
                        // Only the 6-section dial has a symbols layer
                        if (!sixSection && mode in symbolModes) continue
                        val drawn = dialLetters(KeyboardLogic(), sixSection, language, mode, layout, null, null)
                        for (left in typing.getDirections()) {
                            val typed = typing.getDirections().map { right ->
                                typing.getChordResult(left, right, mode, layout)
                            }
                            assertEquals("$sixSection $language $layout $mode $left", typed, drawn[left])
                        }
                    }
                }
            }
        }
    }

    @Test
    fun customLayoutDrawsItsOwnLetters() {
        val normal = mapOf(Direction.N to listOf("x"))
        val shifted = mapOf(Direction.N to listOf("X"))
        fun drawn(mode: KeyboardMode) = dialLetters(
            KeyboardLogic(), false, KeyboardLanguage.ENGLISH, mode, LayoutType.CUSTOM, normal, shifted
        )

        assertEquals(normal, drawn(KeyboardMode.NORMAL))
        assertEquals(shifted, drawn(KeyboardMode.SHIFTED))
        assertEquals(shifted, drawn(KeyboardMode.CAPS_LOCKED))
    }

    @Test
    fun symbolsComeBeforeACustomLayout() {
        val custom = mapOf(Direction.N to listOf("x"))
        val drawn = dialLetters(
            KeyboardLogic(), true, KeyboardLanguage.ENGLISH, KeyboardMode.SYMBOLS, LayoutType.CUSTOM, custom, custom
        )

        assertEquals("-", drawn[Direction.N]?.first())
    }
}

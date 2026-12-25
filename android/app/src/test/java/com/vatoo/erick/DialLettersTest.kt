package com.vatoo.erick

import com.vatoo.erick.shared.CustomLayout
import com.vatoo.erick.shared.DialSectionMode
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

    /** A different text in each place, so that a mix-up of two places or of the two maps shows. */
    private fun customLayout(typing: KeyboardLogic): CustomLayout {
        fun letters(prefix: String) = typing.getDirections().associateWith { left ->
            typing.getDirections().map { right -> "$prefix$left$right" }
        }
        return CustomLayout("id", "Test", letters("n"), letters("s"), emptyMap(), emptyMap())
    }
}

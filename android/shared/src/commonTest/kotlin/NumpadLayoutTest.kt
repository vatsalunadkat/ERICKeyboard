package com.vatoo.erick.shared

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class NumpadLayoutTest {

    @Test
    fun firstPageHasDigitsPeriodCommaAndBackspace() {
        assertEquals(
            listOf(
                listOf("1", "2", "3", "+"),
                listOf("4", "5", "6", "-"),
                listOf("7", "8", "9", ","),
                listOf(".", "0", "BACKSPACE", "CHANGE_PAGE"),
            ),
            contentOf(NumpadLayout.pages[0]),
        )
    }

    @Test
    fun secondPageHasMoreSymbolsSpaceAndBackspace() {
        assertEquals(
            listOf(
                listOf("(", ")", "*", "+"),
                listOf("/", "#", "%", "-"),
                listOf("=", ":", "$", ","),
                listOf(".", "SPACE", "BACKSPACE", "CHANGE_PAGE"),
            ),
            contentOf(NumpadLayout.pages[1]),
        )
        assertEquals(2, NumpadLayout.pages.size)
    }

    @Test
    fun thePageKeyShowsThePageItOpens() {
        assertEquals(
            listOf("#+=", "123"),
            NumpadLayout.pages.map { page -> page.flatten().single { it.action == NumpadAction.CHANGE_PAGE }.label },
        )
    }

    @Test
    fun everyKeyHasASpokenNameAndActionsAreTranslated() {
        val keys = NumpadLayout.pages.flatten().flatten()
        assertTrue(keys.all { it.spokenName.isNotBlank() })

        val actionNames = keys.filter { it.action != null }.map { it.spokenName }.toSet()
        for (name in actionNames + "Open number pad" + "Return to keyboard") {
            for (language in KeyboardLanguage.entries - KeyboardLanguage.ENGLISH) {
                // "backspace" is the Portuguese and the Italian word too
                if (name == "Backspace") continue
                assertNotEquals(name, ErickAppTranslations.text(language, name), "$name in $language")
            }
        }
    }

    private fun contentOf(page: List<List<NumpadKey>>): List<List<String>> =
        page.map { row -> row.map { it.action?.name ?: it.label } }
}

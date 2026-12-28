package com.vatoo.erick

import com.vatoo.erick.shared.KeyboardLanguage
import org.junit.Assert.assertEquals
import org.junit.Test

class AppLanguageSupportTest {
    @Test
    fun theLabelOfACardHasTheWordOrderOfTheLanguage() {
        assertEquals("Collapse Help", expandLabel(PreferencesManager.LANGUAGE_ENGLISH, "Help", expanded = true))
        assertEquals("Expand Help", expandLabel(PreferencesManager.LANGUAGE_ENGLISH, "Help", expanded = false))
        assertEquals("Hilfe einklappen", expandLabel(KeyboardLanguage.GERMAN.key, "Hilfe", expanded = true))
        assertEquals("Fold Hjælp sammen", expandLabel(KeyboardLanguage.DANISH.key, "Hjælp", expanded = true))
    }
}

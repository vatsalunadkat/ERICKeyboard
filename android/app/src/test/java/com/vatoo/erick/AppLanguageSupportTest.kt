package com.vatoo.erick

import org.junit.Assert.assertEquals
import org.junit.Test

class AppLanguageSupportTest {
    @Test
    fun theLabelOfACardHasTheWordOrderOfTheLanguage() {
        assertEquals("Collapse Help", expandLabel(PreferencesManager.LANGUAGE_ENGLISH, "Help", expanded = true))
        assertEquals("Expand Help", expandLabel(PreferencesManager.LANGUAGE_ENGLISH, "Help", expanded = false))
        assertEquals("Hilfe einklappen", expandLabel(PreferencesManager.LANGUAGE_GERMAN, "Hilfe", expanded = true))
        assertEquals("Fold Hjælp sammen", expandLabel(PreferencesManager.LANGUAGE_DANISH, "Hjælp", expanded = true))
    }
}

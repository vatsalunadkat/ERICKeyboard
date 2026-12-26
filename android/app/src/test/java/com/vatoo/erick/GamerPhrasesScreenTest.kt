package com.vatoo.erick

import com.vatoo.erick.shared.GamerPhraseGroup
import com.vatoo.erick.shared.GamerPhrases
import com.vatoo.erick.shared.KeyboardLanguage
import org.junit.Assert.assertEquals
import org.junit.Test

class GamerPhrasesScreenTest {
    @Test
    fun withoutChangesEveryFieldShowsItsPlaceholder() {
        assertEquals(List(25) { "" }, changedPhrases("", KeyboardLanguage.GERMAN))
    }

    @Test
    fun onlyAChangedPhraseIsInItsField() {
        val stored = GamerPhrases.change("", KeyboardLanguage.ENGLISH, GamerPhraseGroup.REQUESTS, 2, "Heal me")
        val expected = List(25) { if (it == 12) "Heal me" else "" }
        assertEquals(expected, changedPhrases(stored, KeyboardLanguage.ENGLISH))
        assertEquals(expected, changedPhrases(stored, KeyboardLanguage.FINNISH))
    }
}

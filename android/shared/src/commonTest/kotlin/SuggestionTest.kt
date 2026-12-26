package com.vatoo.erick.shared

import kotlin.test.Test
import kotlin.test.assertEquals

class SuggestionTest {

    @Test
    fun aWordThatStartsWithTheTypedLettersIsACompletion() {
        assertEquals(completion("hello", typedLength = 3), suggestionFor("hel", "hello"))
        assertEquals(completion("hello", typedLength = 5), suggestionFor("hello", "hello"))
    }

    @Test
    fun aWordWithOtherLettersIsACorrection() {
        for ((typed, word) in listOf("teh" to "the", "helo" to "hello", "caf" to "car", "helloo" to "hello")) {
            assertEquals(Suggestion(word, SuggestionType.CORRECTION), suggestionFor(typed, word))
        }
    }

    @Test
    fun aWordThatChangesOnlyAnAccentIsACorrection() {
        for ((typed, word) in listOf(
            "manana" to "mañana", "tres" to "très", "gor" to "gør", "tyo" to "työ", "fur" to "für", "Manana" to "mañana"
        )) {
            assertEquals(Suggestion(word, SuggestionType.CORRECTION), suggestionFor(typed, word))
        }
        // "ß" and "æ" are other letters
        assertEquals(SuggestionType.CORRECTION, suggestionFor("strase", "Straße").type)
        assertEquals(SuggestionType.CORRECTION, suggestionFor("lare", "lære").type)
    }

    @Test
    fun aWordThatAddsLettersIsACompletionAlsoWhenAnAccentChanges() {
        assertEquals(completion("teléfono", typedLength = 5), suggestionFor("telef", "teléfono"))
        assertEquals(completion("éléphant", typedLength = 3), suggestionFor("ele", "éléphant"))
        assertEquals(completion("Übung", typedLength = 2), suggestionFor("ub", "Übung"))
    }

    @Test
    fun aChangeBetweenSmallAndCapitalLettersGivesNoMark() {
        for ((typed, word) in listOf("HELLO" to "hello", "morgen" to "Morgen", "über" to "Über")) {
            assertEquals(completion(word, typed.length), suggestionFor(typed, word))
        }
        assertEquals(completion("Straße", typedLength = 4), suggestionFor("stra", "Straße"))
        assertEquals(completion("hello", typedLength = 3), suggestionFor("HEL", "hello"))
    }

    @Test
    fun anElisionBeforeTheWordCountsAsTyped() {
        assertEquals(completion("l'enfant", typedLength = 5), suggestionFor("l'enf", "l'enfant"))
        assertEquals(completion("l'école", typedLength = 5), suggestionFor("L'eco", "l'école"))
        assertEquals(Suggestion("l'été", SuggestionType.CORRECTION), suggestionFor("l'ete", "l'été"))
        assertEquals(Suggestion("d'habiter", SuggestionType.CORRECTION), suggestionFor("d'habiterr", "d'habiter"))
    }

    private fun completion(text: String, typedLength: Int) = Suggestion(text, SuggestionType.COMPLETION, typedLength)
}

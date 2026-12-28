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

    @Test
    fun aSuggestionTakesTheCapitalsOfTheTypedLetters() {
        for ((typed, word, expected) in listOf(
            Triple("hel", "hello", "hello"),
            Triple("Hel", "hello", "Hello"),
            Triple("H", "hello", "Hello"),
            Triple("HEL", "hello", "HELLO"),
            Triple("McDo", "mcdonald", "McDonald"),
            Triple("Teh", "the", "The"),
            Triple("TEH", "the", "THE"),
            Triple("heLo", "hello", "heLlo"),
            Triple("Ele", "éléphant", "Éléphant"),
            Triple("stra", "Straße", "Straße"),
            // With "SS", ERICK would learn and block another word
            Triple("STRA", "Straße", "STRAẞE"),
            Triple("GROẞ", "groß", "GROẞ"),
            Triple("'The", "the", "The"),
            Triple("L'h", "l'heure", "L'heure"),
            Triple("l'H", "l'heure", "l'Heure"),
            Triple("L'H", "l'heure", "L'HEURE"),
            Triple("I'", "i'm", "I'm")
        )) {
            assertEquals(expected, withCapitalsOf(typed, word), "\"$typed\" and \"$word\"")
        }
    }

    @Test
    fun withCapsLockOneCapitalIsEnough() {
        for ((typed, word, expected) in listOf(
            Triple("H", "hello", "HELLO"),
            Triple("'H", "hello", "HELLO"),
            Triple("L'", "l'heure", "L'HEURE"),
            Triple("h", "hello", "hello"),
            Triple("Hel", "hello", "Hello"),
            Triple("'", "hello", "hello")
        )) {
            assertEquals(expected, withCapitalsOf(typed, word, isCapsLocked = true), "\"$typed\" and \"$word\"")
        }
    }

    @Test
    fun theFirstLetterGetsTheCapital() {
        for ((word, expected) in listOf(
            "the" to "The",
            "'hello" to "'Hello",
            "élan" to "Élan",
            "l'" to "L'",
            "2nd" to "2nd",
            "Straße" to "Straße",
            "" to ""
        )) {
            assertEquals(expected, withFirstCapital(word), "\"$word\"")
        }
    }

    private fun completion(text: String, typedLength: Int) = Suggestion(text, SuggestionType.COMPLETION, typedLength)
}

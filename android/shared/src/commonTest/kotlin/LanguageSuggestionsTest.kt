package com.vatoo.erick.shared

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class LanguageSuggestionsTest {

    /** What the user types, and the suggestion that must come from it. */
    private class Example(
        val language: KeyboardLanguage,
        val longWord: Pair<String, String>,
        val nextWord: Pair<String, String>,
        val missingAccent: Pair<String, String>,
        val apostrophes: Map<String, String> = emptyMap()
    )

    private val examples = listOf(
        Example(KeyboardLanguage.SPANISH, "cumplea" to "cumpleaños", "buenos" to "días", "manana" to "mañana"),
        Example(KeyboardLanguage.PORTUGUESE, "anivers" to "aniversário", "muito" to "bom", "amanha" to "amanhã"),
        Example(
            KeyboardLanguage.FRENCH, "anniv" to "anniversaire", "bonne" to "nuit", "tres" to "très",
            apostrophes = mapOf("c'e" to "c'est", "j'a" to "j'ai", "d'ac" to "d'accord", "qu'i" to "qu'il")
        ),
        Example(KeyboardLanguage.GERMAN, "telefonn" to "Telefonnummer", "vielen" to "Dank", "fur" to "für"),
        Example(
            KeyboardLanguage.ITALIAN, "complea" to "compleanno", "buona" to "notte", "perche" to "perché",
            apostrophes = mapOf("l'o" to "l'ora", "un'a" to "un'altra", "dell" to "dell'", "d'ac" to "d'accordo", "c'" to "c'è")
        ),
        Example(KeyboardLanguage.NORWEGIAN_BOKMAL, "forhåp" to "forhåpentligvis", "tusen" to "takk", "nar" to "når"),
        Example(KeyboardLanguage.DANISH, "fødsels" to "fødselsdag", "venlig" to "hilsen", "nar" to "når"),
        Example(KeyboardLanguage.SWEDISH, "förhopp" to "förhoppningsvis", "lycka" to "till", "nar" to "när"),
        Example(KeyboardLanguage.FINNISH, "syntymä" to "syntymäpäivä", "hyvää" to "huomenta", "tyo" to "työ")
    )

    @Test
    fun everyLanguageExceptEnglishHasAnExample() {
        assertEquals(KeyboardLanguage.entries - KeyboardLanguage.ENGLISH, examples.map { it.language })
    }

    @Test
    fun aLongWordIsCompleted() = forEachExample { engine ->
        assertEquals(longWord.second, engine.getSuggestions(longWord.first).firstOrNull(), "$language")
    }

    @Test
    fun aCommonWordHasANextWord() = forEachExample { engine ->
        assertEquals(nextWord.second, engine.getNextWordSuggestions(nextWord.first).first(), "$language")
    }

    @Test
    fun aWordTypedWithoutItsAccentIsCorrected() = forEachExample { engine ->
        val suggestions = engine.getSuggestions(missingAccent.first)
        assertTrue(missingAccent.second in suggestions, "$language: $suggestions")
    }

    @Test
    fun aWordWithAnApostropheIsCompleted() = forEachExample { engine ->
        for ((typed, word) in apostrophes) {
            val suggestions = engine.getSuggestions(typed)
            assertTrue(word in suggestions, "$language: $typed gives $suggestions")
        }
    }

    @Test
    fun aWordWithoutNextWordsIsFollowedByCommonWordsInSmallLetters() {
        for (language in KeyboardLanguage.entries) {
            val engine = WordPredictionEngine.createWithDefaultDictionary(language)

            val words = engine.getNextWordSuggestions("qqq")

            assertEquals(3, words.size, "$language")
            assertEquals(words.map { it.lowercase() }, words, "$language")
            assertTrue(words.all(engine::contains), "$language: $words")
        }
        val german = WordPredictionEngine.createWithDefaultDictionary(KeyboardLanguage.GERMAN)
        assertEquals(listOf("ich", "das", "du"), german.getNextWordSuggestions("ist"))
    }

    @Test
    fun aCommonWordWithoutNextWordsDoesNotFollowItself() {
        for ((language, word) in listOf(
            KeyboardLanguage.SPANISH to "y",
            KeyboardLanguage.PORTUGUESE to "é",
            KeyboardLanguage.GERMAN to "ist",
            KeyboardLanguage.ITALIAN to "e",
            KeyboardLanguage.NORWEGIAN_BOKMAL to "og",
            KeyboardLanguage.DANISH to "og",
            KeyboardLanguage.SWEDISH to "och"
        )) {
            val engine = WordPredictionEngine.createWithDefaultDictionary(language)
            val commonWords = engine.getNextWordSuggestions("qqq", limit = 100)

            assertTrue(word in commonWords, "$language")
            // All common words: without next words of its own, only the word itself is missing
            assertEquals(commonWords - word, engine.getNextWordSuggestions(word, limit = 100), "$language")
        }
    }

    @Test
    fun onlyAWordThatJoinsAnElisionFollowsIt() {
        val french = WordPredictionEngine.createWithDefaultDictionary(KeyboardLanguage.FRENCH)

        assertEquals(listOf("un", "il", "à"), french.getNextWordSuggestions("jusqu'"))
    }

    private fun forEachExample(check: Example.(WordPredictionEngine) -> Unit) {
        examples.forEach { it.check(WordPredictionEngine.createWithDefaultDictionary(it.language)) }
    }
}

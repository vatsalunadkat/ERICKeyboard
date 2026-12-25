package com.vatoo.erick.shared

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class LanguageWordsTest {

    private val languageWords = (KeyboardLanguage.entries - KeyboardLanguage.ENGLISH)
        .associateWith { LanguageWords.of(it)!! }

    @Test
    fun aLanguageHas900To1000WordsAndNextWordsFor60To70() {
        for ((language, words) in languageWords) {
            assertTrue(words.frequencies().size in 900..1_000, "$language: ${words.frequencies().size}")
            assertTrue(words.nextWords().size in 60..70, "$language: ${words.nextWords().size}")
        }
    }

    @Test
    fun noWordStandsTwiceInALanguage() {
        for ((language, words) in languageWords) {
            assertEquals(emptyList(), repeated(words.frequencies().map { it.first }), "$language")
            assertEquals(emptyList(), repeated(words.nextWords().map { it.first }), "$language")
            for ((word, nextWords) in words.nextWords()) {
                assertEquals(emptyList(), repeated(nextWords.map { it.first }), "$language: $word")
            }
        }
    }

    // Accepting a next word that is not in the list would learn it as the user's own word, in small letters
    @Test
    fun theListHasEveryWordOfTheNextWords() {
        for ((language, words) in languageWords) {
            val list = words.frequencies().map { it.first.lowercase() }.toSet()
            for ((word, nextWords) in words.nextWords()) {
                assertTrue(nextWords.isNotEmpty(), "$language: $word")
                assertEquals(emptyList(), (nextWords.map { it.first } + word).filter { it.lowercase() !in list }, "$language: $word")
            }
        }
    }

    @Test
    fun everyWordIsOneWordThatTheDialsCanType() {
        for ((language, words) in languageWords) {
            val list = words.frequencies().map { it.first }
            assertEquals(emptyList(), list.filter { normalizeEnteredWord(it) != it.lowercase() }, "$language")

            for ((mode, letters) in typedLetters(language)) {
                assertEquals(emptyList(), list.filterNot { word -> word.all { it in letters } }, "$language, $mode")
            }
        }
    }

    private fun repeated(words: List<String>): List<String> =
        words.groupingBy { it.lowercase() }.eachCount().filterValues { it > 1 }.keys.toList()

    /** The letters that the chords type, for each dial mode. */
    private fun typedLetters(language: KeyboardLanguage): Map<DialSectionMode, Set<Char>> =
        DialSectionMode.entries.associateWith { dialMode ->
            val logic = KeyboardLogic().apply {
                activeLanguage = language
                dialSectionMode = dialMode
            }
            val symbols = listOf(KeyboardMode.SYMBOLS, KeyboardMode.SYMBOLS_SHIFTED)
            val layers = listOf(KeyboardMode.NORMAL, KeyboardMode.SHIFTED) +
                if (dialMode == DialSectionMode.SIX_SECTION) symbols else emptyList()
            layers.flatMap { layer -> logic.getDirections().flatMap { logic.getCharactersForDirection(it, layer) } }
                .flatMap { it.toList() }.toSet()
        }
}

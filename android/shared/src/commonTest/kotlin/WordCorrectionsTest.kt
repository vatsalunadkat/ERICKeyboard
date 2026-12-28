package com.vatoo.erick.shared

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class WordCorrectionsTest {

    @Test
    fun aMissingLetterIsCorrectedAtEachPlace() {
        assertCorrected("bonjour", places = 0..6) { place -> removeRange(place, place + 1) }
    }

    @Test
    fun anExtraLetterIsCorrectedAtEachPlace() {
        assertCorrected("bonjour", places = 0..7) { place -> replaceRange(place, place, "x") }
    }

    @Test
    fun aWrongLetterIsCorrectedAtEachPlace() {
        assertCorrected("bonjour", places = 0..6) { place -> replaceRange(place, place + 1, "x") }
    }

    @Test
    fun twoSwappedLettersAreCorrectedAtEachPlace() {
        assertCorrected("bonjour", places = 0..5) { place ->
            replaceRange(place, place + 2, substring(place, place + 2).reversed())
        }
    }

    @Test
    fun twoSwappedLettersAreOneMistake() {
        fun suggestions(the: Int, tea: Int) = WordPredictionEngine().apply {
            insert("the", frequency = the)
            insert("tea", frequency = tea)
        }.getSuggestions("teh")

        assertEquals(listOf("the", "tea"), suggestions(the = 1000, tea = 10))
        assertEquals(listOf("tea", "the"), suggestions(the = 10, tea = 1000), "the more frequent word comes first")
    }

    @Test
    fun aWordWithTwoMistakesIsNotOffered() {
        assertEquals(emptyList(), engineWith("bonjour").getSuggestions("bnjur"))
        assertEquals(emptyList(), engineWith("bonjour").getSuggestions("obnjuor"), "two swaps")
        assertEquals(emptyList(), engineWith("bonjour").getSuggestions("bnjoour"), "a letter that moved two places")
        assertEquals(emptyList(), engineWith("bonjour").getSuggestions("obnour"), "a swap and a missing letter")
    }

    @Test
    fun aWordWithFewerMistakesComesFirstAlsoWhenItIsLessFrequent() {
        val engine = engineWith("hello")
        engine.insert("held", frequency = 1000)

        assertEquals(listOf("hello", "held"), engine.getCorrections("hellx"))
    }

    @Test
    fun aWordThatCannotFollowAnElisionTakesNoPlace() {
        val french = WordPredictionEngine.createWithDefaultDictionary(KeyboardLanguage.FRENCH)

        // "je" and "et" are more frequent, but only "en" and "es" can follow "l'"
        assertEquals(listOf("l'en", "l'es"), french.getSuggestions("l'ej").take(2))
    }

    @Test
    fun aTypoKeepsItsCorrectionUntilItIsTypedThreeTimes() {
        val engine = engineWith("the")
        for (timesTyped in 1..4) {
            val expected = if (timesTyped <= 3) listOf("the") else emptyList()
            assertEquals(expected, engine.getCorrections("teh"), "time $timesTyped")
            engine.learnWord("teh", userAdded = true)
        }
        assertEquals(emptyList(), engine.getCorrections("the"), "a word of the list")
    }

    @Test
    fun aRealWordComesBeforeALearnedTypo() {
        val engine = engineWith("the")
        listOf("thr", "ths", "tho").forEach { engine.learnWord(it, userAdded = true) }

        assertEquals("the", engine.getCorrections("thw").first())
        repeat(2) { engine.learnWord("thr", userAdded = true) }
        assertEquals(listOf("thr", "tho", "the"), engine.getCorrections("thw"), "a word that the user uses often")
    }

    @Test
    fun aLearnedNameKeepsItsPlaceBehindTheFirstRealWord() {
        val engine = engineWith("name", "same", "game")
        engine.addUserWord("jane")

        assertEquals(listOf("game", "jane", "name"), engine.getCorrections("jame", limit = 3))
    }

    @Test
    fun aRealWordComesBeforeALearnedTypoAlsoBehindAnElision() {
        val french = WordPredictionEngine.createWithDefaultDictionary(KeyboardLanguage.FRENCH)
        french.learnWord("omne", userAdded = true)

        // "comme" is more frequent than "homme", but it cannot follow "l'"
        assertEquals(listOf("l'homme", "l'omne"), french.getSuggestions("l'omme").take(2))
    }

    private fun assertCorrected(word: String, places: IntRange, change: String.(Int) -> String) {
        val engine = engineWith(word)
        for (place in places) {
            val typed = word.change(place)
            assertTrue(word in engine.getSuggestions(typed), "\"$typed\" does not offer \"$word\"")
        }
    }

    private fun engineWith(vararg words: String) = WordPredictionEngine().apply { words.forEach { insert(it) } }
}

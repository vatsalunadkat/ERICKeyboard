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
    fun aWordWithTwoMistakesIsNotOffered() {
        assertEquals(emptyList(), engineWith("bonjour").getSuggestions("bnjur"))
    }

    @Test
    fun aWordWithFewerMistakesComesFirstAlsoWhenItIsLessFrequent() {
        val engine = engineWith("hello")
        engine.insert("held", frequency = 1000)

        assertEquals(listOf("hello", "held"), engine.getCorrections("hellx"))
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

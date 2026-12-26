package com.vatoo.erick.shared

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class WordBlocklistTest {

    @Test
    fun normalizeTrimsAndLowersTheWord() {
        assertEquals("hello", WordBlocklist.normalize("  HeLLo\n"))
        assertEquals("ärger", WordBlocklist.normalize("Ärger"))
    }

    @Test
    fun normalizeRefusesEmptyTextAndMoreThanOneWord() {
        assertNull(WordBlocklist.normalize(""))
        assertNull(WordBlocklist.normalize("   "))
        assertNull(WordBlocklist.normalize("two words"))
        assertNull(WordBlocklist.normalize("two\twords"))
    }

    @Test
    fun normalizeUsesTheApostropheOfTheDictionary() {
        assertEquals("don't", WordBlocklist.normalize("Don\u2019t"))
    }

    @Test
    fun normalizeRemovesOtherCharactersFromBothEnds() {
        assertEquals("hello", WordBlocklist.normalize("hello."))
        assertEquals("hello", WordBlocklist.normalize("\"Hello\","))
        assertEquals("don't", WordBlocklist.normalize("(don't!)"))
    }

    @Test
    fun normalizeRefusesTextThatCanNeverBeASuggestion() {
        assertNull(WordBlocklist.normalize("well-known"))
        assertNull(WordBlocklist.normalize("hello.world"))
        assertNull(WordBlocklist.normalize("..."))
    }

    @Test
    fun normalizeRefusesAWordOfMoreThan64Characters() {
        assertEquals("a".repeat(64), WordBlocklist.normalize("a".repeat(64)))
        assertNull(WordBlocklist.normalize("a".repeat(65)))
    }

    @Test
    fun everySuggestionNormalizesToItself() {
        for (language in KeyboardLanguage.entries) {
            val engine = WordPredictionEngine.createWithDefaultDictionary(language)
            engine.learnWord("'tis")
            engine.learnWord("dogs'")
            val completions = (('a'..'z') + "äöåæøéñ'".toList()).flatMap { engine.getCompletions(it.toString(), limit = 1_000) }
            val nextWords = completions.flatMap { engine.getNextWordSuggestions(it, limit = 100) }
            assertTrue("'tis" in completions && "dogs'" in completions)

            for (word in completions + nextWords + engine.getDefaultSuggestions(limit = 100)) {
                assertEquals(word.lowercase(), WordBlocklist.normalize(word))
            }
        }
    }

    @Test
    fun correctionsShowWithoutFillingEveryPlaceWhenNothingIsBlocked() {
        val engine = engineWith("cats" to 40, "car" to 20)

        assertEquals(listOf("cats", "car"), engine.getSuggestions("cat"))
    }

    @Test
    fun blockedWordIsNotACompletionAndTheNextWordFillsItsPlace() {
        val engine = engineWith("hello" to 40, "help" to 30, "held" to 20, "helmet" to 10)
        assertEquals(listOf("hello", "help", "held"), engine.getSuggestions("hel"))

        engine.setBlockedWords(setOf("hello"))

        assertEquals(listOf("help", "held", "helmet"), engine.getCompletions("hel"))
        assertEquals(listOf("help", "held", "helmet"), engine.getSuggestions("hel"))
    }

    @Test
    fun blockedWordsDoNotUseUpTheCompletionSearch() {
        // However many words are blocked, the one that is not blocked still shows
        val blocked = ('a'..'l').map { "te$it" }
        val engine = engineWith(*blocked.map { it to 10 }.toTypedArray(), "tez" to 10)

        engine.setBlockedWords(blocked.toSet())

        assertEquals(listOf("tez"), engine.getSuggestions("te"))
    }

    @Test
    fun blockedWordIsNotACorrectionAndTheNextWordFillsItsPlace() {
        val engine = engineWith("cat" to 40, "car" to 30, "can" to 20, "cap" to 10)
        assertEquals(listOf("cat", "car", "can"), engine.getSuggestions("caf"))

        engine.setBlockedWords(setOf("cat"))

        assertEquals(listOf("car", "can", "cap"), engine.getCorrections("caf"))
        assertEquals(listOf("car", "can", "cap"), engine.getSuggestions("caf"))
    }

    @Test
    fun blockingACompletionKeepsTheCorrection() {
        val engine = engineWith("cats" to 40, "catch" to 30, "car" to 20)
        assertEquals(listOf("cats", "catch", "car"), engine.getSuggestions("cat"))

        engine.setBlockedWords(setOf("cats"))

        assertEquals(listOf("catch", "car"), engine.getSuggestions("cat"))
    }

    @Test
    fun blockedTypoStillGetsACorrection() {
        val engine = engineWith("the" to 100)
        engine.learnWord("tha", count = 5, userAdded = true)
        assertEquals(listOf("tha"), engine.getSuggestions("tha"))

        engine.setBlockedWords(setOf("tha"))

        assertEquals(listOf("the"), engine.getSuggestions("tha"))
    }

    @Test
    fun blockedWordIsNotANextWordFromAnySource() {
        val engine = WordPredictionEngine()
        engine.insertBigram("good", "day", 30)
        engine.insertBigram("good", "night", 20)
        engine.insertBigram("good", "luck", 10)
        engine.learnBigram("good", "grief", count = 5)
        engine.setPredictionDomain(PredictionDomain.GAMING)
        assertEquals(listOf("grief", "game", "day"), engine.getNextWordSuggestions("good"))

        engine.setBlockedWords(setOf("grief", "game", "day"))

        assertEquals(listOf("night", "luck"), engine.getNextWordSuggestions("good"))
    }

    @Test
    fun commonWordsFillInWhenEveryNextWordIsBlocked() {
        val engine = WordPredictionEngine.createWithDefaultDictionary()
        assertEquals(listOf("is"), engine.getNextWordSuggestions("name"))

        engine.setBlockedWords(setOf("is", "be"))

        assertEquals(listOf("the", "to", "of"), engine.getNextWordSuggestions("name"))
    }

    @Test
    fun blockedWordIsNotADefaultSuggestionAndTheNextWordFillsItsPlace() {
        val engine = WordPredictionEngine()
        engine.setPredictionDomain(PredictionDomain.GAMING)
        assertEquals(listOf("Party", "Match", "Quest"), engine.getDefaultSuggestions())

        engine.setBlockedWords(setOf("party"))

        assertEquals(listOf("Match", "Quest", "I"), engine.getDefaultSuggestions())
    }

    @Test
    fun blockingIgnoresUpperAndLowerCase() {
        val engine = engineWith("hello" to 10)

        engine.setBlockedWords(setOf("HELLO"))

        assertTrue(engine.getSuggestions("Hel").isEmpty())
        assertEquals(listOf("I", "The"), engine.getDefaultSuggestions())
    }

    @Test
    fun learningABlockedWordKeepsItBlockedAndUnblockingShowsItAgain() {
        val engine = engineWith("help" to 10)
        engine.setBlockedWords(setOf("hello"))

        engine.learnWord("hello", count = 50, userAdded = true)
        assertEquals(listOf("help"), engine.getSuggestions("hel"))
        assertTrue(engine.exportLearnedProfile().contains("hello\t50\t1"))

        engine.setBlockedWords(emptySet())
        assertEquals(listOf("hello", "help"), engine.getSuggestions("hel"))
    }

    private fun engineWith(vararg words: Pair<String, Int>) = WordPredictionEngine().apply {
        words.forEach { (word, frequency) -> insert(word, frequency) }
    }
}

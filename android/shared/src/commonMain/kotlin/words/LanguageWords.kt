package com.vatoo.erick.shared

/**
 * The words of one language, written as a suggestion shows them. A word stands in one group only.
 * This is text, and not lists, so that only the language in use takes time and memory.
 */
internal class LanguageWords(
    /** The first word is the most frequent one. In the other groups the order has no meaning. */
    private val mostCommon: String,
    private val common: String,
    private val everyday: String,
    private val extended: String,
    /** A line for each word, such as "good: morning night": the first next word is the most likely one. */
    private val nextWords: String,
    /** The words that end in an apostrophe and that the next word joins. The Italian "po'" is not one: "un po' di". */
    private val elisions: String = "",
    /** Elisions that stand only before some words, such as the feminine "un'": only words of the list follow them. */
    private val elisionsOfWholeWords: String = "",
    /** Words that begin with a vowel, but that an elision never stands before. */
    private val notAfterElision: String = ""
) {
    fun elisions(): Set<String> = split(elisions).toSet()
    fun elisionsOfWholeWords(): Set<String> = split(elisionsOfWholeWords).toSet()
    fun notAfterElision(): Set<String> = split(notAfterElision).toSet()

    fun mostCommon(): List<String> = split(mostCommon)

    /** Each word with its frequency, on the scale of the English words. */
    fun frequencies(): List<Pair<String, Int>> =
        mostCommon().mapIndexed { index, word -> word to 1000 - index } +
            split(common).map { it to 500 } +
            split(everyday).map { it to 200 } +
            split(extended).map { it to 100 }

    /** Each word with its next words and their frequencies. */
    fun nextWords(): List<Pair<String, List<Pair<String, Int>>>> =
        nextWords.lines().filter { it.isNotBlank() }.map { line ->
            val next = split(line.substringAfter(':')).mapIndexed { index, word -> word to 1000 - index * 100 }
            line.substringBefore(':').trim() to next
        }

    private fun split(text: String): List<String> = text.split(' ', '\n').filter { it.isNotEmpty() }

    companion object {
        /** Returns null for English, which has its words in [WordPredictionEngine]. */
        fun of(language: KeyboardLanguage): LanguageWords? = when (language) {
            KeyboardLanguage.ENGLISH -> null
            KeyboardLanguage.SPANISH -> spanishWords
            KeyboardLanguage.PORTUGUESE -> portugueseWords
            KeyboardLanguage.FRENCH -> frenchWords
            KeyboardLanguage.GERMAN -> germanWords
            KeyboardLanguage.ITALIAN -> italianWords
            KeyboardLanguage.NORWEGIAN_BOKMAL -> norwegianWords
            KeyboardLanguage.DANISH -> danishWords
            KeyboardLanguage.SWEDISH -> swedishWords
            KeyboardLanguage.FINNISH -> finnishWords
        }
    }
}

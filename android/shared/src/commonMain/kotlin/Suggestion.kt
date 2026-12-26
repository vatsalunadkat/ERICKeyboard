package com.vatoo.erick.shared

/** What a tap on a suggestion does. A screen reader says it: [textKey] finds the text in [ErickAppTranslations]. */
enum class SuggestionType(val textKey: String) {
    /** Adds letters to the word before the cursor. */
    COMPLETION("Completion"),

    /** Replaces the word before the cursor, which looks like a typing error. */
    CORRECTION("Correction"),

    /** Adds a new word. */
    NEXT_WORD("Next word")
}

/**
 * A word on the suggestion bar. In a completion, the first [typedLength] letters are the ones that the user typed:
 * the bar shows them regular, and the rest bold.
 */
data class Suggestion(val text: String, val type: SuggestionType, val typedLength: Int = 0)

/**
 * Gives [text] its type, for a user who typed [typed]. A word that adds letters is a completion, also when it changes
 * an accent in the typed ones. Without new letters, a changed accent is a correction. A changed capital gets no mark.
 */
internal fun suggestionFor(typed: String, text: String): Suggestion {
    val isCompletion = if (text.length > typed.length) {
        typed.indices.all { baseLetter(typed[it]) == baseLetter(text[it]) }
    } else {
        text.equals(typed, ignoreCase = true)
    }
    return if (isCompletion) {
        Suggestion(text, SuggestionType.COMPLETION, typed.length)
    } else {
        Suggestion(text, SuggestionType.CORRECTION)
    }
}

/** The small letter without its accent. */
private fun baseLetter(letter: Char): Char = letter.lowercaseChar().let { baseLetters[it] ?: it }

private val baseLetters: Map<Char, Char> = mapOf(
    'a' to "áàâãäå",
    'c' to "ç",
    'e' to "éèêë",
    'i' to "íìîï",
    'n' to "ñ",
    'o' to "óòôõöø",
    'u' to "úùûü",
    'y' to "ÿ"
).flatMap { (base, accented) -> accented.map { it to base } }.toMap()

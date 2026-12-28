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

/**
 * Gives [word] the capitals of the letters that the user [typed]: "Hel" and "hello" make "Hello", and "HEL" makes
 * "HELLO". A capital of the word stays, such as the one of a German noun. With Caps Lock, "H" makes "HELLO" too.
 */
internal fun withCapitalsOf(typed: String, word: String, isCapsLocked: Boolean = false): String {
    // An opening quote can stand before the typed letters
    val letters = typed.dropWhile { !it.isLetter() }
    val lettersOnly = letters.filter(Char::isLetter)
    if (lettersOnly.length > (if (isCapsLocked) 0 else 1) && lettersOnly.all(Char::isUpperCase)) return inCapitals(word)

    val result = word.toCharArray()
    val start = word.indexOfFirst(Char::isLetter).coerceAtLeast(0)
    for (i in 0 until minOf(letters.length, word.length - start)) {
        val letter = word[start + i]
        // Behind a mistake, the letters do not belong together. The first letter is always the start of the word.
        if (i > 0 && baseLetter(letters[i]) != baseLetter(letter)) break
        if (letters[i].isUpperCase()) result[start + i] = capital(letter)
    }
    return result.concatToString()
}

internal fun inCapitals(word: String): String = word.map(::capital).joinToString("")

/** Also behind an apostrophe, but not behind a digit: "2nd" stays. */
internal fun withFirstCapital(word: String): String {
    val first = word.indexOfFirst(Char::isLetterOrDigit)
    return if (first < 0) word else word.replaceRange(first, first + 1, capital(word[first]).toString())
}

/** Kotlin turns "ß" into "SS", which is another word when it comes back. The dials also type "ẞ". */
private fun capital(letter: Char): Char = if (letter == 'ß') 'ẞ' else letter.uppercaseChar()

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

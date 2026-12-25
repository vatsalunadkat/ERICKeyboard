package com.vatoo.erick.shared

/** The characters a word is made of. Any other character ends the word. */
internal fun isWordCharacter(ch: Char): Boolean = ch.isLetterOrDigit() || ch == '\''

// The prediction trie goes one call deeper for each character
internal const val MAX_WORD_LENGTH = 64

/** Returns [text] as ERICK stores a word that the user enters, or null when it is not one word. */
internal fun normalizeEnteredWord(text: String): String? {
    // Phone keyboards may type a curly apostrophe; the dictionaries use the straight one
    val normalized = text.lowercase().replace('\u2019', '\'').trim { !isWordCharacter(it) }
    return normalized.takeIf { it.length in 1..MAX_WORD_LENGTH && it.all(::isWordCharacter) }
}

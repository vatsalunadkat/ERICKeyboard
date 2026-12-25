package com.vatoo.erick.shared

/** The characters a word is made of. Any other character ends the word. */
internal fun isWordCharacter(ch: Char): Boolean = ch.isLetterOrDigit() || ch == '\''

/** The user's list of words that ERICK never suggests. Each platform stores the list. */
object WordBlocklist {
    /** Returns [word] as the list stores it, or null when it is not one word. */
    fun normalize(word: String): String? {
        // Phone keyboards may type a curly apostrophe; the dictionaries use the straight one
        val normalized = word.lowercase().replace('\u2019', '\'').trim { !isWordCharacter(it) }
        return normalized.takeIf { it.isNotEmpty() && it.all(::isWordCharacter) }
    }
}

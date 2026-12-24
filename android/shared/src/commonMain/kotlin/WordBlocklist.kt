package com.vatoo.erick.shared

/** The user's list of words that ERICK never suggests. Each platform stores the list. */
object WordBlocklist {
    /** Returns [word] as the list stores it, or null when it is not one word. */
    fun normalize(word: String): String? {
        // Phone keyboards may type a curly apostrophe; the dictionaries use the straight one
        val normalized = word.trim().lowercase().replace('\u2019', '\'')
        return normalized.takeIf { it.isNotEmpty() && it.none(Char::isWhitespace) }
    }
}

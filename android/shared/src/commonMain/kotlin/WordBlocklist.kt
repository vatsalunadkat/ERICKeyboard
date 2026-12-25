package com.vatoo.erick.shared

/** The user's list of words that ERICK never suggests. Each platform stores the list. */
object WordBlocklist {
    /** Returns [word] as the list stores it, or null when it is not one word. */
    fun normalize(word: String): String? = normalizeEnteredWord(word)
}

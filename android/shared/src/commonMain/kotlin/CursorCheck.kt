package com.vatoo.erick.shared

/**
 * For iOS, which can give the keyboard the text of the field before. A move of the cursor makes iOS read the text again,
 * so the keyboard moves it one letter to the left and compares the texts.
 */
object CursorCheck {
    // iOS gives only a part of a long text, and that part can end in another place after the move
    private const val LONG_TEXT = 20

    /**
     * Whether the same word still stands before the cursor. The old text is from before the move, the new text from after
     * it. The text further to the left does not count, because iOS can cut it at another place.
     */
    fun isSameWord(oldBefore: String, oldAfter: String, newBefore: String, newAfter: String): Boolean {
        val expectedBefore = oldBefore.dropLast(1)
        val expectedAfter = oldBefore.takeLast(1) + oldAfter
        return expectedBefore.takeLastWhile(::isWordCharacter) == newBefore.takeLastWhile(::isWordCharacter) &&
            startsAlike(expectedAfter, newAfter)
    }

    private fun startsAlike(first: String, second: String): Boolean {
        val length = minOf(first.length, second.length)
        return first == second || length >= LONG_TEXT && first.take(length) == second.take(length)
    }
}

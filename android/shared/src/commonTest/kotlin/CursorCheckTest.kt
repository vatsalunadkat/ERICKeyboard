package com.vatoo.erick.shared

import kotlin.test.Test
import kotlin.test.assertEquals

class CursorCheckTest {
    @Test
    fun knowsTheWordInTheSameField() {
        assertSameWord(true, oldText = "Th|", newText = "T|h")
        assertSameWord(true, oldText = "t|", newText = "|t")
        assertSameWord(true, oldText = "see th| now", newText = "see t|h now")
        assertSameWord(true, oldText = "First line.\nt|", newText = "First line.\n|t")
    }

    @Test
    fun knowsAnotherWord() {
        assertSameWord(false, oldText = "Th|", newText = "mee|t")
        assertSameWord(false, oldText = "t|", newText = "mee|t")
        assertSameWord(false, oldText = "th|", newText = "wit|h")
        assertSameWord(false, oldText = "see in|", newText = "begi|n")
    }

    @Test
    fun knowsACursorThatCouldNotMove() {
        assertSameWord(false, oldText = "Th|", newText = "|")
        assertSameWord(false, oldText = "t|", newText = "|")
        assertSameWord(false, oldText = "Th|", newText = "|meet")
        assertSameWord(false, oldText = "a|", newText = "|about")
        assertSameWord(false, oldText = "a|", newText = "|a cat")
        assertSameWord(false, oldText = "oo|", newText = "oo|")
    }

    @Test
    fun iosCanCutALongTextInAnotherPlace() {
        assertSameWord(true, oldText = "One. Two. th|", newText = "Two. t|h")
        assertSameWord(true, oldText = "th| and then a long text", newText = "t|h and then a long text that goes on")
        assertSameWord(false, oldText = "th| and more", newText = "t|h and")
    }

    private fun assertSameWord(expected: Boolean, oldText: String, newText: String) {
        val (oldBefore, oldAfter) = oldText.split("|")
        val (newBefore, newAfter) = newText.split("|")
        assertEquals(expected, CursorCheck.isSameWord(oldBefore, oldAfter, newBefore, newAfter), "$oldText to $newText")
    }
}

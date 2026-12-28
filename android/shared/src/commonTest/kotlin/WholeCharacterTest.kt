package com.vatoo.erick.shared

import kotlin.test.Test
import kotlin.test.assertEquals

class WholeCharacterTest {
    /** Each is one character for the user, but most have two or more [Char]s. */
    private val wholeCharacters = mapOf(
        "letter" to "a",
        "accent in the letter" to "\u00E9",
        "accent as a mark" to "e\u0301",
        "emoji" to "\uD83D\uDE00",
        "heart with a variation selector" to "\u2764\uFE0F",
        "keycap" to "1\uFE0F\u20E3",
        "skin tone" to "\uD83D\uDC4D\uD83C\uDFFD",
        "family" to "\uD83D\uDC68\u200D\uD83D\uDC69\u200D\uD83D\uDC67",
        "flag" to "\uD83C\uDDEB\uD83C\uDDEE",
        "flag of Scotland" to "\uD83C\uDFF4\uDB40\uDC67\uDB40\uDC62\uDB40\uDC73\uDB40\uDC63\uDB40\uDC74\uDB40\uDC7F",
    )

    @Test
    fun firstWholeCharacterKeepsAllOfIt() {
        for ((name, character) in wholeCharacters) {
            assertEquals(character, firstWholeCharacter(character), name)
            assertEquals(character, firstWholeCharacter(character + "b"), "$name before a letter")
            assertEquals(character, firstWholeCharacter(character + character), "$name twice")
        }
        assertEquals("", firstWholeCharacter(""))
    }

    @Test
    fun aNewCharacterReplacesTheOldOne() {
        for ((name, character) in wholeCharacters) {
            assertEquals(character, replacedCharacter("b", "b$character"), "$name behind")
            assertEquals(character, replacedCharacter("b", "${character}b"), "$name in front")
            assertEquals("b", replacedCharacter(character, character + "b"), "a letter behind $name")
            assertEquals(character, replacedCharacter("", character), "$name in an empty field")
            assertEquals(character, replacedCharacter(character, character + character), "$name again")
        }
        assertEquals("x", replacedCharacter("\u00E4", "xyz"), "pasted text")
        // The new character starts with the old one
        assertEquals("e\u0301", replacedCharacter("e", "e\u0301"), "an accent behind the letter")
        assertEquals("\u2764\uFE0F", replacedCharacter("\u2764", "\u2764\uFE0F\u2764"), "a heart in front")
        assertEquals("", replacedCharacter("b", ""), "deleted")
    }

    @Test
    fun limitedNameCutsTheEnd() {
        assertEquals("", CustomLayoutManager.limitedName(""))
        assertEquals("n".repeat(30), CustomLayoutManager.limitedName("n".repeat(30)))
        assertEquals("n".repeat(30), CustomLayoutManager.limitedName("n".repeat(30) + "x"))
        assertEquals("n".repeat(30), CustomLayoutManager.limitedName("n".repeat(30) + "x".repeat(10)))
    }

    @Test
    fun limitedNameLeavesOutACharacterThatDoesNotFit() {
        for ((name, character) in wholeCharacters) {
            val lettersBefore = "n".repeat(30 - character.length)
            assertEquals(lettersBefore + character, CustomLayoutManager.limitedName(lettersBefore + character + "x"), "$name fits")
            if (character.length > 1) {
                assertEquals("n$lettersBefore", CustomLayoutManager.limitedName("n$lettersBefore$character"), "$name does not fit")
            }
        }
    }
}

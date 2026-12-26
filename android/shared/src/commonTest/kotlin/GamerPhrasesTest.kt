package com.vatoo.erick.shared

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class GamerPhrasesTest {
    private val english = KeyboardLanguage.ENGLISH
    private val requests = GamerPhraseGroup.REQUESTS

    @Test
    fun theEnglishPhrasesAreTheOnesOfTheTicket() {
        assertEquals(
            listOf(
                listOf("Enemy here", "Behind you", "Watch out", "Incoming", "All clear"),
                listOf("1 left", "2 left", "3 left", "4 left", "All down"),
                listOf("Need help", "Need healing", "Cover me", "Wait for me", "Follow me"),
                listOf("Nice!", "Thanks!", "Sorry!", "Yes", "No"),
                listOf("Good game", "Good luck", "One more?", "\uD83D\uDE02", "\uD83D\uDC4D"),
            ),
            GamerPhraseGroup.entries.map { GamerPhrases.defaults(english, it) },
        )
    }

    @Test
    fun everyLanguageHasFiveDifferentShortPhrasesInEachGroup() {
        for (language in KeyboardLanguage.entries) for (group in GamerPhraseGroup.entries) {
            val phrases = GamerPhrases.defaults(language, group)
            assertEquals(GamerPhrases.PHRASES_PER_GROUP, phrases.toSet().size, "$language $group")
            for (phrase in phrases) {
                assertTrue(phrase.isNotBlank() && phrase == phrase.trim(), "$language: $phrase")
                assertTrue(phrase.length <= GamerPhrases.MAX_LENGTH, "$language: $phrase")
            }
            if (language != english) assertNotEquals(GamerPhrases.defaults(english, group), phrases, "$language $group")
        }
    }

    @Test
    fun aChangedPhraseIsKeptInEveryLanguageAndTheOthersFollowTheLanguage() {
        val stored = GamerPhrases.change("", english, requests, 1, "Heal \"me\" \\ now")

        assertEquals(
            listOf("Need help", "Heal \"me\" \\ now", "Cover me", "Wait for me", "Follow me"),
            GamerPhrases.phrases(stored, english, requests),
        )
        assertEquals(
            listOf("Brauche Hilfe", "Heal \"me\" \\ now", "Gebt mir Deckung", "Wartet auf mich", "Folgt mir"),
            GamerPhrases.phrases(stored, KeyboardLanguage.GERMAN, requests),
        )
        assertEquals(
            GamerPhrases.defaults(english, GamerPhraseGroup.CALLOUTS),
            GamerPhrases.phrases(stored, english, GamerPhraseGroup.CALLOUTS),
        )
    }

    @Test
    fun everyPhraseCanBeChangedOnItsOwn() {
        var stored = ""
        for (group in GamerPhraseGroup.entries) for (index in 0 until GamerPhrases.PHRASES_PER_GROUP) {
            stored = GamerPhrases.change(stored, english, group, index, "$group $index")
        }
        for (group in GamerPhraseGroup.entries) {
            assertEquals(List(5) { "$group $it" }, GamerPhrases.phrases(stored, english, group))
        }
    }

    @Test
    fun anEmptyOrDefaultPhraseGoesBackToTheDefaultOne() {
        val changed = GamerPhrases.change("", english, requests, 0, "SOS")
        for (text in listOf("", "  \n", "Need help", " Need help ")) {
            val stored = GamerPhrases.change(changed, english, requests, 0, text)
            assertEquals("Need help", GamerPhrases.phrases(stored, english, requests)[0])
            assertEquals("Brauche Hilfe", GamerPhrases.phrases(stored, KeyboardLanguage.GERMAN, requests)[0])
        }
    }

    @Test
    fun aPhraseIsOneShortLine() {
        val expected = mapOf(
            "  Go\nleft\t" to "Go left",
            "a".repeat(30) to "a".repeat(24),
            "a".repeat(23) + " bcd" to "a".repeat(23),
            // An emoji is two characters long and is never cut in half
            "a".repeat(23) + "\uD83D\uDC4D" to "a".repeat(23),
            "a".repeat(22) + "\uD83D\uDC4D" to "a".repeat(22) + "\uD83D\uDC4D",
            // Nor is one that has several parts: a flag, a skin tone, a family
            "a".repeat(21) + "\uD83C\uDDEB\uD83C\uDDEE" to "a".repeat(21),
            "a".repeat(22) + "\uD83D\uDC4D\uD83C\uDFFD" to "a".repeat(22),
            "a".repeat(20) + "\uD83D\uDC68\u200D\uD83D\uDC69\u200D\uD83D\uDC67" to "a".repeat(20),
        )
        for ((text, phrase) in expected) {
            val stored = GamerPhrases.change("", english, requests, 0, text)
            assertEquals(phrase, GamerPhrases.phrases(stored, english, requests)[0])
        }
        // While the user types, a space at the end must stay
        assertEquals("Go ", GamerPhrases.limitLength("Go "))
        assertEquals("a".repeat(24), GamerPhrases.limitLength("a".repeat(25)))
    }

    @Test
    fun damagedTextGivesTheDefaultPhrases() {
        val good = GamerPhrases.change("", english, requests, 0, "SOS")
        val damaged = listOf(
            "", "{", good.dropLast(1), good.dropLast(3), "[]", "null", "\"SOS\"", "$good x",
            """{"REQUESTS_0": 5}""", """{"REQUESTS_0": ["SOS"]}""", """{"REQUESTS_0": ""}""",
            """{"REQUESTS_9": "SOS", "OTHER_0": "SOS"}""",
        )
        for (stored in damaged) {
            for (group in GamerPhraseGroup.entries) {
                assertEquals(GamerPhrases.defaults(english, group), GamerPhrases.phrases(stored, english, group), stored)
            }
            val repaired = GamerPhrases.change(stored, english, requests, 0, "SOS")
            assertEquals("SOS", GamerPhrases.phrases(repaired, english, requests)[0], stored)
        }
    }

    @Test
    fun oneBrokenEntryDoesNotRemoveTheOthers() {
        val stored = """{"REQUESTS_0": 5, "REQUESTS_1": "Medic", "REQUESTS_2": "${"b".repeat(40)}"}"""
        assertEquals(
            listOf("Need help", "Medic", "b".repeat(24)),
            GamerPhrases.phrases(stored, english, requests).take(3),
        )
    }
}

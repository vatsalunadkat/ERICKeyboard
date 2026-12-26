package com.vatoo.erick.shared

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class GamerWheelTest {

    @Test
    fun theFirstPageHasFiveGroupsAndTheKeys() {
        assertEquals(
            listOf("Callouts", "Counts", "Requests", "Reactions", "Social", "Keys"),
            labels(GamerPage.START),
        )
    }

    @Test
    fun eachGroupHasItsFivePhrasesAndBack() {
        for (group in GamerPhraseGroup.entries) {
            val page = GamerPage.entries.single { it.group == group }
            assertEquals(GamerPhrases.defaults(KeyboardLanguage.ENGLISH, group) + "Back", labels(page))
            assertTrue(fields(page).take(5).all { it.action == GamerAction.TYPE_PHRASE })
        }
    }

    @Test
    fun theKeysPageHasItsActions() {
        assertEquals(
            listOf(
                GamerAction.ENTER, GamerAction.BACKSPACE, GamerAction.SPACE,
                GamerAction.LETTERS, GamerAction.NUMBERS, GamerAction.OPEN_PAGE,
            ),
            fields(GamerPage.KEYS).map { it.action },
        )
    }

    @Test
    fun everyPageHasTheSameSixDirectionsAndBackIsAlwaysNorthWest() {
        for (page in GamerPage.entries) {
            assertEquals(
                listOf(Direction.N, Direction.NE, Direction.SE, Direction.S, Direction.SW, Direction.NW),
                fields(page).map { it.direction },
            )
            if (page != GamerPage.START) {
                assertEquals("Back", fields(page).last().label)
                assertEquals(GamerPage.START, fields(page).last().opens)
            }
        }
    }

    @Test
    fun aFieldIsDrawnWhereATouchChoosesIt() {
        for (field in fields(GamerPage.START)) for (offset in listOf(-29, 0, 29)) {
            val angle = (field.centerDegrees + offset) * PI / 180
            assertEquals(
                field.direction,
                GamerWheel.directionAt(x = (100 * cos(angle)).toFloat(), y = (100 * sin(angle)).toFloat()),
                "$offset degrees from the middle",
            )
        }
    }

    @Test
    fun everyFieldHasASpokenNameInEveryLanguage() {
        for (language in KeyboardLanguage.entries) for (page in GamerPage.entries) {
            for (field in GamerWheel.fields(page, language, emptyMap())) {
                assertTrue(field.label.isNotBlank() && field.spokenName.isNotBlank())
            }
        }
        assertEquals("Backspace", fields(GamerPage.KEYS)[1].spokenName)
        assertEquals("Rucktaste", GamerWheel.fields(GamerPage.KEYS, KeyboardLanguage.GERMAN, emptyMap())[1].spokenName)
    }

    @Test
    fun gamerModeTextsAreTranslatedInEveryLanguage() {
        val texts = listOf(
            "Gamer Mode",
            "Adds a button to the top bar. It opens a wheel of ready-made phrases in the place of the dials, and two flicks type a phrase. One finger or one stick is enough.",
            "With a controller, Select opens and closes the wheel. In the wheel, B goes back and A presses Enter.",
            "Send at Once",
            "Presses Enter after each phrase. Some apps then start a new line and do not send the message.",
            "Phrases", "Phrase",
            "Change the phrases of the wheel. An empty phrase goes back to the default one, in your keyboard language. A phrase has at most 24 characters.",
            "Change the phrases in the settings of the ERICK app.",
            "Open phrase wheel", "Return to keyboard", "Reset to Defaults",
        ) + labels(GamerPage.START) + listOf("Back", "Space", "Letters", "Numbers")
        // These words are the same as in English, apart from an accent
        val sameWord = setOf(
            KeyboardLanguage.FRENCH to "Phrase", KeyboardLanguage.FRENCH to "Phrases",
            KeyboardLanguage.FRENCH to "Reactions", KeyboardLanguage.FRENCH to "Social",
            KeyboardLanguage.SPANISH to "Social", KeyboardLanguage.PORTUGUESE to "Social",
        )
        for (language in KeyboardLanguage.entries - KeyboardLanguage.ENGLISH) for (text in texts) {
            val translation = ErickAppTranslations.text(language, text)
            if (language to text !in sameWord) assertNotEquals(text, translation, "Missing translation for $language")
            assertTrue(translation.all { it.code < 128 }, "Accent in the $language text: $translation")
        }
    }

    private fun fields(page: GamerPage): List<GamerField> =
        GamerWheel.fields(page, KeyboardLanguage.ENGLISH, emptyMap())

    private fun labels(page: GamerPage): List<String> = fields(page).map { it.label }
}

package com.vatoo.erick.shared

import kotlin.math.roundToInt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class HapticFeedbackTest {

    private val feltLevels = HapticLevel.entries - HapticLevel.OFF

    @Test
    fun storageKeysAreStable() {
        assertEquals(
            listOf(
                "haptic_level_letters", "haptic_level_utility_keys", "haptic_level_suggestions",
                "haptic_level_errors", "haptic_level_mode_changes", "haptic_level_held_delete"
            ),
            HapticType.entries.map { it.preferenceKey }
        )
        assertEquals(listOf("off", "light", "medium", "strong"), HapticLevel.entries.map { it.key })
    }

    @Test
    fun defaultLevels() {
        assertEquals(
            mapOf(
                HapticType.LETTERS to HapticLevel.LIGHT,
                HapticType.UTILITY_KEYS to HapticLevel.MEDIUM,
                HapticType.SUGGESTIONS to HapticLevel.LIGHT,
                HapticType.ERRORS to HapticLevel.STRONG,
                HapticType.MODE_CHANGES to HapticLevel.MEDIUM,
                HapticType.HELD_DELETE to HapticLevel.LIGHT
            ),
            HapticType.entries.associateWith { it.defaultLevel }
        )
    }

    @Test
    fun storedKeyGivesItsLevelAndUnknownKeyGivesTheDefault() {
        for (type in HapticType.entries) {
            for (level in HapticLevel.entries) {
                assertEquals(level, type.levelForKey(level.key))
            }
            for (unknown in listOf(null, "", "LIGHT", "extreme")) {
                assertEquals(type.defaultLevel, type.levelForKey(unknown), "$type, key $unknown")
            }
        }
    }

    @Test
    fun offHasNoPulses() {
        for (type in HapticType.entries) {
            assertEquals(emptyList(), type.pattern(HapticLevel.OFF))
        }
    }

    // The one-shot vibrations before ERICK-169: 18 ms at 80 of 255, and 25 ms at 128 of 255.
    @Test
    fun defaultLetterAndUtilityPatternsKeepTheEarlierVibration() {
        val letter = HapticType.LETTERS.pattern(HapticLevel.LIGHT).single()
        assertEquals(0L to 18L, letter.pauseMillis to letter.lengthMillis)
        assertEquals(80, (letter.strength * 255).roundToInt())

        val utility = HapticType.UTILITY_KEYS.pattern(HapticLevel.MEDIUM).single()
        assertEquals(0L to 25L, utility.pauseMillis to utility.lengthMillis)
        assertEquals(128, (utility.strength * 255).roundToInt())
    }

    @Test
    fun patternShapes() {
        val letter = lengths(HapticType.LETTERS).single()
        val utility = lengths(HapticType.UTILITY_KEYS).single()
        val suggestion = lengths(HapticType.SUGGESTIONS)
        val error = lengths(HapticType.ERRORS).single()
        val modeChange = lengths(HapticType.MODE_CHANGES)
        val heldDelete = lengths(HapticType.HELD_DELETE).single()

        assertTrue(heldDelete < letter)
        assertTrue(letter < utility)
        assertTrue(error >= 3 * utility)
        assertEquals(listOf(letter, letter), suggestion)
        assertEquals(2, modeChange.size)
        assertTrue(modeChange[0] < modeChange[1])
    }

    @Test
    fun typesDifferAtTheSameLevel() {
        for (level in feltLevels) {
            val patterns = HapticType.entries.map { it.pattern(level) }
            assertEquals(patterns.size, patterns.toSet().size, "level $level")
        }
        // Also where a pulse has no length of its own, as on an iPhone, these two keep a different rhythm
        assertNotEquals(
            HapticType.SUGGESTIONS.pattern(HapticLevel.LIGHT)[1].pauseMillis,
            HapticType.MODE_CHANGES.pattern(HapticLevel.LIGHT)[1].pauseMillis
        )
    }

    @Test
    fun strengthGrowsWithTheLevel() {
        for (type in HapticType.entries) {
            val strengths = feltLevels.map { level -> type.pattern(level).map { it.strength }.distinct().single() }
            assertEquals(strengths.sorted().distinct(), strengths)
            assertTrue(strengths.all { it > 0f && it <= 1f })
        }
    }

    // The fastest deletions of a held backspace are 100 ms apart
    @Test
    fun heldDeletePatternEndsBeforeTheNextDeletion() {
        val total = HapticType.HELD_DELETE.pattern(HapticLevel.STRONG).sumOf { it.pauseMillis + it.lengthMillis }
        assertTrue(total < 100)
    }

    @Test
    fun settingsTextsAreTranslated() {
        val texts = HapticType.entries.map { it.textKey } + HapticLevel.entries.map { it.textKey } + listOf(
            "Customize Haptics", "Set the vibration strength for each type of action.", "Reset to Defaults"
        )
        for (language in KeyboardLanguage.entries - KeyboardLanguage.ENGLISH) {
            for (text in texts) {
                // The French word is the English word
                if (language == KeyboardLanguage.FRENCH && text == "Suggestions") continue
                assertNotEquals(
                    ErickAppTranslations.text(KeyboardLanguage.ENGLISH, text),
                    ErickAppTranslations.text(language, text),
                    "$language: $text"
                )
            }
        }
        // "Light" alone is the bright theme in this catalog, "Hell" in German
        assertEquals("Light", ErickAppTranslations.text(KeyboardLanguage.ENGLISH, HapticLevel.LIGHT.textKey))
        assertEquals("Leicht", ErickAppTranslations.text(KeyboardLanguage.GERMAN, HapticLevel.LIGHT.textKey))
    }

    private fun lengths(type: HapticType) = type.pattern(HapticLevel.MEDIUM).map { it.lengthMillis }
}

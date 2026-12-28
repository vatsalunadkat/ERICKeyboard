package com.vatoo.erick.shared

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

class KeyboardLanguageTest {

    private val languagesByKey = mapOf(
        "english" to KeyboardLanguage.ENGLISH,
        "spanish" to KeyboardLanguage.SPANISH,
        "portuguese" to KeyboardLanguage.PORTUGUESE,
        "french" to KeyboardLanguage.FRENCH,
        "german" to KeyboardLanguage.GERMAN,
        "italian" to KeyboardLanguage.ITALIAN,
        "norwegian_bokmal" to KeyboardLanguage.NORWEGIAN_BOKMAL,
        "danish" to KeyboardLanguage.DANISH,
        "swedish" to KeyboardLanguage.SWEDISH,
        "finnish" to KeyboardLanguage.FINNISH
    )

    @Test
    fun storedKeysDoNotChange() {
        assertEquals(languagesByKey, KeyboardLanguage.entries.associateBy { it.key })
    }

    @Test
    fun everyStoredKeyGivesItsLanguage() {
        languagesByKey.forEach { (key, language) -> assertEquals(language, KeyboardLanguage.fromKey(key)) }
    }

    @Test
    fun unknownOrMissingKeyGivesEnglish() {
        listOf(null, "", " ", "klingon", "German", "GERMAN", "NORWEGIAN_BOKMAL", "de", "german ").forEach { key ->
            assertEquals(KeyboardLanguage.ENGLISH, KeyboardLanguage.fromKey(key), "$key")
        }
    }

    @Test
    fun theSettingsShowTheseNamesInThisOrder() {
        assertEquals(
            listOf(
                "English",
                "Español (Spanish)",
                "Português (Portuguese)",
                "Français (French)",
                "Deutsch (German)",
                "Italiano (Italian)",
                "Norsk Bokmål (Norwegian Bokmål)",
                "Dansk (Danish)",
                "Svenska (Swedish)",
                "Suomi (Finnish)"
            ),
            KeyboardLanguage.entries.map { it.displayName }
        )
    }

    @Test
    fun theTypingTipShowsTheseNames() {
        assertEquals(
            listOf(
                "English", "Español", "Português", "Français", "Deutsch",
                "Italiano", "Norsk Bokmål", "Dansk", "Svenska", "Suomi"
            ),
            KeyboardLanguage.entries.map { it.ownName }
        )
    }

    @Test
    fun theSettingsShowTheseLines() {
        assertEquals(
            listOf(
                "Full logical and efficiency support.",
                "Includes accented vowels, ü, ñ, and inverted punctuation.",
                "Includes accented vowels, tilde vowels, and ç.",
                "Includes accents, cedilla, and apostrophe-heavy prediction data.",
                "Includes umlauts and ß.",
                "Includes accented vowels and Italian prediction data.",
                "Scandinavian profile with æ, ø, and å.",
                "Scandinavian profile with æ, ø, and å.",
                "Scandinavian profile with å, ä, and ö.",
                "Includes ä and ö with Finnish prediction data."
            ),
            KeyboardLanguage.entries.map { it.settingsText }
        )
    }

    @Test
    fun theLineInTheSettingsIsTranslatedInEveryLanguage() {
        for (shown in KeyboardLanguage.entries) {
            for (language in KeyboardLanguage.entries - KeyboardLanguage.ENGLISH) {
                assertNotEquals(
                    shown.settingsText,
                    ErickAppTranslations.text(language, shown.settingsText),
                    "Missing translation for $language",
                )
            }
        }
    }

    @Test
    fun everyLanguageHasWordsForTheStartOfASentence() {
        for (language in KeyboardLanguage.entries) {
            val words = WordPredictionEngine.createWithDefaultDictionary(language).getDefaultSuggestions()
            assertEquals(3, words.size, "$language")
        }
    }

    @Test
    fun localeTagsDoNotChange() {
        assertEquals(
            listOf("en", "es", "pt", "fr", "de", "it", "nb", "da", "sv", "fi"),
            KeyboardLanguage.entries.map(KeyboardLanguageProfiles::localeTag)
        )
    }
}

package com.vatoo.erick.shared

import kotlin.test.Test
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class ErickAppTranslationsTest {

    @Test
    fun amoledThemeNameIsTranslatedInEveryLanguage() {
        KeyboardLanguage.entries
            .filter { it != KeyboardLanguage.ENGLISH }
            .forEach { language ->
                assertNotEquals(
                    "AMOLED Black",
                    ErickAppTranslations.text(language, "AMOLED Black"),
                    "Missing translation for $language",
                )
            }
    }

    @Test
    fun theTextAboutSpecialLettersIsTranslatedInEveryLanguage() {
        val text = "With 8 sections, the special letters are on the letter dials. With 6 sections, they are in Symbols: swipe up and left with the right dial."
        for (language in KeyboardLanguage.entries - KeyboardLanguage.ENGLISH) {
            assertNotEquals(text, ErickAppTranslations.text(language, text), "Missing translation for $language")
        }
    }

    @Test
    fun customLayoutReasonIsTranslatedInEveryLanguage() {
        val text = "Custom layouts need 8 sections"
        for (language in KeyboardLanguage.entries - KeyboardLanguage.ENGLISH) {
            assertNotEquals(text, ErickAppTranslations.text(language, text), "Missing translation for $language")
        }
    }

    @Test
    fun everyReasonToRefuseAFileIsTranslatedInEveryLanguage() {
        for (problem in LearnedWordsFileProblem.entries) {
            for (language in KeyboardLanguage.entries - KeyboardLanguage.ENGLISH) {
                assertNotEquals(
                    problem.message,
                    ErickAppTranslations.text(language, problem.message),
                    "Missing translation for $language",
                )
            }
        }
    }

    @Test
    fun backgroundImageTextsAreTranslatedInEveryLanguage() {
        val texts = listOf(
            "Background Image",
            "Choose Image",
            "Remove Image",
            "Overlay Opacity",
            "Overlay Style",
            "Blur",
            "Background image preview",
            "ERICK keeps a small copy of the photo on this device. It cannot see your other photos.",
            "Text can be hard to read when the overlay is below 20%.",
            "ERICK could not use this photo. Nothing has changed.",
            "Choose the image in the settings of the ERICK app.",
        )
        KeyboardLanguage.entries
            .filter { it != KeyboardLanguage.ENGLISH }
            .forEach { language ->
                texts.forEach { text ->
                    assertNotEquals(text, ErickAppTranslations.text(language, text), "Missing translation for $language")
                }
            }
    }

    @Test
    fun displaySizeTextsAreTranslatedInEveryLanguage() {
        val texts = listOf(
            "Text and Dial Size", "Label Size", "Preview and Suggestion Size", "Dial Size", "High Emphasis Preview",
            "Default", "Extra Large", "Maximum", "Keyboard preview",
            "Touch the dials to try them. Nothing is typed.",
            "Larger letters and action names on the dials. A label grows only as far as its segment allows.",
            "Larger characters and words in the top bar. The bar keeps its height, so a long word grows less.",
            "Larger dials to aim at. They use the empty space around them, and the keyboard keeps its height.",
            "The preview has a strong border, and the other labels are dimmer while you use a dial. The active character is larger where the bar has room.",
            "For the largest targets, turn on 6-Section Dial Mode. Its segments are larger than a dial size can make them.",
            "Make the labels, the preview, or the dials larger in Settings, Accessibility.",
            "Choose a larger label size when the letters on the dials are hard to read.",
            "Choose a larger preview size when the characters or the suggestions in the top bar are hard to read.",
            "Choose a larger dial size when you often miss a direction.",
            "In One-Handed mode the sizes work the same way. High Emphasis Preview helps you see the locked row.",
            "With a controller you do not touch the dials, so a larger preview helps more than larger dials.",
            "Try this next: open Settings, Accessibility, Text and Dial Size, and try each size in the preview.",
        )
        for (language in KeyboardLanguage.entries.filter { it != KeyboardLanguage.ENGLISH }) for (text in texts) {
            val translation = ErickAppTranslations.text(language, text)
            assertNotEquals(text, translation, "Missing translation for $language")
            assertTrue(translation.all { it.code < 128 }, "Accent in the $language text: $translation")
        }
    }

    @Test
    fun autoCapitalizeTextsAreTranslatedInEveryLanguage() {
        val texts = listOf(
            "Auto-Capitalize",
            "Automatically shift after sentence punctuation, Enter, and at the start of empty fields.",
            "Auto-cap on",
            "Auto-cap off",
        )
        for (language in KeyboardLanguage.entries - KeyboardLanguage.ENGLISH) for (text in texts) {
            val translation = ErickAppTranslations.text(language, text)
            assertNotEquals(text, translation, "Missing translation for $language")
            assertTrue(translation.all { it.code < 128 }, "Accent in the $language text: $translation")
        }
    }

    @Test
    fun suggestionTextsAreTranslatedInEveryLanguage() {
        val texts = SuggestionType.entries.map { it.textKey } + listOf(
            "How Suggestions Work",
            "What a tap does, and how ERICK learns your words.",
            "While you type a word, a tap on a suggestion replaces what you typed. The bold letters are the ones that it adds.",
            "A line under a word marks a correction: a tap changes letters or accents that you typed.",
            "After a complete word, a tap adds the next word.",
            "ERICK learns the words you type and suggests them.",
            "ERICK also learns which words you type one after the other. It learns nothing in a password field.",
            "See, add, or delete these words in Settings, Prediction, Learned Words.",
        ) + PrivacyTexts.android + PrivacyTexts.ios
        for (language in KeyboardLanguage.entries - KeyboardLanguage.ENGLISH) for (text in texts) {
            val translation = ErickAppTranslations.text(language, text)
            assertNotEquals(text, translation, "Missing translation for $language")
            assertTrue(translation.all { it.code < 128 }, "Accent in the $language text: $translation")
        }
    }
}

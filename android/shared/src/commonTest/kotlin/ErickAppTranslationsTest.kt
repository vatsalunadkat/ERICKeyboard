package com.vatoo.erick.shared

import kotlin.test.Test
import kotlin.test.assertNotEquals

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
            "Only stores your keyboard preferences and your background image locally",
            "It stores only keyboard preferences and your background image locally",
            "Only keyboard preferences and your background image are stored locally.",
            "Does NOT collect any text you type\nDoes NOT store passwords\nOnly stores preferences and your background image locally",
        )
        KeyboardLanguage.entries
            .filter { it != KeyboardLanguage.ENGLISH }
            .forEach { language ->
                texts.forEach { text ->
                    assertNotEquals(text, ErickAppTranslations.text(language, text), "Missing translation for $language")
                }
            }
    }
}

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
}

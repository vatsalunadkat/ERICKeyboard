package com.vatoo.erick

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import com.vatoo.erick.shared.ErickAppTranslations
import com.vatoo.erick.shared.KeyboardLanguage
import com.vatoo.erick.shared.KeyboardLanguageProfiles

val LocalAppLanguageKey = staticCompositionLocalOf { PreferencesManager.LANGUAGE_ENGLISH }
val LocalAppLocaleTag = staticCompositionLocalOf { KeyboardLanguageProfiles.localeTag(KeyboardLanguage.ENGLISH) }

@Composable
fun ProvideAppLanguage(
    preferencesManager: PreferencesManager,
    content: @Composable () -> Unit
) {
    val languageKey by preferencesManager.keyboardLanguage.collectAsState(initial = PreferencesManager.LANGUAGE_ENGLISH)
    val localeTag = remember(languageKey) {
        KeyboardLanguageProfiles.localeTag(languageKey.toKeyboardLanguage())
    }

    CompositionLocalProvider(
        LocalAppLanguageKey provides languageKey,
        LocalAppLocaleTag provides localeTag,
        content = content
    )
}

fun String.toKeyboardLanguage(): KeyboardLanguage = KeyboardLanguage.fromKey(this)

fun erickText(languageKey: String, english: String): String {
    return ErickAppTranslations.text(languageKey.toKeyboardLanguage(), english)
}

/** What TalkBack says for the arrow of a card. The place of the translated [title] is not the same in every language. */
fun expandLabel(languageKey: String, title: String, expanded: Boolean): String =
    erickText(languageKey, if (expanded) "Collapse {title}" else "Expand {title}").replace("{title}", title)

fun recoverableEnglishTitle(languageKey: String, english: String): String {
    val localized = erickText(languageKey, english)
    return if (languageKey == PreferencesManager.LANGUAGE_ENGLISH || localized.equals(english, ignoreCase = true)) {
        localized
    } else {
        "$localized ($english)"
    }
}

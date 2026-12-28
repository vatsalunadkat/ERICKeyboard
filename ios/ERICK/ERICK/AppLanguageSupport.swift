import SwiftUI
import SharedKeyboard

let erickAppGroupDefaults = UserDefaults(suiteName: "group.com.vatoo.erick") ?? .standard

private struct ErickLanguageKey: EnvironmentKey {
    static let defaultValue = "english"
}

extension EnvironmentValues {
    var erickLanguageKey: String {
        get { self[ErickLanguageKey.self] }
        set { self[ErickLanguageKey.self] = newValue }
    }
}

func erickLocaleIdentifier(for keyboardLanguage: String) -> String {
    KeyboardLanguageProfiles.shared.localeTag(language: sharedKeyboardLanguage(for: keyboardLanguage))
}

func sharedKeyboardLanguage(for keyboardLanguage: String) -> KeyboardLanguage {
    KeyboardLanguage.companion.fromKey(key: keyboardLanguage)
}

func erickText(_ english: String, languageKey: String) -> String {
    ErickAppTranslations.shared.text(language: sharedKeyboardLanguage(for: languageKey), english: english)
}

func recoverableEnglishTitle(for keyboardLanguage: String, english: String) -> String {
    let localized = erickText(english, languageKey: keyboardLanguage)
    return keyboardLanguage == "english" || localized.caseInsensitiveCompare(english) == .orderedSame
        ? localized
        : "\(localized) (\(english))"
}

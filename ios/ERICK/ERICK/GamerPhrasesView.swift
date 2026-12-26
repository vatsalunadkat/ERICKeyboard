import SwiftUI
import SharedKeyboard

/// The editor for the phrases of gamer mode. It stores each change at once, and the keyboard reads them when it opens.
struct GamerPhrasesView: View {
    @AppStorage("keyboard_language", store: SettingsView.appGroupDefaults) private var keyboardLanguage: String = "english"
    @AppStorage("gamer_phrases", store: SettingsView.appGroupDefaults) private var storedPhrases: String = ""

    // Not the stored phrases, because those have no space at the end, and the user can be in the middle of a phrase
    @State private var texts = GamerPhrasesView.noChanges
    @State private var showResetAlert = false

    private static let phrasesPerGroup = Int(GamerPhrases.shared.PHRASES_PER_GROUP)
    private static let noChanges = [String](repeating: "", count: GamerPhraseGroup.entries.count * phrasesPerGroup)

    private var language: KeyboardLanguage {
        sharedKeyboardLanguage(for: keyboardLanguage)
    }

    private func t(_ english: String) -> String {
        erickText(english, languageKey: keyboardLanguage)
    }

    /// A default phrase is only a placeholder, so its text is empty.
    private func loadTexts() {
        texts = GamerPhraseGroup.entries.flatMap { group in
            zip(
                GamerPhrases.shared.phrases(stored: storedPhrases, language: language, group: group),
                GamerPhrases.shared.defaults(language: language, group: group)
            ).map { phrase, defaultPhrase in phrase == defaultPhrase ? "" : phrase }
        }
    }

    private func store(_ text: String, at position: Int) {
        storedPhrases = GamerPhrases.shared.change(
            stored: storedPhrases,
            language: language,
            group: GamerPhraseGroup.entries[position / Self.phrasesPerGroup],
            index: Int32(position % Self.phrasesPerGroup),
            text: text
        )
    }

    var body: some View {
        List {
            Section {
                Text(t("Change the phrases of the wheel. An empty phrase goes back to the default one, in your keyboard language. A phrase has at most 24 characters."))
                    .font(.caption)
                    .foregroundColor(.secondary)
            }

            ForEach(Array(GamerPhraseGroup.entries.enumerated()), id: \.offset) { groupIndex, group in
                Section(header: Text(t(group.title))) {
                    let defaultPhrases = GamerPhrases.shared.defaults(language: language, group: group)
                    ForEach(Array(defaultPhrases.enumerated()), id: \.offset) { index, defaultPhrase in
                        let name = "\(t("Phrase")) \(index + 1)"
                        VStack(alignment: .leading, spacing: 2) {
                            Text(name)
                                .font(.caption)
                                .foregroundColor(.secondary)
                                .accessibilityHidden(true)
                            TextField(defaultPhrase, text: $texts[groupIndex * Self.phrasesPerGroup + index])
                                .accessibilityLabel("\(t(group.title)), \(name)")
                        }
                    }
                }
            }

            Button(t("Reset to Defaults"), role: .destructive) { showResetAlert = true }
        }
        .navigationTitle(recoverableEnglishTitle(for: keyboardLanguage, english: "Phrases"))
        .onAppear(perform: loadTexts)
        .onChange(of: texts) { oldTexts, newTexts in
            for (position, text) in newTexts.enumerated() where text != oldTexts[position] {
                let phrase = GamerPhrases.shared.limitLength(text: text)
                if phrase != text { texts[position] = phrase }
                store(phrase, at: position)
            }
        }
        .alert(t("Reset to Defaults"), isPresented: $showResetAlert) {
            Button(t("Reset to Defaults"), role: .destructive) {
                storedPhrases = ""
                texts = Self.noChanges
            }
            Button(t("Cancel"), role: .cancel) {}
        } message: {
            Text(t("This cannot be undone."))
        }
    }
}

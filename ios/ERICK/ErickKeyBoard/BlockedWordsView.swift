import SwiftUI

/// The short version of the host app's screen: a keyboard cannot type into its own text field, so words are added there.
struct BlockedWordsView: View {
    @AppStorage("keyboard_language", store: SettingsView.appGroupDefaults) private var keyboardLanguage: String = "english"
    var onBack: () -> Void
    var onWordsChanged: () -> Void

    @State private var words: [String] = []
    @State private var asksToClear = false

    private let store = BlockedWordsStore()

    private func t(_ english: String) -> String {
        erickText(english, languageKey: keyboardLanguage)
    }

    private func reloadWords() {
        words = store.load().sorted()
    }

    /// iOS closes a keyboard that shows an alert, so the question is a bar below the list, where the user always sees it.
    private var clearQuestion: some View {
        HStack(spacing: 20) {
            Text(t("This cannot be undone."))
                .font(.footnote)
                .fixedSize(horizontal: false, vertical: true)
            Spacer()
            Button(t("Cancel")) { asksToClear = false }
            Button(t("Clear All"), role: .destructive) {
                asksToClear = false
                store.removeAll()
                reloadWords()
                onWordsChanged()
            }
        }
        .padding()
        .background(Color(UIColor.systemGray6))
    }

    var body: some View {
        VStack(spacing: 0) {
            HStack {
                Button(action: onBack) {
                    Image(systemName: "arrow.left")
                        .font(.title3)
                        .padding()
                }
                .accessibilityLabel(t("Back"))
                Text(t("Blocked Words"))
                    .font(.headline)
                Spacer()
            }
            .background(Color(UIColor.systemGray6))

            List {
                Text("\(t("ERICK never suggests these words, in any language. You can still type them.")) \(t("Add words in the ERICK app."))")
                    .font(.caption)
                    .foregroundColor(.secondary)

                if words.isEmpty {
                    Text(t("No blocked words yet."))
                        .foregroundColor(.secondary)
                }
                ForEach(words, id: \.self) { word in
                    HStack {
                        Text(word)
                        Spacer()
                        Button {
                            store.remove(word)
                            reloadWords()
                            onWordsChanged()
                        } label: {
                            Image(systemName: "trash")
                        }
                        .buttonStyle(.borderless)
                        .accessibilityLabel("\(t("Unblock")) \(word)")
                    }
                }

                if !words.isEmpty {
                    Button(t("Clear All Blocked Words"), role: .destructive) { asksToClear = true }
                }
            }

            if asksToClear && !words.isEmpty {
                clearQuestion
            }
        }
        .onAppear(perform: reloadWords)
    }
}

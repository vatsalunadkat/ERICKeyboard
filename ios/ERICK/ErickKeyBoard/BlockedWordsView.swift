import SwiftUI

/// The short version of the host app's screen: a keyboard cannot type into its own text field, so words are added there.
struct BlockedWordsView: View {
    @AppStorage("keyboard_language", store: SettingsView.appGroupDefaults) private var keyboardLanguage: String = "english"
    var onBack: () -> Void
    var onWordsChanged: () -> Void

    @State private var words: [String] = []
    @State private var showClearAlert = false

    private let store = BlockedWordsStore()

    private func t(_ english: String) -> String {
        erickText(english, languageKey: keyboardLanguage)
    }

    private func reloadWords() {
        words = store.load().sorted()
    }

    var body: some View {
        VStack(spacing: 0) {
            HStack {
                Button(action: onBack) {
                    Image(systemName: "arrow.left")
                        .font(.title3)
                        .padding()
                }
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
                    Button(t("Clear All Blocked Words"), role: .destructive) { showClearAlert = true }
                }
            }
        }
        .onAppear(perform: reloadWords)
        .alert(t("Clear All Blocked Words"), isPresented: $showClearAlert) {
            Button(t("Clear All"), role: .destructive) {
                store.removeAll()
                reloadWords()
                onWordsChanged()
            }
            Button(t("Cancel"), role: .cancel) {}
        } message: {
            Text(t("This cannot be undone."))
        }
    }
}

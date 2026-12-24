import SwiftUI
import SharedKeyboard

struct BlockedWordsView: View {
    @AppStorage("keyboard_language", store: SettingsView.appGroupDefaults) private var keyboardLanguage: String = "english"
    @Environment(\.scenePhase) private var scenePhase

    @State private var words: [String] = []
    @State private var newWord = ""
    @State private var showClearAlert = false

    private let store = BlockedWordsStore()

    private var canAdd: Bool {
        WordBlocklist.shared.normalize(word: newWord) != nil
    }

    private func t(_ english: String) -> String {
        erickText(english, languageKey: keyboardLanguage)
    }

    private func reloadWords() {
        words = store.load().sorted()
    }

    private func addWord() {
        guard canAdd else { return }
        store.add(newWord)
        newWord = ""
        reloadWords()
    }

    var body: some View {
        List {
            Section(footer: Text(t("ERICK never suggests these words, in any language. You can still type them."))) {
                TextField(t("Word to block"), text: $newWord)
                    .textInputAutocapitalization(.never)
                    .autocorrectionDisabled()
                    .onSubmit(addWord)
                Text(t("One word, without spaces or hyphens"))
                    .font(.caption)
                    .foregroundColor(.secondary)
                Button(t("Block"), action: addWord)
                    .disabled(!canAdd)
            }

            Section {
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
                        } label: {
                            Image(systemName: "trash")
                        }
                        .buttonStyle(.borderless)
                        .accessibilityLabel("\(t("Unblock")) \(word)")
                    }
                }
            }

            if !words.isEmpty {
                Button(t("Clear All Blocked Words"), role: .destructive) { showClearAlert = true }
            }
        }
        .navigationTitle(recoverableEnglishTitle(for: keyboardLanguage, english: "Blocked Words"))
        .onAppear(perform: reloadWords)
        .onChange(of: scenePhase) {
            // The keyboard may have blocked a word while another app was open
            reloadWords()
        }
        .alert(t("Clear All Blocked Words"), isPresented: $showClearAlert) {
            Button(t("Clear All"), role: .destructive) {
                store.removeAll()
                reloadWords()
            }
            Button(t("Cancel"), role: .cancel) {}
        } message: {
            Text(t("This cannot be undone."))
        }
    }
}

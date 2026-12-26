import SwiftUI
import UniformTypeIdentifiers
import SharedKeyboard

struct LearnedWordsView: View {
    @AppStorage("keyboard_language", store: SettingsView.appGroupDefaults) private var keyboardLanguage: String = "english"
    // Only to notice a change, also one by the keyboard. Every change starts from the text in the store.
    @AppStorage(LearnedWordsStore.key, store: SettingsView.appGroupDefaults) private var storedProfiles: String = ""
    @Environment(\.scenePhase) private var scenePhase

    // The keyboard language, until the user chooses another one here
    @State private var chosenLanguageKey: String?
    @State private var words: [LearnedWord] = []
    @State private var query = ""
    @State private var newWord = ""
    @State private var showClearAlert = false
    @State private var showFilePicker = false
    @State private var exportedFile: ExportedFile?
    @State private var message: Message?

    private let store = LearnedWordsStore()

    private static let languageKeys = [
        "english", "spanish", "portuguese", "french", "german", "italian", "norwegian_bokmal", "danish", "swedish", "finnish"
    ]

    private static let aboutTexts = [
        "ERICK learns the words you type and suggests them.", PrivacyTexts.shared.NOT_SENT, PrivacyTexts.shared.IOS_BACKUP
    ]

    private struct ExportedFile: Identifiable {
        let url: URL
        var id: URL { url }
    }

    private struct Message {
        let title: String
        let text: String
    }

    private var languageKey: String {
        chosenLanguageKey ?? keyboardLanguage
    }

    private var language: KeyboardLanguage {
        sharedKeyboardLanguage(for: languageKey)
    }

    private var canAdd: Bool {
        LearnedWords.shared.canAdd(word: newWord)
    }

    private func t(_ english: String) -> String {
        erickText(english, languageKey: keyboardLanguage)
    }

    private func reloadWords() {
        let locale = Locale(identifier: erickLocaleIdentifier(for: languageKey))
        words = LearnedWords.shared.words(bundle: store.load(), language: language)
            .map { (learned: $0, word: $0.word) }
            .sorted { $0.word.compare($1.word, locale: locale) == .orderedAscending }
            .map(\.learned)
    }

    private func addWord() {
        guard canAdd else { return }
        store.save(LearnedWords.shared.addWord(bundle: store.load(), language: language, word: newWord))
        newWord = ""
    }

    private func deleteWord(_ word: String) {
        store.save(LearnedWords.shared.deleteWord(bundle: store.load(), language: language, word: word))
    }

    private func exportWords() {
        do {
            exportedFile = ExportedFile(url: try LearnedWordsFiles.export(
                fileName: LearnedWords.shared.fileName(language: language),
                text: LearnedWords.shared.exportFile(bundle: store.load(), language: language)
            ))
        } catch {
            message = Message(title: t("Export failed"), text: t("ERICK could not make the file."))
        }
    }

    private func importWords(from url: URL) async {
        let file = await Task.detached { LearnedWordsFiles.read(url) }.value
        if let read = file as? LearnedWordsFile.Read {
            store.save(LearnedWords.shared.merge(bundle: store.load(), file: read))
            chosenLanguageKey = Self.languageKeys.first { sharedKeyboardLanguage(for: $0) == read.language }
            message = Message(title: t("Import finished"), text: [
                bilingualSettingsLanguageDisplayName(for: languageKey),
                "\(t("Merged words and word pairs")): \(read.mergedCount)",
                "\(t("Skipped entries")): \(read.skippedCount)"
            ].joined(separator: "\n"))
        } else if let refused = file as? LearnedWordsFile.Refused {
            message = Message(title: t("Import failed"), text: t(refused.problem.message))
        }
    }

    var body: some View {
        List {
            Section(footer: Text(Self.aboutTexts.map(t).joined(separator: " "))) {
                Picker(t("Language"), selection: Binding(get: { languageKey }, set: { chosenLanguageKey = $0 })) {
                    ForEach(Self.languageKeys, id: \.self) { key in
                        Text(bilingualSettingsLanguageDisplayName(for: key)).tag(key)
                    }
                }
                TextField(t("Word to add"), text: $newWord)
                    .textInputAutocapitalization(.never)
                    .autocorrectionDisabled()
                    .onSubmit(addWord)
                Text(t("One word, without spaces or hyphens"))
                    .font(.caption)
                    .foregroundColor(.secondary)
                Button(t("Add"), action: addWord)
                    .disabled(!canAdd)
            }

            Section(footer: Text(t("The exported file holds the words you typed, as plain text, also names and other private words. ERICK never sends it: you choose where it goes."))) {
                Button(t("Export"), action: exportWords)
                    .disabled(words.isEmpty)
                Button(t("Import")) { showFilePicker = true }
            }

            if words.isEmpty {
                Section(footer: Text(t("If you type with ERICK and this list stays empty, open Settings → General → Keyboard → Keyboards → ERICKeyboard and turn on Allow Full Access. Without it, the keyboard cannot share its words with the app."))) {
                    Text(t("No learned words yet."))
                        .foregroundColor(.secondary)
                }
            } else {
                // Above the list, because the list can have thousands of words
                Section(footer: Text(t("ERICK can still suggest a deleted word if it is in the built-in dictionary. Use Blocked Words to stop that."))) {
                    Button(t("Clear All Learned Words"), role: .destructive) { showClearAlert = true }
                }
                wordList
            }
        }
        .searchable(text: $query, placement: .navigationBarDrawer(displayMode: .always), prompt: t("Search words"))
        .textInputAutocapitalization(.never)
        .autocorrectionDisabled()
        .navigationTitle(recoverableEnglishTitle(for: keyboardLanguage, english: "Learned Words"))
        .onAppear {
            LearnedWordsFiles.deleteExports()
            reloadWords()
        }
        .onChange(of: storedProfiles) {
            reloadWords()
        }
        .onChange(of: scenePhase) {
            // The app may get no notice of a change while it sleeps
            reloadWords()
        }
        .onChange(of: languageKey) {
            reloadWords()
        }
        .alert(t("Clear All Learned Words"), isPresented: $showClearAlert) {
            Button(t("Clear All"), role: .destructive) {
                store.save(LearnedWords.shared.clearWords(bundle: store.load(), language: language))
            }
            Button(t("Cancel"), role: .cancel) {}
        } message: {
            Text("\(bilingualSettingsLanguageDisplayName(for: languageKey)): \(t("This cannot be undone."))")
        }
        .alert(
            message?.title ?? "",
            isPresented: Binding(get: { message != nil }, set: { if !$0 { message = nil } }),
            presenting: message
        ) { _ in
            Button(t("Close"), role: .cancel) {}
        } message: { message in
            Text(message.text)
        }
        .fileImporter(isPresented: $showFilePicker, allowedContentTypes: [.json, .text]) { result in
            switch result {
            case .success(let url):
                Task { await importWords(from: url) }
            case .failure:
                message = Message(title: t("Import failed"), text: t(LearnedWordsFileProblem.broken.message))
            }
        }
        .sheet(item: $exportedFile, onDismiss: { LearnedWordsFiles.deleteExports() }) { file in
            ShareSheet(url: file.url)
        }
    }

    private var wordList: some View {
        let shownWords = LearnedWords.shared.search(words: words, query: query)
        return Section {
            if shownWords.isEmpty {
                Text(t("No words match your search."))
                    .foregroundColor(.secondary)
            }
            ForEach(shownWords, id: \.word) { learned in
                HStack {
                    Text(learned.word)
                    Spacer()
                    Text("\(t("Count")): \(learned.count)")
                        .font(.caption)
                        .foregroundColor(.secondary)
                }
                .accessibilityElement(children: .combine)
                .swipeActions(edge: .trailing) {
                    Button(role: .destructive) {
                        deleteWord(learned.word)
                    } label: {
                        Label(t("Delete"), systemImage: "trash")
                    }
                    .accessibilityLabel("\(t("Delete")) \(learned.word)")
                }
            }
        }
    }
}

private struct ShareSheet: UIViewControllerRepresentable {
    let url: URL

    func makeUIViewController(context: Context) -> UIActivityViewController {
        UIActivityViewController(activityItems: [url], applicationActivities: nil)
    }

    func updateUIViewController(_ controller: UIActivityViewController, context: Context) {}
}

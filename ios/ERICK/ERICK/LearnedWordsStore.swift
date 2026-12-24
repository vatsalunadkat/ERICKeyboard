import Foundation
import SharedKeyboard

/// The stored text with the learned words of all languages, shared by the app and the keyboard through the App Group.
/// The keyboard changes it too, so every change starts from the stored text.
final class LearnedWordsStore {
    private let defaults = UserDefaults(suiteName: "group.com.vatoo.erick") ?? .standard
    private let key = "prediction_profile"

    func load() -> String {
        defaults.string(forKey: key) ?? ""
    }

    func save(_ profiles: String) {
        defaults.set(profiles, forKey: key)
    }
}

/// Reads and writes the files of the Learned Words screen.
enum LearnedWordsFiles {
    private static var exportFolder: URL {
        FileManager.default.temporaryDirectory.appendingPathComponent("learned_words", isDirectory: true)
    }

    static func export(fileName: String, text: String) throws -> URL {
        try FileManager.default.createDirectory(at: exportFolder, withIntermediateDirectories: true)
        let url = exportFolder.appendingPathComponent(fileName)
        try Data(text.utf8).write(to: url, options: [.atomic, .completeFileProtection])
        return url
    }

    static func deleteExports() {
        try? FileManager.default.removeItem(at: exportFolder)
    }

    /// Call this away from the main thread.
    nonisolated static func read(_ url: URL) -> LearnedWordsFile {
        let isScoped = url.startAccessingSecurityScopedResource()
        defer {
            if isScoped { url.stopAccessingSecurityScopedResource() }
        }

        let limit = Int(LearnedWords.shared.MAX_FILE_BYTES)
        let size = try? url.resourceValues(forKeys: [.fileSizeKey]).fileSize
        if let size, size > limit { return LearnedWordsFile.Refused(problem: .tooLarge) }
        guard let data = try? Data(contentsOf: url) else { return LearnedWordsFile.Refused(problem: .broken) }
        // Not every location gives the size of a file before
        guard data.count <= limit else { return LearnedWordsFile.Refused(problem: .tooLarge) }
        guard let text = String(data: data, encoding: .utf8) else { return LearnedWordsFile.Refused(problem: .broken) }
        return LearnedWords.shared.readFile(text: text)
    }
}

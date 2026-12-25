import Foundation
import SharedKeyboard

/// Words the user never wants suggested, shared by the app and the keyboard through the App Group.
/// The app and the keyboard can both change the list, so every change starts from the stored one.
final class BlockedWordsStore {
    private let defaults = UserDefaults(suiteName: "group.com.vatoo.erick") ?? .standard
    private let key = "blocked_words"

    func load() -> Set<String> {
        Set(defaults.stringArray(forKey: key) ?? [])
    }

    @discardableResult
    func add(_ word: String) -> Set<String> {
        var words = load()
        if let normalized = WordBlocklist.shared.normalize(word: word) {
            words.insert(normalized)
            defaults.set(words.sorted(), forKey: key)
        }
        return words
    }

    func remove(_ word: String) {
        defaults.set(load().subtracting([word]).sorted(), forKey: key)
    }

    func removeAll() {
        defaults.removeObject(forKey: key)
    }
}

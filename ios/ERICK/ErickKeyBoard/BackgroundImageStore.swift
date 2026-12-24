import SwiftUI
import UIKit
import SharedKeyboard

/// The photo behind the keyboard: its stored copies and its settings, shared by the app and the keyboard through
/// the App Group. Only the app makes the copies, because a keyboard gets little memory.
nonisolated enum BackgroundImageStore {
    /// A new number means that the stored file has changed, and 0 that there is no photo.
    static let versionKey = "background_image_version"
    static let overlayPercentKey = "background_overlay_percent"
    static let overlayStyleKey = "background_overlay_style"
    static let blurKey = "background_blur"

    private static let appGroupId = "group.com.vatoo.erick"

    static var defaults: UserDefaults { UserDefaults(suiteName: appGroupId) ?? .standard }

    static var folder: URL? {
        FileManager.default.containerURL(forSecurityApplicationGroupIdentifier: appGroupId)?
            .appendingPathComponent("KeyboardBackground", isDirectory: true)
    }

    /// The photo as the keyboard shows it.
    static var shownFile: URL? { folder?.appendingPathComponent("shown.jpg") }

    static var version: Int { defaults.integer(forKey: versionKey) }

    /// Also false when the file is gone, as after a restore from a backup, which does not contain the photo.
    static var hasPhoto: Bool {
        guard version != 0, let shownFile else { return false }
        return FileManager.default.fileExists(atPath: shownFile.path)
    }

    static func overlayPercent(stored: Int?) -> Int {
        Int(KeyboardBackground.shared.overlayPercent(stored: stored.map { KotlinInt(int: Int32(clamping: $0)) }))
    }

    static func blur(stored: Int?) -> Int {
        Int(KeyboardBackground.shared.blur(stored: stored.map { KotlinInt(int: Int32(clamping: $0)) }))
    }

    /// Nil when there is no photo or the file is broken.
    static func loadShownPhoto() -> UIImage? {
        guard version != 0, let shownFile else { return nil }
        return UIImage(contentsOfFile: shownFile.path)
    }

    /// The see-through black or white between the photo and the keyboard.
    static func overlayColor(percent: Int?, style: String?, isDarkTheme: Bool) -> Color {
        let isDark = KeyboardBackground.shared.isOverlayDark(style: style, isDarkTheme: isDarkTheme)
        return (isDark ? Color.black : Color.white).opacity(Double(overlayPercent(stored: percent)) / 100)
    }

    static func remove() {
        defaults.removeObject(forKey: versionKey)
        if let folder {
            try? FileManager.default.removeItem(at: folder)
        }
    }
}

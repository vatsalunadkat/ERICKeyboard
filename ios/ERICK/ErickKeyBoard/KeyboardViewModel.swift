import UIKit
import SwiftUI
import Combine
import SharedKeyboard

struct KeyboardPreviewItem: Identifiable, Equatable {
    let id: Int
    let direction: WheelDirection
    let text: String
    let color: Color

    /// The characters of one letter group, in the order of the other dial.
    static func letters(
        for letterDirection: WheelDirection,
        mode: WheelMode,
        layout: LayoutType,
        customLayout: CustomLayout?,
        sixSectionMode: Bool,
        colorPaletteKey: String,
        logic: KeyboardLogic
    ) -> [KeyboardPreviewItem] {
        let palette = sixSectionMode ? ColorPaletteDefinitions.palette6(for: colorPaletteKey) : ColorPaletteDefinitions.palette(for: colorPaletteKey)
        let directions = sixSectionMode ? WheelDirection.orderedDirections6 : WheelDirection.orderedDirections
        return directions.enumerated().compactMap { index, direction in
            let text = logic.getChordResult(
                leftDir: LeftWheelSharedMapping.sharedDirection(for: letterDirection),
                rightDir: LeftWheelSharedMapping.sharedDirection(for: direction),
                mode: LeftWheelSharedMapping.sharedMode(for: mode),
                layout: layout,
                customLayout: customLayout
            )
            guard !text.isEmpty else { return nil }
            return KeyboardPreviewItem(id: index, direction: direction, text: text, color: Color(hex: palette[index].hex))
        }
    }
}

/// Takes the place of the suggestion bar while a word is being blocked.
enum BlockPrompt: Equatable {
    case confirm(word: String)
    case blocked

    func text(languageKey: String) -> String {
        switch self {
        case .confirm(let word):
            return "\(erickText("Block", languageKey: languageKey)) \"\(word)\"?"
        case .blocked:
            return erickText("Blocked", languageKey: languageKey)
        }
    }
}

class KeyboardViewModel: ObservableObject {
    @Published var previewText: String = ""
    @Published var previewItems: [KeyboardPreviewItem] = []
    @Published var highlightedPreviewIndex: Int?
    /// The dial on the left of the screen, which is the action dial in left-handed mode.
    @Published var leftDirection: WheelDirection = .none
    @Published var rightDirection: WheelDirection = .none
    @Published var keyboardMode: WheelMode = .normal
    @Published var layoutType: LayoutType = .logical
    @Published var colorPaletteKey: String = "default"
    @Published var isLeftHanded: Bool = false
    @Published var sixSectionMode: Bool = false
    @Published var keyboardLanguage: KeyboardLanguage = .english
    @Published var isDarkMode: Bool = false
    @Published var isPureBlack: Bool = false
    @Published var backgroundPhoto: UIImage?
    @Published var backgroundOverlay: Color = .clear
    @Published var fontPreference: String = "system"
    @Published var customLayout: CustomLayout? = nil
    @Published var suggestions: [Suggestion] = []
    @Published var suggestionContextLabel: String = ""
    @Published var blockPrompt: BlockPrompt?
    @Published var bothDialsAtHome: Bool = true
    @Published var paletteRefreshToken: Int = 0
    @Published var leftControllerStickNormalized: (x: Float, y: Float) = (0, 0)
    @Published var rightControllerStickNormalized: (x: Float, y: Float) = (0, 0)
    @Published var recentEmojis: [String] = []
    @Published var isGamerModeEnabled: Bool = false
    /// What the phrase wheel shows, or nil while it is closed.
    @Published var gamerWheel: GamerWheelState?
    /// Whether the settings of the keyboard cover it.
    @Published var showSettings: Bool = false
    @Published var labelSize: TextSizePreset = .default_
    @Published var previewSize: TextSizePreset = .default_
    @Published var dialSize: DialSizePreset = .default_
    @Published var highEmphasisPreview: Bool = false

    /// `@Published` draws the keyboard again also for an equal value, and a controller sends its values 60 times a second.
    func update<Value: Equatable>(_ keyPath: ReferenceWritableKeyPath<KeyboardViewModel, Value>, to value: Value) {
        if self[keyPath: keyPath] != value { self[keyPath: keyPath] = value }
    }

    func updateControllerSticks(left: (x: Float, y: Float), right: (x: Float, y: Float)) {
        if leftControllerStickNormalized != left { leftControllerStickNormalized = left }
        if rightControllerStickNormalized != right { rightControllerStickNormalized = right }
    }

    func applyDisplaySizes(from defaults: UserDefaults) {
        labelSize = TextSizePreset.companion.fromKey(key: defaults.string(forKey: "label_size"))
        previewSize = TextSizePreset.companion.fromKey(key: defaults.string(forKey: "preview_size"))
        dialSize = DialSizePreset.companion.fromKey(key: defaults.string(forKey: "dial_size"))
        highEmphasisPreview = defaults.bool(forKey: "high_emphasis_preview")
    }

    var resolvedFont: Font {
        switch fontPreference {
        case "verdana": return .custom("Verdana", size: 14)
        case "georgia": return .custom("Georgia", size: 14)
        case "opendyslexic": return .custom(KeyboardFonts.openDyslexic, size: 14)
        default: return .system(size: 14)
        }
    }

    func resolvedUIFont(size: CGFloat) -> UIFont {
        switch fontPreference {
        case "verdana": return UIFont(name: "Verdana", size: size) ?? .systemFont(ofSize: size)
        case "georgia": return UIFont(name: "Georgia", size: size) ?? .systemFont(ofSize: size)
        case "opendyslexic": return UIFont(name: KeyboardFonts.openDyslexic, size: size) ?? .systemFont(ofSize: size)
        default: return .systemFont(ofSize: size)
        }
    }
}
import UIKit
import SwiftUI
import Combine
import SharedKeyboard

struct KeyboardPreviewItem: Identifiable {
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
    @Published var leftDirection: WheelDirection = .none
    @Published var rightDirection: WheelDirection = .none
    @Published var keyboardMode: WheelMode = .normal
    @Published var isEfficiency: Bool = false
    @Published var colorPaletteKey: String = "default"
    @Published var isLeftHanded: Bool = false
    @Published var sixSectionMode: Bool = false
    @Published var keyboardLanguage: KeyboardLanguage = .english
    @Published var isDarkMode: Bool = false
    @Published var isPureBlack: Bool = false
    @Published var backgroundPhoto: UIImage?
    @Published var backgroundOverlay: Color = .clear
    @Published var fontPreference: String = "system"
    @Published var customNormalSections: [[String]]? = nil
    @Published var customShiftedSections: [[String]]? = nil
    @Published var suggestions: [String] = []
    @Published var suggestionContextLabel: String = ""
    @Published var blockPrompt: BlockPrompt?
    @Published var bothDialsAtHome: Bool = true
    @Published var lockedLeftDirection: WheelDirection = .none
    @Published var paletteRefreshToken: Int = 0
    @Published var leftControllerStickNormalized: (x: Float, y: Float) = (0, 0)
    @Published var rightControllerStickNormalized: (x: Float, y: Float) = (0, 0)
    @Published var recentEmojis: [String] = []
    @Published var labelSize: TextSizePreset = .default_
    @Published var previewSize: TextSizePreset = .default_
    @Published var dialSize: DialSizePreset = .default_
    @Published var highEmphasisPreview: Bool = false

    func applyDisplaySizes(from defaults: UserDefaults) {
        labelSize = TextSizePreset.companion.fromKey(key: defaults.string(forKey: "label_size"))
        previewSize = TextSizePreset.companion.fromKey(key: defaults.string(forKey: "preview_size"))
        dialSize = DialSizePreset.companion.fromKey(key: defaults.string(forKey: "dial_size"))
        highEmphasisPreview = defaults.bool(forKey: "high_emphasis_preview")
    }

    /// Converts a KMP Direction-keyed chord map to an ordered [[String]] array for the SwiftUI JoystickView.
    static func customLayoutToSections(_ chordMap: [Direction: [String]]) -> [[String]] {
        let dirOrder: [Direction] = [.n, .ne, .e, .se, .s, .sw, .w, .nw]
        return dirOrder.map { dir in
            let chars = chordMap[dir] ?? []
            // Pad to 8 entries if shorter
            var result = chars.map { $0 as String }
            while result.count < 8 { result.append("") }
            return result
        }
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
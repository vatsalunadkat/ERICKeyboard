import SwiftUI
import SharedKeyboard

struct TextAndDialSizeView: View {
    @AppStorage("keyboard_language", store: SettingsView.appGroupDefaults) private var keyboardLanguage: String = "english"
    @AppStorage("label_size", store: SettingsView.appGroupDefaults) private var labelSize: String = TextSizePreset.default_.key
    @AppStorage("preview_size", store: SettingsView.appGroupDefaults) private var previewSize: String = TextSizePreset.default_.key
    @AppStorage("dial_size", store: SettingsView.appGroupDefaults) private var dialSize: String = DialSizePreset.default_.key
    @AppStorage("high_emphasis_preview", store: SettingsView.appGroupDefaults) private var highEmphasisPreview: Bool = false
    @Environment(\.verticalSizeClass) private var verticalSizeClass

    private func t(_ english: String) -> String {
        erickText(english, languageKey: keyboardLanguage)
    }

    private let textSizes: [(key: String, label: String)] = [
        (TextSizePreset.default_.key, "Default"),
        (TextSizePreset.large.key, "Large"),
        (TextSizePreset.extraLarge.key, "Extra Large")
    ]
    private let dialSizes: [(key: String, label: String)] = [
        (DialSizePreset.default_.key, "Default"),
        (DialSizePreset.large.key, "Large"),
        (DialSizePreset.maximum.key, "Maximum")
    ]

    var body: some View {
        // The preview stays in place while the settings scroll. A phone on its side has room for it only beside them.
        let stack = verticalSizeClass == .compact
            ? AnyLayout(HStackLayout(alignment: .top, spacing: 0))
            : AnyLayout(VStackLayout(spacing: 0))
        stack {
            KeyboardPreview(
                sizes: [labelSize, previewSize, dialSize, String(highEmphasisPreview)],
                languageKey: keyboardLanguage
            )
            settings
        }
        .navigationTitle(recoverableEnglishTitle(for: keyboardLanguage, english: "Text and Dial Size"))
        .navigationBarTitleDisplayMode(.inline)
    }

    private var settings: some View {
        Form {
            Section {
                Text(t("Touch the dials to try them. Nothing is typed."))
                    .font(.subheadline)
                    .foregroundColor(.secondary)
            }

            sizeSection(
                title: "Label Size",
                description: "Larger letters and action names on the dials. A label grows only as far as its segment allows.",
                options: textSizes,
                selection: $labelSize
            )
            sizeSection(
                title: "Preview and Suggestion Size",
                description: "Larger characters and words in the top bar. The bar keeps its height, so a long word grows less.",
                options: textSizes,
                selection: $previewSize
            )
            sizeSection(
                title: "Dial Size",
                description: "Larger dials to aim at. They use the empty space around them, and the keyboard keeps its height.",
                note: "For the largest targets, turn on 6-Section Dial Mode. Its segments are larger than a dial size can make them.",
                options: dialSizes,
                selection: $dialSize
            )

            Section(footer: Text(t("The preview has a strong border, and the other labels are dimmer while you use a dial. The active character is larger where the bar has room."))) {
                Toggle(t("High Emphasis Preview"), isOn: $highEmphasisPreview)
            }
        }
    }

    private func sizeSection(
        title: String,
        description: String,
        note: String? = nil,
        options: [(key: String, label: String)],
        selection: Binding<String>
    ) -> some View {
        Section(
            header: Text(t(title)),
            footer: Text([description, note].compactMap { $0 }.map(t).joined(separator: "\n"))
        ) {
            Picker(t(title), selection: selection) {
                ForEach(options, id: \.key) { option in
                    Text(t(option.label)).tag(option.key)
                }
            }
            .pickerStyle(.inline)
            .labelsHidden()
        }
    }
}

/// The top bar texts and the dials of the keyboard. It uses the views of the keyboard, but it has no state machine
/// and no text field, so a touch on a dial cannot type anything.
private struct KeyboardPreview: View {
    /// The stored sizes. A change of them draws the preview again.
    let sizes: [String]
    let languageKey: String

    @Environment(\.colorScheme) private var colorScheme
    @StateObject private var viewModel = KeyboardViewModel()
    // The preview keeps the last directions, so that it always shows a group with an active character
    @State private var letterDirection: WheelDirection = .n
    @State private var colorDirection: WheelDirection = .n
    @State private var customLayout: CustomLayout?
    @State private var logic = KeyboardLogic()

    private static let defaults = SettingsView.appGroupDefaults
    /// The height the keyboard has at its default height setting.
    private static let defaultKeyboardHeight: CGFloat = 280
    private static let topBarHeight: CGFloat = 40
    /// The keyboard ignores a touch closer to the center of the dial than this.
    private static let startDistance: Float = 40

    private var keyboardHeight: CGFloat {
        let stored = Self.defaults.object(forKey: "keyboard_height_scale") as? Double
        let scale = stored.map { KeyboardHeightScale.shared.normalize(scale: Float($0)) } ?? KeyboardHeightScale.shared.DEFAULT
        // A taller keyboard would leave no room for the settings below it
        return Self.defaultKeyboardHeight * CGFloat(min(scale, KeyboardHeightScale.shared.DEFAULT))
    }

    private var suggestions: [String] {
        let words = KeyboardLanguageProfiles.shared.profile(language: sharedKeyboardLanguage(for: languageKey)).defaultSuggestions
        return words.isEmpty ? ["I", "The", "Hello"] : words
    }

    var body: some View {
        VStack(spacing: 0) {
            KeyboardPreviewBar(
                items: viewModel.previewItems,
                highlightedIndex: viewModel.highlightedPreviewIndex,
                isDarkMode: viewModel.isDarkMode,
                isPureBlack: viewModel.isPureBlack,
                fontPreference: viewModel.fontPreference,
                previewSize: viewModel.previewSize,
                highEmphasis: viewModel.highEmphasisPreview
            )
            .padding(.leading, 80)
            .padding(.trailing, 40)

            ZStack(alignment: .top) {
                GeometryReader { geometry in
                    KeyboardDialRow(viewModel: viewModel, keyboardSize: geometry.size, onTouch: moveThumb)
                }
                KeyboardSuggestionBar(
                    suggestionContextLabel: "",
                    suggestions: suggestions,
                    isDarkMode: viewModel.isDarkMode,
                    isPureBlack: viewModel.isPureBlack,
                    languageKey: languageKey,
                    previewSize: viewModel.previewSize,
                    onTap: { _ in },
                    onLongPress: { _ in }
                )
                .allowsHitTesting(false)
                // The place the buttons of the top bar leave
                .padding(.leading, 80)
                .padding(.trailing, 40)
            }
            .frame(height: keyboardHeight)
        }
        .background(viewModel.isPureBlack ? AmoledColors.background : viewModel.isDarkMode ? Color(hex: "#1E1E1E") : Color(hex: "#ECEFF1"))
        .accessibilityElement(children: .ignore)
        .accessibilityLabel(erickText("Keyboard preview", languageKey: languageKey))
        .onAppear(perform: applyPreferences)
        .onChange(of: sizes) { applyPreferences() }
        .onChange(of: languageKey) { applyPreferences() }
        .onChange(of: colorScheme) { applyPreferences() }
    }

    private func applyPreferences() {
        let defaults = Self.defaults
        viewModel.applyDisplaySizes(from: defaults)
        viewModel.colorPaletteKey = ColorPaletteDefinitions.activeKey(from: defaults)
        viewModel.fontPreference = defaults.string(forKey: "font_preference") ?? "system"
        viewModel.isLeftHanded = defaults.bool(forKey: "left_handed_mode")
        viewModel.sixSectionMode = defaults.bool(forKey: "six_section_dial")
        logic.dialSectionMode = viewModel.sixSectionMode ? .sixSection : .eightSection
        viewModel.keyboardLanguage = sharedKeyboardLanguage(for: languageKey)
        logic.activeLanguage = viewModel.keyboardLanguage

        let themeMode = defaults.string(forKey: "theme_mode") ?? "system"
        viewModel.isPureBlack = themeMode == "amoled"
        viewModel.isDarkMode = themeMode == "system" ? colorScheme == .dark : themeMode != "light"

        viewModel.isEfficiency = layoutType == .efficiency
        customLayout = layoutType == .custom ? loadCustomLayout() : nil
        viewModel.customNormalSections = customLayout.map { KeyboardViewModel.customLayoutToSections($0.normalChordMap) }
        viewModel.customShiftedSections = customLayout.map { KeyboardViewModel.customLayoutToSections($0.shiftedChordMap) }
        updatePreviewItems()
    }

    private var layoutType: LayoutType {
        switch Self.defaults.string(forKey: "layout_type") {
        case "efficiency": return .efficiency
        case "custom": return .custom
        default: return .logical
        }
    }

    private func loadCustomLayout() -> CustomLayout? {
        let manager = CustomLayoutManager(storage: IOSCustomLayoutStorage())
        manager.loadAll()
        return manager.getById(id: Self.defaults.string(forKey: "custom_layout_id") ?? "")
    }

    private func moveThumb(dx: Float, dy: Float, isLeft: Bool, isDownOrMove: Bool, isUp: Bool) {
        let isMoved = isDownOrMove && hypot(dx, dy) > Self.startDistance
        let direction = isMoved ? wheelDirection(for: logic.getDirectionFromXY(x: dx, y: dy)) : .none
        if isLeft {
            viewModel.leftDirection = direction
        } else {
            viewModel.rightDirection = direction
        }
        guard direction != .none else { return }
        if isLeft == viewModel.isLeftHanded {
            colorDirection = direction
        } else {
            letterDirection = direction
        }
        updatePreviewItems()
    }

    private func wheelDirection(for direction: Direction) -> WheelDirection {
        WheelDirection.allCases.first { LeftWheelSharedMapping.sharedDirection(for: $0) == direction } ?? .none
    }

    private func updatePreviewItems() {
        viewModel.previewItems = KeyboardPreviewItem.letters(
            for: letterDirection,
            mode: .normal,
            layout: layoutType,
            customLayout: customLayout,
            sixSectionMode: viewModel.sixSectionMode,
            colorPaletteKey: viewModel.colorPaletteKey,
            logic: logic
        )
        viewModel.highlightedPreviewIndex = viewModel.previewItems.firstIndex { $0.direction == colorDirection }
    }
}

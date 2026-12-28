//
//  SettingsView.swift
//  ErickKeyBoard
//
//  Created by ERICK on 2026/3/9.
//

import SwiftUI
import SharedKeyboard

struct SettingsView: View {
    static let appGroupDefaults = UserDefaults(suiteName: "group.com.vatoo.erick") ?? .standard

    @AppStorage("layout_type", store: SettingsView.appGroupDefaults) private var layoutType: String = "logical"
    @AppStorage("dark_theme", store: SettingsView.appGroupDefaults) private var darkTheme: Bool = false
    @AppStorage("theme_mode", store: SettingsView.appGroupDefaults) private var themeMode: String = "system"
    @AppStorage("colorblind_mode", store: SettingsView.appGroupDefaults) private var colorblindMode: Bool = false
    @AppStorage("color_palette", store: SettingsView.appGroupDefaults) private var colorPalette: String = "okabe_ito"
    @AppStorage("left_handed_mode", store: SettingsView.appGroupDefaults) private var leftHandedMode: Bool = false
    @AppStorage("custom_layout_id", store: SettingsView.appGroupDefaults) private var customLayoutId: String = ""
    @AppStorage("font_preference", store: SettingsView.appGroupDefaults) private var fontPreference: String = "system"
    @AppStorage("keyboard_height_scale", store: SettingsView.appGroupDefaults) private var keyboardHeightScale: Double = Double(KeyboardHeightScale.shared.DEFAULT)
    @AppStorage("custom_palette_colors", store: SettingsView.appGroupDefaults) private var customPaletteColors: String = ColorPaletteDefinitions.defaultCustomColors
    @AppStorage("haptic_feedback", store: SettingsView.appGroupDefaults) private var hapticFeedback: Bool = false
    @AppStorage("typing_sounds", store: SettingsView.appGroupDefaults) private var typingSounds: Bool = false
    @AppStorage("auto_capitalization", store: SettingsView.appGroupDefaults) private var autoCapitalization: Bool = true
    @AppStorage("double_space_period", store: SettingsView.appGroupDefaults) private var doubleSpacePeriod: Bool = true
    @AppStorage("gamer_mode", store: SettingsView.appGroupDefaults) private var gamerMode: Bool = false
    @AppStorage("send_at_once", store: SettingsView.appGroupDefaults) private var sendAtOnce: Bool = false
    @AppStorage("input_mode", store: SettingsView.appGroupDefaults) private var inputMode: String = "instant"
    @AppStorage("prediction_domain", store: SettingsView.appGroupDefaults) private var predictionDomain: String = "general"
    @AppStorage("keyboard_language", store: SettingsView.appGroupDefaults) private var keyboardLanguage: String = "english"
    @AppStorage("six_section_dial", store: SettingsView.appGroupDefaults) private var sixSectionDial: Bool = false
    @AppStorage("label_size", store: SettingsView.appGroupDefaults) private var labelSize: String = TextSizePreset.default_.key
    @AppStorage("preview_size", store: SettingsView.appGroupDefaults) private var previewSize: String = TextSizePreset.default_.key
    @AppStorage("dial_size", store: SettingsView.appGroupDefaults) private var dialSize: String = DialSizePreset.default_.key
    @AppStorage("high_emphasis_preview", store: SettingsView.appGroupDefaults) private var highEmphasisPreview: Bool = false
    
    // Action closure when the user wants to dismiss settings from Keyboard Extension
    var onClose: (() -> Void)? = nil
    var onSettingsChanged: (() -> Void)? = nil

    @State private var showBlockedWords = false
    @State private var showSetupWizard = false
    @Environment(\.colorScheme) private var colorScheme

    var body: some View {
        VStack(spacing: 0) {
            // Header
            HStack {
                Button(action: {
                    onClose?()
                }) {
                    Image(systemName: "arrow.left")
                        .font(.title3)
                        .padding()
                }
                .accessibilityLabel(erickText("Return to keyboard", languageKey: keyboardLanguage))
                Text(recoverableEnglishTitle(for: keyboardLanguage, english: "Keyboard Settings"))
                    .font(.headline)
                Spacer()
            }
            .background(Color(UIColor.systemGray6))

            if showBlockedWords {
                BlockedWordsView(
                    onBack: { showBlockedWords = false },
                    onWordsChanged: { onSettingsChanged?() }
                )
            } else {
                mainSettingsForm
            }
        }
        .sheet(isPresented: $showSetupWizard) {
            SetupWizardView()
                .preferredColorScheme(colorScheme)
        }
        .onChange(of: followedSettings) { _ in
            onSettingsChanged?()
        }
    }

    private struct FollowedSettings: Equatable {
        let texts: [String]
        let switches: [Bool]
        let keyboardHeightScale: Double
    }

    /// The settings that the keyboard follows at once. One `onChange` for each of them is too much for the compiler of
    /// Xcode 26.
    private var followedSettings: FollowedSettings {
        FollowedSettings(
            texts: [
                layoutType, customLayoutId, colorPalette, customPaletteColors, themeMode, fontPreference,
                inputMode, predictionDomain, keyboardLanguage, labelSize, previewSize, dialSize
            ],
            switches: [
                colorblindMode, leftHandedMode, hapticFeedback, typingSounds, autoCapitalization, doubleSpacePeriod,
                sixSectionDial, highEmphasisPreview, gamerMode, sendAtOnce
            ],
            keyboardHeightScale: keyboardHeightScale
        )
    }

    private func t(_ english: String) -> String {
        erickText(english, languageKey: keyboardLanguage)
    }

    private var keyboardHeightPercentage: Int32 {
        KeyboardHeightScale.shared.percentage(scale: Float(keyboardHeightScale))
    }

    // The slider works in whole percentages, because steps of 0.05 do not add up to exactly 1.5
    private var keyboardHeightSlider: some View {
        Slider(
            value: Binding(
                get: { Double(keyboardHeightPercentage) },
                set: { keyboardHeightScale = $0 / 100 }
            ),
            in: Double(KeyboardHeightScale.shared.MIN * 100)...Double(KeyboardHeightScale.shared.MAX * 100),
            step: Double((KeyboardHeightScale.shared.STEP * 100).rounded())
        ) {
            Text(t("Keyboard Height"))
        } minimumValueLabel: {
            Text(t("Compact")).font(.caption)
        } maximumValueLabel: {
            Text(t("Large")).font(.caption)
        }
        .accessibilityValue("\(keyboardHeightPercentage)%")
    }

    @State private var expandedSection: String? = nil

    private var mainSettingsForm: some View {
        ScrollView {
            VStack(spacing: 8) {
                VStack(alignment: .leading, spacing: 8) {
                    Text(t("Start with the essentials"))
                        .font(.headline)
                        .frame(maxWidth: .infinity, alignment: .leading)
                    Text(t("Most people only need Language, Dial Mode, Input Mode, Prediction, and Accessibility. The rest is optional customization."))
                        .font(.caption)
                        .foregroundColor(.secondary)
                        .frame(maxWidth: .infinity, alignment: .leading)
                }
                .padding(12)
                .background(Color(UIColor.secondarySystemGroupedBackground))
                .cornerRadius(10)

                Button(action: { showSetupWizard = true }) {
                    Text(t("Setup Wizard"))
                        .font(.headline)
                        .frame(maxWidth: .infinity)
                        .padding(.vertical, 12)
                }
                .buttonStyle(.bordered)

                CollapsibleSettingsSection(
                    title: recoverableEnglishTitle(for: keyboardLanguage, english: "Language"),
                    isExpanded: expandedSection == "language",
                    onToggle: { expandedSection = expandedSection == "language" ? nil : "language" }
                ) {
                    VStack(alignment: .leading, spacing: 4) {
                        Text(t("Languages are currently logical-first. English keeps the dedicated efficiency layout, while the other supported languages use language-aware logical maps and symbol overlays."))
                            .font(.caption)
                            .foregroundColor(.secondary)
                            .padding(.horizontal, 12)
                            .padding(.bottom, 4)

                        if sixSectionDial || layoutType != "custom" {
                            Text(t("With 8 sections, the special letters are on the letter dials. With 6 sections, they are in Symbols: swipe up and left with the right dial."))
                                .font(.caption)
                                .foregroundColor(.secondary)
                                .padding(.horizontal, 12)
                                .padding(.bottom, 4)
                        }

                        settingsRadioRow(label: bilingualExtensionLanguageDisplayName(for: "english"), selected: keyboardLanguage == "english") { keyboardLanguage = "english" }
                        settingsRadioRow(label: bilingualExtensionLanguageDisplayName(for: "spanish"), selected: keyboardLanguage == "spanish") { keyboardLanguage = "spanish" }
                        settingsRadioRow(label: bilingualExtensionLanguageDisplayName(for: "portuguese"), selected: keyboardLanguage == "portuguese") { keyboardLanguage = "portuguese" }
                        settingsRadioRow(label: bilingualExtensionLanguageDisplayName(for: "french"), selected: keyboardLanguage == "french") { keyboardLanguage = "french" }
                        settingsRadioRow(label: bilingualExtensionLanguageDisplayName(for: "german"), selected: keyboardLanguage == "german") { keyboardLanguage = "german" }
                        settingsRadioRow(label: bilingualExtensionLanguageDisplayName(for: "italian"), selected: keyboardLanguage == "italian") { keyboardLanguage = "italian" }
                        settingsRadioRow(label: bilingualExtensionLanguageDisplayName(for: "norwegian_bokmal"), selected: keyboardLanguage == "norwegian_bokmal") { keyboardLanguage = "norwegian_bokmal" }
                        settingsRadioRow(label: bilingualExtensionLanguageDisplayName(for: "danish"), selected: keyboardLanguage == "danish") { keyboardLanguage = "danish" }
                        settingsRadioRow(label: bilingualExtensionLanguageDisplayName(for: "swedish"), selected: keyboardLanguage == "swedish") { keyboardLanguage = "swedish" }
                        settingsRadioRow(label: bilingualExtensionLanguageDisplayName(for: "finnish"), selected: keyboardLanguage == "finnish") { keyboardLanguage = "finnish" }
                    }
                }

                CollapsibleSettingsSection(
                    title: t("Dial Mode"),
                    isExpanded: expandedSection == "dial_mode",
                    onToggle: { expandedSection = expandedSection == "dial_mode" ? nil : "dial_mode" }
                ) {
                    VStack(alignment: .leading, spacing: 4) {
                        Toggle(t("6-Section Dial Mode"), isOn: $sixSectionDial)
                            .padding(.horizontal, 12).padding(.vertical, 4)
                        Text(t("Use 6 larger segments instead of 8. Larger targets improve accuracy but change the chord layout. For Symbols, swipe up-left with the right dial."))
                            .font(.caption)
                            .foregroundColor(.secondary)
                            .padding(.horizontal, 12)
                    }
                }

                CollapsibleSettingsSection(
                    title: t("Keyboard Layout"),
                    isExpanded: expandedSection == "layout",
                    onToggle: { expandedSection = expandedSection == "layout" ? nil : "layout" }
                ) {
                    VStack(spacing: 0) {
                        if keyboardLanguage != "english" {
                            Text(t("Non-English languages currently fall back to the language-aware logical layout even if Efficiency stays selected."))
                                .font(.caption)
                                .foregroundColor(.secondary)
                                .padding(.horizontal, 12)
                                .padding(.bottom, 4)
                        }

                        settingsRadioRow(label: t("Logical (A-Z)"), selected: layoutType == "logical") {
                            layoutType = "logical"
                        }
                        settingsRadioRow(label: t("Efficiency"), selected: layoutType == "efficiency") {
                            layoutType = "efficiency"
                        }

                        // Custom layouts
                        let storage = IOSCustomLayoutStorage()
                        let manager = CustomLayoutManager(storage: storage)
                        let _ = manager.loadAll()
                        let customs = manager.getAll()
                        let dialSectionMode: DialSectionMode = sixSectionDial ? .sixSection : .eightSection
                        ForEach(Array(customs.enumerated()), id: \.element.id) { _, cl in
                            let worksWithDials = cl.worksWith(mode: dialSectionMode)
                            settingsRadioRow(
                                label: cl.name,
                                selected: layoutType == "custom" && customLayoutId == cl.id,
                                disabledReason: worksWithDials ? nil : t("Custom layouts need 8 sections")
                            ) {
                                customLayoutId = cl.id
                                layoutType = "custom"
                            }
                        }

                        Divider().padding(.vertical, 4)

                        // A keyboard cannot type into its own text fields, so the layout editor is in the app only
                        Text(t("Create and edit layouts in the ERICK app."))
                            .font(.caption)
                            .foregroundColor(.secondary)
                            .frame(maxWidth: .infinity, alignment: .leading)
                            .padding(.horizontal, 12).padding(.vertical, 8)
                    }
                }

                // Appearance Section
                CollapsibleSettingsSection(
                    title: t("Appearance"),
                    isExpanded: expandedSection == "appearance",
                    onToggle: { expandedSection = expandedSection == "appearance" ? nil : "appearance" }
                ) {
                    VStack(spacing: 0) {
                        // Theme toggle
                        Text(t("Theme")).font(.subheadline).fontWeight(.medium)
                            .frame(maxWidth: .infinity, alignment: .leading)
                            .padding(.horizontal, 12).padding(.bottom, 4)

                        // Radio rows: four labels do not fit a segmented control on a small phone
                        settingsRadioRow(label: t("System Default"), selected: themeMode == "system") { themeMode = "system" }
                        settingsRadioRow(label: t("Light"), selected: themeMode == "light") { themeMode = "light" }
                        settingsRadioRow(label: t("Dark"), selected: themeMode == "dark") { themeMode = "dark" }
                        settingsRadioRow(label: t("AMOLED Black"), selected: themeMode == "amoled") { themeMode = "amoled" }

                        Divider().padding(.vertical, 4)

                        BackgroundImageSection(languageKey: keyboardLanguage, onChanged: { onSettingsChanged?() })

                        Divider().padding(.vertical, 4)

                        // Keyboard height slider
                        Text("\(t("Keyboard Height")): \(keyboardHeightPercentage)%")
                            .frame(maxWidth: .infinity, alignment: .leading)
                            .padding(.horizontal, 12)
                        keyboardHeightSlider
                            .padding(.horizontal, 12).padding(.vertical, 4)

                        Divider().padding(.vertical, 4)

                        // Custom Font toggle
                        Toggle(t("Custom Font"), isOn: Binding(
                            get: { fontPreference != "system" },
                            set: { newValue in
                                fontPreference = newValue ? "verdana" : "system"
                            }
                        ))
                            .padding(.horizontal, 12).padding(.vertical, 4)

                        if fontPreference != "system" {
                            settingsRadioRow(label: "Verdana", selected: fontPreference == "verdana") { fontPreference = "verdana" }
                            settingsRadioRow(label: "Georgia", selected: fontPreference == "georgia") { fontPreference = "georgia" }
                            settingsRadioRow(label: "OpenDyslexic", selected: fontPreference == "opendyslexic") { fontPreference = "opendyslexic" }
                        }

                        Divider().padding(.vertical, 4)

                        // Custom Colors toggle
                        Toggle(t("Custom Colors"), isOn: Binding(
                            get: { colorPalette == "pastel" || colorPalette == "custom" },
                            set: { newValue in
                                if newValue {
                                    colorPalette = "pastel"
                                    if colorblindMode { colorblindMode = false }
                                } else {
                                    colorPalette = "okabe_ito"
                                }
                            }
                        ))
                            .padding(.horizontal, 12).padding(.vertical, 4)

                        if colorPalette == "pastel" || colorPalette == "custom" {
                            ColorPaletteOption(
                                title: t("Pastel"),
                                subtitle: t("Softer colors that are easier on the eyes"),
                                palette: ColorPaletteDefinitions.pastel,
                                selected: colorPalette == "pastel",
                                onSelect: { colorPalette = "pastel" }
                            )

                            CustomPaletteOption(
                                customColors: customPaletteColors,
                                selected: colorPalette == "custom",
                                onSelect: { colorPalette = "custom" }
                            )
                            .padding(.horizontal, 12).padding(.vertical, 4)
                            Text(t("Change the colors in the settings of the ERICK app."))
                                .font(.caption)
                                .foregroundColor(.secondary)
                                .padding(.horizontal, 12)
                                .padding(.bottom, 4)
                                .frame(maxWidth: .infinity, alignment: .leading)
                        }
                    }
                }

                // Accessibility Section
                CollapsibleSettingsSection(
                    title: t("Accessibility"),
                    isExpanded: expandedSection == "accessibility",
                    onToggle: { expandedSection = expandedSection == "accessibility" ? nil : "accessibility" }
                ) {
                    VStack(spacing: 4) {
                        Toggle(t("Enable Colorblind Mode"), isOn: Binding(
                            get: { colorblindMode },
                            set: { newValue in
                                colorblindMode = newValue
                                if newValue && (colorPalette == "pastel" || colorPalette == "custom") {
                                    colorPalette = "okabe_ito"
                                }
                            }
                        ))
                            .padding(.horizontal, 12).padding(.vertical, 4)

                        if colorblindMode {
                            ColorPaletteOption(
                                title: t("Okabe-Ito (Universal)"),
                                subtitle: t("Recommended for all types"),
                                palette: ColorPaletteDefinitions.okabeIto,
                                selected: colorPalette == "okabe_ito",
                                onSelect: { colorPalette = "okabe_ito" }
                            )
                            ColorPaletteOption(
                                title: t("Deuteranopia (Green-blind)"),
                                subtitle: t("Optimized for green-blind users"),
                                palette: ColorPaletteDefinitions.deuteranopia,
                                selected: colorPalette == "deuteranopia",
                                onSelect: { colorPalette = "deuteranopia" }
                            )
                            ColorPaletteOption(
                                title: t("Protanopia (Red-blind)"),
                                subtitle: t("Optimized for red-blind users"),
                                palette: ColorPaletteDefinitions.protanopia,
                                selected: colorPalette == "protanopia",
                                onSelect: { colorPalette = "protanopia" }
                            )
                            ColorPaletteOption(
                                title: t("Tritanopia (Blue-blind)"),
                                subtitle: t("Optimized for blue-blind users"),
                                palette: ColorPaletteDefinitions.tritanopia,
                                selected: colorPalette == "tritanopia",
                                onSelect: { colorPalette = "tritanopia" }
                            )
                        }

                        Toggle(t("Left-Handed Mode"), isOn: $leftHandedMode)
                            .padding(.horizontal, 12).padding(.vertical, 4)

                        textAndDialSizeSettings
                    }
                }

                // Feedback Section
                CollapsibleSettingsSection(
                    title: t("Feedback"),
                    isExpanded: expandedSection == "feedback",
                    onToggle: { expandedSection = expandedSection == "feedback" ? nil : "feedback" }
                ) {
                    VStack(spacing: 4) {
                        Toggle(t("Haptic Feedback"), isOn: $hapticFeedback)
                            .padding(.horizontal, 12).padding(.vertical, 4)
                        if hapticFeedback {
                            Text(t("Set the vibration strength for each type of action."))
                                .font(.caption)
                                .foregroundColor(.secondary)
                                .padding(.horizontal, 12)
                                .frame(maxWidth: .infinity, alignment: .leading)
                            HapticSettingsView(languageKey: keyboardLanguage)
                        }

                        Toggle(t("Typing Sounds"), isOn: $typingSounds)
                            .padding(.horizontal, 12).padding(.vertical, 4)
                    }
                }

                // Input Mode Section
                CollapsibleSettingsSection(
                    title: t("Input Mode"),
                    isExpanded: expandedSection == "input_mode",
                    onToggle: { expandedSection = expandedSection == "input_mode" ? nil : "input_mode" }
                ) {
                    VStack(alignment: .leading, spacing: 4) {
                        Text(t("Choose how chords are triggered when using the dials."))
                            .font(.caption)
                            .foregroundColor(.secondary)
                            .padding(.horizontal, 12).padding(.bottom, 4)

                        Toggle(t("Auto-Capitalize"), isOn: $autoCapitalization)
                            .padding(.horizontal, 12).padding(.vertical, 4)
                        Text(t("Automatically shift after sentence punctuation, Enter, and at the start of empty fields."))
                            .font(.caption)
                            .foregroundColor(.secondary)
                            .padding(.horizontal, 12)
                            .padding(.bottom, 4)

                        Toggle(t("Double-Space for Period"), isOn: $doubleSpacePeriod)
                            .padding(.horizontal, 12).padding(.vertical, 4)
                        Text(t("Swipe Space twice quickly to type a period and a space."))
                            .font(.caption)
                            .foregroundColor(.secondary)
                            .padding(.horizontal, 12)
                            .padding(.bottom, 4)

                        InputModeRadioOption(
                            title: t("Quick Type"),
                            description: t("ERICK types the letter when you let go of the right dial. When you let go of the left dial first, ERICK types no letter."),
                            selected: inputMode == "instant",
                            action: { inputMode = "instant" }
                        )
                        InputModeRadioOption(
                            title: t("Steady Type"),
                            description: t("ERICK types one letter when you let go of one of the two dials. Before the next letter, both dials must be in the center."),
                            selected: inputMode == "confirm",
                            action: { inputMode = "confirm" }
                        )
                        InputModeRadioOption(
                            title: t("One-Handed"),
                            description: t("Type with one hand. Lock a direction on the left dial, then swipe the right dial to type."),
                            selected: inputMode == "assisted",
                            action: { inputMode = "assisted" }
                        )

                        Divider().padding(.vertical, 4)

                        Toggle(t("Gamer Mode"), isOn: $gamerMode)
                            .padding(.horizontal, 12).padding(.vertical, 4)
                        Text(t("Adds a button to the top bar. It opens a wheel of ready-made phrases in the place of the dials, and two flicks type a phrase. One finger or one stick is enough."))
                            .font(.caption)
                            .foregroundColor(.secondary)
                            .padding(.horizontal, 12)
                            .padding(.bottom, 4)

                        if gamerMode {
                            Text(t("With a controller, Select opens and closes the wheel. In the wheel, B goes back and A presses Enter."))
                                .font(.caption)
                                .foregroundColor(.secondary)
                                .padding(.horizontal, 12)
                                .padding(.bottom, 4)

                            Toggle(t("Send at Once"), isOn: $sendAtOnce)
                                .padding(.horizontal, 12).padding(.vertical, 4)
                            Text(t("Presses Enter after each phrase. Some apps then start a new line and do not send the message."))
                                .font(.caption)
                                .foregroundColor(.secondary)
                                .padding(.horizontal, 12)
                                .padding(.bottom, 4)
                            Text(t("Change the phrases in the settings of the ERICK app."))
                                .font(.caption)
                                .foregroundColor(.secondary)
                                .padding(.horizontal, 12)
                                .padding(.bottom, 4)
                        }
                    }
                }

                CollapsibleSettingsSection(
                    title: t("Prediction"),
                    isExpanded: expandedSection == "prediction",
                    onToggle: { expandedSection = expandedSection == "prediction" ? nil : "prediction" }
                ) {
                    VStack(alignment: .leading, spacing: 4) {
                        Text(t("Predictions stay on-device. Choose a domain pack if you want ERICK to favor a particular vocabulary family."))
                            .font(.caption)
                            .foregroundColor(.secondary)
                            .padding(.horizontal, 12)
                            .padding(.bottom, 4)

                        PredictionDomainRadioOption(
                            title: t("General"),
                            description: t("Balanced everyday suggestions."),
                            selected: predictionDomain == "general",
                            action: { predictionDomain = "general" }
                        )
                        PredictionDomainRadioOption(
                            title: t("Conversation"),
                            description: t("Favor quick texting and casual chat vocabulary."),
                            selected: predictionDomain == "conversation",
                            action: { predictionDomain = "conversation" }
                        )
                        PredictionDomainRadioOption(
                            title: t("Productivity"),
                            description: t("Favor work, planning, and follow-up vocabulary."),
                            selected: predictionDomain == "productivity",
                            action: { predictionDomain = "productivity" }
                        )
                        PredictionDomainRadioOption(
                            title: t("Accessibility"),
                            description: t("Favor supportive and assistive-communication vocabulary."),
                            selected: predictionDomain == "accessibility",
                            action: { predictionDomain = "accessibility" }
                        )
                        PredictionDomainRadioOption(
                            title: t("Gaming"),
                            description: t("Favor game, party, match, and controller-related terms."),
                            selected: predictionDomain == "gaming",
                            action: { predictionDomain = "gaming" }
                        )

                        Divider().padding(.vertical, 4)

                        Button(action: { showBlockedWords = true }) {
                            Text(t("Blocked Words"))
                                .frame(maxWidth: .infinity, alignment: .leading)
                                .padding(.horizontal, 12).padding(.vertical, 8)
                        }
                    }
                }

                // Privacy & Security Section
                CollapsibleSettingsSection(
                    title: t("Privacy & Security"),
                    isExpanded: expandedSection == "privacy",
                    onToggle: { expandedSection = expandedSection == "privacy" ? nil : "privacy" }
                ) {
                    VStack(alignment: .leading, spacing: 6) {
                        ForEach(PrivacyTexts.shared.ios, id: \.self) { text in
                            Text(t(text))
                                .font(.caption2).foregroundColor(.secondary)
                        }
                        Link(destination: URL(string: "https://github.com/vatsalunadkat/ERICKeyboard")!) {
                            HStack {
                                Text("\u{1F4BB} \(t("View on GitHub"))")
                                    .font(.caption)
                                    .fontWeight(.medium)
                            }
                            .frame(maxWidth: .infinity)
                            .padding(.vertical, 6)
                            .overlay(
                                RoundedRectangle(cornerRadius: 8)
                                    .stroke(Color.accentColor, lineWidth: 1)
                            )
                        }
                        .padding(.top, 4)
                    }
                    .padding(.horizontal, 12).padding(.vertical, 4)
                }
            }
            .padding(.horizontal, 8).padding(.vertical, 4)
        }
    }

    private var textAndDialSizeSettings: some View {
        let textSizes = [
            (TextSizePreset.default_.key, "Default"),
            (TextSizePreset.large.key, "Large"),
            (TextSizePreset.extraLarge.key, "Extra Large")
        ]
        let dialSizes = [
            (DialSizePreset.default_.key, "Default"),
            (DialSizePreset.large.key, "Large"),
            (DialSizePreset.maximum.key, "Maximum")
        ]
        return VStack(alignment: .leading, spacing: 4) {
            sizeSetting("Label Size", options: textSizes, selection: $labelSize)
            sizeSetting("Preview and Suggestion Size", options: textSizes, selection: $previewSize)
            sizeSetting("Dial Size", options: dialSizes, selection: $dialSize)
            Toggle(erickText("High Emphasis Preview", languageKey: keyboardLanguage), isOn: $highEmphasisPreview)
                .padding(.horizontal, 12).padding(.vertical, 4)
        }
    }

    private func sizeSetting(_ title: String, options: [(key: String, label: String)], selection: Binding<String>) -> some View {
        VStack(alignment: .leading, spacing: 0) {
            Text(erickText(title, languageKey: keyboardLanguage))
                .padding(.horizontal, 12).padding(.top, 8)
            ForEach(options, id: \.key) { option in
                settingsRadioRow(
                    label: erickText(option.label, languageKey: keyboardLanguage),
                    selected: selection.wrappedValue == option.key,
                    action: { selection.wrappedValue = option.key }
                )
            }
        }
    }

    @ViewBuilder
    private func settingsRadioRow(
        label: String,
        selected: Bool,
        disabledReason: String? = nil,
        action: @escaping () -> Void
    ) -> some View {
        Button(action: action) {
            HStack(spacing: 8) {
                Image(systemName: selected ? "largecircle.fill.circle" : "circle")
                    .foregroundColor(selected ? .accentColor : .secondary)
                    .accessibilityHidden(true)
                    .font(.body)
                    .opacity(disabledReason == nil ? 1 : 0.5)
                VStack(alignment: .leading, spacing: 2) {
                    Text(label).foregroundColor(.primary).font(.body)
                        .opacity(disabledReason == nil ? 1 : 0.5)
                    if let disabledReason {
                        Text(disabledReason)
                            .font(.caption)
                            .foregroundColor(.secondary)
                            .multilineTextAlignment(.leading)
                    }
                }
                Spacer()
            }
            .padding(.horizontal, 12).padding(.vertical, 6)
        }
        .disabled(disabledReason != nil)
        .accessibilityAddTraits(selected ? .isSelected : [])
    }

    @ViewBuilder
    private func fontOption(key: String, label: String, font: Font) -> some View {
        Button(action: { fontPreference = key }) {
            HStack {
                Image(systemName: fontPreference == key ? "largecircle.fill.circle" : "circle")
                    .foregroundColor(fontPreference == key ? .accentColor : .secondary)
                    .accessibilityHidden(true)
                Text(label).foregroundColor(.primary)
            }
        }
        .accessibilityAddTraits(fontPreference == key ? .isSelected : [])
    }
}

// MARK: - Collapsible Settings Section

private struct CollapsibleSettingsSection<Content: View>: View {
    @AppStorage("keyboard_language", store: SettingsView.appGroupDefaults) private var keyboardLanguage: String = "english"
    let title: String
    let isExpanded: Bool
    let onToggle: () -> Void
    @ViewBuilder let content: () -> Content

    var body: some View {
        VStack(spacing: 0) {
            Button(action: onToggle) {
                HStack {
                    Text(title)
                        .font(.headline)
                        .foregroundColor(.accentColor)
                    Spacer()
                    Image(systemName: "chevron.down")
                        .rotationEffect(.degrees(isExpanded ? 180 : 0))
                        .foregroundColor(.accentColor)
                        .accessibilityLabel(erickText(isExpanded ? "Collapse" : "Expand", languageKey: keyboardLanguage))
                        .animation(.easeInOut(duration: 0.2), value: isExpanded)
                }
                .padding(.horizontal, 12)
                .padding(.vertical, 10)
            }

            if isExpanded {
                content()
            }
        }
        .background(Color(UIColor.secondarySystemGroupedBackground))
        .cornerRadius(10)
    }
}

private struct InputModeRadioOption: View {
    let title: String
    let description: String
    let selected: Bool
    let action: () -> Void

    var body: some View {
        Button(action: action) {
            HStack(alignment: .top, spacing: 8) {
                Image(systemName: selected ? "largecircle.fill.circle" : "circle")
                    .foregroundColor(selected ? .accentColor : .secondary)
                    .accessibilityHidden(true)
                    .padding(.top, 2)
                VStack(alignment: .leading, spacing: 2) {
                    Text(title)
                        .font(.body)
                        .foregroundColor(.primary)
                    Text(description)
                        .font(.caption)
                        .foregroundColor(.secondary)
                }
                Spacer()
            }
            .padding(.horizontal, 12).padding(.vertical, 6)
        }
        .accessibilityAddTraits(selected ? .isSelected : [])
        .buttonStyle(.plain)
    }
}

private struct PredictionDomainRadioOption: View {
    let title: String
    let description: String
    let selected: Bool
    let action: () -> Void

    var body: some View {
        Button(action: action) {
            HStack(alignment: .top, spacing: 8) {
                Image(systemName: selected ? "largecircle.fill.circle" : "circle")
                    .foregroundColor(selected ? .accentColor : .secondary)
                    .accessibilityHidden(true)
                    .padding(.top, 2)
                VStack(alignment: .leading, spacing: 2) {
                    Text(title)
                        .font(.body)
                        .foregroundColor(.primary)
                    Text(description)
                        .font(.caption)
                        .foregroundColor(.secondary)
                }
                Spacer()
            }
            .padding(.horizontal, 12).padding(.vertical, 6)
        }
        .accessibilityAddTraits(selected ? .isSelected : [])
        .buttonStyle(.plain)
    }
}

struct SettingsView_Previews: PreviewProvider {
    static var previews: some View {
        SettingsView()
    }
}

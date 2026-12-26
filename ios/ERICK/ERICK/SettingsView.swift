import SwiftUI
import SharedKeyboard

struct SettingsView: View {
    static let appGroupDefaults = UserDefaults(suiteName: "group.com.vatoo.erick") ?? .standard

    @Environment(\.dismiss) private var dismiss
    @Environment(\.colorScheme) private var colorScheme
    @StateObject private var backgroundImage = BackgroundImageModel()

    @AppStorage("layout_type", store: SettingsView.appGroupDefaults) private var layoutType: String = "logical"
    @AppStorage("dark_theme", store: SettingsView.appGroupDefaults) private var darkTheme: Bool = false
    @AppStorage("theme_mode", store: SettingsView.appGroupDefaults) private var themeMode: String = "system"
    @AppStorage("colorblind_mode", store: SettingsView.appGroupDefaults) private var colorblindMode: Bool = false
    @AppStorage("color_palette", store: SettingsView.appGroupDefaults) private var colorPalette: String = "okabe_ito"
    @AppStorage("left_handed_mode", store: SettingsView.appGroupDefaults) private var leftHandedMode: Bool = false
    @AppStorage("custom_layout_id", store: SettingsView.appGroupDefaults) private var customLayoutId: String = ""
    @AppStorage("six_section_dial", store: SettingsView.appGroupDefaults) private var sixSectionDial: Bool = false
    @AppStorage("font_preference", store: SettingsView.appGroupDefaults) private var fontPreference: String = "system"
    @AppStorage("keyboard_height_scale", store: SettingsView.appGroupDefaults) private var keyboardHeightScale: Double = Double(KeyboardHeightScale.shared.DEFAULT)
    @AppStorage("keyboard_language", store: SettingsView.appGroupDefaults) private var keyboardLanguage: String = "english"
    @AppStorage("input_mode", store: SettingsView.appGroupDefaults) private var inputMode: String = "instant"
    @AppStorage("auto_capitalization", store: SettingsView.appGroupDefaults) private var autoCapitalization: Bool = true
    @AppStorage("double_space_period", store: SettingsView.appGroupDefaults) private var doubleSpacePeriod: Bool = true
    @AppStorage("prediction_domain", store: SettingsView.appGroupDefaults) private var predictionDomain: String = "general"
    @AppStorage("gamer_mode", store: SettingsView.appGroupDefaults) private var gamerMode: Bool = false
    @AppStorage("send_at_once", store: SettingsView.appGroupDefaults) private var sendAtOnce: Bool = false

    @State private var customLayouts: [CustomLayout] = []
    @State private var infoSheet: SettingsInfoSheet?
    @State private var showSetupWizard = false

    var body: some View {
        Form {
            Section(header: Text(erickText("Start Here", languageKey: keyboardLanguage))) {
                SettingsBulletRow(text: erickText("Most people only need Dial Mode, Input Mode, and Accessibility.", languageKey: keyboardLanguage))
                Button(erickText("Setup Wizard", languageKey: keyboardLanguage)) { showSetupWizard = true }
            }

            Section(
                header: Text(recoverableEnglishTitle(for: keyboardLanguage, english: "Language")),
                footer: Text(erickText("English keeps the dedicated efficiency layout. The other supported languages currently use language-aware logical maps and symbol overlays.", languageKey: keyboardLanguage) + (layoutType == "custom" && !sixSectionDial ? "" : "\n" + erickText("With 8 sections, the special letters are on the letter dials. With 6 sections, they are in Symbols: swipe up and left with the right dial.", languageKey: keyboardLanguage)))
            ) {
                Picker(erickText("Language", languageKey: keyboardLanguage), selection: $keyboardLanguage) {
                    Text(bilingualSettingsLanguageDisplayName(for: "english")).tag("english")
                    Text(bilingualSettingsLanguageDisplayName(for: "spanish")).tag("spanish")
                    Text(bilingualSettingsLanguageDisplayName(for: "portuguese")).tag("portuguese")
                    Text(bilingualSettingsLanguageDisplayName(for: "french")).tag("french")
                    Text(bilingualSettingsLanguageDisplayName(for: "german")).tag("german")
                    Text(bilingualSettingsLanguageDisplayName(for: "italian")).tag("italian")
                    Text(bilingualSettingsLanguageDisplayName(for: "norwegian_bokmal")).tag("norwegian_bokmal")
                    Text(bilingualSettingsLanguageDisplayName(for: "danish")).tag("danish")
                    Text(bilingualSettingsLanguageDisplayName(for: "swedish")).tag("swedish")
                    Text(bilingualSettingsLanguageDisplayName(for: "finnish")).tag("finnish")
                }
            }

            Section(
                header: Text(erickText("Dial Mode", languageKey: keyboardLanguage)),
                footer: Text(erickText("Use 6 larger segments instead of 8. Larger targets improve accuracy but change the chord layout. For Symbols, swipe up-left with the right dial.", languageKey: keyboardLanguage))
            ) {
                Toggle(erickText("6-Section Dial Mode", languageKey: keyboardLanguage), isOn: $sixSectionDial)
            }

            Section(
                header: Text(erickText("Keyboard Layout", languageKey: keyboardLanguage)),
                footer: Text(erickText("Logical is easiest to learn. Efficiency is tuned for common English letters, and other languages currently fall back to the language-aware logical layout.", languageKey: keyboardLanguage))
            ) {
                Picker(erickText("Layout Type", languageKey: keyboardLanguage), selection: $layoutType) {
                    Text(erickText("Logical (A-Z)", languageKey: keyboardLanguage)).tag("logical")
                    Text(erickText("Efficiency", languageKey: keyboardLanguage)).tag("efficiency")
                }
                .pickerStyle(.inline)

                ForEach(Array(customLayouts.enumerated()), id: \.element.id) { _, layout in
                    let worksWithDials = layout.worksWith(mode: sixSectionDial ? .sixSection : .eightSection)
                    Button(action: {
                        customLayoutId = layout.id
                        layoutType = "custom"
                    }) {
                        HStack {
                            Image(systemName: layoutType == "custom" && customLayoutId == layout.id ? "largecircle.fill.circle" : "circle")
                                .foregroundColor(layoutType == "custom" && customLayoutId == layout.id ? .accentColor : .secondary)
                                .opacity(worksWithDials ? 1 : 0.5)
                                .accessibilityHidden(true)
                            VStack(alignment: .leading, spacing: 2) {
                                Text(layout.name)
                                    .foregroundColor(.primary)
                                    .opacity(worksWithDials ? 1 : 0.5)
                                Text(erickText(worksWithDials ? "Custom layout" : "Custom layouts need 8 sections", languageKey: keyboardLanguage))
                                    .font(.caption)
                                    .foregroundColor(.secondary)
                            }
                            Spacer()
                        }
                    }
                    .disabled(!worksWithDials)
                    .accessibilityAddTraits(layoutType == "custom" && customLayoutId == layout.id ? .isSelected : [])
                }

                NavigationLink(erickText("Manage Custom Layouts", languageKey: keyboardLanguage)) {
                    AppCustomLayoutListView(onLayoutsChanged: reloadCustomLayouts)
                }
            }

            Section(header: Text(erickText("Appearance", languageKey: keyboardLanguage))) {
                Picker(erickText("Theme", languageKey: keyboardLanguage), selection: $themeMode) {
                    Text(erickText("System Default", languageKey: keyboardLanguage)).tag("system")
                    Text(erickText("Light", languageKey: keyboardLanguage)).tag("light")
                    Text(erickText("Dark", languageKey: keyboardLanguage)).tag("dark")
                    Text(erickText("AMOLED Black", languageKey: keyboardLanguage)).tag("amoled")
                }
                // A menu: four labels do not fit a segmented control on a small phone
                .pickerStyle(.menu)

                BackgroundImageSection(model: backgroundImage, languageKey: keyboardLanguage, isDarkTheme: isKeyboardThemeDark)

                VStack(alignment: .leading, spacing: 4) {
                    Text("\(erickText("Keyboard Height", languageKey: keyboardLanguage)): \(keyboardHeightPercentage)%")
                    keyboardHeightSlider
                }
            }

            Section(
                header: Text(erickText("Font", languageKey: keyboardLanguage)),
                footer: Text(erickText("Use a custom font only if readability improves for you.", languageKey: keyboardLanguage))
            ) {
                appFontOption(key: "system", label: erickText("System Default", languageKey: keyboardLanguage), font: .body)
                appFontOption(key: "verdana", label: "Verdana", font: .custom("Verdana", size: 17))
                appFontOption(key: "georgia", label: "Georgia", font: .custom("Georgia", size: 17))
                appFontOption(key: "opendyslexic", label: "OpenDyslexic", font: .custom(KeyboardFonts.openDyslexic, size: 17))
            }

            Section(
                header: Text(erickText("Custom Colors", languageKey: keyboardLanguage)),
                footer: Text(erickText("Pastel and custom palettes disable the colorblind presets.", languageKey: keyboardLanguage))
            ) {
                Button(action: { colorPalette = "okabe_ito" }) {
                    HStack {
                        Image(systemName: (colorPalette != "pastel" && colorPalette != "custom") ? "largecircle.fill.circle" : "circle")
                            .foregroundColor((colorPalette != "pastel" && colorPalette != "custom") ? .accentColor : .secondary)
                            .accessibilityHidden(true)
                        Text(erickText("None", languageKey: keyboardLanguage))
                            .foregroundColor(.primary)
                    }
                }
                .accessibilityAddTraits((colorPalette != "pastel" && colorPalette != "custom") ? .isSelected : [])
                AppColorPaletteOption(
                    title: erickText("Pastel", languageKey: keyboardLanguage),
                    subtitle: erickText("Softer colors that are easier on the eyes", languageKey: keyboardLanguage),
                    palette: AppColorPaletteDefinitions.pastel,
                    selected: colorPalette == "pastel",
                    onSelect: {
                        colorPalette = "pastel"
                        if colorblindMode {
                            colorblindMode = false
                        }
                    }
                )
            }

            Section(header: Text(erickText("Accessibility", languageKey: keyboardLanguage))) {
                Toggle(
                    erickText("Enable Colorblind Mode", languageKey: keyboardLanguage),
                    isOn: Binding(
                        get: { colorblindMode },
                        set: { newValue in
                            colorblindMode = newValue
                            if newValue && (colorPalette == "pastel" || colorPalette == "custom") {
                                colorPalette = "okabe_ito"
                            }
                        }
                    )
                )

                if colorblindMode {
                    AppColorPaletteOption(
                        title: erickText("Okabe-Ito (Universal)", languageKey: keyboardLanguage),
                        subtitle: erickText("Recommended for all types of color vision deficiency", languageKey: keyboardLanguage),
                        palette: AppColorPaletteDefinitions.okabeIto,
                        selected: colorPalette == "okabe_ito",
                        onSelect: { colorPalette = "okabe_ito" }
                    )
                    AppColorPaletteOption(
                        title: erickText("Deuteranopia (Green-blind)", languageKey: keyboardLanguage),
                        subtitle: erickText("Optimized for green-blind users", languageKey: keyboardLanguage),
                        palette: AppColorPaletteDefinitions.deuteranopia,
                        selected: colorPalette == "deuteranopia",
                        onSelect: { colorPalette = "deuteranopia" }
                    )
                    AppColorPaletteOption(
                        title: erickText("Protanopia (Red-blind)", languageKey: keyboardLanguage),
                        subtitle: erickText("Optimized for red-blind users", languageKey: keyboardLanguage),
                        palette: AppColorPaletteDefinitions.protanopia,
                        selected: colorPalette == "protanopia",
                        onSelect: { colorPalette = "protanopia" }
                    )
                    AppColorPaletteOption(
                        title: erickText("Tritanopia (Blue-blind)", languageKey: keyboardLanguage),
                        subtitle: erickText("Optimized for blue-blind users", languageKey: keyboardLanguage),
                        palette: AppColorPaletteDefinitions.tritanopia,
                        selected: colorPalette == "tritanopia",
                        onSelect: { colorPalette = "tritanopia" }
                    )
                }

                Toggle(erickText("Left-Handed Mode", languageKey: keyboardLanguage), isOn: $leftHandedMode)

                NavigationLink(erickText("Text and Dial Size", languageKey: keyboardLanguage)) {
                    TextAndDialSizeView()
                }
            }

            Section(
                header: Text(erickText("Input Mode", languageKey: keyboardLanguage)),
                footer: Text(erickText("Quick Type is fastest. Steady Type is more deliberate. One-Handed locks the left-side row.", languageKey: keyboardLanguage))
            ) {
                Toggle(erickText("Auto-Capitalize", languageKey: keyboardLanguage), isOn: $autoCapitalization)
                Text(erickText("Automatically shift after sentence punctuation, Enter, and at the start of empty fields.", languageKey: keyboardLanguage))
                    .font(.caption)
                    .foregroundColor(.secondary)

                Toggle(erickText("Double-Space for Period", languageKey: keyboardLanguage), isOn: $doubleSpacePeriod)
                Text(erickText("Swipe Space twice quickly to type a period and a space.", languageKey: keyboardLanguage))
                    .font(.caption)
                    .foregroundColor(.secondary)

                Button(action: { inputMode = "instant" }) {
                    HStack(alignment: .top, spacing: 8) {
                        Image(systemName: inputMode == "instant" ? "largecircle.fill.circle" : "circle")
                            .foregroundColor(inputMode == "instant" ? .accentColor : .secondary)
                            .accessibilityHidden(true)
                            .padding(.top, 2)
                        VStack(alignment: .leading, spacing: 2) {
                            Text(erickText("Quick Type", languageKey: keyboardLanguage))
                                .foregroundColor(.primary)
                            Text(erickText("ERICK types the letter when you let go of the right dial. When you let go of the left dial first, ERICK types no letter.", languageKey: keyboardLanguage))
                                .font(.caption)
                                .foregroundColor(.secondary)
                        }
                        Spacer()
                    }
                }
                .accessibilityAddTraits(inputMode == "instant" ? .isSelected : [])
                Button(action: { inputMode = "confirm" }) {
                    HStack(alignment: .top, spacing: 8) {
                        Image(systemName: inputMode == "confirm" ? "largecircle.fill.circle" : "circle")
                            .foregroundColor(inputMode == "confirm" ? .accentColor : .secondary)
                            .accessibilityHidden(true)
                            .padding(.top, 2)
                        VStack(alignment: .leading, spacing: 2) {
                            Text(erickText("Steady Type", languageKey: keyboardLanguage))
                                .foregroundColor(.primary)
                            Text(erickText("ERICK types one letter when you let go of one of the two dials. Before the next letter, both dials must be in the center.", languageKey: keyboardLanguage))
                                .font(.caption)
                                .foregroundColor(.secondary)
                        }
                        Spacer()
                    }
                }
                .accessibilityAddTraits(inputMode == "confirm" ? .isSelected : [])
                Button(action: { inputMode = "assisted" }) {
                    HStack(alignment: .top, spacing: 8) {
                        Image(systemName: inputMode == "assisted" ? "largecircle.fill.circle" : "circle")
                            .foregroundColor(inputMode == "assisted" ? .accentColor : .secondary)
                            .accessibilityHidden(true)
                            .padding(.top, 2)
                        VStack(alignment: .leading, spacing: 2) {
                            Text(erickText("One-Handed", languageKey: keyboardLanguage))
                                .foregroundColor(.primary)
                            Text(erickText("Type with one hand. Lock a direction on the left dial, then swipe the right dial to type.", languageKey: keyboardLanguage))
                                .font(.caption)
                                .foregroundColor(.secondary)
                        }
                        Spacer()
                    }
                }
                .accessibilityAddTraits(inputMode == "assisted" ? .isSelected : [])

                Toggle(erickText("Gamer Mode", languageKey: keyboardLanguage), isOn: $gamerMode)
                Text(erickText("Adds a button to the top bar. It opens a wheel of ready-made phrases in the place of the dials, and two flicks type a phrase. One finger or one stick is enough.", languageKey: keyboardLanguage))
                    .font(.caption)
                    .foregroundColor(.secondary)
                if gamerMode {
                    Text(erickText("With a controller, Select opens and closes the wheel. In the wheel, B goes back and A presses Enter.", languageKey: keyboardLanguage))
                        .font(.caption)
                        .foregroundColor(.secondary)

                    Toggle(erickText("Send at Once", languageKey: keyboardLanguage), isOn: $sendAtOnce)
                    Text(erickText("Presses Enter after each phrase. Some apps then start a new line and do not send the message.", languageKey: keyboardLanguage))
                        .font(.caption)
                        .foregroundColor(.secondary)

                    NavigationLink(erickText("Phrases", languageKey: keyboardLanguage)) {
                        GamerPhrasesView()
                    }
                }
            }

            Section(header: Text(erickText("Prediction", languageKey: keyboardLanguage))) {
                Text(erickText("Predictions stay on-device. Choose a domain pack if you want ERICK to favor a particular vocabulary family.", languageKey: keyboardLanguage))
                    .font(.caption)
                    .foregroundColor(.secondary)
                predictionDomainOption(key: "general", title: "General", description: "Balanced everyday English suggestions.")
                predictionDomainOption(key: "conversation", title: "Conversation", description: "Favor quick texting and casual chat vocabulary.")
                predictionDomainOption(key: "productivity", title: "Productivity", description: "Favor work, planning, and follow-up vocabulary.")
                predictionDomainOption(key: "accessibility", title: "Accessibility", description: "Favor supportive and assistive-communication vocabulary.")
                predictionDomainOption(key: "gaming", title: "Gaming", description: "Favor game, party, match, and controller-related terms.")
                NavigationLink(erickText("Blocked Words", languageKey: keyboardLanguage)) {
                    BlockedWordsView()
                }
                NavigationLink(erickText("Learned Words", languageKey: keyboardLanguage)) {
                    LearnedWordsView()
                }
            }

            Section(header: Text(erickText("Privacy & Security", languageKey: keyboardLanguage))) {
                Button {
                    infoSheet = .privacy
                } label: {
                    HStack {
                        Text(erickText("View Privacy Details", languageKey: keyboardLanguage))
                        Spacer()
                        Image(systemName: "chevron.right")
                            .font(.caption)
                            .foregroundColor(.secondary)
                    }
                }
            }
        }
        .modifier(BackgroundImageUpdates(model: backgroundImage, languageKey: keyboardLanguage))
        .navigationTitle(recoverableEnglishTitle(for: keyboardLanguage, english: "Keyboard Settings"))
        .navigationBarTitleDisplayMode(.inline)
        .toolbar {
            ToolbarItem(placement: .navigationBarLeading) {
                Button(erickText("Back", languageKey: keyboardLanguage)) {
                    dismiss()
                }
            }
        }
        .onAppear {
            reloadCustomLayouts()
            darkTheme = themeMode == "dark" || themeMode == "amoled"
        }
        .onChange(of: themeMode) { newValue in
            darkTheme = newValue == "dark" || newValue == "amoled"
        }
        .sheet(item: $infoSheet) { sheet in
            SettingsInfoSheetView(sheet: sheet, languageKey: keyboardLanguage)
        }
        .sheet(isPresented: $showSetupWizard) {
            SetupWizardView()
        }
    }

    private var isKeyboardThemeDark: Bool {
        switch themeMode {
        case "dark", "amoled": return true
        case "light": return false
        default: return colorScheme == .dark
        }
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
            Text(erickText("Keyboard Height", languageKey: keyboardLanguage))
        } minimumValueLabel: {
            Text(erickText("Compact", languageKey: keyboardLanguage)).font(.caption)
        } maximumValueLabel: {
            Text(erickText("Large", languageKey: keyboardLanguage)).font(.caption)
        }
        .accessibilityValue("\(keyboardHeightPercentage)%")
    }

    private func reloadCustomLayouts() {
        let manager = CustomLayoutManager(storage: IOSCustomLayoutStorage())
        manager.loadAll()
        customLayouts = manager.getAll()
    }

    private func predictionDomainOption(key: String, title: String, description: String) -> some View {
        Button(action: { predictionDomain = key }) {
            HStack(alignment: .top, spacing: 8) {
                Image(systemName: predictionDomain == key ? "largecircle.fill.circle" : "circle")
                    .foregroundColor(predictionDomain == key ? .accentColor : .secondary)
                    .accessibilityHidden(true)
                    .padding(.top, 2)
                VStack(alignment: .leading, spacing: 2) {
                    Text(erickText(title, languageKey: keyboardLanguage))
                        .foregroundColor(.primary)
                    Text(erickText(description, languageKey: keyboardLanguage))
                        .font(.caption)
                        .foregroundColor(.secondary)
                }
                Spacer()
            }
        }
        .accessibilityAddTraits(predictionDomain == key ? .isSelected : [])
    }

    @ViewBuilder
    private func appFontOption(key: String, label: String, font: Font) -> some View {
        Button(action: { fontPreference = key }) {
            HStack {
                Image(systemName: fontPreference == key ? "largecircle.fill.circle" : "circle")
                    .foregroundColor(fontPreference == key ? .accentColor : .secondary)
                    .accessibilityHidden(true)
                VStack(alignment: .leading, spacing: 4) {
                    Text(label)
                        .foregroundColor(.primary)
                    Text(erickText("The quick brown fox", languageKey: keyboardLanguage))
                        .font(font)
                        .foregroundColor(.secondary)
                }
            }
        }
        .accessibilityAddTraits(fontPreference == key ? .isSelected : [])
    }
}

private enum SettingsInfoSheet: String, Identifiable {
    case privacy

    var id: String { rawValue }
}

private struct SettingsBulletRow: View {
    let text: String

    var body: some View {
        HStack(alignment: .top, spacing: 10) {
            Text("•")
                .fontWeight(.bold)
            Text(text)
                .fixedSize(horizontal: false, vertical: true)
        }
        .foregroundColor(.secondary)
    }
}

private struct SettingsInfoSheetView: View {
    let sheet: SettingsInfoSheet
    let languageKey: String

    var body: some View {
        NavigationStack {
            ScrollView {
                VStack(alignment: .leading, spacing: 12) {
                    switch sheet {
                    case .privacy:
                        Text(erickText("ERICKeyboard keeps your typing on your device.", languageKey: languageKey))
                            .font(.body)
                        SettingsBulletRow(text: erickText("It does not collect the text you type", languageKey: languageKey))
                        SettingsBulletRow(text: erickText("It does not store passwords or personal data", languageKey: languageKey))
                        SettingsBulletRow(text: erickText("It does not transmit typing data from your device", languageKey: languageKey))
                        SettingsBulletRow(text: erickText("It stores only keyboard preferences and your background image locally", languageKey: languageKey))
                        SettingsBulletRow(text: erickText("It requests no internet permission for typing data", languageKey: languageKey))
                        SettingsBulletRow(text: erickText("The project is open source for inspection", languageKey: languageKey))
                    }
                }
                .padding()
            }
            .navigationTitle(recoverableEnglishTitle(for: languageKey, english: "Privacy & Security"))
            .navigationBarTitleDisplayMode(.inline)
        }
    }
}

struct AppSettingsView_Previews: PreviewProvider {
    static var previews: some View {
        SettingsView()
    }
}

private struct AppColorPaletteEntry {
    let name: String
    let hex: String
}

private struct AppColorPaletteDefinitions {
    static let defaultPalette: [AppColorPaletteEntry] = [
        .init(name: "Red", hex: "#E60012"),
        .init(name: "Orange", hex: "#F39800"),
        .init(name: "Yellow", hex: "#FFF100"),
        .init(name: "Green", hex: "#009944"),
        .init(name: "Blue", hex: "#0068B7"),
        .init(name: "Indigo", hex: "#1D2088"),
        .init(name: "Violet", hex: "#920783"),
        .init(name: "Black", hex: "#000000")
    ]

    static let okabeIto: [AppColorPaletteEntry] = [
        .init(name: "Orange", hex: "#E69F00"),
        .init(name: "Sky Blue", hex: "#56B4E9"),
        .init(name: "Bluish Green", hex: "#009E73"),
        .init(name: "Yellow", hex: "#F0E442"),
        .init(name: "Blue", hex: "#0072B2"),
        .init(name: "Vermillion", hex: "#D55E00"),
        .init(name: "Reddish Purple", hex: "#CC79A7"),
        .init(name: "Black", hex: "#000000")
    ]

    static let deuteranopia: [AppColorPaletteEntry] = [
        .init(name: "Blue", hex: "#0072B2"),
        .init(name: "Orange", hex: "#E69F00"),
        .init(name: "Light Blue", hex: "#56B4E9"),
        .init(name: "Yellow", hex: "#F0E442"),
        .init(name: "Dark Red", hex: "#CC3311"),
        .init(name: "Teal", hex: "#009988"),
        .init(name: "Pink", hex: "#EE7733"),
        .init(name: "Black", hex: "#000000")
    ]

    static let protanopia: [AppColorPaletteEntry] = [
        .init(name: "Blue", hex: "#0077BB"),
        .init(name: "Cyan", hex: "#33BBEE"),
        .init(name: "Teal", hex: "#009988"),
        .init(name: "Yellow", hex: "#EE7733"),
        .init(name: "Orange", hex: "#CC3311"),
        .init(name: "Magenta", hex: "#EE3377"),
        .init(name: "Grey", hex: "#BBBBBB"),
        .init(name: "Black", hex: "#000000")
    ]

    static let tritanopia: [AppColorPaletteEntry] = [
        .init(name: "Red", hex: "#CC3311"),
        .init(name: "Blue", hex: "#0077BB"),
        .init(name: "Yellow", hex: "#EECC66"),
        .init(name: "Cyan", hex: "#33BBEE"),
        .init(name: "Magenta", hex: "#EE3377"),
        .init(name: "Teal", hex: "#009988"),
        .init(name: "Grey", hex: "#BBBBBB"),
        .init(name: "Black", hex: "#000000")
    ]

    static let pastel: [AppColorPaletteEntry] = [
        .init(name: "Rose", hex: "#F4A6B0"),
        .init(name: "Peach", hex: "#F6C9A0"),
        .init(name: "Lemon", hex: "#FDE9A0"),
        .init(name: "Mint", hex: "#A8DFC0"),
        .init(name: "Sky", hex: "#A0C4E8"),
        .init(name: "Lavender", hex: "#C4A8D8"),
        .init(name: "Lilac", hex: "#D8A8C8"),
        .init(name: "Slate", hex: "#8B8B8B")
    ]

    static func palette(for key: String) -> [AppColorPaletteEntry] {
        switch key {
        case "okabe_ito":
            return okabeIto
        case "deuteranopia":
            return deuteranopia
        case "protanopia":
            return protanopia
        case "tritanopia":
            return tritanopia
        case "pastel":
            return pastel
        default:
            return defaultPalette
        }
    }
}

private struct AppColorPaletteOption: View {
    @AppStorage("keyboard_language", store: SettingsView.appGroupDefaults) private var keyboardLanguage: String = "english"

    let title: String
    let subtitle: String
    let palette: [AppColorPaletteEntry]
    let selected: Bool
    let onSelect: () -> Void

    var body: some View {
        Button(action: onSelect) {
            VStack(alignment: .leading, spacing: 6) {
                HStack {
                    Image(systemName: selected ? "largecircle.fill.circle" : "circle")
                        .foregroundColor(selected ? .accentColor : .secondary)
                        .accessibilityHidden(true)
                    VStack(alignment: .leading) {
                        Text(title)
                            .foregroundColor(.primary)
                        Text(subtitle)
                            .font(.caption)
                            .foregroundColor(.secondary)
                    }
                }

                ScrollView(.horizontal, showsIndicators: false) {
                    HStack(spacing: 6) {
                        ForEach(Array(palette.enumerated()), id: \.offset) { _, entry in
                            VStack(spacing: 2) {
                                RoundedRectangle(cornerRadius: 4)
                                    .fill(Color(hex: entry.hex))
                                    .frame(width: 32, height: 32)
                                    .overlay(
                                        RoundedRectangle(cornerRadius: 4)
                                            .stroke(Color.secondary.opacity(0.3), lineWidth: 1)
                                    )
                                Text(erickText(entry.name, languageKey: keyboardLanguage))
                                    .font(.system(size: 8))
                                    .foregroundColor(.secondary)
                            }
                        }
                    }
                    .padding(.leading, 28)
                }
            }
        }
        .accessibilityAddTraits(selected ? .isSelected : [])
        .buttonStyle(.plain)
    }
}

struct AppCustomLayoutListView: View {
    @AppStorage("keyboard_language", store: SettingsView.appGroupDefaults) private var keyboardLanguage: String = "english"

    var onLayoutsChanged: () -> Void

    @State private var layouts: [CustomLayout] = []
    @State private var showCreateBlank = false
    @State private var showDuplicate = false
    @State private var newLayoutName = ""
    @State private var deleteTarget: CustomLayout? = nil
    @State private var notSavedReasons: String? = nil

    private func manager() -> CustomLayoutManager {
        let manager = CustomLayoutManager(storage: IOSCustomLayoutStorage())
        manager.loadAll()
        return manager
    }

    private func reloadLayouts() {
        layouts = manager().getAll()
        onLayoutsChanged()
    }

    /// Returns why ERICK refuses the layout, or nil after a save.
    private func save(_ layout: CustomLayout) -> String? {
        let problems = manager().save(layout: layout)
        guard problems.isEmpty else {
            return CustomLayoutProblem.companion.text(problems: problems, language: sharedKeyboardLanguage(for: keyboardLanguage))
        }
        reloadLayouts()
        return nil
    }

    private func mappedCharacterCount(for layout: CustomLayout) -> Int {
        layout.normalChordMap.values.reduce(0) { total, values in
            total + values.filter { !$0.isEmpty }.count
        }
    }

    var body: some View {
        List {
            if layouts.isEmpty {
                Text(erickText("No custom layouts yet.\nTap + to create one.", languageKey: keyboardLanguage))
                    .foregroundColor(.secondary)
                    .padding()
            }

            ForEach(Array(layouts.enumerated()), id: \.element.id) { _, layout in
                NavigationLink {
                    AppCustomLayoutEditorView(layout: layout, onSave: save)
                } label: {
                    VStack(alignment: .leading) {
                        Text(layout.name)
                            .font(.body)
                        let count = mappedCharacterCount(for: layout)
                        Text("\(count) \(erickText("characters mapped", languageKey: keyboardLanguage))")
                            .font(.caption)
                            .foregroundColor(.secondary)
                    }
                }
                .swipeActions(edge: .trailing) {
                    Button(role: .destructive) { deleteTarget = layout } label: {
                        Label(erickText("Delete", languageKey: keyboardLanguage), systemImage: "trash")
                    }
                }
            }
        }
        .navigationTitle(recoverableEnglishTitle(for: keyboardLanguage, english: "Custom Layouts"))
        .toolbar {
            ToolbarItem(placement: .navigationBarTrailing) {
                Menu {
                    Button(erickText("Create Blank", languageKey: keyboardLanguage)) {
                        newLayoutName = ""
                        showCreateBlank = true
                    }
                    Button(erickText("Duplicate Built-in", languageKey: keyboardLanguage)) {
                        newLayoutName = ""
                        showDuplicate = true
                    }
                } label: {
                    Image(systemName: "plus")
                }
            }
        }
        .onAppear { reloadLayouts() }
        .onChange(of: newLayoutName) { newLayoutName = CustomLayoutManager.companion.limitedName(name: newLayoutName) }
        .layoutNotSavedAlert($notSavedReasons, languageKey: keyboardLanguage)
        .alert(erickText("New Blank Layout", languageKey: keyboardLanguage), isPresented: $showCreateBlank) {
            TextField(erickText("Layout Name", languageKey: keyboardLanguage), text: $newLayoutName)
            Button(erickText("Create", languageKey: keyboardLanguage)) {
                notSavedReasons = save(manager().createBlank(name: newLayoutName, sectionCount: 8, language: sharedKeyboardLanguage(for: keyboardLanguage)))
            }
            Button(erickText("Cancel", languageKey: keyboardLanguage), role: .cancel) {}
        }
        .alert(erickText("Duplicate Built-in", languageKey: keyboardLanguage), isPresented: $showDuplicate) {
            TextField(erickText("New Layout Name", languageKey: keyboardLanguage), text: $newLayoutName)
            Button(erickText("Logical", languageKey: keyboardLanguage)) {
                notSavedReasons = save(manager().duplicateFromBuiltIn(sourceLayout: .logical, customName: newLayoutName, sectionCount: 8, language: sharedKeyboardLanguage(for: keyboardLanguage)))
            }
            Button(erickText("Efficiency", languageKey: keyboardLanguage)) {
                notSavedReasons = save(manager().duplicateFromBuiltIn(sourceLayout: .efficiency, customName: newLayoutName, sectionCount: 8, language: sharedKeyboardLanguage(for: keyboardLanguage)))
            }
            Button(erickText("Cancel", languageKey: keyboardLanguage), role: .cancel) {}
        }
        .alert(erickText("Delete Layout?", languageKey: keyboardLanguage), isPresented: Binding(
            get: { deleteTarget != nil },
            set: { if !$0 { deleteTarget = nil } }
        )) {
            Button(erickText("Delete", languageKey: keyboardLanguage), role: .destructive) {
                if let target = deleteTarget {
                    let manager = manager()
                    manager.delete(id: target.id)
                    reloadLayouts()
                    deleteTarget = nil
                }
            }
            Button(erickText("Cancel", languageKey: keyboardLanguage), role: .cancel) {
                deleteTarget = nil
            }
        } message: {
            Text("\(erickText("Delete", languageKey: keyboardLanguage)) \"\(deleteTarget?.name ?? "")\"? \(erickText("This cannot be undone.", languageKey: keyboardLanguage))")
        }
    }
}

struct AppCustomLayoutEditorView: View {
    @AppStorage("colorblind_mode", store: SettingsView.appGroupDefaults) private var colorblindMode: Bool = false
    @AppStorage("color_palette", store: SettingsView.appGroupDefaults) private var colorPalette: String = "okabe_ito"
    @AppStorage("keyboard_language", store: SettingsView.appGroupDefaults) private var keyboardLanguage: String = "english"

    @Environment(\.dismiss) private var dismiss

    let layout: CustomLayout
    /// Returns why ERICK refuses the layout, or nil after a save.
    var onSave: (CustomLayout) -> String?

    @State private var name: String = ""
    @State private var notSavedReasons: String? = nil
    @State private var selectedTab = 0
    @State private var normalChords: [String: [String]] = [:]
    @State private var shiftedChords: [String: [String]] = [:]

    private var currentPalette: [AppColorPaletteEntry] {
        colorblindMode ? AppColorPaletteDefinitions.palette(for: colorPalette) : AppColorPaletteDefinitions.defaultPalette
    }

    private let allDirections = ["N", "NE", "E", "SE", "S", "SW", "W", "NW"]

    private var directionLabels: [String] {
        [
            "N (\(erickText("Up", languageKey: keyboardLanguage)))",
            "NE",
            "E (\(erickText("Right", languageKey: keyboardLanguage)))",
            "SE",
            "S (\(erickText("Down", languageKey: keyboardLanguage)))",
            "SW",
            "W (\(erickText("Left", languageKey: keyboardLanguage)))",
            "NW"
        ]
    }

    var body: some View {
        VStack(spacing: 0) {
            TextField(erickText("Layout Name", languageKey: keyboardLanguage), text: $name)
                .onChange(of: name) { name = CustomLayoutManager.companion.limitedName(name: name) }
                .textFieldStyle(.roundedBorder)
                .padding(.horizontal)
                .padding(.vertical, 8)

            VStack(alignment: .leading, spacing: 6) {
                Text(erickText("Edit one layer at a time", languageKey: keyboardLanguage))
                    .font(.headline)
                Text(selectedTab == 0 ? erickText("Normal is the everyday map. Start here first.", languageKey: keyboardLanguage) : erickText("Shifted is only for shifted typing. Change it after the normal layer feels right.", languageKey: keyboardLanguage))
                    .font(.subheadline)
                    .foregroundColor(.secondary)
            }
            .frame(maxWidth: .infinity, alignment: .leading)
            .padding()
            .background(Color(uiColor: .secondarySystemBackground))
            .cornerRadius(12)
            .padding(.horizontal)
            .padding(.bottom, 8)

            Picker(erickText("Map", languageKey: keyboardLanguage), selection: $selectedTab) {
                Text(erickText("Normal", languageKey: keyboardLanguage)).tag(0)
                Text(erickText("Shifted", languageKey: keyboardLanguage)).tag(1)
            }
            .pickerStyle(.segmented)
            .padding(.horizontal)

            switch selectedTab {
            case 0:
                appChordEditor(chords: $normalChords)
            case 1:
                appChordEditor(chords: $shiftedChords)
            default:
                EmptyView()
            }
        }
        .navigationTitle(recoverableEnglishTitle(for: keyboardLanguage, english: "Edit Layout"))
        .toolbar {
            ToolbarItem(placement: .navigationBarTrailing) {
                Button(erickText("Save", languageKey: keyboardLanguage)) {
                    saveLayout()
                }
            }
        }
        .onAppear { loadFromLayout() }
        .layoutNotSavedAlert($notSavedReasons, languageKey: keyboardLanguage)
    }

    private func loadFromLayout() {
        name = layout.name
        for direction in allDirections {
            let mappedDirection = kmpDirection(from: direction)
            normalChords[direction] = (layout.normalChordMap[mappedDirection] as? [String]) ?? Array(repeating: "", count: 8)
            shiftedChords[direction] = (layout.shiftedChordMap[mappedDirection] as? [String]) ?? Array(repeating: "", count: 8)
        }
    }

    private func saveLayout() {
        let normalMap = NSMutableDictionary()
        let shiftedMap = NSMutableDictionary()

        for direction in allDirections {
            let mappedDirection = kmpDirection(from: direction)
            normalMap[mappedDirection] = normalChords[direction] ?? Array(repeating: "", count: 8)
            shiftedMap[mappedDirection] = shiftedChords[direction] ?? Array(repeating: "", count: 8)
        }

        let trimmedName = name.trimmingCharacters(in: .whitespacesAndNewlines)
        let updated = CustomLayout(
            id: layout.id,
            name: trimmedName.isEmpty ? erickText("Custom Layout", languageKey: keyboardLanguage) : trimmedName,
            normalChordMap: normalMap as! [Direction: [String]],
            shiftedChordMap: shiftedMap as! [Direction: [String]],
            singleSwipeNormalMap: layout.singleSwipeNormalMap,
            singleSwipeShiftedMap: layout.singleSwipeShiftedMap,
            sectionCount: 8
        )
        notSavedReasons = onSave(updated)
        if notSavedReasons == nil { dismiss() }
    }

    private func kmpDirection(from direction: String) -> Direction {
        switch direction {
        case "N":
            return .n
        case "NE":
            return .ne
        case "E":
            return .e
        case "SE":
            return .se
        case "S":
            return .s
        case "SW":
            return .sw
        case "W":
            return .w
        case "NW":
            return .nw
        default:
            return .none
        }
    }

    private func appChordEditor(chords: Binding<[String: [String]]>) -> some View {
        let palette = currentPalette
        return List {
            ForEach(Array(allDirections.enumerated()), id: \.offset) { index, direction in
                DisclosureGroup {
                    ForEach(0..<8, id: \.self) { entryIndex in
                        HStack {
                            Circle()
                                .fill(entryIndex < palette.count ? Color(hex: palette[entryIndex].hex) : Color.gray)
                                .frame(width: 14, height: 14)
                            Text("\(allDirections[entryIndex]) (\(entryIndex < palette.count ? erickText(palette[entryIndex].name, languageKey: keyboardLanguage) : ""))")
                                .frame(width: 100, alignment: .leading)
                                .font(.caption)
                            OneCharacterField(character: Binding(
                                get: { chords.wrappedValue[direction]?[entryIndex] ?? "" },
                                set: { newValue in
                                    var values = chords.wrappedValue[direction] ?? Array(repeating: "", count: 8)
                                    values[entryIndex] = newValue
                                    chords.wrappedValue[direction] = values
                                }
                            ))
                        }
                    }
                } label: {
                    HStack {
                        Text(directionLabels[index])
                            .font(.body)
                        Spacer()
                        let characters = (chords.wrappedValue[direction] ?? []).filter { !$0.isEmpty }.joined(separator: " ")
                        Text(characters)
                            .font(.caption)
                            .foregroundColor(.secondary)
                    }
                }
            }
        }
    }
}

private func settingsLanguageSelfDisplayName(for keyboardLanguage: String) -> String {
    switch keyboardLanguage {
    case "spanish":
        return "Espanol"
    case "portuguese":
        return "Portugues"
    case "french":
        return "Francais"
    case "german":
        return "Deutsch"
    case "italian":
        return "Italiano"
    case "norwegian_bokmal":
        return "Norsk Bokmal"
    case "danish":
        return "Dansk"
    case "swedish":
        return "Svenska"
    case "finnish":
        return "Suomi"
    default:
        return "English"
    }
}

func bilingualSettingsLanguageDisplayName(for keyboardLanguage: String) -> String {
    let selfName = settingsLanguageSelfDisplayName(for: keyboardLanguage)
    let englishName = englishLanguageDisplayName(for: keyboardLanguage)
    return selfName.caseInsensitiveCompare(englishName) == .orderedSame ? englishName : "\(selfName) (\(englishName))"
}

/// One place of a custom layout. A new character replaces the old one, and the field shows only the one that ERICK keeps.
private struct OneCharacterField: View {
    @Binding var character: String
    @State private var text: String

    init(character: Binding<String>) {
        _character = character
        _text = State(initialValue: character.wrappedValue)
    }

    var body: some View {
        TextField("", text: $text)
            .textFieldStyle(.roundedBorder)
            .onChange(of: text) {
                let characters = text.map(String.init)
                character = characters.last { $0 != character } ?? characters.first ?? ""
                text = character
            }
            .onChange(of: character) { text = character }
    }
}

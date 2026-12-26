import SwiftUI
import Accessibility
import SharedKeyboard

/// The editor for the custom palette. Only Save stores the colors.
struct CustomPaletteEditorView: View {
    @AppStorage("keyboard_language", store: SettingsView.appGroupDefaults) private var keyboardLanguage: String = "english"
    @AppStorage("six_section_dial", store: SettingsView.appGroupDefaults) private var sixSectionDial: Bool = false
    @Environment(\.dismiss) private var dismiss

    var onSave: (String) -> Void

    @State private var colors: [String]
    @State private var chosenIndex: Int = 0

    private let parts: [(label: String, part: ColorPart)] = [("R", .red), ("G", .green), ("B", .blue)]

    init(storedColors: String, onSave: @escaping (String) -> Void) {
        self.onSave = onSave
        _colors = State(initialValue: CustomPalette.shared.colors(stored: storedColors))
    }

    private var slots: [PaletteSlot] {
        CustomPalette.shared.slots(
            sectionMode: sixSectionDial ? .sixSection : .eightSection,
            language: sharedKeyboardLanguage(for: keyboardLanguage)
        )
    }

    /// The keyboard can change to 6 sections while this screen is open.
    private var selectedIndex: Int {
        min(chosenIndex, slots.count - 1)
    }

    private func setSelectedColor(_ color: String) {
        colors = CustomPalette.shared.withColor(colors: colors, index: Int32(selectedIndex), color: color)
    }

    private func t(_ english: String) -> String {
        erickText(english, languageKey: keyboardLanguage)
    }

    var body: some View {
        ScrollView {
            VStack(spacing: 16) {
                Text(t("Tap a slot to edit its color:"))
                    .font(.subheadline)
                    .frame(maxWidth: .infinity, alignment: .leading)

                HStack(spacing: 6) {
                    ForEach(Array(slots.enumerated()), id: \.offset) { index, slot in
                        slotButton(slot, index: index)
                    }
                }

                RoundedRectangle(cornerRadius: 8)
                    .fill(Color(hex: colors[selectedIndex]))
                    .frame(height: 48)
                    .overlay(
                        RoundedRectangle(cornerRadius: 8)
                            .stroke(Color.secondary.opacity(0.3), lineWidth: 1)
                    )
                    .accessibilityHidden(true)

                selectedColorFields
                    // Another slot starts with its own color, and not with a half text of the slot before
                    .id(selectedIndex)
            }
            .padding(16)
        }
        .navigationTitle(recoverableEnglishTitle(for: keyboardLanguage, english: "Custom Palette"))
        .navigationBarTitleDisplayMode(.inline)
        .toolbar {
            ToolbarItem(placement: .navigationBarTrailing) {
                Button(t("Save")) {
                    onSave(CustomPalette.shared.store(colors: colors))
                    dismiss()
                }
            }
        }
    }

    private func slotButton(_ slot: PaletteSlot, index: Int) -> some View {
        let isSelected = index == selectedIndex
        let color = Color(hex: colors[index])
        return Button { chosenIndex = index } label: {
            VStack(spacing: 2) {
                RoundedRectangle(cornerRadius: 6)
                    .fill(color)
                    .frame(maxWidth: .infinity)
                    .frame(height: 44)
                    .overlay(
                        RoundedRectangle(cornerRadius: 6)
                            .stroke(
                                isSelected ? Color.accentColor : Color.secondary.opacity(0.3),
                                lineWidth: isSelected ? 3 : 1
                            )
                    )
                Text(slot.label)
                    .font(.system(size: 10))
                    .foregroundColor(isSelected ? .accentColor : .secondary)
            }
        }
        .buttonStyle(.plain)
        .accessibilityLabel(slot.spokenName)
        .accessibilityValue(AXNameFromColor(UIColor(color).cgColor))
        .accessibilityAddTraits(isSelected ? .isSelected : [])
    }

    private var selectedColorFields: some View {
        VStack(spacing: 16) {
            PaletteColorPicker(title: t("Pick Color"), hex: Binding(get: { colors[selectedIndex] }, set: setSelectedColor))

            HStack {
                Text("#")
                    .accessibilityHidden(true)
                ColorTextField(
                    label: t("Hex Color"),
                    value: String(colors[selectedIndex].dropFirst()),
                    color: colors[selectedIndex],
                    clean: { CustomPalette.shared.cleanHexText(text: $0) },
                    onType: { text in
                        if CustomPalette.shared.isComplete(hexText: text) { setSelectedColor("#\(text)") }
                    }
                )
                .textInputAutocapitalization(.characters)
                .autocorrectionDisabled()
            }

            HStack(spacing: 8) {
                ForEach(parts, id: \.label) { label, part in
                    VStack {
                        Text(label)
                            .font(.caption)
                            .accessibilityHidden(true)
                        ColorTextField(
                            label: label,
                            value: String(CustomPalette.shared.part(color: colors[selectedIndex], part: part)),
                            color: colors[selectedIndex],
                            clean: { CustomPalette.shared.cleanNumberText(text: $0) },
                            onType: { text in
                                guard let number = Int32(text) else { return }
                                setSelectedColor(CustomPalette.shared.withPart(color: colors[selectedIndex], part: part, value: number))
                            }
                        )
                        .keyboardType(.numberPad)
                    }
                }
            }
        }
    }
}

/// A field for a part of the color. It keeps the text of the user, also while that text is not complete. When the user
/// leaves the field or changes the color in another way, it shows the real color again.
private struct ColorTextField: View {
    let label: String
    /// The text for the color that the editor has now.
    let value: String
    let color: String
    let clean: (String) -> String
    let onType: (String) -> Void
    @State private var text: String
    @FocusState private var isFocused: Bool

    init(
        label: String,
        value: String,
        color: String,
        clean: @escaping (String) -> String,
        onType: @escaping (String) -> Void
    ) {
        self.label = label
        self.value = value
        self.color = color
        self.clean = clean
        self.onType = onType
        _text = State(initialValue: value)
    }

    var body: some View {
        TextField(label, text: $text)
            .textFieldStyle(.roundedBorder)
            .accessibilityLabel(label)
            .focused($isFocused)
            .onChange(of: text) {
                let cleaned = clean(text)
                if cleaned != text { text = cleaned }
                if cleaned != value { onType(cleaned) }
            }
            .onChange(of: color) { text = value }
            .onChange(of: isFocused) {
                if !isFocused { text = value }
            }
    }
}

/// The color picker of iOS. It keeps its own color, because a color of the picker has more precision than a hex text.
private struct PaletteColorPicker: View {
    let title: String
    @Binding var hex: String
    @State private var color: Color

    init(title: String, hex: Binding<String>) {
        self.title = title
        _hex = hex
        _color = State(initialValue: Color(hex: hex.wrappedValue))
    }

    var body: some View {
        ColorPicker(title, selection: $color, supportsOpacity: false)
            .onChange(of: color) { hex = hexText(of: color) }
            .onChange(of: hex) {
                if hexText(of: color) != hex { color = Color(hex: hex) }
            }
    }

    private func hexText(of color: Color) -> String {
        var red: CGFloat = 0, green: CGFloat = 0, blue: CGFloat = 0
        // A color outside sRGB has parts below 0 or above 1. The shared code gives them the nearest value.
        UIColor(color).getRed(&red, green: &green, blue: &blue, alpha: nil)
        return CustomPalette.shared.color(
            red: Int32((red * 255).rounded()),
            green: Int32((green * 255).rounded()),
            blue: Int32((blue * 255).rounded())
        )
    }
}

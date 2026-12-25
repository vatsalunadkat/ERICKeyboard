import SwiftUI
import SharedKeyboard

/// The questions and the summary of the shared `SetupWizard`, for the settings of the keyboard and of the host app.
struct SetupWizardView: View {
    @AppStorage("keyboard_language", store: SettingsView.appGroupDefaults) private var keyboardLanguage: String = "english"
    @Environment(\.dismiss) private var dismiss

    /// The stored settings when the wizard opens.
    @State private var settings: SetupWizardSettings
    @State private var answers: SetupWizardAnswers

    init() {
        let settings = SetupWizardStore.read()
        _settings = State(initialValue: settings)
        _answers = State(initialValue: SetupWizard.shared.answersFor(settings: settings))
    }

    private var recommended: SetupWizardSettings {
        SetupWizard.shared.recommend(answers: answers, settings: settings)
    }

    private var summaryLines: [String] {
        let changes = SetupWizard.shared.changes(settings: settings, recommended: recommended)
        return changes.isEmpty
            ? [t("Nothing changes: you keep your current settings.")]
            : changes.map { "\(t($0.title)): \(t($0.value))" }
    }

    private func t(_ english: String) -> String {
        erickText(english, languageKey: keyboardLanguage)
    }

    var body: some View {
        NavigationStack {
            ScrollView {
                VStack(alignment: .leading, spacing: 16) {
                    Text(t("Answer a few questions and ERICK will apply a recommended starting bundle. You can still adjust every setting manually later."))
                        .font(.caption)
                        .foregroundColor(.secondary)

                    ForEach(SetupWizardQuestion.entries, id: \.self) { question in
                        VStack(alignment: .leading, spacing: 4) {
                            Text(t(question.title))
                                .font(.headline)
                            ForEach(question.options, id: \.self) { option in
                                optionRow(option)
                            }
                        }
                    }

                    VStack(alignment: .leading, spacing: 6) {
                        Text(t("Settings that change"))
                            .font(.headline)
                        ForEach(summaryLines, id: \.self) { line in
                            Text(line)
                                .font(.caption)
                                .foregroundColor(.secondary)
                        }
                    }
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .padding(12)
                    .background(Color(UIColor.secondarySystemGroupedBackground))
                    .cornerRadius(10)
                }
                .padding()
            }
            .navigationTitle(recoverableEnglishTitle(for: keyboardLanguage, english: "Setup Wizard"))
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button(t("Cancel")) { dismiss() }
                }
                ToolbarItem(placement: .confirmationAction) {
                    Button(t("Apply")) {
                        SetupWizardStore.apply(recommended, to: settings)
                        dismiss()
                    }
                }
            }
        }
    }

    private func optionRow(_ option: SetupWizardOption) -> some View {
        let isSelected = answers.contains(option: option)
        return Button(action: { answers = answers.choose(option: option) }) {
            HStack(spacing: 8) {
                Image(systemName: isSelected ? "largecircle.fill.circle" : "circle")
                    .foregroundColor(isSelected ? .accentColor : .secondary)
                    .accessibilityHidden(true)
                Text(t(option.text))
                    .foregroundColor(.primary)
                Spacer()
            }
            .padding(.vertical, 6)
            .contentShape(Rectangle())
        }
        .buttonStyle(.plain)
        .accessibilityAddTraits(isSelected ? .isSelected : [])
    }
}

private enum SetupWizardStore {
    private static let defaults = SettingsView.appGroupDefaults

    static func read() -> SetupWizardSettings {
        SetupWizardSettings(
            sixSectionDial: defaults.bool(forKey: "six_section_dial"),
            inputMode: defaults.string(forKey: "input_mode") ?? "instant",
            leftHandedMode: defaults.bool(forKey: "left_handed_mode"),
            colorblindMode: defaults.bool(forKey: "colorblind_mode"),
            colorPalette: defaults.string(forKey: "color_palette") ?? "okabe_ito",
            labelSize: TextSizePreset.companion.fromKey(key: defaults.string(forKey: "label_size")),
            previewSize: TextSizePreset.companion.fromKey(key: defaults.string(forKey: "preview_size")),
            highEmphasisPreview: defaults.bool(forKey: "high_emphasis_preview"),
            // iOS has no setting for the dead zone or the Y axis
            controller: nil
        )
    }

    /// Stores the settings of the summary, and no other one. The settings screens and the keyboard follow the stored values.
    static func apply(_ recommended: SetupWizardSettings, to settings: SetupWizardSettings) {
        for change in SetupWizard.shared.changes(settings: settings, recommended: recommended) {
            switch change.setting {
            case .dialMode: defaults.set(recommended.sixSectionDial, forKey: "six_section_dial")
            case .inputMode: defaults.set(recommended.inputMode, forKey: "input_mode")
            case .leftHandedMode: defaults.set(recommended.leftHandedMode, forKey: "left_handed_mode")
            case .colorblindMode: defaults.set(recommended.colorblindMode, forKey: "colorblind_mode")
            case .colorPalette: defaults.set(recommended.colorPalette, forKey: "color_palette")
            case .labelSize: defaults.set(recommended.labelSize.key, forKey: "label_size")
            case .previewSize: defaults.set(recommended.previewSize.key, forKey: "preview_size")
            case .highEmphasisPreview: defaults.set(recommended.highEmphasisPreview, forKey: "high_emphasis_preview")
            default: assertionFailure("No iOS setting for \(change.setting)")
            }
        }
    }
}

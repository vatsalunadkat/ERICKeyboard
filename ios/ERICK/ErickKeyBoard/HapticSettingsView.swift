import SwiftUI
import SharedKeyboard

/// "Customize Haptics": opens and closes one row of strengths for each type of action.
struct HapticSettingsView: View {
    let languageKey: String

    @State private var isExpanded = false
    @State private var player = HapticPlayer()

    var body: some View {
        DisclosureGroup(isExpanded: $isExpanded) {
            VStack(alignment: .leading, spacing: 8) {
                ForEach(HapticType.entries, id: \.preferenceKey) { type in
                    HapticLevelRow(type: type, languageKey: languageKey, player: player)
                }
                Button(erickText("Reset to Defaults", languageKey: languageKey), action: reset)
                    .font(.subheadline)
                    .padding(.vertical, 6)
            }
            .frame(maxWidth: .infinity, alignment: .leading)
            .padding(.top, 8)
        } label: {
            Text(erickText("Customize Haptics", languageKey: languageKey))
                .foregroundColor(.primary)
        }
        .padding(.horizontal, 12).padding(.vertical, 4)
        .onChange(of: isExpanded) { _, expanded in
            // Before the first preview, which would start late otherwise
            if expanded { player.prepare() }
        }
    }

    private func reset() {
        for type in HapticType.entries {
            SettingsView.appGroupDefaults.removeObject(forKey: type.preferenceKey)
        }
    }
}

private struct HapticLevelRow: View {
    let type: HapticType
    let languageKey: String
    let player: HapticPlayer
    @AppStorage private var levelKey: String

    init(type: HapticType, languageKey: String, player: HapticPlayer) {
        self.type = type
        self.languageKey = languageKey
        self.player = player
        _levelKey = AppStorage(wrappedValue: type.defaultLevel.key, type.preferenceKey, store: SettingsView.appGroupDefaults)
    }

    var body: some View {
        VStack(alignment: .leading, spacing: 4) {
            Text(typeLabel).font(.subheadline)
            HStack(spacing: 4) {
                ForEach(HapticLevel.entries, id: \.key) { level in
                    choice(level)
                }
            }
        }
    }

    private var typeLabel: String { erickText(type.textKey, languageKey: languageKey) }

    private func choice(_ level: HapticLevel) -> some View {
        let isSelected = type.levelForKey(key: levelKey) == level
        let label = erickText(level.textKey, languageKey: languageKey)
        return Button {
            levelKey = level.key
            player.play(type: type, level: level)
        } label: {
            Text(label)
                .font(.caption)
                .fontWeight(isSelected ? .semibold : .regular)
                .lineLimit(1)
                .minimumScaleFactor(0.6)
                .foregroundColor(isSelected ? .white : .primary)
                .padding(.horizontal, 2)
                .frame(maxWidth: .infinity, minHeight: 44)
                .background(isSelected ? Color.accentColor : Color(UIColor.tertiarySystemFill))
                .cornerRadius(8)
        }
        .buttonStyle(.plain)
        .accessibilityLabel("\(typeLabel): \(label)")
        .accessibilityAddTraits(isSelected ? .isSelected : [])
    }
}

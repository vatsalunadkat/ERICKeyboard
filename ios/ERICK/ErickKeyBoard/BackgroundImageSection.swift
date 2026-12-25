import SwiftUI
import SharedKeyboard

/// The settings of the photo behind the keyboard, in the Appearance section of the keyboard's own settings.
/// Only the app can choose a photo and blur it, because a keyboard gets little memory.
struct BackgroundImageSection: View {
    let languageKey: String
    var onChanged: () -> Void

    @AppStorage(BackgroundImageStore.versionKey, store: SettingsView.appGroupDefaults) private var version: Int = 0
    @AppStorage(BackgroundImageStore.overlayPercentKey, store: SettingsView.appGroupDefaults) private var overlayPercent: Int = Int(KeyboardBackground.shared.DEFAULT_OVERLAY_PERCENT)
    @AppStorage(BackgroundImageStore.overlayStyleKey, store: SettingsView.appGroupDefaults) private var overlayStyle: String = KeyboardBackground.shared.OVERLAY_AUTO

    var body: some View {
        VStack(alignment: .leading, spacing: 8) {
            Text(t("Background Image")).font(.subheadline).fontWeight(.medium)
            Text(t("Choose the image in the settings of the ERICK app."))
                .font(.caption)
                .foregroundColor(.secondary)

            if BackgroundImageStore.hasPhoto(version: version) {
                SaveOnReleaseSlider(
                    title: t("Overlay Opacity"),
                    value: BackgroundImageStore.overlayPercent(stored: overlayPercent),
                    range: Int(KeyboardBackground.shared.MIN_OVERLAY_PERCENT)...Int(KeyboardBackground.shared.MAX_OVERLAY_PERCENT),
                    step: Int(KeyboardBackground.shared.OVERLAY_STEP_PERCENT),
                    valueText: { "\($0)%" },
                    onSave: { percent in
                        overlayPercent = percent
                        return true
                    }
                )
                if BackgroundImageStore.isHardToRead(storedOverlayPercent: overlayPercent) {
                    Text(t("Text can be hard to read when the overlay is below 20%."))
                        .font(.caption)
                        .foregroundColor(.red)
                }

                Text(t("Overlay Style"))
                Picker(t("Overlay Style"), selection: Binding(
                    get: { KeyboardBackground.shared.overlayStyle(stored: overlayStyle) },
                    set: { overlayStyle = $0 }
                )) {
                    Text(t("Auto")).tag(KeyboardBackground.shared.OVERLAY_AUTO)
                    Text(t("Dark")).tag(KeyboardBackground.shared.OVERLAY_DARK)
                    Text(t("Light")).tag(KeyboardBackground.shared.OVERLAY_LIGHT)
                }
                .pickerStyle(.segmented)

                Button(t("Remove Image"), role: .destructive, action: BackgroundImageStore.remove)
                    .padding(.vertical, 4)
            }
        }
        .frame(maxWidth: .infinity, alignment: .leading)
        .padding(.horizontal, 12)
        .onChange(of: version) { onChanged() }
        .onChange(of: overlayPercent) { onChanged() }
        .onChange(of: overlayStyle) { onChanged() }
        .onChange(of: BackgroundImageStore.isHardToRead(storedOverlayPercent: overlayPercent)) { _, isHardToRead in
            if isHardToRead {
                AccessibilityNotification.Announcement(t("Text can be hard to read when the overlay is below 20%.")).post()
            }
        }
    }

    private func t(_ english: String) -> String {
        erickText(english, languageKey: languageKey)
    }
}

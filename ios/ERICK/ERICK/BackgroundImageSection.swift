import PhotosUI
import SwiftUI
import SharedKeyboard

/// The rows for the photo behind the keyboard, in the Appearance section of the app's settings.
struct BackgroundImageSection: View {
    let languageKey: String
    let isDarkTheme: Bool

    @AppStorage(BackgroundImageStore.versionKey, store: SettingsView.appGroupDefaults) private var version: Int = 0
    @AppStorage(BackgroundImageStore.overlayPercentKey, store: SettingsView.appGroupDefaults) private var overlayPercent: Int = Int(KeyboardBackground.shared.DEFAULT_OVERLAY_PERCENT)
    @AppStorage(BackgroundImageStore.overlayStyleKey, store: SettingsView.appGroupDefaults) private var overlayStyle: String = KeyboardBackground.shared.OVERLAY_AUTO
    @AppStorage(BackgroundImageStore.blurKey, store: SettingsView.appGroupDefaults) private var blur: Int = Int(KeyboardBackground.shared.DEFAULT_BLUR)

    @State private var pickedItem: PhotosPickerItem?
    @State private var photo: UIImage?
    @State private var isStoring = false
    @State private var hasFailed = false

    var body: some View {
        VStack(alignment: .leading, spacing: 4) {
            Text(t("Background Image"))
            Text(t("ERICK keeps a small copy of the photo on this device. It cannot see your other photos."))
                .font(.caption)
                .foregroundColor(.secondary)
        }
        // On one row only: a modifier on the whole body would run once for each row of the form
        .task(id: version) {
            // Nil also when the file is gone, as after a restore from a backup, which does not contain the photo
            photo = BackgroundImageStore.loadShownPhoto()
        }
        .onChange(of: pickedItem) { _, item in
            guard let item else { return }
            pickedItem = nil
            Task { await store(item) }
        }

        if let photo {
            thumbnail(of: photo)
        }

        PhotosPicker(selection: $pickedItem, matching: .images) {
            Text(t("Choose Image"))
        }
        .disabled(isStoring)

        if hasFailed {
            Text(t("ERICK could not use this photo. Nothing has changed."))
                .font(.caption)
                .foregroundColor(.red)
        }

        if photo != nil {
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
            if KeyboardBackground.shared.isHardToRead(overlayPercent: Int32(BackgroundImageStore.overlayPercent(stored: overlayPercent))) {
                Text(t("Text can be hard to read when the overlay is below 20%."))
                    .font(.caption)
                    .foregroundColor(.red)
            }

            Picker(t("Overlay Style"), selection: Binding(
                get: { KeyboardBackground.shared.overlayStyle(stored: overlayStyle) },
                set: { overlayStyle = $0 }
            )) {
                Text(t("Auto")).tag(KeyboardBackground.shared.OVERLAY_AUTO)
                Text(t("Dark")).tag(KeyboardBackground.shared.OVERLAY_DARK)
                Text(t("Light")).tag(KeyboardBackground.shared.OVERLAY_LIGHT)
            }
            .pickerStyle(.menu)

            SaveOnReleaseSlider(
                title: t("Blur"),
                value: BackgroundImageStore.blur(stored: blur),
                range: Int(KeyboardBackground.shared.MIN_BLUR)...Int(KeyboardBackground.shared.MAX_BLUR),
                step: 1,
                valueText: { "\($0)" },
                onSave: { await BackgroundPhotoImporter.shared.setBlur($0) }
            )

            Button(t("Remove Image"), role: .destructive) {
                hasFailed = false
                Task { await BackgroundPhotoImporter.shared.remove() }
            }
            .disabled(isStoring)
        }
    }

    private func t(_ english: String) -> String {
        erickText(english, languageKey: languageKey)
    }

    private func store(_ item: PhotosPickerItem) async {
        isStoring = true
        hasFailed = false
        if let data = try? await item.loadTransferable(type: Data.self) {
            hasFailed = !(await BackgroundPhotoImporter.shared.setPhoto(from: data))
        } else {
            hasFailed = true
        }
        isStoring = false
        if hasFailed {
            AccessibilityNotification.Announcement(t("ERICK could not use this photo. Nothing has changed.")).post()
        }
    }

    private func thumbnail(of photo: UIImage) -> some View {
        Color.clear
            // About the shape of the keyboard on a phone
            .frame(width: 160, height: 120)
            .overlay(Image(uiImage: photo).resizable().scaledToFill())
            .overlay(BackgroundImageStore.overlayColor(percent: overlayPercent, style: overlayStyle, isDarkTheme: isDarkTheme))
            .clipShape(RoundedRectangle(cornerRadius: 8))
            .accessibilityElement(children: .ignore)
            .accessibilityLabel(t("Background image preview"))
            .accessibilityAddTraits(.isImage)
    }
}

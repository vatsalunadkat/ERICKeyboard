import Combine
import PhotosUI
import SwiftUI
import SharedKeyboard

/// The photo that the settings show, and the choice of a new one.
@MainActor
final class BackgroundImageModel: ObservableObject {
    @Published var pickedItem: PhotosPickerItem?
    @Published var photo: UIImage?
    @Published var isStoring = false
    @Published var hasFailed = false

    func store(_ item: PhotosPickerItem) async {
        isStoring = true
        hasFailed = false
        if let data = try? await item.loadTransferable(type: Data.self) {
            hasFailed = !(await BackgroundPhotoImporter.shared.setPhoto(from: data))
        } else {
            hasFailed = true
        }
        isStoring = false
    }

    func remove() {
        hasFailed = false
        Task { await BackgroundPhotoImporter.shared.remove() }
    }
}

/// Follows the changes for the rows below. It belongs on the whole form, because a form drops the rows that the user
/// scrolls away, and a dropped row misses a picked photo or a removed one.
struct BackgroundImageUpdates: ViewModifier {
    @ObservedObject var model: BackgroundImageModel
    let languageKey: String

    @AppStorage(BackgroundImageStore.versionKey, store: SettingsView.appGroupDefaults) private var version: Int = 0
    @AppStorage(BackgroundImageStore.overlayPercentKey, store: SettingsView.appGroupDefaults) private var overlayPercent: Int = Int(KeyboardBackground.shared.DEFAULT_OVERLAY_PERCENT)

    func body(content: Content) -> some View {
        content
            .task { await BackgroundPhotoImporter.shared.deleteUnusedCopies() }
            .task(id: version) {
                // Nil also when the file is gone, as after a restore from a backup, which does not contain the photo
                model.photo = BackgroundImageStore.loadShownPhoto(version: version)
            }
            .onChange(of: model.pickedItem) { _, item in
                guard let item else { return }
                model.pickedItem = nil
                Task {
                    await model.store(item)
                    if model.hasFailed { announce("ERICK could not use this photo. Nothing has changed.") }
                }
            }
            .onChange(of: BackgroundImageStore.isHardToRead(storedOverlayPercent: overlayPercent)) { _, isHardToRead in
                if isHardToRead { announce("Text can be hard to read when the overlay is below 20%.") }
            }
    }

    private func announce(_ english: String) {
        AccessibilityNotification.Announcement(erickText(english, languageKey: languageKey)).post()
    }
}

/// The rows for the photo behind the keyboard, in the Appearance section of the app's settings.
struct BackgroundImageSection: View {
    @ObservedObject var model: BackgroundImageModel
    let languageKey: String
    let isDarkTheme: Bool

    @AppStorage(BackgroundImageStore.overlayPercentKey, store: SettingsView.appGroupDefaults) private var overlayPercent: Int = Int(KeyboardBackground.shared.DEFAULT_OVERLAY_PERCENT)
    @AppStorage(BackgroundImageStore.overlayStyleKey, store: SettingsView.appGroupDefaults) private var overlayStyle: String = KeyboardBackground.shared.OVERLAY_AUTO
    @AppStorage(BackgroundImageStore.blurKey, store: SettingsView.appGroupDefaults) private var blur: Int = Int(KeyboardBackground.shared.DEFAULT_BLUR)

    var body: some View {
        VStack(alignment: .leading, spacing: 4) {
            Text(t("Background Image"))
            Text(t("ERICK keeps a small copy of the photo on this device. It cannot see your other photos."))
                .font(.caption)
                .foregroundColor(.secondary)
        }

        if let photo = model.photo {
            thumbnail(of: photo)
        }

        PhotosPicker(selection: $model.pickedItem, matching: .images) {
            Text(t("Choose Image"))
        }
        .disabled(model.isStoring)

        if model.hasFailed {
            Text(t("ERICK could not use this photo. Nothing has changed."))
                .font(.caption)
                .foregroundColor(.red)
        }

        if model.photo != nil {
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

            Button(t("Remove Image"), role: .destructive, action: model.remove)
                .disabled(model.isStoring)
        }
    }

    private func t(_ english: String) -> String {
        erickText(english, languageKey: languageKey)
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

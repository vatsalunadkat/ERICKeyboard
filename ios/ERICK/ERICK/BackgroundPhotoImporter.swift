import CoreImage
import ImageIO
import UIKit
import SharedKeyboard

/// Makes the stored copies of the photo behind the keyboard: one without a blur, and the one the keyboard shows.
/// It is an actor, so it works away from the main thread and finishes one change before the next.
actor BackgroundPhotoImporter {
    static let shared = BackgroundPhotoImporter()

    // No color management, so the blur mixes the same values as the one on Android
    private let blurContext = CIContext(options: [.workingColorSpace: NSNull()])
    private let jpegQuality: CGFloat = 0.9

    /// Stores a small copy of the photo, or returns false and changes nothing when that does not work.
    func setPhoto(from data: Data) -> Bool {
        let storedBlur = BackgroundImageStore.defaults.object(forKey: BackgroundImageStore.blurKey) as? Int
        let blur = BackgroundImageStore.blur(stored: storedBlur)
        return storeNewVersion(blur: blur) { folder in
            guard let photo = readPhoto(data) else { throw CocoaError(.fileReadCorruptFile) }
            try write(photo, to: originalFile(in: folder))
            return photo
        }
    }

    /// Makes the shown copy again from the one without a blur, or returns false and changes nothing.
    func setBlur(_ blur: Int) -> Bool {
        storeNewVersion(blur: blur) { folder in
            guard let currentFolder = BackgroundImageStore.folder(version: BackgroundImageStore.version),
                  let photo = UIImage(contentsOfFile: originalFile(in: currentFolder).path) else {
                throw CocoaError(.fileReadCorruptFile)
            }
            try FileManager.default.copyItem(at: originalFile(in: currentFolder), to: originalFile(in: folder))
            return photo
        }
    }

    func remove() {
        BackgroundImageStore.remove()
    }

    /// Deletes what an interrupted change has left behind.
    func deleteUnusedCopies() {
        deleteFolders(except: BackgroundImageStore.version)
    }

    /// Writes both copies into a folder of their own. The version in the settings is the one step that makes the
    /// change, so the photo of before stays complete until then. `writeOriginal` returns the photo without a blur.
    private func storeNewVersion(blur: Int, writeOriginal: (URL) throws -> UIImage) -> Bool {
        // Never the number of an earlier photo: a keyboard that missed the change must still see a new one
        let newVersion = max(Int(Date().timeIntervalSince1970 * 1000), BackgroundImageStore.version + 1)
        guard let folder = BackgroundImageStore.folder(version: newVersion),
              let shownFile = BackgroundImageStore.shownFile(version: newVersion) else { return false }
        do {
            try makeFolder(folder)
            guard let shown = blurred(try writeOriginal(folder), blur: blur) else { throw CocoaError(.fileWriteUnknown) }
            try write(shown, to: shownFile)
        } catch {
            try? FileManager.default.removeItem(at: folder)
            return false
        }
        BackgroundImageStore.defaults.set(blur, forKey: BackgroundImageStore.blurKey)
        BackgroundImageStore.defaults.set(newVersion, forKey: BackgroundImageStore.versionKey)
        deleteFolders(except: newVersion)
        return true
    }

    private func originalFile(in folder: URL) -> URL { folder.appendingPathComponent("original.jpg") }

    private func deleteFolders(except version: Int) {
        guard let rootFolder = BackgroundImageStore.rootFolder,
              let names = try? FileManager.default.contentsOfDirectory(atPath: rootFolder.path) else { return }
        for name in names where name != String(version) {
            try? FileManager.default.removeItem(at: rootFolder.appendingPathComponent(name))
        }
    }

    /// Reads the photo at a reduced size and turns it the right way up.
    private func readPhoto(_ data: Data) -> UIImage? {
        let sourceOptions = [kCGImageSourceShouldCache: false] as CFDictionary
        guard let source = CGImageSourceCreateWithData(data as CFData, sourceOptions) else { return nil }
        let index = CGImageSourceGetPrimaryImageIndex(source)
        guard let properties = CGImageSourceCopyPropertiesAtIndex(source, index, sourceOptions) as? [CFString: Any],
              let width = properties[kCGImagePropertyPixelWidth] as? Int, width > 0,
              let height = properties[kCGImagePropertyPixelHeight] as? Int, height > 0 else { return nil }

        let size = storedSize(width: width, height: height)
        let options = [
            kCGImageSourceCreateThumbnailFromImageAlways: true,
            kCGImageSourceCreateThumbnailWithTransform: true,
            kCGImageSourceThumbnailMaxPixelSize: max(size.width, size.height)
        ] as CFDictionary
        guard let photo = CGImageSourceCreateThumbnailAtIndex(source, index, options) else { return nil }
        return redraw(photo)
    }

    /// Draws the photo on a new black picture, so that nothing but its pixels is left, also no transparency.
    private func redraw(_ photo: CGImage) -> UIImage {
        let bounds = CGRect(origin: .zero, size: storedSize(width: photo.width, height: photo.height))
        let format = UIGraphicsImageRendererFormat()
        format.scale = 1
        format.opaque = true
        format.preferredRange = .standard
        return UIGraphicsImageRenderer(bounds: bounds, format: format).image { context in
            UIColor.black.setFill()
            context.fill(bounds)
            UIImage(cgImage: photo).draw(in: bounds)
        }
    }

    private func storedSize(width: Int, height: Int) -> CGSize {
        let size = KeyboardBackground.shared.storedSize(width: Int32(clamping: width), height: Int32(clamping: height))
        return CGSize(width: Int(size.width), height: Int(size.height))
    }

    private func blurred(_ photo: UIImage, blur: Int) -> UIImage? {
        guard let source = photo.cgImage else { return nil }
        let size = PhotoSize(width: Int32(source.width), height: Int32(source.height))
        let sigma = Double(KeyboardBackground.shared.blurSigma(blur: Int32(clamping: blur), size: size))
        guard sigma > 0 else { return photo }

        let image = CIImage(cgImage: source)
        // The pixels at the edges repeat outward, or the blur would mix in the empty space around the photo
        let blurredImage = image.clampedToExtent().applyingGaussianBlur(sigma: sigma).cropped(to: image.extent)
        return blurContext.createCGImage(
            blurredImage, from: image.extent, format: .RGBA8, colorSpace: CGColorSpace(name: CGColorSpace.sRGB)
        ).map { UIImage(cgImage: $0) }
    }

    /// The folder of all versions stays out of the backup, so the copies never leave the device.
    private func makeFolder(_ folder: URL) throws {
        try FileManager.default.createDirectory(at: folder, withIntermediateDirectories: true)
        var values = URLResourceValues()
        values.isExcludedFromBackup = true
        var rootFolder = folder.deletingLastPathComponent()
        try rootFolder.setResourceValues(values)
    }

    private func write(_ photo: UIImage, to file: URL) throws {
        guard let data = photo.jpegData(compressionQuality: jpegQuality) else { throw CocoaError(.fileWriteUnknown) }
        try data.write(to: file)
    }
}

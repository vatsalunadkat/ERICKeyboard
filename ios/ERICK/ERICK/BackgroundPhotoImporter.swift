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
        return store(blur: BackgroundImageStore.blur(stored: storedBlur), isNewPhoto: true) { readPhoto(data) }
    }

    /// Makes the shown copy again from the one without a blur, or returns false and changes nothing.
    func setBlur(_ blur: Int) -> Bool {
        store(blur: blur, isNewPhoto: false) { originalFile.flatMap { UIImage(contentsOfFile: $0.path) } }
    }

    func remove() {
        BackgroundImageStore.remove()
    }

    private var originalFile: URL? { BackgroundImageStore.folder?.appendingPathComponent("original.jpg") }

    private func store(blur: Int, isNewPhoto: Bool, readPhoto: () -> UIImage?) -> Bool {
        guard let originalFile, let shownFile = BackgroundImageStore.shownFile,
              let photo = readPhoto(), let shown = blurred(photo, blur: blur) else { return false }
        do {
            try makeFolder()
            let newOriginal = isNewPhoto ? try writeTemporaryFile(for: originalFile, photo) : nil
            let newShown = try writeTemporaryFile(for: shownFile, shown)
            if let newOriginal { try replace(originalFile, with: newOriginal) }
            try replace(shownFile, with: newShown)
        } catch {
            return false
        }
        BackgroundImageStore.defaults.set(blur, forKey: BackgroundImageStore.blurKey)
        // Never the number of an earlier photo: a keyboard that missed the change must still see a new one
        BackgroundImageStore.defaults.set(Int(Date().timeIntervalSince1970 * 1000), forKey: BackgroundImageStore.versionKey)
        return true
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

    /// The folder stays out of the backup, so the copies never leave the device.
    private func makeFolder() throws {
        guard var folder = BackgroundImageStore.folder else { throw CocoaError(.fileNoSuchFile) }
        try FileManager.default.createDirectory(at: folder, withIntermediateDirectories: true)
        var values = URLResourceValues()
        values.isExcludedFromBackup = true
        try folder.setResourceValues(values)
    }

    // A keyboard that opens during a change must never read half a file, so a file is complete before it gets its name
    private func writeTemporaryFile(for file: URL, _ photo: UIImage) throws -> URL {
        guard let data = photo.jpegData(compressionQuality: jpegQuality) else { throw CocoaError(.fileWriteUnknown) }
        let temporaryFile = file.appendingPathExtension("tmp")
        try data.write(to: temporaryFile)
        return temporaryFile
    }

    private func replace(_ file: URL, with newFile: URL) throws {
        guard rename(newFile.path, file.path) == 0 else { throw CocoaError(.fileWriteUnknown) }
    }
}

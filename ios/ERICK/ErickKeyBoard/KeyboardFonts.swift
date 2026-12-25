import SwiftUI
import UIKit
import SharedKeyboard

/// The fonts of the keyboard as `UIFont`, to measure a text before it is drawn.
enum KeyboardFonts {
    /// The PostScript name of OpenDyslexic. The first read registers the font file, because iOS does not find it before.
    static let openDyslexic: String = {
        if let url = Bundle.main.url(forResource: "OpenDyslexic-Regular", withExtension: "otf") {
            CTFontManagerRegisterFontsForURL(url as CFURL, .process, nil)
        }
        return "OpenDyslexic-Regular"
    }()

    static func uiFont(preference: String, size: CGFloat, weight: UIFont.Weight = .bold) -> UIFont {
        let names = ["verdana": "Verdana", "georgia": "Georgia", "opendyslexic": openDyslexic]
        // SwiftUI scales a custom font with the system text size, and a system font of a fixed size not
        if let name = names[preference],
           let font = UIFont(name: name, size: UIFontMetrics.default.scaledValue(for: size)) {
            guard let bold = font.fontDescriptor.withSymbolicTraits(.traitBold) else { return font }
            return UIFont(descriptor: bold, size: 0)
        }
        let system = UIFont.systemFont(ofSize: size, weight: weight)
        guard let rounded = system.fontDescriptor.withDesign(.rounded) else { return system }
        return UIFont(descriptor: rounded, size: 0)
    }

    /// How many times higher a line of this font is than its letters need: 1, but 1.4 in OpenDyslexic, which has much
    /// empty space above its letters. A label that must fit in a small height can use that space, and stays readable.
    static func spareLineHeight(preference: String) -> CGFloat {
        preference == "opendyslexic" ? 1.4 : 1
    }

    /// The part of a line at this size that its letters do not need.
    static func spareHeight(preference: String, size: CGFloat) -> CGFloat {
        uiFont(preference: preference, size: size).lineHeight * (1 - 1 / spareLineHeight(preference: preference))
    }

    static func width(of text: String, font: UIFont) -> CGFloat {
        (text as NSString).size(withAttributes: [.font: font]).width
    }

    /// The highest and the lowest point of the drawn text, measured down from the center of its line.
    static func inkRange(of text: String, font: UIFont) -> (top: CGFloat, bottom: CGFloat) {
        let line = CTLineCreateWithAttributedString(NSAttributedString(string: text, attributes: [.font: font]))
        let bounds = CTLineGetBoundsWithOptions(line, .useGlyphPathBounds)
        let middleY = (font.ascender + font.descender) / 2
        return (middleY - bounds.maxY, middleY - bounds.minY)
    }

    /// The edge of the drawn text, measured from the center of its line. SwiftUI puts this center on the position.
    static func outline(of text: String, font: UIFont) -> [LabelPoint] {
        let line = CTLineCreateWithAttributedString(NSAttributedString(string: text, attributes: [.font: font]))
        let middleX = width(of: text, font: font) / 2
        let middleY = (font.ascender + font.descender) / 2
        var points: [LabelPoint] = []

        for run in CTLineGetGlyphRuns(line) as? [CTRun] ?? [] {
            let count = CTRunGetGlyphCount(run)
            var glyphs = [CGGlyph](repeating: 0, count: count)
            var positions = [CGPoint](repeating: .zero, count: count)
            CTRunGetGlyphs(run, CFRange(), &glyphs)
            CTRunGetPositions(run, CFRange(), &positions)
            // A character that the font does not have comes from another font
            let attributes = CTRunGetAttributes(run) as NSDictionary
            guard let runFont = attributes[kCTFontAttributeName] else { continue }
            for index in 0..<count {
                guard let path = CTFontCreatePathForGlyph(runFont as! CTFont, glyphs[index], nil) else { continue }
                for point in path.edgePoints {
                    // Core Text measures from the baseline, upward
                    points.append(LabelPoint(
                        x: Float(positions[index].x + point.x - middleX),
                        y: Float(middleY - positions[index].y - point.y)
                    ))
                }
            }
        }
        return points
    }
}

private extension CGPath {
    /// Points along the whole path, also between the ends of its lines and curves.
    var edgePoints: [CGPoint] {
        var points: [CGPoint] = []
        var start = CGPoint.zero
        let steps: [CGFloat] = [0.25, 0.5, 0.75, 1]
        applyWithBlock { element in
            let ends = element.pointee.points
            switch element.pointee.type {
            case .moveToPoint:
                points.append(ends[0])
                start = ends[0]
            case .addLineToPoint:
                points += steps.map { CGPoint(x: start.x + (ends[0].x - start.x) * $0, y: start.y + (ends[0].y - start.y) * $0) }
                start = ends[0]
            case .addQuadCurveToPoint:
                points += steps.map { t in
                    let u = 1 - t
                    return CGPoint(
                        x: u * u * start.x + 2 * u * t * ends[0].x + t * t * ends[1].x,
                        y: u * u * start.y + 2 * u * t * ends[0].y + t * t * ends[1].y
                    )
                }
                start = ends[1]
            case .addCurveToPoint:
                points += steps.map { t in
                    let u = 1 - t
                    let a = u * u * u, b = 3 * u * u * t, c = 3 * u * t * t, d = t * t * t
                    return CGPoint(
                        x: a * start.x + b * ends[0].x + c * ends[1].x + d * ends[2].x,
                        y: a * start.y + b * ends[0].y + c * ends[1].y + d * ends[2].y
                    )
                }
                start = ends[2]
            default:
                break
            }
        }
        return points
    }
}

import SwiftUI
import SharedKeyboard

/// The phrase wheel of gamer mode. It fills the dial area, and the shared state machine owns its fields.
struct GamerWheelView: View {
    let wheel: GamerWheelState
    let isDarkMode: Bool
    let isPureBlack: Bool
    let fontPreference: String
    /// The position starts at the center of the wheel, in the same unit as for the dials.
    var onTouch: (Float, Float, GamerTouch) -> Void
    /// VoiceOver chose a field.
    var onFieldChosen: (Direction) -> Void

    @GestureState private var isTouched = false
    @State private var labels = GamerPageLabels()

    var body: some View {
        GeometryReader { geometry in
            let pageLabels = labels.fitted(to: geometry.size, fields: wheel.fields, fontPreference: fontPreference)
            ZStack {
                ForEach(Array(wheel.fields.enumerated()), id: \.offset) { index, field in
                    fieldView(
                        field,
                        geometry: GamerFieldGeometry(centerDegrees: Int(field.centerDegrees), area: geometry.size),
                        label: pageLabels[index]
                    )
                }
            }
            .frame(width: geometry.size.width, height: geometry.size.height)
            .contentShape(Rectangle())
            .gesture(
                DragGesture(minimumDistance: 0)
                    .updating($isTouched) { _, isTouched, _ in isTouched = true }
                    .onChanged { value in
                        onTouch(
                            Float(value.location.x - geometry.size.width / 2),
                            Float(value.location.y - geometry.size.height / 2),
                            .downOrMove
                        )
                    }
                    .onEnded { _ in onTouch(0, 0, .up) }
            )
            .accessibilityElement(children: .contain)
        }
        // The directions stay the same when the phone uses a right-to-left language
        .environment(\.layoutDirection, .leftToRight)
        // As for the backspace of the number pad: the system can cancel a touch without onEnded, and the cancel waits
        // for the next turn of the run loop, so that onEnded of a normal touch comes first
        .onChange(of: isTouched) { _, isTouched in
            if !isTouched { DispatchQueue.main.async { onTouch(0, 0, .cancel) } }
        }
    }

    @ViewBuilder
    private func fieldView(_ field: GamerField, geometry: GamerFieldGeometry, label: GamerLabel?) -> some View {
        // The highlight swaps light and dark and adds a ring, so it does not need a color
        let isHighlighted = wheel.highlighted == field.direction
        geometry.shape(inset: Self.halfGap)
            .fill(isHighlighted ? textColor : surfaceColor)
        if isHighlighted {
            geometry.shape(inset: Self.ringInset)
                .stroke(surfaceColor, lineWidth: Self.ringWidth)
        }
        if let label {
            VStack(spacing: 0) {
                ForEach(Array(label.lines.enumerated()), id: \.offset) { _, line in
                    Text(verbatim: line)
                        .font(Font(label.font as CTFont))
                        .fixedSize()
                        .frame(height: label.box.height / CGFloat(label.lines.count))
                }
            }
            .foregroundColor(isHighlighted ? surfaceColor : textColor)
            .frame(width: label.box.width, height: label.box.height)
            // Only the label is the element: a frame around the whole field would cover the next field too
            .accessibilityElement(children: .ignore)
            .accessibilityLabel(Text(verbatim: field.spokenName))
            .accessibilityAddTraits(.isButton)
            .accessibilityAction { onFieldChosen(field.direction) }
            .position(x: label.box.midX, y: label.box.midY)
        }
    }

    // The colors of the number pad
    private var textColor: Color { isDarkMode ? .white : Color(hex: "#1E1E1E") }
    private var surfaceColor: Color {
        isPureBlack ? AmoledColors.raised : isDarkMode ? Color(hex: "#323232").opacity(0.96) : Color.white.opacity(0.96)
    }

    private static let halfGap: CGFloat = 2
    private static let ringInset: CGFloat = 5.5
    private static let ringWidth: CGFloat = 3
}

private struct GamerLabel {
    let lines: [String]
    let font: UIFont
    let box: CGRect
}

/// The labels of the page on screen. It keeps them, because to find their size takes many measurements, and a
/// controller updates the keyboard 60 times a second.
private final class GamerPageLabels {
    /// The left and the right field have much more room, so without a limit "Back" would be the largest text on a page.
    private static let largestToSmallest: CGFloat = 1.3

    private var area = CGSize.zero
    private var fields: [GamerField] = []
    private var fontPreference = ""
    private var labels: [GamerLabel?] = []

    /// One label for each field, or nil where there is no room for one.
    func fitted(to area: CGSize, fields: [GamerField], fontPreference: String) -> [GamerLabel?] {
        if area == self.area && fields == self.fields && fontPreference == self.fontPreference { return labels }
        self.area = area
        self.fields = fields
        self.fontPreference = fontPreference

        func fit(_ field: GamerField, maxSize: CGFloat) -> GamerLabel? {
            GamerFieldGeometry(centerDegrees: Int(field.centerDegrees), area: area)
                .label(field.label, maxSize: maxSize, fontPreference: fontPreference)
        }
        let largest = fields.map { fit($0, maxSize: area.height) }
        let limit = (largest.compactMap { $0?.font.pointSize }.min() ?? 0) * Self.largestToSmallest
        labels = zip(fields, largest).map { field, label in
            guard let label, label.font.pointSize > limit else { return label }
            return fit(field, maxSize: limit)
        }
        return labels
    }
}

/// Where a field and its label are in the area of the wheel. The field goes 30 degrees to each side of its middle.
private struct GamerFieldGeometry {
    let centerDegrees: Int
    let area: CGSize

    /// The dead zone of the shared state machine, in the unit of a touch
    private static let centerRadius: CGFloat = 40
    private static let cornerRadius: CGFloat = 10
    private static let labelInset: CGFloat = 9
    private static let fitSteps = 10
    private static let sin30: CGFloat = 0.5
    private static let cos30: CGFloat = 0.75.squareRoot()

    private func point(degrees: Int, radius: CGFloat, from start: CGPoint) -> CGPoint {
        let radians = CGFloat(degrees) * .pi / 180
        return CGPoint(x: start.x + cos(radians) * radius, y: start.y + sin(radians) * radius)
    }

    func shape(inset: CGFloat) -> Path {
        guard area.width > 2 * inset, area.height > 2 * inset else { return Path() }
        let bounds = CGRect(origin: .zero, size: area).insetBy(dx: inset, dy: inset)
        let center = CGPoint(x: area.width / 2, y: area.height / 2)
        // A start that is this far out leaves the inset on both lines
        let start = point(degrees: centerDegrees, radius: inset / Self.sin30, from: center)
        // The two far corners are outside the area
        let reach = 2 * (area.width + area.height)
        let wedge = Path { path in
            path.move(to: start)
            path.addLine(to: point(degrees: centerDegrees - 30, radius: reach, from: start))
            path.addLine(to: point(degrees: centerDegrees + 30, radius: reach, from: start))
            path.closeSubpath()
        }
        let radius = Self.centerRadius + inset
        let hole = CGRect(x: center.x - radius, y: center.y - radius, width: 2 * radius, height: 2 * radius)
        return Path(roundedRect: bounds, cornerRadius: Self.cornerRadius)
            .intersection(wedge)
            .subtracting(Path(ellipseIn: hole))
    }

    /// The largest label up to `maxSize` that fits, on one line or on two. It breaks only at a space.
    func label(_ text: String, maxSize: CGFloat, fontPreference: String) -> GamerLabel? {
        let twoLines = text.indices.filter { text[$0] == " " }.map { space in
            [String(text[..<space]), String(text[text.index(after: space)...])]
        }
        var largest: GamerLabel?
        for lines in [[text]] + twoLines {
            if let label = label(lines, size: maxSize, fontPreference: fontPreference) { return label }
            // Another way to break the lines only counts when it is larger
            var fits = largest?.font.pointSize ?? 0
            var tooLarge = maxSize
            for _ in 0..<Self.fitSteps {
                let size = (fits + tooLarge) / 2
                if let label = label(lines, size: size, fontPreference: fontPreference) {
                    largest = label
                    fits = size
                } else {
                    tooLarge = size
                }
            }
        }
        return largest
    }

    private func label(_ lines: [String], size: CGFloat, fontPreference: String) -> GamerLabel? {
        guard size > 0 else { return nil }
        // KeyboardFonts makes a custom font larger with the system text size, and this one must keep its size
        let font = KeyboardFonts.uiFont(preference: fontPreference, size: size).withSize(size)
        let width = lines.map { KeyboardFonts.width(of: $0, font: font) }.max() ?? 0
        let height = font.lineHeight / KeyboardFonts.spareLineHeight(preference: fontPreference) * CGFloat(lines.count)
        let box = CGSize(width: width, height: height)
        guard let middle = middle(of: box) else { return nil }
        return GamerLabel(
            lines: lines,
            font: font,
            box: CGRect(x: middle.x - width / 2, y: middle.y - height / 2, width: width, height: height)
        )
    }

    /// The middle of a box with a label of this size, or nil when it does not fit in the field.
    private func middle(of box: CGSize) -> CGPoint? {
        // All measured outward from the center of the wheel, because the fields are mirror images of each other
        let outward = point(degrees: centerDegrees, radius: 1, from: .zero)
        let offset: CGPoint
        if centerDegrees % 180 == 0 {
            guard let x = sideMiddle(of: box) else { return nil }
            offset = CGPoint(x: x, y: 0)
        } else {
            // The field is widest at the edge of the area. A small label moves from there halfway to the center.
            guard var x = cornerMiddle(of: box, moved: 0) else { return nil }
            var moved: CGFloat = 0
            while cornerMiddle(of: box, moved: moved + 1) != nil { moved += 1 }
            moved /= 2
            x = cornerMiddle(of: box, moved: moved) ?? x
            offset = CGPoint(x: x, y: area.height / 2 - Self.labelInset - moved - box.height / 2)
        }
        return CGPoint(
            x: area.width / 2 + (outward.x < 0 ? -offset.x : offset.x),
            y: area.height / 2 + (outward.y < 0 ? -offset.y : offset.y)
        )
    }

    /// For the left and the right field: the box is in the middle of the height, so its two inner corners touch the lines.
    private func sideMiddle(of box: CGSize) -> CGFloat? {
        let end = area.width / 2 - Self.labelInset
        let start = max(
            Self.centerRadius + Self.labelInset,
            (Self.labelInset + box.height / 2 * Self.cos30) / Self.sin30
        )
        guard box.height <= area.height - 2 * Self.labelInset, start + box.width <= end else { return nil }
        return (start + end) / 2
    }

    /// For the four other fields: the box is `moved` points away from the upper or the lower edge.
    private func cornerMiddle(of box: CGSize, moved: CGFloat) -> CGFloat? {
        let inner = area.height / 2 - Self.labelInset - moved - box.height
        guard inner > 0 else { return nil }
        let hole = Self.centerRadius + Self.labelInset
        let start = max(Self.labelInset, max(0, hole * hole - inner * inner).squareRoot())
        let end = min(area.width / 2 - Self.labelInset, (inner * Self.cos30 - Self.labelInset) / Self.sin30)
        guard start + box.width <= end else { return nil }
        return (start + end) / 2
    }
}

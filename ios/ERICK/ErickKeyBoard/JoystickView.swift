import SwiftUI
import SharedKeyboard

enum WheelDirection: CaseIterable {
    case none
    case n
    case ne
    case e
    case se
    case s
    case sw
    case w
    case nw

    static let orderedDirections: [WheelDirection] = [.n, .ne, .e, .se, .s, .sw, .w, .nw]
    static let orderedDirections6: [WheelDirection] = [.n, .ne, .se, .s, .sw, .nw]

    var centerAngleDegrees: Double {
        switch self {
        case .n: return -90
        case .ne: return -45
        case .e: return 0
        case .se: return 45
        case .s: return 90
        case .sw: return 135
        case .w: return 180
        case .nw: return 225
        case .none: return 0
        }
    }

    /// Center angle for 6-section mode (60° sectors, rotated -30° so horizontal = Space/Backspace)
    var centerAngleDegrees6: Double {
        switch self {
        case .ne: return -60
        case .se: return 0
        case .s: return 60
        case .sw: return 120
        case .nw: return 180
        case .n: return 240
        case .e, .w, .none: return 0
        }
    }
}

enum WheelMode {
    case normal
    case shifted
    case capsLocked
    case symbols
    case symbolsShifted
    case emoji
    case numpad
    case gamer

    /// A panel, the emoji panel, the number pad or the phrase wheel, takes the place of the dials.
    var isPanel: Bool {
        self == .emoji || self == .numpad || self == .gamer
    }
}

private struct LeftWheelSection {
    let direction: WheelDirection
    let outer: [String]
    let middle: [String]
    let inner: [String]
}

enum LeftWheelSharedMapping {
    private static let keyboardLogic = KeyboardLogic()

    fileprivate static func sections(for mode: WheelMode, layout: LayoutType, customLayout: CustomLayout?, sixSection: Bool, language: KeyboardLanguage) -> [LeftWheelSection] {
        let keyboardMode = sharedMode(for: mode)
        keyboardLogic.dialSectionMode = sixSection ? .sixSection : .eightSection
        keyboardLogic.activeLanguage = language

        let dirs: [WheelDirection] = sixSection ? WheelDirection.orderedDirections6 : WheelDirection.orderedDirections
        let rightDirs: [WheelDirection] = sixSection ? WheelDirection.orderedDirections6 : WheelDirection.orderedDirections

        return dirs.map { leftDirection in
            let values = rightDirs.map { rightDirection in
                keyboardLogic.getChordResult(
                    leftDir: sharedDirection(for: leftDirection),
                    rightDir: sharedDirection(for: rightDirection),
                    mode: keyboardMode,
                    layout: layout,
                    customLayout: customLayout
                )
            }

            if sixSection {
                return LeftWheelSection(
                    direction: leftDirection,
                    outer: Array(values[0...2]),
                    middle: [],
                    inner: Array(values[3...5])
                )
            } else {
                return LeftWheelSection(
                    direction: leftDirection,
                    outer: Array(values[0...2]),
                    middle: Array(values[3...5]),
                    inner: Array(values[6...7])
                )
            }
        }
    }

    static func sharedDirection(for direction: WheelDirection) -> Direction {
        switch direction {
        case .none: return .none
        case .n: return .n
        case .ne: return .ne
        case .e: return .e
        case .se: return .se
        case .s: return .s
        case .sw: return .sw
        case .w: return .w
        case .nw: return .nw
        }
    }

    static func sharedMode(for mode: WheelMode) -> KeyboardMode {
        switch mode {
        case .normal: return .normal
        case .shifted: return .shifted
        case .capsLocked: return .capsLocked
        case .symbols: return .symbols
        case .symbolsShifted: return .symbolsShifted
        case .emoji: return .emoji
        case .numpad: return .numpad
        case .gamer: return .gamer
        }
    }
}

private struct RightWheelAction: Hashable {
    /// A soft hyphen (U+00AD) in it is a place where a line may end.
    let title: String
    let systemImage: String?
}

private enum RightWheelSharedMapping {
    private static let keyboardLogic = KeyboardLogic()

    static func action(for direction: WheelDirection, mode: WheelMode, sixSection: Bool, customLayout: CustomLayout?, language: KeyboardLanguage) -> RightWheelAction {
        keyboardLogic.dialSectionMode = sixSection ? .sixSection : .eightSection
        keyboardLogic.activeLanguage = language
        let sharedDirection = LeftWheelSharedMapping.sharedDirection(for: direction)
        let sharedMode = LeftWheelSharedMapping.sharedMode(for: mode)
        let result = keyboardLogic.getSingleSwipeResult(dir: sharedDirection, mode: sharedMode, customLayout: customLayout)
        return RightWheelAction(
            title: keyboardLogic.getSingleSwipeLabel(dir: sharedDirection, mode: sharedMode, customLayout: customLayout),
            systemImage: (result as? InputAction).flatMap { systemImage(for: $0) }
        )
    }

    private static func systemImage(for action: InputAction) -> String? {
        switch action {
        case .moveHome: return "arrow.up.to.line"
        case .moveEnd: return "arrow.down.to.line"
        case .enter: return "return"
        case .toggleShift: return "shift.fill"
        case .toggleCaps: return "capslock.fill"
        case .backspace: return "delete.left"
        default: return nil
        }
    }
}

struct JoystickView: View {
    var isRightSide: Bool
    var activeDirection: WheelDirection
    var keyboardMode: WheelMode
    var layoutType: LayoutType = .logical
    var sixSectionMode: Bool = false
    var keyboardLanguage: KeyboardLanguage = .english
    var colorPaletteKey: String = "default"
    var fontPreference: String = "system"
    var customLayout: CustomLayout? = nil
    /// Changes when the stored colors can have changed, because the key of the custom palette stays the same.
    var paletteRefreshToken: Int = 0
    var isPureBlack: Bool = false
    var labelSize: TextSizePreset = .default_
    var dialSize: DialSizePreset = .default_
    var highEmphasis: Bool = false
    var controllerStickNormalized: (x: Float, y: Float) = (0, 0)
    var onTouch: ((Float, Float, Bool, Bool) -> Void)?
    var onTouchCancelled: (() -> Void)?

    @State private var thumbOffset: CGSize = .zero
    // Goes back to false also when the system cancels the touch, which does not call onEnded
    @GestureState private var isTouched = false

    /// The white border, as a part of the diameter. Half of it is outside the wheel.
    static let borderRatio = CGFloat(DialRowFit.shared.BORDER_RATIO)

    var body: some View {
        GeometryReader { geometry in
            let diameter = min(geometry.size.width, geometry.size.height) * CGFloat(DialRowFit.shared.fill(dialSize: dialSize))
            let thumbDiameter = diameter * (isRightSide ? 0.24 : 0.26)
            let thumbRadius = thumbDiameter / 2
            let maxThumbDistance = (diameter / 2) - thumbRadius - (diameter * 0.035)
            let isControllerActive = abs(controllerStickNormalized.x) > 0.01 || abs(controllerStickNormalized.y) > 0.01
            let displayOffset: CGSize = isControllerActive
                ? CGSize(width: CGFloat(controllerStickNormalized.x) * maxThumbDistance, height: -CGFloat(controllerStickNormalized.y) * maxThumbDistance)
                : thumbOffset

            ZStack {
                if isRightSide {
                    RightWheelBackground(activeDirection: activeDirection, keyboardMode: keyboardMode, sixSectionMode: sixSectionMode, keyboardLanguage: keyboardLanguage, colorPaletteKey: colorPaletteKey, paletteRefreshToken: paletteRefreshToken, fontPreference: fontPreference, customLayout: customLayout, isPureBlack: isPureBlack, labelScale: CGFloat(labelSize.labelScale), highEmphasis: highEmphasis)
                } else {
                    LeftWheelBackground(activeDirection: activeDirection, keyboardMode: keyboardMode, layoutType: layoutType, sixSectionMode: sixSectionMode, keyboardLanguage: keyboardLanguage, colorPaletteKey: colorPaletteKey, paletteRefreshToken: paletteRefreshToken, fontPreference: fontPreference, customLayout: customLayout, isPureBlack: isPureBlack, labelScale: CGFloat(labelSize.labelScale), highEmphasis: highEmphasis)
                }

                ZStack {
                    Circle()
                        .fill(Color(hex: "#BDBDBD"))
                    Circle()
                        .fill(Color(hex: "#8E8E8E"))
                        .padding(thumbDiameter * 0.24)
                }
                .frame(width: thumbDiameter, height: thumbDiameter)
                .offset(displayOffset)
                .shadow(color: .black.opacity(0.18), radius: 5, y: 2)
            }
            .frame(width: diameter, height: diameter)
            .contentShape(Circle())
            .gesture(
                DragGesture(minimumDistance: 0)
                    .updating($isTouched) { _, isTouched, _ in isTouched = true }
                    .onChanged { value in
                        let center = diameter / 2
                        let rawDx = value.location.x - center
                        let rawDy = value.location.y - center
                        let distance = sqrt((rawDx * rawDx) + (rawDy * rawDy))

                        var clampedDx = rawDx
                        var clampedDy = rawDy

                        if distance > maxThumbDistance {
                            let ratio = maxThumbDistance / distance
                            clampedDx *= ratio
                            clampedDy *= ratio
                        }

                        thumbOffset = CGSize(width: clampedDx, height: clampedDy)
                        onTouch?(Float(clampedDx), Float(clampedDy), true, false)
                    }
                    .onEnded { _ in
                        withAnimation(.spring(response: 0.22, dampingFraction: 0.68)) {
                            thumbOffset = .zero
                        }
                        onTouch?(0, 0, false, true)
                    }
            )
            // The cancel waits for the next turn of the run loop, so that onEnded of a normal release comes first
            .onChange(of: isTouched) { _, isTouched in
                guard !isTouched else { return }
                DispatchQueue.main.async {
                    thumbOffset = .zero
                    onTouchCancelled?()
                }
            }
            .frame(maxWidth: .infinity, maxHeight: .infinity)
        }
    }
}

private struct LeftWheelBackground: View {
    let activeDirection: WheelDirection
    let keyboardMode: WheelMode
    var layoutType: LayoutType = .logical
    var sixSectionMode: Bool = false
    var keyboardLanguage: KeyboardLanguage = .english
    var colorPaletteKey: String = "default"
    var paletteRefreshToken: Int = 0
    var fontPreference: String = "system"
    var customLayout: CustomLayout? = nil
    var isPureBlack: Bool = false
    var labelScale: CGFloat = 1
    var highEmphasis: Bool = false

    private var outerColors: [String] {
        if sixSectionMode {
            let p6 = ColorPaletteDefinitions.palette6(for: colorPaletteKey)
            return [p6[0].hex, p6[1].hex, p6[2].hex]
        }
        let p = ColorPaletteDefinitions.palette(for: colorPaletteKey)
        return [p[0].hex, p[1].hex, p[2].hex]
    }
    private var middleColors: [String] {
        let p = ColorPaletteDefinitions.palette(for: colorPaletteKey)
        return [p[3].hex, p[4].hex, p[5].hex]
    }
    private var innerColors: [String] {
        if sixSectionMode {
            let p6 = ColorPaletteDefinitions.palette6(for: colorPaletteKey)
            return [p6[3].hex, p6[4].hex, p6[5].hex]
        }
        let p = ColorPaletteDefinitions.palette(for: colorPaletteKey)
        return [p[6].hex, p[7].hex]
    }

    var body: some View {
        GeometryReader { geometry in
            let size = min(geometry.size.width, geometry.size.height)
            let wheelSections = LeftWheelSharedMapping.sections(for: keyboardMode, layout: layoutType, customLayout: customLayout, sixSection: sixSectionMode, language: keyboardLanguage)
            let hideBlackRingGaps = activeDirection != .none
            let sectorGap: Double = 1.2
            let cellGap: Double = 0.75
            let halfAngle: Double = sixSectionMode ? 30.0 : 22.5

            ZStack {
                Circle()
                    .fill(Color.white)

                if sixSectionMode {
                    // 6-Section Mode: 2 concentric rings (60% inner / 40% outer)
                    let outerInnerRatio: CGFloat = hideBlackRingGaps ? 0.645 : 0.655
                    let innerInnerRatio: CGFloat = 0.16
                    let innerOuterRatio: CGFloat = hideBlackRingGaps ? 0.64 : 0.65

                    ForEach(wheelSections, id: \.direction) { section in
                        let center = section.direction.centerAngleDegrees6
                        let sectorStart = center - halfAngle + sectorGap
                        let sectorEnd = center + halfAngle - sectorGap
                        let isSelected = activeDirection == section.direction
                        let dimmed = activeDirection != .none && !isSelected

                        SectorSlice(
                            startAngle: sectorStart,
                            endAngle: sectorEnd,
                            innerRadiusRatio: 0.12,
                            outerRadiusRatio: 0.985
                        )
                        .fill(isPureBlack ? AmoledColors.background : Color.black.opacity(isSelected ? 0.96 : 0.92))
                        .opacity(dimmed && !isPureBlack && !highEmphasis ? 0.55 : 1)

                        // Outer ring (3 blocks)
                        sectorRow(
                            items: section.outer,
                            colors: outerColors.map(Color.init(hex:)),
                            colorHexes: outerColors,
                            startAngle: sectorStart,
                            endAngle: sectorEnd,
                            innerRatio: outerInnerRatio,
                            outerRatio: 0.975,
                            size: size,
                            baseFontSize: size * 0.085,
                            angleGap: cellGap,
                            dimmed: dimmed
                        )

                        // Inner ring (3 blocks)
                        if !section.inner.isEmpty {
                            sectorRow(
                                items: section.inner,
                                colors: innerColors.map(Color.init(hex:)),
                                colorHexes: innerColors,
                                startAngle: sectorStart,
                                endAngle: sectorEnd,
                                innerRatio: innerInnerRatio,
                                outerRatio: innerOuterRatio,
                                size: size,
                                baseFontSize: size * 0.068,
                                angleGap: cellGap + 0.5,
                                dimmed: dimmed,
                                radialBias: 0.58
                            )
                        }

                        if isSelected {
                            SectorSlice(
                                startAngle: center - halfAngle,
                                endAngle: center + halfAngle,
                                innerRadiusRatio: 0.12,
                                outerRadiusRatio: 0.985
                            )
                            .stroke(Color.white.opacity(0.85), lineWidth: size * 0.018)
                        }
                    }

                    // Visible black border ring between inner and outer layers
                    let ringBorderRatio: CGFloat = (outerInnerRatio + innerOuterRatio) / 2
                    Circle()
                        .stroke(Color.black, lineWidth: size * 0.008)
                        .frame(width: size * ringBorderRatio, height: size * ringBorderRatio)
                } else {
                    // 8-Section Mode: 3 concentric rings
                    let outerInnerRatio: CGFloat = hideBlackRingGaps ? 0.67 : 0.70
                    let middleInnerRatio: CGFloat = hideBlackRingGaps ? 0.45 : 0.48
                    let middleOuterRatio: CGFloat = hideBlackRingGaps ? 0.665 : 0.69
                    let innerInnerRatio: CGFloat = 0.16
                    let innerOuterRatio: CGFloat = hideBlackRingGaps ? 0.445 : 0.47

                    ForEach(wheelSections, id: \.direction) { section in
                        let sectorStart = section.direction.centerAngleDegrees - halfAngle + sectorGap
                        let sectorEnd = section.direction.centerAngleDegrees + halfAngle - sectorGap
                        let isSelected = activeDirection == section.direction
                        let dimmed = activeDirection != .none && !isSelected

                        SectorSlice(
                            startAngle: sectorStart,
                            endAngle: sectorEnd,
                            innerRadiusRatio: 0.12,
                            outerRadiusRatio: 0.985
                        )
                        .fill(isPureBlack ? AmoledColors.background : Color.black.opacity(isSelected ? 0.96 : 0.92))
                        .opacity(dimmed && !isPureBlack && !highEmphasis ? 0.55 : 1)

                        sectorRow(
                            items: section.outer,
                            colors: outerColors.map(Color.init(hex:)),
                            colorHexes: outerColors,
                            startAngle: sectorStart,
                            endAngle: sectorEnd,
                            innerRatio: outerInnerRatio,
                            outerRatio: 0.975,
                            size: size,
                            baseFontSize: size * 0.085,
                            angleGap: cellGap,
                            dimmed: dimmed
                        )

                        sectorRow(
                            items: section.middle,
                            colors: middleColors.map(Color.init(hex:)),
                            colorHexes: middleColors,
                            startAngle: sectorStart,
                            endAngle: sectorEnd,
                            innerRatio: middleInnerRatio,
                            outerRatio: middleOuterRatio,
                            size: size,
                            baseFontSize: size * 0.068,
                            angleGap: cellGap,
                            dimmed: dimmed
                        )

                        if !section.inner.isEmpty {
                            sectorRow(
                                items: section.inner,
                                colors: innerColors.map(Color.init(hex:)),
                                colorHexes: innerColors,
                                startAngle: sectorStart,
                                endAngle: sectorEnd,
                                innerRatio: innerInnerRatio,
                                outerRatio: innerOuterRatio,
                                size: size,
                                baseFontSize: size * 0.053,
                                angleGap: cellGap,
                                dimmed: dimmed
                            )
                        }

                        if isSelected {
                            SectorSlice(
                                startAngle: section.direction.centerAngleDegrees - halfAngle,
                                endAngle: section.direction.centerAngleDegrees + halfAngle,
                                innerRadiusRatio: 0.12,
                                outerRadiusRatio: 0.985
                            )
                            .stroke(Color.white.opacity(0.85), lineWidth: size * 0.018)
                        }
                    }
                }

                Circle()
                    .stroke(Color.white, lineWidth: size * JoystickView.borderRatio)

                Circle()
                    .fill(isPureBlack ? AmoledColors.innerDial : Color.black.opacity(0.92))
                    .frame(width: size * 0.23, height: size * 0.23)
            }
            .frame(width: size, height: size)
        }
    }

    @ViewBuilder
    private func sectorRow(
        items: [String],
        colors: [Color],
        colorHexes: [String] = [],
        startAngle: Double,
        endAngle: Double,
        innerRatio: CGFloat,
        outerRatio: CGFloat,
        size: CGFloat,
        baseFontSize: CGFloat,
        angleGap: Double,
        dimmed: Bool,
        radialBias: CGFloat = 0.5
    ) -> some View {
        // High emphasis gives a dimmed cell opaque colors that keep the label readable
        let opacity: Double = dimmed && !highEmphasis ? 0.55 : 1
        ForEach(Array(items.enumerated()), id: \.offset) { index, item in
            let span = (endAngle - startAngle) / Double(items.count)
            let cellStart = startAngle + (Double(index) * span) + angleGap
            let cellEnd = startAngle + (Double(index + 1) * span) - angleGap
            let angle = (cellStart + cellEnd) / 2
            let radiusRatio = innerRatio + (outerRatio - innerRatio) * radialBias
            let labelPoint = point(in: size, radiusRatio: radiusRatio, angleDegrees: angle)
            let metrics = sectorLabelMetrics(
                size: size,
                item: item,
                innerRatio: innerRatio,
                outerRatio: outerRatio,
                cellStart: cellStart,
                cellEnd: cellEnd,
                baseFontSize: baseFontSize
            )

            SectorSlice(
                startAngle: cellStart,
                endAngle: cellEnd,
                innerRadiusRatio: innerRatio,
                outerRadiusRatio: outerRatio
            )
            .fill(dimmed && highEmphasis ? Color(hex: HighEmphasis.shared.dimmedSegmentHex(segmentHex: colorHexes[min(index, colorHexes.count - 1)])) : colors[min(index, colors.count - 1)])
            .opacity(opacity)

            if !item.isEmpty {
                let textColor: Color = {
                    if index < colorHexes.count {
                        if dimmed && highEmphasis {
                            return Color(hex: HighEmphasis.shared.dimmedLabelHex(segmentHex: colorHexes[index]))
                        }
                        return ColorPaletteDefinitions.contrastTextColor(hex: colorHexes[index], paletteKey: colorPaletteKey)
                    }
                    return .white
                }()
                if labelScale > 1 {
                    let segment = DialSegment(
                        innerRadius: Float(size / 2 * max(innerRatio, Self.thumbRatio) + Self.labelRingGap),
                        outerRadius: Float(size / 2 * outerRatio - Self.labelRingGap),
                        centerAngleDegrees: Float(angle),
                        sweepDegrees: Float(cellEnd - cellStart),
                        centerRadius: Float(size / 2 * radiusRatio),
                        sideGap: Float(Self.labelGap)
                    )
                    let label = largerLabel(for: item, metrics: metrics, segment: segment)
                    Text(item)
                        .font(label.font)
                        .foregroundStyle(textColor)
                        .shadow(color: .black.opacity(0.25), radius: 1, y: 1)
                        .lineLimit(1)
                        .fixedSize()
                        .position(point(in: size, radiusRatio: label.centerRadius / (size / 2), angleDegrees: angle))
                        .opacity(opacity)
                } else {
                    Text(item)
                        .font(resolvedCharFont(size: metrics.fontSize))
                        .foregroundStyle(textColor)
                        .shadow(color: .black.opacity(0.25), radius: 1, y: 1)
                        .minimumScaleFactor(0.45)
                        .lineLimit(1)
                        .frame(width: metrics.width, height: metrics.height * KeyboardFonts.spareLineHeight(preference: fontPreference))
                        .position(labelPoint)
                        .opacity(opacity)
                }
            }
        }
    }

    private func resolvedCharFont(size: CGFloat) -> Font {
        switch fontPreference {
        case "verdana": return .custom("Verdana", size: size).bold()
        case "georgia": return .custom("Georgia", size: size).bold()
        case "opendyslexic": return .custom(KeyboardFonts.openDyslexic, size: size).bold()
        default: return .system(size: size, weight: .bold, design: .rounded)
        }
    }

    /// The thumb covers the start of the innermost ring.
    private static let thumbRatio: CGFloat = 0.26
    /// A larger label stays this far from the edges of its cell.
    private static let labelGap: CGFloat = 0.5
    /// More than beside the label, because there it costs hardly any size
    private static let labelRingGap: CGFloat = 1.25

    /// Starts from the size the label has at Default, and grows it as far as its cell allows.
    private func largerLabel(
        for item: String,
        metrics: SectorLabelMetrics,
        segment: DialSegment
    ) -> (font: Font, centerRadius: CGFloat) {
        let preferred = KeyboardFonts.uiFont(preference: fontPreference, size: metrics.fontSize)
        // At Default the text shrinks like this when it does not fit in its frame
        let shrink = min(
            1,
            metrics.width / max(KeyboardFonts.width(of: item, font: preferred), 1),
            metrics.height * KeyboardFonts.spareLineHeight(preference: fontPreference) / preferred.lineHeight
        )
        let atDefault = preferred.withSize(preferred.pointSize * max(shrink, 0.45))
        let placement = LabelPlacements.placement(
            of: item,
            font: atDefault,
            labelScale: labelScale,
            segment: segment,
            outline: KeyboardFonts.outline(of: item, font: atDefault)
        )
        return (Font(atDefault.withSize(atDefault.pointSize * CGFloat(placement.scale)) as CTFont), CGFloat(placement.centerRadius))
    }
}

/// The dials draw all labels again at each move of a thumb, and the placement of a label changes only with its key.
private enum LabelPlacements {
    private struct Key: Hashable {
        let text: String
        let font: UIFont?
        let labelScale: CGFloat
        let segment: DialSegment
    }

    private static let limit = 500
    private static var stored: [Key: DialLabelPlacement] = [:]

    /// `font` is nil when the text and the segment already decide the size of the label.
    static func placement(
        of text: String,
        font: UIFont?,
        labelScale: CGFloat,
        segment: DialSegment,
        outline: @autoclosure () -> [LabelPoint]
    ) -> DialLabelPlacement {
        let key = Key(text: text, font: font, labelScale: labelScale, segment: segment)
        if let placement = stored[key] { return placement }
        let placement = DialLabelFit.shared.place(
            targetScale: Float(labelScale),
            outline: outline(),
            segment: segment
        )
        if stored.count >= limit { stored.removeAll() }
        stored[key] = placement
        return placement
    }
}

private struct SectorLabelMetrics {
    let width: CGFloat
    let height: CGFloat
    let fontSize: CGFloat
}

private func sectorLabelMetrics(
    size: CGFloat,
    item: String,
    innerRatio: CGFloat,
    outerRatio: CGFloat,
    cellStart: Double,
    cellEnd: Double,
    baseFontSize: CGFloat
) -> SectorLabelMetrics {
    let halfSize = size / 2
    let innerRadius = halfSize * innerRatio
    let outerRadius = halfSize * outerRatio
    let midRadius = (innerRadius + outerRadius) / 2
    let angleSpanRadians = CGFloat(abs(cellEnd - cellStart) * Double.pi / 180.0)
    let arcWidth = max(midRadius * angleSpanRadians * 0.84, size * 0.055)
    let radialHeight = max((outerRadius - innerRadius) * 0.8, size * 0.055)
    let widthFontLimit = arcWidth / max(CGFloat(item.count) * 0.62, 0.8)
    let heightFontLimit = radialHeight * 0.76
    let fontSize = max(min(baseFontSize, widthFontLimit, heightFontLimit), size * 0.038)

    return SectorLabelMetrics(
        width: arcWidth,
        height: radialHeight,
        fontSize: fontSize
    )
}

private struct RightWheelBackground: View {
    let activeDirection: WheelDirection
    let keyboardMode: WheelMode
    var sixSectionMode: Bool = false
    var keyboardLanguage: KeyboardLanguage = .english
    var colorPaletteKey: String = "default"
    var paletteRefreshToken: Int = 0
    var fontPreference: String = "system"
    var customLayout: CustomLayout? = nil
    var isPureBlack: Bool = false
    var labelScale: CGFloat = 1
    var highEmphasis: Bool = false

    private var palette: [ColorPaletteEntry] {
        sixSectionMode
            ? ColorPaletteDefinitions.palette6(for: colorPaletteKey)
            : ColorPaletteDefinitions.palette(for: colorPaletteKey)
    }

    private var directionOrder: [WheelDirection] {
        sixSectionMode ? WheelDirection.orderedDirections6 : WheelDirection.orderedDirections
    }

    private var sectorColors: [WheelDirection: Color] {
        var map: [WheelDirection: Color] = [:]
        for (i, dir) in directionOrder.enumerated() {
            if i < palette.count {
                map[dir] = Color(hex: palette[i].hex)
            }
        }
        return map
    }

    private var sectorHexes: [WheelDirection: String] {
        var map: [WheelDirection: String] = [:]
        for (i, dir) in directionOrder.enumerated() {
            if i < palette.count {
                map[dir] = palette[i].hex
            }
        }
        return map
    }

    var body: some View {
        GeometryReader { geometry in
            let size = min(geometry.size.width, geometry.size.height)
            let sectorGap: Double = 1.4
            let halfAngle: Double = sixSectionMode ? 30.0 : 22.5
            let dirs = sixSectionMode ? WheelDirection.orderedDirections6 : WheelDirection.orderedDirections

            ZStack {
                Circle()
                    .fill(Color.white)

                ForEach(dirs, id: \.self) { direction in
                    let action = RightWheelSharedMapping.action(for: direction, mode: keyboardMode, sixSection: sixSectionMode, customLayout: customLayout, language: keyboardLanguage)
                    let selected = activeDirection == direction
                    let dimmed = activeDirection != .none && !selected
                    let center = sixSectionMode ? direction.centerAngleDegrees6 : direction.centerAngleDegrees

                    let slice = SectorSlice(
                        startAngle: center - halfAngle + sectorGap,
                        endAngle: center + halfAngle - sectorGap,
                        innerRadiusRatio: 0.14,
                        outerRadiusRatio: 0.985
                    )
                    if isPureBlack {
                        // A dimmed sector darkens toward black, not toward the white disc behind it
                        slice.fill(AmoledColors.background)
                    }
                    let sectorHex = sectorHexes[direction] ?? "#000000"
                    let emphasisDimmed = dimmed && highEmphasis
                    slice
                        .fill(emphasisDimmed ? Color(hex: HighEmphasis.shared.dimmedSegmentHex(segmentHex: sectorHex)) : sectorColors[direction] ?? .gray)
                        .brightness(selected ? 0.08 : 0)
                        .opacity(dimmed && !highEmphasis ? 0.55 : 1)

                    let labelColor = emphasisDimmed
                        ? Color(hex: HighEmphasis.shared.dimmedLabelHex(segmentHex: sectorHex))
                        : ColorPaletteDefinitions.contrastTextColor(hex: sectorHex, paletteKey: colorPaletteKey)
                    let labelBaseSize = size * (sixSectionMode ? 0.20 : 0.17)
                    let sector = ActionSector(wheelRadius: size / 2, center: center, sweep: 2 * (halfAngle - sectorGap))
                    let label = placement(of: action, labelSize: labelBaseSize, sector: sector)
                    RightActionLabel(
                        action: action,
                        size: labelBaseSize,
                        sector: sector,
                        scale: label.scale,
                        textColor: labelColor
                    )
                        .position(point(in: size, radiusRatio: label.radiusRatio, angleDegrees: center))
                        .opacity(dimmed && !highEmphasis ? 0.55 : 1)
                }

                Circle()
                    .stroke(Color.white, lineWidth: size * JoystickView.borderRatio)

                Circle()
                    .fill(Color(hex: "#BDBDBD"))
                    .frame(width: size * 0.19, height: size * 0.19)

                Circle()
                    .fill(Color(hex: "#8E8E8E"))
                    .frame(width: size * 0.11, height: size * 0.11)
            }
        }
    }

    static let labelRadiusRatio: CGFloat = 0.67
    /// The thumb covers the center of the wheel.
    static let thumbRatio: CGFloat = 0.24
    private static let labelGap: CGFloat = 1

    /// The icon and the text grow together, as far as their sector allows.
    private func placement(
        of action: RightWheelAction,
        labelSize: CGFloat,
        sector: ActionSector
    ) -> (scale: CGFloat, radiusRatio: CGFloat) {
        guard labelScale > 1 else { return (1, Self.labelRadiusRatio) }
        let placement = LabelPlacements.placement(
            of: "\(action.systemImage ?? "")/\(action.title)",
            font: nil,
            labelScale: labelScale,
            segment: sector.segment(gap: Self.labelGap),
            outline: RightActionLabel(action: action, size: labelSize, sector: sector).boxAtDefault
        )
        return (CGFloat(placement.scale), CGFloat(placement.centerRadius) / sector.wheelRadius)
    }
}

/// The part of the action dial that belongs to one label. Angles are in degrees.
private struct ActionSector: Hashable {
    let wheelRadius: CGFloat
    let center: Double
    let sweep: Double

    /// The empty space around the letters of a line may go this far over the edge.
    private static let tolerance: CGFloat = 0.5

    /// The space for the label, with `gap` free along each edge.
    func segment(gap: CGFloat) -> DialSegment {
        DialSegment(
            innerRadius: Float(wheelRadius * RightWheelBackground.thumbRatio + gap),
            outerRadius: Float(wheelRadius * (1 - JoystickView.borderRatio) - gap),
            centerAngleDegrees: Float(center),
            sweepDegrees: Float(sweep),
            centerRadius: Float(wheelRadius * RightWheelBackground.labelRadiusRatio),
            sideGap: Float(gap)
        )
    }

    /// Whether a box in the middle of the sector stays inside it.
    func contains(width: CGFloat, height: CGFloat) -> Bool {
        DialLabelFit.shared.fits(
            outline: DialLabelFit.shared.box(width: Float(width), height: Float(height)),
            segment: segment(gap: -Self.tolerance)
        )
    }
}

private struct RightActionLabel: View {
    let action: RightWheelAction
    let size: CGFloat
    let sector: ActionSector
    var scale: CGFloat = 1
    var textColor: Color = .white

    private var isCharacter: Bool {
        action.systemImage == nil && action.title.count == 1
    }

    /// The title without its soft hyphens.
    private var plainTitle: String { Self.withoutSoftHyphens(action.title) }

    private var largestTextSize: CGFloat {
        isCharacter ? size * 0.7 : (plainTitle.count > 3 ? size * 0.24 : size * 0.34)
    }

    private struct TitleKey: Hashable {
        let action: RightWheelAction
        let size: CGFloat
        let sector: ActionSector
    }

    // The dials draw all labels again at each move of a thumb
    private static var fittedTitles: [TitleKey: (lines: [String], textSize: CGFloat)] = [:]

    /// The lines of the title, and the largest text size at which they stay inside the sector.
    private var fittedTitle: (lines: [String], textSize: CGFloat) {
        if isCharacter { return ([action.title], largestTextSize) }
        let key = TitleKey(action: action, size: size, sector: sector)
        if let fitted = Self.fittedTitles[key] { return fitted }

        var lines = [plainTitle]
        var fit = textScale(of: lines)
        // Two lines only when they make the text clearly larger
        if fit < 0.95, let twoLines = twoLines, textScale(of: twoLines) > fit {
            lines = twoLines
            fit = textScale(of: twoLines)
        }
        if Self.fittedTitles.count >= 200 { Self.fittedTitles.removeAll() }
        Self.fittedTitles[key] = (lines, largestTextSize * fit)
        return (lines, largestTextSize * fit)
    }

    /// The title breaks at the space or the soft hyphen that keeps its longest line the shortest.
    private var twoLines: [String]? {
        let title = action.title
        return title.indices
            .filter { title[$0] == " " || title[$0] == Self.softHyphen }
            .map { index in
                [
                    Self.withoutSoftHyphens(String(title[..<index])) + (title[index] == " " ? "" : "-"),
                    Self.withoutSoftHyphens(String(title[title.index(after: index)...])),
                ]
            }
            .min { max($0[0].count, $0[1].count) < max($1[0].count, $1[1].count) }
    }

    private func textScale(of lines: [String]) -> CGFloat {
        let box = textBox(of: lines, textSize: largestTextSize)
        let icon = iconBox
        var scale: CGFloat = 1
        while scale > Self.smallestTextScale {
            let width = box.width * scale
            if width <= maxWidth,
               sector.contains(width: max(width, icon.width), height: box.height * scale + icon.height) {
                return scale
            }
            scale -= 0.01
        }
        return Self.smallestTextScale
    }

    private func textBox(of lines: [String], textSize: CGFloat) -> CGSize {
        let font = KeyboardFonts.uiFont(preference: "system", size: textSize)
        return CGSize(
            width: lines.map { KeyboardFonts.width(of: $0, font: font) }.max() ?? 0,
            height: font.lineHeight * CGFloat(lines.count)
        )
    }

    /// The icon and the space below it.
    private var iconBox: CGSize {
        guard let systemImage = action.systemImage,
              let icon = UIImage(systemName: systemImage, withConfiguration: UIImage.SymbolConfiguration(pointSize: iconSize, weight: .bold))
        else { return .zero }
        return CGSize(width: icon.size.width, height: icon.size.height + spacing)
    }

    private static let smallestTextScale: CGFloat = 0.45
    private static let softHyphen: Character = "\u{AD}"

    private static func withoutSoftHyphens(_ text: String) -> String {
        text.filter { $0 != softHyphen }
    }

    private var iconSize: CGFloat { size * 0.44 }
    private var maxWidth: CGFloat { size * 1.4 }
    private let spacing: CGFloat = 3

    /// The space of the icon and the text together, at a `scale` of 1.
    var boxAtDefault: [LabelPoint] {
        let title = fittedTitle
        let text = textBox(of: title.lines, textSize: title.textSize)
        let icon = iconBox
        return DialLabelFit.shared.box(
            width: Float(min(max(text.width, icon.width), maxWidth)),
            height: Float(text.height + icon.height)
        )
    }

    var body: some View {
        let title = fittedTitle
        VStack(spacing: spacing * scale) {
            if let systemImage = action.systemImage {
                Image(systemName: systemImage)
                    .font(.system(size: iconSize * scale, weight: .bold))
                    .accessibilityHidden(true)
            }

            Text(title.lines.joined(separator: "\n"))
                .font(.system(size: title.textSize * scale, weight: .bold, design: .rounded))
                .multilineTextAlignment(.center)
                .minimumScaleFactor(Self.smallestTextScale)
                .lineLimit(title.lines.count)
                .accessibilityLabel(plainTitle)
        }
        .foregroundStyle(textColor)
        .shadow(color: .black.opacity(0.22), radius: 1, y: 1)
        .frame(width: maxWidth * scale)
    }
}

private struct SectorSlice: Shape {
    let startAngle: Double
    let endAngle: Double
    let innerRadiusRatio: CGFloat
    let outerRadiusRatio: CGFloat

    func path(in rect: CGRect) -> Path {
        let radius = min(rect.width, rect.height) / 2
        let center = CGPoint(x: rect.midX, y: rect.midY)
        let innerRadius = radius * innerRadiusRatio
        let outerRadius = radius * outerRadiusRatio
        let start = Angle(degrees: startAngle)
        let end = Angle(degrees: endAngle)

        var path = Path()
        path.addArc(center: center, radius: outerRadius, startAngle: start, endAngle: end, clockwise: false)
        path.addArc(center: center, radius: innerRadius, startAngle: end, endAngle: start, clockwise: true)
        path.closeSubpath()
        return path
    }
}

private func point(in size: CGFloat, radiusRatio: CGFloat, angleDegrees: Double) -> CGPoint {
    let radius = (size / 2) * radiusRatio
    let radians = angleDegrees * Double.pi / 180.0
    return CGPoint(
        x: (size / 2) + (CGFloat(cos(radians)) * radius),
        y: (size / 2) + (CGFloat(sin(radians)) * radius)
    )
}

extension Color {
    // The app target isolates its code to the main actor by default, and a color is made anywhere
    nonisolated init(hex: String) {
        let hex = hex.trimmingCharacters(in: CharacterSet.alphanumerics.inverted)
        var int: UInt64 = 0
        Scanner(string: hex).scanHexInt64(&int)
        let a, r, g, b: UInt64
        switch hex.count {
        case 3:
            (a, r, g, b) = (255, (int >> 8) * 17, (int >> 4 & 0xF) * 17, (int & 0xF) * 17)
        case 6:
            (a, r, g, b) = (255, int >> 16, int >> 8 & 0xFF, int & 0xFF)
        case 8:
            (a, r, g, b) = (int >> 24, int >> 16 & 0xFF, int >> 8 & 0xFF, int & 0xFF)
        default:
            (a, r, g, b) = (1, 1, 1, 0)
        }
        self.init(
            .sRGB,
            red: Double(r) / 255,
            green: Double(g) / 255,
            blue: Double(b) / 255,
            opacity: Double(a) / 255
        )
    }
}

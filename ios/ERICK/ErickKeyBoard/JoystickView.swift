import SwiftUI
import SharedKeyboard

private extension Array where Element == String {
    func safe(_ index: Int) -> String {
        index < count ? self[index] : ""
    }
}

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

    /// A panel, the emoji panel or the number pad, takes the place of the dials.
    var isPanel: Bool {
        self == .emoji || self == .numpad
    }

    var usesShiftedSymbols: Bool {
        self == .shifted || self == .capsLocked || self == .symbolsShifted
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

    fileprivate static func sections(for mode: WheelMode, efficiency: Bool, sixSection: Bool = false, language: KeyboardLanguage) -> [LeftWheelSection] {
        let layoutType: LayoutType = efficiency ? .efficiency : .logical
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
                    layout: layoutType,
                    customLayout: nil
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
        }
    }
}

private struct RightWheelAction {
    let title: String
    let systemImage: String?
}

struct JoystickView: View {
    var isRightSide: Bool
    var activeDirection: WheelDirection
    var keyboardMode: WheelMode
    var isEfficiency: Bool = false
    var sixSectionMode: Bool = false
    var keyboardLanguage: KeyboardLanguage = .english
    var colorPaletteKey: String = "default"
    var fontPreference: String = "system"
    var customNormalSections: [[String]]? = nil
    var customShiftedSections: [[String]]? = nil
    var paletteRefreshToken: Int = 0
    var isPureBlack: Bool = false
    var labelSize: TextSizePreset = .default_
    var dialSize: DialSizePreset = .default_
    var highEmphasis: Bool = false
    var controllerStickNormalized: (x: Float, y: Float) = (0, 0)
    var onTouch: ((Float, Float, Bool, Bool) -> Void)?

    @State private var thumbOffset: CGSize = .zero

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
                    RightWheelBackground(activeDirection: activeDirection, keyboardMode: keyboardMode, sixSectionMode: sixSectionMode, colorPaletteKey: colorPaletteKey, fontPreference: fontPreference, isPureBlack: isPureBlack, labelScale: CGFloat(labelSize.labelScale), highEmphasis: highEmphasis)
                } else {
                    LeftWheelBackground(activeDirection: activeDirection, keyboardMode: keyboardMode, isEfficiency: isEfficiency, sixSectionMode: sixSectionMode, keyboardLanguage: keyboardLanguage, colorPaletteKey: colorPaletteKey, fontPreference: fontPreference, customNormalSections: customNormalSections, customShiftedSections: customShiftedSections, isPureBlack: isPureBlack, labelScale: CGFloat(labelSize.labelScale), highEmphasis: highEmphasis)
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
            .frame(maxWidth: .infinity, maxHeight: .infinity)
        }
    }
}

private struct LeftWheelBackground: View {
    let activeDirection: WheelDirection
    let keyboardMode: WheelMode
    var isEfficiency: Bool = false
    var sixSectionMode: Bool = false
    var keyboardLanguage: KeyboardLanguage = .english
    var colorPaletteKey: String = "default"
    var fontPreference: String = "system"
    var customNormalSections: [[String]]? = nil
    var customShiftedSections: [[String]]? = nil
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
            let wheelSections = resolvedWheelSections()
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

    private func resolvedWheelSections() -> [LeftWheelSection] {
        let customData = keyboardMode.usesShiftedSymbols ? customShiftedSections : customNormalSections
        if !sixSectionMode, let custom = customData {
            let dirOrder: [WheelDirection] = [.n, .ne, .e, .se, .s, .sw, .w, .nw]
            return dirOrder.enumerated().map { (i, dir) in
                let chars = i < custom.count ? custom[i] : []
                return LeftWheelSection(
                    direction: dir,
                    outer: [chars.safe(0), chars.safe(1), chars.safe(2)],
                    middle: [chars.safe(3), chars.safe(4), chars.safe(5)],
                    inner: [chars.safe(6), chars.safe(7)]
                )
            }
        }
        return leftWheelSections(for: keyboardMode, efficiency: isEfficiency)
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

    private func leftWheelSections(for mode: WheelMode, efficiency: Bool = false) -> [LeftWheelSection] {
        LeftWheelSharedMapping.sections(for: mode, efficiency: efficiency, sixSection: sixSectionMode, language: keyboardLanguage)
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
    var colorPaletteKey: String = "default"
    var fontPreference: String = "system"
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
                    let action = sixSectionMode ? action6(for: direction, mode: keyboardMode) : action(for: direction, mode: keyboardMode)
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
                    let label = placement(of: action, labelSize: labelBaseSize, size: size, center: center, sweep: 2 * (halfAngle - sectorGap))
                    RightActionLabel(
                        action: action,
                        size: labelBaseSize,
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

    private static let labelRadiusRatio: CGFloat = 0.67
    private static let labelGap: CGFloat = 1

    /// The icon and the text grow together, as far as their sector allows.
    private func placement(
        of action: RightWheelAction,
        labelSize: CGFloat,
        size: CGFloat,
        center: Double,
        sweep: Double
    ) -> (scale: CGFloat, radiusRatio: CGFloat) {
        guard labelScale > 1 else { return (1, Self.labelRadiusRatio) }
        let placement = LabelPlacements.placement(
            of: "\(action.systemImage ?? "")/\(action.title)",
            font: nil,
            labelScale: labelScale,
            segment: DialSegment(
                // The thumb fills 0.24 of the wheel, and the white border starts at 0.976
                innerRadius: Float(size / 2 * 0.24 + Self.labelGap),
                outerRadius: Float(size / 2 * (1 - JoystickView.borderRatio) - Self.labelGap),
                centerAngleDegrees: Float(center),
                sweepDegrees: Float(sweep),
                centerRadius: Float(size / 2 * Self.labelRadiusRatio),
                sideGap: Float(Self.labelGap)
            ),
            outline: RightActionLabel(action: action, size: labelSize).boxAtDefault
        )
        return (CGFloat(placement.scale), CGFloat(placement.centerRadius) / (size / 2))
    }

    private func action(for direction: WheelDirection, mode: WheelMode) -> RightWheelAction {
        switch (direction, mode.usesShiftedSymbols) {
        case (.n, false): return RightWheelAction(title: "Home", systemImage: "arrow.up.to.line")
        case (.n, true): return RightWheelAction(title: "End", systemImage: "arrow.down.to.line")
        case (.ne, false): return RightWheelAction(title: ",", systemImage: nil)
        case (.ne, true): return RightWheelAction(title: "<", systemImage: nil)
        case (.e, _): return RightWheelAction(title: "Space", systemImage: nil)
        case (.se, false): return RightWheelAction(title: ".", systemImage: nil)
        case (.se, true): return RightWheelAction(title: ">", systemImage: nil)
        case (.s, false): return RightWheelAction(title: "Enter", systemImage: "return")
        case (.s, true): return RightWheelAction(title: "New Line", systemImage: "return")
        case (.sw, _): return RightWheelAction(title: "Shift", systemImage: "shift.fill")
        case (.w, _): return RightWheelAction(title: "Backspace", systemImage: "delete.left")
        case (.nw, false): return RightWheelAction(title: "Caps", systemImage: "capslock.fill")
        case (.nw, true): return RightWheelAction(title: "Caps Off", systemImage: "capslock.fill")
        case (.none, _): return RightWheelAction(title: "", systemImage: nil)
        }
    }

    private func action6(for direction: WheelDirection, mode: WheelMode) -> RightWheelAction {
        let isShifted = mode == .shifted || mode == .symbolsShifted
        let isCaps = mode == .capsLocked
        let isSymbols = mode == .symbols || mode == .symbolsShifted

        switch direction {
        case .ne: return RightWheelAction(title: isCaps ? "Caps Off" : "Shift", systemImage: "shift.fill")
        case .se: return RightWheelAction(title: "Space", systemImage: nil)
        case .s: return RightWheelAction(title: (isShifted || isCaps) ? ">" : ".", systemImage: nil)
        case .sw: return RightWheelAction(title: (isShifted || isCaps) ? "New Line" : "Enter", systemImage: "return")
        case .nw: return RightWheelAction(title: "Backspace", systemImage: "delete.left")
        case .n: return RightWheelAction(title: isSymbols ? "ABC" : "#+=", systemImage: nil)
        default: return RightWheelAction(title: "", systemImage: nil)
        }
    }
}

private struct RightActionLabel: View {
    let action: RightWheelAction
    let size: CGFloat
    var scale: CGFloat = 1
    var textColor: Color = .white

    private var isBigPunctuation: Bool {
        action.systemImage == nil && action.title.count == 1 && ".,<>".contains(action.title)
    }

    private var textSize: CGFloat {
        isBigPunctuation ? size * 0.7 : (action.title.count > 3 ? size * 0.24 : size * 0.34)
    }

    private var iconSize: CGFloat { size * 0.44 }
    private var maxWidth: CGFloat { size * 1.4 }
    private let spacing: CGFloat = 3

    /// The space of the icon and the text together, at a `scale` of 1.
    var boxAtDefault: [LabelPoint] {
        let font = KeyboardFonts.uiFont(preference: "system", size: textSize)
        var width = KeyboardFonts.width(of: action.title, font: font)
        var height = font.lineHeight
        if let systemImage = action.systemImage,
           let icon = UIImage(systemName: systemImage, withConfiguration: UIImage.SymbolConfiguration(pointSize: iconSize, weight: .bold)) {
            width = max(width, icon.size.width)
            height += icon.size.height + spacing
        }
        return DialLabelFit.shared.box(width: Float(min(width, maxWidth)), height: Float(height))
    }

    var body: some View {
        VStack(spacing: spacing * scale) {
            if let systemImage = action.systemImage {
                Image(systemName: systemImage)
                    .font(.system(size: iconSize * scale, weight: .bold))
            }

            Text(action.title)
                .font(.system(size: textSize * scale, weight: .bold, design: .rounded))
                .multilineTextAlignment(.center)
                .minimumScaleFactor(0.45)
                .lineLimit(2)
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

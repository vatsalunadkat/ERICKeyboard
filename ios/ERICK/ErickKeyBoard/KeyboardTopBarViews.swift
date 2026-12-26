import SwiftUI
import SharedKeyboard

// What the top bar shows between its buttons. The preview in the app's settings uses the same views.

/// The bar keeps this height at every text size.
private let topBarHeight: CGFloat = 40

struct KeyboardPreviewBar: View {
    let items: [KeyboardPreviewItem]
    let highlightedIndex: Int?
    var isDarkMode: Bool = false
    var isPureBlack: Bool = false
    var fontPreference: String = "system"
    var previewSize: TextSizePreset = .default_
    var highEmphasis: Bool = false

    private var isDefaultStyle: Bool {
        previewSize == .default_ && !highEmphasis
    }

    private func resolvedPreviewFont(size: CGFloat, weight: Font.Weight) -> Font {
        switch fontPreference {
        case "verdana":
            return .custom("Verdana", size: size).weight(weight)
        case "georgia":
            return .custom("Georgia", size: size).weight(weight)
        case "opendyslexic":
            return .custom(KeyboardFonts.openDyslexic, size: size).weight(weight)
        default:
            return .system(size: size, weight: weight, design: .rounded)
        }
    }

    private var strokeColor: Color {
        isDarkMode ? .white : .black
    }

    private func lineHeight(of font: UIFont) -> CGFloat {
        font.lineHeight / KeyboardFonts.spareLineHeight(preference: fontPreference)
    }

    /// The preview must fit between the top bar buttons, and larger text must also fit the height of the bar.
    private func fit(maxWidth: CGFloat) -> PreviewBarFit {
        let textFont = KeyboardFonts.uiFont(preference: fontPreference, size: Self.textSize, weight: .bold)
        let highlightFont = KeyboardFonts.uiFont(preference: fontPreference, size: Self.highlightSize, weight: .heavy)
        return TextFit.shared.previewBar(
            textWidths: items.enumerated().map { index, item in
                KotlinFloat(float: Float(KeyboardFonts.width(of: item.text, font: highlightedIndex == index ? highlightFont : textFont)))
            },
            highlightIndex: Int32(highlightedIndex ?? -1),
            textHeight: Float(lineHeight(of: textFont)),
            highlightHeight: Float(lineHeight(of: highlightFont) * Self.highlightZoom),
            cellWidth: Float(Self.cellWidth),
            spacing: Float(Self.spacing),
            maxWidth: Float(maxWidth - Self.horizontalPadding * 2),
            maxHeight: Float(topBarHeight),
            preset: previewSize,
            highEmphasis: highEmphasis
        )
    }

    /// At Default 4 points, and with larger text only what the height of the bar leaves.
    private func verticalPadding(for fit: PreviewBarFit) -> CGFloat {
        if isDefaultStyle { return 4 }
        let size = highlightedIndex == nil ? Self.textSize * CGFloat(fit.textScale) : Self.highlightSize * CGFloat(fit.highlightScale)
        let font = KeyboardFonts.uiFont(preference: fontPreference, size: size)
        return min(4, max(0, (topBarHeight - lineHeight(of: font)) / 2))
    }

    /// Where a character is best to read, with all of its ink inside the bar.
    private func inkOffset(of text: String, size: CGFloat, isHighlighted: Bool) -> CGFloat {
        let font = KeyboardFonts.uiFont(preference: fontPreference, size: size, weight: isHighlighted ? .heavy : .bold)
        let ink = KeyboardFonts.inkRange(of: text, font: font)
        let border: CGFloat = highEmphasis ? Self.emphasisBorder : 0
        return CGFloat(TextFit.shared.inkOffset(
            wanted: Float(-size * Self.inkOffset),
            inkTop: Float(ink.top - Self.outlineWidth),
            inkBottom: Float(ink.bottom + Self.outlineWidth),
            // The zoom comes after the offset
            maxHeight: Float((topBarHeight - 2 * border) / (isHighlighted ? Self.highlightZoom : 1))
        ))
    }

    var body: some View {
        GeometryReader { geometry in
            let fit = fit(maxWidth: geometry.size.width)
            HStack(spacing: Self.spacing * CGFloat(fit.spacingScale)) {
                ForEach(Array(items.enumerated()), id: \.offset) { index, item in
                    let fontSize = highlightedIndex == index ? Self.highlightSize * CGFloat(fit.highlightScale) : Self.textSize * CGFloat(fit.textScale)
                    let font = resolvedPreviewFont(
                        size: fontSize,
                        weight: highlightedIndex == index ? .heavy : .bold
                    )
                    ZStack {
                        ForEach(Self.strokeOffsets, id: \.0) { dx, dy in
                            Text(item.text)
                                .font(font)
                                .foregroundColor(strokeColor)
                                .offset(x: dx, y: dy)
                        }
                        Text(item.text)
                            .font(font)
                            .foregroundColor(item.color)
                    }
                    .fixedSize()
                    .offset(y: isDefaultStyle ? 0 : inkOffset(of: item.text, size: fontSize, isHighlighted: highlightedIndex == index))
                    .padding(.vertical, -KeyboardFonts.spareHeight(preference: fontPreference, size: fontSize) / 2)
                    .frame(minWidth: Self.cellWidth * CGFloat(fit.cellScale))
                    .scaleEffect(highlightedIndex == index ? Self.highlightZoom : 1.0)
                    .animation(.easeInOut(duration: 0.12), value: highlightedIndex)
                }
            }
            .padding(.horizontal, Self.horizontalPadding)
            .padding(.vertical, verticalPadding(for: fit))
            .background(
                Capsule()
                    .fill(isPureBlack ? AmoledColors.raised : isDarkMode ? Color(hex: "#323232").opacity(0.96) : Color.white.opacity(0.96))
                    .shadow(color: .black.opacity(0.08), radius: 6, y: 2)
            )
            .overlay {
                if highEmphasis {
                    Capsule().strokeBorder(strokeColor, lineWidth: Self.emphasisBorder)
                }
            }
            .frame(width: geometry.size.width, height: geometry.size.height, alignment: .center)
        }
        .frame(height: topBarHeight)
    }

    private static let textSize: CGFloat = 17
    private static let highlightSize: CGFloat = 21
    private static let highlightZoom: CGFloat = 1.08
    private static let cellWidth: CGFloat = 20
    /// A line has more empty space above its letters than below them. A large character that uses the whole height
    /// of the bar moves up by this part of its size, so that the tail of a "p" does not touch the border.
    private static let inkOffset: CGFloat = 0.08
    private static let spacing: CGFloat = 8
    private static let horizontalPadding: CGFloat = 14
    private static let emphasisBorder: CGFloat = 2
    private static let outlineWidth: CGFloat = 0.8

    private static let strokeOffsets: [(CGFloat, CGFloat)] = {
        let width = outlineWidth
        return [
            (-width, -width), (0, -width), (width, -width),
            (-width, 0),                    (width, 0),
            (-width, width),  (0, width),  (width, width)
        ]
    }()
}

struct KeyboardSuggestionBar: View {
    let suggestionContextLabel: String
    let suggestions: [Suggestion]
    var isDarkMode: Bool = false
    var isPureBlack: Bool = false
    let languageKey: String
    var previewSize: TextSizePreset = .default_
    var onTap: (Int) -> Void
    var onLongPress: (Int) -> Void

    @ViewBuilder
    private var separator: some View {
        if isPureBlack {
            // A Divider would draw the system separator color over this one
            Rectangle()
                .fill(AmoledColors.raisedBorder)
                .frame(width: 1, height: 24)
        } else {
            Divider()
                .frame(height: 24)
                .background(isDarkMode ? Color.gray.opacity(0.5) : Color.gray.opacity(0.3))
        }
    }

    /// Shows what a tap does: the letters that it adds are bold, and a correction has a line under it.
    private func styledText(_ suggestion: Suggestion, fontSize: CGFloat) -> Text {
        switch suggestion.type {
        case .completion:
            return Text(suggestion.typedLetters).font(.system(size: fontSize))
                + Text(suggestion.addedLetters).font(.system(size: fontSize, weight: .bold))
        case .correction:
            return Text(suggestion.text).font(.system(size: fontSize, weight: .medium)).underline()
        default:
            return Text(suggestion.text).font(.system(size: fontSize, weight: .medium))
        }
    }

    /// The width of the text as `styledText` draws it.
    private func width(of suggestion: Suggestion, plainFont: UIFont) -> CGFloat {
        guard suggestion.type == .completion else { return KeyboardFonts.width(of: suggestion.text, font: plainFont) }
        return KeyboardFonts.width(of: suggestion.typedLetters, font: .systemFont(ofSize: Self.fontSize))
            + KeyboardFonts.width(of: suggestion.addedLetters, font: .systemFont(ofSize: Self.fontSize, weight: .bold))
    }

    /// The size of `previewSize`, or less when the word does not fit in its part of the bar.
    private func fontSize(for suggestion: Suggestion, barWidth: CGFloat) -> CGFloat {
        let separators = CGFloat(max(suggestions.count - 1, 0))
        let cellWidth = (barWidth - 2 * (Self.innerPadding + Self.outerPadding) - separators) / CGFloat(max(suggestions.count, 1))
        let font = UIFont.systemFont(ofSize: Self.fontSize, weight: .medium)
        let scale = TextFit.shared.scale(
            targetScale: previewSize.previewScale,
            width: Float(width(of: suggestion, plainFont: font)),
            height: Float(font.lineHeight),
            maxWidth: Float(cellWidth - 1),
            maxHeight: Float(topBarHeight),
            minScale: 0
        )
        return Self.fontSize * CGFloat(scale)
    }

    private static let fontSize: CGFloat = 16
    private static let innerPadding: CGFloat = 12
    private static let outerPadding: CGFloat = 8

    var body: some View {
        GeometryReader { geometry in
            bar(width: geometry.size.width)
        }
        .frame(height: topBarHeight)
    }

    private func bar(width: CGFloat) -> some View {
        HStack(spacing: 0) {
            if !suggestionContextLabel.isEmpty {
                Text(suggestionContextLabel)
                    .font(.system(size: 10, weight: .bold))
                    .foregroundColor(isDarkMode ? .white : Color(hex: "#333333"))
                    .frame(width: 78, height: 40, alignment: .leading)
                    .lineLimit(2)
                    .minimumScaleFactor(0.8)

                separator
            }
            ForEach(Array(suggestions.enumerated()), id: \.offset) { index, suggestion in
                if index > 0 {
                    separator
                }
                // Not a Button: its action would also run when a long-press ends
                styledText(suggestion, fontSize: fontSize(for: suggestion, barWidth: width))
                    .lineLimit(1)
                    // The system font sets small letters further apart, so a smaller word can still be a little too wide
                    .minimumScaleFactor(0.5)
                    .foregroundColor(isDarkMode ? .white : Color(hex: "#333333"))
                    .frame(maxWidth: .infinity)
                    .frame(height: 40)
                    .contentShape(Rectangle())
                    .onTapGesture { onTap(index) }
                    .onLongPressGesture { onLongPress(index) }
                    .accessibilityLabel("\(erickText(suggestion.type.textKey, languageKey: languageKey)), \(suggestion.text)")
                    .accessibilityAddTraits(.isButton)
                    .accessibilityAction { onTap(index) }
                    .accessibilityAction(named: Text(erickText("Block this word", languageKey: languageKey))) {
                        onLongPress(index)
                    }
            }
        }
        .padding(.horizontal, Self.innerPadding)
        .background(
            Capsule()
                .fill(isPureBlack ? AmoledColors.raised : isDarkMode ? Color(hex: "#323232").opacity(0.96) : Color.white.opacity(0.96))
                .shadow(color: .black.opacity(0.08), radius: 6, y: 2)
        )
        .frame(maxWidth: .infinity, alignment: .center)
        .padding(.horizontal, Self.outerPadding)
    }
}

private extension Suggestion {
    // Kotlin counts UTF-16 units, as NSString does
    var typedLetters: String { (text as NSString).substring(to: Int(typedLength)) }
    var addedLetters: String { (text as NSString).substring(from: Int(typedLength)) }
}

struct KeyboardBlockPromptBar: View {
    let prompt: BlockPrompt
    let isDarkMode: Bool
    let isPureBlack: Bool
    let languageKey: String
    var previewSize: TextSizePreset = .default_
    /// Whether the button of the phrase wheel takes a part of the bar.
    var isNarrow: Bool = false
    var onConfirm: () -> Void
    var onCancel: () -> Void

    private var textColor: Color {
        isDarkMode ? .white : Color(hex: "#333333")
    }

    private var buttonTitles: [String] {
        if case .confirm = prompt { return ["Block", "Cancel"] }
        return []
    }

    /// The question and its buttons have one size: that of `previewSize`, or less when they do not fit.
    private func fontSize(barWidth: CGFloat) -> CGFloat {
        let font = UIFont.systemFont(ofSize: Self.fontSize)
        let boldFont = UIFont.systemFont(ofSize: Self.fontSize, weight: .bold)
        let text = prompt.text(languageKey: languageKey)
        // The question breaks before its last word
        let lastSpace = text.lastIndex(of: " ") ?? text.startIndex
        let lines = [String(text[..<lastSpace]), String(text[lastSpace...]).trimmingCharacters(in: .whitespaces)]
        let gaps = Self.spacing * CGFloat(buttonTitles.count)
        let textWidth = KeyboardFonts.width(of: text, font: font)
        let longestLineWidth = lines.map { KeyboardFonts.width(of: $0, font: font) }.max() ?? 0
        let buttonTextWidths = buttonTitles.map {
            KeyboardFonts.width(of: erickText($0, languageKey: languageKey), font: boldFont)
        }
        let maxWidth = barWidth - 2 * (Self.innerPadding + Self.outerPadding) - gaps - 1
        let scale = CGFloat(TextFit.shared.question(
            textWidth: Float(textWidth),
            longestLineWidth: Float(longestLineWidth),
            lineHeight: Float(font.lineHeight),
            buttonTextWidths: buttonTextWidths.map { KotlinFloat(float: Float($0)) },
            buttonPadding: Float(Self.buttonPadding * 2),
            minButtonWidth: Float(Self.minButtonWidth),
            maxWidth: Float(maxWidth),
            maxHeight: Float(topBarHeight),
            preset: previewSize,
            minScale: isNarrow ? TextFit.shared.MIN_NARROW_QUESTION_SCALE : 1
        ))
        return Self.fontSize * scale
    }

    private static let fontSize: CGFloat = 14
    private static let spacing: CGFloat = 4
    private static let buttonPadding: CGFloat = 8
    private static let minButtonWidth: CGFloat = 44
    private static let innerPadding: CGFloat = 12
    private static let outerPadding: CGFloat = 8

    var body: some View {
        GeometryReader { geometry in
            bar(fontSize: fontSize(barWidth: geometry.size.width))
        }
        .frame(height: topBarHeight)
    }

    private func bar(fontSize: CGFloat) -> some View {
        HStack(spacing: Self.spacing) {
            Text(prompt.text(languageKey: languageKey))
                .font(.system(size: fontSize))
                .lineLimit(2)
                .minimumScaleFactor(0.8)
                .frame(maxWidth: .infinity)
            if case .confirm = prompt {
                promptButton("Block", fontSize: fontSize, action: onConfirm)
                promptButton("Cancel", fontSize: fontSize, action: onCancel)
            }
        }
        .foregroundColor(textColor)
        .frame(height: 40)
        .padding(.horizontal, Self.innerPadding)
        .background(
            Capsule()
                .fill(isPureBlack ? AmoledColors.raised : isDarkMode ? Color(hex: "#323232").opacity(0.96) : Color.white.opacity(0.96))
                .shadow(color: .black.opacity(0.08), radius: 6, y: 2)
        )
        .padding(.horizontal, Self.outerPadding)
    }

    private func promptButton(_ title: String, fontSize: CGFloat, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            Text(erickText(title, languageKey: languageKey))
                .font(.system(size: fontSize, weight: .bold))
                .lineLimit(1)
                .fixedSize()
                .padding(.horizontal, Self.buttonPadding)
                .frame(minWidth: Self.minButtonWidth)
                .frame(height: 40)
                .contentShape(Rectangle())
        }
        .buttonStyle(.plain)
    }
}

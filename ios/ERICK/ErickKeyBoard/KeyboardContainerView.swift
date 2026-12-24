import SwiftUI
import SharedKeyboard

struct KeyboardContainerView: View {
    @AppStorage("keyboard_language", store: SettingsView.appGroupDefaults) private var keyboardLanguage: String = "english"
    @ObservedObject var viewModel: KeyboardViewModel
    var onTouch: (Float, Float, Bool, Bool, Bool) -> Void
    var onSettingsChanged: () -> Void
    var onSuggestionTapped: (Int) -> Void
    var onSuggestionLongPressed: (Int) -> Void
    var onBlockConfirmed: () -> Void
    var onBlockCancelled: () -> Void
    var onEmojiButtonTapped: () -> Void
    var onEmojiCommitText: (String) -> Void
    var onEmojiBackspacePressStarted: () -> Void
    var onEmojiBackspacePressEnded: () -> Void
    var onNumpadButtonTapped: () -> Void
    var onNumpadKey: (NumpadKey) -> Void
    var onNumpadBackspacePressStarted: () -> Void
    var onNumpadBackspacePressEnded: () -> Void
    var onNumpadBackspacePressCancelled: () -> Void

    @State private var showSettings = false

    var body: some View {
        ZStack(alignment: .top) {
            themeBackground
                .ignoresSafeArea()

            // Unlike the color of the theme, the photo stays out of the area below the keyboard
            if let photo = viewModel.backgroundPhoto {
                Color.clear
                    .overlay(Image(uiImage: photo).resizable().scaledToFill())
                    .overlay(viewModel.backgroundOverlay, ignoresSafeAreaEdges: [])
                    .clipped()
                    .allowsHitTesting(false)
                    .accessibilityHidden(true)
            }

            GeometryReader { geometry in
                let horizontalPadding: CGFloat = 16
                let controlSpacing: CGFloat = 18
                let topInset: CGFloat = 52
                let bottomInset: CGFloat = 8
                let availableWidth = geometry.size.width - (horizontalPadding * 2) - controlSpacing
                let availableHeight = geometry.size.height - topInset - bottomInset
                let rightSize = min(availableHeight, availableWidth / 2.08)
                // The left dial is a little taller than the dial area when the height is the limit. It may use the
                // bottom inset, but not more, or the keyboard's edge clips it. The wheel fills 0.98 of its frame.
                let leftSize = min(rightSize * 1.08, (availableHeight + bottomInset * 2) / 0.98)
                let totalControlsWidth = leftSize + rightSize + controlSpacing

                Group {
                    if viewModel.keyboardMode == .emoji {
                        EmojiPanelView(
                            recentEmojis: viewModel.recentEmojis,
                            isDarkMode: viewModel.isDarkMode,
                            isPureBlack: viewModel.isPureBlack,
                            hasPhoto: hasPhoto,
                            languageKey: keyboardLanguage,
                            onCommitText: onEmojiCommitText,
                            onReturnToKeyboard: onEmojiButtonTapped,
                            onBackspacePressStarted: onEmojiBackspacePressStarted,
                            onBackspacePressEnded: onEmojiBackspacePressEnded
                        )
                        .frame(width: geometry.size.width - (horizontalPadding * 2), height: availableHeight)
                        .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .center)
                    } else if viewModel.keyboardMode == .numpad {
                        NumpadPanelView(
                            isDarkMode: viewModel.isDarkMode,
                            isPureBlack: viewModel.isPureBlack,
                            fontPreference: viewModel.fontPreference,
                            languageKey: keyboardLanguage,
                            onKey: onNumpadKey,
                            onBackspacePressStarted: onNumpadBackspacePressStarted,
                            onBackspacePressEnded: onNumpadBackspacePressEnded,
                            onBackspacePressCancelled: onNumpadBackspacePressCancelled
                        )
                        .frame(width: geometry.size.width - (horizontalPadding * 2), height: availableHeight)
                        .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .center)
                    } else {
                        HStack(spacing: controlSpacing) {
                            JoystickView(
                                isRightSide: viewModel.isLeftHanded,
                                activeDirection: viewModel.leftDirection != .none ? viewModel.leftDirection : viewModel.lockedLeftDirection,
                                keyboardMode: viewModel.keyboardMode,
                                isEfficiency: viewModel.isEfficiency,
                                sixSectionMode: viewModel.sixSectionMode,
                                colorPaletteKey: viewModel.colorPaletteKey,
                                fontPreference: viewModel.fontPreference,
                                customNormalSections: viewModel.customNormalSections,
                                customShiftedSections: viewModel.customShiftedSections,
                                paletteRefreshToken: viewModel.paletteRefreshToken,
                                isPureBlack: viewModel.isPureBlack,
                                controllerStickNormalized: viewModel.leftControllerStickNormalized
                            ) { dx, dy, isDownOrMove, isUp in
                                onTouch(dx, dy, true, isDownOrMove, isUp)
                            }
                            .frame(width: leftSize, height: leftSize)

                            JoystickView(
                                isRightSide: !viewModel.isLeftHanded,
                                activeDirection: viewModel.rightDirection,
                                keyboardMode: viewModel.keyboardMode,
                                isEfficiency: viewModel.isEfficiency,
                                sixSectionMode: viewModel.sixSectionMode,
                                colorPaletteKey: viewModel.colorPaletteKey,
                                fontPreference: viewModel.fontPreference,
                                customNormalSections: viewModel.customNormalSections,
                                customShiftedSections: viewModel.customShiftedSections,
                                paletteRefreshToken: viewModel.paletteRefreshToken,
                                isPureBlack: viewModel.isPureBlack,
                                controllerStickNormalized: viewModel.rightControllerStickNormalized
                            ) { dx, dy, isDownOrMove, isUp in
                                onTouch(dx, dy, false, isDownOrMove, isUp)
                            }
                            .frame(width: rightSize, height: rightSize)
                            .offset(x: -6)
                        }
                        .frame(width: totalControlsWidth, height: availableHeight, alignment: .center)
                        .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .center)
                    }
                }
                .padding(.top, topInset)
                .padding(.bottom, bottomInset)
                .padding(.horizontal, horizontalPadding)
            }
            .allowsHitTesting(!showSettings)

            HStack(spacing: 0) {
                panelButton(
                    for: .emoji,
                    title: "😀",
                    titleSize: 22,
                    openLabel: "emoji_button_open",
                    backLabel: "emoji_button_back_abc",
                    action: onEmojiButtonTapped
                )

                panelButton(
                    for: .numpad,
                    title: "123",
                    titleSize: 13,
                    openLabel: "Open number pad",
                    backLabel: "Return to keyboard",
                    action: onNumpadButtonTapped
                )
                .padding(.leading, 4)

                ZStack {
                    if !viewModel.keyboardMode.isPanel && !viewModel.previewItems.isEmpty {
                        KeyboardPreviewBar(
                            items: viewModel.previewItems,
                            highlightedIndex: viewModel.highlightedPreviewIndex,
                            isDarkMode: viewModel.isDarkMode,
                            isPureBlack: viewModel.isPureBlack,
                            fontPreference: viewModel.fontPreference
                        )
                    } else if !viewModel.keyboardMode.isPanel && viewModel.bothDialsAtHome, let blockPrompt = viewModel.blockPrompt {
                        KeyboardBlockPromptBar(
                            prompt: blockPrompt,
                            isDarkMode: viewModel.isDarkMode,
                            isPureBlack: viewModel.isPureBlack,
                            languageKey: keyboardLanguage,
                            onConfirm: onBlockConfirmed,
                            onCancel: onBlockCancelled
                        )
                    } else if !viewModel.keyboardMode.isPanel && viewModel.bothDialsAtHome && !viewModel.suggestions.isEmpty {
                        KeyboardSuggestionBar(
                            suggestionContextLabel: viewModel.suggestionContextLabel,
                            suggestions: viewModel.suggestions,
                            isDarkMode: viewModel.isDarkMode,
                            isPureBlack: viewModel.isPureBlack,
                            languageKey: keyboardLanguage,
                            onTap: onSuggestionTapped,
                            onLongPress: onSuggestionLongPressed
                        )
                    }
                }
                .frame(maxWidth: .infinity)

                Button(action: {
                    withAnimation {
                        showSettings = true
                    }
                }) {
                    Image(systemName: "gear")
                        .font(.system(size: 20))
                        .foregroundColor(viewModel.isPureBlack ? .white : .gray)
                        .frame(width: hasPhoto ? 36 : nil, height: hasPhoto ? 32 : nil)
                        .background(Capsule().fill(hasPhoto ? raisedSurface : .clear))
                }
                .frame(width: 36)
            }
            .frame(height: 40)
            .padding(.horizontal, 4)

            if let floatingBadge {
                Text(floatingBadge.text)
                    .font(.system(size: floatingBadge.text == "#↑" ? 14 : 16, weight: .bold, design: .rounded))
                    .foregroundColor(floatingBadge.color)
                    .padding(.horizontal, floatingBadge.text.count > 1 ? 12 : 14)
                    .frame(height: 28)
                    .background(
                        Capsule()
                            .fill(viewModel.isPureBlack ? AmoledColors.raised : viewModel.isDarkMode ? Color(hex: "#323232").opacity(0.98) : Color.white.opacity(0.98))
                            .shadow(color: .black.opacity(0.08), radius: 6, y: 2)
                    )
                    .padding(.top, 44)
                    .transition(.opacity)
            }

            if showSettings {
                SettingsView(onClose: {
                    withAnimation {
                        showSettings = false
                    }
                }, onSettingsChanged: {
                    onSettingsChanged()
                })
                // The overlay has no background of its own: without one the dials show through
                .background(viewModel.isPureBlack || hasPhoto ? themeBackground : Color.clear)
                // Its text and surfaces follow the keyboard's theme, not the phone's
                .environment(\.colorScheme, viewModel.isDarkMode ? .dark : .light)
                .transition(.move(edge: .bottom))
                .zIndex(1)
            }
        }
    }

    private var hasPhoto: Bool { viewModel.backgroundPhoto != nil }

    private var themeBackground: Color {
        viewModel.isPureBlack ? AmoledColors.background : viewModel.isDarkMode ? Color(hex: "#1E1E1E") : Color(hex: "#ECEFF1")
    }

    private var raisedSurface: Color {
        viewModel.isPureBlack ? AmoledColors.raised : viewModel.isDarkMode ? Color(hex: "#323232").opacity(0.96) : Color.white.opacity(0.96)
    }

    /// The button of a panel in the top bar. It shows `ABC` while its own panel is open.
    private func panelButton(
        for panel: WheelMode,
        title: String,
        titleSize: CGFloat,
        openLabel: String,
        backLabel: String,
        action: @escaping () -> Void
    ) -> some View {
        let isOpen = viewModel.keyboardMode == panel
        return Button(action: action) {
            Text(isOpen ? "ABC" : title)
                .font(.system(size: isOpen ? 13 : titleSize, weight: .bold, design: .rounded))
                .foregroundColor(viewModel.isDarkMode ? .white : Color(hex: "#1E1E1E"))
                .frame(width: 36, height: 32)
                .background(
                    Capsule()
                        .fill(raisedSurface)
                )
        }
        .buttonStyle(.plain)
        .accessibilityLabel(erickText(isOpen ? backLabel : openLabel, languageKey: keyboardLanguage))
        .frame(width: 36, alignment: .center)
        .animation(.easeInOut(duration: 0.15), value: viewModel.keyboardMode)
    }

    private var floatingBadge: (text: String, color: Color)? {
        switch viewModel.keyboardMode {
        case .shifted:
            return ("↑", viewModel.isDarkMode ? .white : Color(hex: "#333333"))
        case .capsLocked:
            return ("↑↑", Color(hex: "#D32F2F"))
        case .symbols:
            return ("#", Color(hex: "#FF9800"))
        case .symbolsShifted:
            return ("#↑", Color(hex: "#FF9800"))
        case .normal, .emoji, .numpad:
            return nil
        }
    }
}

private struct KeyboardPreviewBar: View {
    let items: [KeyboardPreviewItem]
    let highlightedIndex: Int?
    var isDarkMode: Bool = false
    var isPureBlack: Bool = false
    var fontPreference: String = "system"

    private func resolvedPreviewFont(size: CGFloat, weight: Font.Weight) -> Font {
        switch fontPreference {
        case "verdana":
            return .custom("Verdana", size: size).weight(weight)
        case "georgia":
            return .custom("Georgia", size: size).weight(weight)
        case "opendyslexic":
            return .custom("OpenDyslexic", size: size).weight(weight)
        default:
            return .system(size: size, weight: weight, design: .rounded)
        }
    }

    private var strokeColor: Color {
        isDarkMode ? .white : .black
    }

    var body: some View {
        HStack(spacing: 8) {
            ForEach(Array(items.enumerated()), id: \.offset) { index, item in
                let font = resolvedPreviewFont(
                    size: highlightedIndex == index ? 21 : 17,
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
                .frame(minWidth: 20)
                .scaleEffect(highlightedIndex == index ? 1.08 : 1.0)
                .animation(.easeInOut(duration: 0.12), value: highlightedIndex)
            }
        }
        .padding(.horizontal, 14)
        .padding(.vertical, 4)
        .background(
            Capsule()
                .fill(isPureBlack ? AmoledColors.raised : isDarkMode ? Color(hex: "#323232").opacity(0.96) : Color.white.opacity(0.96))
                .shadow(color: .black.opacity(0.08), radius: 6, y: 2)
        )
        .frame(maxWidth: .infinity, alignment: .center)
    }

    private static let strokeOffsets: [(CGFloat, CGFloat)] = {
        let width: CGFloat = 0.8
        return [
            (-width, -width), (0, -width), (width, -width),
            (-width, 0),                    (width, 0),
            (-width, width),  (0, width),  (width, width)
        ]
    }()
}

private struct KeyboardSuggestionBar: View {
    let suggestionContextLabel: String
    let suggestions: [String]
    var isDarkMode: Bool = false
    var isPureBlack: Bool = false
    let languageKey: String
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

    var body: some View {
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
            ForEach(Array(suggestions.enumerated()), id: \.offset) { index, word in
                if index > 0 {
                    separator
                }
                // Not a Button: its action would also run when a long-press ends
                Text(word)
                    .font(.system(size: 16, weight: .medium))
                    .foregroundColor(isDarkMode ? .white : Color(hex: "#333333"))
                    .frame(maxWidth: .infinity)
                    .frame(height: 40)
                    .contentShape(Rectangle())
                    .onTapGesture { onTap(index) }
                    .onLongPressGesture { onLongPress(index) }
                    .accessibilityAddTraits(.isButton)
                    .accessibilityAction { onTap(index) }
                    .accessibilityAction(named: Text(erickText("Block this word", languageKey: languageKey))) {
                        onLongPress(index)
                    }
            }
        }
        .padding(.horizontal, 12)
        .background(
            Capsule()
                .fill(isPureBlack ? AmoledColors.raised : isDarkMode ? Color(hex: "#323232").opacity(0.96) : Color.white.opacity(0.96))
                .shadow(color: .black.opacity(0.08), radius: 6, y: 2)
        )
        .frame(maxWidth: .infinity, alignment: .center)
        .padding(.horizontal, 8)
    }
}

private struct KeyboardBlockPromptBar: View {
    let prompt: BlockPrompt
    let isDarkMode: Bool
    let isPureBlack: Bool
    let languageKey: String
    var onConfirm: () -> Void
    var onCancel: () -> Void

    private var textColor: Color {
        isDarkMode ? .white : Color(hex: "#333333")
    }

    var body: some View {
        HStack(spacing: 4) {
            Text(prompt.text(languageKey: languageKey))
                .font(.system(size: 14))
                .lineLimit(2)
                .minimumScaleFactor(0.8)
                .frame(maxWidth: .infinity)
            if case .confirm = prompt {
                promptButton("Block", action: onConfirm)
                promptButton("Cancel", action: onCancel)
            }
        }
        .foregroundColor(textColor)
        .frame(height: 40)
        .padding(.horizontal, 12)
        .background(
            Capsule()
                .fill(isPureBlack ? AmoledColors.raised : isDarkMode ? Color(hex: "#323232").opacity(0.96) : Color.white.opacity(0.96))
                .shadow(color: .black.opacity(0.08), radius: 6, y: 2)
        )
        .padding(.horizontal, 8)
    }

    private func promptButton(_ title: String, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            Text(erickText(title, languageKey: languageKey))
                .font(.system(size: 14, weight: .bold))
                .lineLimit(1)
                .fixedSize()
                .padding(.horizontal, 8)
                .frame(minWidth: 44)
                .frame(height: 40)
                .contentShape(Rectangle())
        }
        .buttonStyle(.plain)
    }
}

import SwiftUI
import SharedKeyboard

struct KeyboardContainerView: View {
    @AppStorage("keyboard_language", store: SettingsView.appGroupDefaults) private var keyboardLanguage: String = "english"
    @ObservedObject var viewModel: KeyboardViewModel
    var onTouch: (Float, Float, Bool, Bool, Bool) -> Void
    var onTouchCancelled: (Bool) -> Void
    var onSettingsOpened: () -> Void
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
    var onGamerButtonTapped: () -> Void
    var onGamerTouch: (Float, Float, GamerTouch) -> Void
    var onGamerFieldChosen: (Direction) -> Void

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
                let topInset: CGFloat = 52
                let bottomInset: CGFloat = 8
                let availableHeight = geometry.size.height - topInset - bottomInset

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
                    .padding(.top, topInset)
                    .padding(.bottom, bottomInset)
                    .padding(.horizontal, horizontalPadding)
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
                    .padding(.top, topInset)
                    .padding(.bottom, bottomInset)
                    .padding(.horizontal, horizontalPadding)
                } else if viewModel.keyboardMode == .gamer, let wheel = viewModel.gamerWheel {
                    GamerWheelView(
                        wheel: wheel,
                        isDarkMode: viewModel.isDarkMode,
                        isPureBlack: viewModel.isPureBlack,
                        fontPreference: viewModel.fontPreference,
                        onTouch: onGamerTouch,
                        onFieldChosen: onGamerFieldChosen
                    )
                    .frame(width: geometry.size.width - (horizontalPadding * 2), height: availableHeight)
                    .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .center)
                    .padding(.top, topInset)
                    .padding(.bottom, bottomInset)
                    .padding(.horizontal, horizontalPadding)
                } else {
                    KeyboardDialRow(viewModel: viewModel, keyboardSize: geometry.size, onTouch: onTouch, onTouchCancelled: onTouchCancelled)
                }
            }
            .allowsHitTesting(!viewModel.showSettings)

            HStack(spacing: 0) {
                panelButton(
                    for: .emoji,
                    title: Text("😀"),
                    titleSize: 22,
                    openLabel: "emoji_button_open",
                    backLabel: "emoji_button_back_abc",
                    action: onEmojiButtonTapped
                )

                panelButton(
                    for: .numpad,
                    title: Text("123"),
                    titleSize: 13,
                    openLabel: "Open number pad",
                    backLabel: "Return to keyboard",
                    action: onNumpadButtonTapped
                )
                .padding(.leading, 4)

                if viewModel.isGamerModeEnabled {
                    panelButton(
                        for: .gamer,
                        title: Image(systemName: "gamecontroller.fill"),
                        titleSize: 16,
                        openLabel: "Open phrase wheel",
                        backLabel: "Return to keyboard",
                        action: onGamerButtonTapped
                    )
                    .padding(.leading, 4)
                }

                ZStack {
                    if !viewModel.keyboardMode.isPanel && !viewModel.previewItems.isEmpty {
                        KeyboardPreviewBar(
                            items: viewModel.previewItems,
                            highlightedIndex: viewModel.highlightedPreviewIndex,
                            isDarkMode: viewModel.isDarkMode,
                            isPureBlack: viewModel.isPureBlack,
                            fontPreference: viewModel.fontPreference,
                            previewSize: viewModel.previewSize,
                            highEmphasis: viewModel.highEmphasisPreview
                        )
                    } else if !viewModel.keyboardMode.isPanel && viewModel.bothDialsAtHome, let blockPrompt = viewModel.blockPrompt {
                        KeyboardBlockPromptBar(
                            prompt: blockPrompt,
                            isDarkMode: viewModel.isDarkMode,
                            isPureBlack: viewModel.isPureBlack,
                            languageKey: keyboardLanguage,
                            previewSize: viewModel.previewSize,
                            isNarrow: viewModel.isGamerModeEnabled,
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
                            previewSize: viewModel.previewSize,
                            onTap: onSuggestionTapped,
                            onLongPress: onSuggestionLongPressed
                        )
                    }
                }
                .frame(maxWidth: .infinity)

                Button(action: {
                    withAnimation {
                        viewModel.showSettings = true
                    }
                    onSettingsOpened()
                }) {
                    Image(systemName: "gear")
                        .font(.system(size: 20))
                        .foregroundColor(viewModel.isPureBlack ? .white : .gray)
                        .frame(width: hasPhoto ? 36 : nil, height: hasPhoto ? 32 : nil)
                        .background(Capsule().fill(hasPhoto ? raisedSurface : .clear))
                }
                .accessibilityLabel(erickText("Settings", languageKey: keyboardLanguage))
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
                    .accessibilityLabel(erickText(floatingBadge.name, languageKey: keyboardLanguage))
                    .transition(.opacity)
            }

            if viewModel.showSettings {
                SettingsView(onClose: {
                    withAnimation {
                        viewModel.showSettings = false
                    }
                }, onSettingsChanged: {
                    onSettingsChanged()
                })
                // The overlay has no background of its own: without one the dials show through
                .background(themeBackground)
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
        title: some View,
        titleSize: CGFloat,
        openLabel: String,
        backLabel: String,
        action: @escaping () -> Void
    ) -> some View {
        let isOpen = viewModel.keyboardMode == panel
        return Button(action: action) {
            Group {
                if isOpen {
                    Text("ABC")
                } else {
                    title
                }
            }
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

    /// `name` is what VoiceOver says for the signs.
    private var floatingBadge: (text: String, color: Color, name: String)? {
        switch viewModel.keyboardMode {
        case .shifted:
            return ("↑", viewModel.isDarkMode ? .white : Color(hex: "#333333"), "Shift mode active")
        case .capsLocked:
            return ("↑↑", Color(hex: "#D32F2F"), "Caps Lock active")
        case .symbols:
            return ("#", Color(hex: "#FF9800"), "Symbols mode active")
        case .symbolsShifted:
            return ("#↑", Color(hex: "#FF9800"), "Symbols shifted mode active")
        case .normal, .emoji, .numpad, .gamer:
            return nil
        }
    }
}

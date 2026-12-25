import SwiftUI
import SharedKeyboard

/// The number pad. It fills the dial area, and the shared `NumpadLayout` owns its keys.
struct NumpadPanelView: View {
    let isDarkMode: Bool
    let isPureBlack: Bool
    let fontPreference: String
    let languageKey: String
    var onKey: (NumpadKey) -> Void
    var onBackspacePressStarted: () -> Void
    var onBackspacePressEnded: () -> Void
    var onBackspacePressCancelled: () -> Void

    // The container makes a new view each time the pad opens, so the pad opens on the first page
    @State private var pageIndex = 0
    @GestureState private var isBackspaceTouched = false

    var body: some View {
        let pages = NumpadLayout.shared.pages
        VStack(spacing: 0) {
            ForEach(Array(pages[pageIndex].enumerated()), id: \.offset) { _, row in
                HStack(spacing: 0) {
                    ForEach(Array(row.enumerated()), id: \.offset) { _, key in
                        keyView(for: key, pageCount: pages.count)
                            .accessibilityLabel(Text(erickText(key.spokenName, languageKey: languageKey)))
                            .speechAlwaysIncludesPunctuation()
                    }
                }
            }
        }
        // Digits keep their order when the phone uses a right-to-left language
        .environment(\.layoutDirection, .leftToRight)
        // The system can cancel a touch without onEnded; the backspace must not keep deleting then.
        // The cancel waits for the next turn of the run loop, so that onEnded of a normal tap comes first.
        .onChange(of: isBackspaceTouched) { _, isTouched in
            if !isTouched { DispatchQueue.main.async(execute: onBackspacePressCancelled) }
        }
    }

    @ViewBuilder
    private func keyView(for key: NumpadKey, pageCount: Int) -> some View {
        if key.action == .backspace {
            keyFace(for: key)
                .gesture(
                    // onChanged repeats while the finger moves; the state machine ignores a second press
                    DragGesture(minimumDistance: 0)
                        .updating($isBackspaceTouched) { _, isTouched, _ in isTouched = true }
                        .onChanged { _ in onBackspacePressStarted() }
                        .onEnded { _ in onBackspacePressEnded() }
                )
                .accessibilityElement(children: .ignore)
                .accessibilityAddTraits(.isButton)
                .accessibilityAction {
                    onBackspacePressStarted()
                    onBackspacePressEnded()
                }
        } else {
            Button {
                onKey(key)
                if key.action == .changePage {
                    pageIndex = (pageIndex + 1) % pageCount
                }
            } label: {
                keyFace(for: key)
            }
            .buttonStyle(.plain)
        }
    }

    private func keyFace(for key: NumpadKey) -> some View {
        Text(erickText(key.label, languageKey: languageKey))
            .font(keyFont)
            .lineLimit(1)
            .minimumScaleFactor(0.5)
            .foregroundColor(isDarkMode ? .white : Color(hex: "#1E1E1E"))
            .padding(.horizontal, 4)
            .padding(.vertical, -KeyboardFonts.spareHeight(preference: fontPreference, size: Self.keyFontSize) / 2)
            .frame(maxWidth: .infinity, maxHeight: .infinity)
            .background(
                RoundedRectangle(cornerRadius: 10, style: .continuous)
                    .fill(isPureBlack ? AmoledColors.raised : isDarkMode ? Color(hex: "#323232").opacity(0.96) : Color.white.opacity(0.96))
            )
            .padding(.horizontal, 3)
            .padding(.vertical, 2)
            // The space between two keys belongs to the keys, so a touch there still counts
            .contentShape(Rectangle())
    }

    private static let keyFontSize: CGFloat = 22

    private var keyFont: Font {
        switch fontPreference {
        case "verdana":
            return .custom("Verdana", size: Self.keyFontSize).weight(.semibold)
        case "georgia":
            return .custom("Georgia", size: Self.keyFontSize).weight(.semibold)
        case "opendyslexic":
            return .custom(KeyboardFonts.openDyslexic, size: Self.keyFontSize).weight(.semibold)
        default:
            return .system(size: Self.keyFontSize, weight: .semibold, design: .rounded)
        }
    }
}

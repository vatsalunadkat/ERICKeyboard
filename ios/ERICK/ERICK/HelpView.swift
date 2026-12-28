import SwiftUI
import SharedKeyboard

struct HelpView: View {
    @Environment(\.erickLanguageKey) private var keyboardLanguage
    @AppStorage(LearningProgressStore.quickstartCompletedKey) private var quickstartCompleted = false
    @AppStorage(LearningProgressStore.quickstartDismissedKey) private var quickstartDismissed = false
    @AppStorage("layout_type", store: SettingsView.appGroupDefaults) private var layoutType: String = "logical"
    @AppStorage("six_section_dial", store: SettingsView.appGroupDefaults) private var sixSectionDial: Bool = false
    @State private var expandedSections: Set<HelpSectionID> = [.chords, .utility]
    @State private var replayQuickstartStep = 0
    @State private var showQuickstart = false

    private var sixSectionSwipes: [UtilitySwipe] {
        PracticeLessons.shared.sixSectionSwipes(language: sharedKeyboardLanguage(for: keyboardLanguage))
    }

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 16) {
                helpSection(title: erickText("Start Here", languageKey: keyboardLanguage)) {
                    VStack(alignment: .leading, spacing: 12) {
                        Text(erickText("Use this order so you only learn the next thing you need.", languageKey: keyboardLanguage))
                        HelpBullet(text: erickText("Open Quickstart for the core dial model.", languageKey: keyboardLanguage))
                        HelpBullet(text: erickText("Use Practice Lessons for guided drills instead of memorizing rules here.", languageKey: keyboardLanguage))
                        Button {
                            replayQuickstartStep = 0
                            showQuickstart = true
                        } label: {
                            Text(erickText("Replay Quickstart", languageKey: keyboardLanguage))
                                .font(.headline)
                                .frame(maxWidth: .infinity)
                                .padding(.vertical, 10)
                        }
                        .buttonStyle(.borderedProminent)

                        NavigationLink(destination: PracticeHubView()) {
                            Text(erickText("Open Practice Lessons", languageKey: keyboardLanguage))
                                .font(.headline)
                                .frame(maxWidth: .infinity)
                                .padding(.vertical, 10)
                        }
                        .buttonStyle(.borderedProminent)
                    }
                }

                ExpandableHelpSection(
                    title: erickText("Who ERICK Can Help", languageKey: keyboardLanguage),
                    summary: erickText("Examples across physical access, cognitive support, and everyday use.", languageKey: keyboardLanguage),
                    isExpanded: binding(for: .benefits)
                ) {
                    BenefitsOverviewContent()
                }

                ExpandableHelpSection(
                    title: erickText("Chord Mechanics", languageKey: keyboardLanguage),
                    summary: erickText("Left picks the row. Right picks the letter. Let go of the right dial to type.", languageKey: keyboardLanguage),
                    isExpanded: binding(for: .chords)
                ) {
                    HelpBullet(text: erickText("Move the left dial first to reveal a row.", languageKey: keyboardLanguage))
                    HelpBullet(text: erickText("Move the right dial to the character you want.", languageKey: keyboardLanguage))
                    HelpBullet(text: erickText("Let go of the right dial to type the letter.", languageKey: keyboardLanguage))
                    HelpBullet(text: erickText("Watch the preview bar instead of trying to memorize every row.", languageKey: keyboardLanguage))
                    // A custom layout has only the characters that the user gave it, and it works only with 8 sections
                    if sixSectionDial || layoutType != "custom" {
                        HelpBullet(text: erickText("With 8 sections, the special letters are on the letter dials. With 6 sections, they are in Symbols: swipe up and left with the right dial.", languageKey: keyboardLanguage))
                    }
                }

                ExpandableHelpSection(
                    title: erickText("6-Section Utility Wheel", languageKey: keyboardLanguage),
                    summary: sixSectionSwipes.map { "\($0.direction): \($0.action)" }.joined(separator: ", "),
                    isExpanded: binding(for: .utility)
                ) {
                    ForEach(sixSectionSwipes, id: \.direction) { swipe in
                        HelpMappingRow(direction: swipe.direction, action: swipe.action)
                    }
                    Text(erickText("In 8-section mode, the right dial exposes the full 8-direction utility wheel.", languageKey: keyboardLanguage))
                        .font(.footnote)
                        .foregroundColor(.secondary)
                }

                ExpandableHelpSection(
                    title: erickText("Input Modes", languageKey: keyboardLanguage),
                    summary: erickText("Quick Type is fastest. Steady Type is more deliberate. One-Handed locks the left-side row.", languageKey: keyboardLanguage),
                    isExpanded: binding(for: .modes)
                ) {
                    HelpBullet(text: "\(erickText("Quick Type", languageKey: keyboardLanguage)): \(erickText("ERICK types the letter when you let go of the right dial. When you let go of the left dial first, ERICK types no letter.", languageKey: keyboardLanguage))")
                    HelpBullet(text: "\(erickText("Steady Type", languageKey: keyboardLanguage)): \(erickText("ERICK types one letter when you let go of one of the two dials. Before the next letter, both dials must be in the center.", languageKey: keyboardLanguage))")
                    HelpBullet(text: erickText("One-Handed locks the row of the left dial when you let go, so you can finish the letter with the right dial.", languageKey: keyboardLanguage))
                }

                ExpandableHelpSection(
                    title: erickText("Layouts and Predictions", languageKey: keyboardLanguage),
                    summary: erickText("Logical is easiest to learn. Efficiency is faster later. Predictions appear at rest.", languageKey: keyboardLanguage),
                    isExpanded: binding(for: .layouts)
                ) {
                    HelpBullet(text: erickText("Logical keeps the alphabet easy to learn.", languageKey: keyboardLanguage))
                    HelpBullet(text: erickText("Efficiency optimizes common English letters.", languageKey: keyboardLanguage))
                    HelpBullet(text: erickText("Custom layouts stay available in 8-section mode.", languageKey: keyboardLanguage))
                    HelpBullet(text: erickText("When both dials rest at center, ERICK shows up to three predictions.", languageKey: keyboardLanguage))
                }

                ExpandableHelpSection(
                    title: erickText("How Suggestions Work", languageKey: keyboardLanguage),
                    summary: erickText("What a tap does, and how ERICK learns your words.", languageKey: keyboardLanguage),
                    isExpanded: binding(for: .suggestions)
                ) {
                    HelpBullet(text: erickText("While you type a word, a tap on a suggestion replaces what you typed. The bold letters are the ones that it adds.", languageKey: keyboardLanguage))
                    HelpBullet(text: erickText("A line under a word marks a correction: a tap changes letters or accents that you typed.", languageKey: keyboardLanguage))
                    HelpBullet(text: erickText("After a complete word, a tap adds the next word.", languageKey: keyboardLanguage))
                    HelpBullet(text: erickText("ERICK learns the words you type and suggests them.", languageKey: keyboardLanguage))
                    HelpBullet(text: erickText(PrivacyTexts.shared.NOT_SENT, languageKey: keyboardLanguage))
                    HelpBullet(text: erickText("ERICK also learns which words you type one after the other. It learns nothing in a password field.", languageKey: keyboardLanguage))
                    HelpBullet(text: erickText("See, add, or delete these words in Settings, Prediction, Learned Words.", languageKey: keyboardLanguage))
                    HelpBullet(text: erickText(PrivacyTexts.shared.IOS_BACKUP, languageKey: keyboardLanguage))
                }

                ExpandableHelpSection(
                    title: erickText("Text and Dial Size", languageKey: keyboardLanguage),
                    summary: erickText("Make the labels, the preview, or the dials larger in Settings, Accessibility.", languageKey: keyboardLanguage),
                    isExpanded: binding(for: .displaySizes)
                ) {
                    HelpBullet(text: erickText("Choose a larger label size when the letters on the dials are hard to read.", languageKey: keyboardLanguage))
                    HelpBullet(text: erickText("Choose a larger preview size when the characters or the suggestions in the top bar are hard to read.", languageKey: keyboardLanguage))
                    HelpBullet(text: erickText("Choose a larger dial size when you often miss a direction.", languageKey: keyboardLanguage))
                    HelpBullet(text: erickText("For the largest targets, turn on 6-Section Dial Mode. Its segments are larger than a dial size can make them.", languageKey: keyboardLanguage))
                    HelpBullet(text: erickText("In One-Handed mode the sizes work the same way. High Emphasis Preview helps you see the locked row.", languageKey: keyboardLanguage))
                    HelpBullet(text: erickText("With a controller you do not touch the dials, so a larger preview helps more than larger dials.", languageKey: keyboardLanguage))
                }

                ExpandableHelpSection(
                    title: erickText("Controller Typing", languageKey: keyboardLanguage),
                    summary: erickText("A controller mirrors the two dials with both analog sticks.", languageKey: keyboardLanguage),
                    isExpanded: binding(for: .controller)
                ) {
                    HelpBullet(text: erickText("Use both analog sticks the same way you use the touch dials.", languageKey: keyboardLanguage))
                    HelpBullet(text: erickText("Start controller drills only after the touch version feels comfortable.", languageKey: keyboardLanguage))
                }
            }
            .padding()
        }
        .navigationTitle(erickText("How to Type", languageKey: keyboardLanguage))
        .navigationBarTitleDisplayMode(.inline)
        .sheet(isPresented: $showQuickstart) {
            QuickstartView(
                currentStep: $replayQuickstartStep,
                onComplete: {
                    quickstartCompleted = true
                    quickstartDismissed = false
                    replayQuickstartStep = 0
                    showQuickstart = false
                },
                onSkip: {
                    quickstartDismissed = true
                    showQuickstart = false
                }
            )
        }
    }

    private func binding(for section: HelpSectionID) -> Binding<Bool> {
        Binding(
            get: { expandedSections.contains(section) },
            set: { isExpanded in
                if isExpanded {
                    expandedSections.insert(section)
                } else {
                    expandedSections.remove(section)
                }
            }
        )
    }

    @ViewBuilder
    private func helpSection(title: String, @ViewBuilder content: () -> some View) -> some View {
        VStack(alignment: .leading, spacing: 8) {
            Text(title)
                .font(.headline)
            content()
                .font(.body)
                .foregroundColor(.secondary)
        }
        .frame(maxWidth: .infinity, alignment: .leading)
        .padding()
        .background(Color(uiColor: .secondarySystemBackground))
        .cornerRadius(12)
    }
}

private enum HelpSectionID: Hashable {
    case benefits
    case chords
    case utility
    case modes
    case layouts
    case suggestions
    case displaySizes
    case controller
}

private struct ExpandableHelpSection<Content: View>: View {
    @Environment(\.erickLanguageKey) private var keyboardLanguage
    let title: String
    let summary: String
    @Binding var isExpanded: Bool
    let content: Content

    init(
        title: String,
        summary: String,
        isExpanded: Binding<Bool>,
        @ViewBuilder content: () -> Content
    ) {
        self.title = title
        self.summary = summary
        self._isExpanded = isExpanded
        self.content = content()
    }

    var body: some View {
        VStack(alignment: .leading, spacing: 10) {
            Button {
                isExpanded.toggle()
            } label: {
                HStack(alignment: .top, spacing: 12) {
                    VStack(alignment: .leading, spacing: 4) {
                        Text(title)
                            .font(.headline)
                            .foregroundColor(.primary)
                        Text(summary)
                            .font(.subheadline)
                            .foregroundColor(.secondary)
                            .multilineTextAlignment(.leading)
                    }
                    Spacer()
                    Image(systemName: isExpanded ? "chevron.up" : "chevron.down")
                        .foregroundColor(.secondary)
                        .accessibilityLabel(erickText(isExpanded ? "Collapse" : "Expand", languageKey: keyboardLanguage))
                }
                .frame(maxWidth: .infinity, alignment: .leading)
            }
            .buttonStyle(.plain)

            if isExpanded {
                VStack(alignment: .leading, spacing: 8) {
                    content
                }
            }
        }
        .frame(maxWidth: .infinity, alignment: .leading)
        .padding()
        .background(Color(uiColor: .secondarySystemBackground))
        .cornerRadius(12)
    }
}

private struct HelpBullet: View {
    let text: String

    var body: some View {
        HStack(alignment: .top, spacing: 10) {
            Text("•")
                .fontWeight(.bold)
                .accessibilityHidden(true)
            Text(text)
                .fixedSize(horizontal: false, vertical: true)
        }
        .foregroundColor(.secondary)
    }
}

private struct HelpMappingRow: View {
    let direction: String
    let action: String

    var body: some View {
        HStack(spacing: 12) {
            Text(direction)
                .font(.subheadline)
                .fontWeight(.bold)
                .frame(width: 120, alignment: .leading)
            Text(action)
                .foregroundColor(.secondary)
            Spacer(minLength: 0)
        }
    }
}


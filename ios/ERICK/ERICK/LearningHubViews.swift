import SwiftUI
import SharedKeyboard

struct QuickstartView: View {
    @Environment(\.erickLanguageKey) private var keyboardLanguage
    @Binding var currentStep: Int
    let onComplete: () -> Void
    let onSkip: () -> Void
    @State private var showDetails = false

    private var quickstartSteps: [QuickstartStep] {
        PracticeLessons.shared.quickstartSteps(language: sharedKeyboardLanguage(for: keyboardLanguage), platform: .ios)
    }

    private var boundedStep: Int {
        min(max(currentStep, 0), quickstartSteps.count - 1)
    }

    private var step: QuickstartStep {
        quickstartSteps[boundedStep]
    }

    var body: some View {
        NavigationStack {
            ScrollView {
                VStack(alignment: .leading, spacing: 16) {
                    Text("\(erickText("Quickstart", languageKey: keyboardLanguage)) \(boundedStep + 1) \(erickText("of", languageKey: keyboardLanguage)) \(quickstartSteps.count)")
                        .font(.caption)
                        .fontWeight(.semibold)
                        .foregroundColor(.accentColor)

                    Text(step.title)
                        .font(.title2)
                        .fontWeight(.bold)

                    Text(step.summary)
                        .font(.title3)

                    DisclosureGroup(showDetails ? erickText("Hide Detail", languageKey: keyboardLanguage) : erickText("More Detail", languageKey: keyboardLanguage), isExpanded: $showDetails) {
                        Text(step.details)
                            .font(.body)
                            .foregroundColor(.secondary)
                            .padding(.top, 6)
                    }

                    Text(step.tryNext)
                        .font(.footnote)
                        .foregroundColor(.secondary)
                        .padding()
                        .frame(maxWidth: .infinity, alignment: .leading)
                        .background(Color(uiColor: .secondarySystemBackground))
                        .cornerRadius(12)

                    ViewThatFits(in: .horizontal) {
                        HStack(spacing: 12) {
                            Button(action: onSkip) {
                                adaptiveButtonLabel(erickText("Skip", languageKey: keyboardLanguage), fillWidth: true)
                            }
                            .buttonStyle(.bordered)

                            if boundedStep > 0 {
                                Button {
                                    currentStep = max(0, boundedStep - 1)
                                } label: {
                                    adaptiveButtonLabel(erickText("Back", languageKey: keyboardLanguage), fillWidth: true)
                                }
                                .buttonStyle(.bordered)
                            }

                            Button {
                                if boundedStep == quickstartSteps.count - 1 {
                                    onComplete()
                                } else {
                                    currentStep = min(quickstartSteps.count - 1, boundedStep + 1)
                                }
                            } label: {
                                adaptiveButtonLabel(erickText(boundedStep == quickstartSteps.count - 1 ? "Finish" : "Next", languageKey: keyboardLanguage), fillWidth: true)
                            }
                            .buttonStyle(.borderedProminent)
                        }

                        VStack(spacing: 12) {
                            Button(action: onSkip) {
                                adaptiveButtonLabel(erickText("Skip", languageKey: keyboardLanguage), fillWidth: true)
                            }
                            .buttonStyle(.bordered)

                            if boundedStep > 0 {
                                Button {
                                    currentStep = max(0, boundedStep - 1)
                                } label: {
                                    adaptiveButtonLabel(erickText("Back", languageKey: keyboardLanguage), fillWidth: true)
                                }
                                .buttonStyle(.bordered)
                            }

                            Button {
                                if boundedStep == quickstartSteps.count - 1 {
                                    onComplete()
                                } else {
                                    currentStep = min(quickstartSteps.count - 1, boundedStep + 1)
                                }
                            } label: {
                                adaptiveButtonLabel(erickText(boundedStep == quickstartSteps.count - 1 ? "Finish" : "Next", languageKey: keyboardLanguage), fillWidth: true)
                            }
                            .buttonStyle(.borderedProminent)
                        }
                    }
                }
                .padding()
            }
            .navigationTitle(erickText("Quickstart", languageKey: keyboardLanguage))
            .navigationBarTitleDisplayMode(.inline)
        }
        .onChange(of: boundedStep) { _ in
            showDetails = false
        }
    }

    private func adaptiveButtonLabel(_ title: String, fillWidth: Bool) -> some View {
        Text(title)
            .font(.headline)
            .lineLimit(1)
            .minimumScaleFactor(0.85)
            .frame(maxWidth: fillWidth ? .infinity : nil)
            .padding(.vertical, 12)
    }
}

struct PracticeHubView: View {
    @AppStorage(LearningProgressStore.attemptedLessonsKey) private var attemptedLessonsRaw = ""
    @AppStorage(LearningProgressStore.completedLessonsKey) private var completedLessonsRaw = ""
    @AppStorage("keyboard_language", store: erickAppGroupDefaults) private var keyboardLanguage = "english"
    @State private var infoLesson: PracticeLesson?
    @State private var openedRecommendedLesson: PracticeLesson?

    private var lessons: [PracticeLesson] {
        PracticeLessons.shared.lessons(language: sharedKeyboardLanguage(for: keyboardLanguage), platform: .ios)
    }

    private var attemptedLessons: Set<String> {
        LearningProgressStore.decodeSet(attemptedLessonsRaw)
    }

    private var completedLessons: Set<String> {
        LearningProgressStore.decodeSet(completedLessonsRaw)
    }

    private var nextRecommendedLesson: PracticeLesson? {
        lessons.first { lesson in
            lesson.recommendedStep != nil && !completedLessons.contains(lesson.id)
        }
    }

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 16) {
                VStack(alignment: .leading, spacing: 8) {
                    Text(erickText("Pick a lesson", languageKey: keyboardLanguage))
                        .font(.title3)
                        .fontWeight(.bold)
                    Text(erickText("ERICK applies the lesson setup for you so you can focus on one drill at a time.", languageKey: keyboardLanguage))
                        .foregroundColor(.secondary)
                    Text("\(erickText("Progress", languageKey: keyboardLanguage)): \(PracticeLessons.shared.existingIds(storedIds: completedLessons).count) \(erickText("completed", languageKey: keyboardLanguage)) / \(PracticeLessons.shared.existingIds(storedIds: attemptedLessons).count) \(erickText("attempted", languageKey: keyboardLanguage))")
                        .font(.footnote)
                        .foregroundColor(.secondary)
                }
                .padding()
                .frame(maxWidth: .infinity, alignment: .leading)
                .background(Color(uiColor: .secondarySystemBackground))
                .cornerRadius(16)

                VStack(alignment: .leading, spacing: 10) {
                    Text(erickText("Recommended route", languageKey: keyboardLanguage))
                        .font(.headline)
                        .fontWeight(.bold)
                    Text(erickText("Start with the short 6-section lessons, then try the 8-section transition. One-Handed and Controller Drill are follow-up lessons.", languageKey: keyboardLanguage))
                        .font(.subheadline)
                    if let nextRecommendedLesson {
                        Text("\(erickText("Next recommended lesson", languageKey: keyboardLanguage)): \(erickText("Step", languageKey: keyboardLanguage)) \(nextRecommendedLesson.recommendedStep?.intValue ?? 0) - \(nextRecommendedLesson.title)")
                            .font(.caption)
                            .foregroundColor(.secondary)
                        // Not a link: it would go away with this branch when the user completes the last lesson of the route
                        Button {
                            openedRecommendedLesson = nextRecommendedLesson
                        } label: {
                            Text(erickText("Open Recommended Lesson", languageKey: keyboardLanguage))
                                .font(.headline)
                                .frame(maxWidth: .infinity)
                                .padding(.vertical, 12)
                        }
                        .buttonStyle(.borderedProminent)
                    } else {
                        Text(erickText("You have finished the guided route. Use the follow-up paths or jump into Quote Practice.", languageKey: keyboardLanguage))
                            .font(.caption)
                            .foregroundColor(.secondary)
                    }
                }
                .padding()
                .frame(maxWidth: .infinity, alignment: .leading)
                .background(Color.accentColor.opacity(0.14))
                .cornerRadius(16)

                if keyboardLanguage != "english" {
                    let languageLabel = keyboardLanguageSelfDisplayName(keyboardLanguage)
                    VStack(alignment: .leading, spacing: 8) {
                        Text("\(languageLabel) \(erickText("typing tip", languageKey: keyboardLanguage))")
                            .font(.headline)
                            .fontWeight(.bold)
                        Text(erickText("In 8-section mode, extra language characters appear directly in the logical map. In 6-section mode, open Symbols to reach the extra language characters while the shipped utility wheel stays unchanged.", languageKey: keyboardLanguage))
                            .font(.subheadline)
                            .foregroundColor(.secondary)
                    }
                    .padding()
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .background(Color.green.opacity(0.12))
                    .cornerRadius(16)
                }

                ForEach(practiceSectionModels(for: keyboardLanguage)) { sectionModel in
                    let sectionLessons = lessons.filter { $0.section == sectionModel.section }
                    if !sectionLessons.isEmpty {
                        VStack(alignment: .leading, spacing: 12) {
                            Text(sectionModel.title)
                                .font(.title3)
                                .fontWeight(.bold)
                            Text(sectionModel.summary)
                                .font(.footnote)
                                .foregroundColor(.secondary)

                            ForEach(sectionLessons) { lesson in
                                let isNextRecommended = nextRecommendedLesson?.id == lesson.id
                                VStack(alignment: .leading, spacing: 10) {
                                    HStack(alignment: .top, spacing: 12) {
                                        VStack(alignment: .leading, spacing: 4) {
                                            if let recommendedStep = lesson.recommendedStep {
                                                Text(isNextRecommended ? "\(erickText("Recommended next", languageKey: keyboardLanguage)) · \(erickText("Step", languageKey: keyboardLanguage)) \(recommendedStep)" : "\(erickText("Step", languageKey: keyboardLanguage)) \(recommendedStep)")
                                                    .font(.caption)
                                                    .fontWeight(.semibold)
                                                    .foregroundColor(isNextRecommended ? .accentColor : .secondary)
                                            }
                                            Text(lesson.title)
                                                .font(.headline)
                                                .foregroundColor(.primary)
                                            Text(compactLessonSummary(lesson, languageKey: keyboardLanguage))
                                                .font(.caption)
                                                .foregroundColor(.secondary)
                                            if !lesson.setupReason.isEmpty {
                                                Text("\(erickText("Why this setup", languageKey: keyboardLanguage)): \(lesson.setupReason)")
                                                    .font(.caption)
                                                    .foregroundColor(.secondary)
                                            }
                                            Text(lesson.settingsNote)
                                                .font(.caption)
                                                .foregroundColor(.secondary)
                                        }
                                        Spacer()
                                        Button {
                                            infoLesson = lesson
                                        } label: {
                                            Image(systemName: "questionmark.circle")
                                                .font(.title3)
                                        }
                                        .buttonStyle(.plain)
                                        .accessibilityLabel(erickText("Lesson help", languageKey: keyboardLanguage))
                                    }

                                    HStack(spacing: 8) {
                                        if completedLessons.contains(lesson.id) {
                                            Image(systemName: "checkmark.circle.fill")
                                                .foregroundColor(.green)
                                                .accessibilityHidden(true)
                                        }
                                        Text(statusText(for: lesson.id, languageKey: keyboardLanguage))
                                            .font(.caption)
                                            .foregroundColor(statusColor(for: lesson.id))
                                    }

                                    NavigationLink {
                                        PracticeLessonView(
                                            lesson: lesson,
                                            startFromBeginning: completedLessons.contains(lesson.id)
                                        )
                                    } label: {
                                        Text(primaryActionLabel(for: lesson, isNextRecommended: isNextRecommended, languageKey: keyboardLanguage))
                                            .font(.headline)
                                            .frame(maxWidth: .infinity)
                                            .padding(.vertical, 12)
                                    }
                                    .buttonStyle(.borderedProminent)
                                }
                                .padding()
                                .frame(maxWidth: .infinity, alignment: .leading)
                                .background(backgroundColor(for: lesson.id))
                                .cornerRadius(16)
                            }
                        }
                    }
                }
            }
            .padding()
        }
        .navigationTitle(erickText("Practice Lessons", languageKey: keyboardLanguage))
        .navigationBarTitleDisplayMode(.inline)
        .navigationDestination(item: $openedRecommendedLesson) { lesson in
            PracticeLessonView(lesson: lesson, startFromBeginning: false)
        }
        .sheet(item: $infoLesson) { lesson in
            LessonHelpSheet(
                lesson: lesson,
                setupSummary: lesson.setup.map { formatLessonSetup($0, languageKey: keyboardLanguage) }
            )
        }
    }

    private func statusText(for lessonId: String, languageKey: String) -> String {
        if completedLessons.contains(lessonId) {
            return erickText("Completed", languageKey: languageKey)
        }
        if attemptedLessons.contains(lessonId) {
            return erickText("In progress", languageKey: languageKey)
        }
        return erickText("Not started", languageKey: languageKey)
    }

    private func statusColor(for lessonId: String) -> Color {
        if completedLessons.contains(lessonId) {
            return .green
        }
        return .secondary
    }

    private func backgroundColor(for lessonId: String) -> Color {
        if completedLessons.contains(lessonId) {
            return Color.green.opacity(0.18)
        }
        return Color(uiColor: .secondarySystemBackground)
    }

    private func primaryActionLabel(for lesson: PracticeLesson, isNextRecommended: Bool, languageKey: String) -> String {
        let lessonId = lesson.id
        if completedLessons.contains(lessonId) {
            return erickText("Replay Lesson", languageKey: languageKey)
        }
        if attemptedLessons.contains(lessonId) {
            if isNextRecommended {
                return erickText("Continue Recommended Lesson", languageKey: languageKey)
            }
            return erickText("Continue Lesson", languageKey: languageKey)
        }
        if isNextRecommended, let step = lesson.recommendedStep {
            return "\(erickText("Start Step", languageKey: languageKey)) \(step)"
        }
        return erickText("Start Lesson", languageKey: languageKey)
    }
}

/// Keeps its lesson for as long as it is open. The screen that opened it can offer another lesson in the meantime,
/// because the user completed this one, and SwiftUI then makes this view again with that lesson.
struct PracticeLessonView: View {
    @Environment(\.erickLanguageKey) private var keyboardLanguage
    @State private var lesson: PracticeLesson
    @State private var startFromBeginning: Bool

    init(lesson: PracticeLesson, startFromBeginning: Bool) {
        _lesson = State(initialValue: lesson)
        _startFromBeginning = State(initialValue: startFromBeginning)
    }

    var body: some View {
        // The user can change the language behind the gear, so the texts come from the list and not from the kept lesson
        let lessons = PracticeLessons.shared.lessons(language: sharedKeyboardLanguage(for: keyboardLanguage), platform: .ios)
        PracticeLessonContent(
            lesson: lessons.first { $0.id == lesson.id } ?? lesson,
            startFromBeginning: startFromBeginning
        )
    }
}

private struct PracticeLessonContent: View {
    let lesson: PracticeLesson
    let startFromBeginning: Bool

    @Environment(\.erickLanguageKey) private var keyboardLanguage
    @Environment(\.scenePhase) private var scenePhase
    @AppStorage(LearningProgressStore.attemptedLessonsKey) private var attemptedLessonsRaw = ""
    @AppStorage(LearningProgressStore.completedLessonsKey) private var completedLessonsRaw = ""
    @AppStorage("hasEnabledKeyboard") private var hasEnabledKeyboard = false
    @AppStorage("layout_type", store: erickAppGroupDefaults) private var layoutType = "logical"
    @AppStorage("input_mode", store: erickAppGroupDefaults) private var inputMode = "instant"
    @AppStorage("six_section_dial", store: erickAppGroupDefaults) private var sixSectionDial = false
    @AppStorage(LessonSettingsStore.storedKey, store: erickAppGroupDefaults) private var storedLessonSettings: String?

    @State private var typedText = ""
    @State private var currentExerciseIndex = 0
    @State private var completedExerciseIds: Set<String> = []
    @State private var recentCompletionLabel: String?
    @State private var replayingCompletedLesson = false
    @State private var isKeyboardActuallyEnabled = false
    @State private var showHelpSheet = false
    @State private var keptSettings = false
    /// The lesson stays in memory under a screen that it opened, and gets the scene changes there too.
    @State private var isOnScreen = false
    @State private var isPaused = false
    @State private var pause: LessonPause?
    @FocusState private var practiceFieldFocused: Bool

    private var isCompleted: Bool {
        LearningProgressStore.decodeSet(completedLessonsRaw).contains(lesson.id)
    }

    private var lessonIsFinished: Bool {
        if lesson.isFreeform {
            return isCompleted && !replayingCompletedLesson
        }
        return completedExerciseIds.count == lesson.exercises.count || (isCompleted && !replayingCompletedLesson)
    }

    private var isKeyboardEnabled: Bool {
        hasEnabledKeyboard || isKeyboardActuallyEnabled
    }

    private var currentExercise: PracticeExercise? {
        guard lesson.exercises.indices.contains(currentExerciseIndex) else { return nil }
        return lesson.exercises[currentExerciseIndex]
    }

    private var setupMatchesLesson: Bool {
        guard let setup = lesson.setup else { return true }
        return setup.sixSectionDial == sixSectionDial && setup.layoutType == layoutType && setup.inputMode == inputMode
    }

    private var localizedLessons: [PracticeLesson] {
        PracticeLessons.shared.lessons(language: sharedKeyboardLanguage(for: keyboardLanguage), platform: .ios)
    }

    private var previousLesson: PracticeLesson? {
        let currentIndex = localizedLessons.firstIndex { $0.id == lesson.id } ?? 0
        guard currentIndex > 0 else { return nil }
        return localizedLessons[currentIndex - 1]
    }

    private var nextLesson: PracticeLesson? {
        let currentIndex = localizedLessons.firstIndex { $0.id == lesson.id } ?? 0
        guard currentIndex < localizedLessons.count - 1 else { return nil }
        return localizedLessons[currentIndex + 1]
    }

    private var contextActions: [LessonAction] {
        var actions: [LessonAction] = []

        if !isKeyboardEnabled {
            actions.append(
                LessonAction(id: "enable-keyboard", title: erickText("Open iOS Settings", languageKey: keyboardLanguage), prominent: true) {
                    if let url = URL(string: UIApplication.openSettingsURLString) {
                        UIApplication.shared.open(url)
                    }
                }
            )
        } else if !lesson.isFreeform && !practiceFieldFocused {
            actions.append(
                LessonAction(id: "focus-field", title: erickText("Focus Typing Field", languageKey: keyboardLanguage), prominent: true) {
                    practiceFieldFocused = true
                }
            )
        }

        if !lessonIsFinished && !setupMatchesLesson {
            actions.append(
                LessonAction(id: "apply-setup", title: erickText("Apply Setup", languageKey: keyboardLanguage), prominent: false) {
                    LessonSettingsStore.apply(lesson)
                    keptSettings = false
                }
            )
        }

        return actions
    }

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 16) {
                VStack(alignment: .leading, spacing: 8) {
                    Text(lessonHeaderLabel(lesson: lesson, currentExerciseIndex: currentExerciseIndex, languageKey: keyboardLanguage))
                        .font(.subheadline)
                        .fontWeight(.semibold)
                        .foregroundColor(.accentColor)
                    Text(currentExercise?.title ?? lesson.focus)
                        .font(.title3)
                        .fontWeight(.bold)
                    Text(lesson.isFreeform ? erickText("Freeform practice", languageKey: keyboardLanguage) : "\(completedExerciseIds.count) \(erickText("of", languageKey: keyboardLanguage)) \(lesson.exercises.count) \(erickText("parts done", languageKey: keyboardLanguage))")
                        .font(.footnote)
                        .foregroundColor(.secondary)
                    if let setup = lesson.setup {
                        Text(formatLessonSetup(setup, languageKey: keyboardLanguage))
                            .font(.footnote)
                            .foregroundColor(.secondary)
                    }
                    if !lesson.setupReason.isEmpty {
                        Text("\(erickText("Why this setup", languageKey: keyboardLanguage)): \(lesson.setupReason)")
                            .font(.footnote)
                            .foregroundColor(.secondary)
                    }
                    Text(lesson.settingsNote)
                        .font(.footnote)
                        .foregroundColor(.secondary)
                }
                .padding()
                .frame(maxWidth: .infinity, alignment: .leading)
                .background(Color(uiColor: .secondarySystemBackground))
                .cornerRadius(16)

                if lesson.isFreeform {
                    VStack(alignment: .leading, spacing: 12) {
                        Text(erickText("Advanced Freeform Mode", languageKey: keyboardLanguage))
                            .font(.headline)
                        Text(erickText("Launch longer freeform quote practice when you are ready.", languageKey: keyboardLanguage))
                            .foregroundColor(.secondary)

                        NavigationLink {
                            TypingGameView()
                        } label: {
                            Text(erickText("Launch Quote Practice", languageKey: keyboardLanguage))
                                .font(.headline)
                                .frame(maxWidth: .infinity)
                                .padding(.vertical, 12)
                        }
                        .buttonStyle(.borderedProminent)
                    }
                    .padding()
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .background(Color(uiColor: .secondarySystemBackground))
                    .cornerRadius(16)
                } else {
                    VStack(alignment: .leading, spacing: 12) {
                        if let exercise = currentExercise {
                            Text(exercise.coaching)
                                .foregroundColor(.secondary)
                        }

                        VStack(alignment: .leading, spacing: 12) {
                            if let exercise = currentExercise {
                                Text(exercise.targetText)
                                    .font(.largeTitle)
                                    .fontWeight(.bold)
                            }

                            TextField(erickText("Type the drill target here", languageKey: keyboardLanguage), text: $typedText)
                                .textFieldStyle(.roundedBorder)
                                .textInputAutocapitalization(.never)
                                .autocorrectionDisabled()
                                .focused($practiceFieldFocused)
                        }
                        .id(TypingTargetScroll.targetId)

                        if let recentCompletionLabel {
                            HStack(spacing: 8) {
                                Image(systemName: "checkmark.circle.fill")
                                    .foregroundStyle(.green)
                                    .accessibilityHidden(true)
                                Text(recentCompletionLabel)
                                    .font(.subheadline)
                                    .fontWeight(.medium)
                                    .foregroundStyle(.green)
                            }
                            .padding(.horizontal, 12)
                            .padding(.vertical, 10)
                            .frame(maxWidth: .infinity, alignment: .leading)
                            .background(Color.green.opacity(0.12))
                            .cornerRadius(12)
                        }
                    }
                    .padding()
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .background(Color(uiColor: .secondarySystemBackground))
                    .cornerRadius(16)
                }

                if !contextActions.isEmpty {
                    ActionButtonGroup(actions: contextActions)
                }

                if !lessonIsFinished && !lesson.isFreeform && lesson.exercises.count > 1 {
                    LessonPartNavigationBar(
                        currentPart: currentExerciseIndex + 1,
                        totalParts: lesson.exercises.count,
                        previousLabel: erickText("Previous Part", languageKey: keyboardLanguage),
                        nextLabel: erickText("Next Part", languageKey: keyboardLanguage),
                        onPrevious: currentExerciseIndex > 0 ? {
                            currentExerciseIndex -= 1
                            typedText = ""
                            recentCompletionLabel = nil
                        } : nil,
                        onNext: currentExerciseIndex < lesson.exercises.count - 1 ? {
                            currentExerciseIndex += 1
                            typedText = ""
                            recentCompletionLabel = nil
                        } : nil
                    )
                }

                if lessonIsFinished {
                    VStack(alignment: .leading, spacing: 12) {
                        Text(erickText("Lesson complete", languageKey: keyboardLanguage))
                            .font(.headline)
                            .foregroundColor(.green)
                        if LessonSettings.shared.canKeep(lessonId: lesson.id, stored: storedLessonSettings) {
                            Button {
                                LessonSettingsStore.keep(lesson)
                                keptSettings = true
                            } label: {
                                lessonActionLabel(erickText("Keep these settings", languageKey: keyboardLanguage), fillWidth: true)
                            }
                            .buttonStyle(.bordered)
                        } else if keptSettings {
                            Text(erickText("These are your own settings now.", languageKey: keyboardLanguage))
                                .font(.subheadline)
                                .foregroundColor(.green)
                        }
                        ViewThatFits(in: .horizontal) {
                            HStack(spacing: 12) {
                                Button(action: resetLessonProgress) {
                                    lessonActionLabel(erickText("Replay Lesson", languageKey: keyboardLanguage), fillWidth: true)
                                }
                                .buttonStyle(.bordered)

                                if let nextLesson {
                                    NavigationLink(destination: PracticeLessonView(lesson: nextLesson, startFromBeginning: LearningProgressStore.decodeSet(completedLessonsRaw).contains(nextLesson.id))) {
                                        lessonActionLabel(erickText("Next Lesson", languageKey: keyboardLanguage), fillWidth: true)
                                    }
                                    .buttonStyle(.borderedProminent)
                                } else if let previousLesson {
                                    NavigationLink(destination: PracticeLessonView(lesson: previousLesson, startFromBeginning: LearningProgressStore.decodeSet(completedLessonsRaw).contains(previousLesson.id))) {
                                        lessonActionLabel(erickText("Previous Lesson", languageKey: keyboardLanguage), fillWidth: true)
                                    }
                                    .buttonStyle(.bordered)
                                }
                            }

                            VStack(spacing: 12) {
                                Button(action: resetLessonProgress) {
                                    lessonActionLabel(erickText("Replay Lesson", languageKey: keyboardLanguage), fillWidth: true)
                                }
                                .buttonStyle(.bordered)

                                if let nextLesson {
                                    NavigationLink(destination: PracticeLessonView(lesson: nextLesson, startFromBeginning: LearningProgressStore.decodeSet(completedLessonsRaw).contains(nextLesson.id))) {
                                        lessonActionLabel(erickText("Next Lesson", languageKey: keyboardLanguage), fillWidth: true)
                                    }
                                    .buttonStyle(.borderedProminent)
                                } else if let previousLesson {
                                    NavigationLink(destination: PracticeLessonView(lesson: previousLesson, startFromBeginning: LearningProgressStore.decodeSet(completedLessonsRaw).contains(previousLesson.id))) {
                                        lessonActionLabel(erickText("Previous Lesson", languageKey: keyboardLanguage), fillWidth: true)
                                    }
                                    .buttonStyle(.bordered)
                                }
                            }
                        }
                    }
                    .padding()
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .background(Color.green.opacity(0.12))
                    .cornerRadius(16)
                } else if previousLesson != nil {
                    ViewThatFits(in: .horizontal) {
                        HStack(spacing: 12) {
                            if let previousLesson {
                                NavigationLink(destination: PracticeLessonView(lesson: previousLesson, startFromBeginning: LearningProgressStore.decodeSet(completedLessonsRaw).contains(previousLesson.id))) {
                                    lessonActionLabel(erickText("Previous Lesson", languageKey: keyboardLanguage), fillWidth: true)
                                }
                                .buttonStyle(.bordered)
                            }
                        }

                        VStack(spacing: 12) {
                            if let previousLesson {
                                NavigationLink(destination: PracticeLessonView(lesson: previousLesson, startFromBeginning: LearningProgressStore.decodeSet(completedLessonsRaw).contains(previousLesson.id))) {
                                    lessonActionLabel(erickText("Previous Lesson", languageKey: keyboardLanguage), fillWidth: true)
                                }
                                .buttonStyle(.bordered)
                            }
                        }
                    }
                }
            }
            .padding()
        }
        .modifier(TypingTargetScroll(isTyping: practiceFieldFocused, target: currentExercise?.id))
        .navigationTitle(lesson.title)
        .navigationBarTitleDisplayMode(.inline)
        .toolbar {
            ToolbarItem(placement: .navigationBarTrailing) {
                NavigationLink(destination: SettingsView()) {
                    Image(systemName: "gearshape")
                }
                .accessibilityLabel(erickText("Settings", languageKey: keyboardLanguage))
            }
            ToolbarItem(placement: .navigationBarTrailing) {
                Button {
                    showHelpSheet = true
                } label: {
                    Image(systemName: "questionmark.circle")
                }
                .accessibilityLabel(erickText("Lesson help", languageKey: keyboardLanguage))
            }
        }
        .sheet(isPresented: $showHelpSheet) {
            LessonHelpSheet(
                lesson: lesson,
                setupSummary: lesson.setup.map { formatLessonSetup($0, languageKey: keyboardLanguage) }
            )
        }
        .onAppear {
            markAttempted()
            isOnScreen = true
            startLessonSettings()
            checkKeyboardStatus()
            if startFromBeginning {
                resetLessonProgress()
            }
        }
        .onDisappear {
            isOnScreen = false
            endLessonSettings()
        }
        // The user starts to swipe back and stays: iOS shows the lesson below for a moment, and its end gives the
        // user's settings back while this lesson is still on the screen.
        .onChange(of: storedLessonSettings) { stored in
            if stored == nil && isOnScreen && !isPaused && !keptSettings {
                startLessonSettings()
            }
        }
        .onChange(of: typedText) { newValue in
            guard !lesson.isFreeform, let targetText = currentExercise?.targetText else { return }
            if newValue.trimmingCharacters(in: .whitespacesAndNewlines).caseInsensitiveCompare(targetText) == .orderedSame {
                guard let exercise = currentExercise else { return }
                let updatedCompleted = completedExerciseIds.union([exercise.id])
                completedExerciseIds = updatedCompleted
                recentCompletionLabel = "\(erickText("Correct", languageKey: keyboardLanguage)): \(exercise.targetText)"
                if updatedCompleted.count == lesson.exercises.count {
                    markCompleted()
                } else {
                    currentExerciseIndex = nextIncompleteExerciseIndex(
                        currentIndex: currentExerciseIndex,
                        exercises: lesson.exercises,
                        completedExerciseIds: updatedCompleted
                    )
                }
                typedText = ""
            }
        }
        .task(id: recentCompletionLabel) {
            guard recentCompletionLabel != nil else { return }
            try? await Task.sleep(nanoseconds: 1_400_000_000)
            recentCompletionLabel = nil
        }
        .onChange(of: scenePhase) { newPhase in
            if newPhase == .active {
                checkKeyboardStatus()
            }
            guard isOnScreen else { return }
            if newPhase == .active && isPaused {
                startLessonSettings()
            } else if newPhase == .background {
                endLessonSettings()
            }
        }
    }

    private func startLessonSettings() {
        LessonSettingsStore.start(lesson, pause: pause)
        isPaused = false
    }

    /// Only the first end counts: at a second one, the settings are the user's already.
    private func endLessonSettings() {
        guard !isPaused else { return }
        pause = LessonSettingsStore.end(lesson)
        isPaused = true
    }

    private func markAttempted() {
        var updated = LearningProgressStore.decodeSet(attemptedLessonsRaw)
        updated.insert(lesson.id)
        attemptedLessonsRaw = LearningProgressStore.encodeSet(updated)
    }

    private func markCompleted() {
        var attempted = LearningProgressStore.decodeSet(attemptedLessonsRaw)
        attempted.insert(lesson.id)
        attemptedLessonsRaw = LearningProgressStore.encodeSet(attempted)

        var completed = LearningProgressStore.decodeSet(completedLessonsRaw)
        completed.insert(lesson.id)
        completedLessonsRaw = LearningProgressStore.encodeSet(completed)
        replayingCompletedLesson = false
    }

    private func resetLessonProgress() {
        typedText = ""
        currentExerciseIndex = 0
        completedExerciseIds = []
        recentCompletionLabel = nil
        replayingCompletedLesson = isCompleted
    }

    private func checkKeyboardStatus() {
        if let keyboards = UserDefaults.standard.object(forKey: "AppleKeyboards") as? [String] {
            let actuallyEnabled = keyboards.contains { $0.localizedCaseInsensitiveContains("erick") }
            isKeyboardActuallyEnabled = actuallyEnabled
            hasEnabledKeyboard = actuallyEnabled
        }
    }

    private func lessonActionLabel(_ title: String, fillWidth: Bool) -> some View {
        Text(title)
            .font(.headline)
            .lineLimit(1)
            .minimumScaleFactor(0.85)
            .frame(maxWidth: fillWidth ? .infinity : nil)
            .padding(.vertical, 12)
    }

}

/// Keeps the target and the typed text in view. The keyboard can become taller while the user types, for example when
/// the user changes from another keyboard to ERICK. A new target also comes into view.
struct TypingTargetScroll: ViewModifier {
    static let targetId = "typing-target"
    let isTyping: Bool
    /// Changes with each new target
    let target: AnyHashable?

    func body(content: Content) -> some View {
        ScrollViewReader { proxy in
            content
                .onReceive(NotificationCenter.default.publisher(for: UIResponder.keyboardDidChangeFrameNotification)) { _ in
                    showTarget(proxy)
                }
                .onChange(of: target) { showTarget(proxy) }
        }
    }

    private func showTarget(_ proxy: ScrollViewProxy) {
        guard isTyping else { return }
        // At the top, so that the first letters are in view also when a large text needs more than the free space
        withAnimation { proxy.scrollTo(Self.targetId, anchor: .top) }
    }
}

private func formatLessonSetup(_ setup: PracticeLessonSetup, languageKey: String) -> String {
    let dialLabel = setup.sixSectionDial ? erickText("6-section", languageKey: languageKey) : erickText("8-section", languageKey: languageKey)
    let layoutLabel: String
    switch setup.layoutType {
    case "efficiency":
        layoutLabel = erickText("Efficiency", languageKey: languageKey)
    case "custom":
        layoutLabel = erickText("Custom", languageKey: languageKey)
    default:
        layoutLabel = erickText("Logical", languageKey: languageKey)
    }

    let inputLabel: String
    switch setup.inputMode {
    case "confirm":
        inputLabel = erickText("Steady Type", languageKey: languageKey)
    case "assisted":
        inputLabel = erickText("One-Handed", languageKey: languageKey)
    default:
        inputLabel = erickText("Quick Type", languageKey: languageKey)
    }

    return "\(dialLabel) • \(layoutLabel) • \(inputLabel)"
}

private struct LessonHelpSheet: View {
    @Environment(\.erickLanguageKey) private var keyboardLanguage
    let lesson: PracticeLesson
    let setupSummary: String?

    var body: some View {
        NavigationStack {
            ScrollView {
                VStack(alignment: .leading, spacing: 12) {
                    Text(lesson.focus)
                        .font(.body)
                    if let setupSummary {
                        Text("\(erickText("Setup", languageKey: keyboardLanguage)): \(setupSummary)")
                            .font(.subheadline)
                            .fontWeight(.semibold)
                    }
                    if !lesson.setupReason.isEmpty {
                        Text("\(erickText("Why this setup", languageKey: keyboardLanguage)): \(lesson.setupReason)")
                            .font(.subheadline)
                    }
                    Text(lesson.settingsNote)
                        .font(.subheadline)
                    ForEach(Array(lesson.instructions.enumerated()), id: \.offset) { _, instruction in
                        Text("• \(instruction)")
                            .font(.subheadline)
                            .accessibilityLabel(instruction)
                    }
                    Text(lesson.successHint)
                        .font(.footnote)
                        .foregroundColor(.secondary)
                }
                .padding()
            }
            .navigationTitle(lesson.title)
            .navigationBarTitleDisplayMode(.inline)
        }
    }
}

private struct LessonAction: Identifiable {
    let id: String
    let title: String
    let prominent: Bool
    let action: () -> Void
}

private struct ActionButtonGroup: View {
    let actions: [LessonAction]

    var body: some View {
        ViewThatFits(in: .horizontal) {
            HStack(spacing: 12) {
                ForEach(actions) { action in
                    LessonActionButton(action: action, fillWidth: true)
                }
            }

            VStack(spacing: 12) {
                ForEach(actions) { action in
                    LessonActionButton(action: action, fillWidth: true)
                }
            }
        }
    }
}

private struct LessonPartNavigationBar: View {
    let currentPart: Int
    let totalParts: Int
    let previousLabel: String
    let nextLabel: String
    let onPrevious: (() -> Void)?
    let onNext: (() -> Void)?

    var body: some View {
        HStack(spacing: 12) {
            LessonPartNavigationButton(
                systemName: "chevron.left",
                accessibilityLabel: previousLabel,
                prominent: false,
                action: onPrevious
            )
            Text("\(currentPart) / \(totalParts)")
                .font(.subheadline)
                .fontWeight(.semibold)
                .foregroundColor(.secondary)
                .frame(maxWidth: .infinity)
            LessonPartNavigationButton(
                systemName: "chevron.right",
                accessibilityLabel: nextLabel,
                prominent: true,
                action: onNext
            )
        }
    }
}

private struct LessonPartNavigationButton: View {
    let systemName: String
    let accessibilityLabel: String
    let prominent: Bool
    let action: (() -> Void)?

    var body: some View {
        if let action {
            if prominent {
                Button(action: action) {
                    Image(systemName: systemName)
                        .font(.headline.weight(.semibold))
                        .frame(width: 36, height: 36)
                }
                .buttonStyle(.borderedProminent)
                .accessibilityLabel(accessibilityLabel)
            } else {
                Button(action: action) {
                    Image(systemName: systemName)
                        .font(.headline.weight(.semibold))
                        .frame(width: 36, height: 36)
                }
                .buttonStyle(.bordered)
                .accessibilityLabel(accessibilityLabel)
            }
        } else {
            Color.clear
                .frame(width: 36, height: 36)
        }
    }
}

private struct LessonActionButton: View {
    let action: LessonAction
    let fillWidth: Bool

    var body: some View {
        if action.prominent {
            Button(action: action.action) {
                Text(action.title)
                    .font(.headline)
                    .lineLimit(1)
                    .minimumScaleFactor(0.85)
                    .frame(maxWidth: fillWidth ? .infinity : nil)
                    .padding(.vertical, 12)
            }
            .buttonStyle(.borderedProminent)
        } else {
            Button(action: action.action) {
                Text(action.title)
                    .font(.headline)
                    .lineLimit(1)
                    .minimumScaleFactor(0.85)
                    .frame(maxWidth: fillWidth ? .infinity : nil)
                    .padding(.vertical, 12)
            }
            .buttonStyle(.bordered)
        }
    }
}

private func compactLessonSummary(_ lesson: PracticeLesson, languageKey: String) -> String {
    if lesson.isFreeform {
        return erickText("Freeform quote practice", languageKey: languageKey)
    }

    guard let setup = lesson.setup else {
        return "\(lesson.exercises.count) \(erickText("parts", languageKey: languageKey))"
    }

    var parts: [String] = []
    if let recommendedStep = lesson.recommendedStep {
        parts.append("\(erickText("Step", languageKey: languageKey)) \(recommendedStep)")
    }
    parts.append("\(lesson.exercises.count) \(erickText("parts", languageKey: languageKey))")
    parts.append(formatLessonSetup(setup, languageKey: languageKey))
    return parts.joined(separator: " • ")
}

private func lessonHeaderLabel(lesson: PracticeLesson, currentExerciseIndex: Int, languageKey: String) -> String {
    if lesson.isFreeform {
        return erickText("Advanced practice", languageKey: languageKey)
    }
    if let recommendedStep = lesson.recommendedStep {
        return "\(erickText("Recommended step", languageKey: languageKey)) \(recommendedStep)"
    }
    return "\(erickText("Part", languageKey: languageKey)) \(currentExerciseIndex + 1) \(erickText("of", languageKey: languageKey)) \(lesson.exercises.count)"
}

private struct PracticeSectionModel: Identifiable {
    let id: PracticeLessonSection
    let section: PracticeLessonSection
    let title: String
    let summary: String

    init(section: PracticeLessonSection, title: String, summary: String) {
        self.id = section
        self.section = section
        self.title = title
        self.summary = summary
    }
}

private func practiceSectionModels(for languageKey: String) -> [PracticeSectionModel] {
    [
        PracticeSectionModel(
            section: .startHere,
            title: erickText("Start Here", languageKey: languageKey),
            summary: erickText("The guided route keeps the dial mode simple first, then adds more surfaces one step at a time.", languageKey: languageKey)
        ),
        PracticeSectionModel(
            section: .followUp,
            title: erickText("Mode Follow-Ups", languageKey: languageKey),
            summary: erickText("Use these once the main route feels understandable and you want a specific typing path.", languageKey: languageKey)
        ),
        PracticeSectionModel(
            section: .advanced,
            title: erickText("Advanced Practice", languageKey: languageKey),
            summary: erickText("Open-ended practice for when the guided drills already feel easy.", languageKey: languageKey)
        )
    ]
}

private func keyboardLanguageSelfDisplayName(_ keyboardLanguage: String) -> String {
    switch keyboardLanguage {
    case "spanish":
        return "Español"
    case "portuguese":
        return "Português"
    case "french":
        return "Français"
    case "german":
        return "Deutsch"
    case "italian":
        return "Italiano"
    case "norwegian_bokmal":
        return "Norsk Bokmål"
    case "danish":
        return "Dansk"
    case "swedish":
        return "Svenska"
    case "finnish":
        return "Suomi"
    default:
        return "English"
    }
}

private func nextIncompleteExerciseIndex(
    currentIndex: Int,
    exercises: [PracticeExercise],
    completedExerciseIds: Set<String>
) -> Int {
    if currentIndex < exercises.count - 1 {
        for index in (currentIndex + 1)..<exercises.count where !completedExerciseIds.contains(exercises[index].id) {
            return index
        }
    }

    for index in exercises.indices where !completedExerciseIds.contains(exercises[index].id) {
        return index
    }

    return currentIndex
}
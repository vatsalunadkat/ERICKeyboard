import Foundation
import SharedKeyboard

extension PracticeLesson: @retroactive Identifiable {}

enum LearningProgressStore {
    static let quickstartCompletedKey = "learning.quickstartCompleted"
    static let quickstartDismissedKey = "learning.quickstartDismissed"
    static let quickstartStepKey = "learning.quickstartStep"
    static let attemptedLessonsKey = "learning.attemptedLessons"
    static let completedLessonsKey = "learning.completedLessons"

    static func decodeSet(_ rawValue: String) -> Set<String> {
        Set(rawValue.split(separator: ",").map { String($0) }.filter { !$0.isEmpty })
    }

    static func encodeSet(_ values: Set<String>) -> String {
        values.sorted().joined(separator: ",")
    }
}

/// Stores what the shared `LessonSettings` decides, in the App Group that the keyboard reads.
enum LessonSettingsStore {
    static let storedKey = "lesson_settings"

    private static var lastLessonId: String?

    /// The pause only counts when no other lesson was open since then, because that one can change the user's settings.
    static func start(_ lesson: PracticeLesson, pause: LessonPause?) {
        guard let setup = lesson.setup else { return }
        let pause = lastLessonId == lesson.id ? pause : nil
        lastLessonId = lesson.id
        func update() -> LessonSettingsUpdate? {
            LessonSettings.shared.start(lessonId: lesson.id, setup: setup, current: current, stored: stored, pause: pause)
        }
        guard update() != nil else { return }
        // iOS shows this lesson before the last one goes away. The user's settings come back first, because
        // changing from one lesson to the other in one step could lose them if iOS stops the app halfway.
        restore()
        write(update())
    }

    static func apply(_ lesson: PracticeLesson) {
        guard let setup = lesson.setup else { return }
        write(LessonSettings.shared.apply(lessonId: lesson.id, setup: setup, current: current, stored: stored))
    }

    /// The result is for the next start of the same lesson on the same screen.
    static func end(_ lesson: PracticeLesson) -> LessonPause? {
        guard let setup = lesson.setup else { return nil }
        let pause = LessonSettings.shared.pause(lessonId: lesson.id, setup: setup, current: current, stored: stored)
        write(LessonSettings.shared.end(lessonId: lesson.id, current: current, stored: stored))
        return pause
    }

    static func keep(_ lesson: PracticeLesson) {
        write(LessonSettings.shared.keep(lessonId: lesson.id, current: current, stored: stored))
    }

    static func restore() {
        write(LessonSettings.shared.restore(current: current, stored: stored))
    }

    private static var stored: String? {
        erickAppGroupDefaults.string(forKey: storedKey)
    }

    private static var current: PracticeLessonSetup {
        PracticeLessonSetup(
            sixSectionDial: erickAppGroupDefaults.bool(forKey: "six_section_dial"),
            layoutType: erickAppGroupDefaults.string(forKey: "layout_type") ?? "logical",
            inputMode: erickAppGroupDefaults.string(forKey: "input_mode") ?? "instant"
        )
    }

    /// iOS can stop the app between two writes, so the user's settings are stored before the lesson's replace them,
    /// and removed only when they are back.
    private static func write(_ update: LessonSettingsUpdate?) {
        guard let update else { return }
        if let stored = update.stored {
            erickAppGroupDefaults.set(stored, forKey: storedKey)
        }
        erickAppGroupDefaults.set(update.settings.sixSectionDial, forKey: "six_section_dial")
        erickAppGroupDefaults.set(update.settings.layoutType, forKey: "layout_type")
        erickAppGroupDefaults.set(update.settings.inputMode, forKey: "input_mode")
        if update.stored == nil {
            erickAppGroupDefaults.removeObject(forKey: storedKey)
        }
    }
}

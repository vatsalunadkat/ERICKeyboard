package com.vatoo.erick.shared

/** What the platform must write: the three settings, and the stored text of [LessonSettings]. Null removes that text. */
data class LessonSettingsUpdate(val settings: PracticeLessonSetup, val stored: String?)

/** What the screen of a lesson remembers while it is stopped: the user's settings then, and those the lesson had. */
data class LessonPause(val users: PracticeLessonSetup, val lessons: PracticeLessonSetup)

/**
 * A practice lesson uses its own settings and gives the user's settings back at the end.
 * While a lesson is open, one stored text has the lesson's id, the user's settings and the lesson's settings.
 * Each function returns what to write, or null when nothing changes.
 */
object LessonSettings {
    private const val SEPARATOR = ";"

    private class OpenLesson(val id: String, val users: PracticeLessonSetup, val lessons: PracticeLessonSetup)

    /**
     * A lesson opens, or comes back to the screen with its [pause]. For a lesson that is already open, nothing changes.
     * What the user changed during the pause also applies to the lesson.
     */
    fun start(
        lessonId: String,
        setup: PracticeLessonSetup,
        current: PracticeLessonSetup,
        stored: String?,
        pause: LessonPause? = null,
    ): LessonSettingsUpdate? {
        if (read(stored)?.id == lessonId) return null
        if (pause == null) return apply(lessonId, setup, current, stored)
        val users = usersSettings(current, stored)
        val lessons = pick(users, pause.users, pause.lessons)
        return LessonSettingsUpdate(lessons, write(lessonId, users, lessons))
    }

    /** Asked before [end]. When another lesson is already open, the settings of this one are its [setup] again. */
    fun pause(lessonId: String, setup: PracticeLessonSetup, current: PracticeLessonSetup, stored: String?): LessonPause {
        val open = read(stored)
        return LessonPause(
            users = usersSettings(current, stored),
            lessons = if (open == null || open.id == lessonId) current else setup,
        )
    }

    /** The user asks for the lesson's settings again after changing one during the lesson. */
    fun apply(
        lessonId: String,
        setup: PracticeLessonSetup,
        current: PracticeLessonSetup,
        stored: String?,
    ): LessonSettingsUpdate = LessonSettingsUpdate(setup, write(lessonId, usersSettings(current, stored), setup))

    /** A lesson leaves the screen. On iOS the next lesson has already started then, so this one must change nothing. */
    fun end(lessonId: String, current: PracticeLessonSetup, stored: String?): LessonSettingsUpdate? =
        if (read(stored)?.id == lessonId) restore(current, stored) else null

    /** The app starts, so no lesson is open. A stored text is left over from a lesson that the system stopped. */
    fun restore(current: PracticeLessonSetup, stored: String?): LessonSettingsUpdate? =
        if (stored == null) null else LessonSettingsUpdate(usersSettings(current, stored), null)

    /** The settings that the keyboard has now become the user's own. */
    fun keep(lessonId: String, current: PracticeLessonSetup, stored: String?): LessonSettingsUpdate? =
        if (read(stored)?.id == lessonId) LessonSettingsUpdate(current, null) else null

    /** Whether the user's own settings differ from those of this open lesson. */
    fun canKeep(lessonId: String, stored: String?): Boolean {
        val open = read(stored) ?: return false
        return open.id == lessonId && open.users != open.lessons
    }

    /** A setting that no longer has the lesson's value was changed by the user, and stays. */
    private fun usersSettings(current: PracticeLessonSetup, stored: String?): PracticeLessonSetup {
        val open = read(stored) ?: return current
        return pick(current, open.lessons, open.users)
    }

    /** Each setting that is the same in [now] and [before] comes from [unchanged]. The user changed the others. */
    private fun pick(now: PracticeLessonSetup, before: PracticeLessonSetup, unchanged: PracticeLessonSetup): PracticeLessonSetup {
        fun <T> one(setting: (PracticeLessonSetup) -> T): T =
            if (setting(now) == setting(before)) setting(unchanged) else setting(now)
        return PracticeLessonSetup(one { it.sixSectionDial }, one { it.layoutType }, one { it.inputMode })
    }

    private fun write(lessonId: String, users: PracticeLessonSetup, lessons: PracticeLessonSetup): String =
        (listOf(lessonId) + listOf(users, lessons).flatMap { listOf("${it.sixSectionDial}", it.layoutType, it.inputMode) })
            .joinToString(SEPARATOR)

    private fun read(stored: String?): OpenLesson? {
        val parts = stored?.split(SEPARATOR) ?: return null
        if (parts.size != 7) return null
        return OpenLesson(
            id = parts[0],
            users = PracticeLessonSetup(parts[1].toBooleanStrictOrNull() ?: return null, parts[2], parts[3]),
            lessons = PracticeLessonSetup(parts[4].toBooleanStrictOrNull() ?: return null, parts[5], parts[6]),
        )
    }
}

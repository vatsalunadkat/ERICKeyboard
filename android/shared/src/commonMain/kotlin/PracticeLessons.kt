package com.vatoo.erick.shared

/** The app that shows the learning texts. iOS has no Controller Diagnostics screen and no keyboard picker. */
enum class LearningPlatform { ANDROID, IOS }

data class QuickstartStep(
    val id: String,
    val title: String,
    val summary: String,
    val details: String,
    val tryNext: String,
)

data class PracticeLesson(
    val id: String,
    val title: String,
    val focus: String,
    val instructions: List<String>,
    val exercises: List<PracticeExercise>,
    val successHint: String,
    /** Null when the lesson uses the user's own settings. */
    val setup: PracticeLessonSetup?,
    val setupReason: String,
    /** What happens to the user's own settings. */
    val settingsNote: String,
    val section: PracticeLessonSection,
    val recommendedStep: Int?,
    val isFreeform: Boolean,
)

data class PracticeExercise(
    val id: String,
    val title: String,
    val coaching: String,
    val targetText: String,
)

/** A swipe of the right dial alone: the real direction on the screen, and what it does. */
data class UtilitySwipe(val direction: String, val action: String)

/** The three settings that a lesson sets, with the values that both platforms store. */
data class PracticeLessonSetup(
    val sixSectionDial: Boolean,
    val layoutType: String,
    val inputMode: String,
)

enum class PracticeLessonSection { START_HERE, FOLLOW_UP, ADVANCED }

/** The quickstart and the practice lessons of both apps. */
object PracticeLessons {
    const val QUOTE_PRACTICE_ID = "quote_practice"

    private val sixSections = PracticeLessonSetup(sixSectionDial = true, layoutType = "logical", inputMode = "instant")
    private val eightSections = sixSections.copy(sixSectionDial = false)

    /** The stored progress can have the id of a lesson that no longer exists. */
    fun existingIds(storedIds: Set<String>): Set<String> =
        storedIds intersect lessons(KeyboardLanguage.ENGLISH, LearningPlatform.ANDROID).map { it.id }.toSet()

    /** The lessons in the recommended order. The stored progress uses their ids. */
    fun lessons(language: KeyboardLanguage, platform: LearningPlatform): List<PracticeLesson> {
        fun t(english: String) = ErickAppTranslations.text(language, english)

        fun lesson(
            id: String,
            title: String,
            focus: String,
            instructions: List<String>,
            exercises: List<PracticeExercise>,
            setup: PracticeLessonSetup,
            setupReason: String,
            step: Int? = null,
        ) = PracticeLesson(
            id = id,
            title = t(title),
            focus = t(focus),
            instructions = instructions.map(::t),
            exercises = exercises.map { exercise ->
                exercise.copy(
                    title = t(exercise.title),
                    coaching = t(exercise.coaching),
                    targetText = t(exercise.targetText),
                )
            },
            successHint = t("Type each target once to finish the lesson."),
            setup = setup,
            setupReason = t(setupReason),
            settingsNote = t("Your own settings come back when you leave the lesson."),
            section = if (step != null) PracticeLessonSection.START_HERE else PracticeLessonSection.FOLLOW_UP,
            recommendedStep = step,
            isFreeform = false,
        )

        return listOf(
            lesson(
                id = "first_letters",
                title = "First Letters",
                focus = "Type your first words with the two dials.",
                instructions = listOf(
                    "Hold the left dial, move the right dial to a letter, then let go of the right dial.",
                    when (platform) {
                        LearningPlatform.ANDROID -> "If another keyboard appears, switch back to ERICK from the picker."
                        LearningPlatform.IOS -> "Use the globe key in any text field if iOS shows another keyboard first."
                    },
                ),
                exercises = listOf(
                    PracticeExercise(
                        id = "first_word",
                        title = "First Word",
                        coaching = "Hold the left dial to see a row. Then pick each letter with the right dial.",
                        targetText = "drill_first_word",
                    ),
                    PracticeExercise(
                        id = "second_word",
                        title = "Second Word",
                        coaching = "Do the same again. All letters are in the first two rows.",
                        targetText = "drill_second_word",
                    ),
                ),
                setup = sixSections,
                setupReason = "6 sections have the largest targets, and Logical keeps the letters in the order of the alphabet.",
                step = 1,
            ),
            lesson(
                id = "utility_swipes",
                title = "Utility Swipes",
                focus = "Type a space and a period with the right dial alone.",
                instructions = listOf("Do not touch the left dial for these swipes."),
                exercises = listOf(
                    PracticeExercise(
                        id = "space",
                        title = "Space",
                        coaching = "Swipe the right dial to the right for the space between the words.",
                        targetText = "go on",
                    ),
                    PracticeExercise(
                        id = "period",
                        title = "Period",
                        coaching = "Swipe the right dial down and to the right for the period.",
                        targetText = "go.",
                    ),
                ),
                setup = sixSections,
                setupReason = "With 6 sections there are only six swipes to learn.",
                step = 2,
            ),
            // Each drill starts with a letter: in an empty field Auto-Capitalize is on, and a number gives a symbol then
            lesson(
                id = "numbers",
                title = "Numbers",
                focus = "Type numbers the same way as letters.",
                instructions = listOf("Pick the row with the left dial and the number with the right dial."),
                exercises = listOf(
                    PracticeExercise(
                        id = "numbers_1_to_4",
                        title = "Numbers 1 to 4",
                        coaching = "1 to 4 are in the same row as y and z.",
                        targetText = "drill_low_number",
                    ),
                    PracticeExercise(
                        id = "numbers_5_to_0",
                        title = "Numbers 5 to 0",
                        coaching = "5 to 0 have a row of their own.",
                        targetText = "drill_high_number",
                    ),
                ),
                setup = sixSections,
                setupReason = "The dials stay the same as before, so only one thing is new.",
                step = 3,
            ),
            lesson(
                id = "symbols",
                title = "Symbols",
                focus = "Open the symbols, and go back to the letters.",
                instructions = listOf(
                    "Swipe the right dial up and to the left to open the symbols. The same swipe goes back to the letters.",
                ),
                exercises = listOf(
                    PracticeExercise(
                        id = "question_mark",
                        title = "Question Mark",
                        coaching = "Open the symbols. Then type the question mark with both dials.",
                        targetText = "?",
                    ),
                    PracticeExercise(
                        id = "word_and_symbol",
                        title = "Word and Symbol",
                        coaching = "Go back to the letters for the word. Then open the symbols again.",
                        targetText = "drill_word_and_symbol",
                    ),
                ),
                setup = sixSections,
                setupReason = "The dials stay the same as before, so only one thing is new.",
                step = 4,
            ),
            lesson(
                id = "eight_section_transition",
                title = "8-Section Transition",
                focus = "Type the words of the first lesson with 8 directions on each dial.",
                instructions = listOf(
                    "The sections are smaller, so aim for the middle of each one.",
                    "If this feels too hard, keep using 6 sections. You can come back later.",
                ),
                exercises = listOf(
                    PracticeExercise(
                        id = "first_word",
                        title = "First Word",
                        coaching = "The letters are in other places now. Watch the preview.",
                        targetText = "drill_first_word",
                    ),
                    PracticeExercise(
                        id = "second_word",
                        title = "Second Word",
                        coaching = "Take your time. Speed comes later.",
                        targetText = "drill_second_word",
                    ),
                ),
                setup = eightSections,
                setupReason = "Logical keeps the letters in the same order, so only the dial is new.",
                step = 5,
            ),
            lesson(
                id = "assisted_one_handed",
                title = "One-Handed",
                focus = "Type with one dial after the other.",
                instructions = listOf("Swipe the left dial and let go: its row stays locked for one letter."),
                exercises = listOf(
                    PracticeExercise(
                        id = "first_word",
                        title = "First Word",
                        coaching = "Lock a row with the left dial. Then swipe the right dial to the letter.",
                        targetText = "be",
                    ),
                    PracticeExercise(
                        id = "second_word",
                        title = "Second Word",
                        coaching = "Lock a row again for each letter.",
                        targetText = "cat",
                    ),
                ),
                setup = eightSections.copy(inputMode = "assisted"),
                setupReason = "One-Handed needs only one dial at a time, so one hand is enough.",
            ),
            lesson(
                id = "controller_drill",
                title = "Controller Drill",
                focus = "Learn the timing of the two sticks.",
                instructions = listOfNotNull(
                    "Hold the left stick, push the right stick, then let go of the right stick first.",
                    "If a stick drifts or is upside down, open Controller Diagnostics on the main screen."
                        .takeIf { platform == LearningPlatform.ANDROID },
                ),
                exercises = listOf(
                    PracticeExercise(
                        id = "first_word",
                        title = "First Word",
                        coaching = "Push both sticks for each letter. Let go of the right stick to type.",
                        targetText = "go",
                    ),
                    PracticeExercise(
                        id = "second_word",
                        title = "Second Word",
                        coaching = "Keep the same rhythm for each letter.",
                        targetText = "cat",
                    ),
                ),
                setup = eightSections,
                setupReason = "This lesson uses the default dials, so only the sticks are new.",
            ),
            PracticeLesson(
                id = QUOTE_PRACTICE_ID,
                title = t("Quote Practice"),
                focus = t("Type whole sentences at your own speed."),
                instructions = listOf(t("Start it when the lessons feel easy.")),
                exercises = emptyList(),
                successHint = t("There is no fixed goal here."),
                setup = null,
                setupReason = "",
                settingsNote = t("This lesson uses your own settings."),
                section = PracticeLessonSection.ADVANCED,
                recommendedStep = null,
                isFreeform = true,
            ),
        )
    }

    /** With 6 sections, [Direction] does not name the real direction: [Direction.SE] is a swipe to the right. */
    fun sixSectionSwipes(language: KeyboardLanguage): List<UtilitySwipe> = listOf(
        "Up-left" to "Symbols",
        "Up-right" to "Shift",
        "Right" to "Space",
        "Down-right" to "Period",
        "Down-left" to "Enter",
        "Left" to "Backspace",
    ).map { (direction, action) ->
        UtilitySwipe(ErickAppTranslations.text(language, direction), ErickAppTranslations.text(language, action))
    }

    fun quickstartSteps(language: KeyboardLanguage, platform: LearningPlatform): List<QuickstartStep> {
        fun t(english: String) = ErickAppTranslations.text(language, english)

        // The title of the lesson itself, so the quickstart never names a lesson that does not exist
        fun tryLesson(id: String) =
            "${t("Try this next in Practice Lessons")}: ${lessons(language, platform).first { it.id == id }.title}"

        return listOf(
            QuickstartStep(
                id = "dials_and_preview",
                title = t("Dials and Preview"),
                summary = t("The left dial picks a row and the right dial picks the character."),
                details = t("Hold the left dial in a direction to see a row of letters. Then move the right dial to a character of that row, and let go of the right dial to type it."),
                tryNext = tryLesson("first_letters"),
            ),
            QuickstartStep(
                id = "utility_swipes",
                title = t("Utility Swipes"),
                summary = t("The right dial alone handles actions like space, shift, period, enter, backspace, and symbols."),
                details = "${t("With 6 sections, the right dial has six swipes")}: " +
                    sixSectionSwipes(language).joinToString { "${it.direction} = ${it.action}" } +
                    ". ${t("In 8-section mode, the right dial exposes the full 8-direction utility wheel.")}",
                tryNext = tryLesson("utility_swipes"),
            ),
            QuickstartStep(
                id = "input_modes",
                title = t("Input Modes and One-Handed Typing"),
                summary = t("Quick Type, Steady Type, and One-Handed change how and when a letter is typed."),
                details = t("One-Handed locks the row of the left dial when you let go, so you can finish the letter with the right dial.") +
                    " " + t("Turn on Left-Handed Mode to swap the two dials."),
                tryNext = tryLesson("assisted_one_handed"),
            ),
            QuickstartStep(
                id = "text_and_dial_size",
                title = t("Text and Dial Size"),
                summary = t("Make the labels, the preview, or the dials larger in Settings, Accessibility."),
                details = t("For the largest targets, turn on 6-Section Dial Mode. Its segments are larger than a dial size can make them."),
                tryNext = t("Try this next: open Settings, Accessibility, Text and Dial Size, and try each size in the preview."),
            ),
            QuickstartStep(
                id = "controllers",
                title = t("Controller Typing"),
                summary = t("A physical controller mirrors the two dial inputs with both analog sticks."),
                details = when (platform) {
                    LearningPlatform.ANDROID -> t("Use Controller Diagnostics to tune dead zone and Y-axis inversion, then practice typing short targets with both sticks. The diagnostics screen uses the same shared controller normalization as the IME.")
                    LearningPlatform.IOS -> t("The left stick works like the left dial, and the right stick like the right dial. Practice short words with both sticks.")
                },
                tryNext = tryLesson("controller_drill"),
            ),
        )
    }
}

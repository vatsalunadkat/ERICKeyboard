package com.vatoo.erick.shared

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.test.runTest
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class PracticeLessonsTest {

    private val otherLanguages = KeyboardLanguage.entries - KeyboardLanguage.ENGLISH

    private fun lessons(
        language: KeyboardLanguage = KeyboardLanguage.ENGLISH,
        platform: LearningPlatform = LearningPlatform.ANDROID,
    ) = PracticeLessons.lessons(language, platform)

    private fun lesson(id: String, language: KeyboardLanguage = KeyboardLanguage.ENGLISH) =
        lessons(language).single { it.id == id }

    @Test
    fun theLessonsHaveOneRecommendedOrder() {
        for (platform in LearningPlatform.entries) {
            val lessons = lessons(platform = platform)

            assertEquals(
                listOf(
                    "first_letters", "utility_swipes", "numbers", "symbols", "eight_section_transition",
                    "assisted_one_handed", "controller_drill", "quote_practice",
                ),
                lessons.map { it.id },
            )
            assertEquals(listOf(1, 2, 3, 4, 5, null, null, null), lessons.map { it.recommendedStep })
            assertEquals(
                List(5) { PracticeLessonSection.START_HERE } + List(2) { PracticeLessonSection.FOLLOW_UP } +
                    PracticeLessonSection.ADVANCED,
                lessons.map { it.section },
            )
        }
    }

    @Test
    fun eachLessonHasOneToThreeShortDrillsAndSaysWhatItSets() {
        for (lesson in lessons().filterNot { it.isFreeform }) {
            assertTrue(lesson.exercises.size in 1..3, lesson.id)
            assertTrue(lesson.exercises.all { it.targetText.length <= 8 }, lesson.id)
            assertEquals(lesson.exercises.size, lesson.exercises.map { it.id }.toSet().size, lesson.id)
            assertTrue(lesson.setup != null && lesson.setupReason.isNotBlank(), lesson.id)
            assertEquals("Your own settings come back when you leave the lesson.", lesson.settingsNote)
        }
    }

    @Test
    fun quotePracticeUsesTheSettingsOfTheUser() {
        val quotePractice = lessons().single { it.isFreeform }

        assertEquals(PracticeLessons.QUOTE_PRACTICE_ID, quotePractice.id)
        assertNull(quotePractice.setup)
        assertEquals("This lesson uses your own settings.", quotePractice.settingsNote)
    }

    @Test
    fun theLessonsBeforeTheTransitionUseSixSections() {
        val sixSectionLessons = lessons().filter { it.setup?.sixSectionDial == true }.map { it.id }

        assertEquals(listOf("first_letters", "utility_swipes", "numbers", "symbols"), sixSectionLessons)
        assertEquals("assisted", lesson("assisted_one_handed").setup?.inputMode)
    }

    @Test
    fun letterLessonsHaveOnlyLetters() {
        for (language in KeyboardLanguage.entries) {
            val ids = listOf("first_letters", "eight_section_transition", "assisted_one_handed", "controller_drill")
            for (exercise in ids.flatMap { lesson(it, language).exercises }) {
                assertTrue(exercise.targetText.all { it.isLetter() }, "$language: ${exercise.targetText}")
            }
        }
    }

    @Test
    fun theFirstWordsAreInTheFirstTwoRows() {
        val dial = KeyboardLogic().apply { dialSectionMode = DialSectionMode.SIX_SECTION }
        val firstRows = listOf(Direction.N, Direction.NE)
            .flatMap { dial.getCharactersForDirection(it, KeyboardMode.NORMAL) }

        for (language in KeyboardLanguage.entries) for (exercise in lesson("first_letters", language).exercises) {
            assertTrue(exercise.targetText.all { it.toString() in firstRows }, "$language: ${exercise.targetText}")
        }
    }

    @Test
    fun everyDrillCanBeTypedOnTheDialOfItsLesson() = runTest {
        for (language in KeyboardLanguage.entries) for (lesson in lessons(language)) {
            val setup = lesson.setup ?: continue
            // One keyboard for all drills of a lesson, because the symbols can still be open after a drill
            val typist = Typist(setup, language, this)
            for (exercise in lesson.exercises) {
                val typed = typist.type(exercise.targetText)
                // The lesson accepts capitals too, because Auto-Capitalize is on by default
                assertTrue(typed.equals(exercise.targetText, ignoreCase = true), "$language ${lesson.id}: $typed")
            }
        }
    }

    /** The Symbols lesson is the first one that opens Symbols, so a letter such as "å" cannot be in a drill before it. */
    @Test
    fun noDrillBeforeTheSymbolsLessonNeedsSymbols() = runTest {
        val errors = mutableListOf<String>()
        for (language in KeyboardLanguage.entries) for (lesson in lessons(language).takeWhile { it.id != "symbols" }) {
            for (sixSectionDial in listOf(true, false)) {
                val setup = lesson.setup!!.copy(sixSectionDial = sixSectionDial)
                val typist = Typist(setup, language, this, opensSymbols = false)
                for (target in lesson.exercises.map { it.targetText }) {
                    val typed = typist.type(target)
                    if (!typed.equals(target, ignoreCase = true)) {
                        errors += "$language ${lesson.id}, 6 sections $sixSectionDial: \"$target\" gives \"$typed\""
                    }
                }
            }
        }
        assertTrue(errors.isEmpty(), errors.joinToString("\n"))
    }

    @Test
    fun everyDrillIsShortInEveryLanguage() {
        for (language in KeyboardLanguage.entries) for (exercise in lessons(language).flatMap { it.exercises }) {
            assertTrue(exercise.targetText.length <= 8, "$language: ${exercise.targetText}")
        }
    }

    @Test
    fun theNamedSwipesDoWhatTheTextSays() {
        val keyboard = KeyboardLogic().apply { dialSectionMode = DialSectionMode.SIX_SECTION }
        val degrees = mapOf(
            "Right" to 0, "Down-right" to 60, "Down-left" to 120, "Left" to 180, "Up-left" to 240, "Up-right" to 300,
        )
        val swipes = PracticeLessons.sixSectionSwipes(KeyboardLanguage.ENGLISH)

        assertEquals(degrees.keys, swipes.map { it.direction }.toSet())
        for (swipe in swipes) {
            val radians = degrees.getValue(swipe.direction) * PI / 180
            val direction = keyboard.getDirectionFromXY(cos(radians).toFloat(), sin(radians).toFloat())
            val expected = when (swipe.action) {
                "Symbols" -> InputAction.TOGGLE_SYMBOLS
                "Shift" -> InputAction.TOGGLE_SHIFT
                "Space" -> InputAction.SPACE
                "Enter" -> InputAction.ENTER
                "Backspace" -> InputAction.BACKSPACE
                "Period" -> "."
                else -> null
            }
            assertEquals(expected, keyboard.getSingleSwipeResult(direction, KeyboardMode.NORMAL), swipe.direction)
        }
    }

    /** The names of the directions in the code are not the real ones with 6 sections: SE is a swipe to the right. */
    @Test
    fun noTextNamesACompassDirection() {
        val compass = Regex("""\b(N|NE|SE|S|SW|NW)\b""")
        for (language in KeyboardLanguage.entries) for (platform in LearningPlatform.entries) {
            for (text in allTexts(language, platform)) assertFalse(compass.containsMatchIn(text), text)
        }
    }

    @Test
    fun storedIdsOfRemovedLessonsDoNotCount() {
        assertEquals(
            setOf("first_letters", "symbols"),
            PracticeLessons.existingIds(setOf("first_letters", "numbers_and_symbols", "symbols", "unknown")),
        )
    }

    @Test
    fun theQuickstartNamesLessonsThatExist() {
        for (language in KeyboardLanguage.entries) for (platform in LearningPlatform.entries) {
            val nextSteps = PracticeLessons.quickstartSteps(language, platform).associate { it.id to it.tryNext }
            val titles = lessons(language, platform).associate { it.id to it.title }

            assertTrue(nextSteps.getValue("dials_and_preview").contains(titles.getValue("first_letters")))
            assertTrue(nextSteps.getValue("utility_swipes").contains(titles.getValue("utility_swipes")))
            assertTrue(nextSteps.getValue("input_modes").contains(titles.getValue("assisted_one_handed")))
            assertTrue(nextSteps.getValue("controllers").contains(titles.getValue("controller_drill")), "$language $platform")
        }
    }

    @Test
    fun noTextUsesANameThatTheAppDoesNotHave() {
        val oldNames = Regex("""\b(Instant|Confirm|Assisted|6-Section Basics)\b""")
        for (platform in LearningPlatform.entries) for (text in allTexts(KeyboardLanguage.ENGLISH, platform)) {
            assertFalse(oldNames.containsMatchIn(text), text)
        }
        for (text in allTexts(KeyboardLanguage.ENGLISH, LearningPlatform.IOS)) {
            assertFalse("Diagnostics" in text || "Android" in text, text)
        }
    }

    @Test
    fun everyTextIsTranslatedInEveryLanguage() {
        for (platform in LearningPlatform.entries) {
            val english = allTexts(KeyboardLanguage.ENGLISH, platform)
            for (language in otherLanguages) {
                english.zip(allTexts(language, platform)).forEach { (text, translation) ->
                    assertNotEquals(text, translation, "Missing translation for $language")
                }
            }
        }
    }

    /** Without the drills: a word such as "face" is the same in English and French. */
    private fun allTexts(language: KeyboardLanguage, platform: LearningPlatform): List<String> =
        PracticeLessons.lessons(language, platform).flatMap { lesson ->
            listOf(lesson.title, lesson.focus, lesson.successHint, lesson.settingsNote, lesson.setupReason) +
                lesson.instructions + lesson.exercises.flatMap { listOf(it.title, it.coaching) }
        }.filter { it.isNotEmpty() } +
            PracticeLessons.quickstartSteps(language, platform)
                .flatMap { listOf(it.title, it.summary, it.details, it.tryNext) }

    /** Types like a user of the lesson: only swipes, and Symbols when the dials do not show the character. */
    private class Typist(
        setup: PracticeLessonSetup,
        language: KeyboardLanguage,
        scope: CoroutineScope,
        private val opensSymbols: Boolean = true,
    ) {
        private val delegate = TextDelegate()
        private val stateMachine = KeyboardStateMachine(delegate, scope).apply {
            setKeyboardLanguage(language)
            setDialSectionMode(if (setup.sixSectionDial) DialSectionMode.SIX_SECTION else DialSectionMode.EIGHT_SECTION)
            setLayoutType(LayoutType.entries.single { it.name.equals(setup.layoutType, ignoreCase = true) })
            setInputMode(InputMode.entries.single { it.name.equals(setup.inputMode, ignoreCase = true) })
        }

        fun type(target: String): String {
            // The lesson empties the field after each drill
            delegate.text = ""
            stateMachine.startNewField()
            stateMachine.refreshAutoCapitalization()
            target.forEach { char ->
                when (char) {
                    ' ' -> swipe(Direction.SE.takeIf { isSixSection } ?: Direction.E, isLeft = false)
                    '.' -> swipe(Direction.S.takeIf { isSixSection } ?: Direction.SE, isLeft = false)
                    else -> chord(char)
                }
            }
            return delegate.text
        }

        private val isSixSection get() = stateMachine.getDialSectionMode() == DialSectionMode.SIX_SECTION

        private fun chord(char: Char) {
            var position = find(char)
            if (position == null && isSixSection && opensSymbols) {
                swipe(Direction.N, isLeft = false)
                position = find(char)
            }
            val (left, right) = position ?: return
            if (stateMachine.inputMode == InputMode.ASSISTED) {
                swipe(left, isLeft = true)
                swipe(right, isLeft = false)
            } else {
                touch(left, isLeft = true)
                swipe(right, isLeft = false)
                release(isLeft = true)
            }
        }

        private fun find(char: Char): Pair<Direction, Direction>? {
            for (left in stateMachine.getDirections()) {
                val index = stateMachine.getCharactersForDirection(left)
                    .indexOfFirst { it.equals(char.toString(), ignoreCase = true) }
                if (index >= 0) return left to stateMachine.getDirections()[index]
            }
            return null
        }

        private fun swipe(direction: Direction, isLeft: Boolean) {
            touch(direction, isLeft)
            release(isLeft)
        }

        private fun touch(direction: Direction, isLeft: Boolean) {
            val degrees = if (isSixSection) SIX_SECTION_DEGREES else EIGHT_SECTION_DEGREES
            val radians = degrees.getValue(direction) * PI / 180
            stateMachine.handleTouch(
                (100 * cos(radians)).toFloat(), (100 * sin(radians)).toFloat(), isLeft,
                actionDownOrMove = true, actionUp = false,
            )
        }

        private fun release(isLeft: Boolean) =
            stateMachine.handleTouch(0f, 0f, isLeft, actionDownOrMove = false, actionUp = true)
    }

    private class TextDelegate : KeyboardActionDelegate {
        var text = ""

        override fun commitText(text: String) {
            this.text += text
        }

        override fun sendInputAction(action: InputAction) {
            if (action == InputAction.SPACE) text += " "
        }

        override fun replaceTextBeforeCursor(charsToDelete: Int, text: String) {
            this.text = this.text.dropLast(charsToDelete) + text
        }

        override fun onModeChanged(mode: KeyboardMode) = Unit
        override fun onHapticFeedback(type: HapticType) = Unit
        override fun onSuggestionsUpdated(suggestions: List<Suggestion>) = Unit
        override fun getCurrentWordPrefix(): String = text.takeLastWhile { it.isLetterOrDigit() }
        override fun getTextBeforeCursor(maxCharacters: Int): String = text.takeLast(maxCharacters)
        override fun loadPredictionProfile(): String = ""
        override fun savePredictionProfile(serializedProfile: String) = Unit
    }

    private companion object {
        val SIX_SECTION_DEGREES = mapOf(
            Direction.SE to 0, Direction.S to 60, Direction.SW to 120,
            Direction.NW to 180, Direction.N to 240, Direction.NE to 300,
        )
        val EIGHT_SECTION_DEGREES = mapOf(
            Direction.E to 0, Direction.SE to 45, Direction.S to 90, Direction.SW to 135,
            Direction.W to 180, Direction.NW to 225, Direction.N to 270, Direction.NE to 315,
        )
    }
}

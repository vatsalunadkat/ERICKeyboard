package com.vatoo.erick.shared

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.TestTimeSource

@OptIn(ExperimentalCoroutinesApi::class)
class KeyboardStateMachineTest {

    @Test
    fun shiftedChordReturnsToNormalAfterCommit() = runTest {
        val delegate = RecordingDelegate()
        val stateMachine = KeyboardStateMachine(delegate, this)
        stateMachine.setAutoCapitalizationEnabled(false)

        rightSwipe(stateMachine, x = -100f, y = 100f)

        assertEquals(KeyboardMode.SHIFTED, stateMachine.currentMode)

    pressLeft(stateMachine, x = 0f, y = -100f)
    rightSwipe(stateMachine, x = 0f, y = -100f)

        assertEquals(listOf("A"), delegate.committedTexts)
        assertEquals(KeyboardMode.NORMAL, stateMachine.currentMode)

        releaseLeft(stateMachine)
    }

    @Test
    fun sixSectionSymbolsShiftedChordReturnsToSymbols() = runTest {
        val delegate = RecordingDelegate()
        val stateMachine = KeyboardStateMachine(delegate, this)
        stateMachine.setAutoCapitalizationEnabled(false)

        stateMachine.setDialSectionMode(DialSectionMode.SIX_SECTION)
        rightSwipe(stateMachine, x = -100f, y = -173.20508f)
        rightSwipe(stateMachine, x = 100f, y = -173.20508f)

        assertEquals(KeyboardMode.SYMBOLS_SHIFTED, stateMachine.currentMode)

        pressLeft(stateMachine, x = -100f, y = -173.20508f)
        rightSwipe(stateMachine, x = -100f, y = -173.20508f)

        assertEquals(listOf("\u2013"), delegate.committedTexts)
        assertEquals(KeyboardMode.SYMBOLS, stateMachine.currentMode)

        releaseLeft(stateMachine)
    }

    @Test
    fun sixSectionSymbolsToggleRestoresPreviousMode() = runTest {
        val delegate = RecordingDelegate()
        val stateMachine = KeyboardStateMachine(delegate, this)

        rightSwipe(stateMachine, x = -100f, y = -100f)
        assertEquals(KeyboardMode.CAPS_LOCKED, stateMachine.currentMode)

        stateMachine.setDialSectionMode(DialSectionMode.SIX_SECTION)
        rightSwipe(stateMachine, x = -100f, y = -173.20508f)
        assertEquals(KeyboardMode.SYMBOLS, stateMachine.currentMode)

        rightSwipe(stateMachine, x = -100f, y = -173.20508f)
        assertEquals(KeyboardMode.CAPS_LOCKED, stateMachine.currentMode)
    }

    @Test
    fun switchingToEightSectionExitsSymbolsMode() = runTest {
        val delegate = RecordingDelegate()
        val stateMachine = KeyboardStateMachine(delegate, this)

        stateMachine.setDialSectionMode(DialSectionMode.SIX_SECTION)
        rightSwipe(stateMachine, x = -100f, y = -173.20508f)
        assertEquals(KeyboardMode.SYMBOLS, stateMachine.currentMode)

        stateMachine.setDialSectionMode(DialSectionMode.EIGHT_SECTION)

        assertEquals(KeyboardMode.NORMAL, stateMachine.currentMode)
    }

    @Test
    fun togglingEmojiPanelStoresAndRestoresPreviousMode() = runTest {
        val delegate = RecordingDelegate()
        val stateMachine = KeyboardStateMachine(delegate, this)

        rightSwipe(stateMachine, x = -100f, y = -100f)
        assertEquals(KeyboardMode.CAPS_LOCKED, stateMachine.currentMode)

        stateMachine.toggleEmojiPanel()

        assertEquals(KeyboardMode.EMOJI, stateMachine.currentMode)
        assertEquals(KeyboardMode.EMOJI, delegate.modeChanges.last())

        stateMachine.toggleEmojiPanel()

        assertEquals(KeyboardMode.CAPS_LOCKED, stateMachine.currentMode)

        stateMachine.setDialSectionMode(DialSectionMode.SIX_SECTION)
        rightSwipe(stateMachine, x = -100f, y = -173.20508f)
        assertEquals(KeyboardMode.SYMBOLS, stateMachine.currentMode)

        stateMachine.toggleEmojiPanel()
        stateMachine.toggleEmojiPanel()

        assertEquals(KeyboardMode.SYMBOLS, stateMachine.currentMode)
    }

    @Test
    fun dialInputIsIgnoredInEmojiMode() = runTest {
        val delegate = RecordingDelegate()
        val stateMachine = KeyboardStateMachine(delegate, this)

        stateMachine.toggleEmojiPanel()

        pressLeft(stateMachine, x = 0f, y = -100f)
        rightSwipe(stateMachine, x = 0f, y = -100f)
        releaseLeft(stateMachine)
        stateMachine.handleControllerInput(0f, -1f, 0f, -1f)
        stateMachine.handleControllerInput(0f, 0f, 0f, 0f)

        assertEquals(KeyboardMode.EMOJI, stateMachine.currentMode)
        assertTrue(delegate.committedTexts.isEmpty())
        assertTrue(delegate.inputActions.isEmpty())
        assertTrue(stateMachine.areBothDialsAtHome())
        assertEquals("", stateMachine.getPreviewText())
    }

    @Test
    fun suggestionsAreSuppressedInEmojiMode() = runTest {
        val delegate = RecordingDelegate()
        val stateMachine = KeyboardStateMachine(delegate, this)

        pressLeft(stateMachine, x = 0f, y = -100f)
        rightSwipe(stateMachine, x = 0f, y = -100f)
        releaseLeft(stateMachine)

        assertEquals("a", stateMachine.getCurrentWordBuffer())
        assertTrue(stateMachine.currentSuggestions.isNotEmpty())

        stateMachine.toggleEmojiPanel()

        assertEquals(KeyboardMode.EMOJI, stateMachine.currentMode)
        assertEquals("a", stateMachine.getCurrentWordBuffer())
        assertTrue(stateMachine.currentSuggestions.isEmpty())
        assertEquals(emptyList(), delegate.suggestionsSnapshots.last())

        stateMachine.toggleEmojiPanel()

        assertEquals(KeyboardMode.NORMAL, stateMachine.currentMode)
        assertEquals("a", stateMachine.getCurrentWordBuffer())
        assertTrue(stateMachine.currentSuggestions.isNotEmpty())
        assertEquals(stateMachine.currentSuggestions, delegate.suggestionsSnapshots.last())
    }

    @Test
    fun acceptSuggestionReturnsDeleteCountForCurrentWord() = runTest {
        val delegate = RecordingDelegate()
        val stateMachine = KeyboardStateMachine(delegate, this)

        pressLeft(stateMachine, x = 0f, y = -100f)
        rightSwipe(stateMachine, x = 0f, y = -100f)
        releaseLeft(stateMachine)

        val result = stateMachine.acceptSuggestion(
            suggestion = "apple",
            textBeforeCursor = "a",
            textAfterCursor = ""
        )

        assertEquals(1, result.charsToDelete)
        assertEquals("apple", result.suggestion)
        assertEquals(" ", result.trailingText)
        assertEquals("", stateMachine.getCurrentWordBuffer())
        assertTrue(stateMachine.isNextWordMode)
    }

    @Test
    fun acceptSuggestionPreservesTrailingPunctuation() = runTest {
        val delegate = RecordingDelegate()
        val stateMachine = KeyboardStateMachine(delegate, this)

        pressLeft(stateMachine, x = 0f, y = -100f)
        rightSwipe(stateMachine, x = 0f, y = -100f)
        releaseLeft(stateMachine)

        val result = stateMachine.acceptSuggestion(
            suggestion = "apple",
            textBeforeCursor = "a",
            textAfterCursor = ","
        )

        assertEquals("", result.trailingText)
    }

    @Test
    fun aNewWordDoesNotJoinTheWordBehindTheCursor() = runTest {
        val stateMachine = KeyboardStateMachine(RecordingDelegate(), this)

        fun textFor(before: String, after: String): String {
            val result = stateMachine.acceptSuggestion("that", textBeforeCursor = before, textAfterCursor = after)
            return before + result.leadingText + result.suggestion + result.trailingText + after
        }

        assertEquals("that meet", textFor("", "meet"))
        assertEquals("see that meet", textFor("see ", "meet"))
        assertEquals("see that meet", textFor("see", " meet"))
        assertEquals("see that.", textFor("see", "."))
        assertEquals("see that", textFor("see", ""))
        assertEquals("I see that 'tis", textFor("I see ", "'tis"))
        assertEquals("'I see that'", textFor("'I see", "'"))

        // The typed letter belongs to another field, so the suggestion replaces nothing
        typeA(stateMachine)
        assertEquals("that meet", textFor("", "meet"))
    }

    @Test
    fun nextWordSuggestionAddsLeadingSpaceAfterPunctuation() = runTest {
        val delegate = RecordingDelegate()
        val stateMachine = KeyboardStateMachine(delegate, this)

        val result = stateMachine.acceptSuggestion(
            suggestion = "world",
            textBeforeCursor = "hello,",
            textAfterCursor = ""
        )

        assertEquals(0, result.charsToDelete)
        assertEquals(" ", result.leadingText)
    }

    @Test
    fun autoCapitalizationShiftsAfterSentencePunctuationAndSpace() = runTest {
        val delegate = RecordingDelegate(textBeforeCursor = "Hi. ")
        val stateMachine = KeyboardStateMachine(delegate, this)

        stateMachine.refreshAutoCapitalization()

        assertEquals(KeyboardMode.SHIFTED, stateMachine.currentMode)

        pressLeft(stateMachine, x = 0f, y = -100f)
        rightSwipe(stateMachine, x = 0f, y = -100f)

        assertEquals(listOf("A"), delegate.committedTexts)
        assertEquals("Hi. A", delegate.textBeforeCursor)
        assertEquals(KeyboardMode.NORMAL, stateMachine.currentMode)

        releaseLeft(stateMachine)
    }

    @Test
    fun autoCapitalizationShiftsAtStartOfEmptyField() = runTest {
        val delegate = RecordingDelegate(textBeforeCursor = "")
        val stateMachine = KeyboardStateMachine(delegate, this)

        stateMachine.refreshAutoCapitalization()

        assertEquals(KeyboardMode.SHIFTED, stateMachine.currentMode)
    }

    @Test
    fun autoCapitalizationShiftsAfterEnter() = runTest {
        val delegate = RecordingDelegate(textBeforeCursor = "Hello")
        val stateMachine = KeyboardStateMachine(delegate, this)

        rightSwipe(stateMachine, x = 0f, y = 100f)

        assertEquals(listOf(InputAction.ENTER), delegate.inputActions)
        assertEquals(KeyboardMode.SHIFTED, stateMachine.currentMode)
    }

    @Test
    fun autoCapitalizationCanBeDisabled() = runTest {
        val delegate = RecordingDelegate(textBeforeCursor = "Hi. ")
        val stateMachine = KeyboardStateMachine(delegate, this)

        stateMachine.setAutoCapitalizationEnabled(false)
        stateMachine.refreshAutoCapitalization()

        assertEquals(KeyboardMode.NORMAL, stateMachine.currentMode)
    }

    @Test
    fun manualShiftOffSuppressesAutoCapitalizationUntilContextChanges() = runTest {
        val delegate = RecordingDelegate(textBeforeCursor = "Hi. ")
        val stateMachine = KeyboardStateMachine(delegate, this)
        stateMachine.refreshAutoCapitalization()

        rightSwipe(stateMachine, x = -100f, y = 100f)
        stateMachine.refreshAutoCapitalization()

        assertEquals(KeyboardMode.NORMAL, stateMachine.currentMode)

        delegate.textBeforeCursor += "x"
        stateMachine.refreshAutoCapitalization()

        assertEquals(KeyboardMode.NORMAL, stateMachine.currentMode)
    }

    @Test
    fun autoCapitalizationDoesNotInterfereWithCapsLock() = runTest {
        val delegate = RecordingDelegate(textBeforeCursor = "Hi. ")
        val stateMachine = KeyboardStateMachine(delegate, this)

        rightSwipe(stateMachine, x = -100f, y = -100f)
        stateMachine.refreshAutoCapitalization()

        assertEquals(KeyboardMode.CAPS_LOCKED, stateMachine.currentMode)
    }

    @Test
    fun autoCapitalizationDoesNotInterfereWithSymbolsMode() = runTest {
        val delegate = RecordingDelegate(textBeforeCursor = "Hi. ")
        val stateMachine = KeyboardStateMachine(delegate, this)
        stateMachine.setDialSectionMode(DialSectionMode.SIX_SECTION)

        rightSwipe(stateMachine, x = -100f, y = -173.20508f)
        stateMachine.refreshAutoCapitalization()

        assertEquals(KeyboardMode.SYMBOLS, stateMachine.currentMode)
    }

    @Test
    fun autoCapitalizationWorksInSixSectionMode() = runTest {
        val delegate = RecordingDelegate(textBeforeCursor = "Hi. ")
        val stateMachine = KeyboardStateMachine(delegate, this)
        stateMachine.setDialSectionMode(DialSectionMode.SIX_SECTION)
        stateMachine.refreshAutoCapitalization()

        pressLeft(stateMachine, x = -100f, y = -173.20508f)
        rightSwipe(stateMachine, x = -100f, y = -173.20508f)

        assertEquals(listOf("A"), delegate.committedTexts)
        assertEquals(KeyboardMode.NORMAL, stateMachine.currentMode)

        releaseLeft(stateMachine)
    }

    @Test
    fun predictionDomainRefreshesDefaultSuggestions() = runTest {
        val delegate = RecordingDelegate()
        val stateMachine = KeyboardStateMachine(delegate, this)

        stateMachine.setPredictionDomain(PredictionDomain.GAMING)

        assertTrue(stateMachine.currentSuggestions.contains("Party"))
    }

    @Test
    fun switchingKeyboardLanguageRefreshesDefaultSuggestions() = runTest {
        val delegate = RecordingDelegate()
        val stateMachine = KeyboardStateMachine(delegate, this)

        stateMachine.setKeyboardLanguage(KeyboardLanguage.SPANISH)

        assertEquals(KeyboardLanguage.SPANISH, stateMachine.getKeyboardLanguage())
        assertTrue(stateMachine.currentSuggestions.contains("Hola"))
    }

    @Test
    fun switchingKeyboardLanguagePersistsPredictionProfilesAsBundle() = runTest {
        val delegate = RecordingDelegate().apply {
            serializedPredictionProfile = "[words]\nerick\t2\t1\n[bigrams]\nhello\terick\t3\n"
        }
        val stateMachine = KeyboardStateMachine(delegate, this)

        stateMachine.setKeyboardLanguage(KeyboardLanguage.SPANISH)

        assertTrue(delegate.serializedPredictionProfile.startsWith("[prediction-profiles]"))
    }

    @Test
    fun wordsLearnedInOneLanguageDoNotAppearInAnother() = runTest {
        val delegate = RecordingDelegate()
        val stateMachine = KeyboardStateMachine(delegate, this)
        val learnedWords = KeyboardLanguage.entries.associateWith { "qqq${'a' + it.ordinal}" }
        for ((language, word) in learnedWords) {
            stateMachine.setKeyboardLanguage(language)
            stateMachine.acceptSuggestion(word)
        }

        delegate.textBeforeCursor = "qqq"
        for ((language, word) in learnedWords) {
            stateMachine.setKeyboardLanguage(language)
            stateMachine.refreshCurrentWord()
            assertEquals(listOf(word), stateMachine.currentSuggestions, "$language")
        }
    }

    @Test
    fun aGermanNounKeepsItsCapitalAfterItIsLearned() = runTest {
        val delegate = RecordingDelegate(textBeforeCursor = "stra")
        val stateMachine = KeyboardStateMachine(delegate, this)
        stateMachine.setKeyboardLanguage(KeyboardLanguage.GERMAN)
        assertEquals("Straße", stateMachine.currentSuggestions.first())

        delegate.tapSuggestion(stateMachine, "Straße")

        assertEquals("Straße ", delegate.textBeforeCursor)
        assertEquals("[words]\nstraße\t2\t0\n[bigrams]\n", delegate.storedProfile(KeyboardLanguage.GERMAN))
        delegate.textBeforeCursor = "stra"
        stateMachine.refreshCurrentWord()
        assertEquals("Straße", stateMachine.currentSuggestions.first())
    }

    @Test
    fun theNextWordJoinsAnElision() = runTest {
        val cases = listOf(
            Triple(KeyboardLanguage.FRENCH, listOf("l'", "heure"), "l'heure"),
            Triple(KeyboardLanguage.FRENCH, listOf("c'est", "bon"), "c'est bon"),
            Triple(KeyboardLanguage.ITALIAN, listOf("dell'", "anno"), "dell'anno"),
            Triple(KeyboardLanguage.ITALIAN, listOf("un", "po'", "Ciao"), "un po' Ciao"),
            Triple(KeyboardLanguage.ITALIAN, listOf("va'", "a"), "va' a"),
            Triple(KeyboardLanguage.ENGLISH, listOf("dogs'", "I"), "dogs' I")
        )
        for ((language, words, text) in cases) {
            val delegate = RecordingDelegate()
            val stateMachine = KeyboardStateMachine(delegate, this)
            stateMachine.setKeyboardLanguage(language)

            words.forEach { delegate.tapSuggestion(stateMachine, it) }

            assertEquals(text, delegate.textBeforeCursor, "$language")
        }
    }

    @Test
    fun theNextWordJoinsAnElisionBehindAnOpeningQuote() = runTest {
        val delegate = RecordingDelegate()
        val stateMachine = KeyboardStateMachine(delegate, this)
        stateMachine.setKeyboardLanguage(KeyboardLanguage.FRENCH)
        delegate.textBeforeCursor = "'"

        delegate.tapSuggestion(stateMachine, "l'")
        delegate.tapSuggestion(stateMachine, "heure")

        assertEquals("'l'heure", delegate.textBeforeCursor)
        assertTrue("l'heure\t" in delegate.storedProfile(KeyboardLanguage.FRENCH))
    }

    @Test
    fun onlyAnElisionGetsNoSpaceWhenItReplacesTheTypedLetters() = runTest {
        val cases = listOf(
            Triple(KeyboardLanguage.FRENCH, "l'", "l'"),
            Triple(KeyboardLanguage.ITALIAN, "dell'", "dell'"),
            Triple(KeyboardLanguage.ITALIAN, "po'", "po' "),
            Triple(KeyboardLanguage.ITALIAN, "va'", "va' "),
            Triple(KeyboardLanguage.ENGLISH, "dogs'", "dogs' ")
        )
        for ((language, word, textAfterTap) in cases) {
            val delegate = RecordingDelegate(textBeforeCursor = word.take(1))
            val stateMachine = KeyboardStateMachine(delegate, this)
            stateMachine.setKeyboardLanguage(language)
            stateMachine.refreshCurrentWord()

            delegate.tapSuggestion(stateMachine, word)

            assertEquals(textAfterTap, delegate.textBeforeCursor, "$language")
        }
    }

    @Test
    fun aWordInQuotesGetsNoSpaceBeforeIt() = runTest {
        val delegate = RecordingDelegate(textBeforeCursor = "say '")
        val stateMachine = KeyboardStateMachine(delegate, this)

        delegate.tapSuggestion(stateMachine, "hello")

        assertEquals("say 'hello", delegate.textBeforeCursor)
    }

    @Test
    fun theWordAfterAnElisionIsLearnedWithoutIt() = runTest {
        val delegate = RecordingDelegate()
        val stateMachine = KeyboardStateMachine(delegate, this)
        stateMachine.setKeyboardLanguage(KeyboardLanguage.FRENCH)
        delegate.tapSuggestion(stateMachine, "l'")
        typeWord(stateMachine, "hist")
        assertTrue("l'histoire" in stateMachine.currentSuggestions)

        typeWord(stateMachine, "oire")
        swipeSpace(stateMachine)

        assertEquals("l'histoire ", delegate.textBeforeCursor)
        assertEquals(
            "[words]\nhistoire\t1\t0\nl'\t2\t0\n[bigrams]\nl'\thistoire\t1\n",
            delegate.storedProfile(KeyboardLanguage.FRENCH)
        )
    }

    @Test
    fun aTappedWordAfterAnElisionIsLearnedWithoutIt() = runTest {
        val delegate = RecordingDelegate(textBeforeCursor = "l'hist")
        val stateMachine = KeyboardStateMachine(delegate, this)
        stateMachine.setKeyboardLanguage(KeyboardLanguage.FRENCH)

        delegate.tapSuggestion(stateMachine, "l'histoire")

        assertEquals("l'histoire ", delegate.textBeforeCursor)
        assertEquals(
            "[words]\nhistoire\t2\t0\n[bigrams]\n",
            delegate.storedProfile(KeyboardLanguage.FRENCH)
        )
    }

    @Test
    fun anElisionAndTheNextWordCountAsTheWordOfTheList() = runTest {
        for (typed in listOf(false, true)) {
            val delegate = RecordingDelegate()
            val stateMachine = KeyboardStateMachine(delegate, this)
            stateMachine.setKeyboardLanguage(KeyboardLanguage.FRENCH)
            delegate.tapSuggestion(stateMachine, "j'")

            if (typed) {
                typeWord(stateMachine, "ai")
                swipeSpace(stateMachine)
            } else {
                delegate.tapSuggestion(stateMachine, "ai")
            }

            assertEquals(listOf("besoin", "pas", "envie"), stateMachine.currentSuggestions, "typed: $typed")
            assertTrue("j'ai\t" in delegate.storedProfile(KeyboardLanguage.FRENCH))
        }
    }

    @Test
    fun aGermanWordTakesTheCapitalThatFitsTheWordBefore() = runTest {
        val delegate = RecordingDelegate()
        val stateMachine = KeyboardStateMachine(delegate, this)
        stateMachine.setKeyboardLanguage(KeyboardLanguage.GERMAN)
        typeWord(stateMachine, "guten")
        swipeSpace(stateMachine)
        typeWord(stateMachine, "mor")
        assertEquals("Morgen", stateMachine.currentSuggestions.first())
    }

    /** Types [word] with the chords of the logical layout. */
    private fun typeWord(stateMachine: KeyboardStateMachine, word: String) {
        val logic = KeyboardLogic()
        val places = KeyboardLogic.directions8.zip(
            listOf(0f to -100f, 100f to -100f, 100f to 0f, 100f to 100f, 0f to 100f, -100f to 100f, -100f to 0f, -100f to -100f)
        )
        val chords = word.map { letter ->
            places.firstNotNullOf { (left, leftPlace) ->
                places.firstOrNull { (right, _) -> logic.getChordResult(left, right, KeyboardMode.NORMAL) == "$letter" }
                    ?.let { leftPlace to it.second }
            }
        }
        typeChords(stateMachine, chords) {}
    }

    @Test
    fun backspaceHoldStartsRepeatingAfterDelay() = runTest {
        val delegate = RecordingDelegate()
        val stateMachine = KeyboardStateMachine(delegate, this)

        stateMachine.handleTouch(-100f, 0f, isLeft = false, actionDownOrMove = true, actionUp = false)
        advanceTimeBy(299)
        runCurrent()
        assertEquals(emptyList(), delegate.inputActions)

        advanceTimeBy(1)
        runCurrent()

        assertEquals(listOf(InputAction.BACKSPACE), delegate.inputActions)

        stateMachine.handleTouch(0f, 0f, isLeft = false, actionDownOrMove = false, actionUp = true)
    }

    @Test
    fun backspaceHoldTransitionsToDeleteWordAfterThreshold() = runTest {
        val delegate = RecordingDelegate()
        val stateMachine = KeyboardStateMachine(delegate, this)

        stateMachine.handleTouch(-100f, 0f, isLeft = false, actionDownOrMove = true, actionUp = false)
        advanceTimeBy(1800)
        runCurrent()

        assertTrue(delegate.inputActions.count { it == InputAction.BACKSPACE } >= 10)
        assertTrue(delegate.inputActions.contains(InputAction.DELETE_WORD))

        stateMachine.handleTouch(0f, 0f, isLeft = false, actionDownOrMove = false, actionUp = true)
    }

    @Test
    fun assistedModeControllerInputLocksLeftDirectionAndFiresChord() = runTest {
        val delegate = RecordingDelegate()
        val stateMachine = KeyboardStateMachine(delegate, this)

        stateMachine.setInputMode(InputMode.ASSISTED)

        stateMachine.handleControllerInput(0f, -1f, 0f, 0f)
        stateMachine.handleControllerInput(0f, 0f, 0f, 0f)

        assertEquals(Direction.N, stateMachine.lockedLeftDir)

        stateMachine.handleControllerInput(0f, 0f, 0f, -1f)

        assertEquals("a", stateMachine.getPreviewText())

        stateMachine.handleControllerInput(0f, 0f, 0f, 0f)

        assertEquals(listOf("a"), delegate.committedTexts)
        assertEquals(Direction.NONE, stateMachine.lockedLeftDir)
    }

    @Test
    fun doubleSpaceWithinWindowTypesPeriodAndShifts() = runTest {
        val delegate = RecordingDelegate(textBeforeCursor = "hello")
        val clock = TestTimeSource()
        val stateMachine = KeyboardStateMachine(delegate, this, clock)

        doubleSpace(stateMachine, clock, gapMillis = 300)

        assertEquals("hello. ", delegate.textBeforeCursor)
        assertEquals(KeyboardMode.SHIFTED, stateMachine.currentMode)
    }

    @Test
    fun doubleSpaceAfterWindowKeepsTwoSpaces() = runTest {
        val delegate = RecordingDelegate(textBeforeCursor = "hello")
        val clock = TestTimeSource()
        val stateMachine = KeyboardStateMachine(delegate, this, clock)

        doubleSpace(stateMachine, clock, gapMillis = 301)

        assertEquals("hello  ", delegate.textBeforeCursor)
        assertEquals(KeyboardMode.NORMAL, stateMachine.currentMode)
    }

    @Test
    fun doubleSpacePeriodDoesNotShiftWhenAutoCapitalizationIsOff() = runTest {
        val delegate = RecordingDelegate(textBeforeCursor = "hello")
        val clock = TestTimeSource()
        val stateMachine = KeyboardStateMachine(delegate, this, clock)
        stateMachine.setAutoCapitalizationEnabled(false)

        doubleSpace(stateMachine, clock)

        assertEquals("hello. ", delegate.textBeforeCursor)
        assertEquals(KeyboardMode.NORMAL, stateMachine.currentMode)
    }

    @Test
    fun doubleSpacePeriodCanBeDisabled() = runTest {
        val delegate = RecordingDelegate(textBeforeCursor = "hello")
        val clock = TestTimeSource()
        val stateMachine = KeyboardStateMachine(delegate, this, clock)
        stateMachine.setDoubleSpacePeriodEnabled(false)

        doubleSpace(stateMachine, clock)

        assertEquals("hello  ", delegate.textBeforeCursor)
    }

    @Test
    fun doubleSpaceOnlyReplacesAfterWordOrClosingMark() = runTest {
        for (text in listOf("", "Hi.", "Hi!", "Hi,", "Hi ", "(")) {
            assertEquals("$text  ", textAfterDoubleSpace(text))
        }
        for (text in listOf("a", "\u00e9", "7", "a)", "a]", "a}", "a\"", "a'", "a\u201d", "a\u2019", "a\u00bb")) {
            assertEquals("$text. ", textAfterDoubleSpace(text))
        }
    }

    @Test
    fun thirdQuickSpaceAddsOneSpace() = runTest {
        val delegate = RecordingDelegate(textBeforeCursor = "hello")
        val clock = TestTimeSource()
        val stateMachine = KeyboardStateMachine(delegate, this, clock)

        doubleSpace(stateMachine, clock)
        clock += 100.milliseconds
        swipeSpace(stateMachine)

        assertEquals("hello.  ", delegate.textBeforeCursor)
    }

    @Test
    fun inputBetweenSpacesPreventsDoubleSpacePeriod() = runTest {
        val typed = RecordingDelegate(textBeforeCursor = "hello")
        val typing = KeyboardStateMachine(typed, this, TestTimeSource())
        swipeSpace(typing)
        pressLeft(typing, x = 0f, y = -100f)
        rightSwipe(typing, x = 0f, y = -100f)
        releaseLeft(typing)
        assertEquals("hello a", typed.textBeforeCursor)
        // The cursor moves back behind the first space: only the typed letter may stop the swap
        typed.textBeforeCursor = "hello "
        swipeSpace(typing)

        assertEquals("hello  ", typed.textBeforeCursor)

        val deleted = RecordingDelegate(textBeforeCursor = "hello ")
        val deleting = KeyboardStateMachine(deleted, this, TestTimeSource())
        swipeSpace(deleting)
        rightSwipe(deleting, x = -100f, y = 0f)
        swipeSpace(deleting)

        assertEquals("hello  ", deleted.textBeforeCursor)
    }

    @Test
    fun backspaceAfterDoubleSpacePeriodDeletesOneCharacter() = runTest {
        val delegate = RecordingDelegate(textBeforeCursor = "hello")
        val clock = TestTimeSource()
        val stateMachine = KeyboardStateMachine(delegate, this, clock)

        doubleSpace(stateMachine, clock)
        rightSwipe(stateMachine, x = -100f, y = 0f)

        assertEquals("hello.", delegate.textBeforeCursor)
    }

    @Test
    fun doubleSpacePeriodWorksInSixSectionMode() = runTest {
        val delegate = RecordingDelegate(textBeforeCursor = "hello")
        val clock = TestTimeSource()
        val stateMachine = KeyboardStateMachine(delegate, this, clock)
        stateMachine.setDialSectionMode(DialSectionMode.SIX_SECTION)

        doubleSpace(stateMachine, clock)

        assertEquals("hello. ", delegate.textBeforeCursor)
        assertEquals(KeyboardMode.SHIFTED, stateMachine.currentMode)
    }

    @Test
    fun doubleSpacePeriodWorksInEveryInputMode() = runTest {
        for (mode in InputMode.entries) {
            val delegate = RecordingDelegate(textBeforeCursor = "hello")
            val clock = TestTimeSource()
            val stateMachine = KeyboardStateMachine(delegate, this, clock)
            stateMachine.setInputMode(mode)

            doubleSpace(stateMachine, clock)

            assertEquals("hello. ", delegate.textBeforeCursor, "input mode $mode")
        }
    }

    @Test
    fun invalidChordReportsOneError() = runTest {
        val delegate = RecordingDelegate(textBeforeCursor = "x")
        val stateMachine = KeyboardStateMachine(delegate, this)
        stateMachine.setLayoutType(LayoutType.CUSTOM)
        stateMachine.activeCustomLayout = CustomLayout(
            id = "empty",
            name = "Empty",
            normalChordMap = emptyMap(),
            shiftedChordMap = emptyMap(),
            singleSwipeNormalMap = emptyMap(),
            singleSwipeShiftedMap = emptyMap()
        )

        pressLeft(stateMachine, x = 0f, y = -100f)
        rightSwipe(stateMachine, x = 0f, y = -100f)
        releaseLeft(stateMachine)

        assertTrue(delegate.committedTexts.isEmpty())
        assertEquals(listOf(HapticType.ERRORS), delegate.hapticReports)
    }

    @Test
    fun userModeChangesAreReportedOnce() = runTest {
        val delegate = RecordingDelegate(textBeforeCursor = "x")
        val stateMachine = KeyboardStateMachine(delegate, this)
        val oneReport = listOf(HapticType.MODE_CHANGES)

        repeat(2) {
            assertEquals(oneReport, delegate.hapticReportsOf { rightSwipe(stateMachine, x = -100f, y = -100f) }, "Caps Lock")
        }
        repeat(2) {
            assertEquals(oneReport, delegate.hapticReportsOf { stateMachine.toggleEmojiPanel() }, "Emoji")
        }
        stateMachine.setDialSectionMode(DialSectionMode.SIX_SECTION)
        repeat(2) {
            assertEquals(
                oneReport,
                delegate.hapticReportsOf { rightSwipe(stateMachine, x = -100f, y = -173.20508f) },
                "Symbols"
            )
        }
    }

    @Test
    fun shiftIsReportedOnceAsUtilityKey() = runTest {
        val delegate = RecordingDelegate(textBeforeCursor = "x")
        val stateMachine = KeyboardStateMachine(delegate, this)
        val oneReport = listOf(HapticType.UTILITY_KEYS)

        for (mode in listOf(KeyboardMode.SHIFTED, KeyboardMode.NORMAL)) {
            assertEquals(oneReport, delegate.hapticReportsOf { rightSwipe(stateMachine, x = -100f, y = 100f) })
            assertEquals(mode, stateMachine.currentMode)
        }

        stateMachine.setDialSectionMode(DialSectionMode.SIX_SECTION)
        rightSwipe(stateMachine, x = -100f, y = -173.20508f)
        for (mode in listOf(KeyboardMode.SYMBOLS_SHIFTED, KeyboardMode.SYMBOLS)) {
            assertEquals(oneReport, delegate.hapticReportsOf { rightSwipe(stateMachine, x = 100f, y = -173.20508f) })
            assertEquals(mode, stateMachine.currentMode)
        }
    }

    @Test
    fun automaticModeChangesAreNotReported() = runTest {
        val delegate = RecordingDelegate(textBeforeCursor = "Hi")
        val clock = TestTimeSource()
        val stateMachine = KeyboardStateMachine(delegate, this, clock)

        doubleSpace(stateMachine, clock)
        assertEquals(KeyboardMode.SHIFTED, stateMachine.currentMode)
        assertEquals(emptyList(), delegate.hapticReports, "automatic capital")

        pressLeft(stateMachine, x = 0f, y = -100f)
        rightSwipe(stateMachine, x = 0f, y = -100f)
        releaseLeft(stateMachine)
        assertEquals(KeyboardMode.NORMAL, stateMachine.currentMode)
        assertEquals(emptyList(), delegate.hapticReports, "return to lower case")

        // A setting that ends the symbols mode is not an action on the keyboard
        stateMachine.setDialSectionMode(DialSectionMode.SIX_SECTION)
        rightSwipe(stateMachine, x = -100f, y = -173.20508f)
        delegate.hapticReports.clear()
        stateMachine.setDialSectionMode(DialSectionMode.EIGHT_SECTION)
        assertEquals(KeyboardMode.NORMAL, stateMachine.currentMode)
        assertEquals(emptyList(), delegate.hapticReports, "end of the symbols mode")
    }

    @Test
    fun actionsThePlatformSeesAreNotReported() = runTest {
        val delegate = RecordingDelegate(textBeforeCursor = "x")
        val stateMachine = KeyboardStateMachine(delegate, this)

        pressLeft(stateMachine, x = 0f, y = -100f)
        rightSwipe(stateMachine, x = 0f, y = -100f)
        releaseLeft(stateMachine)
        swipeSpace(stateMachine)
        rightSwipe(stateMachine, x = 0f, y = 100f)
        stateMachine.acceptSuggestion("apple")

        assertEquals(listOf("a"), delegate.committedTexts)
        assertTrue(delegate.hapticReports.isEmpty())
    }

    @Test
    fun singleDeletionIsReportedAsUtilityKey() = runTest {
        val delegate = RecordingDelegate(textBeforeCursor = "one two")
        val stateMachine = KeyboardStateMachine(delegate, this)

        rightSwipe(stateMachine, x = -100f, y = 0f)
        assertEquals(listOf(InputAction.BACKSPACE), delegate.inputActions)
        assertEquals(listOf(HapticType.UTILITY_KEYS), delegate.hapticReports)

        stateMachine.setLayoutType(LayoutType.CUSTOM)
        stateMachine.activeCustomLayout = CustomLayout(
            id = "delete-word",
            name = "Delete word",
            normalChordMap = emptyMap(),
            shiftedChordMap = emptyMap(),
            singleSwipeNormalMap = mapOf(Direction.N to SingleSwipeBinding.Action(InputAction.DELETE_WORD)),
            singleSwipeShiftedMap = emptyMap()
        )
        rightSwipe(stateMachine, x = 0f, y = -100f)

        assertEquals(listOf(InputAction.BACKSPACE, InputAction.DELETE_WORD), delegate.inputActions)
        assertEquals(listOf(HapticType.UTILITY_KEYS, HapticType.UTILITY_KEYS), delegate.hapticReports)
    }

    @Test
    fun heldBackspaceReportsEachDeletionOnce() = runTest {
        val delegate = RecordingDelegate(textBeforeCursor = "x")
        val stateMachine = KeyboardStateMachine(delegate, this)

        stateMachine.handleTouch(-100f, 0f, isLeft = false, actionDownOrMove = true, actionUp = false)
        advanceTimeBy(299)
        runCurrent()
        assertTrue(delegate.hapticReports.isEmpty())

        // Characters, slow words, then fast words from 3 s on
        advanceTimeBy(3201)
        runCurrent()
        assertTrue(delegate.inputActions.contains(InputAction.DELETE_WORD))
        assertEquals(delegate.inputActions.map { HapticType.HELD_DELETE }, delegate.hapticReports)

        stateMachine.handleTouch(0f, 0f, isLeft = false, actionDownOrMove = false, actionUp = true)
        assertEquals(delegate.inputActions.size, delegate.hapticReports.size)
    }

    @Test
    fun heldBackspaceKnowsWhetherAControllerHoldsIt() = runTest {
        val stateMachine = KeyboardStateMachine(RecordingDelegate(textBeforeCursor = "x"), this)

        stateMachine.handleControllerInput(0f, 0f, -1f, 0f)
        assertEquals(false, stateMachine.isBackspaceHeldByController)
        advanceTimeBy(300)
        runCurrent()
        assertEquals(true, stateMachine.isBackspaceHeldByController)
        stateMachine.handleControllerInput(0f, 0f, 0f, 0f)
        assertEquals(false, stateMachine.isBackspaceHeldByController)

        stateMachine.handleTouch(-100f, 0f, isLeft = false, actionDownOrMove = true, actionUp = false)
        advanceTimeBy(300)
        runCurrent()
        assertEquals(false, stateMachine.isBackspaceHeldByController)
        stateMachine.handleTouch(0f, 0f, isLeft = false, actionDownOrMove = false, actionUp = true)
    }

    private fun TestScope.textAfterDoubleSpace(text: String): String {
        val delegate = RecordingDelegate(textBeforeCursor = text)
        val clock = TestTimeSource()
        doubleSpace(KeyboardStateMachine(delegate, this, clock), clock)
        return delegate.textBeforeCursor
    }

    private fun doubleSpace(stateMachine: KeyboardStateMachine, clock: TestTimeSource, gapMillis: Int = 100) {
        swipeSpace(stateMachine)
        clock += gapMillis.milliseconds
        swipeSpace(stateMachine)
    }

    // Right is Space on both the 8-section and the 6-section wheel.
    private fun swipeSpace(stateMachine: KeyboardStateMachine) {
        rightSwipe(stateMachine, x = 100f, y = 0f)
    }

    @Test
    fun blockingAWordUpdatesTheVisibleSuggestionsAtOnce() = runTest {
        val delegate = RecordingDelegate()
        val stateMachine = KeyboardStateMachine(delegate, this)
        assertEquals(listOf("I", "The", "Hello"), stateMachine.currentSuggestions)

        stateMachine.setBlockedWords(setOf("hello"))

        assertEquals(listOf("I", "The"), stateMachine.currentSuggestions)
        assertEquals(listOf("I", "The"), delegate.suggestionsSnapshots.last())
    }

    @Test
    fun unblockingAWordShowsItAgain() = runTest {
        val stateMachine = KeyboardStateMachine(RecordingDelegate(), this)

        stateMachine.setBlockedWords(setOf("hello"))
        stateMachine.setBlockedWords(emptySet())

        assertEquals(listOf("I", "The", "Hello"), stateMachine.currentSuggestions)
    }

    @Test
    fun blockedWordsStayBlockedAfterALanguageChange() = runTest {
        val stateMachine = KeyboardStateMachine(RecordingDelegate(), this)
        stateMachine.setKeyboardLanguage(KeyboardLanguage.SPANISH)
        assertTrue("Hola" in stateMachine.currentSuggestions)
        stateMachine.setKeyboardLanguage(KeyboardLanguage.ENGLISH)

        stateMachine.setBlockedWords(setOf("hola", "hello"))
        stateMachine.setKeyboardLanguage(KeyboardLanguage.SPANISH)
        assertTrue(stateMachine.currentSuggestions.isNotEmpty())
        assertTrue("Hola" !in stateMachine.currentSuggestions)

        stateMachine.setKeyboardLanguage(KeyboardLanguage.ENGLISH)
        assertEquals(listOf("I", "The"), stateMachine.currentSuggestions)
    }

    @Test
    fun blockedWordsStayBlockedAfterADomainChange() = runTest {
        val stateMachine = KeyboardStateMachine(RecordingDelegate(), this)

        stateMachine.setBlockedWords(setOf("quest"))
        stateMachine.setPredictionDomain(PredictionDomain.GAMING)

        assertEquals(listOf("Party", "Match", "I"), stateMachine.currentSuggestions)
    }

    @Test
    fun acceptingASuggestionDoesNotPredictABlockedWord() = runTest {
        val stateMachine = KeyboardStateMachine(RecordingDelegate(), this)
        stateMachine.setBlockedWords(setOf("am"))

        stateMachine.acceptSuggestion("I")

        assertEquals(listOf("have", "was", "will"), stateMachine.currentSuggestions)
    }

    @Test
    fun blockedWordIsStillTypedAndLearned() = runTest {
        val delegate = RecordingDelegate()
        val stateMachine = KeyboardStateMachine(delegate, this)
        stateMachine.setAutoCapitalizationEnabled(false)
        stateMachine.setBlockedWords(setOf("a"))

        pressLeft(stateMachine, x = 0f, y = -100f)
        rightSwipe(stateMachine, x = 0f, y = -100f)
        releaseLeft(stateMachine)
        assertTrue("a" !in stateMachine.currentSuggestions)
        rightSwipe(stateMachine, x = 100f, y = 0f)

        assertEquals(listOf("a"), delegate.committedTexts)
        assertEquals(listOf(InputAction.SPACE), delegate.inputActions)
        val profiles = PredictionProfileBundle.deserialize(delegate.serializedPredictionProfile)
        assertTrue(profiles.getValue(KeyboardLanguage.ENGLISH).contains("a\t1\t0"))
    }

    @Test
    fun togglingNumpadStoresAndRestoresPreviousMode() = runTest {
        val delegate = RecordingDelegate()
        val stateMachine = KeyboardStateMachine(delegate, this)
        rightSwipe(stateMachine, x = -100f, y = -100f)
        assertEquals(KeyboardMode.CAPS_LOCKED, stateMachine.currentMode)

        stateMachine.toggleNumpad()

        assertEquals(KeyboardMode.NUMPAD, stateMachine.currentMode)
        assertEquals(KeyboardMode.NUMPAD, delegate.modeChanges.last())
        assertTrue(stateMachine.isPanelOpen())

        pressNumpadKeys(stateMachine, "5")
        stateMachine.toggleNumpad()

        assertEquals(KeyboardMode.CAPS_LOCKED, stateMachine.currentMode)
        assertTrue(!stateMachine.isPanelOpen())
        assertEquals(DialSectionMode.EIGHT_SECTION, stateMachine.getDialSectionMode())
    }

    @Test
    fun numpadReturnsToSixSectionSymbols() = runTest {
        val stateMachine = KeyboardStateMachine(RecordingDelegate(), this)
        stateMachine.setDialSectionMode(DialSectionMode.SIX_SECTION)
        rightSwipe(stateMachine, x = -100f, y = -173.20508f)
        assertEquals(KeyboardMode.SYMBOLS, stateMachine.currentMode)

        stateMachine.toggleNumpad()
        pressNumpadKeys(stateMachine, "5")
        stateMachine.toggleNumpad()

        assertEquals(KeyboardMode.SYMBOLS, stateMachine.currentMode)
        assertEquals(DialSectionMode.SIX_SECTION, stateMachine.getDialSectionMode())
    }

    @Test
    fun switchingBetweenPanelsKeepsTheLastDialMode() = runTest {
        val stateMachine = KeyboardStateMachine(RecordingDelegate(), this)
        rightSwipe(stateMachine, x = -100f, y = -100f)
        assertEquals(KeyboardMode.CAPS_LOCKED, stateMachine.currentMode)

        stateMachine.toggleNumpad()
        stateMachine.toggleEmojiPanel()
        assertEquals(KeyboardMode.EMOJI, stateMachine.currentMode)
        stateMachine.toggleNumpad()
        assertEquals(KeyboardMode.NUMPAD, stateMachine.currentMode)
        stateMachine.toggleEmojiPanel()
        stateMachine.toggleEmojiPanel()

        assertEquals(KeyboardMode.CAPS_LOCKED, stateMachine.currentMode)
    }

    @Test
    fun switchingToEightSectionBehindAPanelExitsSymbolsMode() = runTest {
        val toggles = listOf(KeyboardStateMachine::toggleNumpad, KeyboardStateMachine::toggleEmojiPanel)
        for (toggle in toggles) {
            val stateMachine = KeyboardStateMachine(RecordingDelegate(textBeforeCursor = "a"), this)
            stateMachine.setDialSectionMode(DialSectionMode.SIX_SECTION)
            rightSwipe(stateMachine, x = -100f, y = -173.20508f)
            assertEquals(KeyboardMode.SYMBOLS, stateMachine.currentMode)

            toggle(stateMachine)
            stateMachine.setDialSectionMode(DialSectionMode.EIGHT_SECTION)
            assertTrue(stateMachine.isPanelOpen())
            toggle(stateMachine)

            assertEquals(KeyboardMode.NORMAL, stateMachine.currentMode)
        }
    }

    @Test
    fun dialInputIsIgnoredInNumpadMode() = runTest {
        val delegate = RecordingDelegate()
        val stateMachine = KeyboardStateMachine(delegate, this)
        stateMachine.toggleNumpad()

        pressLeft(stateMachine, x = 0f, y = -100f)
        rightSwipe(stateMachine, x = 0f, y = -100f)
        releaseLeft(stateMachine)
        stateMachine.handleControllerInput(0f, -1f, 0f, -1f)
        stateMachine.handleControllerInput(0f, 0f, 0f, 0f)

        assertEquals(KeyboardMode.NUMPAD, stateMachine.currentMode)
        assertTrue(delegate.committedTexts.isEmpty())
        assertTrue(delegate.inputActions.isEmpty())
        assertTrue(stateMachine.areBothDialsAtHome())
        assertEquals("", stateMachine.getPreviewText())
        assertTrue(stateMachine.getCharactersForDirection(Direction.N).isEmpty())
        assertTrue(stateMachine.getCharactersAtPosition(Direction.N).isEmpty())
    }

    @Test
    fun numpadCommitsTextAndSpace() = runTest {
        val delegate = RecordingDelegate()
        val stateMachine = KeyboardStateMachine(delegate, this)
        stateMachine.toggleNumpad()

        pressNumpadKeys(stateMachine, "5", "+", ".")
        stateMachine.commitNumpadKey(numpadSpace)

        assertEquals(listOf("5", "+", "."), delegate.committedTexts)
        assertEquals(listOf(InputAction.SPACE), delegate.inputActions)
        assertEquals("5+. ", delegate.textBeforeCursor)
        assertEquals(KeyboardMode.NUMPAD, stateMachine.currentMode)
    }

    @Test
    fun numpadKeysDoNothingWhenThePadIsClosed() = runTest {
        val delegate = RecordingDelegate(textBeforeCursor = "a")
        val stateMachine = KeyboardStateMachine(delegate, this)

        pressNumpadKeys(stateMachine, "5")
        stateMachine.pressNumpadBackspace()
        stateMachine.releaseNumpadBackspace()
        advanceTimeBy(1000)
        runCurrent()

        assertEquals("a", delegate.textBeforeCursor)
    }

    @Test
    fun suggestionsPauseOnTheNumpadAndFollowItsText() = runTest {
        val delegate = RecordingDelegate()
        val stateMachine = KeyboardStateMachine(delegate, this)
        pressLeft(stateMachine, x = 0f, y = -100f)
        rightSwipe(stateMachine, x = 0f, y = -100f)
        releaseLeft(stateMachine)
        assertEquals("a", stateMachine.getCurrentWordBuffer())

        stateMachine.toggleNumpad()
        assertTrue(stateMachine.currentSuggestions.isEmpty())
        assertEquals(emptyList(), delegate.suggestionsSnapshots.last())

        pressNumpadKeys(stateMachine, "5")
        assertEquals("a5", stateMachine.getCurrentWordBuffer())
        pressNumpadKeys(stateMachine, ",")
        assertEquals("", stateMachine.getCurrentWordBuffer())
        assertTrue(stateMachine.currentSuggestions.isEmpty())

        stateMachine.toggleNumpad()
        assertTrue(stateMachine.isNextWordMode)
        assertTrue(stateMachine.currentSuggestions.isNotEmpty())
        assertEquals(stateMachine.currentSuggestions, delegate.suggestionsSnapshots.last())
    }

    @Test
    fun wordsWithNumpadTextAreNotLearned() = runTest {
        val boundaries = mapOf<String, (KeyboardStateMachine) -> Unit>(
            "pad space" to { it.commitNumpadKey(numpadSpace) },
            "pad period" to { pressNumpadKeys(it, ".") },
            "dial space" to { it.toggleNumpad(); swipeSpace(it) },
        )
        for ((name, finishWord) in boundaries) {
            for (textInOtherField in listOf("", "hello")) {
                val delegate = RecordingDelegate()
                val stateMachine = KeyboardStateMachine(delegate, this)
                stateMachine.setAutoCapitalizationEnabled(false)
                if (textInOtherField.isNotEmpty()) typeHello(stateMachine)
                assertEquals(textInOtherField, delegate.textBeforeCursor)

                // The user goes to a PIN field, and the word buffer still has the text of the other field
                delegate.textBeforeCursor = ""
                stateMachine.toggleNumpad()
                pressNumpadKeys(stateMachine, "4", "0", "7", "1")
                finishWord(stateMachine)

                assertEquals("", stateMachine.getCurrentWordBuffer())
                assertEquals(emptyList(), learnedWords(delegate), "$textInOtherField, $name")
            }
        }
    }

    @Test
    fun shortenedNumpadWordIsNotLearned() = runTest {
        for (holdMillis in listOf(0L, 350L)) {
            val delegate = RecordingDelegate()
            val stateMachine = KeyboardStateMachine(delegate, this)
            stateMachine.toggleNumpad()
            pressNumpadKeys(stateMachine, "4", "0", "7", "1")

            stateMachine.pressNumpadBackspace()
            advanceTimeBy(holdMillis)
            runCurrent()
            stateMachine.releaseNumpadBackspace()
            assertEquals("407", stateMachine.getCurrentWordBuffer())
            stateMachine.commitNumpadKey(numpadSpace)

            assertEquals(emptyList(), learnedWords(delegate), "held for $holdMillis ms")
        }
    }

    @Test
    fun numpadWordIsNotLearnedWhenBackspaceReturnsToIt() = runTest {
        for (withDials in listOf(false, true)) {
            val delegate = RecordingDelegate()
            val stateMachine = KeyboardStateMachine(delegate, this)
            stateMachine.toggleNumpad()
            pressNumpadKeys(stateMachine, "4", "0", "7", "1")
            stateMachine.commitNumpadKey(numpadSpace)

            if (withDials) {
                stateMachine.toggleNumpad()
                rightSwipe(stateMachine, x = -100f, y = 0f)
                assertEquals("4071", stateMachine.getCurrentWordBuffer())
                swipeSpace(stateMachine)
            } else {
                tapNumpadBackspace(stateMachine)
                tapNumpadBackspace(stateMachine)
                assertEquals("407", stateMachine.getCurrentWordBuffer())
                stateMachine.commitNumpadKey(numpadSpace)
            }

            assertEquals(emptyList(), learnedWords(delegate), "with dials: $withDials")
        }
    }

    @Test
    fun wordsFromTheDialsAreStillLearnedAroundTheNumpad() = runTest {
        val delegate = RecordingDelegate()
        val stateMachine = KeyboardStateMachine(delegate, this)
        stateMachine.setAutoCapitalizationEnabled(false)

        // The comma from the pad ends the word, but it is not a part of it
        typeHello(stateMachine)
        stateMachine.toggleNumpad()
        pressNumpadKeys(stateMachine, ",")
        assertEquals(listOf("hello"), learnedWords(delegate))

        // The pad's only digit is deleted again, so nothing of the pad is left
        pressNumpadKeys(stateMachine, "4")
        tapNumpadBackspace(stateMachine)
        stateMachine.toggleNumpad()
        pressLeft(stateMachine, x = 0f, y = -100f)
        rightSwipe(stateMachine, x = 0f, y = -100f)
        releaseLeft(stateMachine)
        swipeSpace(stateMachine)
        assertEquals(setOf("hello", "a"), learnedWords(delegate).toSet())
    }

    @Test
    fun wordIsLearnedWhenItsOnlyNumpadDigitIsDeleted() = runTest {
        val delegate = RecordingDelegate()
        val stateMachine = KeyboardStateMachine(delegate, this)
        stateMachine.setAutoCapitalizationEnabled(false)

        typeHello(stateMachine)
        stateMachine.toggleNumpad()
        pressNumpadKeys(stateMachine, "4")
        tapNumpadBackspace(stateMachine)
        assertEquals("hello", stateMachine.getCurrentWordBuffer())
        stateMachine.commitNumpadKey(numpadSpace)

        assertEquals(listOf("hello"), learnedWords(delegate))
    }

    @Test
    fun wordWithDigitsThatBackspaceReadsBackIsNotLearned() = runTest {
        // A new keyboard does not know that the pad typed this text before it started
        val delegate = RecordingDelegate(textBeforeCursor = "4071 ")
        val stateMachine = KeyboardStateMachine(delegate, this)

        rightSwipe(stateMachine, x = -100f, y = 0f)
        assertEquals("4071", stateMachine.getCurrentWordBuffer())
        swipeSpace(stateMachine)

        assertEquals(emptyList(), learnedWords(delegate))
    }

    @Test
    fun cancelledNumpadBackspaceOnlyStopsTheRepeat() = runTest {
        for (heldMillis in listOf(100L, 500L)) {
            val delegate = RecordingDelegate(textBeforeCursor = "5".repeat(40))
            val stateMachine = KeyboardStateMachine(delegate, this)
            stateMachine.toggleNumpad()

            stateMachine.pressNumpadBackspace()
            advanceTimeBy(heldMillis)
            runCurrent()
            val deletions = delegate.inputActions.size
            assertEquals(heldMillis >= 300, deletions > 0)
            stateMachine.cancelNumpadBackspace()
            // The platform may still report the end of the touch
            stateMachine.releaseNumpadBackspace()
            advanceTimeBy(1000)
            runCurrent()

            assertEquals(deletions, delegate.inputActions.size, "held for $heldMillis ms")
            assertEquals(delegate.textBeforeCursor, stateMachine.getCurrentWordBuffer())
            tapNumpadBackspace(stateMachine)
            assertEquals(deletions + 1, delegate.inputActions.size)
        }
    }

    @Test
    fun numpadTextUpdatesAutoCapitalizationBehindThePad() = runTest {
        // Text before the cursor, keys, and the mode of the dials after the pad closes
        val cases = listOf(
            Triple("", "5", KeyboardMode.NORMAL),
            Triple("", "", KeyboardMode.SHIFTED),
            Triple("Hi", ". ", KeyboardMode.SHIFTED),
            Triple("Hi", ".", KeyboardMode.NORMAL),
            Triple("Hi. ", "5", KeyboardMode.NORMAL),
        )
        for ((before, keys, expected) in cases) {
            val delegate = RecordingDelegate(textBeforeCursor = before)
            val stateMachine = KeyboardStateMachine(delegate, this)
            stateMachine.refreshAutoCapitalization()

            stateMachine.toggleNumpad()
            for (key in keys) {
                if (key == ' ') stateMachine.commitNumpadKey(numpadSpace) else pressNumpadKeys(stateMachine, key.toString())
            }
            assertEquals(KeyboardMode.NUMPAD, stateMachine.currentMode)
            stateMachine.toggleNumpad()

            assertEquals(expected, stateMachine.currentMode, "\"$before\" then \"$keys\"")
        }
    }

    @Test
    fun manualShiftSurvivesTheNumpad() = runTest {
        val stateMachine = KeyboardStateMachine(RecordingDelegate(textBeforeCursor = "Hi"), this)
        rightSwipe(stateMachine, x = -100f, y = 100f)
        assertEquals(KeyboardMode.SHIFTED, stateMachine.currentMode)

        stateMachine.toggleNumpad()
        pressNumpadKeys(stateMachine, "5")
        stateMachine.toggleNumpad()

        assertEquals(KeyboardMode.SHIFTED, stateMachine.currentMode)
    }

    @Test
    fun turningAutoCapitalizationOffBehindTheNumpadRemovesItsShift() = runTest {
        val stateMachine = KeyboardStateMachine(RecordingDelegate(), this)
        stateMachine.refreshAutoCapitalization()
        assertEquals(KeyboardMode.SHIFTED, stateMachine.currentMode)

        stateMachine.toggleNumpad()
        stateMachine.setAutoCapitalizationEnabled(false)
        assertEquals(KeyboardMode.NUMPAD, stateMachine.currentMode)
        stateMachine.toggleNumpad()

        assertEquals(KeyboardMode.NORMAL, stateMachine.currentMode)
    }

    @Test
    fun quickSpacesOnTheNumpadStaySpaces() = runTest {
        val delegate = RecordingDelegate(textBeforeCursor = "5")
        val stateMachine = KeyboardStateMachine(delegate, this, TestTimeSource())
        stateMachine.toggleNumpad()

        stateMachine.commitNumpadKey(numpadSpace)
        stateMachine.commitNumpadKey(numpadSpace)
        assertEquals("5  ", delegate.textBeforeCursor)

        // One space on the pad and one on the dials are not a double space either, in both orders
        for (padFirst in listOf(true, false)) {
            delegate.textBeforeCursor = "5"
            if (padFirst) stateMachine.commitNumpadKey(numpadSpace)
            stateMachine.toggleNumpad()
            swipeSpace(stateMachine)
            stateMachine.toggleNumpad()
            if (!padFirst) stateMachine.commitNumpadKey(numpadSpace)
            assertEquals("5  ", delegate.textBeforeCursor, "pad first: $padFirst")
        }
    }

    @Test
    fun shortTapOnNumpadBackspaceDeletesOneCharacter() = runTest {
        val delegate = RecordingDelegate()
        val stateMachine = KeyboardStateMachine(delegate, this)
        stateMachine.toggleNumpad()
        pressNumpadKeys(stateMachine, "5", "6")

        stateMachine.pressNumpadBackspace()
        advanceTimeBy(299)
        runCurrent()
        assertEquals(emptyList(), delegate.inputActions)
        stateMachine.releaseNumpadBackspace()
        advanceTimeBy(1000)
        runCurrent()

        assertEquals(listOf(InputAction.BACKSPACE), delegate.inputActions)
        assertEquals("5", delegate.textBeforeCursor)
        assertEquals("5", stateMachine.getCurrentWordBuffer())
    }

    @Test
    fun heldNumpadBackspaceRepeatsLikeTheDials() = runTest {
        val dialDelegate = RecordingDelegate(textBeforeCursor = "5".repeat(40))
        val dials = KeyboardStateMachine(dialDelegate, this)
        val padDelegate = RecordingDelegate(textBeforeCursor = "5".repeat(40))
        val pad = KeyboardStateMachine(padDelegate, this)
        pad.toggleNumpad()

        dials.handleTouch(-100f, 0f, isLeft = false, actionDownOrMove = true, actionUp = false)
        pad.pressNumpadBackspace()
        for (step in 1..40) {
            advanceTimeBy(100)
            runCurrent()
            assertEquals(dialDelegate.inputActions, padDelegate.inputActions, "after ${step * 100} ms")
        }
        assertTrue(InputAction.DELETE_WORD in padDelegate.inputActions)

        dials.handleTouch(0f, 0f, isLeft = false, actionDownOrMove = false, actionUp = true)
        pad.releaseNumpadBackspace()
        val deletions = padDelegate.inputActions.size
        advanceTimeBy(1000)
        runCurrent()

        // The release after a hold deletes nothing more
        assertEquals(deletions, padDelegate.inputActions.size)
        assertEquals(pad.getCurrentWordBuffer(), padDelegate.textBeforeCursor)
    }

    @Test
    fun deletingEverythingOnTheNumpadShiftsTheNextLetter() = runTest {
        val delegate = RecordingDelegate(textBeforeCursor = "5")
        val stateMachine = KeyboardStateMachine(delegate, this)
        stateMachine.toggleNumpad()

        stateMachine.pressNumpadBackspace()
        stateMachine.releaseNumpadBackspace()
        stateMachine.toggleNumpad()

        assertEquals("", delegate.textBeforeCursor)
        assertEquals(KeyboardMode.SHIFTED, stateMachine.currentMode)
    }

    @Test
    fun numpadReportsItsHapticsLikeTheDials() = runTest {
        val delegate = RecordingDelegate(textBeforeCursor = "1".repeat(20))
        val stateMachine = KeyboardStateMachine(delegate, this)
        val modeChange = listOf(HapticType.MODE_CHANGES)

        assertEquals(modeChange, delegate.hapticReportsOf { stateMachine.toggleNumpad() }, "open")
        assertEquals(listOf(HapticType.UTILITY_KEYS), delegate.hapticReportsOf { tapNumpadBackspace(stateMachine) }, "tap")

        val held = delegate.hapticReportsOf {
            stateMachine.pressNumpadBackspace()
            advanceTimeBy(550)
            stateMachine.releaseNumpadBackspace()
        }
        assertEquals(List(3) { HapticType.HELD_DELETE }, held, "hold")

        val pageKey = NumpadLayout.pages.first().flatten().single { it.action == NumpadAction.CHANGE_PAGE }
        assertEquals(modeChange, delegate.hapticReportsOf { stateMachine.commitNumpadKey(pageKey) }, "page")
        assertEquals(KeyboardMode.NUMPAD, stateMachine.currentMode)
        assertEquals(modeChange, delegate.hapticReportsOf { stateMachine.toggleNumpad() }, "close")
    }

    @Test
    fun leavingTheNumpadStopsAHeldBackspace() = runTest {
        val toggles = listOf(KeyboardStateMachine::toggleNumpad, KeyboardStateMachine::toggleEmojiPanel)
        for (toggle in toggles) {
            val delegate = RecordingDelegate(textBeforeCursor = "5".repeat(40))
            val stateMachine = KeyboardStateMachine(delegate, this)
            stateMachine.toggleNumpad()
            stateMachine.pressNumpadBackspace()
            advanceTimeBy(500)
            runCurrent()

            toggle(stateMachine)
            val deletions = delegate.inputActions.size
            advanceTimeBy(1000)
            runCurrent()
            // The finger leaves the key only after the pad is gone
            stateMachine.releaseNumpadBackspace()

            assertTrue(deletions > 0)
            assertEquals(deletions, delegate.inputActions.size)
        }
    }

    private val numpadSpace = NumpadKey("Space", NumpadAction.SPACE)

    private fun tapNumpadBackspace(stateMachine: KeyboardStateMachine) {
        stateMachine.pressNumpadBackspace()
        stateMachine.releaseNumpadBackspace()
    }

    private fun typeHello(stateMachine: KeyboardStateMachine, afterEachLetter: () -> Unit = {}) {
        val h = (100f to -100f) to (100f to 0f)
        val e = (0f to -100f) to (0f to 100f)
        val l = (100f to 0f) to (100f to -100f)
        typeChords(stateMachine, listOf(h, e, l), afterEachLetter)
        typeLo(stateMachine, afterEachLetter)
    }

    private fun typeLo(stateMachine: KeyboardStateMachine, afterEachLetter: () -> Unit = {}) {
        val l = (100f to 0f) to (100f to -100f)
        val o = (100f to 0f) to (0f to 100f)
        typeChords(stateMachine, listOf(l, o), afterEachLetter)
    }

    private fun typeMp3(stateMachine: KeyboardStateMachine, afterEachLetter: () -> Unit) {
        val m = (100f to 0f) to (100f to 0f)
        val p = (100f to 100f) to (0f to -100f)
        val three = (-100f to 0f) to (100f to 0f)
        typeChords(stateMachine, listOf(m, p, three), afterEachLetter)
    }

    private fun typeChords(
        stateMachine: KeyboardStateMachine,
        chords: List<Pair<Pair<Float, Float>, Pair<Float, Float>>>,
        afterEachLetter: () -> Unit
    ) {
        for ((left, right) in chords) {
            pressLeft(stateMachine, x = left.first, y = left.second)
            rightSwipe(stateMachine, x = right.first, y = right.second)
            releaseLeft(stateMachine)
            afterEachLetter()
        }
    }

    private fun learnedWords(delegate: RecordingDelegate): List<String> {
        val profile = PredictionProfileBundle.deserialize(delegate.serializedPredictionProfile)[KeyboardLanguage.ENGLISH].orEmpty()
        return profile.substringAfter("[words]").substringBefore("[bigrams]").lines()
            .filter { it.isNotBlank() }
            .map { it.substringBefore('\t') }
    }

    private fun pressNumpadKeys(stateMachine: KeyboardStateMachine, vararg texts: String) {
        texts.forEach { stateMachine.commitNumpadKey(NumpadKey(it)) }
    }

    @Test
    fun wordDeletedOutsideStaysDeletedWhenTheNextWordIsLearned() = runTest {
        val delegate = RecordingDelegate()
        val stateMachine = KeyboardStateMachine(delegate, this)
        stateMachine.acceptSuggestion("erick")
        stateMachine.acceptSuggestion("keyboard")
        delegate.storeProfiles(KeyboardLanguage.ENGLISH to "[words]\nerick\t2\t1\n[bigrams]\n")

        stateMachine.acceptSuggestion("typing")

        // Also no pair of the deleted word with the next one
        assertEquals("[words]\nerick\t2\t1\ntyping\t2\t1\n[bigrams]\n", delegate.storedProfile(KeyboardLanguage.ENGLISH))
    }

    @Test
    fun wordsClearedOutsideStayClearedWhenTheLanguageChanges() = runTest {
        val delegate = RecordingDelegate()
        val stateMachine = KeyboardStateMachine(delegate, this)
        stateMachine.acceptSuggestion("erick")
        delegate.storeProfiles()

        stateMachine.setKeyboardLanguage(KeyboardLanguage.SPANISH)

        assertEquals("[words]\n[bigrams]\n", delegate.storedProfile(KeyboardLanguage.ENGLISH))
    }

    @Test
    fun changeOutsideInAnotherLanguageIsKept() = runTest {
        val delegate = RecordingDelegate()
        val stateMachine = KeyboardStateMachine(delegate, this)
        stateMachine.acceptSuggestion("erick")
        delegate.storeProfiles(
            KeyboardLanguage.ENGLISH to "[words]\nerick\t2\t1\n[bigrams]\n",
            KeyboardLanguage.SPANISH to "[words]\nni\u00f1era\t1\t1\n[bigrams]\n"
        )

        stateMachine.acceptSuggestion("typing")

        assertEquals("[words]\nni\u00f1era\t1\t1\n[bigrams]\n", delegate.storedProfile(KeyboardLanguage.SPANISH))
    }

    @Test
    fun wordsStayLearnedWhenThePlatformCannotStoreThem() = runTest {
        // The iOS keyboard without Full Access, and the diagnostics screen on Android
        val delegate = RecordingDelegate(canStoreProfile = false)
        val stateMachine = KeyboardStateMachine(delegate, this)

        stateMachine.acceptSuggestion("erick")
        stateMachine.acceptSuggestion("keyboard")
        stateMachine.acceptSuggestion("erick")

        assertEquals("keyboard", stateMachine.currentSuggestions.first())
    }

    @Test
    fun refreshShowsAnOutsideChangeAndKeepsTheOtherSettings() = runTest {
        val delegate = RecordingDelegate(textBeforeCursor = "eri")
        val stateMachine = KeyboardStateMachine(delegate, this)
        stateMachine.setKeyboardLanguage(KeyboardLanguage.SPANISH)
        stateMachine.setPredictionDomain(PredictionDomain.GAMING)
        stateMachine.setBlockedWords(setOf("erizo", "era", "match"))
        assertEquals(emptyList(), stateMachine.currentSuggestions)

        delegate.storeProfiles(KeyboardLanguage.SPANISH to "[words]\nerick\t2\t1\nerizo\t9\t1\n[bigrams]\n")
        stateMachine.refreshPredictionProfile()

        assertEquals(KeyboardLanguage.SPANISH, stateMachine.getKeyboardLanguage())
        assertEquals(listOf("erick"), stateMachine.currentSuggestions)
        assertEquals(listOf("erick"), delegate.suggestionsSnapshots.last())

        // A new sentence shows the defaults of the language
        stateMachine.acceptSuggestion("erick")
        assertEquals("Hola", stateMachine.currentSuggestions.first())
    }

    @Test
    fun refreshKeepsTheDomainAndTheBlockedWords() = runTest {
        val delegate = RecordingDelegate()
        val stateMachine = KeyboardStateMachine(delegate, this)
        stateMachine.setPredictionDomain(PredictionDomain.GAMING)
        stateMachine.setBlockedWords(setOf("match"))

        delegate.storeProfiles(KeyboardLanguage.ENGLISH to "[words]\nerick\t2\t1\n[bigrams]\n")
        stateMachine.refreshPredictionProfile()

        // A new sentence shows the defaults of the domain, without the blocked word
        stateMachine.acceptSuggestion("erick")
        assertEquals(listOf("Party", "Quest", "I"), stateMachine.currentSuggestions)
    }

    @Test
    fun refreshRemovesADeletedWordFromTheVisibleSuggestions() = runTest {
        val delegate = RecordingDelegate()
        val stateMachine = KeyboardStateMachine(delegate, this)
        stateMachine.acceptSuggestion("hello")
        stateMachine.acceptSuggestion("erick")
        stateMachine.acceptSuggestion("hello")
        assertEquals("erick", stateMachine.currentSuggestions.first())

        delegate.serializedPredictionProfile =
            LearnedWords.deleteWord(delegate.serializedPredictionProfile, KeyboardLanguage.ENGLISH, "erick")
        stateMachine.refreshPredictionProfile()

        assertTrue("erick" !in stateMachine.currentSuggestions)
    }

    @Test
    fun refreshWithoutAnOutsideChangeDoesNothing() = runTest {
        val delegate = RecordingDelegate()
        val stateMachine = KeyboardStateMachine(delegate, this)
        stateMachine.acceptSuggestion("erick")
        val updates = delegate.suggestionsSnapshots.size

        stateMachine.refreshPredictionProfile()

        assertEquals(updates, delegate.suggestionsSnapshots.size)
    }

    @Test
    fun wordDeletedWhileTheKeyboardHoldsItIsNotLearnedAtTheNextSpace() = runTest {
        val delegate = RecordingDelegate()
        val stateMachine = KeyboardStateMachine(delegate, this)
        stateMachine.setAutoCapitalizationEnabled(false)
        typeA(stateMachine)
        swipeSpace(stateMachine)
        typeA(stateMachine)
        delegate.deleteWord("a")

        swipeSpace(stateMachine)
        assertEquals("[words]\n[bigrams]\n", delegate.storedProfile(KeyboardLanguage.ENGLISH))

        // The next word makes no pair with it, and typing the word again learns it as usual
        typeA(stateMachine)
        swipeSpace(stateMachine)
        assertEquals("[words]\na\t1\t0\n[bigrams]\n", delegate.storedProfile(KeyboardLanguage.ENGLISH))
    }

    @Test
    fun refreshKeepsADeletedWordInTheBufferButDoesNotLearnItOnce() = runTest {
        val delegate = RecordingDelegate()
        val stateMachine = stateMachineHoldingDeletedA(delegate)
        assertEquals("a", stateMachine.getCurrentWordBuffer())

        // A second opening without a change keeps the mark
        stateMachine.refreshPredictionProfile()
        swipeSpace(stateMachine)
        assertEquals("[words]\n[bigrams]\n", delegate.storedProfile(KeyboardLanguage.ENGLISH))

        typeA(stateMachine)
        swipeSpace(stateMachine)
        assertEquals("[words]\na\t1\t0\n[bigrams]\n", delegate.storedProfile(KeyboardLanguage.ENGLISH))
    }

    @Test
    fun aLongerWordThatStartsWithTheDeletedWordIsLearned() = runTest {
        val delegate = RecordingDelegate()
        val stateMachine = stateMachineHoldingDeletedA(delegate)

        // Like "cat", deleted, and then "cats"
        typeA(stateMachine)
        assertEquals("aa", stateMachine.getCurrentWordBuffer())
        swipeSpace(stateMachine)
        assertEquals("[words]\naa\t1\t1\n[bigrams]\n", delegate.storedProfile(KeyboardLanguage.ENGLISH))

        // That finished word ended the mark
        typeA(stateMachine)
        swipeSpace(stateMachine)
        assertEquals("[words]\na\t1\t0\naa\t1\t1\n[bigrams]\naa\ta\t1\n", delegate.storedProfile(KeyboardLanguage.ENGLISH))
    }

    @Test
    fun aWordWithNumpadTextEndsTheMarkOfADeletedWord() = runTest {
        val delegate = RecordingDelegate()
        val stateMachine = stateMachineHoldingDeletedA(delegate)

        // Like "cat", deleted, and then "cat1"
        stateMachine.toggleNumpad()
        pressNumpadKeys(stateMachine, "1")
        stateMachine.commitNumpadKey(numpadSpace)
        stateMachine.toggleNumpad()
        assertEquals("[words]\n[bigrams]\n", delegate.storedProfile(KeyboardLanguage.ENGLISH))

        typeA(stateMachine)
        swipeSpace(stateMachine)
        assertEquals("[words]\na\t1\t0\n[bigrams]\n", delegate.storedProfile(KeyboardLanguage.ENGLISH))
    }

    @Test
    fun aWordDeletedInOneLanguageIsLearnedInAnother() = runTest {
        val delegate = RecordingDelegate()
        val stateMachine = stateMachineHoldingDeletedA(delegate)

        stateMachine.setKeyboardLanguage(KeyboardLanguage.SPANISH)
        assertEquals("a", stateMachine.getCurrentWordBuffer())
        swipeSpace(stateMachine)

        assertEquals("[words]\na\t1\t0\n[bigrams]\n", delegate.storedProfile(KeyboardLanguage.SPANISH))
        assertEquals("[words]\n[bigrams]\n", delegate.storedProfile(KeyboardLanguage.ENGLISH))
    }

    @Test
    fun aWordOfMoreThan64CharactersIsNotLearned() = runTest {
        val delegate = RecordingDelegate()
        val stateMachine = KeyboardStateMachine(delegate, this)
        val longest = "a".repeat(64)

        stateMachine.acceptSuggestion("hello")
        stateMachine.acceptSuggestion(longest + "a")
        stateMachine.acceptSuggestion(longest)

        assertEquals("[words]\n$longest\t2\t1\nhello\t2\t0\n[bigrams]\n", delegate.storedProfile(KeyboardLanguage.ENGLISH))
    }

    @Test
    fun refreshKeepsTheTypedTextWhenAnotherWordIsDeleted() = runTest {
        val delegate = RecordingDelegate()
        val stateMachine = KeyboardStateMachine(delegate, this)
        stateMachine.setAutoCapitalizationEnabled(false)
        stateMachine.acceptSuggestion("erick")
        swipeSpace(stateMachine)
        typeA(stateMachine)
        delegate.deleteWord("erick")

        stateMachine.refreshPredictionProfile()

        assertEquals("a", stateMachine.getCurrentWordBuffer())
        swipeSpace(stateMachine)
        assertEquals("[words]\na\t1\t0\n[bigrams]\n", delegate.storedProfile(KeyboardLanguage.ENGLISH))
    }

    @Test
    fun aPrivateFieldLearnsNoWordAndNoPair() = runTest {
        val typeInField = mapOf<String, (KeyboardStateMachine) -> Unit>(
            "dials" to { typeHello(it); swipeSpace(it); typeA(it); swipeSpace(it) },
            "enter" to { typeHello(it); rightSwipe(it, x = 0f, y = 100f) },
            "pad period" to { typeHello(it); it.toggleNumpad(); pressNumpadKeys(it, "."); it.toggleNumpad() },
            "pad space" to { typeHello(it); it.toggleNumpad(); it.commitNumpadKey(numpadSpace); it.toggleNumpad() },
            "double space" to { typeHello(it); swipeSpace(it); swipeSpace(it) },
            "suggestion" to { it.acceptSuggestion("hello"); it.acceptSuggestion("erick") },
            "backspace" to { typeHello(it); swipeSpace(it); rightSwipe(it, x = -100f, y = 0f); swipeSpace(it) },
        )
        for ((name, type) in typeInField) {
            val delegate = RecordingDelegate()
            val stateMachine = KeyboardStateMachine(delegate, this, TestTimeSource())
            stateMachine.setAutoCapitalizationEnabled(false)

            stateMachine.setPrivateField(true)
            type(stateMachine)
            assertEquals("", stateMachine.getCurrentWordBuffer(), name)
            assertEquals(emptyList(), learnedWords(delegate), name)

            // The next field learns as before, and makes no pair with the private text
            delegate.textBeforeCursor = ""
            stateMachine.setPrivateField(false)
            typeA(stateMachine)
            swipeSpace(stateMachine)
            assertEquals("[words]\na\t1\t0\n[bigrams]\n", delegate.storedProfile(KeyboardLanguage.ENGLISH), name)
        }
    }

    @Test
    fun aFieldWithoutLearningShowsSuggestionsButLearnsNothing() = runTest {
        val typeInField = mapOf<String, (KeyboardStateMachine) -> Unit>(
            "dials" to { typeHello(it); swipeSpace(it); typeA(it); swipeSpace(it) },
            "enter" to { typeHello(it); rightSwipe(it, x = 0f, y = 100f) },
            "pad period" to { typeHello(it); it.toggleNumpad(); pressNumpadKeys(it, "."); it.toggleNumpad() },
            "suggestion" to { it.acceptSuggestion("hello"); it.acceptSuggestion("erick") },
        )
        for ((name, type) in typeInField) {
            val delegate = RecordingDelegate()
            val stateMachine = KeyboardStateMachine(delegate, this)
            stateMachine.setAutoCapitalizationEnabled(false)

            stateMachine.setFieldAllowsLearning(false)
            assertEquals(false, stateMachine.isLearningAllowed, name)
            type(stateMachine)
            assertTrue(stateMachine.currentSuggestions.isNotEmpty(), name)
            assertEquals(emptyList(), learnedWords(delegate), name)

            // The next field learns as before, and makes no pair with the text of this one
            delegate.textBeforeCursor = ""
            stateMachine.setFieldAllowsLearning(true)
            assertTrue(stateMachine.isLearningAllowed, name)
            typeA(stateMachine)
            swipeSpace(stateMachine)
            assertEquals("[words]\na\t1\t0\n[bigrams]\n", delegate.storedProfile(KeyboardLanguage.ENGLISH), name)
        }
    }

    @Test
    fun wordsAroundAFieldWithoutLearningMakeNoPair() = runTest {
        val delegate = RecordingDelegate()
        val stateMachine = KeyboardStateMachine(delegate, this)
        stateMachine.setAutoCapitalizationEnabled(false)
        typeHello(stateMachine)
        swipeSpace(stateMachine)

        stateMachine.setFieldAllowsLearning(false)
        stateMachine.setFieldAllowsLearning(true)
        typeA(stateMachine)
        swipeSpace(stateMachine)

        assertEquals("[words]\na\t1\t0\nhello\t1\t0\n[bigrams]\n", delegate.storedProfile(KeyboardLanguage.ENGLISH))
    }

    @Test
    fun aFieldWithoutLearningSuggestsTheNextWord() = runTest {
        val delegate = RecordingDelegate()
        delegate.storeProfiles(KeyboardLanguage.ENGLISH to "[words]\nhello\t3\t0\nerick\t3\t1\n[bigrams]\nhello\terick\t3\n")
        val stateMachine = KeyboardStateMachine(delegate, this)
        stateMachine.setAutoCapitalizationEnabled(false)
        val stored = delegate.storedProfile(KeyboardLanguage.ENGLISH)

        stateMachine.setFieldAllowsLearning(false)
        typeHello(stateMachine)
        swipeSpace(stateMachine)

        assertEquals("erick", stateMachine.currentSuggestions.first())
        assertEquals(stored, delegate.storedProfile(KeyboardLanguage.ENGLISH))
    }

    @Test
    fun aHalfWordIsNotLearnedAfterAFieldWithoutLearning() = runTest {
        for (startsAllowed in listOf(false, true)) {
            val delegate = RecordingDelegate()
            val stateMachine = KeyboardStateMachine(delegate, this)
            stateMachine.setAutoCapitalizationEnabled(false)

            stateMachine.setFieldAllowsLearning(startsAllowed)
            typeHello(stateMachine)
            // The text is still there, as when the same field changes its settings
            stateMachine.setFieldAllowsLearning(!startsAllowed)
            assertEquals("hello", stateMachine.getCurrentWordBuffer(), "starts allowed: $startsAllowed")
            swipeSpace(stateMachine)

            assertEquals(emptyList(), learnedWords(delegate), "starts allowed: $startsAllowed")
        }
    }

    @Test
    fun theSameLearningValueKeepsTheTypedWord() = runTest {
        val delegate = RecordingDelegate()
        val stateMachine = KeyboardStateMachine(delegate, this)
        stateMachine.setAutoCapitalizationEnabled(false)

        typeHello(stateMachine)
        stateMachine.setFieldAllowsLearning(true)
        swipeSpace(stateMachine)

        assertEquals(listOf("hello"), learnedWords(delegate))
    }

    @Test
    fun aPrivateFieldAllowsNoLearning() = runTest {
        val stateMachine = KeyboardStateMachine(RecordingDelegate(), this)

        assertTrue(stateMachine.isLearningAllowed)
        stateMachine.setPrivateField(true)
        assertEquals(false, stateMachine.isLearningAllowed)
    }

    @Test
    fun aSuggestionForAnotherFieldDeletesNothingAndMakesNoPair() = runTest {
        val delegate = RecordingDelegate()
        val stateMachine = KeyboardStateMachine(delegate, this)
        stateMachine.setAutoCapitalizationEnabled(false)
        typeHello(stateMachine)
        swipeSpace(stateMachine)
        typeA(stateMachine)

        // The other field also ends with the typed letter
        stateMachine.forgetCurrentWord()
        val result = stateMachine.acceptSuggestion("and", textBeforeCursor = "pizza")

        assertEquals(0, result.charsToDelete)
        assertEquals(" and", result.leadingText + result.suggestion + result.trailingText)
        assertEquals("[words]\nand\t2\t0\nhello\t1\t0\n[bigrams]\n", delegate.storedProfile(KeyboardLanguage.ENGLISH))
    }

    @Test
    fun aHalfWordIsNotJoinedWithTextFromAPrivateField() = runTest {
        for (startsPrivate in listOf(false, true)) {
            val delegate = RecordingDelegate()
            val stateMachine = KeyboardStateMachine(delegate, this)
            stateMachine.setAutoCapitalizationEnabled(false)

            stateMachine.setPrivateField(startsPrivate)
            typeHello(stateMachine)
            delegate.textBeforeCursor = ""
            stateMachine.setPrivateField(!startsPrivate)
            assertEquals("", stateMachine.getCurrentWordBuffer(), "starts private: $startsPrivate")
            typeA(stateMachine)
            swipeSpace(stateMachine)

            val expected = if (startsPrivate) listOf("a") else emptyList()
            assertEquals(expected, learnedWords(delegate), "starts private: $startsPrivate")
        }
    }

    @Test
    fun wordsAroundAPrivateFieldMakeNoPair() = runTest {
        val delegate = RecordingDelegate()
        val stateMachine = KeyboardStateMachine(delegate, this)
        stateMachine.setAutoCapitalizationEnabled(false)
        typeHello(stateMachine)
        swipeSpace(stateMachine)

        stateMachine.setPrivateField(true)
        stateMachine.setPrivateField(false)
        typeA(stateMachine)
        swipeSpace(stateMachine)

        assertEquals("[words]\na\t1\t0\nhello\t1\t0\n[bigrams]\n", delegate.storedProfile(KeyboardLanguage.ENGLISH))
    }

    @Test
    fun aPrivateFieldShowsNoSuggestions() = runTest {
        val delegate = RecordingDelegate()
        val events = mapOf<String, (KeyboardStateMachine) -> Unit>(
            "start" to { },
            "letter" to { typeA(it) },
            "space" to { swipeSpace(it) },
            "backspace" to { rightSwipe(it, x = -100f, y = 0f) },
            "suggestion" to { it.acceptSuggestion("I") },
            "language" to { it.setKeyboardLanguage(KeyboardLanguage.SPANISH) },
            "domain" to { it.setPredictionDomain(PredictionDomain.GAMING) },
            "blocked words" to { it.setBlockedWords(setOf("hello")) },
            "learned words" to {
                delegate.storeProfiles(KeyboardLanguage.ENGLISH to "[words]\nhelium\t2\t1\n[bigrams]\n")
                it.refreshPredictionProfile()
            },
            "emoji panel" to { it.toggleEmojiPanel(); it.toggleEmojiPanel() },
            "number pad" to { it.toggleNumpad(); pressNumpadKeys(it, "5"); it.toggleNumpad() },
        )
        for ((name, event) in events) {
            delegate.textBeforeCursor = "hel"
            delegate.storeProfiles()
            val stateMachine = KeyboardStateMachine(delegate, this)
            assertTrue(stateMachine.currentSuggestions.isNotEmpty())

            stateMachine.setPrivateField(true)
            event(stateMachine)

            assertEquals(emptyList(), stateMachine.currentSuggestions, name)
            assertEquals(emptyList(), delegate.suggestionsSnapshots.last(), name)
            assertEquals("", stateMachine.getCurrentWordBuffer(), name)
        }
    }

    @Test
    fun aPanelThatClosesInAPrivateFieldShowsNoSuggestions() = runTest {
        val delegate = RecordingDelegate()
        val stateMachine = KeyboardStateMachine(delegate, this)
        stateMachine.toggleNumpad()

        stateMachine.setPrivateField(true)
        stateMachine.toggleNumpad()

        assertEquals(emptyList(), stateMachine.currentSuggestions)
        assertEquals(emptyList(), delegate.suggestionsSnapshots.last())
    }

    @Test
    fun suggestionsComeBackAfterAPrivateField() = runTest {
        val delegate = RecordingDelegate()
        val stateMachine = KeyboardStateMachine(delegate, this)

        stateMachine.setPrivateField(true)
        assertEquals(emptyList(), delegate.suggestionsSnapshots.last())
        stateMachine.setPrivateField(false)
        assertEquals(listOf("I", "The", "Hello"), stateMachine.currentSuggestions)
        assertEquals(listOf("I", "The", "Hello"), delegate.suggestionsSnapshots.last())

        // A setting that changes in the private field counts in the next one
        stateMachine.setPrivateField(true)
        stateMachine.setBlockedWords(setOf("quest"))
        stateMachine.setPredictionDomain(PredictionDomain.GAMING)
        assertEquals(emptyList(), delegate.suggestionsSnapshots.last())
        stateMachine.setPrivateField(false)
        assertEquals(listOf("Party", "Match", "I"), delegate.suggestionsSnapshots.last())
    }

    @Test
    fun theSamePrivateFieldValueChangesNothing() = runTest {
        val delegate = RecordingDelegate()
        val stateMachine = KeyboardStateMachine(delegate, this)
        typeA(stateMachine)
        val updates = delegate.suggestionsSnapshots.size

        stateMachine.setPrivateField(false)
        assertEquals("a", stateMachine.getCurrentWordBuffer())
        assertEquals(updates, delegate.suggestionsSnapshots.size)

        stateMachine.setPrivateField(true)
        assertTrue(stateMachine.isPrivateField)
        assertEquals(updates + 1, delegate.suggestionsSnapshots.size)
        stateMachine.setPrivateField(true)
        assertEquals(updates + 1, delegate.suggestionsSnapshots.size)
    }

    @Test
    fun aPrivateFieldEndsTheMarkOfADeletedWord() = runTest {
        val delegate = RecordingDelegate()
        val stateMachine = stateMachineHoldingDeletedA(delegate)

        stateMachine.setPrivateField(true)
        stateMachine.setPrivateField(false)
        typeA(stateMachine)
        swipeSpace(stateMachine)

        assertEquals("[words]\na\t1\t0\n[bigrams]\n", delegate.storedProfile(KeyboardLanguage.ENGLISH))
    }

    @Test
    fun aPrivateFieldKeepsAutoCapitalization() = runTest {
        // A private browser tab holds normal text. The platform turns the setting off in a password.
        val stateMachine = KeyboardStateMachine(RecordingDelegate(), this)

        stateMachine.setPrivateField(true)
        stateMachine.refreshAutoCapitalization()

        assertEquals(KeyboardMode.SHIFTED, stateMachine.currentMode)
    }

    @Test
    fun anAutomaticShiftDoesNotComeBackFromSymbolsInAPassword() = runTest {
        val stateMachine = KeyboardStateMachine(RecordingDelegate(), this)
        stateMachine.setDialSectionMode(DialSectionMode.SIX_SECTION)
        stateMachine.refreshAutoCapitalization()
        assertEquals(KeyboardMode.SHIFTED, stateMachine.currentMode)
        swipeSymbols(stateMachine)

        // The user goes to a password, where the platform turns Auto-Capitalize off
        stateMachine.setAutoCapitalizationEnabled(false)
        assertEquals(KeyboardMode.SYMBOLS, stateMachine.currentMode)
        swipeSymbols(stateMachine)
        assertEquals(KeyboardMode.NORMAL, stateMachine.currentMode)

        // The user's own Shift does come back
        rightSwipe(stateMachine, x = 100f, y = -173.20508f)
        assertEquals(KeyboardMode.SHIFTED, stateMachine.currentMode)
        swipeSymbols(stateMachine)
        swipeSymbols(stateMachine)
        assertEquals(KeyboardMode.SHIFTED, stateMachine.currentMode)
    }

    @Test
    fun anAutomaticShiftThatIsStillRightComesBackFromSymbols() = runTest {
        for ((textAfterwards, expected) in listOf("Hi. " to KeyboardMode.SHIFTED, "Hi. 5" to KeyboardMode.NORMAL)) {
            val delegate = RecordingDelegate(textBeforeCursor = "Hi. ")
            val stateMachine = KeyboardStateMachine(delegate, this)
            stateMachine.setDialSectionMode(DialSectionMode.SIX_SECTION)
            stateMachine.refreshAutoCapitalization()

            swipeSymbols(stateMachine)
            delegate.textBeforeCursor = textAfterwards
            swipeSymbols(stateMachine)
            assertEquals(expected, stateMachine.currentMode, textAfterwards)

            // It is still an automatic Shift
            stateMachine.setAutoCapitalizationEnabled(false)
            assertEquals(KeyboardMode.NORMAL, stateMachine.currentMode, textAfterwards)
        }
    }

    @Test
    fun aSuggestionInAnotherFieldDeletesNoOtherText() = runTest {
        val delegate = RecordingDelegate()
        val stateMachine = KeyboardStateMachine(delegate, this)
        stateMachine.setAutoCapitalizationEnabled(false)
        typeA(stateMachine)
        typeA(stateMachine)

        delegate.textBeforeCursor = "please keep"
        stateMachine.refreshCurrentWord()
        val suggestions = stateMachine.currentSuggestions
        delegate.tapSuggestion(stateMachine, "keeping")

        // The tap replaces the word at the new place, and the suggestions were for that word
        assertEquals("please keeping ", delegate.textBeforeCursor)
        assertTrue(suggestions.isNotEmpty() && suggestions.all { it.startsWith("keep") }, "$suggestions")
    }

    @Test
    fun aSuggestionDeletesNothingWhenTheTextDoesNotEndWithTheWord() = runTest {
        // The platform did not report the change, so the buffer still has "hello"
        val texts = mapOf(
            "please keep" to "please keep erick",
            "Hello" to "Hello erick",
            "hello " to "hello erick",
            "hello\uD83D\uDE00" to "hello\uD83D\uDE00 erick",
            "hell" to "hell erick",
            "" to "erick",
        )
        for ((text, expected) in texts) {
            val delegate = RecordingDelegate()
            val stateMachine = KeyboardStateMachine(delegate, this)
            stateMachine.setAutoCapitalizationEnabled(false)
            typeA(stateMachine)
            swipeSpace(stateMachine)
            typeHello(stateMachine)

            delegate.textBeforeCursor = text
            delegate.tapSuggestion(stateMachine, "erick")

            assertEquals(expected, delegate.textBeforeCursor)
            // No pair of the word from the other place with the new one
            assertEquals("[words]\na\t1\t0\nerick\t2\t1\n[bigrams]\n", delegate.storedProfile(KeyboardLanguage.ENGLISH), text)
        }
    }

    @Test
    fun aRefreshBehindAPanelKeepsAnAutomaticShiftAutomatic() = runTest {
        val toggles = listOf(KeyboardStateMachine::toggleNumpad, KeyboardStateMachine::toggleEmojiPanel)
        for (toggle in toggles) {
            val stateMachine = KeyboardStateMachine(RecordingDelegate(), this)
            stateMachine.refreshAutoCapitalization()
            toggle(stateMachine)
            stateMachine.refreshAutoCapitalization()
            toggle(stateMachine)
            assertEquals(KeyboardMode.SHIFTED, stateMachine.currentMode, toggle.name)

            // The user goes to a password while the panel is open
            toggle(stateMachine)
            stateMachine.refreshAutoCapitalization()
            stateMachine.setAutoCapitalizationEnabled(false)
            toggle(stateMachine)
            assertEquals(KeyboardMode.NORMAL, stateMachine.currentMode, toggle.name)

            // And on to an empty normal field
            toggle(stateMachine)
            stateMachine.setAutoCapitalizationEnabled(true)
            toggle(stateMachine)
            assertEquals(KeyboardMode.SHIFTED, stateMachine.currentMode, toggle.name)
        }
    }

    private fun swipeSymbols(stateMachine: KeyboardStateMachine) {
        rightSwipe(stateMachine, x = -100f, y = -173.20508f)
    }

    @Test
    fun aHalfWordThatTheUserLeftIsNotLearnedAndNotJoined() = runTest {
        for (newText in listOf("", "please ", "hello\uD83D\uDE00")) {
            val delegate = RecordingDelegate()
            val stateMachine = KeyboardStateMachine(delegate, this)
            stateMachine.setAutoCapitalizationEnabled(false)
            typeA(stateMachine)
            swipeSpace(stateMachine)
            typeHello(stateMachine)

            delegate.textBeforeCursor = newText
            stateMachine.refreshCurrentWord()
            assertEquals("", stateMachine.getCurrentWordBuffer(), newText)
            assertTrue(stateMachine.isNextWordMode, newText)
            typeA(stateMachine)
            swipeSpace(stateMachine)

            // "a" twice, but not as a pair
            assertEquals("[words]\na\t2\t0\n[bigrams]\n", delegate.storedProfile(KeyboardLanguage.ENGLISH), newText)
        }
    }

    @Test
    fun movingTheCursorWithTheDialsStartsAtAnotherWord() = runTest {
        val delegate = RecordingDelegate()
        val stateMachine = KeyboardStateMachine(delegate, this)
        stateMachine.setAutoCapitalizationEnabled(false)
        typeA(stateMachine)
        swipeSpace(stateMachine)
        typeHello(stateMachine)

        rightSwipe(stateMachine, x = 0f, y = -100f)
        assertEquals(InputAction.MOVE_HOME, delegate.inputActions.last())
        assertEquals("", stateMachine.getCurrentWordBuffer())
        typeA(stateMachine)
        swipeSpace(stateMachine)

        assertEquals("[words]\na\t2\t0\n[bigrams]\n", delegate.storedProfile(KeyboardLanguage.ENGLISH))
    }

    @Test
    fun movingTheCursorAfterASpaceForgetsTheWordBefore() = runTest {
        val delegate = RecordingDelegate()
        val stateMachine = KeyboardStateMachine(delegate, this)
        stateMachine.setAutoCapitalizationEnabled(false)
        typeHello(stateMachine)
        swipeSpace(stateMachine)

        rightSwipe(stateMachine, x = 0f, y = -100f)
        assertEquals(InputAction.MOVE_HOME, delegate.inputActions.last())
        typeA(stateMachine)
        swipeSpace(stateMachine)

        assertEquals("[words]\na\t1\t0\nhello\t1\t0\n[bigrams]\n", delegate.storedProfile(KeyboardLanguage.ENGLISH))
    }

    @Test
    fun withoutAnAnswerAHoldOrACursorKeyEndsTheWord() = runTest {
        for (leaveTheWord in listOf<(KeyboardStateMachine) -> Unit>(
            { rightSwipe(it, x = 0f, y = -100f) },
            {
                it.handleTouch(-100f, 0f, isLeft = false, actionDownOrMove = true, actionUp = false)
                advanceTimeBy(700)
                runCurrent()
                it.handleTouch(0f, 0f, isLeft = false, actionDownOrMove = false, actionUp = true)
            },
        )) {
            val delegate = RecordingDelegate()
            val stateMachine = KeyboardStateMachine(delegate, this)
            stateMachine.setAutoCapitalizationEnabled(false)
            typeHello(stateMachine)
            delegate.answersWordReads = false

            leaveTheWord(stateMachine)
            typeA(stateMachine)

            assertEquals("a", stateMachine.getCurrentWordBuffer())
        }
    }

    @Test
    fun aChangedTextEndsTheMarkOfADeletedWord() = runTest {
        val delegate = RecordingDelegate()
        val stateMachine = stateMachineHoldingDeletedA(delegate)

        delegate.textBeforeCursor = ""
        stateMachine.refreshCurrentWord()
        typeA(stateMachine)
        swipeSpace(stateMachine)

        assertEquals("[words]\na\t1\t0\n[bigrams]\n", delegate.storedProfile(KeyboardLanguage.ENGLISH))
    }

    @Test
    fun refreshingTheSameWordChangesNothing() = runTest {
        val delegate = RecordingDelegate()
        val stateMachine = KeyboardStateMachine(delegate, this)
        stateMachine.setAutoCapitalizationEnabled(false)
        val refresh = {
            val updates = delegate.suggestionsSnapshots.size
            stateMachine.refreshCurrentWord()
            assertEquals(updates, delegate.suggestionsSnapshots.size, delegate.textBeforeCursor)
        }

        typeHello(stateMachine, afterEachLetter = refresh)
        swipeSpace(stateMachine)
        refresh()
        // Digits from the dials do not get the mark of the number pad
        typeMp3(stateMachine, afterEachLetter = refresh)
        swipeSpace(stateMachine)
        refresh()

        assertEquals(
            "[words]\nhello\t1\t0\nmp3\t1\t1\n[bigrams]\nhello\tmp3\t1\n",
            delegate.storedProfile(KeyboardLanguage.ENGLISH)
        )
    }

    @Test
    fun refreshingKeepsTheMarkOfNumpadDigits() = runTest {
        val delegate = RecordingDelegate()
        val stateMachine = KeyboardStateMachine(delegate, this)
        stateMachine.toggleNumpad()
        for (digit in listOf("4", "0", "7", "1")) {
            pressNumpadKeys(stateMachine, digit)
            stateMachine.refreshCurrentWord()
        }
        stateMachine.toggleNumpad()

        // The user looks at another word, comes back, and types on
        for (text in listOf("", "4071")) {
            delegate.textBeforeCursor = text
            stateMachine.refreshCurrentWord()
            assertEquals(text, stateMachine.getCurrentWordBuffer())
        }
        typeA(stateMachine)
        swipeSpace(stateMachine)

        assertEquals(emptyList(), learnedWords(delegate))
    }

    @Test
    fun refreshingKeepsTheNextWordsAfterASuggestionWithoutASpace() = runTest {
        val delegate = RecordingDelegate()
        val stateMachine = KeyboardStateMachine(delegate, this)
        delegate.tapSuggestion(stateMachine, "hello")
        val nextWords = stateMachine.currentSuggestions

        // The platform reports the text of the suggestion itself
        assertEquals("hello", delegate.textBeforeCursor)
        stateMachine.refreshCurrentWord()
        assertEquals(nextWords, stateMachine.currentSuggestions)
        delegate.tapSuggestion(stateMachine, "erick")
        stateMachine.refreshCurrentWord()
        assertEquals("hello erick", delegate.textBeforeCursor)
        assertTrue("hello\terick\t2" in delegate.storedProfile(KeyboardLanguage.ENGLISH))

        // The same word at another place is a word to complete
        swipeSpace(stateMachine)
        delegate.textBeforeCursor = "hello erick"
        stateMachine.refreshCurrentWord()
        assertEquals("erick", stateMachine.getCurrentWordBuffer())
    }

    @Test
    fun aPrivateFieldDoesNotReadTheCurrentWord() = runTest {
        val delegate = RecordingDelegate(textBeforeCursor = "hel")
        val stateMachine = KeyboardStateMachine(delegate, this)

        stateMachine.setPrivateField(true)
        stateMachine.refreshCurrentWord()
        stateMachine.startNewField()
        assertEquals(0, delegate.wordReads)
        assertEquals("", stateMachine.getCurrentWordBuffer())
        assertEquals(emptyList(), stateMachine.currentSuggestions)

        stateMachine.setPrivateField(false)
        stateMachine.refreshCurrentWord()
        assertEquals("hel", stateMachine.getCurrentWordBuffer())
    }

    @Test
    fun theCurrentWordFollowsTheEmojiPanelAndItsSuggestionsWait() = runTest {
        val delegate = RecordingDelegate()
        val stateMachine = KeyboardStateMachine(delegate, this)
        stateMachine.setAutoCapitalizationEnabled(false)
        typeHello(stateMachine)
        stateMachine.toggleEmojiPanel()

        // The panel writes to the text field without the state machine
        for ((text, word) in listOf("hello\uD83D\uDE00" to "", "hello" to "hello", "hell" to "hell")) {
            delegate.textBeforeCursor = text
            stateMachine.refreshCurrentWord()
            assertEquals(word, stateMachine.getCurrentWordBuffer())
            assertEquals(emptyList(), stateMachine.currentSuggestions)
            assertEquals(emptyList(), delegate.suggestionsSnapshots.last())
        }

        stateMachine.toggleEmojiPanel()
        assertTrue("hello" in stateMachine.currentSuggestions)
        delegate.tapSuggestion(stateMachine, "hello")
        assertEquals("hello ", delegate.textBeforeCursor)
    }

    @Test
    fun anEmojiThatStartsWithADigitIsNotAWord() = runTest {
        // iOS counts the whole keycap emoji as a number
        val keycap = "1\uFE0F\u20E3"
        val delegate = RecordingDelegate(textBeforeCursor = "a$keycap", platformWordPrefix = "a$keycap")
        val stateMachine = KeyboardStateMachine(delegate, this)

        stateMachine.refreshCurrentWord()

        assertEquals("", stateMachine.getCurrentWordBuffer())
    }

    @Test
    fun deletingAWordWithOneSwipeUpdatesTheCurrentWord() = runTest {
        for ((text, expected) in listOf("" to "", "please " to "please ")) {
            val delegate = RecordingDelegate(textBeforeCursor = text)
            val stateMachine = KeyboardStateMachine(delegate, this)
            stateMachine.setAutoCapitalizationEnabled(false)
            stateMachine.setLayoutType(LayoutType.CUSTOM)
            stateMachine.activeCustomLayout = CustomLayout(
                id = "delete-word",
                name = "Delete word",
                normalChordMap = mapOf(Direction.N to listOf("a")),
                shiftedChordMap = emptyMap(),
                singleSwipeNormalMap = mapOf(
                    Direction.N to SingleSwipeBinding.Action(InputAction.DELETE_WORD),
                    Direction.S to SingleSwipeBinding.Action(InputAction.SPACE)
                ),
                singleSwipeShiftedMap = emptyMap()
            )
            typeA(stateMachine)
            typeA(stateMachine)
            assertEquals("aa", stateMachine.getCurrentWordBuffer())

            rightSwipe(stateMachine, x = 0f, y = -100f)
            assertEquals(expected, delegate.textBeforeCursor)
            assertEquals("", stateMachine.getCurrentWordBuffer())
            assertTrue(stateMachine.isNextWordMode)

            // The deleted word is not learned, also not as a part of the next one or as a pair
            typeA(stateMachine)
            rightSwipe(stateMachine, x = 0f, y = 100f)
            rightSwipe(stateMachine, x = 0f, y = -100f)
            typeA(stateMachine)
            rightSwipe(stateMachine, x = 0f, y = 100f)
            assertEquals("[words]\na\t2\t0\n[bigrams]\n", delegate.storedProfile(KeyboardLanguage.ENGLISH))
        }
    }

    @Test
    fun aHeldBackspaceKeepsTheWordBefore() = runTest {
        val delegate = RecordingDelegate()
        val stateMachine = KeyboardStateMachine(delegate, this)
        stateMachine.setAutoCapitalizationEnabled(false)
        typeHello(stateMachine)
        swipeSpace(stateMachine)
        typeA(stateMachine)
        typeA(stateMachine)

        // Two deletions, and Android reports each one
        stateMachine.handleTouch(-100f, 0f, isLeft = false, actionDownOrMove = true, actionUp = false)
        for ((millis, word) in listOf(300L to "a", 100L to "")) {
            advanceTimeBy(millis)
            runCurrent()
            stateMachine.refreshCurrentWord()
            assertEquals(word, stateMachine.getCurrentWordBuffer())
        }
        stateMachine.handleTouch(0f, 0f, isLeft = false, actionDownOrMove = false, actionUp = true)
        stateMachine.refreshCurrentWord()
        typeA(stateMachine)
        swipeSpace(stateMachine)

        assertEquals("hello a ", delegate.textBeforeCursor)
        assertEquals(
            "[words]\na\t1\t0\nhello\t1\t0\n[bigrams]\nhello\ta\t1\n",
            delegate.storedProfile(KeyboardLanguage.ENGLISH)
        )
    }

    @Test
    fun refreshingKeepsDoubleSpaceAndAutoCapitalization() = runTest {
        val delegate = RecordingDelegate()
        val stateMachine = KeyboardStateMachine(delegate, this, TestTimeSource())
        stateMachine.refreshAutoCapitalization()

        typeHello(stateMachine, afterEachLetter = stateMachine::refreshCurrentWord)
        repeat(2) {
            swipeSpace(stateMachine)
            stateMachine.refreshCurrentWord()
        }

        assertEquals("Hello. ", delegate.textBeforeCursor)
        assertEquals(KeyboardMode.SHIFTED, stateMachine.currentMode)
    }

    @Test
    fun aWordThatTheUserDidNotTypeIsNotLearned() = runTest {
        // A tap behind a word or into it, a pasted text, and a text face of the emoji panel
        for (text in listOf("hello", "wond", "please hunter", ":D")) {
            for (finishWord in listOf<(KeyboardStateMachine) -> Unit>(
                { swipeSpace(it) },
                { rightSwipe(it, x = 0f, y = 100f) },
                { it.toggleNumpad(); pressNumpadKeys(it, "."); it.toggleNumpad() },
            )) {
                val delegate = RecordingDelegate()
                val stateMachine = KeyboardStateMachine(delegate, this)
                stateMachine.setAutoCapitalizationEnabled(false)
                typeHello(stateMachine)
                swipeSpace(stateMachine)

                delegate.textBeforeCursor = text
                stateMachine.refreshCurrentWord()
                assertTrue(stateMachine.getCurrentWordBuffer().isNotEmpty(), text)
                finishWord(stateMachine)
                assertEquals("[words]\nhello\t1\t0\n[bigrams]\n", delegate.storedProfile(KeyboardLanguage.ENGLISH), text)

                // It is also not the first word of a pair
                typeA(stateMachine)
                swipeSpace(stateMachine)
                assertEquals("[words]\na\t1\t0\nhello\t1\t0\n[bigrams]\n", delegate.storedProfile(KeyboardLanguage.ENGLISH), text)
            }
        }
    }

    @Test
    fun aWordFromTheTextIsLearnedWhenTheUserTypesOn() = runTest {
        val delegate = RecordingDelegate(textBeforeCursor = "hel")
        val stateMachine = KeyboardStateMachine(delegate, this)
        stateMachine.setAutoCapitalizationEnabled(false)
        stateMachine.refreshCurrentWord()

        typeLo(stateMachine, afterEachLetter = stateMachine::refreshCurrentWord)
        swipeSpace(stateMachine)

        assertEquals("[words]\nhello\t1\t0\n[bigrams]\n", delegate.storedProfile(KeyboardLanguage.ENGLISH))
    }

    @Test
    fun aBackspaceDoesNotMakeAWordFromTheTextLearnable() = runTest {
        for (text in listOf("hellos", "hello ")) {
            val delegate = RecordingDelegate(textBeforeCursor = text)
            val stateMachine = KeyboardStateMachine(delegate, this)
            stateMachine.setAutoCapitalizationEnabled(false)
            stateMachine.refreshCurrentWord()

            rightSwipe(stateMachine, x = -100f, y = 0f)
            stateMachine.refreshCurrentWord()
            assertEquals("hello", stateMachine.getCurrentWordBuffer())
            swipeSpace(stateMachine)

            assertEquals(emptyList(), learnedWords(delegate), text)
        }
    }

    @Test
    fun goingBackOverATypedLetterDoesNotMakeTheWordBeforeLearnable() = runTest {
        val delegate = RecordingDelegate(textBeforeCursor = "hello ")
        val stateMachine = KeyboardStateMachine(delegate, this)
        stateMachine.setAutoCapitalizationEnabled(false)
        typeA(stateMachine)

        repeat(2) { rightSwipe(stateMachine, x = -100f, y = 0f) }
        assertEquals("hello", stateMachine.getCurrentWordBuffer())
        swipeSpace(stateMachine)

        assertEquals(emptyList(), learnedWords(delegate))
    }

    @Test
    fun aTypedWordIsStillLearnedAfterAHeldBackspace() = runTest {
        for (platformReports in listOf(false, true)) {
            val delegate = RecordingDelegate()
            val stateMachine = KeyboardStateMachine(delegate, this)
            stateMachine.setAutoCapitalizationEnabled(false)
            typeHello(stateMachine)
            typeA(stateMachine)

            stateMachine.handleTouch(-100f, 0f, isLeft = false, actionDownOrMove = true, actionUp = false)
            advanceTimeBy(300)
            runCurrent()
            if (platformReports) stateMachine.refreshCurrentWord()
            stateMachine.handleTouch(0f, 0f, isLeft = false, actionDownOrMove = false, actionUp = true)
            assertEquals("hello", stateMachine.getCurrentWordBuffer())
            swipeSpace(stateMachine)

            assertEquals(listOf("hello"), learnedWords(delegate), "platform reports: $platformReports")
        }
    }

    @Test
    fun aTypedWordThatTheCursorLeavesHalfIsNotLearned() = runTest {
        for (isNewField in listOf(false, true)) {
            val delegate = RecordingDelegate()
            val stateMachine = KeyboardStateMachine(delegate, this)
            stateMachine.setAutoCapitalizationEnabled(false)
            typeHello(stateMachine)

            delegate.textBeforeCursor = "hel"
            if (isNewField) stateMachine.startNewField() else stateMachine.refreshCurrentWord()
            assertEquals("hel", stateMachine.getCurrentWordBuffer())
            swipeSpace(stateMachine)

            assertEquals(emptyList(), learnedWords(delegate), "new field: $isNewField")
        }
    }

    @Test
    fun anotherWordIsNotTypedBecauseTheLastOneWas() = runTest {
        for (text in listOf("help", "hellos", "please keep")) {
            val delegate = RecordingDelegate()
            val stateMachine = KeyboardStateMachine(delegate, this)
            stateMachine.setAutoCapitalizationEnabled(false)
            typeHello(stateMachine)

            delegate.textBeforeCursor = text
            stateMachine.refreshCurrentWord()
            swipeSpace(stateMachine)

            assertEquals(emptyList(), learnedWords(delegate), text)
        }
    }

    @Test
    fun aWordThatIsNotLearnedStillGivesTheNextWords() = runTest {
        val profile = "[words]\nerick\t1\t1\nhello\t1\t0\n[bigrams]\nhello\terick\t1\n"
        for (finishWord in listOf<(KeyboardStateMachine) -> Unit>(
            { swipeSpace(it) },
            { it.toggleNumpad(); pressNumpadKeys(it, ","); it.toggleNumpad() },
        )) {
            val delegate = RecordingDelegate(textBeforeCursor = "hello ")
            delegate.storeProfiles(KeyboardLanguage.ENGLISH to profile)
            val stateMachine = KeyboardStateMachine(delegate, this)
            stateMachine.setAutoCapitalizationEnabled(false)

            rightSwipe(stateMachine, x = -100f, y = 0f)
            assertEquals("hello", stateMachine.getCurrentWordBuffer())
            finishWord(stateMachine)
            assertEquals("erick", stateMachine.currentSuggestions.first())

            // It makes no pair, but the word after it does
            typeA(stateMachine)
            swipeSpace(stateMachine)
            typeA(stateMachine)
            swipeSpace(stateMachine)
            val learned = delegate.storedProfile(KeyboardLanguage.ENGLISH)
            assertTrue("hello\ta\t" !in learned, learned)
            assertTrue("a\ta\t1" in learned, learned)
        }
    }

    @Test
    fun aWordWithDigitsFromTheTextGivesNoNextWords() = runTest {
        val delegate = RecordingDelegate(textBeforeCursor = "mp3")
        delegate.storeProfiles(KeyboardLanguage.ENGLISH to "[words]\nerick\t1\t1\nmp3\t1\t1\n[bigrams]\nmp3\terick\t1\n")
        val stateMachine = KeyboardStateMachine(delegate, this)
        stateMachine.refreshCurrentWord()

        swipeSpace(stateMachine)

        assertTrue("erick" !in stateMachine.currentSuggestions)
    }

    @Test
    fun aCursorKeyThatDoesNotLeaveTheWordKeepsIt() = runTest {
        val delegate = RecordingDelegate()
        val stateMachine = KeyboardStateMachine(delegate, this)
        stateMachine.setAutoCapitalizationEnabled(false)
        typeA(stateMachine)
        swipeSpace(stateMachine)
        typeHello(stateMachine)

        // Shift and Move End, at the end of the text
        rightSwipe(stateMachine, x = -100f, y = 100f)
        rightSwipe(stateMachine, x = 0f, y = -100f)
        assertEquals(InputAction.MOVE_END, delegate.inputActions.last())
        rightSwipe(stateMachine, x = -100f, y = 100f)
        swipeSpace(stateMachine)

        assertEquals(
            "[words]\na\t1\t0\nhello\t1\t0\n[bigrams]\na\thello\t1\n",
            delegate.storedProfile(KeyboardLanguage.ENGLISH)
        )
    }

    @Test
    fun anAcceptedWordIsForgottenWhenTheTextChanges() = runTest {
        val delegate = RecordingDelegate()
        val stateMachine = KeyboardStateMachine(delegate, this)
        delegate.tapSuggestion(stateMachine, "the")
        stateMachine.refreshCurrentWord()
        assertEquals("", stateMachine.getCurrentWordBuffer())

        // The app sends the text, and the user goes to another "the"
        for (text in listOf("", "send the")) {
            delegate.textBeforeCursor = text
            stateMachine.refreshCurrentWord()
        }

        assertEquals("the", stateMachine.getCurrentWordBuffer())
        assertEquals(false, stateMachine.isNextWordMode)
    }

    @Test
    fun aLetterBehindAnAcceptedSuggestionContinuesItsWord() = runTest {
        val delegate = RecordingDelegate()
        val stateMachine = KeyboardStateMachine(delegate, this)
        stateMachine.setAutoCapitalizationEnabled(false)
        delegate.tapSuggestion(stateMachine, "Hello")

        typeA(stateMachine)
        assertEquals("Helloa", delegate.textBeforeCursor)
        assertEquals("Helloa", stateMachine.getCurrentWordBuffer())
        swipeSpace(stateMachine)
        // One word, and not a pair of the suggestion and the longer word
        assertEquals("[words]\nhello\t2\t0\nhelloa\t1\t1\n[bigrams]\n", delegate.storedProfile(KeyboardLanguage.ENGLISH))

        // The number pad continues the word too, and its digits keep their mark
        delegate.tapSuggestion(stateMachine, "hello")
        stateMachine.toggleNumpad()
        pressNumpadKeys(stateMachine, "4")
        assertEquals("hello4", stateMachine.getCurrentWordBuffer())
        stateMachine.commitNumpadKey(numpadSpace)
        assertTrue("hello4" !in learnedWords(delegate))
    }

    @Test
    fun nothingGoesFromOneFieldToTheNext() = runTest {
        // No pair, also when the word before the cursor is empty in both fields
        val delegate = RecordingDelegate()
        val stateMachine = KeyboardStateMachine(delegate, this)
        stateMachine.setAutoCapitalizationEnabled(false)
        typeA(stateMachine)
        swipeSpace(stateMachine)
        delegate.textBeforeCursor = ""
        stateMachine.startNewField()
        typeHello(stateMachine)
        swipeSpace(stateMachine)
        assertEquals("[words]\na\t1\t0\nhello\t1\t0\n[bigrams]\n", delegate.storedProfile(KeyboardLanguage.ENGLISH))

        // An accepted word, and the same word in the next field
        delegate.tapSuggestion(stateMachine, "hello")
        delegate.textBeforeCursor = "hello"
        stateMachine.startNewField()
        assertEquals("hello", stateMachine.getCurrentWordBuffer())

        // A half word stays behind, also when the next app gives no answer
        delegate.answersWordReads = false
        stateMachine.startNewField()
        assertEquals("", stateMachine.getCurrentWordBuffer())
        assertTrue(stateMachine.isNextWordMode)
    }

    @Test
    fun theWordStaysWhenTheAppGivesNoAnswerToOtherReads() = runTest {
        val delegate = RecordingDelegate()
        val stateMachine = KeyboardStateMachine(delegate, this)
        stateMachine.setAutoCapitalizationEnabled(false)
        typeHello(stateMachine)
        delegate.answersWordReads = false

        // The suggestions are still those of the new language
        stateMachine.setKeyboardLanguage(KeyboardLanguage.SPANISH)
        assertEquals("hello", stateMachine.getCurrentWordBuffer())
        assertTrue("hello" !in stateMachine.currentSuggestions)
        swipeSpace(stateMachine)
        assertEquals("[words]\nhello\t1\t1\n[bigrams]\n", delegate.storedProfile(KeyboardLanguage.SPANISH))

        // A shortened suggestion is no longer the accepted word
        delegate.tapSuggestion(stateMachine, "hola")
        rightSwipe(stateMachine, x = -100f, y = 0f)
        typeA(stateMachine)
        assertEquals("a", stateMachine.getCurrentWordBuffer())
    }

    @Test
    fun aNewFieldEndsTheMarkOfADeletedWord() = runTest {
        val delegate = RecordingDelegate()
        val stateMachine = stateMachineHoldingDeletedA(delegate)
        delegate.textBeforeCursor = "a"

        stateMachine.startNewField()
        rightSwipe(stateMachine, x = -100f, y = 0f)
        typeA(stateMachine)
        swipeSpace(stateMachine)

        assertEquals("[words]\na\t1\t0\n[bigrams]\n", delegate.storedProfile(KeyboardLanguage.ENGLISH))
    }

    @Test
    fun noAnswerOfTheAppChangesNothing() = runTest {
        val delegate = RecordingDelegate()
        val stateMachine = KeyboardStateMachine(delegate, this)
        stateMachine.setAutoCapitalizationEnabled(false)
        typeA(stateMachine)
        swipeSpace(stateMachine)
        delegate.answersWordReads = false
        val refresh = {
            val updates = delegate.suggestionsSnapshots.size
            stateMachine.refreshCurrentWord()
            assertEquals(updates, delegate.suggestionsSnapshots.size)
        }

        typeHello(stateMachine, afterEachLetter = refresh)
        assertEquals("hello", stateMachine.getCurrentWordBuffer())
        swipeSpace(stateMachine)

        assertEquals(
            "[words]\na\t1\t0\nhello\t1\t0\n[bigrams]\na\thello\t1\n",
            delegate.storedProfile(KeyboardLanguage.ENGLISH)
        )
    }

    /** The keyboard learned "a", holds a typed "a", and opens again after the user deleted the word. */
    private fun TestScope.stateMachineHoldingDeletedA(delegate: RecordingDelegate): KeyboardStateMachine {
        val stateMachine = KeyboardStateMachine(delegate, this)
        stateMachine.setAutoCapitalizationEnabled(false)
        typeA(stateMachine)
        swipeSpace(stateMachine)
        typeA(stateMachine)
        delegate.deleteWord("a")
        stateMachine.refreshPredictionProfile()
        return stateMachine
    }

    private fun typeA(stateMachine: KeyboardStateMachine) {
        pressLeft(stateMachine, x = 0f, y = -100f)
        rightSwipe(stateMachine, x = 0f, y = -100f)
        releaseLeft(stateMachine)
    }

    /** Accepts a suggestion and edits the text as the platforms do. */
    private fun RecordingDelegate.tapSuggestion(stateMachine: KeyboardStateMachine, suggestion: String) {
        val result = stateMachine.acceptSuggestion(suggestion, textBeforeCursor)
        textBeforeCursor = textBeforeCursor.dropLast(result.charsToDelete) +
            result.leadingText + result.suggestion + result.trailingText
    }

    private fun RecordingDelegate.deleteWord(word: String) {
        serializedPredictionProfile = LearnedWords.deleteWord(serializedPredictionProfile, KeyboardLanguage.ENGLISH, word)
    }

    private fun RecordingDelegate.storeProfiles(vararg profiles: Pair<KeyboardLanguage, String>) {
        serializedPredictionProfile = PredictionProfileBundle.serialize(mapOf(*profiles))
    }

    private fun RecordingDelegate.storedProfile(language: KeyboardLanguage): String =
        PredictionProfileBundle.deserialize(serializedPredictionProfile).getValue(language).substringAfter("version\t2\n")

    private fun pressLeft(stateMachine: KeyboardStateMachine, x: Float, y: Float) {
        stateMachine.handleTouch(x, y, isLeft = true, actionDownOrMove = true, actionUp = false)
    }

    private fun releaseLeft(stateMachine: KeyboardStateMachine) {
        stateMachine.handleTouch(0f, 0f, isLeft = true, actionDownOrMove = false, actionUp = true)
    }

    private fun rightSwipe(stateMachine: KeyboardStateMachine, x: Float, y: Float) {
        stateMachine.handleTouch(x, y, isLeft = false, actionDownOrMove = true, actionUp = false)
        stateMachine.handleTouch(0f, 0f, isLeft = false, actionDownOrMove = false, actionUp = true)
    }

    private class RecordingDelegate(
        var textBeforeCursor: String = "",
        private val canStoreProfile: Boolean = true,
        private val platformWordPrefix: String? = null
    ) : KeyboardActionDelegate {
        val committedTexts = mutableListOf<String>()
        val inputActions = mutableListOf<InputAction>()
        val modeChanges = mutableListOf<KeyboardMode>()
        val suggestionsSnapshots = mutableListOf<List<String>>()
        val hapticReports = mutableListOf<HapticType>()
        var serializedPredictionProfile: String = ""
        var wordReads = 0
        var answersWordReads = true

        override fun commitText(text: String) {
            committedTexts += text
            textBeforeCursor += text
        }

        override fun sendInputAction(action: InputAction) {
            inputActions += action
            when (action) {
                InputAction.SPACE -> textBeforeCursor += " "
                InputAction.ENTER -> textBeforeCursor += "\n"
                InputAction.BACKSPACE -> if (textBeforeCursor.isNotEmpty()) textBeforeCursor = textBeforeCursor.dropLast(1)
                InputAction.MOVE_HOME -> textBeforeCursor = textBeforeCursor.substringBeforeLast('\n', "")
                InputAction.DELETE_WORD ->
                    textBeforeCursor = textBeforeCursor.trimEnd().dropLastWhile { !it.isWhitespace() }
                else -> { /* no-op */ }
            }
        }

        override fun replaceTextBeforeCursor(charsToDelete: Int, text: String) {
            textBeforeCursor = textBeforeCursor.dropLast(charsToDelete) + text
        }

        override fun onModeChanged(mode: KeyboardMode) {
            modeChanges += mode
        }

        override fun onHapticFeedback(type: HapticType) {
            hapticReports += type
        }

        fun hapticReportsOf(action: () -> Unit): List<HapticType> {
            hapticReports.clear()
            action()
            return hapticReports.toList()
        }

        override fun onSuggestionsUpdated(suggestions: List<String>) {
            suggestionsSnapshots += suggestions
        }

        override fun getCurrentWordPrefix(): String? {
            wordReads++
            if (!answersWordReads) return null
            if (platformWordPrefix != null) return platformWordPrefix
            var i = textBeforeCursor.length
            while (i > 0 && (textBeforeCursor[i - 1].isLetterOrDigit() || textBeforeCursor[i - 1] == '\'')) {
                i--
            }
            return textBeforeCursor.substring(i)
        }

        override fun getTextBeforeCursor(maxCharacters: Int): String = textBeforeCursor.takeLast(maxCharacters)

        override fun loadPredictionProfile(): String = serializedPredictionProfile

        override fun savePredictionProfile(serializedProfile: String) {
            if (canStoreProfile) serializedPredictionProfile = serializedProfile
        }
    }
}
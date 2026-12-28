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

    @Test
    fun aTapKeepsTheCapitalThatTheUserTyped() = runTest {
        for ((typed, textAfterTap) in listOf("Hel" to "Hello ", "HEL" to "HELLO ", "Teh" to "The ")) {
            val delegate = RecordingDelegate(textBeforeCursor = typed)
            val stateMachine = KeyboardStateMachine(delegate, this)
            stateMachine.refreshCurrentWord()

            assertTrue(textAfterTap.trim() in stateMachine.currentSuggestions, "\"$typed\"")
            delegate.tapSuggestion(stateMachine, textAfterTap.trim())

            assertEquals(textAfterTap, delegate.textBeforeCursor)
            val learnedWord = textAfterTap.trim().lowercase()
            assertTrue("[words]\n$learnedWord\t2\t0\n" in delegate.storedProfile(KeyboardLanguage.ENGLISH))
        }
    }

    @Test
    fun aWordInCapitalsIsLearnedAsTheSameWord() = runTest {
        val delegate = RecordingDelegate(textBeforeCursor = "STRA")
        val stateMachine = KeyboardStateMachine(delegate, this)
        stateMachine.setKeyboardLanguage(KeyboardLanguage.GERMAN)
        stateMachine.refreshCurrentWord()

        delegate.tapSuggestion(stateMachine, stateMachine.currentSuggestions.first())

        assertEquals("STRAẞE ", delegate.textBeforeCursor)
        assertEquals("[words]\nstraße\t2\t0\n[bigrams]\n", delegate.storedProfile(KeyboardLanguage.GERMAN))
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
    fun aChangeOfTheDialModeEndsALock() = runTest {
        val delegate = RecordingDelegate()
        val stateMachine = KeyboardStateMachine(delegate, this)
        stateMachine.setInputMode(InputMode.ASSISTED)
        pressLeft(stateMachine, x = 0f, y = -100f)
        releaseLeft(stateMachine)

        stateMachine.setDialSectionMode(DialSectionMode.EIGHT_SECTION)
        assertEquals(Direction.N, stateMachine.letterDirection, "The same mode keeps the lock")

        stateMachine.setDialSectionMode(DialSectionMode.SIX_SECTION)
        assertEquals(Direction.NONE, stateMachine.letterDirection)
    }

    @Test
    fun aStickHeldThroughAChangeOfTheDialModeLocksNothing() = runTest {
        val delegate = RecordingDelegate()
        val stateMachine = KeyboardStateMachine(delegate, this)
        stateMachine.setInputMode(InputMode.ASSISTED)
        stateMachine.handleControllerInput(0f, -1f, 0f, 0f)

        stateMachine.setDialSectionMode(DialSectionMode.SIX_SECTION)
        // A held stick keeps reporting before it goes to the center
        stateMachine.handleControllerInput(0f, -1f, 0f, 0f)
        stateMachine.handleControllerInput(0f, 0f, 0f, 0f)

        assertEquals(Direction.NONE, stateMachine.letterDirection)
        rightSwipe(stateMachine, x = 100f, y = 0f)
        assertEquals(listOf(InputAction.SPACE), delegate.inputActions)
        assertTrue(delegate.committedTexts.isEmpty())

        // From the center, the stick works again
        stateMachine.handleControllerInput(0.5f, -0.866f, 0f, 0f)
        stateMachine.handleControllerInput(0f, 0f, 0f, 0f)
        assertEquals(Direction.NE, stateMachine.letterDirection)
    }

    @Test
    fun aFingerHeldThroughAChangeOfTheDialModeLocksNothing() = runTest {
        val delegate = RecordingDelegate()
        val stateMachine = KeyboardStateMachine(delegate, this)
        stateMachine.setInputMode(InputMode.ASSISTED)
        pressLeft(stateMachine, x = 0f, y = -100f)

        stateMachine.setDialSectionMode(DialSectionMode.SIX_SECTION)
        pressLeft(stateMachine, x = 50f, y = -86.6f)
        releaseLeft(stateMachine)

        assertEquals(Direction.NONE, stateMachine.letterDirection)
        rightSwipe(stateMachine, x = 100f, y = 0f)
        assertEquals(listOf(InputAction.SPACE), delegate.inputActions)
        assertTrue(delegate.committedTexts.isEmpty())

        // The next touch works again
        pressLeft(stateMachine, x = 50f, y = -86.6f)
        releaseLeft(stateMachine)
        assertEquals(Direction.NE, stateMachine.letterDirection)
    }

    @Test
    fun aBackspaceHeldThroughAChangeOfTheDialModeStops() = runTest {
        val delegate = RecordingDelegate(textBeforeCursor = "a".repeat(50))
        val stateMachine = KeyboardStateMachine(delegate, this)
        stateMachine.handleTouch(-100f, 0f, isLeft = false, actionDownOrMove = true, actionUp = false)
        advanceTimeBy(1000)
        runCurrent()
        assertTrue(delegate.textBeforeCursor.length < 50)

        stateMachine.setDialSectionMode(DialSectionMode.SIX_SECTION)
        val textAtChange = delegate.textBeforeCursor
        advanceTimeBy(1000)
        runCurrent()

        assertEquals(textAtChange, delegate.textBeforeCursor)
    }

    @Test
    fun aFingerThatEndsBehindAPanelDoesNotBlockTheNextSwipe() = runTest {
        val delegate = RecordingDelegate()
        val stateMachine = KeyboardStateMachine(delegate, this)
        stateMachine.setInputMode(InputMode.ASSISTED)
        pressLeft(stateMachine, x = 0f, y = -100f)
        stateMachine.setDialSectionMode(DialSectionMode.SIX_SECTION)

        // The platform sends no touches while the panel is open
        stateMachine.toggleEmojiPanel()
        stateMachine.toggleEmojiPanel()

        pressLeft(stateMachine, x = 50f, y = -86.6f)
        releaseLeft(stateMachine)
        assertEquals(Direction.NE, stateMachine.letterDirection)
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
    fun bothSticksThatComeBackTogetherTypeTheLetter() = runForEachModeAndHand { delegate, stateMachine, leftHanded, case ->
        moveSticks(stateMachine, leftHanded, letter = Direction.N, action = Direction.E)
        centerSticks(stateMachine)

        assertEquals(listOf("c"), delegate.committedTexts, case)
        assertEquals(emptyList(), delegate.inputActions, case)
        assertEquals(Direction.NONE, stateMachine.lockedLeftDir, case)
    }

    @Test
    fun anActionStickThatComesBackWhileTheLetterStickGoesOutStaysAnAction() = runForEachModeAndHand { delegate, stateMachine, leftHanded, case ->
        moveSticks(stateMachine, leftHanded, action = Direction.E)
        moveSticks(stateMachine, leftHanded, letter = Direction.N)
        assertEquals(listOf(InputAction.SPACE), delegate.inputActions, case)
        assertEquals(emptyList(), delegate.committedTexts, case)

        // The letter that the user starts here is not lost
        moveSticks(stateMachine, leftHanded, letter = Direction.N, action = Direction.E)
        centerSticks(stateMachine)
        assertEquals(listOf("c"), delegate.committedTexts, case)
    }

    @Test
    fun aLetterStickThatComesBackLetsAHeldBackspaceStartInTheSameReport() = runTest {
        for (leftHanded in listOf(false, true)) {
            val delegate = RecordingDelegate(textBeforeCursor = "a".repeat(50))
            val stateMachine = KeyboardStateMachine(delegate, this)
            stateMachine.setLeftHandedMode(leftHanded)

            moveSticks(stateMachine, leftHanded, letter = Direction.N)
            moveSticks(stateMachine, leftHanded, action = Direction.W)
            advanceTimeBy(1000)
            runCurrent()

            assertTrue(delegate.textBeforeCursor.length < 49, "left-handed: $leftHanded")
            centerSticks(stateMachine)
        }
    }

    @Test
    fun oneHandedKeepsNoLockWhenTheLetterIsTypedBeforeTheLetterDialComesBack() = runTest {
        val delegate = RecordingDelegate()
        val stateMachine = KeyboardStateMachine(delegate, this)
        stateMachine.setInputMode(InputMode.ASSISTED)

        moveSticks(stateMachine, leftHanded = false, letter = Direction.N, action = Direction.E)
        moveSticks(stateMachine, leftHanded = false, letter = Direction.N)
        centerSticks(stateMachine)
        assertEquals(Direction.NONE, stateMachine.lockedLeftDir)

        pressLeft(stateMachine, x = 0f, y = -100f)
        rightSwipe(stateMachine, x = 100f, y = 0f)
        releaseLeft(stateMachine)
        assertEquals(Direction.NONE, stateMachine.lockedLeftDir)
        assertEquals(listOf("c", "c"), delegate.committedTexts)
    }

    @Test
    fun oneHandedLocksTheNextGroupWhileTheActionDialIsStillOut() = runTest {
        for (goesThroughTheCenter in listOf(true, false)) {
            val delegate = RecordingDelegate()
            val stateMachine = KeyboardStateMachine(delegate, this)
            stateMachine.setInputMode(InputMode.ASSISTED)

            moveSticks(stateMachine, leftHanded = false, letter = Direction.N, action = Direction.E)
            if (goesThroughTheCenter) {
                moveSticks(stateMachine, leftHanded = false, action = Direction.E)
            } else {
                moveSticks(stateMachine, leftHanded = false, letter = Direction.N)
            }
            assertEquals(listOf("c"), delegate.committedTexts)

            moveSticks(stateMachine, leftHanded = false, letter = Direction.E, action = Direction.E)
            moveSticks(stateMachine, leftHanded = false, letter = Direction.E)
            centerSticks(stateMachine)
            assertEquals(Direction.E, stateMachine.lockedLeftDir, "through the center: $goesThroughTheCenter")
        }
    }

    @Test
    fun oneHandedLocksTheSameGroupAgainAfterAPanelOrANewInputMode() = runTest {
        val interruptions = mapOf<String, (KeyboardStateMachine) -> Unit>(
            "panel" to {
                it.toggleEmojiPanel()
                centerSticks(it)
                it.toggleEmojiPanel()
            },
            "input mode" to { it.setInputMode(InputMode.ASSISTED) }
        )
        for ((name, interrupt) in interruptions) {
            val stateMachine = KeyboardStateMachine(RecordingDelegate(), this)
            stateMachine.setInputMode(InputMode.ASSISTED)
            moveSticks(stateMachine, leftHanded = false, letter = Direction.N, action = Direction.E)
            moveSticks(stateMachine, leftHanded = false, letter = Direction.N)

            interrupt(stateMachine)
            moveSticks(stateMachine, leftHanded = false, letter = Direction.N)
            centerSticks(stateMachine)
            assertEquals(Direction.N, stateMachine.lockedLeftDir, name)
        }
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
        delegate.textBeforeCursor = ""
        stateMachine.refreshCurrentWord()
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
        assertEquals(listOf("Party", "Quest", "I"), stateMachine.currentSuggestions)
    }

    @Test
    fun savingKeepsTheProfileOfAnUnknownLanguage() = runTest {
        val unknownLanguage = "profile\tKLINGON\t[words]\\nqapla\\t3\\t1\\n\n"
        val delegate = RecordingDelegate().apply {
            serializedPredictionProfile = "[prediction-profiles]\nversion\t2\n$unknownLanguage"
        }
        val stateMachine = KeyboardStateMachine(delegate, this)

        stateMachine.acceptSuggestion("erick")
        stateMachine.setKeyboardLanguage(KeyboardLanguage.SPANISH)
        stateMachine.acceptSuggestion("hola")

        assertTrue(delegate.serializedPredictionProfile.startsWith("[prediction-profiles]\nversion\t2\n"))
        assertTrue(delegate.serializedPredictionProfile.endsWith("\n$unknownLanguage"))
        assertTrue("erick\t2" in delegate.storedProfile(KeyboardLanguage.ENGLISH))
        assertTrue("hola\t2" in delegate.storedProfile(KeyboardLanguage.SPANISH))
    }

    @Test
    fun thePlatformGetsTheTypeOfEachSuggestion() = runTest {
        val delegate = RecordingDelegate(textBeforeCursor = "wat")
        val stateMachine = KeyboardStateMachine(delegate, this)
        stateMachine.setBlockedWords(setOf("watch"))
        stateMachine.refreshCurrentWord()
        assertEquals(
            listOf(
                Suggestion("water", SuggestionType.COMPLETION, typedLength = 3),
                Suggestion("at", SuggestionType.CORRECTION),
                Suggestion("what", SuggestionType.CORRECTION)
            ),
            delegate.typedSuggestions
        )

        delegate.tapSuggestion(stateMachine, "water")
        assertEquals(setOf(SuggestionType.NEXT_WORD), delegate.typedSuggestions.map { it.type }.toSet())

        delegate.textBeforeCursor = ""
        stateMachine.refreshCurrentWord()
        assertEquals(Suggestion("I", SuggestionType.NEXT_WORD), delegate.typedSuggestions.first())
    }

    @Test
    fun theLettersOfAnAcceptedElisionCountAsTyped() = runTest {
        val delegate = RecordingDelegate()
        val stateMachine = KeyboardStateMachine(delegate, this)
        stateMachine.setKeyboardLanguage(KeyboardLanguage.FRENCH)
        delegate.tapSuggestion(stateMachine, "l'")

        typeWord(stateMachine, "enf")

        assertEquals(Suggestion("l'enfant", SuggestionType.COMPLETION, typedLength = 5), delegate.typedSuggestions.first())
    }

    @Test
    fun sentenceStartersShowOnlyAtTheStartOfASentence() = runTest {
        val starters = listOf("I", "The", "Hello")
        val commonWords = listOf("the", "be", "to")
        val delegate = RecordingDelegate()
        val stateMachine = KeyboardStateMachine(delegate, this)
        assertEquals(starters, stateMachine.currentSuggestions)

        // The word "kitchen" has no next words
        delegate.tapSuggestion(stateMachine, "kitchen")
        assertEquals(commonWords, stateMachine.currentSuggestions)
        swipeSpace(stateMachine)
        assertEquals(commonWords, stateMachine.currentSuggestions)

        // The text can change without a new word: Enter reaches it late, or the app sends it and empties the field
        for (text in listOf("kitchen\n", "")) {
            delegate.textBeforeCursor = "kitchen "
            stateMachine.refreshCurrentWord()
            assertEquals(commonWords, stateMachine.currentSuggestions)
            delegate.textBeforeCursor = text
            stateMachine.refreshCurrentWord()
            assertEquals(starters, stateMachine.currentSuggestions, text)
            val updates = delegate.suggestionsSnapshots.size
            stateMachine.refreshCurrentWord()
            assertEquals(updates, delegate.suggestionsSnapshots.size)
        }

        // The cursor goes to another place in the text, so the word before it is not known
        for ((text, suggestions) in listOf(
            "see the kitchen, " to commonWords,
            "see the kitchen. " to starters,
            "see the kitchen!" to starters,
            "see the kitchen\n" to starters,
            "" to starters
        )) {
            delegate.textBeforeCursor = "word"
            stateMachine.refreshCurrentWord()
            delegate.textBeforeCursor = text
            stateMachine.refreshCurrentWord()
            assertEquals(suggestions, stateMachine.currentSuggestions, text)
        }
    }

    @Test
    fun nextWordsTakeTheCapitalsOfShiftAndCapsLock() = runTest {
        val delegate = RecordingDelegate(textBeforeCursor = "see the ")
        val stateMachine = KeyboardStateMachine(delegate, this)
        delegate.tapSuggestion(stateMachine, "kitchen")
        assertEquals(listOf("the", "be", "to"), stateMachine.currentSuggestions)

        swipeShift(stateMachine)
        assertEquals(listOf("The", "Be", "To"), stateMachine.currentSuggestions)
        assertEquals(stateMachine.currentSuggestions, delegate.suggestionsSnapshots.last())
        swipeShift(stateMachine)
        assertEquals(listOf("the", "be", "to"), stateMachine.currentSuggestions)
        swipeCapsLock(stateMachine)
        assertEquals(listOf("THE", "BE", "TO"), stateMachine.currentSuggestions)
        swipeCapsLock(stateMachine)
        assertEquals(listOf("the", "be", "to"), stateMachine.currentSuggestions)
    }

    @Test
    fun aNextWordUsesUpAShiftButNotCapsLock() = runTest {
        val delegate = RecordingDelegate(textBeforeCursor = "see the ")
        val stateMachine = KeyboardStateMachine(delegate, this)
        delegate.tapSuggestion(stateMachine, "kitchen")

        swipeShift(stateMachine)
        delegate.tapSuggestion(stateMachine, "The")
        assertEquals("see the kitchen The", delegate.textBeforeCursor)
        assertEquals(KeyboardMode.NORMAL, stateMachine.currentMode)
        assertTrue(stateMachine.currentSuggestions.all { it == it.lowercase() }, "${stateMachine.currentSuggestions}")

        swipeCapsLock(stateMachine)
        delegate.tapSuggestion(stateMachine, stateMachine.currentSuggestions.first())
        assertEquals(KeyboardMode.CAPS_LOCKED, stateMachine.currentMode)
        assertTrue(stateMachine.currentSuggestions.all { it == it.uppercase() }, "${stateMachine.currentSuggestions}")
        assertTrue(learnedWords(delegate).all { it == it.lowercase() }, "${learnedWords(delegate)}")
    }

    @Test
    fun aCompletionDoesNotUseUpAShift() = runTest {
        val delegate = RecordingDelegate(textBeforeCursor = "kitch")
        val stateMachine = KeyboardStateMachine(delegate, this)
        stateMachine.refreshCurrentWord()
        swipeShift(stateMachine)
        delegate.tapSuggestion(stateMachine, "kitchen")
        assertEquals(KeyboardMode.SHIFTED, stateMachine.currentMode)
        assertEquals(listOf("The", "Be", "To"), stateMachine.currentSuggestions)
    }

    @Test
    fun capsLockBeforeSymbolsKeepsTheCapitalsOfTheNextWords() = runTest {
        val delegate = RecordingDelegate(textBeforeCursor = "see the ")
        val stateMachine = KeyboardStateMachine(delegate, this)
        delegate.tapSuggestion(stateMachine, "kitchen")
        swipeCapsLock(stateMachine)
        stateMachine.setDialSectionMode(DialSectionMode.SIX_SECTION)
        swipeSymbols(stateMachine)
        assertEquals(KeyboardMode.SYMBOLS, stateMachine.currentMode)
        assertEquals(listOf("THE", "BE", "TO"), stateMachine.currentSuggestions)
        swipeSymbols(stateMachine)
        assertEquals(KeyboardMode.CAPS_LOCKED, stateMachine.currentMode)
        assertEquals(listOf("THE", "BE", "TO"), stateMachine.currentSuggestions)
    }

    @Test
    fun aNextWordUsesUpAShiftFromBeforeSymbols() = runTest {
        val delegate = RecordingDelegate(textBeforeCursor = "see the ")
        val stateMachine = stateMachineInSymbolsAfterShift(delegate)
        assertEquals(listOf("The", "Be", "To"), stateMachine.currentSuggestions)

        delegate.tapSuggestion(stateMachine, "The")
        assertEquals(KeyboardMode.SYMBOLS, stateMachine.currentMode)
        assertTrue(stateMachine.currentSuggestions.all { it == it.lowercase() }, "${stateMachine.currentSuggestions}")
        swipeSymbols(stateMachine)
        assertEquals(KeyboardMode.NORMAL, stateMachine.currentMode)
    }

    @Test
    fun aNewFieldShowsNextWordsWithoutTheShiftFromBeforeSymbols() = runTest {
        val delegate = RecordingDelegate(textBeforeCursor = "see the ")
        val stateMachine = stateMachineInSymbolsAfterShift(delegate)
        goToField(stateMachine, delegate, "see ")
        assertEquals(KeyboardMode.SYMBOLS, stateMachine.currentMode)
        assertTrue(stateMachine.currentSuggestions.isNotEmpty())
        assertTrue(stateMachine.currentSuggestions.all { it == it.lowercase() }, "${stateMachine.currentSuggestions}")
    }

    private fun TestScope.stateMachineInSymbolsAfterShift(delegate: RecordingDelegate): KeyboardStateMachine {
        val stateMachine = KeyboardStateMachine(delegate, this)
        delegate.tapSuggestion(stateMachine, "kitchen")
        swipeShift(stateMachine)
        stateMachine.setDialSectionMode(DialSectionMode.SIX_SECTION)
        swipeSymbols(stateMachine)
        return stateMachine
    }

    @Test
    fun capsLockGivesCapitalsAfterOneTypedLetter() = runTest {
        val delegate = RecordingDelegate(textBeforeCursor = "H")
        val stateMachine = KeyboardStateMachine(delegate, this)
        stateMachine.refreshCurrentWord()
        val words = stateMachine.currentSuggestions
        assertEquals("Have", words.first())

        swipeCapsLock(stateMachine)
        assertEquals(words.map { it.uppercase() }, stateMachine.currentSuggestions)
        swipeCapsLock(stateMachine)
        assertEquals(words, stateMachine.currentSuggestions)
    }

    @Test
    fun capsLockDoesNotChangeTheSuggestionsOfSmallLetters() = runTest {
        val delegate = RecordingDelegate(textBeforeCursor = "hel")
        val stateMachine = KeyboardStateMachine(delegate, this)
        stateMachine.refreshCurrentWord()
        val words = stateMachine.currentSuggestions
        swipeCapsLock(stateMachine)
        assertEquals(words, stateMachine.currentSuggestions)
    }

    @Test
    fun theCapitalsOfTheNextWordsAreRightBehindAPanel() = runTest {
        val delegate = RecordingDelegate(textBeforeCursor = "see the ")
        val stateMachine = KeyboardStateMachine(delegate, this)
        delegate.tapSuggestion(stateMachine, "kitchen")
        swipeCapsLock(stateMachine)
        stateMachine.toggleNumpad()
        assertEquals(emptyList(), stateMachine.currentSuggestions)
        stateMachine.toggleNumpad()
        assertEquals(listOf("THE", "BE", "TO"), stateMachine.currentSuggestions)
    }

    @Test
    fun aShiftInAPasswordShowsNoWords() = runTest {
        val delegate = RecordingDelegate()
        val stateMachine = KeyboardStateMachine(delegate, this)
        stateMachine.setPrivateField(true)
        swipeShift(stateMachine)
        swipeCapsLock(stateMachine)
        assertEquals(emptyList(), stateMachine.currentSuggestions)
    }

    @Test
    fun aRefreshDoesNotSendTheSameNextWordsAgainInCapsLock() = runTest {
        val delegate = RecordingDelegate(textBeforeCursor = "see the ")
        val stateMachine = KeyboardStateMachine(delegate, this)
        swipeCapsLock(stateMachine)
        stateMachine.refreshCurrentWord()
        val updates = delegate.suggestionsSnapshots.size
        stateMachine.refreshCurrentWord()
        assertEquals(updates, delegate.suggestionsSnapshots.size)
    }

    @Test
    fun theStartOfASentenceShowsTheStartersAndNotTheNextWordsOfTheWordBefore() = runTest {
        val starters = listOf("I", "The", "Hello")
        val delegate = RecordingDelegate(textBeforeCursor = "This is my ")
        val stateMachine = KeyboardStateMachine(delegate, this)
        delegate.tapSuggestion(stateMachine, "name")
        assertEquals("is", stateMachine.currentSuggestions.first())
        swipeSpace(stateMachine)
        assertEquals("is", stateMachine.currentSuggestions.first())

        for (end in listOf(".", "!", "?", "\n")) {
            delegate.textBeforeCursor = "This is my name$end "
            stateMachine.refreshCurrentWord()
            assertEquals(starters, stateMachine.currentSuggestions, end)
        }
        delegate.textBeforeCursor = "This is my name, "
        stateMachine.refreshCurrentWord()
        assertEquals("is", stateMachine.currentSuggestions.first())
    }

    @Test
    fun anOpeningSignDoesNotEndTheStartOfASentence() = runTest {
        val delegate = RecordingDelegate()
        val stateMachine = KeyboardStateMachine(delegate, this)
        stateMachine.setKeyboardLanguage(KeyboardLanguage.SPANISH)
        val starters = stateMachine.currentSuggestions
        assertTrue("Hola" in starters, "$starters")

        for (sign in "¿¡([{\"'«“‘„".map { "$it" } + "¿¡" + "« " + "(\"") {
            for ((before, isStart) in listOf("" to true, "Adiós. " to true, "Adiós\n" to true, "Adiós " to false)) {
                delegate.textBeforeCursor = "palabra"
                stateMachine.refreshCurrentWord()
                delegate.textBeforeCursor = before + sign
                stateMachine.refreshCurrentWord()
                assertEquals(isStart, stateMachine.currentSuggestions == starters, before + sign)
                assertEquals(3, stateMachine.currentSuggestions.size, before + sign)
            }
        }
    }

    @Test
    fun aSuggestionAfterAnOpeningApostropheKeepsIt() = runTest {
        val delegate = RecordingDelegate(textBeforeCursor = "'")
        val stateMachine = KeyboardStateMachine(delegate, this)
        stateMachine.refreshCurrentWord()

        delegate.tapSuggestion(stateMachine, "Hello")

        assertEquals("'Hello", delegate.textBeforeCursor)
        assertEquals(listOf("hello"), learnedWords(delegate))
    }

    @Test
    fun aSuggestionGetsNoSpaceBehindAnOpeningSign() = runTest {
        for (sign in listOf("¿", "¡", "(", "[", "{", "\"", "'", "«", "“", "‘", "„", "¿¡", "(\"", "\"'")) {
            for (before in listOf("", "Ana: ", "Adiós.\n")) {
                assertEquals("$before${sign}Hola", textAfterTap(KeyboardLanguage.SPANISH, before + sign, "Hola"))
            }
        }
        assertEquals("Ana¿Hola", textAfterTap(KeyboardLanguage.SPANISH, "Ana¿", "Hola"))
    }

    @Test
    fun onlyInFrenchASpaceBelongsBehindAnOpeningGuillemet() = runTest {
        assertEquals("Il dit « Bonjour", textAfterTap(KeyboardLanguage.FRENCH, "Il dit «", "Bonjour"))
        assertEquals("« Bonjour", textAfterTap(KeyboardLanguage.FRENCH, "« ", "Bonjour"))
        assertEquals("Il dit “Bonjour", textAfterTap(KeyboardLanguage.FRENCH, "Il dit “", "Bonjour"))
        assertEquals("Dice «Hola", textAfterTap(KeyboardLanguage.SPANISH, "Dice «", "Hola"))
    }

    @Test
    fun aSuggestionGetsASpaceBehindAClosingQuote() = runTest {
        for ((before, suggestion) in listOf(
            "He said 'stop.'" to "The",
            "'yes,'" to "and",
            "'He said \"stop.\"'" to "The",
            "He said \"stop.\"" to "The",
            "\"Great \uD83D\uDC4D\"" to "The",
            "'5 \u20ac'" to "The",
            // German closes with the sign that opens a quote in English, and Danish with the Spanish one
            "Er sagt „stopp.“" to "Das",
            "»stop.«" to "Det"
        )) {
            assertEquals("$before $suggestion", textAfterTap(KeyboardLanguage.ENGLISH, before, suggestion))
        }
    }

    @Test
    fun aQuoteBehindADashAndBehindAnElisionOpens() = runTest {
        for (before in listOf("He said—\"", "He said—'", "He said:\"", "either/\"")) {
            assertEquals("${before}Stop", textAfterTap(KeyboardLanguage.ENGLISH, before, "Stop"))
        }
        assertEquals("dell'\"Espresso", textAfterTap(KeyboardLanguage.ITALIAN, "dell'\"", "Espresso"))
        assertEquals("dell'“Espresso", textAfterTap(KeyboardLanguage.ITALIAN, "dell'“", "Espresso"))
        assertEquals("l'\"école", textAfterTap(KeyboardLanguage.FRENCH, "l'\"", "école"))
        assertEquals("5'10\" tall", textAfterTap(KeyboardLanguage.ENGLISH, "5'10\"", "tall"))
    }

    /** The bar must show words, and not suggestions for the sign. */
    private fun TestScope.textAfterTap(language: KeyboardLanguage, text: String, suggestion: String): String {
        val delegate = RecordingDelegate(textBeforeCursor = text)
        val stateMachine = KeyboardStateMachine(delegate, this)
        stateMachine.setKeyboardLanguage(language)
        stateMachine.refreshCurrentWord()
        assertEquals(3, stateMachine.currentSuggestions.size, text)
        delegate.tapSuggestion(stateMachine, suggestion)
        return delegate.textBeforeCursor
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

    private fun swipeShift(stateMachine: KeyboardStateMachine) = rightSwipe(stateMachine, x = -100f, y = 100f)

    private fun swipeCapsLock(stateMachine: KeyboardStateMachine) = rightSwipe(stateMachine, x = -100f, y = -100f)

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
    fun aNewFieldEndsAShiftThatTheUserSet() = runTest {
        // Whether Auto-Capitalize is on, the text of the next field, and the mode there
        val cases = listOf(
            Triple(false, "", KeyboardMode.NORMAL),
            Triple(false, "Hi", KeyboardMode.NORMAL),
            Triple(true, "Hi", KeyboardMode.NORMAL),
            Triple(true, "", KeyboardMode.SHIFTED),
        )
        for ((autoCapitalize, nextText, expected) in cases) {
            val delegate = RecordingDelegate(textBeforeCursor = "Hi")
            val stateMachine = KeyboardStateMachine(delegate, this)
            stateMachine.setAutoCapitalizationEnabled(autoCapitalize)
            rightSwipe(stateMachine, x = -100f, y = 100f)
            assertEquals(KeyboardMode.SHIFTED, stateMachine.currentMode)

            goToField(stateMachine, delegate, nextText)
            assertEquals(expected, stateMachine.currentMode, "$autoCapitalize, \"$nextText\"")

            // A Shift there is an automatic one
            stateMachine.setAutoCapitalizationEnabled(false)
            assertEquals(KeyboardMode.NORMAL, stateMachine.currentMode, "$autoCapitalize, \"$nextText\"")
        }
    }

    @Test
    fun aShiftThatTheUserSetStaysWhenTheSameFieldRestarts() = runTest {
        for (text in listOf("", "Hi")) {
            val stateMachine = KeyboardStateMachine(RecordingDelegate(textBeforeCursor = text), this)
            stateMachine.setAutoCapitalizationEnabled(false)
            rightSwipe(stateMachine, x = -100f, y = 100f)

            stateMachine.refreshCurrentWord()
            stateMachine.refreshAutoCapitalization()

            assertEquals(KeyboardMode.SHIFTED, stateMachine.currentMode, text)
        }
    }

    @Test
    fun aShiftThatTheUserTurnedOffComesBackInTheNextEmptyField() = runTest {
        val delegate = RecordingDelegate()
        val stateMachine = KeyboardStateMachine(delegate, this)
        stateMachine.refreshAutoCapitalization()
        rightSwipe(stateMachine, x = -100f, y = 100f)
        stateMachine.refreshAutoCapitalization()
        assertEquals(KeyboardMode.NORMAL, stateMachine.currentMode)

        goToField(stateMachine, delegate, "")

        assertEquals(KeyboardMode.SHIFTED, stateMachine.currentMode)
    }

    @Test
    fun capsLockStaysInANewField() = runTest {
        val delegate = RecordingDelegate()
        val stateMachine = KeyboardStateMachine(delegate, this)
        rightSwipe(stateMachine, x = -100f, y = -100f)

        for (text in listOf("", "Hi")) {
            goToField(stateMachine, delegate, text)
            assertEquals(KeyboardMode.CAPS_LOCKED, stateMachine.currentMode, text)
        }
    }

    @Test
    fun aNewFieldKeepsSymbolsButNotTheShiftBeforeOrInThem() = runTest {
        for ((nextText, lettersMode) in listOf("" to KeyboardMode.SHIFTED, "Hi" to KeyboardMode.NORMAL)) {
            val delegate = RecordingDelegate(textBeforeCursor = "Hi")
            val stateMachine = KeyboardStateMachine(delegate, this)
            stateMachine.setDialSectionMode(DialSectionMode.SIX_SECTION)
            rightSwipe(stateMachine, x = 100f, y = -173.20508f)
            swipeSymbols(stateMachine)
            rightSwipe(stateMachine, x = 100f, y = -173.20508f)
            assertEquals(KeyboardMode.SYMBOLS_SHIFTED, stateMachine.currentMode)

            goToField(stateMachine, delegate, nextText)
            assertEquals(KeyboardMode.SYMBOLS, stateMachine.currentMode, nextText)

            swipeSymbols(stateMachine)
            assertEquals(lettersMode, stateMachine.currentMode, nextText)
        }
    }

    @Test
    fun theTextOfANewFieldDecidesAfterSymbols() = runTest {
        // The text of the first field, whether the user turns its automatic Shift off, and the text of the next field
        val cases = listOf(
            Triple("", true, "") to KeyboardMode.SHIFTED,
            Triple("Hi", false, "") to KeyboardMode.SHIFTED,
            Triple("Hi", false, "Hello") to KeyboardMode.NORMAL,
        )
        for ((case, expected) in cases) {
            val (firstText, turnsShiftOff, nextText) = case
            val delegate = RecordingDelegate(textBeforeCursor = firstText)
            val stateMachine = KeyboardStateMachine(delegate, this)
            stateMachine.setDialSectionMode(DialSectionMode.SIX_SECTION)
            stateMachine.refreshAutoCapitalization()
            if (turnsShiftOff) rightSwipe(stateMachine, x = 100f, y = -173.20508f)
            assertEquals(KeyboardMode.NORMAL, stateMachine.currentMode, "$case")

            swipeSymbols(stateMachine)
            goToField(stateMachine, delegate, nextText)
            assertEquals(KeyboardMode.SYMBOLS, stateMachine.currentMode, "$case")
            swipeSymbols(stateMachine)

            assertEquals(expected, stateMachine.currentMode, "$case")
        }
    }

    @Test
    fun capsLockBeforeSymbolsStaysInANewField() = runTest {
        for (nextText in listOf("", "Hi")) {
            val delegate = RecordingDelegate(textBeforeCursor = "Hi")
            val stateMachine = KeyboardStateMachine(delegate, this)
            // Only the 8 sections have a swipe for Caps Lock
            rightSwipe(stateMachine, x = -100f, y = -100f)
            stateMachine.setDialSectionMode(DialSectionMode.SIX_SECTION)
            swipeSymbols(stateMachine)

            goToField(stateMachine, delegate, nextText)
            swipeSymbols(stateMachine)

            assertEquals(KeyboardMode.CAPS_LOCKED, stateMachine.currentMode, nextText)
        }
    }

    @Test
    fun aNewFieldEndsAShiftBehindAPanel() = runTest {
        val delegate = RecordingDelegate(textBeforeCursor = "Hi")
        val stateMachine = KeyboardStateMachine(delegate, this)
        rightSwipe(stateMachine, x = -100f, y = 100f)
        stateMachine.toggleNumpad()

        goToField(stateMachine, delegate, "Hello")
        assertEquals(KeyboardMode.NUMPAD, stateMachine.currentMode)
        stateMachine.toggleNumpad()

        assertEquals(KeyboardMode.NORMAL, stateMachine.currentMode)
    }

    /** The calls of Android's onStartInput for another field. */
    private fun goToField(stateMachine: KeyboardStateMachine, delegate: RecordingDelegate, text: String) {
        delegate.textBeforeCursor = text
        stateMachine.startNewField()
        stateMachine.refreshAutoCapitalization()
    }

    @Test
    fun aLockStaysWhenThePhoneTurns() = runTest {
        val stateMachine = KeyboardStateMachine(RecordingDelegate(textBeforeCursor = "Hi"), this)
        stateMachine.setInputMode(InputMode.ASSISTED)
        pressLeft(stateMachine, x = 0f, y = -100f)
        releaseLeft(stateMachine)
        val letters = stateMachine.getCharactersForDirection(stateMachine.letterDirection)

        // Android restarts the input, can hide the keyboard for a moment, and the app starts its field again
        stateMachine.refreshCurrentWord()
        stateMachine.refreshAutoCapitalization()
        stateMachine.closeGamerWheel()
        stateMachine.cancelSticks()
        stateMachine.cancelTouch(isLeft = true)
        stateMachine.cancelTouch(isLeft = false)
        stateMachine.startNewField()
        stateMachine.refreshPredictionProfile()
        stateMachine.refreshAutoCapitalization()

        assertEquals(Direction.N, stateMachine.letterDirection)
        assertEquals(letters, stateMachine.getCharactersForDirection(stateMachine.letterDirection))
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

    @Test
    fun theWheelOpensOnlyInGamerModeAndReturnsToTheDials() = runTest {
        val delegate = RecordingDelegate()
        val stateMachine = KeyboardStateMachine(delegate, this)
        rightSwipe(stateMachine, x = -100f, y = -100f)
        assertEquals(KeyboardMode.CAPS_LOCKED, stateMachine.currentMode)

        stateMachine.toggleGamerWheel()
        assertEquals(KeyboardMode.CAPS_LOCKED, stateMachine.currentMode)

        stateMachine.setGamerModeEnabled(true)
        assertEquals(KeyboardMode.CAPS_LOCKED, stateMachine.currentMode)
        stateMachine.toggleNumpad()
        stateMachine.toggleGamerWheel()
        assertEquals(KeyboardMode.GAMER, stateMachine.currentMode)
        assertEquals(KeyboardMode.GAMER, delegate.modeChanges.last())
        assertTrue(stateMachine.isPanelOpen())
        assertTrue(stateMachine.currentSuggestions.isEmpty())

        stateMachine.toggleGamerWheel()
        assertEquals(KeyboardMode.CAPS_LOCKED, stateMachine.currentMode)
        assertTrue(stateMachine.currentSuggestions.isNotEmpty())
    }

    @Test
    fun twoFlicksTypeAPhraseAndShowTheFirstPageAgain() = runTest {
        for (sections in DialSectionMode.entries) {
            val delegate = RecordingDelegate()
            val stateMachine = gamerStateMachine(delegate)
            stateMachine.setDialSectionMode(sections)
            val firstPage = wheelLabels(stateMachine)

            flick(stateMachine, Direction.SE)
            assertEquals(
                listOf("Need help", "Need healing", "Cover me", "Wait for me", "Follow me", "Back"),
                wheelLabels(stateMachine),
            )
            assertEquals("", delegate.textBeforeCursor)

            flick(stateMachine, Direction.N)
            assertEquals(listOf("Need help"), delegate.committedTexts)
            assertEquals(firstPage, wheelLabels(stateMachine))
            assertEquals(KeyboardMode.GAMER, stateMachine.currentMode)
            assertTrue(delegate.inputActions.isEmpty())
        }
    }

    @Test
    fun aLiftInTheCenterOrACancelledTouchChoosesNothing() = runTest {
        val stateMachine = gamerStateMachine(RecordingDelegate())
        val firstPage = wheelLabels(stateMachine)

        stateMachine.handleGamerTouch(100f, 0f, GamerTouch.DOWN_OR_MOVE)
        assertEquals(Direction.SE, stateMachine.getGamerWheel().highlighted)
        stateMachine.handleGamerTouch(40f, 0f, GamerTouch.DOWN_OR_MOVE)
        assertEquals(Direction.NONE, stateMachine.getGamerWheel().highlighted)
        stateMachine.handleGamerTouch(40f, 0f, GamerTouch.UP)
        assertEquals(firstPage, wheelLabels(stateMachine))

        stateMachine.handleGamerTouch(41f, 0f, GamerTouch.DOWN_OR_MOVE)
        assertEquals(Direction.SE, stateMachine.getGamerWheel().highlighted)
        stateMachine.handleGamerTouch(41f, 0f, GamerTouch.CANCEL)
        assertEquals(Direction.NONE, stateMachine.getGamerWheel().highlighted)
        assertEquals(firstPage, wheelLabels(stateMachine))
    }

    @Test
    fun theWheelStartsOnItsFirstPageWithoutAnOldTouch() = runTest {
        val stateMachine = gamerStateMachine(RecordingDelegate())
        val firstPage = wheelLabels(stateMachine)
        flick(stateMachine, Direction.N)
        stateMachine.handleGamerTouch(100f, 0f, GamerTouch.DOWN_OR_MOVE)

        stateMachine.toggleGamerWheel()
        stateMachine.handleGamerTouch(100f, 0f, GamerTouch.UP)
        assertEquals(KeyboardMode.NORMAL, stateMachine.currentMode)
        stateMachine.toggleGamerWheel()

        assertEquals(firstPage, wheelLabels(stateMachine))
        assertEquals(Direction.NONE, stateMachine.getGamerWheel().highlighted)
    }

    @Test
    fun aSpaceGoesBeforeAPhraseOnlyWhenTheTextNeedsIt() = runTest {
        val expected = mapOf(
            "" to "Need help", "hi" to "hi Need help", "hi," to "hi, Need help", "(" to "( Need help",
            "hi " to "hi Need help", "hi\n" to "hi\nNeed help",
        )
        for ((before, after) in expected) {
            val delegate = RecordingDelegate(textBeforeCursor = before)
            typePhrase(gamerStateMachine(delegate), Direction.SE, Direction.N)
            assertEquals(after, delegate.textBeforeCursor)
            assertEquals(1, delegate.committedTexts.size)
        }
    }

    @Test
    fun sendAtOncePressesEnterAfterAPhraseOnly() = runTest {
        val delegate = RecordingDelegate()
        val stateMachine = gamerStateMachine(delegate)
        stateMachine.setSendAtOnceEnabled(true)

        typePhrase(stateMachine, Direction.SE, Direction.N)
        assertEquals("Need help\n", delegate.textBeforeCursor)
        typePhrase(stateMachine, Direction.NW, Direction.SE)
        assertEquals("Need help\n ", delegate.textBeforeCursor)
        assertEquals(listOf(InputAction.ENTER, InputAction.SPACE), delegate.inputActions)

        stateMachine.setSendAtOnceEnabled(false)
        flick(stateMachine, Direction.NW)
        typePhrase(stateMachine, Direction.SE, Direction.N)
        assertEquals("Need help\n Need help", delegate.textBeforeCursor)
    }

    @Test
    fun theKeysPageTypesDeletesAndStaysOpen() = runTest {
        val delegate = RecordingDelegate(textBeforeCursor = "abc")
        val stateMachine = gamerStateMachine(delegate)
        flick(stateMachine, Direction.NW)
        val keys = wheelLabels(stateMachine)
        assertEquals(listOf("Enter", "\u232B", "Space", "Letters", "Numbers", "Back"), keys)

        val haptics = delegate.hapticReportsOf {
            flick(stateMachine, Direction.NE)
            advanceTimeBy(1000)
            runCurrent()
            assertEquals("ab", delegate.textBeforeCursor)
            flick(stateMachine, Direction.NE)
        }
        assertEquals("a", delegate.textBeforeCursor)
        assertEquals(listOf(HapticType.UTILITY_KEYS, HapticType.UTILITY_KEYS), haptics)
        flick(stateMachine, Direction.SE)
        flick(stateMachine, Direction.SE)
        flick(stateMachine, Direction.N)
        assertEquals("a  \n", delegate.textBeforeCursor)
        assertEquals(keys, wheelLabels(stateMachine))
    }

    @Test
    fun aHeldFieldOfTheWheelDeletesNothing() = runTest {
        val delegate = RecordingDelegate(textBeforeCursor = "abc")
        val stateMachine = gamerStateMachine(delegate)
        flick(stateMachine, Direction.NW)

        val (x, y) = wheelPosition(Direction.NE)
        stateMachine.handleGamerTouch(x, y, GamerTouch.DOWN_OR_MOVE)
        advanceTimeBy(2000)
        runCurrent()
        assertEquals("abc", delegate.textBeforeCursor)
        stateMachine.handleGamerTouch(x, y, GamerTouch.UP)
        assertEquals("ab", delegate.textBeforeCursor)
    }

    @Test
    fun lettersAndNumbersLeaveTheWheelAndBackDoesNot() = runTest {
        val delegate = RecordingDelegate()
        val stateMachine = gamerStateMachine(delegate)
        val firstPage = wheelLabels(stateMachine)
        val pageChange = listOf(HapticType.MODE_CHANGES)

        assertEquals(pageChange, delegate.hapticReportsOf { flick(stateMachine, Direction.NW) })
        assertEquals(pageChange, delegate.hapticReportsOf { flick(stateMachine, Direction.NW) })
        assertEquals(firstPage, wheelLabels(stateMachine))

        flick(stateMachine, Direction.NW)
        assertEquals(pageChange, delegate.hapticReportsOf { flick(stateMachine, Direction.SW) })
        assertEquals(KeyboardMode.NUMPAD, stateMachine.currentMode)

        stateMachine.toggleGamerWheel()
        flick(stateMachine, Direction.NW)
        assertEquals(pageChange, delegate.hapticReportsOf { flick(stateMachine, Direction.S) })
        assertEquals(KeyboardMode.NORMAL, stateMachine.currentMode)
        assertEquals("", delegate.textBeforeCursor)
    }

    @Test
    fun theWheelShowsTheLanguageAndThePhrasesOfTheUser() = runTest {
        val delegate = RecordingDelegate()
        val stateMachine = gamerStateMachine(delegate)
        val stored = GamerPhrases.change("", KeyboardLanguage.ENGLISH, GamerPhraseGroup.REQUESTS, 0, "Space")
        flick(stateMachine, Direction.SE)
        stateMachine.setGamerPhrases(stored)
        stateMachine.setKeyboardLanguage(KeyboardLanguage.GERMAN)

        // The user's own phrase is not translated, also when it is a word that the app translates
        assertEquals(
            listOf("Space", "Brauche Heilung", "Gebt mir Deckung", "Wartet auf mich", "Folgt mir", "Zurück"),
            wheelLabels(stateMachine),
        )
        flick(stateMachine, Direction.N)
        assertEquals("Space", delegate.textBeforeCursor)

        stateMachine.setGamerPhrases("{broken")
        flick(stateMachine, Direction.SE)
        assertEquals("Brauche Hilfe", wheelLabels(stateMachine).first())
    }

    @Test
    fun eitherStickChoosesWhenItReturnsToTheCenter() = runTest {
        for (isLeft in listOf(true, false)) for (sections in DialSectionMode.entries) {
            val delegate = RecordingDelegate()
            val stateMachine = gamerStateMachine(delegate)
            stateMachine.setDialSectionMode(sections)

            pushStick(stateMachine, Direction.SE, isLeft)
            assertEquals(Direction.SE, stateMachine.getGamerWheel().highlighted)
            pushStick(stateMachine, Direction.S, isLeft)
            assertEquals(Direction.S, stateMachine.getGamerWheel().highlighted)
            pushStick(stateMachine, Direction.SE, isLeft)
            assertEquals("Callouts", wheelLabels(stateMachine).first())
            centerSticks(stateMachine)
            assertEquals("Need help", wheelLabels(stateMachine).first())
            assertEquals(Direction.NONE, stateMachine.getGamerWheel().highlighted)
            centerSticks(stateMachine)

            pushStick(stateMachine, Direction.N, isLeft)
            centerSticks(stateMachine)
            assertEquals("Need help", delegate.textBeforeCursor)
        }
    }

    @Test
    fun theWheelUsesTheDeadZoneAndTheDirectionOfTheSticks() = runTest {
        val stateMachine = gamerStateMachine(RecordingDelegate())
        stateMachine.setControllerDeadZone(0.5f)
        stateMachine.handleControllerInput(0.45f, 0f, 0f, 0f)
        assertEquals(Direction.NONE, stateMachine.getGamerWheel().highlighted)

        stateMachine.setControllerYAxisInverted(true)
        stateMachine.handleControllerInput(0.5f, 0.87f, 0f, 0f)
        assertEquals(Direction.NE, stateMachine.getGamerWheel().highlighted)
    }

    @Test
    fun aStickThatIsPushedWhenTheWheelOpensChoosesNothing() = runTest {
        val openers = mapOf<String, (KeyboardStateMachine) -> Unit>(
            "from the dials" to {},
            "from the number pad" to { it.toggleNumpad() },
        )
        for ((name, start) in openers) for (isLeft in listOf(true, false)) {
            val delegate = RecordingDelegate()
            val stateMachine = KeyboardStateMachine(delegate, this)
            stateMachine.setGamerModeEnabled(true)
            start(stateMachine)
            pushStick(stateMachine, Direction.SE, isLeft)
            stateMachine.toggleGamerWheel()
            val firstPage = wheelLabels(stateMachine)

            pushStick(stateMachine, Direction.S, isLeft)
            assertEquals(Direction.NONE, stateMachine.getGamerWheel().highlighted, name)
            centerSticks(stateMachine)
            assertEquals(firstPage, wheelLabels(stateMachine), name)

            pushStick(stateMachine, Direction.SE, isLeft)
            centerSticks(stateMachine)
            assertEquals("Need help", wheelLabels(stateMachine).first(), name)
            assertEquals("", delegate.textBeforeCursor, name)
        }
    }

    @Test
    fun aStickThatIsPushedWhenTheWheelClosesTypesNothingOnTheDials() = runTest {
        val delegate = RecordingDelegate()
        val stateMachine = gamerStateMachine(delegate)
        pushStick(stateMachine, Direction.SE, isLeft = false)
        stateMachine.handleControllerButton(ControllerButton.SELECT)

        pushStick(stateMachine, Direction.SE, isLeft = false)
        assertTrue(stateMachine.areBothDialsAtHome())
        centerSticks(stateMachine)
        assertEquals("", delegate.textBeforeCursor)

        stateMachine.handleControllerInput(0f, 0f, 1f, 0f)
        centerSticks(stateMachine)
        assertEquals(" ", delegate.textBeforeCursor)
    }

    @Test
    fun cancelledSticksChooseNothingOnTheWheelUntilTheyWereInTheCenter() = runTest {
        for (isLeft in listOf(true, false)) {
            val delegate = RecordingDelegate()
            val stateMachine = gamerStateMachine(delegate)
            stateMachine.setSendAtOnceEnabled(true)
            flick(stateMachine, Direction.SE)
            pushStick(stateMachine, Direction.N, isLeft)

            // The second call is for a platform that calls this for as long as the controller is gone
            assertEquals(emptyList(), delegate.hapticReportsOf { repeat(2) { stateMachine.cancelSticks() } })
            assertEquals(Direction.NONE, stateMachine.getGamerWheel().highlighted)

            // The data comes back while the stick is still held
            pushStick(stateMachine, Direction.N, isLeft)
            pushStick(stateMachine, Direction.NE, isLeft)
            assertEquals(Direction.NONE, stateMachine.getGamerWheel().highlighted)
            centerSticks(stateMachine)
            assertEquals("", delegate.textBeforeCursor)
            assertEquals("Need help", wheelLabels(stateMachine).first())

            pushStick(stateMachine, Direction.N, isLeft)
            centerSticks(stateMachine)
            assertEquals("Need help\n", delegate.textBeforeCursor)
        }
    }

    @Test
    fun cancelledSticksLeaveAFingerOnTheWheelAlone() = runTest {
        val stateMachine = gamerStateMachine(RecordingDelegate())
        val (x, y) = wheelPosition(Direction.SE)
        stateMachine.handleGamerTouch(x, y, GamerTouch.DOWN_OR_MOVE)
        stateMachine.cancelSticks()
        assertEquals(Direction.SE, stateMachine.getGamerWheel().highlighted)
        stateMachine.handleGamerTouch(x, y, GamerTouch.UP)
        assertEquals("Need help", wheelLabels(stateMachine).first())
    }

    @Test
    fun cancelledSticksTypeNothingOnTheDials() = runTest {
        for (mode in InputMode.entries) for (sections in DialSectionMode.entries) for (leftHanded in listOf(false, true)) {
            val name = "$mode, $sections, left-handed: $leftHanded"
            val delegate = RecordingDelegate()
            val stateMachine = KeyboardStateMachine(delegate, this)
            stateMachine.setAutoCapitalizationEnabled(false)
            stateMachine.setInputMode(mode)
            stateMachine.setDialSectionMode(sections)
            stateMachine.setLeftHandedMode(leftHanded)

            stateMachine.handleControllerInput(1f, 0f, 1f, 0f)
            stateMachine.cancelSticks()
            assertTrue(stateMachine.areBothDialsAtHome(), name)
            stateMachine.handleControllerInput(1f, 0f, 1f, 0f)
            assertTrue(stateMachine.areBothDialsAtHome(), name)
            centerSticks(stateMachine)
            assertEquals("", delegate.textBeforeCursor, name)
            assertEquals(emptyList(), delegate.inputActions, name)
        }
    }

    @Test
    fun cancelledSticksStopAHeldBackspaceOfTheControllerOnly() = runTest {
        val delegate = RecordingDelegate(textBeforeCursor = "a".repeat(50))
        val stateMachine = KeyboardStateMachine(delegate, this)
        stateMachine.handleControllerInput(0f, 0f, -1f, 0f)
        advanceTimeBy(1000)
        runCurrent()
        val textAtCancel = delegate.textBeforeCursor
        assertTrue(textAtCancel.length < 50)
        stateMachine.cancelSticks()
        advanceTimeBy(1000)
        runCurrent()
        assertEquals(textAtCancel, delegate.textBeforeCursor)

        stateMachine.handleTouch(-100f, 0f, isLeft = false, actionDownOrMove = true, actionUp = false)
        stateMachine.cancelSticks()
        advanceTimeBy(1000)
        runCurrent()
        assertTrue(delegate.textBeforeCursor.length < textAtCancel.length)
        stateMachine.cancelTouch(isLeft = false)
    }

    @Test
    fun aWheelThatClosesByItselfGivesNoVibration() = runTest {
        val closers = listOf<(KeyboardStateMachine) -> Unit>({ it.closeGamerWheel() }, { it.setGamerModeEnabled(false) })
        for (close in closers) {
            val delegate = RecordingDelegate()
            val stateMachine = gamerStateMachine(delegate)
            assertEquals(emptyList(), delegate.hapticReportsOf { close(stateMachine) })
            assertEquals(KeyboardMode.NORMAL, stateMachine.currentMode)
            assertTrue(stateMachine.currentSuggestions.isNotEmpty())

            // Another panel stays open
            stateMachine.setGamerModeEnabled(true)
            stateMachine.toggleNumpad()
            close(stateMachine)
            assertEquals(KeyboardMode.NUMPAD, stateMachine.currentMode)
        }
    }

    /** Each way in which a stick can be out of the center after a break. The left stick is held at the end. */
    private val breaks = mapOf<String, (KeyboardStateMachine) -> Unit>(
        "the stick was held before" to {
            it.handleControllerInput(1f, 0f, 0f, 0f)
            it.cancelSticks()
        },
        "the stick was pushed while ERICK did not listen" to {
            it.cancelSticks()
            it.handleControllerInput(1f, 0f, 0f, 0f, isListening = false)
        },
        "both" to {
            it.handleControllerInput(1f, 0f, 0f, 0f)
            it.cancelSticks()
            it.handleControllerInput(0f, 0f, 0f, 0f, isListening = false)
            it.handleControllerInput(1f, 0f, 0f, 0f, isListening = false)
        },
    )

    @Test
    fun afterABreakBothSticksWaitUntilBothAreInTheCenter() = runTest {
        for (mode in InputMode.entries) for ((name, takeBreak) in breaks) {
            val case = "$mode, $name"
            val delegate = RecordingDelegate(textBeforeCursor = "hi")
            val stateMachine = KeyboardStateMachine(delegate, this)
            stateMachine.setAutoCapitalizationEnabled(false)
            stateMachine.setInputMode(mode)
            takeBreak(stateMachine)

            // Space, Backspace, Enter and Shift, with the left stick still held
            for ((x, y) in listOf(1f to 0f, -1f to 0f, 0f to 1f, -0.7f to 0.7f)) {
                stateMachine.handleControllerInput(1f, 0f, x, y)
                assertTrue(stateMachine.areBothDialsAtHome(), case)
                advanceTimeBy(1000)
                runCurrent()
                stateMachine.handleControllerInput(1f, 0f, 0f, 0f)
            }
            // The sticks change places, so they are never in the center at the same time
            stateMachine.handleControllerInput(1f, 0f, 1f, 0f)
            stateMachine.handleControllerInput(0f, 0f, 1f, 0f)
            stateMachine.handleControllerInput(1f, 0f, 0f, 0f)
            assertEquals("hi", delegate.textBeforeCursor, case)
            assertEquals(emptyList(), delegate.inputActions, case)
            assertEquals(KeyboardMode.NORMAL, stateMachine.currentMode, case)

            // A stick in its dead zone is in the center
            stateMachine.handleControllerInput(0.1f, 0f, 0f, -0.1f)
            stateMachine.handleControllerInput(0f, -1f, 0f, 0f)
            stateMachine.handleControllerInput(0f, -1f, 0f, -1f)
            stateMachine.handleControllerInput(0f, -1f, 0f, 0f)
            centerSticks(stateMachine)
            assertEquals("hia", delegate.textBeforeCursor, case)
        }
    }

    @Test
    fun aBackspaceThatWasPushedWhileErickDidNotListenDeletesNothing() = runTest {
        val delegate = RecordingDelegate(textBeforeCursor = "abc")
        val stateMachine = KeyboardStateMachine(delegate, this)
        stateMachine.handleControllerInput(0f, 0f, -1f, 0f, isListening = false)
        stateMachine.handleControllerInput(0f, 0f, -1f, 0f)
        advanceTimeBy(3000)
        runCurrent()
        centerSticks(stateMachine)
        assertEquals("abc", delegate.textBeforeCursor)
    }

    @Test
    fun theFirstFlickAfterABreakWorksWhenBothSticksWereInTheCenter() = runTest {
        val delegate = RecordingDelegate()
        val stateMachine = KeyboardStateMachine(delegate, this)
        stateMachine.cancelSticks()
        stateMachine.handleControllerInput(0f, 0f, 1f, 0f)
        centerSticks(stateMachine)
        assertEquals(" ", delegate.textBeforeCursor)

        stateMachine.cancelSticks()
        stateMachine.handleControllerInput(1f, 0f, 1f, 0f, isListening = false)
        stateMachine.handleControllerInput(0f, 0f, 0f, 0f, isListening = false)
        assertEquals(" ", delegate.textBeforeCursor)
        stateMachine.handleControllerInput(0f, 0f, 1f, 0f)
        centerSticks(stateMachine)
        assertEquals("  ", delegate.textBeforeCursor)
    }

    @Test
    fun aFingerWorksWhileTheSticksWaitForTheCenter() = runTest {
        for ((name, takeBreak) in breaks) {
            val delegate = RecordingDelegate()
            val stateMachine = KeyboardStateMachine(delegate, this)
            stateMachine.setAutoCapitalizationEnabled(false)
            stateMachine.setGamerModeEnabled(true)
            takeBreak(stateMachine)
            stateMachine.handleControllerInput(1f, 0f, 0f, 0f)
            typeA(stateMachine)
            assertEquals("a", delegate.textBeforeCursor, name)

            stateMachine.toggleGamerWheel()
            stateMachine.handleControllerInput(1f, 0f, 0f, 1f)
            stateMachine.handleControllerInput(1f, 0f, 0f, 0f)
            assertEquals("Callouts", wheelLabels(stateMachine).first(), name)
            typePhrase(stateMachine, Direction.SE, Direction.N)
            assertEquals("a Need help", delegate.textBeforeCursor, name)

            centerSticks(stateMachine)
            pushStick(stateMachine, Direction.SE, isLeft = false)
            centerSticks(stateMachine)
            assertEquals("Need help", wheelLabels(stateMachine).first(), name)
        }
    }

    @Test
    fun lettersOfTheWheelChecksAutoCapitalize() = runTest {
        for ((phrase, expected) in listOf(Direction.N to KeyboardMode.SHIFTED, Direction.S to KeyboardMode.NORMAL)) {
            val delegate = RecordingDelegate(textBeforeCursor = "hi")
            val stateMachine = KeyboardStateMachine(delegate, this)
            stateMachine.refreshAutoCapitalization()
            stateMachine.setDialSectionMode(DialSectionMode.SIX_SECTION)
            stateMachine.setGamerModeEnabled(true)
            swipeSymbols(stateMachine)
            assertEquals(KeyboardMode.SYMBOLS, stateMachine.currentMode)

            // Reactions has "Nice!" at the top and "Yes" at the bottom
            stateMachine.toggleGamerWheel()
            typePhrase(stateMachine, Direction.S, phrase)
            typePhrase(stateMachine, Direction.NW, Direction.S)
            assertEquals(expected, stateMachine.currentMode, delegate.textBeforeCursor)
        }
    }

    @Test
    fun lettersOfTheWheelGoesToLettersAndTheButtonGoesToTheModeBefore() = runTest {
        val upLeft = -100f to -173.2f
        val upRight = 100f to -173.2f
        val cases = listOf(
            Triple(DialSectionMode.SIX_SECTION, listOf(upLeft), KeyboardMode.SYMBOLS),
            Triple(DialSectionMode.SIX_SECTION, listOf(upLeft, upRight), KeyboardMode.SYMBOLS_SHIFTED),
            Triple(DialSectionMode.SIX_SECTION, listOf(upRight), KeyboardMode.SHIFTED),
            Triple(DialSectionMode.EIGHT_SECTION, listOf(-100f to 100f), KeyboardMode.SHIFTED),
            Triple(DialSectionMode.EIGHT_SECTION, listOf(-100f to -100f), KeyboardMode.CAPS_LOCKED),
            // Only a custom layout has Symbols on 8 sections
            Triple(DialSectionMode.EIGHT_SECTION, listOf(0f to -100f), KeyboardMode.SYMBOLS),
        )
        val symbolsKey = mapOf(Direction.N to SingleSwipeBinding.Action(InputAction.TOGGLE_SYMBOLS))
        val customLayout = CustomLayout("custom", "Custom", emptyMap(), emptyMap(), symbolsKey, symbolsKey)
        for ((sections, swipes, modeBefore) in cases) {
            val stateMachine = KeyboardStateMachine(RecordingDelegate(), this)
            stateMachine.setAutoCapitalizationEnabled(false)
            stateMachine.setDialSectionMode(sections)
            stateMachine.setGamerModeEnabled(true)
            if (sections == DialSectionMode.EIGHT_SECTION && modeBefore == KeyboardMode.SYMBOLS) {
                stateMachine.setLayoutType(LayoutType.CUSTOM)
                stateMachine.activeCustomLayout = customLayout
            }
            swipes.forEach { (x, y) -> rightSwipe(stateMachine, x, y) }
            assertEquals(modeBefore, stateMachine.currentMode)

            stateMachine.toggleGamerWheel()
            stateMachine.toggleGamerWheel()
            assertEquals(modeBefore, stateMachine.currentMode)

            stateMachine.toggleGamerWheel()
            typePhrase(stateMachine, Direction.NW, Direction.S)
            val isSymbols = modeBefore == KeyboardMode.SYMBOLS || modeBefore == KeyboardMode.SYMBOLS_SHIFTED
            assertEquals(if (isSymbols) KeyboardMode.NORMAL else modeBefore, stateMachine.currentMode, "$sections")
        }
    }

    @Test
    fun aHeldFingerOrStickChoosesNothingOnAPageThatOpensUnderIt() = runTest {
        val delegate = RecordingDelegate()
        val stateMachine = gamerStateMachine(delegate)
        val (x, y) = wheelPosition(Direction.N)

        // One stick opens the page while the other one and a finger are held
        stateMachine.handleControllerInput(1f, 0f, 1f, 0f)
        stateMachine.handleControllerInput(0f, 0f, 1f, 0f)
        assertEquals("Need help", wheelLabels(stateMachine).first())
        assertEquals(Direction.NONE, stateMachine.getGamerWheel().highlighted)
        centerSticks(stateMachine)
        assertEquals("", delegate.textBeforeCursor)

        stateMachine.handleGamerTouch(x, y, GamerTouch.DOWN_OR_MOVE)
        stateMachine.handleControllerButton(ControllerButton.B)
        stateMachine.handleGamerTouch(x, y, GamerTouch.DOWN_OR_MOVE)
        assertEquals(Direction.NONE, stateMachine.getGamerWheel().highlighted)
        stateMachine.handleGamerTouch(x, y, GamerTouch.UP)
        assertEquals("Callouts", wheelLabels(stateMachine).first())

        flick(stateMachine, Direction.N)
        assertEquals("Enemy here", wheelLabels(stateMachine).first())
    }

    @Test
    fun controllerButtonsAreTakenOnlyInGamerMode() = runTest {
        val delegate = RecordingDelegate()
        val stateMachine = KeyboardStateMachine(delegate, this)
        fun takenButtons() = ControllerButton.entries.filter { stateMachine.handleControllerButton(it) }

        assertEquals(emptyList(), takenButtons())
        assertTrue(!stateMachine.isPanelOpen())

        stateMachine.setGamerModeEnabled(true)
        val otherButtons = ControllerButton.entries - ControllerButton.SELECT
        assertTrue(otherButtons.none { stateMachine.handleControllerButton(it) })
        assertEquals(emptyList(), delegate.inputActions)

        assertTrue(stateMachine.handleControllerButton(ControllerButton.SELECT))
        assertEquals(KeyboardMode.GAMER, stateMachine.currentMode)
        assertEquals(listOf(ControllerButton.A, ControllerButton.B, ControllerButton.SELECT), takenButtons())
        assertTrue(!stateMachine.isPanelOpen())
        assertEquals(listOf(InputAction.ENTER), delegate.inputActions)
    }

    @Test
    fun theBButtonGoesBackAndKeepsTheFirstPageOpen() = runTest {
        val delegate = RecordingDelegate()
        val stateMachine = gamerStateMachine(delegate)
        val firstPage = wheelLabels(stateMachine)
        flick(stateMachine, Direction.N)

        assertEquals(
            listOf(HapticType.MODE_CHANGES),
            delegate.hapticReportsOf { stateMachine.handleControllerButton(ControllerButton.B) },
        )
        assertEquals(firstPage, wheelLabels(stateMachine))
        assertEquals(emptyList(), delegate.hapticReportsOf { stateMachine.handleControllerButton(ControllerButton.B) })
        assertEquals(KeyboardMode.GAMER, stateMachine.currentMode)
        assertEquals(firstPage, wheelLabels(stateMachine))
    }

    @Test
    fun aScreenReaderChoosesAFieldWithOneCall() = runTest {
        val delegate = RecordingDelegate()
        val stateMachine = gamerStateMachine(delegate)
        stateMachine.chooseGamerField(Direction.E)
        stateMachine.chooseGamerField(Direction.NONE)
        assertEquals("Callouts", wheelLabels(stateMachine).first())

        stateMachine.chooseGamerField(Direction.SW)
        stateMachine.chooseGamerField(Direction.S)
        assertEquals("\uD83D\uDE02", delegate.textBeforeCursor)

        stateMachine.toggleGamerWheel()
        stateMachine.chooseGamerField(Direction.N)
        assertEquals("\uD83D\uDE02", delegate.textBeforeCursor)
    }

    @Test
    fun wordsOfAPhraseAreNotLearned() = runTest {
        val endings = mapOf<String, (KeyboardStateMachine) -> Unit>(
            "space on the wheel" to { typePhrase(it, Direction.NW, Direction.SE) },
            "another phrase" to { typePhrase(it, Direction.SE, Direction.NE) },
            "the A button" to { it.handleControllerButton(ControllerButton.A) },
            "space on the dials" to { it.toggleGamerWheel(); swipeSpace(it) },
        )
        for ((name, end) in endings) for (sendAtOnce in listOf(false, true)) for (answers in listOf(false, true)) {
            val delegate = RecordingDelegate().apply { answersWordReads = answers }
            val stateMachine = gamerStateMachine(delegate)
            stateMachine.setSendAtOnceEnabled(sendAtOnce)
            typePhrase(stateMachine, Direction.SE, Direction.N)
            end(stateMachine)
            assertEquals(emptyList(), learnedWords(delegate), "$name, send at once: $sendAtOnce, answers: $answers")
        }
    }

    @Test
    fun aPhraseEndsTheTypedWordLikeAnEmoji() = runTest {
        // The second phrase ends with the word that the user typed
        for (phrase in listOf("Need help", "Say hello")) {
            val delegate = RecordingDelegate()
            val stateMachine = KeyboardStateMachine(delegate, this)
            stateMachine.setAutoCapitalizationEnabled(false)
            stateMachine.setGamerModeEnabled(true)
            stateMachine.setGamerPhrases(
                GamerPhrases.change("", KeyboardLanguage.ENGLISH, GamerPhraseGroup.REQUESTS, 0, phrase)
            )
            typeHello(stateMachine)
            stateMachine.toggleGamerWheel()
            typePhrase(stateMachine, Direction.SE, Direction.N)
            assertEquals("hello $phrase", delegate.textBeforeCursor)
            assertEquals(phrase.substringAfter(' '), stateMachine.getCurrentWordBuffer())

            typePhrase(stateMachine, Direction.NW, Direction.SE)
            stateMachine.toggleGamerWheel()
            typeA(stateMachine)
            swipeSpace(stateMachine)
            assertEquals(listOf("a"), learnedWords(delegate), phrase)
        }
    }

    @Test
    fun aWordTypedOnTheDialsIsStillLearnedAtASpaceOfTheWheel() = runTest {
        val delegate = RecordingDelegate()
        val stateMachine = KeyboardStateMachine(delegate, this)
        stateMachine.setAutoCapitalizationEnabled(false)
        stateMachine.setGamerModeEnabled(true)
        typeHello(stateMachine)
        stateMachine.toggleGamerWheel()
        typePhrase(stateMachine, Direction.NW, Direction.SE)

        assertEquals("hello ", delegate.textBeforeCursor)
        assertEquals(listOf("hello"), learnedWords(delegate))
    }

    @Test
    fun aPhraseUpdatesAutoCapitalizationBehindTheWheel() = runTest {
        val delegate = RecordingDelegate()
        val stateMachine = gamerStateMachine(delegate)
        typePhrase(stateMachine, Direction.SE, Direction.N)
        stateMachine.toggleGamerWheel()
        assertEquals(KeyboardMode.NORMAL, stateMachine.currentMode)

        stateMachine.toggleGamerWheel()
        stateMachine.handleControllerButton(ControllerButton.A)
        stateMachine.toggleGamerWheel()
        assertEquals(KeyboardMode.SHIFTED, stateMachine.currentMode)
    }

    @Test
    fun aSpaceOfTheWheelStartsNoDoubleSpacePeriod() = runTest {
        val delegate = RecordingDelegate(textBeforeCursor = "hi")
        val stateMachine = gamerStateMachine(delegate)
        typePhrase(stateMachine, Direction.NW, Direction.SE)
        stateMachine.toggleGamerWheel()
        swipeSpace(stateMachine)
        assertEquals("hi  ", delegate.textBeforeCursor)
    }

    /** With gamer mode on and the wheel open. */
    private fun TestScope.gamerStateMachine(delegate: RecordingDelegate): KeyboardStateMachine =
        KeyboardStateMachine(delegate, this).apply {
            setGamerModeEnabled(true)
            toggleGamerWheel()
        }

    private fun wheelLabels(stateMachine: KeyboardStateMachine): List<String> =
        stateMachine.getGamerWheel().fields.map { it.label }

    private fun typePhrase(stateMachine: KeyboardStateMachine, group: Direction, phrase: Direction) {
        flick(stateMachine, group)
        flick(stateMachine, phrase)
    }

    private fun flick(stateMachine: KeyboardStateMachine, direction: Direction) {
        val (x, y) = wheelPosition(direction)
        stateMachine.handleGamerTouch(x, y, GamerTouch.DOWN_OR_MOVE)
        stateMachine.handleGamerTouch(x, y, GamerTouch.UP)
    }

    private fun pushStick(stateMachine: KeyboardStateMachine, direction: Direction, isLeft: Boolean) {
        val (x, y) = wheelPosition(direction).let { (x, y) -> x / 100f to y / 100f }
        if (isLeft) stateMachine.handleControllerInput(x, y, 0f, 0f) else stateMachine.handleControllerInput(0f, 0f, x, y)
    }

    private fun centerSticks(stateMachine: KeyboardStateMachine) = stateMachine.handleControllerInput(0f, 0f, 0f, 0f)

    /** One report of a controller. The letter stick is the right one in left-handed mode. */
    private fun moveSticks(
        stateMachine: KeyboardStateMachine,
        leftHanded: Boolean,
        letter: Direction = Direction.NONE,
        action: Direction = Direction.NONE
    ) {
        val (leftX, leftY) = stickPosition(if (leftHanded) action else letter)
        val (rightX, rightY) = stickPosition(if (leftHanded) letter else action)
        stateMachine.handleControllerInput(leftX, leftY, rightX, rightY)
    }

    private fun stickPosition(direction: Direction): Pair<Float, Float> = when (direction) {
        Direction.N -> 0f to -1f
        Direction.E -> 1f to 0f
        Direction.W -> -1f to 0f
        else -> 0f to 0f
    }

    private fun runForEachModeAndHand(
        test: TestScope.(RecordingDelegate, KeyboardStateMachine, leftHanded: Boolean, case: String) -> Unit
    ) = runTest {
        for (inputMode in InputMode.entries) for (leftHanded in listOf(false, true)) {
            val delegate = RecordingDelegate(textBeforeCursor = "x")
            val stateMachine = KeyboardStateMachine(delegate, this)
            stateMachine.setInputMode(inputMode)
            stateMachine.setLeftHandedMode(leftHanded)
            test(delegate, stateMachine, leftHanded, "$inputMode, left-handed: $leftHanded")
        }
    }

    /** The middle of a field, 100 from the center. */
    private fun wheelPosition(direction: Direction): Pair<Float, Float> = when (direction) {
        Direction.N -> -50f to -86.6f
        Direction.NE -> 50f to -86.6f
        Direction.SE -> 100f to 0f
        Direction.S -> 50f to 86.6f
        Direction.SW -> -50f to 86.6f
        else -> -100f to 0f
    }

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
        var typedSuggestions = emptyList<Suggestion>()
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

        override fun onSuggestionsUpdated(suggestions: List<Suggestion>) {
            typedSuggestions = suggestions
            suggestionsSnapshots += suggestions.map { it.text }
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
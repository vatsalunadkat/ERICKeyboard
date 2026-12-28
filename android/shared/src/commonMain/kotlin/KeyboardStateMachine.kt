package com.vatoo.erick.shared

import kotlinx.coroutines.*
import kotlin.math.hypot
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.TimeMark
import kotlin.time.TimeSource

class KeyboardStateMachine(
    private val delegate: KeyboardActionDelegate,
    private val coroutineScope: CoroutineScope, // Lifecycle-bound scope provided by Android/iOS
    private val timeSource: TimeSource = TimeSource.Monotonic
) {
    private val processor = KeyboardLogic()
    private var currentLanguage = KeyboardLanguage.ENGLISH
    private var currentPredictionDomain = PredictionDomain.GENERAL
    private var predictionProfilesByLanguage = mutableMapOf<KeyboardLanguage, String>()
    // The stored text of all profiles when this keyboard last read or saved it
    private var lastStoredProfiles = ""
    private var predictor = WordPredictionEngine.createWithDefaultDictionary(currentLanguage)
    private var blockedWords = emptySet<String>()
    private val DEADZONE_RADIUS = 40f
    private var controllerDeadZone = 0.25f
    private var controllerYAxisMultiplier = 1f

    // Word buffer: tracks the current word being typed
    private val wordBuffer = StringBuilder()
    // True while the word buffer has digits from the number pad, or may have. They can be a PIN, so the word is never learned.
    private var wordHasNumpadDigits = false
    // True when the user typed into the word buffer. Without that, its word only comes from the text, and is never learned.
    private var isWordTyped = false
    // The word of an accepted suggestion while no space follows it: the text has it, but the word buffer is empty
    private var acceptedWord = ""
    // Tracks the last completed word for next-word prediction
    private var lastCompletedWord = ""
    // False when the last completed word only came from the text: it gives suggestions, but starts no learned pair
    private var isLastWordTyped = false
    // True in a password or another field that must not be remembered: the word buffer stays empty
    var isPrivateField = false
        private set
    // False in a field that may hold a secret, but where suggestions still help
    private var fieldAllowsLearning = true
    /** Whether the keyboard may remember what the user types in this field. */
    val isLearningAllowed: Boolean get() = fieldAllowsLearning && !isPrivateField
    // The user deleted this word of this language while the word buffer held it
    private var deletedTypedWord: Pair<KeyboardLanguage, String>? = null
    // Whether current suggestions are next-word predictions (buffer empty)
    var isNextWordMode: Boolean = false
        private set

    // What the platform shows now
    private var shownSuggestions: List<Suggestion> = emptyList()
    // The words on the bar, before they get their capitals
    private var suggestedWords: List<String> = emptyList()
    /** The texts of the current suggestions. The platform gets them with their types in onSuggestionsUpdated. */
    val currentSuggestions: List<String> get() = shownSuggestions.map { it.text }

    // Core state
    private var leftActiveDir = Direction.NONE
    private var rightActiveDir = Direction.NONE
    private var leftActiveSource: InputSource? = null
    private var rightActiveSource: InputSource? = null
    private var leftTouchDir = Direction.NONE
    private var rightTouchDir = Direction.NONE
    private var leftControllerDir = Direction.NONE
    private var rightControllerDir = Direction.NONE

    /** The sides with a finger that was held when the dial mode changed. It counts again after its release. */
    private val touchesWaitForRelease = mutableSetOf<Boolean>()
    var currentMode = KeyboardMode.NORMAL
        private set(value) {
            if (field != value) {
                field = value
                delegate.onModeChanged(value)
                updateCapitals()
            }
        }
    private var autoCapitalizationEnabled = true
    private var autoShiftActive = false
    private var autoShiftSuppressedContext: String? = null
    private var doubleSpacePeriodEnabled = true
    // The last committed text and when, for double-tap shortcuts; any other input clears it
    private var lastCommit: TimedCommit? = null
    var currentLayoutType = LayoutType.LOGICAL
        private set
    var currentPaletteType = ColorPaletteType.DEFAULT
        private set
    var leftHandedMode = false
        private set
    var activeCustomLayout: CustomLayout? = null
    private var isChordExecuted = false
    // One-Handed: the group that already typed its letter, until the letter dial leaves it
    private var typedGroup = Direction.NONE

    // Symbols mode: remembers the mode before entering symbols
    private var preSymbolsMode = KeyboardMode.NORMAL
        set(value) {
            field = value
            updateCapitals()
        }
    private var hadAutoShiftBeforeSymbols = false

    // The mode of the dials before a panel (the emoji panel, the number pad or the wheel) took their place
    private var lastDialMode = KeyboardMode.NORMAL
    // The mode of the dials, also while a panel is open
    private var dialMode: KeyboardMode
        get() = if (isPanelOpen()) lastDialMode else currentMode
        set(value) {
            if (isPanelOpen()) lastDialMode = value else currentMode = value
        }

    // Input mode
    var inputMode = InputMode.INSTANT
        private set

    // Assisted mode: locked left direction
    var lockedLeftDir = Direction.NONE
        private set

    /** The group of the letter dial that a chord uses now: the held one, or the locked one in One-Handed mode. */
    val letterDirection: Direction
        get() = if (leftActiveDir == Direction.NONE && inputMode == InputMode.ASSISTED) lockedLeftDir else leftActiveDir

    /** Where the action dial is held, by touch or by a controller. */
    val actionDirection: Direction get() = rightActiveDir

    /** The place of the active character in the preview: none while Steady Type or One-Handed waits for both dials to go home. */
    val activeCharacterDirection: Direction get() = if (isChordExecuted) Direction.NONE else rightActiveDir

    // Accelerating backspace state
    private var backspaceRepeatJob: Job? = null
    private var backspaceHoldFired = false  // true if hold-repeat already deleted chars

    /** True while a controller stick, and not a touch, holds the backspace that is deleting now. */
    val isBackspaceHeldByController: Boolean
        get() = backspaceHoldFired && rightActiveSource == InputSource.CONTROLLER

    // Controller sticks, at the last event
    private var isAnyStickOutOfCenter = false
    private var sticksWaitForCenter = false

    // Gamer mode
    private var gamerModeEnabled = false
    private var sendAtOnce = false
    private var changedPhrases = emptyMap<String, String>()
    private var gamerPage = GamerPage.START
    private val wheelPointers = WheelPointers()

    // Below every property: Kotlin/Native sets them in order, and updateSuggestions() crashes on one that is still null
    init {
        processor.activeLanguage = currentLanguage
        loadPredictionProfiles(delegate.loadPredictionProfile())
        // Show default suggestions when keyboard first opens
        updateSuggestions()
    }

    // Receives touch updates from the native platform
    fun handleTouch(x: Float, y: Float, isLeft: Boolean, actionDownOrMove: Boolean, actionUp: Boolean) {
        if (isPanelOpen()) {
            return
        }

        val effectiveIsLeft = getEffectiveSide(isLeft)

        if (effectiveIsLeft in touchesWaitForRelease) {
            if (actionUp) touchesWaitForRelease -= effectiveIsLeft
            return
        }

        val distance = hypot(x.toDouble(), y.toDouble()).toFloat()
        val currentDir = if (distance > DEADZONE_RADIUS) {
            processor.getDirectionFromXY(x, y)
        } else {
            Direction.NONE
        }

        if (actionDownOrMove) {
            updateDirectionalState(InputSource.TOUCH, effectiveIsLeft, currentDir)
        } else if (actionUp) {
            releaseDirectionalState(InputSource.TOUCH, effectiveIsLeft)
        }
    }

    /** Ends a touch without typing: for one that the system cancels, or a keyboard that closes. */
    fun cancelTouch(isLeft: Boolean) {
        val effectiveIsLeft = getEffectiveSide(isLeft)
        touchesWaitForRelease -= effectiveIsLeft
        // On iOS a cancel also follows each normal release: it must not stop a backspace that the other dial holds
        if (getSourceDirection(InputSource.TOUCH, effectiveIsLeft) != Direction.NONE) cancelBackspaceRepeat()
        clearSourceDirection(InputSource.TOUCH, effectiveIsLeft)
    }

    /**
     * Ends both sticks without a choice and without typing: for a controller that goes away, a keyboard that the
     * user does not see, or a change of the dial mode. When a stick is out of the center now, both do nothing until both are in the center at the
     * same time: the other stick alone would type a space, delete or press Enter.
     */
    fun cancelSticks() {
        sticksWaitForCenter = isAnyStickOutOfCenter
        wheelPointers.release(WheelPointer.LEFT_STICK)
        wheelPointers.release(WheelPointer.RIGHT_STICK)
        for (isLeft in listOf(true, false)) {
            if (getSourceDirection(InputSource.CONTROLLER, isLeft) != Direction.NONE) cancelBackspaceRepeat()
            clearSourceDirection(InputSource.CONTROLLER, isLeft)
        }
    }

    fun setControllerDeadZone(deadZone: Float) {
        controllerDeadZone = deadZone.coerceIn(0f, 1f)
    }

    fun setControllerYAxisInverted(inverted: Boolean) {
        controllerYAxisMultiplier = if (inverted) -1f else 1f
    }

    /**
     * [isListening] is false while the user does not see the keyboard. ERICK then only remembers whether a stick is out
     * of the center, because such a stick must not act when the keyboard comes back: see [cancelSticks].
     */
    fun handleControllerInput(
        leftX: Float,
        leftY: Float,
        rightX: Float,
        rightY: Float,
        isListening: Boolean = true
    ) {
        val left = normalizeControllerStick(leftX, leftY)
        val right = normalizeControllerStick(rightX, rightY)
        isAnyStickOutOfCenter = left.isActive || right.isActive
        if (!isAnyStickOutOfCenter) sticksWaitForCenter = false
        if (!isListening) return cancelSticks()
        if (sticksWaitForCenter) return
        // One report can move both sticks. The action stick goes first when it comes back: with the group of a letter stick
        // that comes back too it types the letter, and it takes no group from one that only goes out now.
        val action = if (leftHandedMode) left else right
        val letter = if (leftHandedMode) right else left
        if (!action.isActive) processControllerStick(action, isLeft = leftHandedMode)
        processControllerStick(letter, isLeft = !leftHandedMode)
        if (action.isActive) processControllerStick(action, isLeft = leftHandedMode)
    }

    /**
     * Returns whether ERICK used the button. When it is false, the platform gives the button to the app.
     * The platform calls this once for each press, and only while the keyboard is visible.
     */
    fun handleControllerButton(button: ControllerButton): Boolean {
        if (!gamerModeEnabled) return false
        if (button == ControllerButton.SELECT) {
            toggleGamerWheel()
            return true
        }
        if (currentMode != KeyboardMode.GAMER) return false
        when (button) {
            ControllerButton.A -> pressWheelKey(InputAction.ENTER)
            ControllerButton.B -> if (gamerPage != GamerPage.START) openGamerPage(GamerPage.START)
            else -> return false
        }
        return true
    }

    fun setLayoutType(layout: LayoutType) {
        currentLayoutType = layout
    }

    fun setColorPalette(palette: ColorPaletteType) {
        currentPaletteType = palette
    }

    fun setLeftHandedMode(enabled: Boolean) {
        leftHandedMode = enabled
    }

    fun setDialSectionMode(mode: DialSectionMode) {
        if (mode != processor.dialSectionMode) endInputOfTheOldDial()
        processor.dialSectionMode = mode
        // If switching from 6-section to 8-section while in symbols mode, exit symbols
        if (mode == DialSectionMode.EIGHT_SECTION &&
            (dialMode == KeyboardMode.SYMBOLS || dialMode == KeyboardMode.SYMBOLS_SHIFTED)) {
            dialMode = KeyboardMode.NORMAL
        }
    }

    /** A locked group and whatever is held belong to the old dial: they end without typing. */
    private fun endInputOfTheOldDial() {
        cancelSticks()
        for (isLeft in listOf(true, false)) {
            if (getSourceDirection(InputSource.TOUCH, isLeft) == Direction.NONE) continue
            touchesWaitForRelease += isLeft
            cancelBackspaceRepeat()
            clearSourceDirection(InputSource.TOUCH, isLeft)
        }
        lockedLeftDir = Direction.NONE
    }

    fun toggleEmojiPanel() = togglePanel(KeyboardMode.EMOJI)

    fun toggleNumpad() = togglePanel(KeyboardMode.NUMPAD)

    /** Opens or closes the wheel. It does nothing while gamer mode is off. */
    fun toggleGamerWheel() {
        if (gamerModeEnabled) togglePanel(KeyboardMode.GAMER)
    }

    /** Whether the emoji panel, the number pad or the wheel is in the place of the dials. */
    fun isPanelOpen(): Boolean =
        currentMode == KeyboardMode.EMOJI || currentMode == KeyboardMode.NUMPAD || currentMode == KeyboardMode.GAMER

    private fun togglePanel(panel: KeyboardMode) {
        // The number pad can close while its backspace is still held
        cancelNumpadBackspace()
        // Before the mode changes, because the platform then reads the wheel
        if (panel == KeyboardMode.GAMER || currentMode == KeyboardMode.GAMER) resetWheel()
        if (currentMode == panel) {
            closePanel()
        } else {
            if (!isPanelOpen()) lastDialMode = currentMode
            clearTransientInputState()
            currentMode = panel
            suppressSuggestions()
        }
        delegate.onHapticFeedback(HapticType.MODE_CHANGES)
    }

    private fun closePanel() {
        currentMode = lastDialMode
        updateSuggestions()
    }

    // --- Number Pad ---

    /** Handles every key but Backspace, which has a press and a release. The panel itself shows the other page. */
    fun commitNumpadKey(key: NumpadKey) {
        if (currentMode != KeyboardMode.NUMPAD) return
        // Not recorded as the last commit: two quick spaces on the pad stay two spaces
        lastCommit = null
        when (key.action) {
            null -> {
                if (key.label.any { it.isDigit() }) wordHasNumpadDigits = true
                delegate.commitText(key.label)
                onTextCommitted(key.label)
                updateAutoCapitalizationAfterTextCommit()
            }
            NumpadAction.SPACE -> {
                delegate.sendInputAction(InputAction.SPACE)
                onWordBoundary()
                updateAutoCapitalizationAfterBoundaryAction(InputAction.SPACE)
            }
            NumpadAction.CHANGE_PAGE -> delegate.onHapticFeedback(HapticType.MODE_CHANGES)
            NumpadAction.BACKSPACE -> { /* see pressNumpadBackspace */ }
        }
    }

    fun pressNumpadBackspace() {
        if (currentMode != KeyboardMode.NUMPAD || backspaceRepeatJob != null) return
        lastCommit = null
        startBackspaceRepeat()
    }

    /** Stops the repeat and deletes nothing more: for a touch that the system cancels, or a pad that closes. */
    fun cancelNumpadBackspace() {
        if (currentMode != KeyboardMode.NUMPAD || backspaceRepeatJob == null) return
        cancelBackspaceRepeat()
        refreshAutoCapitalization()
    }

    /** Deletes one character after a short tap. A hold has already deleted, so its release only stops it. */
    fun releaseNumpadBackspace() {
        if (currentMode != KeyboardMode.NUMPAD || backspaceRepeatJob == null) return
        val wasHold = backspaceHoldFired
        cancelBackspaceRepeat()
        if (!wasHold) {
            sendDeletion(InputAction.BACKSPACE, HapticType.UTILITY_KEYS)
            onBackspace()
        }
        refreshAutoCapitalization()
    }

    // --- Gamer Mode ---

    fun setGamerModeEnabled(enabled: Boolean) {
        gamerModeEnabled = enabled
        if (!enabled) closeGamerWheel()
    }

    /** Closes an open wheel. Unlike a toggle, this gives no vibration, because the user did not ask for it. */
    fun closeGamerWheel() {
        if (currentMode != KeyboardMode.GAMER) return
        resetWheel()
        closePanel()
    }

    /** Whether Enter follows each phrase. */
    fun setSendAtOnceEnabled(enabled: Boolean) {
        sendAtOnce = enabled
    }

    /** [stored] is the text that [GamerPhrases.change] returned, or an empty text. */
    fun setGamerPhrases(stored: String) {
        changedPhrases = GamerPhrases.readChanges(stored)
    }

    /**
     * What the wheel shows now. The platform reads it after each input for the wheel, in
     * [KeyboardActionDelegate.onModeChanged], and after a change of the language or the phrases.
     */
    fun getGamerWheel(): GamerWheelState =
        GamerWheelState(GamerWheel.fields(gamerPage, currentLanguage, changedPhrases), wheelPointers.highlighted)

    /** [x] and [y] start at the center of the wheel, in dp on Android and in points on iOS. Only a move reads them. */
    fun handleGamerTouch(x: Float, y: Float, touch: GamerTouch) {
        if (currentMode != KeyboardMode.GAMER) return
        when (touch) {
            GamerTouch.DOWN_OR_MOVE -> {
                val isInCenter = hypot(x.toDouble(), y.toDouble()) <= DEADZONE_RADIUS
                wheelPointers.move(WheelPointer.TOUCH, if (isInCenter) Direction.NONE else GamerWheel.directionAt(x, y))
            }
            GamerTouch.UP -> chooseGamerField(wheelPointers.release(WheelPointer.TOUCH))
            GamerTouch.CANCEL -> wheelPointers.release(WheelPointer.TOUCH)
        }
    }

    /** Chooses a field of the current page. Screen readers call this directly. */
    fun chooseGamerField(direction: Direction) {
        if (currentMode != KeyboardMode.GAMER) return
        val field = getGamerWheel().fields.firstOrNull { it.direction == direction } ?: return
        when (field.action) {
            GamerAction.OPEN_PAGE -> openGamerPage(field.opens ?: GamerPage.START)
            GamerAction.TYPE_PHRASE -> typePhrase(field.label)
            GamerAction.ENTER -> pressWheelKey(InputAction.ENTER)
            GamerAction.SPACE -> pressWheelKey(InputAction.SPACE)
            GamerAction.BACKSPACE -> {
                lastCommit = null
                sendDeletion(InputAction.BACKSPACE, HapticType.UTILITY_KEYS)
                onBackspace()
                refreshAutoCapitalization()
            }
            GamerAction.LETTERS -> {
                // The button in the top bar goes back to the mode before, but this field promises letters
                if (lastDialMode == KeyboardMode.SYMBOLS || lastDialMode == KeyboardMode.SYMBOLS_SHIFTED) {
                    lastDialMode = KeyboardMode.NORMAL
                    // The phrases may have changed the text, so check the automatic Shift again
                    refreshAutoCapitalization()
                }
                toggleGamerWheel()
            }
            GamerAction.NUMBERS -> toggleNumpad()
        }
    }

    private fun openGamerPage(page: GamerPage) {
        showGamerPage(page)
        delegate.onHapticFeedback(HapticType.MODE_CHANGES)
    }

    private fun showGamerPage(page: GamerPage) {
        gamerPage = page
        wheelPointers.ignoreHeld()
    }

    /** For a wheel that opens or closes: a stick that is pushed now chooses and types nothing until it is released. */
    private fun resetWheel() {
        wheelPointers.release(WheelPointer.TOUCH)
        showGamerPage(GamerPage.START)
    }

    private fun typePhrase(phrase: String) {
        val textBefore = delegate.getTextBeforeCursor(1)
        val space = if (textBefore.isEmpty() || textBefore.last().isWhitespace()) "" else " "
        lastCommit = null
        delegate.commitText(space + phrase)
        // As after an emoji: the word before the phrase and the words in it are not learned
        startAtAnotherWord()
        updateAutoCapitalizationAfterTextCommit()
        showGamerPage(GamerPage.START)
        if (sendAtOnce) pressWheelKey(InputAction.ENTER)
    }

    /** Enter or Space. As on the number pad, a space does not count for the double-space period. */
    private fun pressWheelKey(action: InputAction) {
        lastCommit = null
        delegate.sendInputAction(action)
        onWordBoundary()
        updateAutoCapitalizationAfterBoundaryAction(action)
    }

    fun getDialSectionMode(): DialSectionMode = processor.dialSectionMode

    fun isSymbolsMode(): Boolean = currentMode == KeyboardMode.SYMBOLS || currentMode == KeyboardMode.SYMBOLS_SHIFTED

    fun setInputMode(mode: InputMode) {
        inputMode = mode
        lockedLeftDir = Direction.NONE
        isChordExecuted = false
        typedGroup = Direction.NONE
    }

    fun setPredictionDomain(domain: PredictionDomain) {
        currentPredictionDomain = domain
        predictor.setPredictionDomain(domain)
        updateSuggestions()
    }

    /** Words that no suggestion shows, in any language. The platform stores the list and passes it here. */
    fun setBlockedWords(words: Set<String>) {
        blockedWords = words
        predictor.setBlockedWords(words)
        updateSuggestions()
    }

    /**
     * Uses the stored profiles when the user changed them outside this keyboard, for example on the Learned Words screen.
     * The platform calls this when the keyboard opens.
     */
    fun refreshPredictionProfile() {
        val typedWord = normalizeWord(wordBuffer.toString())
        val wasLearned = predictor.hasLearned(typedWord)
        if (!reloadChangedPredictionProfiles()) return

        if (wasLearned && !predictor.hasLearned(typedWord)) {
            // The buffer stays, because the text field may still hold the word
            deletedTypedWord = currentLanguage to typedWord
        }
        updateSuggestions()
    }

    /**
     * In a private field, such as a password, the keyboard learns nothing and shows no suggestions.
     * The platform calls this when the field changes, before any other call that reads the field.
     */
    fun setPrivateField(isPrivate: Boolean) {
        if (isPrivateField == isPrivate) return

        isPrivateField = isPrivate
        // No text goes from one field into the learned words of the next
        lastCompletedWord = ""
        deletedTypedWord = null
        clearWordBuffer()
        updateSuggestions()
    }

    /**
     * In a field that may hold a secret, the keyboard learns nothing but still shows suggestions.
     * The platform calls this when the field changes, before the user can type in it.
     */
    fun setFieldAllowsLearning(allowsLearning: Boolean) {
        if (fieldAllowsLearning == allowsLearning) return

        fieldAllowsLearning = allowsLearning
        // No text goes from one field into the learned words of the next
        startAtAnotherWord()
    }

    /**
     * Uses the word before the cursor when the text or the cursor changed without this class.
     * Android calls this after each change; iOS after a change that it reports, after an emoji and after a deletion.
     */
    fun refreshCurrentWord() {
        if (isPrivateField) return
        val word = readCurrentWord() ?: return
        if (word == wordBuffer.toString().ifEmpty { acceptedWord }) {
            // An Enter that reaches the text late, or an app that empties the field, starts a sentence
            if (word.isEmpty() && isNextWordMode && predictNextWords() != suggestedWords) updateSuggestions()
            return
        }

        // While the user deletes, the word before this one still counts, also when nothing is left of this one
        if (backspaceHoldFired) {
            syncWordBufferFromEditor()
        } else {
            startAtAnotherWord()
        }
    }

    /**
     * The platform calls this when another field starts, after [setPrivateField] and before [refreshAutoCapitalization]:
     * no word and no Shift of the user goes from one field to the next. Caps Lock and Symbols stay.
     */
    fun startNewField() {
        startAtAnotherWord()
        endShiftOfTheUser()
    }

    /** Also forgets that the user turned an automatic Shift off. */
    private fun endShiftOfTheUser() {
        autoShiftSuppressedContext = null
        if (dialMode == KeyboardMode.SHIFTED && !autoShiftActive) dialMode = KeyboardMode.NORMAL
        if (dialMode == KeyboardMode.SYMBOLS_SHIFTED) dialMode = KeyboardMode.SYMBOLS
        if (preSymbolsMode != KeyboardMode.CAPS_LOCKED) {
            // Back from Symbols, the text of the new field decides
            preSymbolsMode = KeyboardMode.NORMAL
            hadAutoShiftBeforeSymbols = true
        }
    }

    /**
     * The word buffer is from another field, so the next accepted suggestion deletes nothing and makes no pair.
     * Unlike [startNewField], this does not take the word before the cursor.
     */
    fun forgetCurrentWord() {
        lastCompletedWord = ""
        deletedTypedWord = null
        clearWordBuffer()
    }

    fun setAutoCapitalizationEnabled(enabled: Boolean) {
        autoCapitalizationEnabled = enabled
        autoShiftSuppressedContext = null
        if (!enabled && autoShiftActive && dialMode == KeyboardMode.SHIFTED) {
            dialMode = KeyboardMode.NORMAL
        }
        autoShiftActive = false
        if (enabled) {
            refreshAutoCapitalization()
        }
    }

    fun setDoubleSpacePeriodEnabled(enabled: Boolean) {
        doubleSpacePeriodEnabled = enabled
    }

    fun refreshAutoCapitalization() {
        updateAutoCapitalizationFromContext(
            delegate.getTextBeforeCursor(AUTO_CAPITALIZATION_CONTEXT_LIMIT),
            allowTerminalPunctuation = true
        )
    }

    fun setKeyboardLanguage(language: KeyboardLanguage) {
        if (currentLanguage == language) return

        reloadChangedPredictionProfiles()
        predictionProfilesByLanguage[currentLanguage] = predictor.exportLearnedProfile()
        currentLanguage = language
        processor.activeLanguage = language
        predictor = createPredictor()
        lastCompletedWord = ""
        persistPredictionProfiles()
        syncWordBufferFromEditor()
    }

    fun getKeyboardLanguage(): KeyboardLanguage = currentLanguage

    fun getCurrentPalette(): List<ColorEntry> {
        return ColorPalettes.getPalette(currentPaletteType)
    }

    // Returns the live preview character for UI rendering
    fun getPreviewText(): String {
        if (isPanelOpen()) {
            return ""
        }

        return processor.getChordResult(letterDirection, activeCharacterDirection, currentMode, currentLayoutType, activeCustomLayout)
    }

    fun getCharactersForDirection(dir: Direction): List<String> {
        if (isPanelOpen()) {
            return emptyList()
        }

        return processor.getCharactersForDirection(dir, currentMode, currentLayoutType, activeCustomLayout)
    }

    fun getCharactersAtPosition(rightDir: Direction): List<Pair<Direction, String>> {
        if (isPanelOpen()) {
            return emptyList()
        }

        return processor.getCharactersAtPosition(rightDir, currentMode, currentLayoutType, activeCustomLayout)
    }

    fun getDirections(): List<Direction> {
        return processor.getDirections()
    }

    fun getPreviewDirections(): List<Direction> {
        return processor.getPreviewDirections()
    }

    private fun normalizeControllerStick(x: Float, y: Float): ControllerStickInput {
        val snapshot = ControllerInputProcessor.resolveStick(
            x = x,
            y = y,
            deadZone = controllerDeadZone,
            invertY = controllerYAxisMultiplier < 0f,
            dialSectionMode = getDialSectionMode()
        )

        if (!snapshot.isActive) {
            return ControllerStickInput(0f, 0f, false)
        }

        return ControllerStickInput(
            x = snapshot.directionSpaceX,
            y = snapshot.directionSpaceY,
            isActive = true
        )
    }

    private fun processControllerStick(input: ControllerStickInput, isLeft: Boolean) {
        val pointer = if (isLeft) WheelPointer.LEFT_STICK else WheelPointer.RIGHT_STICK
        var chosen = Direction.NONE
        if (input.isActive) {
            wheelPointers.move(pointer, GamerWheel.directionAt(input.x, input.y))
        } else {
            chosen = wheelPointers.release(pointer)
        }
        if (currentMode == KeyboardMode.GAMER) return chooseGamerField(chosen)
        if (isPanelOpen() || wheelPointers.isIgnored(pointer)) return

        val effectiveIsLeft = getEffectiveSide(isLeft)
        when {
            input.isActive -> updateDirectionalState(
                source = InputSource.CONTROLLER,
                isLeft = effectiveIsLeft,
                dir = processor.getDirectionFromXY(input.x, input.y)
            )
            getSourceDirection(InputSource.CONTROLLER, effectiveIsLeft) != Direction.NONE ->
                releaseDirectionalState(InputSource.CONTROLLER, effectiveIsLeft)
        }
    }

    private fun updateDirectionalState(source: InputSource, isLeft: Boolean, dir: Direction) {
        setSourceDirection(source, isLeft, dir)
        recomputeActiveDirections()
        checkBackspaceHold()
    }

    private fun releaseDirectionalState(source: InputSource, isLeft: Boolean) {
        val sourceDir = getSourceDirection(source, isLeft)
        val wasEffectiveSource = getEffectiveSource(isLeft) == source
        val leftDirBeforeRelease = leftActiveDir
        val rightDirBeforeRelease = rightActiveDir

        // Cancel any active backspace repeat
        val wasBackspaceHold = backspaceHoldFired
        cancelBackspaceRepeat()

        if (sourceDir != Direction.NONE && wasEffectiveSource) {
            when (inputMode) {
                InputMode.INSTANT -> handleInstantRelease(isLeft, leftDirBeforeRelease, rightDirBeforeRelease, wasBackspaceHold)
                InputMode.CONFIRM -> handleConfirmRelease(isLeft, leftDirBeforeRelease, rightDirBeforeRelease, wasBackspaceHold)
                InputMode.ASSISTED -> handleAssistedRelease(isLeft, leftDirBeforeRelease, rightDirBeforeRelease, wasBackspaceHold)
            }
        }

        clearSourceDirection(source, isLeft)
    }

    private fun clearSourceDirection(source: InputSource, isLeft: Boolean) {
        setSourceDirection(source, isLeft, Direction.NONE)
        recomputeActiveDirections()

        if (leftActiveDir == Direction.NONE && rightActiveDir == Direction.NONE) {
            isChordExecuted = false
        }
    }

    private fun handleInstantRelease(isLeft: Boolean, leftDir: Direction, rightDir: Direction, wasBackspaceHold: Boolean) {
        if (isLeft) {
            // Left release alone does not fire — left just sets the chord row.
            // The chord fires only when right releases while left is held.
        } else {
            if (leftDir != Direction.NONE) {
                // Right released while left is held — fire chord
                fireChord(leftDir, rightDir)
                // Allow subsequent right swipes to fire while left stays held
                isChordExecuted = false
            } else if (!isChordExecuted && !wasBackspaceHold) {
                handleRightOnlySwipe(rightDir)
            }
        }
    }

    private fun handleConfirmRelease(isLeft: Boolean, leftDir: Direction, rightDir: Direction, wasBackspaceHold: Boolean) {
        // Steady Type: fire chord when either dial releases while both active.
        // Only one chord per left-hold session -- isChordExecuted stays true
        // until both dials return to center.
        if (isLeft) {
            if (rightDir != Direction.NONE && !isChordExecuted) {
                fireChord(leftDir, rightDir)
            }
        } else {
            if (leftDir != Direction.NONE && !isChordExecuted) {
                fireChord(leftDir, rightDir)
            } else if (leftDir == Direction.NONE && !isChordExecuted && !wasBackspaceHold) {
                handleRightOnlySwipe(rightDir)
            }
        }
    }

    private fun handleAssistedRelease(isLeft: Boolean, leftDir: Direction, rightDir: Direction, wasBackspaceHold: Boolean) {
        if (isLeft) {
            if (leftDir == typedGroup) return
            // Lock the left direction for use with the right dial
            lockedLeftDir = leftDir
            // If right is also active, fire the chord immediately
            if (rightDir != Direction.NONE && !isChordExecuted) {
                fireChord(leftDir, rightDir)
                lockedLeftDir = Direction.NONE
            }
        } else {
            // Right dial released
            if (leftDir != Direction.NONE && !isChordExecuted) {
                // Both active: fire chord (normal behavior)
                fireChord(leftDir, rightDir)
                lockedLeftDir = Direction.NONE
                typedGroup = leftDir
            } else if (lockedLeftDir != Direction.NONE && leftDir == Direction.NONE && !isChordExecuted && !wasBackspaceHold) {
                // Left is released but locked: fire chord with locked+right
                fireChord(lockedLeftDir, rightDir)
                lockedLeftDir = Direction.NONE
            } else if (lockedLeftDir == Direction.NONE && leftDir == Direction.NONE && !isChordExecuted && !wasBackspaceHold) {
                handleRightOnlySwipe(rightDir)
            }
        }
    }

    private fun setSourceDirection(source: InputSource, isLeft: Boolean, dir: Direction) {
        when {
            source == InputSource.TOUCH && isLeft -> leftTouchDir = dir
            source == InputSource.TOUCH && !isLeft -> rightTouchDir = dir
            source == InputSource.CONTROLLER && isLeft -> leftControllerDir = dir
            else -> rightControllerDir = dir
        }
    }

    private fun getSourceDirection(source: InputSource, isLeft: Boolean): Direction {
        return when {
            source == InputSource.TOUCH && isLeft -> leftTouchDir
            source == InputSource.TOUCH && !isLeft -> rightTouchDir
            source == InputSource.CONTROLLER && isLeft -> leftControllerDir
            else -> rightControllerDir
        }
    }

    private fun recomputeActiveDirections() {
        val (resolvedLeftDir, resolvedLeftSource) = resolveEffectiveDirection(leftTouchDir, leftControllerDir)
        val (resolvedRightDir, resolvedRightSource) = resolveEffectiveDirection(rightTouchDir, rightControllerDir)

        leftActiveDir = resolvedLeftDir
        rightActiveDir = resolvedRightDir
        leftActiveSource = resolvedLeftSource
        rightActiveSource = resolvedRightSource
        if (leftActiveDir != typedGroup) typedGroup = Direction.NONE
    }

    private fun resolveEffectiveDirection(
        touchDir: Direction,
        controllerDir: Direction
    ): Pair<Direction, InputSource?> {
        return when {
            touchDir != Direction.NONE -> touchDir to InputSource.TOUCH
            controllerDir != Direction.NONE -> controllerDir to InputSource.CONTROLLER
            else -> Direction.NONE to null
        }
    }

    private fun getEffectiveSource(isLeft: Boolean): InputSource? {
        return if (isLeft) {
            leftActiveSource
        } else {
            rightActiveSource
        }
    }

    private fun getEffectiveSide(isLeft: Boolean): Boolean {
        return if (leftHandedMode) !isLeft else isLeft
    }

    private fun clearTransientInputState() {
        leftActiveDir = Direction.NONE
        rightActiveDir = Direction.NONE
        leftActiveSource = null
        rightActiveSource = null
        leftTouchDir = Direction.NONE
        rightTouchDir = Direction.NONE
        // The release can come while a panel is open, and then ERICK does not see it
        touchesWaitForRelease.clear()
        leftControllerDir = Direction.NONE
        rightControllerDir = Direction.NONE
        lockedLeftDir = Direction.NONE
        isChordExecuted = false
        typedGroup = Direction.NONE
        cancelBackspaceRepeat(syncWordBufferFromEditor = false)
    }

    private fun fireChord(left: Direction, right: Direction) {
        if (left == Direction.NONE || right == Direction.NONE) return
        isChordExecuted = true
        lastCommit = null
        val modeBeforeCommit = currentMode

        val text = processor.getChordResult(left, right, currentMode, currentLayoutType, activeCustomLayout)
        if (text.isNotEmpty()) {
            delegate.commitText(text) // Tell the delegate to commit text!
            onTextCommitted(text)
            recordCommit(text)
        } else {
            delegate.onHapticFeedback(HapticType.ERRORS)
        }

        // After typing in shifted mode, revert to base mode
        when (modeBeforeCommit) {
            KeyboardMode.SHIFTED -> currentMode = KeyboardMode.NORMAL
            KeyboardMode.SYMBOLS_SHIFTED -> currentMode = KeyboardMode.SYMBOLS
            KeyboardMode.EMOJI, KeyboardMode.NUMPAD, KeyboardMode.GAMER -> currentMode = lastDialMode
            else -> { /* stay in current mode */ }
        }
        if (modeBeforeCommit == KeyboardMode.SHIFTED) {
            autoShiftActive = false
        }
        if (text.isNotEmpty()) {
            updateAutoCapitalizationAfterTextCommit()
        }
    }

    private fun handleRightOnlySwipe(dir: Direction) {
        if (dir == Direction.NONE) return
        executeSingleSwipe(dir)
    }

    private fun executeSingleSwipe(dir: Direction) {
        val customLayout = if (currentLayoutType == LayoutType.CUSTOM) activeCustomLayout else null
        val result = processor.getSingleSwipeResult(dir, currentMode, customLayout)
        val previousCommit = lastCommit
        lastCommit = null
        when (result) {
            is String -> {
                val modeBeforeCommit = currentMode
                delegate.commitText(result)
                onTextCommitted(result)
                recordCommit(result)
                if (modeBeforeCommit == KeyboardMode.SHIFTED && autoShiftActive) {
                    currentMode = KeyboardMode.NORMAL
                    autoShiftActive = false
                }
                updateAutoCapitalizationAfterTextCommit()
            }
            is InputAction -> {
                when (result) {
                    InputAction.TOGGLE_SHIFT -> {
                        val wasAutoShiftActive = autoShiftActive && currentMode == KeyboardMode.SHIFTED
                        when (currentMode) {
                            KeyboardMode.NORMAL -> currentMode = KeyboardMode.SHIFTED
                            KeyboardMode.SHIFTED -> currentMode = KeyboardMode.NORMAL
                            KeyboardMode.CAPS_LOCKED -> currentMode = KeyboardMode.NORMAL
                            KeyboardMode.SYMBOLS -> currentMode = KeyboardMode.SYMBOLS_SHIFTED
                            KeyboardMode.SYMBOLS_SHIFTED -> currentMode = KeyboardMode.SYMBOLS
                            KeyboardMode.EMOJI, KeyboardMode.NUMPAD, KeyboardMode.GAMER -> currentMode = lastDialMode
                        }
                        if (wasAutoShiftActive && currentMode == KeyboardMode.NORMAL) {
                            autoShiftSuppressedContext = autoCapitalizationContextKey(
                                delegate.getTextBeforeCursor(AUTO_CAPITALIZATION_CONTEXT_LIMIT)
                            )
                        }
                        autoShiftActive = false
                        delegate.onHapticFeedback(HapticType.UTILITY_KEYS)
                    }
                    InputAction.TOGGLE_CAPS -> {
                        autoShiftActive = false
                        currentMode = if (currentMode == KeyboardMode.CAPS_LOCKED) KeyboardMode.NORMAL else KeyboardMode.CAPS_LOCKED
                        delegate.onHapticFeedback(HapticType.MODE_CHANGES)
                    }
                    InputAction.TOGGLE_SYMBOLS -> {
                        when (currentMode) {
                            KeyboardMode.SYMBOLS, KeyboardMode.SYMBOLS_SHIFTED -> {
                                // Return to the mode we were in before entering symbols
                                currentMode = preSymbolsMode
                                // The text or the field may have changed, so check the automatic Shift again
                                if (hadAutoShiftBeforeSymbols) refreshAutoCapitalization()
                            }
                            else -> {
                                // Enter symbols mode; remember current mode
                                hadAutoShiftBeforeSymbols = autoShiftActive && currentMode == KeyboardMode.SHIFTED
                                preSymbolsMode = if (hadAutoShiftBeforeSymbols) KeyboardMode.NORMAL else currentMode
                                autoShiftActive = false
                                currentMode = KeyboardMode.SYMBOLS
                            }
                        }
                        delegate.onHapticFeedback(HapticType.MODE_CHANGES)
                    }
                    InputAction.TOGGLE_EMOJI -> toggleEmojiPanel()
                    InputAction.BACKSPACE -> {
                        sendDeletion(result, HapticType.UTILITY_KEYS)
                        onBackspace()
                        refreshAutoCapitalization()
                    }
                    InputAction.DELETE_WORD -> {
                        sendDeletion(result, HapticType.UTILITY_KEYS)
                        startAtAnotherWord()
                    }
                    InputAction.SPACE, InputAction.ENTER -> {
                        if (result == InputAction.SPACE && isDoubleSpace(previousCommit)) {
                            replaceSpaceWithPeriod()
                            return
                        }
                        delegate.sendInputAction(result)
                        onWordBoundary()
                        updateAutoCapitalizationAfterBoundaryAction(result)
                        if (result == InputAction.SPACE) recordCommit(" ")
                    }
                    else -> {
                        delegate.sendInputAction(result)
                        // Cursor-moving actions invalidate our buffer
                        if (result in listOf(
                                InputAction.DPAD_LEFT, InputAction.DPAD_RIGHT,
                                InputAction.DPAD_UP, InputAction.DPAD_DOWN,
                                InputAction.MOVE_HOME, InputAction.MOVE_END,
                                InputAction.PAGE_UP, InputAction.PAGE_DOWN
                            )) {
                            // A key that did not move the cursor leaves the typed word as it is
                            if (wordBuffer.isEmpty() || readCurrentWord() != wordBuffer.toString()) startAtAnotherWord()
                        }
                    }
                }
            }
        }
    }

    // --- Accelerating Backspace Hold Logic ---

    // --- Double-Space Period ---

    private fun recordCommit(text: String) {
        lastCommit = TimedCommit(text, timeSource.markNow())
    }

    /** True when this Space follows another within the window, right after a word or a closing mark. */
    private fun isDoubleSpace(previousCommit: TimedCommit?): Boolean {
        if (!doubleSpacePeriodEnabled || previousCommit?.text != " ") return false
        if (previousCommit.mark.elapsedNow() > DOUBLE_SPACE_WINDOW_MS.milliseconds) return false

        // The editor has the last word: the cursor or the field may have changed since the first space
        val before = delegate.getTextBeforeCursor(2)
        return before.length == 2 && before[1] == ' ' &&
            (before[0].isLetterOrDigit() || before[0] in DOUBLE_SPACE_CLOSING_MARKS)
    }

    private fun replaceSpaceWithPeriod() {
        val replacement = ". "
        delegate.replaceTextBeforeCursor(charsToDelete = 1, text = replacement)
        onTextCommitted(replacement)
        updateAutoCapitalizationAfterTextCommit()
    }

    private fun isBackspaceDirection(dir: Direction): Boolean {
        val customLayout = if (currentLayoutType == LayoutType.CUSTOM) activeCustomLayout else null
        val result = processor.getSingleSwipeResult(dir, currentMode, customLayout)
        return result == InputAction.BACKSPACE
    }

    private fun checkBackspaceHold() {
        // Only start hold-repeat when: right dial is in backspace direction,
        // left dial is idle (not a chord, not locked), and no chord has been executed
        val rightDir = rightActiveDir
        if (leftActiveDir == Direction.NONE && lockedLeftDir == Direction.NONE
            && rightDir != Direction.NONE
            && !isChordExecuted && isBackspaceDirection(rightDir)
        ) {
            // Already running? Don't restart
            if (backspaceRepeatJob?.isActive == true) return
            startBackspaceRepeat()
        } else {
            cancelBackspaceRepeat()
        }
    }

    private fun startBackspaceRepeat() {
        backspaceHoldFired = false
        backspaceRepeatJob = coroutineScope.launch {
            // Phase 1: Initial delay before repeating (300ms)
            delay(300L)
            backspaceHoldFired = true
            lastCommit = null
            // Phase 2: Character deletion at 100ms intervals (until 1.5s total = 1200ms more)
            val charRepeatEnd = 1200L // 1.5s total - 300ms initial = 1200ms of char repeats
            var elapsed = 0L
            while (elapsed < charRepeatEnd) {
                sendDeletion(InputAction.BACKSPACE, HapticType.HELD_DELETE)
                delay(100L)
                elapsed += 100L
            }
            // Phase 3: Word deletion at 200ms intervals (until 3s total = 1500ms more)
            val wordSlowEnd = 1500L // 3s total - 1.5s = 1500ms of slow word deletion
            elapsed = 0L
            while (elapsed < wordSlowEnd) {
                sendDeletion(InputAction.DELETE_WORD, HapticType.HELD_DELETE)
                delay(200L)
                elapsed += 200L
            }
            // Phase 4: Fast word deletion at 100ms intervals (indefinitely until cancelled)
            while (true) {
                sendDeletion(InputAction.DELETE_WORD, HapticType.HELD_DELETE)
                delay(100L)
            }
        }
    }

    private fun sendDeletion(action: InputAction, hapticType: HapticType) {
        delegate.sendInputAction(action)
        delegate.onHapticFeedback(hapticType)
    }

    private fun cancelBackspaceRepeat(syncWordBufferFromEditor: Boolean = true) {
        val wasActive = backspaceRepeatJob?.isActive == true
        val hasHeld = backspaceHoldFired
        backspaceRepeatJob?.cancel()
        backspaceRepeatJob = null
        backspaceHoldFired = false
        if (wasActive && syncWordBufferFromEditor) {
            // A hold deletes without a change of the word buffer, so without an answer the word is unknown
            syncWordBufferFromEditor(keepWithoutAnswer = !hasHeld)
        }
    }

    // ── Word buffer management & prediction ──

    private fun onTextCommitted(text: String) {
        if (isPrivateField) return
        for (ch in text) {
            if (isWordCharacter(ch)) {
                if (acceptedWord.isNotEmpty()) continueAcceptedWord()
                wordBuffer.append(ch)
                isWordTyped = true
            } else {
                // Non-letter character (punctuation, etc.) — treat as word boundary
                finishBufferedWord()
            }
        }
        updateSuggestions()
    }

    /** The user types on directly behind an accepted suggestion, so both are one word. */
    private fun continueAcceptedWord() {
        wordBuffer.append(acceptedWord)
        acceptedWord = ""
        // The accepted word is a part of this word, not the word before it
        lastCompletedWord = ""
    }

    private fun onWordBoundary() {
        finishBufferedWord()
        updateSuggestions()
    }

    private fun finishBufferedWord() {
        if (wordHasNumpadDigits) {
            lastCompletedWord = ""
            deletedTypedWord = null
        } else if (isWordTyped) {
            finalizeCommittedWord(wordBuffer.toString())
        } else if (wordBuffer.isNotEmpty()) {
            lastCompletedWord = normalizeWord(wordBuffer.toString())
            isLastWordTyped = false
            deletedTypedWord = null
        }
        clearWordBuffer()
    }

    private fun clearWordBuffer() {
        wordBuffer.clear()
        wordHasNumpadDigits = false
        isWordTyped = false
        acceptedWord = ""
    }

    private fun onBackspace() {
        if (wordBuffer.isNotEmpty()) {
            wordBuffer.deleteAt(wordBuffer.length - 1)
            if (wordBuffer.none { it.isDigit() }) wordHasNumpadDigits = false
        } else {
            acceptedWord = ""
            // Buffer was empty — ask the platform what word is before cursor now
            syncWordBufferFromEditor()
            return // syncWordBufferFromEditor already calls updateSuggestions
        }
        updateSuggestions()
    }

    private fun syncWordBufferFromEditor(keepWithoutAnswer: Boolean = true) {
        if (isPrivateField) return
        // The language or the cursor may be new, so the suggestions change also without an answer
        val prefix = readCurrentWord() ?: if (keepWithoutAnswer) return updateSuggestions() else ""
        // The same word, or what a held backspace left of it, is still the word that the user typed
        val isStillTyped = isWordTyped && prefix.isNotEmpty() && wordBuffer.startsWith(prefix)
        clearWordBuffer()
        wordBuffer.append(prefix)
        isWordTyped = isStillTyped
        // The editor does not say where its text comes from, so digits in it can be the pad's
        wordHasNumpadDigits = prefix.any { it.isDigit() }
        updateSuggestions()
    }

    /** Forgets the old word without learning it, and takes the one before the cursor. */
    private fun startAtAnotherWord() {
        forgetCurrentWord()
        syncWordBufferFromEditor()
    }

    // iOS counts an emoji such as a keycap as a number, so the platform's word can end with one
    private fun readCurrentWord(): String? = delegate.getCurrentWordPrefix()?.takeLastWhile(::isWordCharacter)

    private fun suppressSuggestions() {
        isNextWordMode = false
        showWords(emptyList())
    }

    private fun updateSuggestions() {
        if (isPanelOpen()) {
            return
        }
        if (isPrivateField) {
            suppressSuggestions()
            return
        }

        val prefix = wordBuffer.toString()
        if (prefix.isNotEmpty() && !isApostropheAlone(prefix)) {
            // Currently typing a word — show completions/corrections
            isNextWordMode = false
            showWords(predictor.getSuggestions(prefix, limit = 3, previousWord = lastCompletedWord))
        } else {
            // Buffer is empty — show next-word predictions, common words or defaults
            showNextWords(predictNextWords())
        }
    }

    private fun predictNextWords(
        previousWord: String = lastCompletedWord,
        isSentenceStart: Boolean = isAtSentenceStart()
    ): List<String> = predictor.getNextWordSuggestions(previousWord, limit = 3, isSentenceStart = isSentenceStart)

    private fun showNextWords(words: List<String>) {
        isNextWordMode = true
        showWords(words)
    }

    private fun showWords(words: List<String>) {
        suggestedWords = words
        showSuggestions(words.map(::withCapitals))
    }

    private fun updateCapitals() {
        val suggestions = suggestedWords.map(::withCapitals)
        if (suggestions != shownSuggestions) showSuggestions(suggestions)
    }

    /** The mode of the letters: Symbols keep the one from before them. */
    private val letterMode: KeyboardMode
        get() = when (dialMode) {
            KeyboardMode.SYMBOLS, KeyboardMode.SYMBOLS_SHIFTED -> preSymbolsMode
            else -> dialMode
        }

    /** A next word gets the capitals that the user would type now, another word those of the typed letters. */
    private fun withCapitals(word: String): Suggestion {
        val isCapsLocked = letterMode == KeyboardMode.CAPS_LOCKED
        if (!isNextWordMode) {
            val typed = wordBuffer.toString()
            return suggestionFor(typed, text = withCapitalsOf(typed, word, isCapsLocked))
        }
        val text = when {
            isCapsLocked -> inCapitals(word)
            letterMode == KeyboardMode.SHIFTED -> withFirstCapital(word)
            else -> word
        }
        return Suggestion(text, SuggestionType.NEXT_WORD)
    }

    private fun useUpShift() {
        if (letterMode != KeyboardMode.SHIFTED) return
        if (dialMode == KeyboardMode.SHIFTED) dialMode = KeyboardMode.NORMAL else preSymbolsMode = KeyboardMode.NORMAL
        autoShiftActive = false
    }

    /** Also behind an opening sign, such as "¿". Without an answer of the platform the place is not known: true. */
    private fun isAtSentenceStart(): Boolean = shouldAutoCapitalize(
        delegate.getTextBeforeCursor(AUTO_CAPITALIZATION_CONTEXT_LIMIT)
            .trimEnd { it in OPENING_SIGNS || (it != '\n' && it.isWhitespace()) },
        allowTerminalPunctuation = true
    )

    /** An apostrophe is a part of a word, but alone it opens or closes a quote. */
    private fun isApostropheAlone(word: CharSequence): Boolean = word.isNotEmpty() && word.all { it == '\'' }

    /** A quote opens at the start of the text and behind white space, an opening sign, a dash or an elision. */
    private fun endsWithOpeningSign(text: String): Boolean {
        val sign = text.lastOrNull() ?: return false
        if (sign !in QUOTES) return sign in OPENING_SIGNS
        val before = text.dropLast(1)
        val signBefore = before.lastOrNull() ?: return true
        if (signBefore in QUOTES) return endsWithOpeningSign(before) || elisionAtEnd(before).isNotEmpty()
        return signBefore.isWhitespace() || signBefore in SIGNS_BEFORE_OPENING_QUOTE
    }

    private fun showSuggestions(suggestions: List<Suggestion>) {
        shownSuggestions = suggestions
        delegate.onSuggestionsUpdated(suggestions)
    }

    /**
     * Called by the platform when the user taps a suggestion word.
     * In normal mode: replaces the current partial word with the full suggestion.
     * In next-word mode: inserts the suggestion (buffer was empty).
     * When the text before the cursor does not end with the partial word, it deletes nothing and inserts a new word.
     * Returns the number of characters to delete and the text to insert.
     */
    fun acceptSuggestion(
        suggestion: String,
        textBeforeCursor: String = "",
        textAfterCursor: String = ""
    ): SuggestionAcceptance {
        // A next word uses up a Shift, as a letter does
        if (isNextWordMode) useUpShift()
        val isWordBeforeCursor = textBeforeCursor.endsWith(wordBuffer)
        val charsToDelete = if (isWordBeforeCursor && !isApostropheAlone(wordBuffer)) wordBuffer.length else 0
        val leadingText = if (charsToDelete == 0 && shouldPrependSpaceBeforeSuggestion(textBeforeCursor)) " " else ""
        val needsTrailingSpace = if (predictor.isElision(suggestion)) {
            false
        } else if (charsToDelete > 0) {
            shouldAppendTrailingSpace(textAfterCursor)
        } else {
            // A new word must not join the word behind the cursor
            textAfterCursor.trimStart('\'').take(1).any(Char::isLetterOrDigit)
        }
        val trailingText = if (needsTrailingSpace) " " else ""
        val newTextBeforeCursor = textBeforeCursor.dropLast(charsToDelete) + leadingText + suggestion + trailingText

        lastCommit = null
        // The word before belongs to another place, so it makes no pair with this one
        if (!isWordBeforeCursor) lastCompletedWord = ""
        // "l'" and "heure" are one word in the text
        val word = if (charsToDelete == 0 && leadingText.isEmpty()) elisionAtEnd(textBeforeCursor) + suggestion else suggestion
        finalizeCommittedWord(word, boost = 2)
        clearWordBuffer()
        acceptedWord = newTextBeforeCursor.takeLastWhile(::isWordCharacter)
        // After accepting, show next-word predictions for the accepted word
        if (isPrivateField) {
            suppressSuggestions()
        } else {
            // The text of the platform does not have the word yet
            showNextWords(predictNextWords(normalizeWord(word), isSentenceStart = false))
        }
        updateAutoCapitalizationFromContext(newTextBeforeCursor, allowTerminalPunctuation = false)
        return SuggestionAcceptance(
            charsToDelete = charsToDelete,
            leadingText = leadingText,
            suggestion = suggestion,
            trailingText = trailingText
        )
    }

    private fun finalizeCommittedWord(word: String, boost: Int = 1) {
        if (isPrivateField) return
        val joinedWord = wordCharactersOf(word)
        val normalizedWord = predictor.withoutElision(joinedWord)
        if (normalizedWord.isBlank()) return
        if (!isLearningAllowed) {
            lastCompletedWord = normalizedWord
            isLastWordTyped = false
            return
        }

        // Before learning, so that saving this word does not write a deleted one back
        val wasLearned = predictor.hasLearned(normalizedWord) || deletedTypedWord == currentLanguage to normalizedWord
        deletedTypedWord = null
        reloadChangedPredictionProfiles()
        val wasDeletedAfterTyping = wasLearned && !predictor.hasLearned(normalizedWord)
        if (wasDeletedAfterTyping || normalizedWord.length > MAX_WORD_LENGTH) {
            lastCompletedWord = ""
            return
        }
        val isNewWord = !predictor.contains(normalizedWord)
        predictor.learnWord(normalizedWord, count = boost, userAdded = isNewWord)
        val elision = predictor.elisionBefore(joinedWord)
        if (normalizedWord != joinedWord) {
            // The elision is the word before this one. Both words of a pair must be learned words.
            if (predictor.hasLearned(elision)) predictor.learnBigram(elision, normalizedWord, count = boost)
        } else if (lastCompletedWord.isNotBlank() && lastCompletedWord != elision && isLastWordTyped) {
            predictor.learnBigram(lastCompletedWord, normalizedWord, count = boost)
        }
        lastCompletedWord = normalizedWord
        isLastWordTyped = true
        persistPredictionProfiles()
    }

    private fun persistPredictionProfiles() {
        predictionProfilesByLanguage[currentLanguage] = predictor.exportLearnedProfile()
        delegate.savePredictionProfile(
            PredictionProfileBundle.serialize(predictionProfilesByLanguage, stored = lastStoredProfiles)
        )
        // Read it back: where the platform cannot save, the old text is not a change by the user
        lastStoredProfiles = delegate.loadPredictionProfile()
    }

    /** Returns whether the stored text was changed since this keyboard last read or saved it. */
    private fun reloadChangedPredictionProfiles(): Boolean {
        val storedProfiles = delegate.loadPredictionProfile()
        if (storedProfiles == lastStoredProfiles) return false

        loadPredictionProfiles(storedProfiles)
        // A deleted word must not come back as the first word of the next pair
        if (!predictor.hasLearned(lastCompletedWord)) lastCompletedWord = ""
        return true
    }

    private fun loadPredictionProfiles(storedProfiles: String) {
        lastStoredProfiles = storedProfiles
        predictionProfilesByLanguage = PredictionProfileBundle.deserialize(storedProfiles).toMutableMap()
        predictor = createPredictor()
    }

    private fun createPredictor(): WordPredictionEngine =
        WordPredictionEngine.createWithDefaultDictionary(currentLanguage).also {
            it.setBlockedWords(blockedWords)
            it.setPredictionDomain(currentPredictionDomain)
            it.importLearnedProfile(predictionProfilesByLanguage[currentLanguage].orEmpty())
        }

    /** The word as the predictor learns it. */
    private fun normalizeWord(word: String): String = predictor.withoutElision(wordCharactersOf(word))

    private fun wordCharactersOf(word: String): String = word.lowercase().trim().filter { isWordCharacter(it) }

    /** The elision before the cursor. An opening quote can stand before it. */
    private fun elisionAtEnd(text: String): String =
        text.takeLastWhile(::isWordCharacter).trimStart('\'').takeIf(predictor::isElision).orEmpty()

    private fun shouldPrependSpaceBeforeSuggestion(textBeforeCursor: String): Boolean {
        if (textBeforeCursor.isEmpty()) return false
        val lastChar = textBeforeCursor.last()
        if (lastChar.isWhitespace()) return false
        // Other words that end in an apostrophe, such as "po'", get a space
        if (elisionAtEnd(textBeforeCursor).isNotEmpty()) return false
        // French writes "« Bonjour »"
        if (lastChar == '«' && currentLanguage == KeyboardLanguage.FRENCH) return true
        return !endsWithOpeningSign(textBeforeCursor)
    }

    private fun shouldAppendTrailingSpace(textAfterCursor: String): Boolean {
        if (textAfterCursor.isEmpty()) return true
        val nextChar = textAfterCursor.first()
        return when {
            nextChar.isWhitespace() -> false
            isWordCharacter(nextChar) -> false
            nextChar in listOf('.', ',', '!', '?', ';', ':', ')', ']', '}', '"', '\'') -> false
            else -> true
        }
    }

    private fun updateAutoCapitalizationAfterTextCommit() {
        updateAutoCapitalizationFromContext(
            delegate.getTextBeforeCursor(AUTO_CAPITALIZATION_CONTEXT_LIMIT),
            allowTerminalPunctuation = false
        )
    }

    private fun updateAutoCapitalizationAfterBoundaryAction(action: InputAction) {
        when (action) {
            InputAction.ENTER, InputAction.SPACE -> updateAutoCapitalizationFromContext(
                delegate.getTextBeforeCursor(AUTO_CAPITALIZATION_CONTEXT_LIMIT),
                allowTerminalPunctuation = true
            )
            else -> { /* no-op */ }
        }
    }

    private fun updateAutoCapitalizationFromContext(textBeforeCursor: String, allowTerminalPunctuation: Boolean) {
        // Behind a panel this changes the mode that the dials return to
        if (!autoCapitalizationEnabled || dialMode in listOf(
                KeyboardMode.CAPS_LOCKED,
                KeyboardMode.SYMBOLS,
                KeyboardMode.SYMBOLS_SHIFTED
            )) {
            autoShiftActive = false
            return
        }

        val contextKey = autoCapitalizationContextKey(textBeforeCursor)
        if (shouldAutoCapitalize(textBeforeCursor, allowTerminalPunctuation)) {
            if (dialMode == KeyboardMode.NORMAL && autoShiftSuppressedContext != contextKey) {
                dialMode = KeyboardMode.SHIFTED
                autoShiftActive = true
            }
        } else {
            if (autoShiftActive) {
                if (dialMode == KeyboardMode.SHIFTED) {
                    dialMode = KeyboardMode.NORMAL
                }
                autoShiftActive = false
            }
            if (autoShiftSuppressedContext != null && autoShiftSuppressedContext != contextKey) {
                autoShiftSuppressedContext = null
            }
        }
    }

    private fun shouldAutoCapitalize(textBeforeCursor: String, allowTerminalPunctuation: Boolean): Boolean {
        if (textBeforeCursor.isEmpty()) return true
        if (textBeforeCursor.last() == '\n') return true

        val trimmedEnd = textBeforeCursor.trimEnd { it != '\n' && it.isWhitespace() }
        if (trimmedEnd.isEmpty()) return true

        val lastNonWhitespace = trimmedEnd.last()
        if (lastNonWhitespace !in listOf('.', '!', '?')) return false

        val hasTrailingWhitespace = trimmedEnd.length < textBeforeCursor.length
        return hasTrailingWhitespace || allowTerminalPunctuation
    }

    private fun autoCapitalizationContextKey(textBeforeCursor: String): String {
        val normalizedBoundary = textBeforeCursor.trimEnd { it == ' ' || it == '\t' }
        if (normalizedBoundary.isEmpty()) return "empty"
        return normalizedBoundary.takeLast(32)
    }

    /**
     * Whether both dials are currently at home (NONE) position.
     * When true, the platform should show the suggestion bar instead of preview.
     */
    fun areBothDialsAtHome(): Boolean {
        return leftActiveDir == Direction.NONE && rightActiveDir == Direction.NONE
    }

    /** Returns the current word buffer content (for platform debugging/display). */
    fun getCurrentWordBuffer(): String = wordBuffer.toString()

    // Convenience factory function for iOS initialization
    fun createKeyboardStateMachineForIOS(delegate: KeyboardActionDelegate): KeyboardStateMachine {
        // Automatically creates a main-thread-bound scope on the Kotlin side for iOS
        return KeyboardStateMachine(delegate, kotlinx.coroutines.MainScope())
    }
}
// Kotlin's `object` keyword acts as a global singleton
object KeyboardFactory {
    fun createEngine(delegate: KeyboardActionDelegate): KeyboardStateMachine {
        // Internally assembles the coroutine scope that iOS doesn't need to manage
        return KeyboardStateMachine(delegate, kotlinx.coroutines.MainScope())
    }
}

private enum class InputSource {
    TOUCH,
    CONTROLLER
}

private data class ControllerStickInput(
    val x: Float,
    val y: Float,
    val isActive: Boolean
)

private data class TimedCommit(val text: String, val mark: TimeMark)

private const val AUTO_CAPITALIZATION_CONTEXT_LIMIT = 128
/** Each one also closes a quote, in the same or in another language: German „Hallo“, Danish »Hej«. */
private const val QUOTES = "\"'«“‘"
private const val OPENING_SIGNS = "¿¡([{„$QUOTES"
private const val SIGNS_BEFORE_OPENING_QUOTE = "$OPENING_SIGNS-\u2013\u2014/:="
private const val DOUBLE_SPACE_WINDOW_MS = 300
private const val DOUBLE_SPACE_CLOSING_MARKS = "\"'\u201d\u2019\u00bb)]}"

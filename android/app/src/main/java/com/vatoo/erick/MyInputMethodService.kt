package com.vatoo.erick

import android.inputmethodservice.InputMethodService
import android.hardware.input.InputManager
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.view.InputDevice
import kotlin.math.abs
import android.text.InputType
import android.view.inputmethod.EditorInfo
import com.vatoo.erick.shared.ControllerButton
import com.vatoo.erick.shared.CustomLayoutManager
import com.vatoo.erick.shared.DialSectionMode
import com.vatoo.erick.shared.DialSizePreset
import com.vatoo.erick.shared.GamerTouch
import com.vatoo.erick.shared.HapticLevel
import com.vatoo.erick.shared.HapticType
import com.vatoo.erick.shared.InputAction
import com.vatoo.erick.shared.InputMode
import com.vatoo.erick.shared.KeyboardActionDelegate
import com.vatoo.erick.shared.KeyboardHeightScale
import com.vatoo.erick.shared.KeyboardLanguage
import com.vatoo.erick.shared.KeyboardStateMachine
import com.vatoo.erick.shared.LayoutType
import com.vatoo.erick.shared.PredictionDomain
import com.vatoo.erick.shared.Suggestion
import com.vatoo.erick.shared.TextSizePreset
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import android.content.Intent
import android.media.AudioManager
import android.os.Build
import android.os.SystemClock
import android.os.Vibrator
import android.widget.ImageButton
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import android.content.res.ColorStateList
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import android.util.TypedValue
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updateLayoutParams
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat.AccessibilityActionCompat
import com.vatoo.erick.shared.ColorPalettes
import com.vatoo.erick.shared.Direction
import com.vatoo.erick.shared.KeyboardMode
import com.vatoo.erick.shared.NumpadKey
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// Note: If this shows red, use Alt+Enter to import classes from the Shared module (InputAction, KeyboardStateMachine, etc.)

class MyInputMethodService : InputMethodService(), KeyboardActionDelegate {
    private lateinit var backgroundView: KeyboardBackgroundView
    private lateinit var leftJoystick: JoystickView
    private lateinit var rightJoystick: JoystickView
    private lateinit var previewContainer: FrameLayout
    private lateinit var keyboardContentContainer: DialAreaLayout
    private lateinit var joystickRow: LinearLayout
    private lateinit var previewCapsule: LivePreviewView
    private lateinit var shiftIndicator: TextView
    private lateinit var emojiButton: TextView
    private lateinit var emojiPanel: EmojiPanelView
    private lateinit var numpadButton: TextView
    private lateinit var numpadPanel: NumpadPanelView
    private lateinit var gamerButton: TextView
    private lateinit var gamerIcon: Drawable
    private lateinit var gamerWheel: GamerWheelView
    private lateinit var suggestionBar: LinearLayout
    private lateinit var suggestionLabel: TextView
    private lateinit var suggestion1: TextView
    private lateinit var suggestion2: TextView
    private lateinit var suggestion3: TextView
    private lateinit var blockPrompt: LinearLayout
    private lateinit var blockPromptText: TextView
    private lateinit var blockPromptConfirm: TextView
    private lateinit var blockPromptCancel: TextView
    // The suggestion the bar asks about, and the timer that runs while the bar shows "Blocked"
    private var wordToBlock: String? = null
    private var blockedMessageJob: Job? = null
    private var pendingSuggestions: List<Suggestion> = emptyList()
    private var currentPredictionDomain: PredictionDomain = PredictionDomain.GENERAL
    private var currentLanguageKey: String = PreferencesManager.LANGUAGE_ENGLISH
    private var emojiBackspaceRepeatJob: Job? = null

    // --- Coroutine lifecycle management ---
    // Must provide a scope to the state machine; cancel all timer tasks when the IME is destroyed to prevent memory leaks
    private val serviceJob = SupervisorJob()
    private val serviceScope = CoroutineScope(Dispatchers.Main + serviceJob)
    private var controllerDeadZone = PreferencesManager.DEFAULT_CONTROLLER_DEAD_ZONE
    private var controllerYAxisInverted = false
    private val inputManager by lazy { getSystemService(INPUT_SERVICE) as InputManager }
    // Cross-platform state machine from the Shared module
    private lateinit var stateMachine: KeyboardStateMachine
    private lateinit var preferencesManager: PreferencesManager
    private lateinit var recentEmojisProvider: RecentEmojisProviderImpl
    private var connectedControllerName: String? = null
    private var currentControllerDeviceId: Int? = null
    private var isDispatchingControllerInput: Boolean = false
    private val controllerListener = object : InputManager.InputDeviceListener {
        override fun onInputDeviceAdded(deviceId: Int) = refreshControllerStatus()

        override fun onInputDeviceRemoved(deviceId: Int) = refreshControllerStatus()

        override fun onInputDeviceChanged(deviceId: Int) = refreshControllerStatus()
    }
    private lateinit var customLayoutManager: CustomLayoutManager
    private var currentThemeMode: String = PreferencesManager.THEME_SYSTEM
    private var currentFontPreference: String = PreferencesManager.FONT_SYSTEM
    private var keyboardHeightScale: Float = KeyboardHeightScale.DEFAULT
    // The photo stays in memory, and the file is only read again when the version in the settings changes
    private var backgroundImage = BackgroundImageSettings()
    private var backgroundPhoto: Bitmap? = null
    private var labelSize: TextSizePreset = TextSizePreset.DEFAULT
    private var previewSize: TextSizePreset = TextSizePreset.DEFAULT
    private var dialSize: DialSizePreset = DialSizePreset.DEFAULT
    private var highEmphasisPreview: Boolean = false
    private var keyboardRootView: View? = null
    private var hapticEnabled: Boolean = false
    private var hapticLevels: Map<HapticType, HapticLevel> = emptyMap()
    private var soundsEnabled: Boolean = false
    // Also true while a shown password is in a field with a normal text type, see staysProtected
    private var isPasswordField: Boolean = false
    private var autoCapitalizationPreference: Boolean = true
    // What the state machine uses now. It starts with Auto-Capitalize on.
    private var autoCapitalizationApplied: Boolean = true
    private var doubleSpacePeriodPreference: Boolean = true
    private var gamerMode: Boolean = false
    private lateinit var fieldStarts: FieldStarts
    private val controllerButtonPresses = ControllerButtonPresses()
    private val vibrator: Vibrator by lazy { phoneVibrator() }
    private val audioManager: AudioManager by lazy {
        getSystemService(AUDIO_SERVICE) as AudioManager
    }
    private val predictionProfileStore by lazy { PredictionProfileStore(this) }

    override fun onCreate() {
        super.onCreate()
        fieldStarts = FieldStarts(resources.configuration.orientation)
        // When the IME is created, initialize the state machine and pass this as the delegate
        stateMachine = KeyboardStateMachine(this, serviceScope)
        stateMachine.setControllerDeadZone(controllerDeadZone)
        inputManager.registerInputDeviceListener(controllerListener, null)
        refreshControllerStatus()
        // Listen for layout preference changes and switch layouts in real-time (uses the same PreferencesManager as SettingsScreen)
        preferencesManager = PreferencesManager(this)
        recentEmojisProvider = RecentEmojisProviderImpl(preferencesManager, serviceScope)
        val customLayoutStorage = preferencesManager.createCustomLayoutStorage()
        customLayoutManager = CustomLayoutManager(customLayoutStorage)
        customLayoutManager.loadAll()

        // Combine layout type and custom layout ID so we can apply both together, also after an edit or a deletion
        combine(
            preferencesManager.layoutType, preferencesManager.customLayoutId, customLayoutStorage.changes
        ) { layout, customId, _ ->
            Pair(layout, customId)
        }.onEach { (layout, customId) ->
            val layoutType = layoutTypeFor(layout)
            stateMachine.setLayoutType(layoutType)
            if (layoutType == LayoutType.CUSTOM && customId.isNotEmpty()) {
                customLayoutManager.loadAll()  // Reload in case layouts were edited in settings
                stateMachine.activeCustomLayout = customLayoutManager.getById(customId)
            } else {
                stateMachine.activeCustomLayout = null
            }
            if (::leftJoystick.isInitialized) leftJoystick.customLayout = stateMachine.activeCustomLayout
            if (::rightJoystick.isInitialized) rightJoystick.customLayout = stateMachine.activeCustomLayout
            if (::leftJoystick.isInitialized) leftJoystick.layoutType = layoutType
            if (::rightJoystick.isInitialized) rightJoystick.layoutType = layoutType
        }.launchIn(serviceScope)

        preferencesManager.leftHandedMode.onEach { isLeftHanded ->
            stateMachine.setLeftHandedMode(isLeftHanded)
            if (::leftJoystick.isInitialized && ::rightJoystick.isInitialized) {
                leftJoystick.isRightSide = isLeftHanded
                rightJoystick.isRightSide = !isLeftHanded
                leftJoystick.invalidate()
                rightJoystick.invalidate()
            }
            updateLivePreview()
        }.launchIn(serviceScope)

        preferencesManager.colorblindMode.combine(preferencesManager.colorPalette) { enabled, palette ->
            paletteTypeFor(enabled, palette)
        }.onEach { paletteType ->
            stateMachine.setColorPalette(paletteType)
            if (::leftJoystick.isInitialized) leftJoystick.colorPaletteType = paletteType
            if (::rightJoystick.isInitialized) rightJoystick.colorPaletteType = paletteType
        }.launchIn(serviceScope)

        // Monitor custom palette color changes
        preferencesManager.customPaletteColors.onEach { colorsStr ->
            applyCustomPalette(colorsStr)
            if (::leftJoystick.isInitialized) leftJoystick.invalidate()
            if (::rightJoystick.isInitialized) rightJoystick.invalidate()
        }.launchIn(serviceScope)

        // Monitor theme mode changes
        preferencesManager.themeMode.onEach { mode ->
            currentThemeMode = mode
            applyKeyboardTheme()
        }.launchIn(serviceScope)

        // Monitor the photo behind the keyboard and its overlay
        val backgroundImageStore = BackgroundImageStore(this, preferencesManager)
        preferencesManager.backgroundImage.onEach { settings ->
            if (settings.version != backgroundImage.version) {
                backgroundPhoto = backgroundImageStore.loadShownPhoto(settings.version)
            }
            backgroundImage = settings
            applyKeyboardTheme()
        }.launchIn(serviceScope)

        // Monitor font preference changes
        preferencesManager.fontPreference.onEach { font ->
            currentFontPreference = font
            applyKeyboardFont()
        }.launchIn(serviceScope)

        // Monitor keyboard height changes
        preferencesManager.keyboardHeightScale.onEach { scale ->
            keyboardHeightScale = scale
            if (::keyboardContentContainer.isInitialized) keyboardContentContainer.heightScale = scale
        }.launchIn(serviceScope)

        // Monitor the display sizes
        preferencesManager.labelSize.onEach { size ->
            labelSize = size
            applyDisplaySizes()
        }.launchIn(serviceScope)
        preferencesManager.previewSize.onEach { size ->
            previewSize = size
            applyDisplaySizes()
        }.launchIn(serviceScope)
        preferencesManager.dialSize.onEach { size ->
            dialSize = size
            applyDisplaySizes()
        }.launchIn(serviceScope)
        preferencesManager.highEmphasisPreview.onEach { enabled ->
            highEmphasisPreview = enabled
            applyDisplaySizes()
        }.launchIn(serviceScope)

        // Monitor haptic + sound preferences
        preferencesManager.hapticFeedback.onEach { hapticEnabled = it }.launchIn(serviceScope)
        preferencesManager.hapticLevels.onEach { hapticLevels = it }.launchIn(serviceScope)
        preferencesManager.typingSounds.onEach { soundsEnabled = it }.launchIn(serviceScope)
        preferencesManager.autoCapitalization.onEach { enabled ->
            autoCapitalizationPreference = enabled
            applyAutoCapitalization()
            updateLivePreview()
        }.launchIn(serviceScope)
        preferencesManager.doubleSpacePeriod.onEach { enabled ->
            doubleSpacePeriodPreference = enabled
            applyDoubleSpacePeriod()
        }.launchIn(serviceScope)
        preferencesManager.blockedWords.onEach { words ->
            stateMachine.setBlockedWords(words)
        }.launchIn(serviceScope)

        // Monitor 6-section dial mode preference
        preferencesManager.sixSectionDial.onEach { enabled ->
            val mode = if (enabled) DialSectionMode.SIX_SECTION else DialSectionMode.EIGHT_SECTION
            stateMachine.setDialSectionMode(mode)
            if (::leftJoystick.isInitialized) {
                leftJoystick.sixSectionMode = enabled
                leftJoystick.invalidate()
            }
            if (::rightJoystick.isInitialized) {
                rightJoystick.sixSectionMode = enabled
                rightJoystick.invalidate()
            }
            updateGamerWheel()
            updateLivePreview()
        }.launchIn(serviceScope)

        // Monitor input mode preference
        preferencesManager.inputMode.onEach { mode ->
            val inputMode = when (mode) {
                PreferencesManager.INPUT_MODE_CONFIRM -> InputMode.CONFIRM
                PreferencesManager.INPUT_MODE_ASSISTED -> InputMode.ASSISTED
                else -> InputMode.INSTANT
            }
            stateMachine.setInputMode(inputMode)
            updateLivePreview()
        }.launchIn(serviceScope)

        preferencesManager.gamerMode.onEach { enabled ->
            gamerMode = enabled
            stateMachine.setGamerModeEnabled(enabled)
            applyGamerButton()
            updateLivePreview()
        }.launchIn(serviceScope)
        preferencesManager.sendAtOnce.onEach { stateMachine.setSendAtOnceEnabled(it) }.launchIn(serviceScope)
        preferencesManager.gamerPhrases.onEach { stored ->
            stateMachine.setGamerPhrases(stored)
            updateGamerWheel()
        }.launchIn(serviceScope)

        preferencesManager.keyboardLanguage.onEach { languageKey ->
            currentLanguageKey = languageKey
            val keyboardLanguage = when (languageKey) {
                PreferencesManager.LANGUAGE_SPANISH -> KeyboardLanguage.SPANISH
                PreferencesManager.LANGUAGE_PORTUGUESE -> KeyboardLanguage.PORTUGUESE
                PreferencesManager.LANGUAGE_FRENCH -> KeyboardLanguage.FRENCH
                PreferencesManager.LANGUAGE_GERMAN -> KeyboardLanguage.GERMAN
                PreferencesManager.LANGUAGE_ITALIAN -> KeyboardLanguage.ITALIAN
                PreferencesManager.LANGUAGE_NORWEGIAN_BOKMAL -> KeyboardLanguage.NORWEGIAN_BOKMAL
                PreferencesManager.LANGUAGE_DANISH -> KeyboardLanguage.DANISH
                PreferencesManager.LANGUAGE_SWEDISH -> KeyboardLanguage.SWEDISH
                PreferencesManager.LANGUAGE_FINNISH -> KeyboardLanguage.FINNISH
                else -> KeyboardLanguage.ENGLISH
            }
            stateMachine.setKeyboardLanguage(keyboardLanguage)
            if (::leftJoystick.isInitialized) leftJoystick.keyboardLanguage = keyboardLanguage
            if (::rightJoystick.isInitialized) rightJoystick.keyboardLanguage = keyboardLanguage
            if (::suggestionBar.isInitialized) {
                updateBlockActionLabels()
                updateSuggestionBar()
            }
            if (::emojiPanel.isInitialized) {
                emojiPanel.setLanguageKey(languageKey)
                numpadPanel.setLanguageKey(languageKey)
                updatePanelUi(stateMachine.currentMode)
            }
        }.launchIn(serviceScope)

        preferencesManager.predictionDomain.onEach { domainKey ->
            currentPredictionDomain = when (domainKey) {
                PreferencesManager.PREDICTION_DOMAIN_CONVERSATION -> PredictionDomain.CONVERSATION
                PreferencesManager.PREDICTION_DOMAIN_PRODUCTIVITY -> PredictionDomain.PRODUCTIVITY
                PreferencesManager.PREDICTION_DOMAIN_ACCESSIBILITY -> PredictionDomain.ACCESSIBILITY
                PreferencesManager.PREDICTION_DOMAIN_GAMING -> PredictionDomain.GAMING
                else -> PredictionDomain.GENERAL
            }
            stateMachine.setPredictionDomain(currentPredictionDomain)
            if (::suggestionBar.isInitialized) updateSuggestionBar()
        }.launchIn(serviceScope)

        preferencesManager.controllerDeadZone.onEach { deadZone ->
            controllerDeadZone = deadZone
            stateMachine.setControllerDeadZone(deadZone)
        }.launchIn(serviceScope)

        preferencesManager.controllerYAxisInverted.onEach { inverted ->
            controllerYAxisInverted = inverted
        }.launchIn(serviceScope)
    }

    override fun onDestroy() {
        super.onDestroy()
        inputManager.unregisterInputDeviceListener(controllerListener)
        if (::emojiPanel.isInitialized) {
            emojiPanel.dismissTonePicker()
        }
        stopEmojiBackspaceRepeat()
        serviceJob.cancel() // When the IME is destroyed, clean up all coroutine timers
    }

    override fun onCreateInputView(): View {
        val view = layoutInflater.inflate(R.layout.keyboard_simple, null)

        backgroundView = view.findViewById(R.id.keyboard_background_photo)
        leftJoystick = view.findViewById(R.id.left_joystick)
        rightJoystick = view.findViewById(R.id.right_joystick)

        // Apply left-handed mode to the newly created joystick views
        val isLeftHanded = stateMachine.leftHandedMode
        leftJoystick.isRightSide = isLeftHanded
        rightJoystick.isRightSide = !isLeftHanded

        // Apply current layout type to the newly created joystick views
        val currentLayout = stateMachine.currentLayoutType
        leftJoystick.layoutType = currentLayout
        rightJoystick.layoutType = currentLayout

        leftJoystick.keyboardLanguage = stateMachine.getKeyboardLanguage()
        rightJoystick.keyboardLanguage = stateMachine.getKeyboardLanguage()

        leftJoystick.customLayout = stateMachine.activeCustomLayout
        rightJoystick.customLayout = stateMachine.activeCustomLayout

        // Apply current 6-section dial mode to the newly created joystick views
        val isSixSection = stateMachine.getDialSectionMode() == DialSectionMode.SIX_SECTION
        leftJoystick.sixSectionMode = isSixSection
        rightJoystick.sixSectionMode = isSixSection

        // Apply current color palette to the newly created joystick views
        val currentPalette = stateMachine.currentPaletteType
        leftJoystick.colorPaletteType = currentPalette
        rightJoystick.colorPaletteType = currentPalette

        // Android makes new dials after a rotation, and only a change of the mode reaches them later
        leftJoystick.keyboardMode = stateMachine.currentMode
        rightJoystick.keyboardMode = stateMachine.currentMode

        previewContainer = view.findViewById(R.id.live_preview_container)
        keyboardContentContainer = view.findViewById(R.id.keyboard_content_container)
        keyboardContentContainer.heightScale = keyboardHeightScale
        joystickRow = view.findViewById(R.id.joystick_row)
        previewCapsule = view.findViewById(R.id.live_preview_capsule)
        shiftIndicator = view.findViewById(R.id.shift_indicator)
        emojiButton = view.findViewById(R.id.btn_emoji)
        numpadButton = view.findViewById(R.id.btn_numpad)
        gamerButton = view.findViewById(R.id.btn_gamer)
        gamerIcon = getDrawable(R.drawable.ic_phrase_wheel)!!.mutate()
        suggestionBar = view.findViewById(R.id.suggestion_bar)
        suggestionLabel = view.findViewById(R.id.suggestion_label)
        suggestion1 = view.findViewById(R.id.suggestion_1)
        suggestion2 = view.findViewById(R.id.suggestion_2)
        suggestion3 = view.findViewById(R.id.suggestion_3)
        blockPrompt = view.findViewById(R.id.block_prompt)
        blockPromptText = view.findViewById(R.id.block_prompt_text)
        blockPromptConfirm = view.findViewById(R.id.block_prompt_confirm)
        blockPromptCancel = view.findViewById(R.id.block_prompt_cancel)

        emojiPanel = EmojiPanelView(this).apply {
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT,
            )
            visibility = View.GONE
            setLanguageKey(currentLanguageKey)
            setDarkMode(isEffectiveDarkMode())
            setRecentEmojis(recentEmojisProvider.recentEmojis.value)
            setListener(object : EmojiPanelView.Listener {
                override fun onCommitText(text: String) {
                    if (!stateMachine.isPrivateField) {
                        val updatedRecents = recentEmojisProvider.recordRecent(text)
                        emojiPanel.setRecentEmojis(updatedRecents)
                    }
                    commitText(text)
                }

                override fun onReturnToKeyboard() {
                    stateMachine.toggleEmojiPanel()
                }

                override fun onBackspacePressStarted() {
                    startEmojiBackspaceRepeat()
                }

                override fun onBackspacePressEnded() {
                    stopEmojiBackspaceRepeat()
                }
            })
        }
        keyboardContentContainer.addView(emojiPanel)

        numpadPanel = NumpadPanelView(this).apply {
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT,
            )
            visibility = View.GONE
            setLanguageKey(currentLanguageKey)
            setListener(object : NumpadPanelView.Listener {
                override fun onKey(key: NumpadKey) = stateMachine.commitNumpadKey(key)

                override fun onBackspacePressStarted() = stateMachine.pressNumpadBackspace()

                override fun onBackspacePressEnded() = stateMachine.releaseNumpadBackspace()

                override fun onBackspacePressCancelled() = stateMachine.cancelNumpadBackspace()
            })
        }
        keyboardContentContainer.addView(numpadPanel)

        gamerWheel = GamerWheelView(this, object : GamerWheelView.Listener {
            override fun onTouch(x: Float, y: Float, touch: GamerTouch) {
                stateMachine.handleGamerTouch(x, y, touch)
                updateGamerWheel()
            }

            override fun onFieldChosen(direction: Direction) {
                stateMachine.chooseGamerField(direction)
                updateGamerWheel()
            }
        }).apply {
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT,
            )
            visibility = View.GONE
        }
        keyboardContentContainer.addView(gamerWheel)
        applyGamerButton()
        keyboardContentContainer.post {
            updatePanelUi(stateMachine.currentMode)
        }

        // Wire suggestion tap handlers
        suggestion1.setOnClickListener { onSuggestionTapped(0) }
        suggestion2.setOnClickListener { onSuggestionTapped(1) }
        suggestion3.setOnClickListener { onSuggestionTapped(2) }
        suggestion1.setOnLongClickListener { askToBlockSuggestion(0) }
        suggestion2.setOnLongClickListener { askToBlockSuggestion(1) }
        suggestion3.setOnLongClickListener { askToBlockSuggestion(2) }
        updateBlockActionLabels()
        blockPromptConfirm.setOnClickListener { blockWord() }
        blockPromptCancel.setOnClickListener {
            dismissBlockPrompt()
            updateSuggestionBar()
        }

        keyboardRootView = view
        applyKeyboardTheme()
        applyKeyboardFont()
        applyDisplaySizes()
        // The texts in the top bar are fitted to its width
        previewContainer.addOnLayoutChangeListener { bar, left, _, right, _, oldLeft, _, oldRight, _ ->
            if (right - left != oldRight - oldLeft) bar.post { updateLivePreview() }
        }

        leftJoystick.setOnTouchListener { v, event ->
            v.performClick()
            dispatchTouchToStateMachine(event, isLeft = true, joystick = leftJoystick)
            true
        }

        rightJoystick.setOnTouchListener { v, event ->
            v.performClick()
            dispatchTouchToStateMachine(event, isLeft = false, joystick = rightJoystick)
            true
        }

        emojiButton.setOnClickListener {
            stateMachine.toggleEmojiPanel()
        }

        numpadButton.setOnClickListener {
            stateMachine.toggleNumpad()
        }

        gamerButton.setOnClickListener {
            stateMachine.toggleGamerWheel()
        }

        //Setting
        val settingsBtn = view.findViewById<ImageButton>(R.id.btn_settings)
        settingsBtn?.setOnClickListener {
            val intent = Intent(this, SettingsActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            startActivity(intent)
        }

        // Keep the keyboard above the navigation bar and above the hide and switch buttons that Android draws there
        ViewCompat.setOnApplyWindowInsetsListener(view) { v, insets ->
            // Android reports the bar with those two buttons as a caption bar
            val navBarInsets = insets.getInsets(
                WindowInsetsCompat.Type.navigationBars() or WindowInsetsCompat.Type.captionBar()
            )
            v.setPadding(v.paddingLeft, v.paddingTop, v.paddingRight, navBarInsets.bottom)
            insets
        }

        return view
    }
    override fun onGenericMotionEvent(event: MotionEvent): Boolean {
        if (
            event.action == MotionEvent.ACTION_MOVE &&
            event.isFromSource(InputDevice.SOURCE_JOYSTICK) &&
            event.device?.isCompatibleController() == true
        ) {
            val leftX = event.getCenteredAxisValue(MotionEvent.AXIS_X)
            val leftY = event.getCenteredAxisValue(MotionEvent.AXIS_Y)
            val rightX = event.getPreferredAxisValue(MotionEvent.AXIS_Z, MotionEvent.AXIS_RX)
            val rightY = event.getPreferredAxisValue(MotionEvent.AXIS_RZ, MotionEvent.AXIS_RY)

            // The app gets the sticks while the user does not see the keyboard. ERICK only remembers a pushed stick.
            if (!isInputViewShown || !::leftJoystick.isInitialized || !::rightJoystick.isInitialized) {
                if (::stateMachine.isInitialized) {
                    stateMachine.handleControllerInput(leftX, leftY, rightX, rightY, isListening = false)
                }
                return super.onGenericMotionEvent(event)
            }

            // Only here, and not also in the state machine: the thumb needs the same direction
            val effectiveLeftY = if (controllerYAxisInverted) -leftY else leftY
            val effectiveRightY = if (controllerYAxisInverted) -rightY else rightY

            if (stateMachine.isPanelOpen()) {
                leftJoystick.resetThumb()
                rightJoystick.resetThumb()
                currentControllerDeviceId = event.deviceId
                // Also for the other panels: a stick that is pushed when the wheel opens must choose nothing
                dispatchControllerInput(leftX, effectiveLeftY, rightX, effectiveRightY)
                updateGamerWheel()
                updateLivePreview()
                return true
            }

            leftJoystick.updateThumbFromController(leftX, effectiveLeftY, controllerDeadZone)
            rightJoystick.updateThumbFromController(rightX, effectiveRightY, controllerDeadZone)

            currentControllerDeviceId = event.deviceId
            dispatchControllerInput(leftX, effectiveLeftY, rightX, effectiveRightY)
            leftJoystick.keyboardMode = stateMachine.currentMode
            rightJoystick.keyboardMode = stateMachine.currentMode
            updateLivePreview()
            return true
        }

        return super.onGenericMotionEvent(event)
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean {
        val isUsed = controllerButtonPresses.onDown(keyCode, event.repeatCount, isInputViewShown) { button ->
            pressControllerButton(button, event.deviceId)
        }
        return isUsed || super.onKeyDown(keyCode, event)
    }

    override fun onKeyUp(keyCode: Int, event: KeyEvent): Boolean =
        controllerButtonPresses.onUp(keyCode) || super.onKeyUp(keyCode, event)

    private fun pressControllerButton(button: ControllerButton, deviceId: Int): Boolean {
        currentControllerDeviceId = deviceId
        isDispatchingControllerInput = true
        val isUsed = try {
            stateMachine.handleControllerButton(button)
        } finally {
            isDispatchingControllerInput = false
        }
        updateGamerWheel()
        return isUsed
    }

    private fun refreshControllerStatus() {
        val controller = InputDevice.getDeviceIds()
            .asSequence()
            .mapNotNull { InputDevice.getDevice(it) }
            .firstOrNull { it.isCompatibleController() }
        // Another controller can still be there when the one that moved the sticks goes away
        val isUsedControllerGone = currentControllerDeviceId?.let { InputDevice.getDevice(it) == null } ?: false
        connectedControllerName = controller?.name
        currentControllerDeviceId = controller?.id

        if (connectedControllerName == null || isUsedControllerGone) {
            stateMachine.cancelSticks()
            if (::leftJoystick.isInitialized) {
                leftJoystick.resetThumb()
            }
            if (::rightJoystick.isInitialized) {
                rightJoystick.resetThumb()
            }
            updateGamerWheel()
            updateLivePreview()
        }
    }
    private fun InputDevice.isCompatibleController(): Boolean {
        val isGamepad = sources and InputDevice.SOURCE_GAMEPAD == InputDevice.SOURCE_GAMEPAD
        val isJoystick = sources and InputDevice.SOURCE_JOYSTICK == InputDevice.SOURCE_JOYSTICK
        return isGamepad || isJoystick
    }
    private fun MotionEvent.getCenteredAxisValue(axis: Int): Float {
        return getAxisValue(axis).coerceIn(-1f, 1f)
    }

    private fun MotionEvent.getPreferredAxisValue(primaryAxis: Int, fallbackAxis: Int): Float {
        val primary = getCenteredAxisValue(primaryAxis)
        val fallback = getCenteredAxisValue(fallbackAxis)
        return if (abs(primary) >= abs(fallback)) primary else fallback
    }

    private fun dispatchControllerInput(leftX: Float, leftY: Float, rightX: Float, rightY: Float) {
        isDispatchingControllerInput = true
        try {
            stateMachine.handleControllerInput(leftX, leftY, rightX, rightY)
        } finally {
            isDispatchingControllerInput = false
        }
    }

    // --- Core: translate Android touch events and dispatch to the state machine ---
    private fun dispatchTouchToStateMachine(event: MotionEvent, isLeft: Boolean, joystick: JoystickView) {
        if (stateMachine.isPanelOpen()) {
            joystick.resetThumb()
            updateLivePreview()
            return
        }

        // Calculate offset relative to the joystick center
        val dx = event.x - (joystick.width / 2f)
        val dy = event.y - (joystick.height / 2f)

        val actionMasked = event.actionMasked
        val isDownOrMove = actionMasked == MotionEvent.ACTION_DOWN || actionMasked == MotionEvent.ACTION_MOVE
        val isUp = actionMasked == MotionEvent.ACTION_UP
        val isCancelled = actionMasked == MotionEvent.ACTION_CANCEL

        // 1. Update the UI rendering
        if (isDownOrMove) {
            joystick.updateThumb(dx, dy)
        } else if (isUp || isCancelled) {
            joystick.resetThumb()
        }

        // 2. Dispatch data to the cross-platform state machine (it doesn't need to know about MotionEvent)
        if (isCancelled) {
            stateMachine.cancelTouch(isLeft)
        } else {
            stateMachine.handleTouch(dx, dy, isLeft, isDownOrMove, isUp)
        }

        // 3. Update the action-wheel joystick mode (whichever currently shows right-side content)
        val actionJoystick = if (stateMachine.leftHandedMode) leftJoystick else rightJoystick
        actionJoystick.keyboardMode = stateMachine.currentMode

        updateLivePreview()
    }

    private fun isEffectiveDarkMode(): Boolean = isDarkTheme(this, currentThemeMode)

    private fun isPureBlackTheme(): Boolean = currentThemeMode == PreferencesManager.THEME_AMOLED

    private fun applyKeyboardTheme() {
        val root = keyboardRootView ?: return
        val isDark = isEffectiveDarkMode()
        val isPureBlack = isPureBlackTheme()
        val hasPhoto = backgroundPhoto != null

        // Keyboard background
        root.setBackgroundColor(keyboardBackgroundColor(isDark, isPureBlack))
        backgroundView.show(backgroundPhoto, backgroundOverlayColor(backgroundImage, isDark))
        applyNavigationBarTheme(isDark, isPureBlack)

        if (::previewCapsule.isInitialized) previewCapsule.setTheme(isDark, isPureBlack)

        applySuggestionBarSurface(isDark, isPureBlack, hasPhoto)

        // Settings gear: the drawable's own gray is too dark for AMOLED Black and for the dark surface over a photo
        root.findViewById<ImageButton>(R.id.btn_settings)?.let { gear ->
            when {
                isPureBlack -> gear.setColorFilter(AmoledColors.TEXT)
                isDark && hasPhoto -> gear.setColorFilter(Color.parseColor("#BDBDBD"))
                else -> gear.clearColorFilter()
            }
            gear.background = if (hasPhoto) createButtonSurface(isDark, isPureBlack) else null
        }

        // Joystick views
        if (::leftJoystick.isInitialized) {
            leftJoystick.isDarkMode = isDark
            leftJoystick.isPureBlack = isPureBlack
            leftJoystick.invalidate()
        }
        if (::rightJoystick.isInitialized) {
            rightJoystick.isDarkMode = isDark
            rightJoystick.isPureBlack = isPureBlack
            rightJoystick.invalidate()
        }

        if (::emojiButton.isInitialized) {
            val buttonColor = if (isDark) Color.WHITE else Color.parseColor("#333333")
            gamerIcon.setTint(buttonColor)
            listOf(emojiButton, numpadButton, gamerButton).forEach { button ->
                button.setTextColor(buttonColor)
                if (hasPhoto) {
                    button.background = createButtonSurface(isDark, isPureBlack)
                } else {
                    button.setBackgroundResource(themeResource(button, android.R.attr.selectableItemBackgroundBorderless))
                }
            }
        }

        if (::emojiPanel.isInitialized) {
            emojiPanel.setDarkMode(isDark)
            emojiPanel.setPureBlack(isPureBlack)
            emojiPanel.setHasPhoto(hasPhoto)
            numpadPanel.setTheme(isDark, isPureBlack, hasPhoto)
            gamerWheel.setTheme(isDark, isPureBlack, hasPhoto)
        }

        // Re-apply shift indicator colors for the new theme
        if (::leftJoystick.isInitialized) {
            updateShiftIndicator(stateMachine.currentMode)
        }
    }

    /**
     * Android draws its hide and switch buttons below the keyboard, on the theme's color also when there is a photo.
     * Before Android 15 the bar there has its own color, which is black unless the keyboard changes it.
     */
    private fun applyNavigationBarTheme(isDark: Boolean, isPureBlack: Boolean) {
        val dialogWindow = window?.window ?: return
        val isLight = hasLightNavigationBar(isDark, Build.VERSION.SDK_INT)
        @Suppress("DEPRECATION")
        dialogWindow.navigationBarColor =
            if (isLight) keyboardBackgroundColor(isDark, isPureBlack) else Color.BLACK
        WindowCompat.getInsetsController(dialogWindow, dialogWindow.decorView).isAppearanceLightNavigationBars = isLight
    }

    /** The surface of a top bar button over a photo. The space around it keeps the buttons apart. */
    private fun createButtonSurface(isDark: Boolean, isPureBlack: Boolean): Drawable {
        val density = resources.displayMetrics.density
        val inset = (2 * density).toInt()
        val surface = insetSurface(raisedSurfaceColor(isDark, isPureBlack), 10 * density, inset, inset)
        val pressedColor = if (isDark) Color.argb(60, 255, 255, 255) else Color.argb(40, 0, 0, 0)
        return RippleDrawable(ColorStateList.valueOf(pressedColor), surface, null)
    }

    private fun themeResource(view: View, attribute: Int): Int =
        TypedValue().also { view.context.theme.resolveAttribute(attribute, it, true) }.resourceId

    private fun applySuggestionBarSurface(isDark: Boolean, isPureBlack: Boolean, hasPhoto: Boolean) {
        if (!::suggestionBar.isInitialized) return
        applyBarSurface(suggestionBar, isDark, isPureBlack, hasPhoto)
        applyBarSurface(blockPrompt, isDark, isPureBlack, hasPhoto)
        applySuggestionDividers(suggestionBar, isPureBlack)
    }

    private fun applyKeyboardFont() {
        val tf = typefaceFor(this, currentFontPreference)
        if (::leftJoystick.isInitialized) leftJoystick.customTypeface = tf
        if (::rightJoystick.isInitialized) rightJoystick.customTypeface = tf
        if (::previewCapsule.isInitialized) previewCapsule.customTypeface = tf
        if (::emojiPanel.isInitialized) {
            emojiPanel.setTextTypeface(tf)
            numpadPanel.setTextTypeface(tf)
            gamerWheel.setTextTypeface(tf)
        }
        updateLivePreview()
    }

    private fun applyDisplaySizes() {
        if (!::leftJoystick.isInitialized || !::previewCapsule.isInitialized) return
        listOf(leftJoystick, rightJoystick).forEach { joystick ->
            joystick.labelSize = labelSize
            joystick.dialSize = dialSize
            joystick.highEmphasis = highEmphasisPreview
        }
        keyboardContentContainer.dialSize = dialSize
        previewCapsule.previewSize = previewSize
        previewCapsule.highEmphasis = highEmphasisPreview
        updateLivePreview()
    }

    /** Shows on the dials and in the preview what the state machine would type now. Call it after each change there. */
    private fun updateLivePreview() {
        if (!::leftJoystick.isInitialized || !::rightJoystick.isInitialized || !::previewContainer.isInitialized) return

        val letterDir = stateMachine.letterDirection
        val colorDir = stateMachine.actionDirection
        // In left-handed mode the letter dial is the physical right joystick
        leftJoystick.activeDirection = if (stateMachine.leftHandedMode) colorDir else letterDir
        rightJoystick.activeDirection = if (stateMachine.leftHandedMode) letterDir else colorDir

        if (stateMachine.isPanelOpen()) {
            previewCapsule.hide()
            suggestionBar.visibility = View.GONE
            dismissBlockPrompt()
            return
        }

        val logicalPreviewDirs = stateMachine.getDirections()
        val visualPreviewDirs = stateMachine.getPreviewDirections()

        // Determine preview data: left-dial hold, right-dial hold, or nothing
        val previewChars = mutableListOf<LivePreviewView.Character>()
        var highlightIndex = LivePreviewView.NO_HIGHLIGHT

        if (letterDir != Direction.NONE) {
            // Left-dial hold: keep characters in logical chord order even when the 6-section
            // dial is visually rotated, so rows like a-f remain intuitive in the preview bar.
            val chars = stateMachine.getCharactersForDirection(letterDir)
            val charsByDirection = logicalPreviewDirs.mapIndexed { index, dir ->
                dir to chars.getOrNull(index).orEmpty()
            }.toMap()
            for (dirForChar in logicalPreviewDirs) {
                val charStr = charsByDirection[dirForChar].orEmpty()
                if (charStr.isBlank()) continue
                val colorHex = if (stateMachine.getDialSectionMode() == DialSectionMode.SIX_SECTION) ColorPalettes.getColorForDirectionHex6(dirForChar, stateMachine.currentPaletteType) else ColorPalettes.getColorForDirectionHex(dirForChar, stateMachine.currentPaletteType)
                previewChars.add(LivePreviewView.Character(charStr, colorHex))
                if (dirForChar == stateMachine.activeCharacterDirection) {
                    highlightIndex = previewChars.size - 1
                }
            }
        } else if (colorDir != Direction.NONE) {
            // Right-dial-only hold: show character at this color position across all left-dial groups
            val positionCharsByDirection = stateMachine.getCharactersAtPosition(colorDir).toMap()
            val colorHex = if (stateMachine.getDialSectionMode() == DialSectionMode.SIX_SECTION) ColorPalettes.getColorForDirectionHex6(colorDir, stateMachine.currentPaletteType) else ColorPalettes.getColorForDirectionHex(colorDir, stateMachine.currentPaletteType)
            for (dir in visualPreviewDirs) {
                val ch = positionCharsByDirection[dir] ?: continue
                previewChars.add(LivePreviewView.Character(ch, colorHex))
            }
            // No specific highlight for right-dial-only preview
        }

        if (previewChars.isEmpty()) {
            previewCapsule.hide()
            updateSuggestionBar()
            return
        }

        // Hide suggestions while preview is active
        if (::suggestionBar.isInitialized) suggestionBar.visibility = View.GONE
        dismissBlockPrompt()

        previewCapsule.show(previewChars, highlightIndex)
    }

    // ==========================================
    // KeyboardActionDelegate implementation (receive commands from the state machine and execute)
    // ==========================================

    override fun commitText(text: String) {
        currentInputConnection?.commitText(text, 1)
        performHaptic(HapticType.LETTERS)
        playClickSound(soft = true)
    }

    override fun sendInputAction(action: InputAction) {
        if (action == InputAction.DELETE_WORD) {
            deleteWordBackward()
            playClickSound(soft = false)
            return
        }
        val keyCode = when (action) {
            InputAction.SPACE -> KeyEvent.KEYCODE_SPACE
            InputAction.ENTER -> KeyEvent.KEYCODE_ENTER
            InputAction.BACKSPACE -> KeyEvent.KEYCODE_DEL
            InputAction.DELETE_FORWARD -> KeyEvent.KEYCODE_FORWARD_DEL
            InputAction.MOVE_HOME -> KeyEvent.KEYCODE_MOVE_HOME
            InputAction.MOVE_END -> KeyEvent.KEYCODE_MOVE_END
            InputAction.DPAD_UP -> KeyEvent.KEYCODE_DPAD_UP
            InputAction.DPAD_DOWN -> KeyEvent.KEYCODE_DPAD_DOWN
            InputAction.DPAD_LEFT -> KeyEvent.KEYCODE_DPAD_LEFT
            InputAction.DPAD_RIGHT -> KeyEvent.KEYCODE_DPAD_RIGHT
            InputAction.PAGE_UP -> KeyEvent.KEYCODE_PAGE_UP
            InputAction.PAGE_DOWN -> KeyEvent.KEYCODE_PAGE_DOWN
            InputAction.TAB -> KeyEvent.KEYCODE_TAB
            InputAction.TOGGLE_SHIFT, InputAction.TOGGLE_CAPS, InputAction.TOGGLE_SYMBOLS, InputAction.TOGGLE_EMOJI -> -1
            else -> -1
        }

        if (keyCode != -1) {
            currentInputConnection?.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, keyCode))
            currentInputConnection?.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP, keyCode))
            // The caller knows whether a backspace is single or held, and gives the feedback for it
            if (action != InputAction.BACKSPACE) performHaptic(HapticType.UTILITY_KEYS)
            playClickSound(soft = false)
        }
    }

    override fun replaceTextBeforeCursor(charsToDelete: Int, text: String) {
        currentInputConnection?.run {
            beginBatchEdit()
            deleteSurroundingText(charsToDelete, 0)
            commitText(text, 1)
            endBatchEdit()
        }
        performHaptic(HapticType.UTILITY_KEYS)
        playClickSound(soft = false)
    }

    override fun onHapticFeedback(type: HapticType) = performHaptic(type)

    private fun performHaptic(type: HapticType) {
        if (!hapticEnabled) return
        val pulses = type.pattern(hapticLevels[type] ?: type.defaultLevel)
        // A held backspace repeats on a timer, outside the dispatch of the controller input
        if (isDispatchingControllerInput || stateMachine.isBackspaceHeldByController) {
            controllerVibrator()?.play(pulses)
        }
        vibrator.play(pulses)
    }

    private fun controllerVibrator(): Vibrator? {
        val controllerDevice = currentControllerDeviceId?.let { InputDevice.getDevice(it) } ?: return null
        val controllerVibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            controllerDevice.vibratorManager.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            controllerDevice.vibrator
        }
        return controllerVibrator.takeIf { it.hasVibrator() }
    }

    private fun playClickSound(soft: Boolean) {
        if (!soundsEnabled) return
        val volume = if (soft) 0.2f else 0.25f
        audioManager.playSoundEffect(AudioManager.FX_KEYPRESS_STANDARD, volume)
    }

    private fun deleteWordBackward() {
        val ic = currentInputConnection ?: return
        if (!ic.getSelectedText(0).isNullOrEmpty()) {
            ic.commitText("", 1)
            return
        }
        val before = ic.getTextBeforeCursor(64, 0)?.toString() ?: return
        if (before.isEmpty()) return
        // Walk backwards: skip trailing whitespace, then skip word characters
        var i = before.length
        while (i > 0 && before[i - 1].isWhitespace()) i--
        while (i > 0 && !before[i - 1].isWhitespace()) i--
        val charsToDelete = before.length - i
        if (charsToDelete > 0) {
            ic.deleteSurroundingText(charsToDelete, 0)
        }
    }

    override fun onModeChanged(mode: KeyboardMode) {
        if (::leftJoystick.isInitialized) {
            leftJoystick.keyboardMode = mode
        }
        if (::rightJoystick.isInitialized) {
            rightJoystick.keyboardMode = mode
        }
        updatePanelUi(mode)
        updateShiftIndicator(mode)
        updateLivePreview()
    }

    override fun onSuggestionsUpdated(suggestions: List<Suggestion>) {
        // The question is about a suggestion on the bar; new suggestions make it out of date
        if (wordToBlock != null && suggestions != pendingSuggestions) dismissBlockPrompt()
        pendingSuggestions = suggestions
        updateSuggestionBar()
    }

    override fun getCurrentWordPrefix(): String? {
        val before = currentInputConnection?.getTextBeforeCursor(WORD_CONTEXT_LIMIT, 0)?.toString() ?: return null
        if (before.isEmpty()) return ""
        // Walk backward to find the start of the current word
        var i = before.length
        while (i > 0 && (before[i - 1].isLetterOrDigit() || before[i - 1] == '\'')) {
            i--
        }
        return before.substring(i)
    }

    override fun getTextBeforeCursor(maxCharacters: Int): String {
        return currentInputConnection?.getTextBeforeCursor(maxCharacters, 0)?.toString() ?: ""
    }

    override fun loadPredictionProfile(): String {
        return predictionProfileStore.load()
    }

    override fun savePredictionProfile(serializedProfile: String) {
        predictionProfileStore.save(serializedProfile)
    }

    private fun onSuggestionTapped(index: Int) {
        if (index >= pendingSuggestions.size) return
        val suggestion = pendingSuggestions[index].text
        val ic = currentInputConnection ?: return
        // deleteSurroundingText skips a composing region, so it would delete the text before the word
        ic.finishComposingText()
        val result = stateMachine.acceptSuggestion(
            suggestion = suggestion,
            textBeforeCursor = ic.getTextBeforeCursor(WORD_CONTEXT_LIMIT, 0)?.toString() ?: "",
            textAfterCursor = ic.getTextAfterCursor(64, 0)?.toString() ?: ""
        )
        // Delete the partial word
        if (result.charsToDelete > 0) {
            ic.deleteSurroundingText(result.charsToDelete, 0)
        }
        ic.commitText(result.leadingText + result.suggestion + result.trailingText, 1)
        performHaptic(HapticType.SUGGESTIONS)
        stateMachine.refreshAutoCapitalization()
        updateLivePreview()
    }

    private fun updateSuggestionBar() {
        if (!::suggestionBar.isInitialized) return
        if (stateMachine.isPanelOpen()) {
            suggestionBar.visibility = View.GONE
            dismissBlockPrompt()
            return
        }
        if (!stateMachine.areBothDialsAtHome()) dismissBlockPrompt()
        if (wordToBlock != null || blockedMessageJob != null) {
            showBlockPrompt()
            return
        }
        // A locked group keeps its preview, also when an app reports its text late, for example after a rotation
        val showSuggestions = stateMachine.areBothDialsAtHome() &&
            stateMachine.letterDirection == Direction.NONE &&
            pendingSuggestions.isNotEmpty()
        if (showSuggestions) {
            previewCapsule.visibility = View.GONE
            suggestionBar.visibility = View.VISIBLE
            val isDark = isEffectiveDarkMode()
            val textColor = if (isDark) Color.WHITE else Color.parseColor("#333333")
            val contextLabel = suggestionContextLabel()
            suggestionLabel.text = contextLabel
            suggestionLabel.setTextColor(textColor)
            suggestionLabel.visibility = if (contextLabel.isBlank()) View.GONE else View.VISIBLE
            val views = listOf(suggestion1, suggestion2, suggestion3)
            for (i in views.indices) {
                if (i < pendingSuggestions.size) {
                    views[i].text = suggestionText(pendingSuggestions[i])
                    views[i].contentDescription = suggestionDescription(pendingSuggestions[i], currentLanguageKey)
                    views[i].setTextColor(textColor)
                    views[i].visibility = View.VISIBLE
                } else {
                    views[i].text = ""
                    views[i].visibility = View.INVISIBLE
                }
            }
            fitSuggestions(suggestionBar, views, previewSize)
        } else {
            suggestionBar.visibility = View.GONE
        }
    }

    private fun suggestionContextLabel(): String = ""

    // --- Block a suggested word (ERICK-164) ---

    /** Asks before it blocks, so that a long-press by accident changes nothing. */
    private fun askToBlockSuggestion(index: Int): Boolean {
        val suggestion = pendingSuggestions.getOrNull(index)?.text ?: return false
        dismissBlockPrompt()
        wordToBlock = suggestion
        updateSuggestionBar()
        return true
    }

    private fun blockWord() {
        val word = wordToBlock ?: return
        wordToBlock = null
        serviceScope.launch { preferencesManager.addBlockedWord(word) }
        blockedMessageJob = serviceScope.launch {
            delay(BLOCKED_MESSAGE_MS)
            dismissBlockPrompt()
            updateSuggestionBar()
        }
        updateSuggestionBar()
    }

    private fun dismissBlockPrompt() {
        wordToBlock = null
        blockedMessageJob?.cancel()
        blockedMessageJob = null
        if (::blockPrompt.isInitialized) blockPrompt.visibility = View.GONE
    }

    /** Shows the question for [wordToBlock], or "Blocked" when the user has answered it. */
    private fun showBlockPrompt() {
        val word = wordToBlock
        val textColor = if (isEffectiveDarkMode()) Color.WHITE else Color.parseColor("#333333")
        blockPromptText.text = if (word != null) {
            "${erickText(currentLanguageKey, "Block")} \"$word\"?"
        } else {
            erickText(currentLanguageKey, "Blocked")
        }
        blockPromptConfirm.text = erickText(currentLanguageKey, "Block")
        blockPromptCancel.text = erickText(currentLanguageKey, "Cancel")
        listOf(blockPromptText, blockPromptConfirm, blockPromptCancel).forEach { it.setTextColor(textColor) }
        val buttonVisibility = if (word != null) View.VISIBLE else View.GONE
        blockPromptConfirm.visibility = buttonVisibility
        blockPromptCancel.visibility = buttonVisibility
        fitBlockPrompt(
            blockPrompt, blockPromptText, listOf(blockPromptConfirm, blockPromptCancel), previewSize,
            isNarrowBar = gamerMode,
        )
        previewCapsule.visibility = View.GONE
        suggestionBar.visibility = View.GONE
        blockPrompt.visibility = View.VISIBLE
    }

    /** Names the long-press for screen readers. */
    private fun updateBlockActionLabels() {
        val label = erickText(currentLanguageKey, "Block this word")
        listOf(suggestion1, suggestion2, suggestion3).forEach { view ->
            ViewCompat.replaceAccessibilityAction(view, AccessibilityActionCompat.ACTION_LONG_CLICK, label, null)
        }
    }

    private fun updateShiftIndicator(mode: KeyboardMode) {
        if (!::shiftIndicator.isInitialized) return
        val isDark = isEffectiveDarkMode()
        when (mode) {
            KeyboardMode.SHIFTED -> showFloatingModeBadge(
                text = "↑",
                textColor = if (isDark) Color.WHITE else Color.DKGRAY,
                contentDescription = erickText(currentLanguageKey, "Shift mode active"),
            )
            KeyboardMode.CAPS_LOCKED -> showFloatingModeBadge(
                text = "↑↑",
                textColor = Color.parseColor("#D32F2F"),
                contentDescription = erickText(currentLanguageKey, "Caps Lock active"),
            )
            KeyboardMode.SYMBOLS -> showFloatingModeBadge(
                text = "#",
                textColor = Color.parseColor("#FF6F00"),
                contentDescription = erickText(currentLanguageKey, "Symbols mode active"),
            )
            KeyboardMode.SYMBOLS_SHIFTED -> showFloatingModeBadge(
                text = "#↑",
                textColor = Color.parseColor("#FF6F00"),
                contentDescription = erickText(currentLanguageKey, "Symbols shifted mode active"),
            )
            else -> {
                shiftIndicator.visibility = View.GONE
            }
        }
    }

    private fun updatePanelUi(mode: KeyboardMode) {
        if (!::emojiButton.isInitialized) return

        val isEmojiMode = mode == KeyboardMode.EMOJI
        val isNumpadMode = mode == KeyboardMode.NUMPAD
        val isWheelOpen = mode == KeyboardMode.GAMER
        emojiButton.text = if (isEmojiMode) "ABC" else "😀"
        emojiButton.typeface = if (isEmojiMode) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
        fitButtonText(emojiButton, if (isEmojiMode) 12f else 20f, fromXml = false)
        emojiButton.contentDescription = erickText(
            currentLanguageKey,
            if (isEmojiMode) "emoji_button_back_abc" else "emoji_button_open",
        )
        numpadButton.text = if (isNumpadMode) "ABC" else "123"
        fitButtonText(numpadButton, 12f, fromXml = true)
        numpadButton.contentDescription = erickText(
            currentLanguageKey,
            if (isNumpadMode) "Return to keyboard" else "Open number pad",
        )
        gamerButton.text = if (isWheelOpen) "ABC" else ""
        fitButtonText(gamerButton, 12f, fromXml = true)
        gamerButton.foreground = if (isWheelOpen) null else gamerIcon
        gamerButton.contentDescription = erickText(
            currentLanguageKey,
            if (isWheelOpen) "Return to keyboard" else "Open phrase wheel",
        )

        if (::emojiPanel.isInitialized) {
            if (!isEmojiMode) {
                emojiPanel.dismissTonePicker()
            }
            emojiPanel.visibility = if (isEmojiMode) View.VISIBLE else View.GONE
            emojiPanel.setRecentEmojis(recentEmojisProvider.recentEmojis.value)
        }
        if (::numpadPanel.isInitialized) {
            if (!isNumpadMode) numpadPanel.showFirstPage()
            numpadPanel.visibility = if (isNumpadMode) View.VISIBLE else View.GONE
        }
        if (::gamerWheel.isInitialized) {
            gamerWheel.visibility = if (isWheelOpen) View.VISIBLE else View.GONE
            updateGamerWheel()
        }
        if (::joystickRow.isInitialized) {
            joystickRow.visibility = if (isEmojiMode || isNumpadMode || isWheelOpen) View.GONE else View.VISIBLE
        }

        // Not for Shift or Symbols: a finger can still hold a dial then
        if (isEmojiMode || isNumpadMode) {
            if (::leftJoystick.isInitialized) leftJoystick.resetThumb()
            if (::rightJoystick.isInitialized) rightJoystick.resetThumb()
        }

        if (isEmojiMode) {
            stopEmojiBackspaceRepeat()
        }
    }

    /** The button is only there in gamer mode, and then the texts in the top bar get less room. */
    private fun applyGamerButton() {
        if (!::gamerButton.isInitialized) return
        gamerButton.visibility = if (gamerMode) View.VISIBLE else View.GONE
        previewCapsule.hasWheelButton = gamerMode
        val textStart = resources.getDimensionPixelSize(
            if (gamerMode) R.dimen.top_bar_text_start_gamer else R.dimen.top_bar_text_start
        )
        listOf(suggestionBar, blockPrompt).forEach { bar ->
            bar.updateLayoutParams<FrameLayout.LayoutParams> { marginStart = textStart }
        }
    }

    private fun updateGamerWheel() {
        if (::gamerWheel.isInitialized) gamerWheel.show(stateMachine.getGamerWheel())
    }

    private fun showFloatingModeBadge(text: String, textColor: Int, contentDescription: String) {
        val isDark = isEffectiveDarkMode()
        shiftIndicator.text = text
        shiftIndicator.setTextColor(textColor)
        shiftIndicator.typeface = Typeface.DEFAULT_BOLD
        // The badge is as wide as its text, so only its height limits the size
        fitInBox(shiftIndicator, 15f, Float.MAX_VALUE, shiftIndicator.layoutParams.height.toFloat(), fromXml = true)
        shiftIndicator.background = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = 999f * resources.displayMetrics.density
            setColor(
                when {
                    isPureBlackTheme() -> AmoledColors.RAISED
                    isDark -> Color.parseColor("#2D2F31")
                    else -> Color.WHITE
                },
            )
        }
        shiftIndicator.visibility = View.VISIBLE
        shiftIndicator.contentDescription = contentDescription
    }

    private fun fitButtonText(button: TextView, sizeSp: Float, fromXml: Boolean) {
        // The space around the surface that the button has over a photo
        val inset = 2 * resources.displayMetrics.density
        val box = button.layoutParams
        fitInBox(button, sizeSp, box.width - 2 * inset, box.height - 2 * inset, fromXml)
    }

    private fun startEmojiBackspaceRepeat() {
        stopEmojiBackspaceRepeat()
        sendInputAction(InputAction.BACKSPACE)
        performHaptic(HapticType.UTILITY_KEYS)
        emojiBackspaceRepeatJob = serviceScope.launch {
            delay(300L)
            var elapsed = 0L
            while (elapsed < 1200L) {
                sendInputAction(InputAction.BACKSPACE)
                performHaptic(HapticType.HELD_DELETE)
                delay(100L)
                elapsed += 100L
            }

            elapsed = 0L
            while (elapsed < 1500L) {
                sendInputAction(InputAction.DELETE_WORD)
                performHaptic(HapticType.HELD_DELETE)
                delay(200L)
                elapsed += 200L
            }

            while (true) {
                sendInputAction(InputAction.DELETE_WORD)
                performHaptic(HapticType.HELD_DELETE)
                delay(100L)
            }
        }
    }

    private fun stopEmojiBackspaceRepeat() {
        emojiBackspaceRepeatJob?.cancel()
        emojiBackspaceRepeatJob = null
    }

    /** ERICK learns nothing in a password, or in a field that asks for that, such as one in a private browser tab. */
    private fun applyPrivateField(isSameField: Boolean, restarting: Boolean) {
        val inputType = currentInputEditorInfo?.inputType ?: 0
        val imeOptions = currentInputEditorInfo?.imeOptions ?: 0
        val wasPrivate = stateMachine.isPrivateField
        // After a rotation, a start without an editor can come before the field, and it knows nothing about the text
        val isStartWithoutEditor = !restarting && inputType == InputType.TYPE_NULL
        val hasText = isSameField && wasPrivate && (isStartWithoutEditor || fieldMayHaveText())
        isPasswordField = isPasswordType(inputType) || staysProtected(isPasswordField, isSameField, hasText)
        stateMachine.setPrivateField(
            isPrivateType(inputType, imeOptions) || staysProtected(wasPrivate, isSameField, hasText)
        )
    }

    /** An app that does not answer gives null. That counts as text, so that a password stays protected. */
    private fun fieldMayHaveText(): Boolean {
        val ic = currentInputConnection ?: return false
        return ic.getTextBeforeCursor(1, 0)?.isEmpty() != true ||
            ic.getTextAfterCursor(1, 0)?.isEmpty() != true ||
            !ic.getSelectedText(0).isNullOrEmpty()
    }

    /** A password must not start with a capital that the user did not choose. */
    private fun applyAutoCapitalization() {
        val enabled = autoCapitalizationPreference && !isPasswordField
        // Each call forgets that the user turned an automatic Shift off
        if (enabled == autoCapitalizationApplied) return
        autoCapitalizationApplied = enabled
        stateMachine.setAutoCapitalizationEnabled(enabled)
    }

    /** Two spaces must stay two spaces in a password, an email address or a web address. */
    private fun applyDoubleSpacePeriod() {
        stateMachine.setDoubleSpacePeriodEnabled(
            doubleSpacePeriodPreference && !isLiteralTextField(currentInputEditorInfo?.inputType ?: 0)
        )
    }

    private fun isLiteralTextField(inputType: Int): Boolean =
        isPasswordField ||
            ((inputType and InputType.TYPE_MASK_CLASS) == InputType.TYPE_CLASS_TEXT &&
                (inputType and InputType.TYPE_MASK_VARIATION) in ADDRESS_VARIATIONS)

    /** Call it once for each start of a field. */
    private fun isNewField(restarting: Boolean): Boolean {
        val info = currentInputEditorInfo
        return fieldStarts.isNewField(
            packageName = info?.packageName,
            fieldId = info?.fieldId ?: 0,
            hasEditor = info != null && info.inputType != InputType.TYPE_NULL,
            restarting = restarting,
            nowMs = SystemClock.elapsedRealtime(),
        )
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        fieldStarts.onOrientation(newConfig.orientation, SystemClock.elapsedRealtime())
        super.onConfigurationChanged(newConfig)
    }

    // --- Prevent fullscreen extract mode (four-layer firewall — keep as-is) ---
    override fun onStartInput(attribute: EditorInfo?, restarting: Boolean) {
        attribute?.let { it.imeOptions = it.imeOptions or EditorInfo.IME_FLAG_NO_EXTRACT_UI }
        super.onStartInput(attribute, restarting)
        if (::stateMachine.isInitialized) {
            val isNewField = isNewField(restarting)
            applyPrivateField(isSameField = !isNewField, restarting)
            if (isNewField) stateMachine.startNewField() else stateMachine.refreshCurrentWord()
            applyAutoCapitalization()
            applyDoubleSpacePeriod()
            stateMachine.refreshAutoCapitalization()
        }
    }
    override fun onUpdateSelection(
        oldSelStart: Int,
        oldSelEnd: Int,
        newSelStart: Int,
        newSelEnd: Int,
        candidatesStart: Int,
        candidatesEnd: Int
    ) {
        super.onUpdateSelection(oldSelStart, oldSelEnd, newSelStart, newSelEnd, candidatesStart, candidatesEnd)
        // These positions can be older than the text, so the state machine reads the text itself. It does this later,
        // because in ERICK's own app this call can come inside commitText, before the state machine has the new letter.
        serviceScope.launch { stateMachine.refreshCurrentWord() }
    }
    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        info?.let { it.imeOptions = it.imeOptions or EditorInfo.IME_FLAG_NO_EXTRACT_UI }
        super.onStartInputView(info, restarting)
        if (::stateMachine.isInitialized) {
            stateMachine.refreshPredictionProfile()
            stateMachine.refreshAutoCapitalization()
            dismissBlockPrompt()
            updateLivePreview()
        }
    }
    override fun onWindowHidden() {
        super.onWindowHidden()
        if (!::stateMachine.isInitialized) return
        stateMachine.endInputOfHiddenKeyboard()
        if (::leftJoystick.isInitialized) leftJoystick.resetThumb()
        if (::rightJoystick.isInitialized) rightJoystick.resetThumb()
        updateLivePreview()
    }
    override fun onEvaluateFullscreenMode(): Boolean = false
    override fun onUpdateExtractingVisibility(ei: EditorInfo?) { setExtractViewShown(false) }
    override fun onEvaluateInputViewShown(): Boolean {
        super.onEvaluateInputViewShown()
        return true
    }

    private companion object {
        const val BLOCKED_MESSAGE_MS = 1_500L

        // More than the longest word that ERICK learns, so that the end of a longer one is not taken for a word
        const val WORD_CONTEXT_LIMIT = 128

        val ADDRESS_VARIATIONS = setOf(
            InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS,
            InputType.TYPE_TEXT_VARIATION_WEB_EMAIL_ADDRESS,
            InputType.TYPE_TEXT_VARIATION_URI
        )
    }
}

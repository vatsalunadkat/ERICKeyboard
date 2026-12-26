package com.vatoo.erick

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.vatoo.erick.shared.ControllerInputProcessor
import com.vatoo.erick.shared.CustomLayoutStorage
import com.vatoo.erick.shared.CustomPalette
import com.vatoo.erick.shared.DialSizePreset
import com.vatoo.erick.shared.GamerPhraseGroup
import com.vatoo.erick.shared.GamerPhrases
import com.vatoo.erick.shared.HapticLevel
import com.vatoo.erick.shared.HapticType
import com.vatoo.erick.shared.KeyboardBackground
import com.vatoo.erick.shared.KeyboardHeightScale
import com.vatoo.erick.shared.KeyboardLanguage
import com.vatoo.erick.shared.LessonPause
import com.vatoo.erick.shared.LessonSettings
import com.vatoo.erick.shared.LessonSettingsUpdate
import com.vatoo.erick.shared.PracticeLessonSetup
import com.vatoo.erick.shared.SetupWizard
import com.vatoo.erick.shared.SetupWizardSetting
import com.vatoo.erick.shared.SetupWizardSettings
import com.vatoo.erick.shared.TextSizePreset
import com.vatoo.erick.shared.WordBlocklist
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

/** The photo behind the keyboard. [version] names the folder with the stored copies, and 0 means that there is none. */
data class BackgroundImageSettings(
    val version: Long = 0,
    val overlayPercent: Int = KeyboardBackground.DEFAULT_OVERLAY_PERCENT,
    val overlayStyle: String = KeyboardBackground.OVERLAY_AUTO,
    val blur: Int = KeyboardBackground.DEFAULT_BLUR,
)

class PreferencesManager(private val context: Context) {
    companion object {
        private val LAYOUT_TYPE_KEY = stringPreferencesKey("layout_type")
        private val DARK_THEME_KEY = booleanPreferencesKey("dark_theme")
        private val THEME_MODE_KEY = stringPreferencesKey("theme_mode")
        private val COLORBLIND_MODE_KEY = booleanPreferencesKey("colorblind_mode")
        private val COLOR_PALETTE_KEY = stringPreferencesKey("color_palette")
        private val KEYBOARD_LANGUAGE_KEY = stringPreferencesKey("keyboard_language")
        private val LEFT_HANDED_MODE_KEY = booleanPreferencesKey("left_handed_mode")
        private val CUSTOM_LAYOUT_ID_KEY = stringPreferencesKey("custom_layout_id")
        private val CUSTOM_LAYOUTS_JSON_KEY = stringPreferencesKey("custom_layouts_json")
        private val FONT_PREFERENCE_KEY = stringPreferencesKey("font_preference")
        private val KEYBOARD_HEIGHT_SCALE_KEY = floatPreferencesKey("keyboard_height_scale")
        private val LABEL_SIZE_KEY = stringPreferencesKey("label_size")
        private val PREVIEW_SIZE_KEY = stringPreferencesKey("preview_size")
        private val DIAL_SIZE_KEY = stringPreferencesKey("dial_size")
        private val HIGH_EMPHASIS_PREVIEW_KEY = booleanPreferencesKey("high_emphasis_preview")
        private val CUSTOM_PALETTE_COLORS_KEY = stringPreferencesKey("custom_palette_colors")
        private val HAPTIC_FEEDBACK_KEY = booleanPreferencesKey("haptic_feedback")
        private val TYPING_SOUNDS_KEY = booleanPreferencesKey("typing_sounds")
        private val AUTO_CAPITALIZATION_KEY = booleanPreferencesKey("auto_capitalization")
        private val DOUBLE_SPACE_PERIOD_KEY = booleanPreferencesKey("double_space_period")
        private val INPUT_MODE_KEY = stringPreferencesKey("input_mode")
        private val GAMER_MODE_KEY = booleanPreferencesKey("gamer_mode")
        private val SEND_AT_ONCE_KEY = booleanPreferencesKey("send_at_once")
        private val GAMER_PHRASES_KEY = stringPreferencesKey("gamer_phrases")
        private val PREDICTION_DOMAIN_KEY = stringPreferencesKey("prediction_domain")
        private val SIX_SECTION_DIAL_KEY = booleanPreferencesKey("six_section_dial")
        private val CONTROLLER_DEAD_ZONE_KEY = floatPreferencesKey("controller_dead_zone")
        private val CONTROLLER_Y_AXIS_INVERTED_KEY = booleanPreferencesKey("controller_y_axis_inverted")
        private val ONBOARDING_COMPLETED_KEY = booleanPreferencesKey("onboarding_completed")
        private val ONBOARDING_DISMISSED_KEY = booleanPreferencesKey("onboarding_dismissed")
        private val ONBOARDING_STEP_KEY = intPreferencesKey("onboarding_step")
        private val PRACTICE_ATTEMPTED_LESSONS_KEY = stringSetPreferencesKey("practice_attempted_lessons")
        private val PRACTICE_COMPLETED_LESSONS_KEY = stringSetPreferencesKey("practice_completed_lessons")
        private val LESSON_SETTINGS_KEY = stringPreferencesKey("lesson_settings")
        private val BACKGROUND_IMAGE_VERSION_KEY = longPreferencesKey("background_image_version")
        private val BACKGROUND_OVERLAY_PERCENT_KEY = intPreferencesKey("background_overlay_percent")
        private val BACKGROUND_OVERLAY_STYLE_KEY = stringPreferencesKey("background_overlay_style")
        private val BACKGROUND_BLUR_KEY = intPreferencesKey("background_blur")

        const val LAYOUT_LOGICAL = "logical"
        const val LAYOUT_EFFICIENCY = "efficiency"
        const val LAYOUT_CUSTOM = "custom"

        const val THEME_SYSTEM = "system"
        const val THEME_LIGHT = "light"
        const val THEME_DARK = "dark"
        const val THEME_AMOLED = "amoled"

        const val FONT_SYSTEM = "system"
        const val FONT_VERDANA = "verdana"
        const val FONT_GEORGIA = "georgia"
        const val FONT_OPENDYSLEXIC = "opendyslexic"

        const val PALETTE_OKABE_ITO = "okabe_ito"
        const val PALETTE_DEUTERANOPIA = "deuteranopia"
        const val PALETTE_PROTANOPIA = "protanopia"
        const val PALETTE_TRITANOPIA = "tritanopia"
        const val PALETTE_PASTEL = "pastel"
        const val PALETTE_CUSTOM = "custom"

        const val LANGUAGE_ENGLISH = "english"
        const val LANGUAGE_SPANISH = "spanish"
        const val LANGUAGE_PORTUGUESE = "portuguese"
        const val LANGUAGE_FRENCH = "french"
        const val LANGUAGE_GERMAN = "german"
        const val LANGUAGE_ITALIAN = "italian"
        const val LANGUAGE_NORWEGIAN_BOKMAL = "norwegian_bokmal"
        const val LANGUAGE_DANISH = "danish"
        const val LANGUAGE_SWEDISH = "swedish"
        const val LANGUAGE_FINNISH = "finnish"

        const val DEFAULT_CUSTOM_COLORS = CustomPalette.DEFAULT_COLORS

        const val INPUT_MODE_INSTANT = "instant"
        const val INPUT_MODE_CONFIRM = "confirm"
        const val INPUT_MODE_ASSISTED = "assisted"

        const val PREDICTION_DOMAIN_GENERAL = "general"
        const val PREDICTION_DOMAIN_CONVERSATION = "conversation"
        const val PREDICTION_DOMAIN_PRODUCTIVITY = "productivity"
        const val PREDICTION_DOMAIN_ACCESSIBILITY = "accessibility"
        const val PREDICTION_DOMAIN_GAMING = "gaming"

        const val DEFAULT_CONTROLLER_DEAD_ZONE = ControllerInputProcessor.DEFAULT_DEAD_ZONE

        private fun hapticLevelKey(type: HapticType) = stringPreferencesKey(type.preferenceKey)
    }

    val layoutType: Flow<String> = context.dataStore.data
        .map { preferences ->
            preferences[LAYOUT_TYPE_KEY] ?: LAYOUT_LOGICAL
        }

    val darkTheme: Flow<Boolean> = context.dataStore.data
        .map { preferences ->
            preferences[DARK_THEME_KEY] ?: false
        }

    val themeMode: Flow<String> = context.dataStore.data
        .map { preferences ->
            preferences[THEME_MODE_KEY] ?: THEME_SYSTEM
        }

    val colorblindMode: Flow<Boolean> = context.dataStore.data
        .map { preferences ->
            preferences[COLORBLIND_MODE_KEY] ?: false
        }

    val colorPalette: Flow<String> = context.dataStore.data
        .map { preferences ->
            preferences[COLOR_PALETTE_KEY] ?: PALETTE_OKABE_ITO
        }

    val keyboardLanguage: Flow<String> = context.dataStore.data
        .map { preferences ->
            preferences[KEYBOARD_LANGUAGE_KEY] ?: LANGUAGE_ENGLISH
        }

    val leftHandedMode: Flow<Boolean> = context.dataStore.data
        .map { preferences ->
            preferences[LEFT_HANDED_MODE_KEY] ?: false
        }

    val customLayoutId: Flow<String> = context.dataStore.data
        .map { preferences ->
            preferences[CUSTOM_LAYOUT_ID_KEY] ?: ""
        }

    val fontPreference: Flow<String> = context.dataStore.data
        .map { preferences ->
            preferences[FONT_PREFERENCE_KEY] ?: FONT_SYSTEM
        }

    val keyboardHeightScale: Flow<Float> = context.dataStore.data
        .map { preferences ->
            KeyboardHeightScale.normalize(preferences[KEYBOARD_HEIGHT_SCALE_KEY] ?: KeyboardHeightScale.DEFAULT)
        }

    val labelSize: Flow<TextSizePreset> = context.dataStore.data
        .map { preferences -> TextSizePreset.fromKey(preferences[LABEL_SIZE_KEY]) }

    val previewSize: Flow<TextSizePreset> = context.dataStore.data
        .map { preferences -> TextSizePreset.fromKey(preferences[PREVIEW_SIZE_KEY]) }

    val dialSize: Flow<DialSizePreset> = context.dataStore.data
        .map { preferences -> DialSizePreset.fromKey(preferences[DIAL_SIZE_KEY]) }

    val highEmphasisPreview: Flow<Boolean> = context.dataStore.data
        .map { preferences -> preferences[HIGH_EMPHASIS_PREVIEW_KEY] ?: false }

    val customPaletteColors: Flow<String> = context.dataStore.data
        .map { preferences ->
            preferences[CUSTOM_PALETTE_COLORS_KEY] ?: DEFAULT_CUSTOM_COLORS
        }

    val hapticFeedback: Flow<Boolean> = context.dataStore.data
        .map { preferences ->
            preferences[HAPTIC_FEEDBACK_KEY] ?: false
        }

    val hapticLevels: Flow<Map<HapticType, HapticLevel>> = context.dataStore.data
        .map { preferences ->
            HapticType.entries.associateWith { type -> type.levelForKey(preferences[hapticLevelKey(type)]) }
        }

    val typingSounds: Flow<Boolean> = context.dataStore.data
        .map { preferences ->
            preferences[TYPING_SOUNDS_KEY] ?: false
        }

    val autoCapitalization: Flow<Boolean> = context.dataStore.data
        .map { preferences ->
            preferences[AUTO_CAPITALIZATION_KEY] ?: true
        }

    val doubleSpacePeriod: Flow<Boolean> = context.dataStore.data
        .map { preferences ->
            preferences[DOUBLE_SPACE_PERIOD_KEY] ?: true
        }

    val inputMode: Flow<String> = context.dataStore.data
        .map { preferences ->
            preferences[INPUT_MODE_KEY] ?: INPUT_MODE_INSTANT
        }

    val gamerMode: Flow<Boolean> = context.dataStore.data
        .map { preferences ->
            preferences[GAMER_MODE_KEY] ?: false
        }

    val sendAtOnce: Flow<Boolean> = context.dataStore.data
        .map { preferences ->
            preferences[SEND_AT_ONCE_KEY] ?: false
        }

    /** The changes of the user, as [GamerPhrases] stores them. */
    val gamerPhrases: Flow<String> = context.dataStore.data
        .map { preferences ->
            preferences[GAMER_PHRASES_KEY] ?: ""
        }

    val predictionDomain: Flow<String> = context.dataStore.data
        .map { preferences ->
            preferences[PREDICTION_DOMAIN_KEY] ?: PREDICTION_DOMAIN_GENERAL
        }

    val sixSectionDial: Flow<Boolean> = context.dataStore.data
        .map { preferences ->
            preferences[SIX_SECTION_DIAL_KEY] ?: false
        }

    val controllerDeadZone: Flow<Float> = context.dataStore.data
        .map { preferences ->
            preferences[CONTROLLER_DEAD_ZONE_KEY] ?: DEFAULT_CONTROLLER_DEAD_ZONE
        }

    val controllerYAxisInverted: Flow<Boolean> = context.dataStore.data
        .map { preferences ->
            preferences[CONTROLLER_Y_AXIS_INVERTED_KEY] ?: false
        }

    val onboardingCompleted: Flow<Boolean> = context.dataStore.data
        .map { preferences ->
            preferences[ONBOARDING_COMPLETED_KEY] ?: false
        }

    val onboardingDismissed: Flow<Boolean> = context.dataStore.data
        .map { preferences ->
            preferences[ONBOARDING_DISMISSED_KEY] ?: false
        }

    val onboardingStep: Flow<Int> = context.dataStore.data
        .map { preferences ->
            preferences[ONBOARDING_STEP_KEY] ?: 0
        }

    val practiceAttemptedLessons: Flow<Set<String>> = context.dataStore.data
        .map { preferences ->
            preferences[PRACTICE_ATTEMPTED_LESSONS_KEY] ?: emptySet()
        }

    val practiceCompletedLessons: Flow<Set<String>> = context.dataStore.data
        .map { preferences ->
            preferences[PRACTICE_COMPLETED_LESSONS_KEY] ?: emptySet()
        }

    /** The stored text of [LessonSettings], or null when no lesson is open. */
    val lessonSettings: Flow<String?> = context.dataStore.data
        .map { preferences -> preferences[LESSON_SETTINGS_KEY] }

    val recentEmojis: Flow<String> = context.typedContentStore.data
        .map { preferences ->
            preferences[RECENT_EMOJIS_KEY] ?: "[]"
        }

    val blockedWords: Flow<Set<String>> = context.typedContentStore.data
        .map { preferences ->
            preferences[BLOCKED_WORDS_KEY] ?: emptySet()
        }

    val backgroundImage: Flow<BackgroundImageSettings> = context.dataStore.data
        .map { preferences ->
            BackgroundImageSettings(
                version = preferences[BACKGROUND_IMAGE_VERSION_KEY] ?: 0,
                overlayPercent = KeyboardBackground.overlayPercent(preferences[BACKGROUND_OVERLAY_PERCENT_KEY]),
                overlayStyle = KeyboardBackground.overlayStyle(preferences[BACKGROUND_OVERLAY_STYLE_KEY]),
                blur = KeyboardBackground.blur(preferences[BACKGROUND_BLUR_KEY]),
            )
        }
        .distinctUntilChanged()

    suspend fun setLayoutType(layoutType: String) {
        context.dataStore.edit { preferences ->
            preferences[LAYOUT_TYPE_KEY] = layoutType
        }
    }

    suspend fun setDarkTheme(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[DARK_THEME_KEY] = enabled
        }
    }

    suspend fun setThemeMode(mode: String) {
        context.dataStore.edit { preferences ->
            preferences[THEME_MODE_KEY] = mode
        }
    }

    suspend fun setColorblindMode(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[COLORBLIND_MODE_KEY] = enabled
        }
    }

    suspend fun setColorPalette(palette: String) {
        context.dataStore.edit { preferences ->
            preferences[COLOR_PALETTE_KEY] = palette
        }
    }

    suspend fun setKeyboardLanguage(language: String) {
        context.dataStore.edit { preferences ->
            preferences[KEYBOARD_LANGUAGE_KEY] = language
        }
    }

    suspend fun setLeftHandedMode(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[LEFT_HANDED_MODE_KEY] = enabled
        }
    }

    suspend fun setCustomLayoutId(id: String) {
        context.dataStore.edit { preferences ->
            preferences[CUSTOM_LAYOUT_ID_KEY] = id
        }
    }

    suspend fun setFontPreference(font: String) {
        context.dataStore.edit { preferences ->
            preferences[FONT_PREFERENCE_KEY] = font
        }
    }

    suspend fun setKeyboardHeightScale(scale: Float) {
        context.dataStore.edit { preferences ->
            preferences[KEYBOARD_HEIGHT_SCALE_KEY] = KeyboardHeightScale.normalize(scale)
        }
    }

    suspend fun setLabelSize(size: TextSizePreset) {
        context.dataStore.edit { preferences ->
            preferences[LABEL_SIZE_KEY] = size.key
        }
    }

    suspend fun setPreviewSize(size: TextSizePreset) {
        context.dataStore.edit { preferences ->
            preferences[PREVIEW_SIZE_KEY] = size.key
        }
    }

    suspend fun setDialSize(size: DialSizePreset) {
        context.dataStore.edit { preferences ->
            preferences[DIAL_SIZE_KEY] = size.key
        }
    }

    suspend fun setHighEmphasisPreview(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[HIGH_EMPHASIS_PREVIEW_KEY] = enabled
        }
    }

    suspend fun setCustomPaletteColors(colors: String) {
        context.dataStore.edit { preferences ->
            preferences[CUSTOM_PALETTE_COLORS_KEY] = colors
        }
    }

    suspend fun setHapticFeedback(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[HAPTIC_FEEDBACK_KEY] = enabled
        }
    }

    suspend fun setHapticLevel(type: HapticType, level: HapticLevel) {
        context.dataStore.edit { preferences ->
            preferences[hapticLevelKey(type)] = level.key
        }
    }

    suspend fun resetHapticLevels() {
        context.dataStore.edit { preferences ->
            HapticType.entries.forEach { type -> preferences.remove(hapticLevelKey(type)) }
        }
    }

    suspend fun setTypingSounds(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[TYPING_SOUNDS_KEY] = enabled
        }
    }

    suspend fun setAutoCapitalization(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[AUTO_CAPITALIZATION_KEY] = enabled
        }
    }

    suspend fun setDoubleSpacePeriod(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[DOUBLE_SPACE_PERIOD_KEY] = enabled
        }
    }

    suspend fun setInputMode(mode: String) {
        context.dataStore.edit { preferences ->
            preferences[INPUT_MODE_KEY] = mode
        }
    }

    suspend fun setGamerMode(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[GAMER_MODE_KEY] = enabled
        }
    }

    suspend fun setSendAtOnce(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[SEND_AT_ONCE_KEY] = enabled
        }
    }

    suspend fun changeGamerPhrase(language: KeyboardLanguage, group: GamerPhraseGroup, index: Int, phrase: String) {
        context.dataStore.edit { preferences ->
            preferences[GAMER_PHRASES_KEY] =
                GamerPhrases.change(preferences[GAMER_PHRASES_KEY].orEmpty(), language, group, index, phrase)
        }
    }

    suspend fun resetGamerPhrases() {
        context.dataStore.edit { preferences ->
            preferences.remove(GAMER_PHRASES_KEY)
        }
    }

    suspend fun setPredictionDomain(domain: String) {
        context.dataStore.edit { preferences ->
            preferences[PREDICTION_DOMAIN_KEY] = domain
        }
    }

    suspend fun setSixSectionDial(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[SIX_SECTION_DIAL_KEY] = enabled
        }
    }

    suspend fun setControllerDeadZone(deadZone: Float) {
        context.dataStore.edit { preferences ->
            preferences[CONTROLLER_DEAD_ZONE_KEY] = deadZone.coerceIn(0f, 1f)
        }
    }

    suspend fun setControllerYAxisInverted(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[CONTROLLER_Y_AXIS_INVERTED_KEY] = enabled
        }
    }

    /**
     * Stores the settings in the summary of the setup wizard, and no other one. All of them change in one step, also
     * when the user leaves the screen or rotates the phone.
     */
    suspend fun applySetupWizard(settings: SetupWizardSettings, recommended: SetupWizardSettings) {
        withContext(NonCancellable) {
            context.dataStore.edit { preferences ->
                SetupWizard.changes(settings, recommended).forEach { change ->
                    when (change.setting) {
                        SetupWizardSetting.DIAL_MODE -> preferences[SIX_SECTION_DIAL_KEY] = recommended.sixSectionDial
                        SetupWizardSetting.INPUT_MODE -> preferences[INPUT_MODE_KEY] = recommended.inputMode
                        SetupWizardSetting.LEFT_HANDED_MODE -> preferences[LEFT_HANDED_MODE_KEY] = recommended.leftHandedMode
                        SetupWizardSetting.COLORBLIND_MODE -> preferences[COLORBLIND_MODE_KEY] = recommended.colorblindMode
                        SetupWizardSetting.COLOR_PALETTE -> preferences[COLOR_PALETTE_KEY] = recommended.colorPalette
                        SetupWizardSetting.LABEL_SIZE -> preferences[LABEL_SIZE_KEY] = recommended.labelSize.key
                        SetupWizardSetting.PREVIEW_SIZE -> preferences[PREVIEW_SIZE_KEY] = recommended.previewSize.key
                        SetupWizardSetting.HIGH_EMPHASIS_PREVIEW ->
                            preferences[HIGH_EMPHASIS_PREVIEW_KEY] = recommended.highEmphasisPreview
                        SetupWizardSetting.CONTROLLER_DEAD_ZONE ->
                            recommended.controller?.let { preferences[CONTROLLER_DEAD_ZONE_KEY] = it.deadZone }
                        SetupWizardSetting.CONTROLLER_Y_AXIS ->
                            recommended.controller?.let { preferences[CONTROLLER_Y_AXIS_INVERTED_KEY] = it.yAxisInverted }
                    }
                }
            }
        }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[ONBOARDING_COMPLETED_KEY] = completed
            if (completed) {
                preferences[ONBOARDING_DISMISSED_KEY] = false
                preferences[ONBOARDING_STEP_KEY] = 0
            }
        }
    }

    suspend fun setOnboardingDismissed(dismissed: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[ONBOARDING_DISMISSED_KEY] = dismissed
        }
    }

    suspend fun setOnboardingStep(step: Int) {
        context.dataStore.edit { preferences ->
            preferences[ONBOARDING_STEP_KEY] = step.coerceAtLeast(0)
        }
    }

    suspend fun markPracticeLessonAttempted(lessonId: String) {
        context.dataStore.edit { preferences ->
            val updated = preferences[PRACTICE_ATTEMPTED_LESSONS_KEY].orEmpty().toMutableSet()
            updated.add(lessonId)
            preferences[PRACTICE_ATTEMPTED_LESSONS_KEY] = updated
        }
    }

    suspend fun markPracticeLessonCompleted(lessonId: String) {
        context.dataStore.edit { preferences ->
            val attempted = preferences[PRACTICE_ATTEMPTED_LESSONS_KEY].orEmpty().toMutableSet()
            attempted.add(lessonId)
            preferences[PRACTICE_ATTEMPTED_LESSONS_KEY] = attempted

            val completed = preferences[PRACTICE_COMPLETED_LESSONS_KEY].orEmpty().toMutableSet()
            completed.add(lessonId)
            preferences[PRACTICE_COMPLETED_LESSONS_KEY] = completed
        }
    }

    /** [pause] is only read when it is the turn of this change, so an end that is still running has already set it. */
    suspend fun startLessonSettings(lessonId: String, setup: PracticeLessonSetup, pause: () -> LessonPause?) =
        updateLessonSettings { current, stored -> LessonSettings.start(lessonId, setup, current, stored, pause()) }

    suspend fun applyLessonSettings(lessonId: String, setup: PracticeLessonSetup) =
        updateLessonSettings { current, stored -> LessonSettings.apply(lessonId, setup, current, stored) }

    suspend fun endLessonSettings(lessonId: String, setup: PracticeLessonSetup, onPause: (LessonPause) -> Unit) =
        updateLessonSettings { current, stored ->
            onPause(LessonSettings.pause(lessonId, setup, current, stored))
            LessonSettings.end(lessonId, current, stored)
        }

    suspend fun keepLessonSettings(lessonId: String) =
        updateLessonSettings { current, stored -> LessonSettings.keep(lessonId, current, stored) }

    suspend fun restoreLessonSettings() =
        updateLessonSettings { current, stored -> LessonSettings.restore(current, stored) }

    private suspend fun updateLessonSettings(change: (PracticeLessonSetup, String?) -> LessonSettingsUpdate?) {
        context.dataStore.edit { preferences ->
            val current = PracticeLessonSetup(
                sixSectionDial = preferences[SIX_SECTION_DIAL_KEY] ?: false,
                layoutType = preferences[LAYOUT_TYPE_KEY] ?: LAYOUT_LOGICAL,
                inputMode = preferences[INPUT_MODE_KEY] ?: INPUT_MODE_INSTANT,
            )
            val update = change(current, preferences[LESSON_SETTINGS_KEY]) ?: return@edit
            preferences[SIX_SECTION_DIAL_KEY] = update.settings.sixSectionDial
            preferences[LAYOUT_TYPE_KEY] = update.settings.layoutType
            preferences[INPUT_MODE_KEY] = update.settings.inputMode
            val stored = update.stored
            if (stored == null) preferences.remove(LESSON_SETTINGS_KEY) else preferences[LESSON_SETTINGS_KEY] = stored
        }
    }

    suspend fun setRecentEmojis(serializedRecentEmojis: String) {
        context.typedContentStore.edit { preferences ->
            preferences[RECENT_EMOJIS_KEY] = serializedRecentEmojis
        }
    }

    suspend fun addBlockedWord(word: String) {
        val normalized = WordBlocklist.normalize(word) ?: return
        context.typedContentStore.edit { preferences ->
            preferences[BLOCKED_WORDS_KEY] = preferences[BLOCKED_WORDS_KEY].orEmpty() + normalized
        }
    }

    suspend fun removeBlockedWord(word: String) {
        context.typedContentStore.edit { preferences ->
            preferences[BLOCKED_WORDS_KEY] = preferences[BLOCKED_WORDS_KEY].orEmpty() - word
        }
    }

    suspend fun clearBlockedWords() {
        context.typedContentStore.edit { preferences ->
            preferences.remove(BLOCKED_WORDS_KEY)
        }
    }

    /** Only [BackgroundImageStore] calls this, after it has written the files of this version. */
    suspend fun setBackgroundImage(version: Long, blur: Int) {
        context.dataStore.edit { preferences ->
            preferences[BACKGROUND_IMAGE_VERSION_KEY] = version
            preferences[BACKGROUND_BLUR_KEY] = KeyboardBackground.blur(blur)
        }
    }

    /** Only [BackgroundImageStore] calls this, before it deletes the files. */
    suspend fun removeBackgroundImage() {
        context.dataStore.edit { preferences ->
            preferences.remove(BACKGROUND_IMAGE_VERSION_KEY)
        }
    }

    suspend fun setBackgroundOverlayPercent(percent: Int) {
        context.dataStore.edit { preferences ->
            preferences[BACKGROUND_OVERLAY_PERCENT_KEY] = KeyboardBackground.overlayPercent(percent)
        }
    }

    suspend fun setBackgroundOverlayStyle(style: String) {
        context.dataStore.edit { preferences ->
            preferences[BACKGROUND_OVERLAY_STYLE_KEY] = KeyboardBackground.overlayStyle(style)
        }
    }

    /** Returns a [CustomLayoutStorage] backed by this DataStore. */
    fun createCustomLayoutStorage(): AndroidCustomLayoutStorage {
        return AndroidCustomLayoutStorage(context)
    }
}

/**
 * Platform storage for custom layouts using SharedPreferences (synchronous I/O
 * since CustomLayoutStorage interface is synchronous for KMP compatibility).
 */
class AndroidCustomLayoutStorage(private val context: Context) : CustomLayoutStorage {
    private val prefs by lazy {
        context.getSharedPreferences("custom_layouts", Context.MODE_PRIVATE)
    }

    /** The stored layouts now, and again after each change. */
    val changes: Flow<String> get() = prefs.storedTextChanges(::loadAllLayoutsJson)

    override fun loadAllLayoutsJson(): String {
        return prefs.getString("layouts_json", "") ?: ""
    }

    override fun saveAllLayoutsJson(json: String) {
        prefs.edit().putString("layouts_json", json).apply()
    }
}

package com.vatoo.erick.shared

// 1. Direction definitions
enum class Direction {
    NONE, N, NE, E, SE, S, SW, W, NW
}

// 2. Mode definitions
enum class KeyboardMode {
    NORMAL, SHIFTED, CAPS_LOCKED, SYMBOLS, SYMBOLS_SHIFTED, EMOJI, NUMPAD, GAMER
}

// 2.1 Dial section count
enum class DialSectionMode {
    EIGHT_SECTION,  // Default: 8 directions × 45° each
    SIX_SECTION     // Optional: 6 directions × 60° each
}

// 2.5 Layout type definitions
enum class LayoutType {
    LOGICAL, EFFICIENCY, CUSTOM
}

// 2.6 Input mode definitions
enum class InputMode {
    INSTANT,   // Quick Type, the default: types when the user lets go of the action dial
    CONFIRM,   // Steady Type: types when the user lets go of one dial, and waits until both are in the center
    ASSISTED   // One-Handed: the group of the letter dial stays locked
}

/**
 * The one list of languages, in the order of the settings. A platform stores [key], so a key never changes.
 * [settingsText] is the English text of the line in the settings, with a translation in [ErickAppTranslations].
 */
enum class KeyboardLanguage(
    val key: String,
    val ownName: String,
    val englishName: String,
    val settingsText: String
) {
    ENGLISH("english", "English", "English", "Full logical and efficiency support."),
    SPANISH("spanish", "Español", "Spanish", "Includes accented vowels, ü, ñ, and inverted punctuation."),
    PORTUGUESE("portuguese", "Português", "Portuguese", "Includes accented vowels, tilde vowels, and ç."),
    FRENCH("french", "Français", "French", "Includes accents, cedilla, and apostrophe-heavy prediction data."),
    GERMAN("german", "Deutsch", "German", "Includes umlauts and ß."),
    ITALIAN("italian", "Italiano", "Italian", "Includes accented vowels and Italian prediction data."),
    NORWEGIAN_BOKMAL("norwegian_bokmal", "Norsk Bokmål", "Norwegian Bokmål", "Scandinavian profile with æ, ø, and å."),
    DANISH("danish", "Dansk", "Danish", "Scandinavian profile with æ, ø, and å."),
    SWEDISH("swedish", "Svenska", "Swedish", "Scandinavian profile with å, ä, and ö."),
    FINNISH("finnish", "Suomi", "Finnish", "Includes ä and ö with Finnish prediction data.");

    /** Both names, for example "Deutsch (German)". */
    val displayName: String = if (ownName == englishName) englishName else "$ownName ($englishName)"

    companion object {
        fun fromKey(key: String?): KeyboardLanguage = entries.firstOrNull { it.key == key } ?: ENGLISH
    }
}

enum class PredictionDomain {
    GENERAL,
    CONVERSATION,
    PRODUCTIVITY,
    ACCESSIBILITY,
    GAMING
}

enum class ControllerButton {
    A, B, X, Y,
    LEFT_BUMPER, RIGHT_BUMPER,
    LEFT_TRIGGER, RIGHT_TRIGGER,
    START, SELECT
}

data class ControllerState(
    val isConnected: Boolean,
    val controllerName: String,
    val leftStickX: Float,
    val leftStickY: Float,
    val rightStickX: Float,
    val rightStickY: Float
)

data class SuggestionAcceptance(
    val charsToDelete: Int,
    val leadingText: String,
    val suggestion: String,
    val trailingText: String
)
// 3. Cross-platform input action set (replaces Android's KeyEvent)
enum class InputAction {
    SPACE, ENTER, BACKSPACE, DELETE_FORWARD, DELETE_WORD,
    TOGGLE_SHIFT, TOGGLE_CAPS, TOGGLE_SYMBOLS, TOGGLE_EMOJI,
    MOVE_HOME, MOVE_END,
    DPAD_UP, DPAD_DOWN, DPAD_LEFT, DPAD_RIGHT,
    PAGE_UP, PAGE_DOWN, TAB
}

// 4. The "remote control" interface — Android and iOS must implement it
interface KeyboardActionDelegate {
    // Commit a plain character (e.g. "a", "A", ",", "!")
    fun commitText(text: String)

    // Execute a system-level action (e.g. enter, backspace, move cursor)
    fun sendInputAction(action: InputAction)

    // Replace the characters immediately before the cursor with text, as one edit.
    fun replaceTextBeforeCursor(charsToDelete: Int, text: String)

    // Notify mode change (NORMAL, SHIFTED, CAPS_LOCKED)
    fun onModeChanged(mode: KeyboardMode)

    // Give feedback for what the platform cannot tell from the other calls: an invalid chord, a Shift or a
    // mode change the user made, and whether a BACKSPACE or DELETE_WORD is a single deletion or part of a held backspace.
    // The platform gives no feedback of its own in sendInputAction for those two actions.
    fun onHapticFeedback(type: HapticType)

    // Called when word predictions/suggestions update
    fun onSuggestionsUpdated(suggestions: List<Suggestion>)

    // Retrieve the current word prefix from the text field (for sync after cursor moves etc.)
    // Returns the word fragment immediately before the cursor, or empty string. Null means that the app gave no answer.
    fun getCurrentWordPrefix(): String?

    // Retrieve raw text immediately before the cursor for sentence-level context.
    fun getTextBeforeCursor(maxCharacters: Int): String = ""

    // Load a platform-specific serialized prediction profile.
    fun loadPredictionProfile(): String

    // Persist a platform-specific serialized prediction profile.
    fun savePredictionProfile(serializedProfile: String)
}

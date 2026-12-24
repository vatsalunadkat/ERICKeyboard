package com.vatoo.erick.shared

/** How strong a vibration is. [textKey] finds the label in [ErickAppTranslations]. */
enum class HapticLevel(val key: String, val textKey: String, val strength: Float) {
    OFF("off", "haptic_strength_off", 0f),
    LIGHT("light", "haptic_strength_light", 80 / 255f),
    MEDIUM("medium", "haptic_strength_medium", 128 / 255f),
    STRONG("strong", "haptic_strength_strong", 1f)
}

/** One vibration of a pattern: wait [pauseMillis], then vibrate for [lengthMillis] with [strength] from 0 to 1. */
data class HapticPulse(val pauseMillis: Long, val lengthMillis: Long, val strength: Float)

/**
 * The types of action the user can tell apart by feel. Each one has its own strength setting,
 * stored as text under [preferenceKey]. [textKey] finds the label in [ErickAppTranslations].
 */
enum class HapticType(key: String, val textKey: String, val defaultLevel: HapticLevel) {
    LETTERS("letters", "Letters", HapticLevel.LIGHT),
    UTILITY_KEYS("utility_keys", "Utility Keys", HapticLevel.MEDIUM),
    SUGGESTIONS("suggestions", "Suggestions", HapticLevel.LIGHT),
    ERRORS("errors", "Errors", HapticLevel.STRONG),
    MODE_CHANGES("mode_changes", "Mode Changes", HapticLevel.MEDIUM),
    HELD_DELETE("held_delete", "Held Delete", HapticLevel.LIGHT);

    val preferenceKey: String = "haptic_level_$key"

    /** The level stored as [key], or the default level when nothing or something unknown is stored. */
    fun levelForKey(key: String?): HapticLevel = HapticLevel.entries.firstOrNull { it.key == key } ?: defaultLevel

    /** The vibration for this type at [level]; empty when the level is [HapticLevel.OFF]. */
    fun pattern(level: HapticLevel): List<HapticPulse> {
        if (level == HapticLevel.OFF) return emptyList()

        fun pulse(lengthMillis: Long, pauseMillis: Long = 0L) = HapticPulse(pauseMillis, lengthMillis, level.strength)
        return when (this) {
            LETTERS -> listOf(pulse(18L))
            UTILITY_KEYS -> listOf(pulse(25L))
            SUGGESTIONS -> listOf(pulse(18L), pulse(18L, pauseMillis = 60L))
            ERRORS -> listOf(pulse(100L))
            // The longer pause keeps this apart from a suggestion where a pulse has no length of its own (iOS)
            MODE_CHANGES -> listOf(pulse(18L), pulse(40L, pauseMillis = 120L))
            HELD_DELETE -> listOf(pulse(12L))
        }
    }
}

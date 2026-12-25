package com.vatoo.erick.shared

import kotlin.math.roundToInt

/** A question of the setup wizard. [title] and all other texts here are keys for [ErickAppTranslations]. */
enum class SetupWizardQuestion(val title: String) {
    HARDWARE("Main typing setup"),
    TARGETS("Dial preference"),
    TYPING("Typing style"),
    HAND("Handedness"),
    COLORS("Colors"),
    TEXT_SIZE("Text size");

    val options: List<SetupWizardOption>
        get() = SetupWizardOption.entries.filter { it.question == this }
}

enum class SetupWizardOption(val question: SetupWizardQuestion, val text: String) {
    TOUCH_FIRST(SetupWizardQuestion.HARDWARE, "Touch first"),
    CONTROLLER_FIRST(SetupWizardQuestion.HARDWARE, "Controller first"),
    BOTH(SetupWizardQuestion.HARDWARE, "Both"),
    LARGER_TARGETS(SetupWizardQuestion.TARGETS, "Larger targets"),
    FULL_EIGHT(SetupWizardQuestion.TARGETS, "Full 8-direction layout"),
    FASTEST(SetupWizardQuestion.TYPING, "Fastest path"),
    STEADIER(SetupWizardQuestion.TYPING, "Steadier confirmation"),
    ONE_HANDED(SetupWizardQuestion.TYPING, "One-Handed"),
    RIGHT_HANDED(SetupWizardQuestion.HAND, "Right-handed"),
    LEFT_HANDED(SetupWizardQuestion.HAND, "Left-handed"),
    STANDARD_COLORS(SetupWizardQuestion.COLORS, "Standard"),
    COLORBLIND_SAFE(SetupWizardQuestion.COLORS, "Colorblind-safe palette"),
    STANDARD_TEXT(SetupWizardQuestion.TEXT_SIZE, "Standard"),
    LARGER_TEXT(SetupWizardQuestion.TEXT_SIZE, "Larger"),
}

/** At most one option for each question. A question has none when the settings fit none of its options. */
data class SetupWizardAnswers(private val options: Set<SetupWizardOption>) {
    operator fun contains(option: SetupWizardOption): Boolean = option in options

    /** One-Handed and Controller first also move the dial answer. The user can change it after that. */
    fun choose(option: SetupWizardOption): SetupWizardAnswers {
        if (option in options) return this
        val dial = when (option) {
            SetupWizardOption.ONE_HANDED -> SetupWizardOption.LARGER_TARGETS
            SetupWizardOption.CONTROLLER_FIRST -> SetupWizardOption.FULL_EIGHT
            else -> null
        }
        val chosen = setOfNotNull(option, dial)
        val questions = chosen.map { it.question }
        return SetupWizardAnswers(options.filter { it.question !in questions }.toSet() + chosen)
    }
}

/** The settings the wizard can change, with the values that the platforms store. */
data class SetupWizardSettings(
    val sixSectionDial: Boolean,
    val inputMode: String,
    val leftHandedMode: Boolean,
    val colorblindMode: Boolean,
    val colorPalette: String,
    val labelSize: TextSizePreset,
    val previewSize: TextSizePreset,
    val highEmphasisPreview: Boolean,
    /** Null on a platform without controller settings. */
    val controller: SetupWizardController?,
)

data class SetupWizardController(val deadZone: Float, val yAxisInverted: Boolean)

enum class SetupWizardSetting {
    DIAL_MODE,
    INPUT_MODE,
    LEFT_HANDED_MODE,
    COLORBLIND_MODE,
    COLOR_PALETTE,
    LABEL_SIZE,
    PREVIEW_SIZE,
    HIGH_EMPHASIS_PREVIEW,
    CONTROLLER_DEAD_ZONE,
    CONTROLLER_Y_AXIS,
}

/** A line of the summary: the name of a setting and its new value. */
data class SetupWizardChange(val setting: SetupWizardSetting, val title: String, val value: String)

/** The setup wizard: a few questions, and the settings that fit the answers. */
object SetupWizard {
    private const val INPUT_INSTANT = "instant"
    private const val INPUT_CONFIRM = "confirm"
    private const val INPUT_ASSISTED = "assisted"

    private const val PALETTE_OKABE_ITO = "okabe_ito"
    private val colorblindSafePalettes = setOf(PALETTE_OKABE_ITO, "deuteranopia", "protanopia", "tritanopia")

    /**
     * The answers that fit [settings]. No setting says whether the user has a controller, so the first answer is
     * always Touch first, which leaves the controller settings alone. The text size has no answer when only some of its
     * three settings are larger, because both answers then change something.
     */
    fun answersFor(settings: SetupWizardSettings): SetupWizardAnswers = with(settings) {
        val largerTexts = listOf(labelSize != TextSizePreset.DEFAULT, previewSize != TextSizePreset.DEFAULT, highEmphasisPreview)
        SetupWizardAnswers(
            setOfNotNull(
                SetupWizardOption.TOUCH_FIRST,
                if (sixSectionDial) SetupWizardOption.LARGER_TARGETS else SetupWizardOption.FULL_EIGHT,
                when (inputMode) {
                    INPUT_CONFIRM -> SetupWizardOption.STEADIER
                    INPUT_ASSISTED -> SetupWizardOption.ONE_HANDED
                    else -> SetupWizardOption.FASTEST
                },
                if (leftHandedMode) SetupWizardOption.LEFT_HANDED else SetupWizardOption.RIGHT_HANDED,
                if (colorblindMode) SetupWizardOption.COLORBLIND_SAFE else SetupWizardOption.STANDARD_COLORS,
                when {
                    largerTexts.all { it } -> SetupWizardOption.LARGER_TEXT
                    largerTexts.none { it } -> SetupWizardOption.STANDARD_TEXT
                    else -> null
                },
            )
        )
    }

    /**
     * What [settings] become with [answers]. A setting changes only when an answer about it is not the one from
     * [answersFor], so Apply without a new answer changes nothing.
     */
    fun recommend(answers: SetupWizardAnswers, settings: SetupWizardSettings): SetupWizardSettings {
        val start = answersFor(settings)
        fun isNew(vararg options: SetupWizardOption) = options.any { (it in answers) != (it in start) }

        var result = settings
        if (isNew(SetupWizardOption.LARGER_TARGETS)) {
            result = result.copy(sixSectionDial = SetupWizardOption.LARGER_TARGETS in answers)
        }
        if (isNew(SetupWizardOption.STEADIER, SetupWizardOption.ONE_HANDED)) {
            result = result.copy(
                inputMode = when {
                    SetupWizardOption.STEADIER in answers -> INPUT_CONFIRM
                    SetupWizardOption.ONE_HANDED in answers -> INPUT_ASSISTED
                    else -> INPUT_INSTANT
                }
            )
        }
        if (isNew(SetupWizardOption.LEFT_HANDED)) {
            result = result.copy(leftHandedMode = SetupWizardOption.LEFT_HANDED in answers)
        }
        if (isNew(SetupWizardOption.COLORBLIND_SAFE)) {
            result = withColors(result, isColorblindSafe = SetupWizardOption.COLORBLIND_SAFE in answers)
        }
        if (isNew(SetupWizardOption.STANDARD_TEXT, SetupWizardOption.LARGER_TEXT)) {
            result = withText(result, isLarger = SetupWizardOption.LARGER_TEXT in answers)
        }
        if (settings.controller != null && isNew(SetupWizardOption.CONTROLLER_FIRST, SetupWizardOption.BOTH)) {
            result = result.copy(controller = withControllerDefaults(settings.controller))
        }
        return result
    }

    /** With the colorblind mode off, the dials ignore a stored colorblind-safe palette, so it can stay for the next time. */
    private fun withColors(settings: SetupWizardSettings, isColorblindSafe: Boolean) = settings.copy(
        colorblindMode = isColorblindSafe,
        colorPalette = if (isColorblindSafe && settings.colorPalette !in colorblindSafePalettes) {
            PALETTE_OKABE_ITO
        } else {
            settings.colorPalette
        },
    )

    private fun withText(settings: SetupWizardSettings, isLarger: Boolean) = settings.copy(
        labelSize = if (isLarger) maxOf(settings.labelSize, TextSizePreset.LARGE) else TextSizePreset.DEFAULT,
        previewSize = if (isLarger) maxOf(settings.previewSize, TextSizePreset.LARGE) else TextSizePreset.DEFAULT,
        highEmphasisPreview = isLarger,
    )

    /** The slider stores more digits than it shows, so a dead zone that already reads as the default stays. */
    private fun withControllerDefaults(controller: SetupWizardController): SetupWizardController {
        val default = ControllerInputProcessor.DEFAULT_DEAD_ZONE
        val isDefault = percentage(controller.deadZone) == percentage(default)
        return SetupWizardController(deadZone = if (isDefault) controller.deadZone else default, yAxisInverted = false)
    }

    private fun percentage(deadZone: Float): Int = (deadZone * 100).roundToInt()

    /** The summary, and the settings to store: each one that is different in [recommended], a result of [recommend]. */
    fun changes(settings: SetupWizardSettings, recommended: SetupWizardSettings): List<SetupWizardChange> = buildList {
        fun <T> addIfChanged(setting: SetupWizardSetting, title: String, value: (SetupWizardSettings) -> T, text: (T) -> String) {
            val new = value(recommended)
            if (new != value(settings)) add(SetupWizardChange(setting, title, text(new)))
        }

        val onOrOff = { isOn: Boolean -> if (isOn) "On" else "Off" }
        addIfChanged(SetupWizardSetting.DIAL_MODE, "Dial Mode", { it.sixSectionDial }) {
            if (it) "6-section" else "8-section"
        }
        addIfChanged(SetupWizardSetting.INPUT_MODE, "Input Mode", { it.inputMode }) {
            when (it) {
                INPUT_CONFIRM -> "Steady Type"
                INPUT_ASSISTED -> "One-Handed"
                else -> "Quick Type"
            }
        }
        addIfChanged(SetupWizardSetting.LEFT_HANDED_MODE, "Left-Handed Mode", { it.leftHandedMode }, onOrOff)
        addIfChanged(SetupWizardSetting.COLORBLIND_MODE, "Colorblind Mode", { it.colorblindMode }, onOrOff)
        // The wizard sets no other palette
        addIfChanged(SetupWizardSetting.COLOR_PALETTE, "Color Palette", { it.colorPalette }) { "Okabe-Ito (Universal)" }
        addIfChanged(SetupWizardSetting.LABEL_SIZE, "Label Size", { it.labelSize }, ::sizeText)
        addIfChanged(SetupWizardSetting.PREVIEW_SIZE, "Preview and Suggestion Size", { it.previewSize }, ::sizeText)
        addIfChanged(SetupWizardSetting.HIGH_EMPHASIS_PREVIEW, "High Emphasis Preview", { it.highEmphasisPreview }, onOrOff)
        addIfChanged(SetupWizardSetting.CONTROLLER_DEAD_ZONE, "Dead zone", { it.controller?.deadZone }) {
            "${percentage(it ?: 0f)}%"
        }
        addIfChanged(SetupWizardSetting.CONTROLLER_Y_AXIS, "Invert Controller Y-Axis", { it.controller?.yAxisInverted }) {
            onOrOff(it == true)
        }
    }

    private fun sizeText(size: TextSizePreset): String = when (size) {
        TextSizePreset.DEFAULT -> "Default"
        TextSizePreset.LARGE -> "Large"
        TextSizePreset.EXTRA_LARGE -> "Extra Large"
    }
}

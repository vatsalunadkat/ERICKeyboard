package com.vatoo.erick.shared

import com.vatoo.erick.shared.SetupWizardOption.BOTH
import com.vatoo.erick.shared.SetupWizardOption.COLORBLIND_SAFE
import com.vatoo.erick.shared.SetupWizardOption.CONTROLLER_FIRST
import com.vatoo.erick.shared.SetupWizardOption.FASTEST
import com.vatoo.erick.shared.SetupWizardOption.FULL_EIGHT
import com.vatoo.erick.shared.SetupWizardOption.LARGER_TARGETS
import com.vatoo.erick.shared.SetupWizardOption.LARGER_TEXT
import com.vatoo.erick.shared.SetupWizardOption.LEFT_HANDED
import com.vatoo.erick.shared.SetupWizardOption.ONE_HANDED
import com.vatoo.erick.shared.SetupWizardOption.RIGHT_HANDED
import com.vatoo.erick.shared.SetupWizardOption.STANDARD_COLORS
import com.vatoo.erick.shared.SetupWizardOption.STANDARD_TEXT
import com.vatoo.erick.shared.SetupWizardOption.STEADIER
import com.vatoo.erick.shared.SetupWizardOption.TOUCH_FIRST
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class SetupWizardTest {

    /** What a new user has. */
    private val defaults = SetupWizardSettings(
        sixSectionDial = false,
        inputMode = "instant",
        leftHandedMode = false,
        colorblindMode = false,
        colorPalette = "okabe_ito",
        labelSize = TextSizePreset.DEFAULT,
        previewSize = TextSizePreset.DEFAULT,
        highEmphasisPreview = false,
        controller = SetupWizardController(deadZone = 0.25f, yAxisInverted = false),
    )

    private val tunedController = SetupWizardController(deadZone = 0.4f, yAxisInverted = true)

    private fun answers(vararg options: SetupWizardOption) = SetupWizardAnswers(options.toSet())

    /** The settings after the user opens the wizard, taps these options and applies. */
    private fun SetupWizardSettings.afterTapping(vararg options: SetupWizardOption): SetupWizardSettings =
        SetupWizard.recommend(options.fold(SetupWizard.answersFor(this)) { answers, option -> answers.choose(option) }, this)

    private fun summary(from: SetupWizardSettings, to: SetupWizardSettings): List<String> =
        SetupWizard.changes(from, to).map { "${it.title}: ${it.value}" }

    private val allSettings: List<SetupWizardSettings> = buildList {
        val controllers = listOf(null, defaults.controller, tunedController)
        for (six in listOf(false, true)) for (mode in listOf("instant", "confirm", "assisted", "unknown"))
            for (left in listOf(false, true)) for (colorblind in listOf(false, true))
                for (palette in listOf("okabe_ito", "deuteranopia", "protanopia", "tritanopia", "pastel", "custom"))
                    for (label in TextSizePreset.entries) for (preview in TextSizePreset.entries)
                        for (emphasis in listOf(false, true)) for (controller in controllers)
                            add(SetupWizardSettings(six, mode, left, colorblind, palette, label, preview, emphasis, controller))
    }

    // The answers at the start

    @Test
    fun wizardOpensWithTheAnswersThatFitTheSettings() {
        assertEquals(
            answers(TOUCH_FIRST, FULL_EIGHT, FASTEST, RIGHT_HANDED, STANDARD_COLORS, STANDARD_TEXT),
            SetupWizard.answersFor(defaults),
        )
        assertEquals(
            answers(TOUCH_FIRST, LARGER_TARGETS, ONE_HANDED, LEFT_HANDED, COLORBLIND_SAFE, LARGER_TEXT),
            SetupWizard.answersFor(
                defaults.copy(
                    sixSectionDial = true,
                    inputMode = "assisted",
                    leftHandedMode = true,
                    colorblindMode = true,
                    labelSize = TextSizePreset.LARGE,
                    previewSize = TextSizePreset.EXTRA_LARGE,
                    highEmphasisPreview = true,
                )
            ),
        )
        assertTrue(STEADIER in SetupWizard.answersFor(defaults.copy(inputMode = "confirm")))
    }

    @Test
    fun textQuestionHasNoAnswerWhenOnlySomeTextSettingsAreLarger() {
        val larger = defaults.copy(
            labelSize = TextSizePreset.LARGE, previewSize = TextSizePreset.LARGE, highEmphasisPreview = true,
        )
        assertTrue(LARGER_TEXT in SetupWizard.answersFor(larger))
        for (mixed in listOf(
            larger.copy(labelSize = TextSizePreset.DEFAULT),
            larger.copy(previewSize = TextSizePreset.DEFAULT),
            larger.copy(highEmphasisPreview = false),
            defaults.copy(labelSize = TextSizePreset.EXTRA_LARGE),
        )) {
            assertEquals(
                answers(TOUCH_FIRST, FULL_EIGHT, FASTEST, RIGHT_HANDED, STANDARD_COLORS),
                SetupWizard.answersFor(mixed),
            )
        }
    }

    @Test
    fun applyWithoutATouchedAnswerChangesNothing() {
        for (settings in allSettings) {
            assertEquals(settings, settings.afterTapping())
            assertEquals(emptyList(), SetupWizard.changes(settings, settings.afterTapping()))
        }
    }

    @Test
    fun changingAnAnswerAndChangingItBackChangesNothing() {
        for (settings in allSettings) {
            val start = SetupWizard.answersFor(settings)
            val dial = SetupWizardQuestion.TARGETS.options.single { it in start }
            for (option in SetupWizardOption.entries) {
                // A mixed text size has no answer to go back to
                val original = option.question.options.singleOrNull { it in start } ?: continue
                // One-Handed and Controller first also move the dial answer
                assertEquals(settings, SetupWizard.recommend(start.choose(option).choose(original).choose(dial), settings))
            }
        }
    }

    // Dial and typing

    @Test
    fun dialFollowsTheTargetAnswer() {
        assertTrue(defaults.afterTapping(LARGER_TARGETS).sixSectionDial)
        assertEquals(false, defaults.copy(sixSectionDial = true).afterTapping(FULL_EIGHT).sixSectionDial)
    }

    @Test
    fun oneHandedAndControllerFirstMoveTheDialAnswer() {
        val start = SetupWizard.answersFor(defaults)
        val oneHanded = start.choose(ONE_HANDED)
        assertEquals(answers(TOUCH_FIRST, LARGER_TARGETS, ONE_HANDED, RIGHT_HANDED, STANDARD_COLORS, STANDARD_TEXT), oneHanded)
        assertEquals(
            answers(CONTROLLER_FIRST, FULL_EIGHT, ONE_HANDED, RIGHT_HANDED, STANDARD_COLORS, STANDARD_TEXT),
            oneHanded.choose(CONTROLLER_FIRST),
        )
        assertTrue(LARGER_TARGETS in oneHanded.choose(BOTH))
    }

    @Test
    fun theDialAnswerStaysAsTheUserChangesItAfterwards() {
        val changed = SetupWizard.answersFor(defaults).choose(ONE_HANDED).choose(FULL_EIGHT)
        assertEquals(false, SetupWizard.recommend(changed, defaults).sixSectionDial)
        assertEquals(changed, changed.choose(ONE_HANDED))
        assertTrue(FULL_EIGHT in changed.choose(FASTEST))

        val controller = SetupWizard.answersFor(defaults).choose(CONTROLLER_FIRST).choose(LARGER_TARGETS)
        assertEquals(true, SetupWizard.recommend(controller, defaults).sixSectionDial)
        assertEquals(controller, controller.choose(CONTROLLER_FIRST))
    }

    @Test
    fun goingBackFromOneHandedDoesNotMoveTheDial() {
        assertEquals(defaults.copy(sixSectionDial = true), defaults.afterTapping(ONE_HANDED, FASTEST))
    }

    @Test
    fun typingAnswerSetsTheInputMode() {
        assertEquals("confirm", defaults.afterTapping(STEADIER).inputMode)
        assertEquals("assisted", defaults.afterTapping(ONE_HANDED).inputMode)
        assertEquals("instant", defaults.copy(inputMode = "confirm").afterTapping(FASTEST).inputMode)
    }

    @Test
    fun oneHandedWithEightSectionsKeepsTheDialUntilAnAnswerAboutItChanges() {
        val settings = defaults.copy(inputMode = "assisted")
        assertEquals(false, settings.afterTapping(LEFT_HANDED, LARGER_TEXT, COLORBLIND_SAFE, BOTH).sixSectionDial)
        assertEquals(true, settings.afterTapping(LARGER_TARGETS).sixSectionDial)
        assertEquals(false, settings.afterTapping(FASTEST).sixSectionDial)
        assertEquals(settings, settings.afterTapping(ONE_HANDED))
    }

    @Test
    fun handAnswerSetsTheLeftHandedMode() {
        assertEquals(true, defaults.afterTapping(LEFT_HANDED).leftHandedMode)
        assertEquals(false, defaults.copy(leftHandedMode = true).afterTapping(RIGHT_HANDED).leftHandedMode)
    }

    // Colors

    @Test
    fun colorblindSafeReplacesOnlyAPaletteThatIsNotSafe() {
        for (palette in listOf("pastel", "custom")) {
            val after = defaults.copy(colorPalette = palette).afterTapping(COLORBLIND_SAFE)
            assertEquals(true, after.colorblindMode)
            assertEquals("okabe_ito", after.colorPalette)
        }
        val after = defaults.copy(colorPalette = "tritanopia").afterTapping(COLORBLIND_SAFE)
        assertEquals(true, after.colorblindMode)
        assertEquals("tritanopia", after.colorPalette)
    }

    @Test
    fun leavingTheColorblindSafePaletteTurnsOnlyTheModeOff() {
        val settings = defaults.copy(colorblindMode = true, colorPalette = "deuteranopia")
        assertEquals(settings.copy(colorblindMode = false), settings.afterTapping(STANDARD_COLORS))
    }

    // Text

    @Test
    fun largerTextSetsThreeSettingsAndKeepsExtraLarge() {
        val after = defaults.copy(labelSize = TextSizePreset.EXTRA_LARGE).afterTapping(LARGER_TEXT)
        assertEquals(TextSizePreset.EXTRA_LARGE, after.labelSize)
        assertEquals(TextSizePreset.LARGE, after.previewSize)
        assertEquals(true, after.highEmphasisPreview)
    }

    @Test
    fun leavingLargerTextGoesBackToTheDefaults() {
        val settings = defaults.copy(
            labelSize = TextSizePreset.EXTRA_LARGE, previewSize = TextSizePreset.LARGE, highEmphasisPreview = true,
        )
        assertEquals(defaults, settings.afterTapping(STANDARD_TEXT))
    }

    @Test
    fun bothTextAnswersChangeAMixedTextSize() {
        val settings = defaults.copy(labelSize = TextSizePreset.LARGE)
        assertEquals(
            listOf("Preview and Suggestion Size: Large", "High Emphasis Preview: On"),
            summary(settings, settings.afterTapping(LARGER_TEXT)),
        )
        assertEquals(listOf("Label Size: Default"), summary(settings, settings.afterTapping(STANDARD_TEXT)))
    }

    // Controller

    @Test
    fun controllerSettingsChangeOnlyForAControllerAnswer() {
        val settings = defaults.copy(controller = tunedController)
        assertEquals(tunedController, settings.afterTapping(LARGER_TARGETS, STEADIER, LEFT_HANDED).controller)
        assertEquals(defaults.controller, settings.afterTapping(CONTROLLER_FIRST).controller)
        assertEquals(defaults.controller, settings.afterTapping(BOTH).controller)
    }

    @Test
    fun deadZoneWithTheSamePercentageStays() {
        val same = defaults.copy(controller = SetupWizardController(deadZone = 0.2534f, yAxisInverted = false))
        assertEquals(same, same.afterTapping(BOTH))
        val other = defaults.copy(controller = SetupWizardController(deadZone = 0.256f, yAxisInverted = false))
        assertEquals(listOf("Dead zone: 25%"), summary(other, other.afterTapping(BOTH)))
    }

    @Test
    fun platformWithoutControllerSettingsHasNoneInItsSummary() {
        val settings = defaults.copy(sixSectionDial = true, controller = null)
        assertEquals(listOf("Dial Mode: 8-section"), summary(settings, settings.afterTapping(CONTROLLER_FIRST)))
    }

    // The summary

    @Test
    fun summaryListsExactlyTheSettingsThatDiffer() {
        val settings = defaults.copy(colorPalette = "pastel", controller = tunedController)
        assertEquals(
            listOf(
                "Dial Mode: 6-section",
                "Input Mode: One-Handed",
                "Left-Handed Mode: On",
                "Colorblind Mode: On",
                "Color Palette: Okabe-Ito (Universal)",
                "Label Size: Large",
                "Preview and Suggestion Size: Large",
                "High Emphasis Preview: On",
                "Dead zone: 25%",
                "Invert Controller Y-Axis: Off",
            ),
            summary(settings, settings.afterTapping(BOTH, ONE_HANDED, LEFT_HANDED, COLORBLIND_SAFE, LARGER_TEXT)),
        )
    }

    /** Applying the listed settings, and no other, gives the recommendation. */
    @Test
    fun summaryIsCompleteForEveryAnswer() {
        for (settings in allSettings) for (option in SetupWizardOption.entries) {
            val recommended = settings.afterTapping(option)
            val listed = SetupWizard.changes(settings, recommended).map { it.setting }
            assertEquals(listed.distinct(), listed)
            var applied = settings
            for (setting in listed) {
                val before = applied
                applied = applied.withOne(setting, recommended)
                assertNotEquals(before, applied, "$setting is listed, but does not change")
            }
            assertEquals(recommended, applied)
        }
    }

    private fun SetupWizardSettings.withOne(setting: SetupWizardSetting, from: SetupWizardSettings) = when (setting) {
        SetupWizardSetting.DIAL_MODE -> copy(sixSectionDial = from.sixSectionDial)
        SetupWizardSetting.INPUT_MODE -> copy(inputMode = from.inputMode)
        SetupWizardSetting.LEFT_HANDED_MODE -> copy(leftHandedMode = from.leftHandedMode)
        SetupWizardSetting.COLORBLIND_MODE -> copy(colorblindMode = from.colorblindMode)
        SetupWizardSetting.COLOR_PALETTE -> copy(colorPalette = from.colorPalette)
        SetupWizardSetting.LABEL_SIZE -> copy(labelSize = from.labelSize)
        SetupWizardSetting.PREVIEW_SIZE -> copy(previewSize = from.previewSize)
        SetupWizardSetting.HIGH_EMPHASIS_PREVIEW -> copy(highEmphasisPreview = from.highEmphasisPreview)
        SetupWizardSetting.CONTROLLER_DEAD_ZONE ->
            copy(controller = controller!!.copy(deadZone = from.controller!!.deadZone))
        SetupWizardSetting.CONTROLLER_Y_AXIS ->
            copy(controller = controller!!.copy(yAxisInverted = from.controller!!.yAxisInverted))
    }

    // The users of the ticket

    @Test
    fun touchFirstUserGetsLargerTargetsAndKeepsTheControllerSettings() {
        val settings = defaults.copy(inputMode = "confirm", controller = tunedController)
        val after = settings.afterTapping(TOUCH_FIRST, LARGER_TARGETS, FASTEST)
        assertEquals(settings.copy(sixSectionDial = true, inputMode = "instant"), after)
        assertEquals(listOf("Dial Mode: 6-section", "Input Mode: Quick Type"), summary(settings, after))
    }

    @Test
    fun oneHandedUserGetsSixSectionsAndOneHandedTyping() {
        val after = defaults.afterTapping(ONE_HANDED, LEFT_HANDED)
        assertEquals(defaults.copy(sixSectionDial = true, inputMode = "assisted", leftHandedMode = true), after)
    }

    @Test
    fun controllerFirstUserGetsEightSectionsAndTheControllerDefaults() {
        val settings = defaults.copy(sixSectionDial = true, controller = tunedController)
        val after = settings.afterTapping(CONTROLLER_FIRST, STEADIER)
        assertEquals(defaults.copy(inputMode = "confirm"), after)
        assertEquals(
            listOf("Dial Mode: 8-section", "Input Mode: Steady Type", "Dead zone: 25%", "Invert Controller Y-Axis: Off"),
            summary(settings, after),
        )
    }

    @Test
    fun accessibilityUserGetsSafeColorsAndLargerText() {
        val after = defaults.afterTapping(COLORBLIND_SAFE, LARGER_TEXT)
        assertEquals(
            defaults.copy(
                colorblindMode = true,
                labelSize = TextSizePreset.LARGE,
                previewSize = TextSizePreset.LARGE,
                highEmphasisPreview = true,
            ),
            after,
        )
    }

    // Texts

    @Test
    fun everyTextIsTranslatedInEveryLanguage() {
        val summaryTexts = allSettings.flatMap { settings ->
            SetupWizardOption.entries.flatMap { SetupWizard.changes(settings, settings.afterTapping(it)) }
        }.flatMap { listOf(it.title, it.value) }.filter { it != "25%" }
        val screenTexts = listOf(
            "Setup Wizard",
            "Answer a few questions and ERICK will apply a recommended starting bundle. You can still adjust every setting manually later.",
            "Settings that change",
            "Nothing changes: you keep your current settings.",
            "Apply",
            "Cancel",
        )
        val texts = SetupWizardQuestion.entries.map { it.title } + SetupWizardOption.entries.map { it.text } + summaryTexts + screenTexts

        for (language in KeyboardLanguage.entries - KeyboardLanguage.ENGLISH) for (text in texts.toSet() - "Standard") {
            assertNotEquals(text, ErickAppTranslations.text(language, text), "Missing translation for $language")
        }
        // The same word in most of the languages
        assertEquals("Vakio", ErickAppTranslations.text(KeyboardLanguage.FINNISH, "Standard"))
        assertEquals("Estandar", ErickAppTranslations.text(KeyboardLanguage.SPANISH, "Standard"))
    }
}

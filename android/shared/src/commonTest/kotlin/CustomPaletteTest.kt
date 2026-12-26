package com.vatoo.erick.shared

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class CustomPaletteTest {

    private val defaults = ColorPalettes.getPalette(ColorPaletteType.DEFAULT).map { it.hex }
    private val okabeIto = ColorPalettes.getPalette(ColorPaletteType.OKABE_ITO).map { it.hex }

    @Test
    fun aMissingOrEmptyTextGivesTheDefaultColors() {
        for (stored in listOf(null, "", "   ", CustomPalette.DEFAULT_COLORS)) {
            assertEquals(defaults, CustomPalette.colors(stored), "stored: $stored")
        }
    }

    @Test
    fun tooFewColorsAreFilledWithTheDefaultOfTheirPlace() {
        assertEquals(listOf("#56B4E9", "#E69F00") + defaults.drop(2), CustomPalette.colors("#56B4E9,#E69F00"))
    }

    @Test
    fun moreThanEightColorsAreCut() {
        assertEquals(okabeIto, CustomPalette.colors((okabeIto + "#123456").joinToString(",")))
    }

    @Test
    fun onlyAWrongColorGetsTheDefaultOfItsPlace() {
        for (wrong in listOf("", "#", "red", "#E69F0", "#E69F000", "#GG0000", "#FFE69F00", "##E69F00", "#E69 00")) {
            val stored = okabeIto.toMutableList().also { it[3] = wrong }.joinToString(",")
            val expected = okabeIto.toMutableList().also { it[3] = defaults[3] }
            assertEquals(expected, CustomPalette.colors(stored), "wrong color: $wrong")
        }
    }

    @Test
    fun smallLettersSpacesAndAMissingSignAreRead() {
        val stored = okabeIto.joinToString(" , ") { it.lowercase().removePrefix("#") }
        assertEquals(okabeIto, CustomPalette.colors(stored))
    }

    @Test
    fun whatIsWrittenIsReadAgain() {
        assertEquals(okabeIto, CustomPalette.colors(CustomPalette.store(okabeIto)))
        assertEquals(CustomPalette.DEFAULT_COLORS, CustomPalette.store(defaults))
        assertEquals(CustomPalette.DEFAULT_COLORS, CustomPalette.store(emptyList()))
    }

    @Test
    fun aHexTextIsCompleteWithSixHexSigns() {
        for (text in listOf("E69F00", "e69f00", "#E69F00", "000000")) assertTrue(CustomPalette.isComplete(text), text)
        for (text in listOf("", "#", "E69F0", "E69F000", "E69G00", "+69F00", "-69F00")) {
            assertFalse(CustomPalette.isComplete(text), text)
        }
    }

    @Test
    fun aTypedHexTextKeepsAtMostSixCapitalHexSigns() {
        assertEquals("", CustomPalette.cleanHexText(""))
        assertEquals("E6", CustomPalette.cleanHexText("e6"))
        assertEquals("E69F00", CustomPalette.cleanHexText("#e69f00"))
        assertEquals("E69F00", CustomPalette.cleanHexText(" e6 9f-00zz11"))
    }

    @Test
    fun aTypedNumberStaysEmptyAndIsAtMost255() {
        val texts = mapOf("" to "", "x" to "", "0" to "0", "05" to "5", "2 5" to "25", "-7" to "7", "255" to "255", "256" to "255", "999" to "255", "1234" to "123")
        for ((typed, clean) in texts) assertEquals(clean, CustomPalette.cleanNumberText(typed), "typed: $typed")
    }

    @Test
    fun onePartOfAColorIsReadAndChanged() {
        assertEquals(listOf(0xE6, 0x9F, 0), ColorPart.entries.map { CustomPalette.part("#E69F00", it) })
        assertEquals("#009F00", CustomPalette.withPart("#E69F00", ColorPart.RED, 0))
        assertEquals("#E6FF00", CustomPalette.withPart("#E69F00", ColorPart.GREEN, 255))
        assertEquals("#E69F07", CustomPalette.withPart("#E69F00", ColorPart.BLUE, 7))
    }

    @Test
    fun aPartOutsideTheRangeGetsTheNearestValue() {
        assertEquals("#009F00", CustomPalette.withPart("#E69F00", ColorPart.RED, -1))
        assertEquals("#E69FFF", CustomPalette.withPart("#E69F00", ColorPart.BLUE, 256))
    }

    @Test
    fun threePartsMakeAColor() {
        assertEquals("#E69F00", CustomPalette.color(red = 0xE6, green = 0x9F, blue = 0))
        assertEquals("#00FF0A", CustomPalette.color(red = -20, green = 300, blue = 10))
    }

    /** The place on the screen that the label and the name of a slot say, in degrees from the right, clockwise. */
    private val places = mapOf(
        ("E" to "Right") to 0, ("SE" to "Down-right") to 45, ("S" to "Down") to 90, ("SW" to "Down-left") to 135,
        ("W" to "Left") to 180, ("NW" to "Up-left") to 225, ("N" to "Up") to 270, ("NE" to "Up-right") to 315,
    )

    @Test
    fun eachSlotNamesThePlaceWhereTheDialShowsItsColor() {
        val colors = ColorPaletteType.OKABE_ITO
        for (mode in DialSectionMode.entries) {
            val isSix = mode == DialSectionMode.SIX_SECTION
            val dial = KeyboardLogic().apply { dialSectionMode = mode }
            val palette = if (isSix) ColorPalettes.getPalette6(colors) else ColorPalettes.getPalette(colors)
            val slots = CustomPalette.slots(mode, KeyboardLanguage.ENGLISH)
            assertEquals(palette.size, slots.size)
            slots.forEachIndexed { index, slot ->
                val name = slot.spokenName.removePrefix("Color ${index + 1}, ")
                val radians = places.getValue(slot.label to name) * PI / 180
                val direction = dial.getDirectionFromXY(100 * cos(radians).toFloat(), 100 * sin(radians).toFloat())
                val shown = if (isSix) ColorPalettes.getColorForDirectionHex6(direction, colors)
                    else ColorPalettes.getColorForDirectionHex(direction, colors)
                assertEquals(palette[index].hex, shown, "$mode, ${slot.label}")
            }
        }
    }

    @Test
    fun theNameOfASlotIsInTheLanguageOfTheUser() {
        val slot = CustomPalette.slots(DialSectionMode.SIX_SECTION, KeyboardLanguage.GERMAN).first()
        assertEquals(PaletteSlot("NW", "Farbe 1, Links oben"), slot)
    }

    @Test
    fun theLastTwoColorsStayWhenAllSixSlotsChange() {
        var colors = CustomPalette.colors(CustomPalette.store(okabeIto))
        for (index in CustomPalette.slots(DialSectionMode.SIX_SECTION, KeyboardLanguage.ENGLISH).indices) {
            colors = CustomPalette.withColor(colors, index, "#12345$index")
        }
        val stored = CustomPalette.store(colors).split(",")
        assertEquals(List(6) { "#12345$it" } + okabeIto.takeLast(2), stored)
    }

    @Test
    fun editorTextsAreTranslatedInEveryLanguage() {
        val texts = listOf(
            "Change the colors in the settings of the ERICK app.", "Color", "Edit Colors", "Custom Palette",
            "Create Your Own", "Pick your own 8 colors", "Tap a slot to edit its color:", "Pick Color", "Hex Color",
            "Up", "Up-right", "Right", "Down-right", "Down", "Down-left", "Left", "Up-left",
        )
        for (language in KeyboardLanguage.entries - KeyboardLanguage.ENGLISH) for (text in texts) {
            val translation = ErickAppTranslations.text(language, text)
            // The Spanish word is the same as in English
            if (language to text != KeyboardLanguage.SPANISH to "Color") {
                assertNotEquals(text, translation, "Missing translation for $language")
            }
            assertTrue(translation.all { it.code < 128 }, "Accent in the $language text: $translation")
        }
    }
}

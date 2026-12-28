package com.vatoo.erick

import com.vatoo.erick.shared.ColorPaletteType
import com.vatoo.erick.shared.ColorPalettes
import com.vatoo.erick.shared.CustomLayout
import com.vatoo.erick.shared.CustomPalette
import com.vatoo.erick.shared.KeyboardLanguage
import org.junit.Assert.assertEquals
import org.junit.Test

class KeyboardStyleTest {
    private val customColors = List(8) { "#12345$it" }

    private fun layoutEditorColors(colorblindMode: Boolean, palette: String): List<String> =
        layoutEditorPalette(colorblindMode, palette, CustomPalette.store(customColors)).map { it.hex }

    private fun colors(type: ColorPaletteType): List<String> = ColorPalettes.getPalette(type).map { it.hex }

    @Test
    fun theLayoutEditorHasTheColorsOfTheKeyboard() {
        assertEquals(customColors, layoutEditorColors(false, PreferencesManager.PALETTE_CUSTOM))
        assertEquals(colors(ColorPaletteType.PASTEL), layoutEditorColors(false, PreferencesManager.PALETTE_PASTEL))
        assertEquals(colors(ColorPaletteType.DEFAULT), layoutEditorColors(false, PreferencesManager.PALETTE_OKABE_ITO))
        assertEquals(colors(ColorPaletteType.OKABE_ITO), layoutEditorColors(true, PreferencesManager.PALETTE_OKABE_ITO))
        assertEquals(colors(ColorPaletteType.TRITANOPIA), layoutEditorColors(true, PreferencesManager.PALETTE_TRITANOPIA))
    }

    @Test
    fun theSettingsNameTheLayoutThatTheKeyboardUses() {
        val custom = CustomLayout(
            id = "1", name = "My layout",
            normalChordMap = emptyMap(), shiftedChordMap = emptyMap(),
            singleSwipeNormalMap = emptyMap(), singleSwipeShiftedMap = emptyMap(),
        )
        fun name(
            layout: String,
            sixSections: Boolean,
            language: String = PreferencesManager.LANGUAGE_ENGLISH,
            customLayout: CustomLayout? = custom,
        ) = usedLayoutName(layout, customLayout, sixSections, language)

        assertEquals("My layout", name(PreferencesManager.LAYOUT_CUSTOM, sixSections = false))
        // A custom layout needs 8 sections, and one that is gone cannot type
        assertEquals("Logical (A-Z)", name(PreferencesManager.LAYOUT_CUSTOM, sixSections = true))
        assertEquals("Logical (A-Z)", name(PreferencesManager.LAYOUT_CUSTOM, sixSections = false, customLayout = null))
        for (sixSections in listOf(false, true)) {
            assertEquals("Logical (A-Z)", name(PreferencesManager.LAYOUT_LOGICAL, sixSections))
            assertEquals("Efficiency", name(PreferencesManager.LAYOUT_EFFICIENCY, sixSections))
            // Only English has the Efficiency layout
            val spanish = KeyboardLanguage.SPANISH.key
            assertEquals(erickText(spanish, "Logical (A-Z)"), name(PreferencesManager.LAYOUT_EFFICIENCY, sixSections, spanish))
        }
    }
}

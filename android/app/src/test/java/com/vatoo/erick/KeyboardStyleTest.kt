package com.vatoo.erick

import com.vatoo.erick.shared.ColorPaletteType
import com.vatoo.erick.shared.ColorPalettes
import com.vatoo.erick.shared.CustomPalette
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
}

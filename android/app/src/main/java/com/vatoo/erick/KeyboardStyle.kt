package com.vatoo.erick

import android.content.Context
import android.content.res.Configuration
import android.graphics.Color
import android.graphics.Typeface
import androidx.core.content.res.ResourcesCompat
import com.vatoo.erick.shared.ColorEntry
import com.vatoo.erick.shared.ColorPaletteType
import com.vatoo.erick.shared.ColorPalettes
import com.vatoo.erick.shared.LayoutType

// What the stored preferences mean for the drawing, for the keyboard and for its preview in the settings.

internal fun layoutTypeFor(layout: String): LayoutType = when (layout) {
    PreferencesManager.LAYOUT_EFFICIENCY -> LayoutType.EFFICIENCY
    PreferencesManager.LAYOUT_CUSTOM -> LayoutType.CUSTOM
    else -> LayoutType.LOGICAL
}

internal fun paletteTypeFor(colorblindMode: Boolean, palette: String): ColorPaletteType {
    return if (colorblindMode) {
        when (palette) {
            PreferencesManager.PALETTE_DEUTERANOPIA -> ColorPaletteType.DEUTERANOPIA
            PreferencesManager.PALETTE_PROTANOPIA -> ColorPaletteType.PROTANOPIA
            PreferencesManager.PALETTE_TRITANOPIA -> ColorPaletteType.TRITANOPIA
            else -> ColorPaletteType.OKABE_ITO
        }
    } else {
        when (palette) {
            PreferencesManager.PALETTE_PASTEL -> ColorPaletteType.PASTEL
            PreferencesManager.PALETTE_CUSTOM -> ColorPaletteType.CUSTOM
            else -> ColorPaletteType.DEFAULT
        }
    }
}

/** Gives the stored colors of the custom palette to the shared palettes. */
internal fun applyCustomPalette(colors: String) {
    val hexList = colors.split(",").map { it.trim() }
    val names = listOf("Color 1", "Color 2", "Color 3", "Color 4", "Color 5", "Color 6", "Color 7", "Color 8")
    val entries = hexList.mapIndexed { i, hex ->
        ColorEntry(names.getOrElse(i) { "Color ${i + 1}" }, hex)
    }
    if (entries.size == 8) {
        ColorPalettes.setCustomPalette(entries)
    }
    if (entries.size >= 6) {
        ColorPalettes.setCustomPalette6(entries.take(6))
    }
}

internal fun isDarkTheme(context: Context, themeMode: String): Boolean {
    return when (themeMode) {
        PreferencesManager.THEME_DARK, PreferencesManager.THEME_AMOLED -> true
        PreferencesManager.THEME_LIGHT -> false
        else -> {
            val nightMode = context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
            nightMode == Configuration.UI_MODE_NIGHT_YES
        }
    }
}

internal fun keyboardBackgroundColor(isDark: Boolean, isPureBlack: Boolean): Int = when {
    isPureBlack -> AmoledColors.BACKGROUND
    isDark -> Color.parseColor("#1E1E1E")
    else -> Color.parseColor("#ECEFF1")
}

/** Null is the system font. */
internal fun typefaceFor(context: Context, fontPreference: String): Typeface? {
    return when (fontPreference) {
        PreferencesManager.FONT_VERDANA -> Typeface.SANS_SERIF
        PreferencesManager.FONT_GEORGIA -> Typeface.SERIF
        PreferencesManager.FONT_OPENDYSLEXIC -> {
            try {
                ResourcesCompat.getFont(context, R.font.opendyslexic_regular)
            } catch (_: Exception) {
                null
            }
        }
        else -> null
    }
}

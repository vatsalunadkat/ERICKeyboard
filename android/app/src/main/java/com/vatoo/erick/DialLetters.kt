package com.vatoo.erick

import com.vatoo.erick.shared.DialSectionMode
import com.vatoo.erick.shared.Direction
import com.vatoo.erick.shared.KeyboardLanguage
import com.vatoo.erick.shared.KeyboardLogic
import com.vatoo.erick.shared.KeyboardMode
import com.vatoo.erick.shared.LayoutType

/** The letters of each row of the letter dial: those that [logic] types, or those of a custom layout. */
internal fun dialLetters(
    logic: KeyboardLogic,
    sixSectionMode: Boolean,
    language: KeyboardLanguage,
    mode: KeyboardMode,
    layout: LayoutType,
    customNormal: Map<Direction, List<String>>?,
    customShifted: Map<Direction, List<String>>?
): Map<Direction, List<String>> {
    val isSymbols = mode == KeyboardMode.SYMBOLS || mode == KeyboardMode.SYMBOLS_SHIFTED
    if (layout == LayoutType.CUSTOM && !isSymbols) {
        val custom = if (mode == KeyboardMode.NORMAL) customNormal ?: customShifted else customShifted
        if (custom != null) return custom
    }
    logic.dialSectionMode = if (sixSectionMode) DialSectionMode.SIX_SECTION else DialSectionMode.EIGHT_SECTION
    logic.activeLanguage = language
    return logic.getDirections().associateWith { logic.getCharactersForDirection(it, mode, layout) }
}

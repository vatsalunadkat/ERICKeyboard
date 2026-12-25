package com.vatoo.erick

import com.vatoo.erick.shared.CustomLayout
import com.vatoo.erick.shared.DialSectionMode
import com.vatoo.erick.shared.Direction
import com.vatoo.erick.shared.KeyboardLanguage
import com.vatoo.erick.shared.KeyboardLogic
import com.vatoo.erick.shared.KeyboardMode
import com.vatoo.erick.shared.LayoutType

/** The letters of each row of the letter dial, from the same code that types them. */
internal fun dialLetters(
    logic: KeyboardLogic,
    sixSectionMode: Boolean,
    language: KeyboardLanguage,
    mode: KeyboardMode,
    layout: LayoutType,
    customLayout: CustomLayout?
): Map<Direction, List<String>> {
    logic.dialSectionMode = if (sixSectionMode) DialSectionMode.SIX_SECTION else DialSectionMode.EIGHT_SECTION
    logic.activeLanguage = language
    return logic.getDirections().associateWith { logic.getCharactersForDirection(it, mode, layout, customLayout) }
}

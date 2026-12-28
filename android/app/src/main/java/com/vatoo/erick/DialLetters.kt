package com.vatoo.erick

import com.vatoo.erick.shared.CustomLayout
import com.vatoo.erick.shared.DialSectionMode
import com.vatoo.erick.shared.Direction
import com.vatoo.erick.shared.InputAction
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

/** The icon and the text of a swipe on the action dial, from the same code that runs it. */
internal fun dialAction(
    logic: KeyboardLogic,
    sixSectionMode: Boolean,
    language: KeyboardLanguage,
    direction: Direction,
    mode: KeyboardMode,
    customLayout: CustomLayout?
): Pair<String, String> {
    logic.dialSectionMode = if (sixSectionMode) DialSectionMode.SIX_SECTION else DialSectionMode.EIGHT_SECTION
    logic.activeLanguage = language
    val iconName = when (logic.getSingleSwipeResult(direction, mode, customLayout)) {
        InputAction.MOVE_HOME -> "home"
        InputAction.MOVE_END -> "end"
        InputAction.SPACE -> "space"
        InputAction.ENTER -> "enter"
        InputAction.TOGGLE_SHIFT -> "shift"
        InputAction.BACKSPACE -> "backspace"
        InputAction.TOGGLE_CAPS -> "capslock"
        else -> ""
    }
    return iconName to logic.getSingleSwipeLabel(direction, mode, customLayout)
}

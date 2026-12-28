package com.vatoo.erick.shared

import kotlin.math.atan2
import kotlin.math.PI

class KeyboardLogic {

    // Current dial section mode (set by the state machine based on user preference)
    var dialSectionMode: DialSectionMode = DialSectionMode.EIGHT_SECTION
    var activeLanguage: KeyboardLanguage = KeyboardLanguage.ENGLISH

    // --- Part 1: Pure math — convert coordinates to direction ---
    fun getDirectionFromXY(x: Float, y: Float): Direction {
        val radians = atan2(y.toDouble(), x.toDouble())
        var degrees = (radians * 180.0 / PI)
        if (degrees < 0) {
            degrees += 360.0
        }

        return if (dialSectionMode == DialSectionMode.SIX_SECTION) {
            getDirection6Section(degrees)
        } else {
            getDirection8Section(degrees)
        }
    }

    private fun getDirection8Section(degrees: Double): Direction {
        return when {
            degrees >= 337.5 || degrees < 22.5 -> Direction.E
            degrees >= 22.5 && degrees < 67.5 -> Direction.SE
            degrees >= 67.5 && degrees < 112.5 -> Direction.S
            degrees >= 112.5 && degrees < 157.5 -> Direction.SW
            degrees >= 157.5 && degrees < 202.5 -> Direction.W
            degrees >= 202.5 && degrees < 247.5 -> Direction.NW
            degrees >= 247.5 && degrees < 292.5 -> Direction.N
            degrees >= 292.5 && degrees < 337.5 -> Direction.NE
            else -> Direction.NONE
        }
    }

    // 6-section: 6 directions × 60° each (rotated -30° so horizontal = Space/Backspace)
    // NE (300°), SE (0°), S (60°), SW (120°), NW (180°), N (240°)
    private fun getDirection6Section(degrees: Double): Direction {
        return when {
            degrees >= 330.0 || degrees < 30.0 -> Direction.SE   // 0° ± 30° (right = Space)
            degrees >= 30.0 && degrees < 90.0 -> Direction.S     // 60° ± 30°
            degrees >= 90.0 && degrees < 150.0 -> Direction.SW   // 120° ± 30°
            degrees >= 150.0 && degrees < 210.0 -> Direction.NW  // 180° ± 30° (left = Backspace)
            degrees >= 210.0 && degrees < 270.0 -> Direction.N   // 240° ± 30°
            degrees >= 270.0 && degrees < 330.0 -> Direction.NE  // 300° ± 30°
            else -> Direction.NONE
        }
    }

    // --- Part 2: Chord data dictionary (unchanged) ---

    // ========== LOGICAL LAYOUT ==========
    private val normalMap = mapOf(
        Direction.N  to listOf("a", "b", "c", "d", "e", "", "", "'"),
        Direction.NE to listOf("f", "g", "h", "i", "j", "", "", "/"),
        Direction.E  to listOf("k", "l", "m", "n", "o", "", "", ";"),
        Direction.SE to listOf("p", "q", "r", "s", "t", "", "", "-"),
        Direction.S  to listOf("u", "v", "w", "x", "y", "", "", "="),
        Direction.SW to listOf("z", "\\", "[", "]", "`", "", "", ""),
        Direction.W  to listOf("1", "2", "3", "4", "5", "", "", ""),
        Direction.NW to listOf("6", "7", "8", "9", "0", "", "", "")
    )

    private val shiftedMap = mapOf(
        Direction.N  to listOf("A", "B", "C", "D", "E", "", "", "\""),
        Direction.NE to listOf("F", "G", "H", "I", "J", "", "", "?"),
        Direction.E  to listOf("K", "L", "M", "N", "O", "", "", ":"),
        Direction.SE to listOf("P", "Q", "R", "S", "T", "", "", "_"),
        Direction.S  to listOf("U", "V", "W", "X", "Y", "", "", "+"),
        Direction.SW to listOf("Z", "|", "{", "}", "~", "", "", ""),
        Direction.W  to listOf("!", "@", "#", "$", "%", "", "", ""),
        Direction.NW to listOf("^", "&", "*", "(", ")", "", "", "")
    )

    // ========== EFFICIENCY LAYOUT ==========
    // Updated to the measured exact rerun winner for the shipped 8-section symbol inventory.
    // Left direction = row, Right direction index: N=0, NE=1, E=2, SE=3, S=4, SW=5, W=6, NW=7
    private val efficiencyNormalMap = mapOf(
        Direction.N  to listOf("c", "a", "h", "/", "", "", "]", "k"),
        Direction.NE to listOf("i", "t", "s", "u", "", "", "\\", "x"),
        Direction.E  to listOf("v", "r", "e", "n", "q", "", "", "["),
        Direction.SE to listOf("4", "f", "l", "o", "w", "`", "", ""),
        Direction.S  to listOf("", "", "=", "d", "g", ";", "3", ""),
        Direction.SW to listOf("", "", "", "'", "z", "m", "j", "7"),
        Direction.W  to listOf("0", "", "", "", "8", "6", "b", "2"),
        Direction.NW to listOf("p", "-", "9", "", "", "1", "5", "y")
    )

    private val efficiencyShiftedMap = mapOf(
        Direction.N  to listOf("C", "A", "H", "?", "", "", "}", "K"),
        Direction.NE to listOf("I", "T", "S", "U", "", "", "|", "X"),
        Direction.E  to listOf("V", "R", "E", "N", "Q", "", "", "{"),
        Direction.SE to listOf("$", "F", "L", "O", "W", "~", "", ""),
        Direction.S  to listOf("", "", "+", "D", "G", ":", "#", ""),
        Direction.SW to listOf("", "", "", "\"", "Z", "M", "J", "&"),
        Direction.W  to listOf(")", "", "", "", "*", "^", "B", "@"),
        Direction.NW to listOf("P", "_", "(", "", "", "!", "%", "Y")
    )

    // ========== 6-SECTION LOGICAL LAYOUT (6x6 = 36 slots) ==========
    // Left direction = row, Right direction: N=0, NE=1, SE=2, S=3, SW=4, NW=5
    private val normalMap6 = mapOf(
        Direction.N  to listOf("a", "b", "c", "d", "e", "f"),
        Direction.NE to listOf("g", "h", "i", "j", "k", "l"),
        Direction.SE to listOf("m", "n", "o", "p", "q", "r"),
        Direction.S  to listOf("s", "t", "u", "v", "w", "x"),
        Direction.SW to listOf("y", "z", "1", "2", "3", "4"),
        Direction.NW to listOf("5", "6", "7", "8", "9", "0")
    )

    private val shiftedMap6 = mapOf(
        Direction.N  to listOf("A", "B", "C", "D", "E", "F"),
        Direction.NE to listOf("G", "H", "I", "J", "K", "L"),
        Direction.SE to listOf("M", "N", "O", "P", "Q", "R"),
        Direction.S  to listOf("S", "T", "U", "V", "W", "X"),
        Direction.SW to listOf("Y", "Z", "!", "@", "#", "$"),
        Direction.NW to listOf("%", "^", "&", "*", "(", ")")
    )

    // ========== 6-SECTION EFFICIENCY LAYOUT ==========
    // Updated to the Branch 3 shipped-wheel mixed-shortform winner.
    private val efficiencyNormalMap6 = mapOf(
        Direction.N  to listOf("c", "s", "h", "6", "q", "u"),
        Direction.NE to listOf("i", "t", "r", "y", "7", "x"),
        Direction.SE to listOf("v", "a", "e", "p", "j", "8"),
        Direction.S  to listOf("1", "f", "d", "l", "b", "9"),
        Direction.SW to listOf("5", "3", "2", "z", "g", "m"),
        Direction.NW to listOf("n", "k", "4", "0", "w", "o")
    )

    private val efficiencyShiftedMap6 = mapOf(
        Direction.N  to listOf("C", "S", "H", "^", "Q", "U"),
        Direction.NE to listOf("I", "T", "R", "Y", "&", "X"),
        Direction.SE to listOf("V", "A", "E", "P", "J", "*"),
        Direction.S  to listOf("!", "F", "D", "L", "B", "("),
        Direction.SW to listOf("%", "#", "@", "Z", "G", "M"),
        Direction.NW to listOf("N", "K", "$", ")", "W", "O")
    )

    // ========== 6-SECTION SYMBOLS MODE ==========
    // Updated to the measured mixed-shortform symbol-cluster winner while preserving the
    // shipped utility wheel and the existing shifted-symbol slot pairings.
    private val symbolsNormalMap6 = mapOf(
        Direction.N  to listOf("-", ">", "<", "", "_", "%"),
        Direction.NE to listOf("=", "?", "}", "&", "", "~"),
        Direction.SE to listOf(",", "+", "\\", ".", ")", ""),
        Direction.S  to listOf("@", "]", "*", "#", "!", "{"),
        Direction.SW to listOf("^", "", "$", "|", "/", "'"),
        Direction.NW to listOf("\"", ";", "`", "(", "[", ":")
    )

    private val symbolsShiftedMap6 = mapOf(
        Direction.N  to listOf("\u2013", "\u2211", "\u03C0", "", "\u2192", "\u2030"),
        Direction.NE to listOf("\u2014", "\u221E", "\u201D", "\u00D7", "", "\u00B5"),
        Direction.SE to listOf("\u2264", "\u2190", "\u2026", "\u2265", "\u00BB", ""),
        Direction.S  to listOf("\u20AC", "\u2019", "\u00F7", "\u00A5", "\u00A3", "\u201C"),
        Direction.SW to listOf("\u00B0", "", "\u00A2", "\u00B7", "\u221A", "\u00B1"),
        Direction.NW to listOf("\u2260", "\u00BF", "\u0394", "\u00AB", "\u2018", "\u00A1")
    )

    // Direction lists for each mode
    companion object {
        val directions8 = listOf(
            Direction.N, Direction.NE, Direction.E, Direction.SE,
            Direction.S, Direction.SW, Direction.W, Direction.NW
        )
        val directions6 = listOf(
            Direction.N, Direction.NE, Direction.SE,
            Direction.S, Direction.SW, Direction.NW
        )
        val previewDirections6 = listOf(
            Direction.NE, Direction.SE, Direction.S,
            Direction.SW, Direction.NW, Direction.N
        )

        /** The long words on the action dial, with "-" where a line may end. */
        private val longWords = listOf(
            "Retro-ceso", "Leer-zeichen", "Rück-taste", "Feststell-taste",
            "Mellom-rom", "Mellem-rum", "Mellan-slag", "Askel-palautus"
        ).map { it.replace("-", "") to it.replace("-", "\u00AD") }
    }

    fun getDirections(): List<Direction> {
        return if (dialSectionMode == DialSectionMode.SIX_SECTION) directions6 else directions8
    }

    fun getPreviewDirections(): List<Direction> {
        return if (dialSectionMode == DialSectionMode.SIX_SECTION) previewDirections6 else directions8
    }

    private fun getRightIndex(rightDir: Direction): Int {
        return if (dialSectionMode == DialSectionMode.SIX_SECTION) {
            getRightIndex6(rightDir)
        } else {
            getRightIndex8(rightDir)
        }
    }

    private fun getRightIndex8(rightDir: Direction): Int {
        return when (rightDir) {
            Direction.N -> 0; Direction.NE -> 1; Direction.E -> 2
            Direction.SE -> 3; Direction.S -> 4; Direction.SW -> 5
            Direction.W -> 6; Direction.NW -> 7
            else -> -1
        }
    }

    private fun getRightIndex6(rightDir: Direction): Int {
        return when (rightDir) {
            Direction.N -> 0; Direction.NE -> 1; Direction.SE -> 2
            Direction.S -> 3; Direction.SW -> 4; Direction.NW -> 5
            else -> -1
        }
    }

    fun getChordResult(leftDir: Direction, rightDir: Direction, mode: KeyboardMode, layout: LayoutType = LayoutType.LOGICAL, customLayout: CustomLayout? = null): String {
        if (leftDir == Direction.NONE || rightDir == Direction.NONE) return ""
        val index = getRightIndex(rightDir)
        if (index == -1) return ""
        val currentMap = resolveChordMap(mode, layout, customLayout)
        val charList = currentMap[leftDir] ?: return ""
        return charList.getOrNull(index) ?: ""
    }

    /** The custom layout, or null when the dials have another number of sections. */
    private fun activeCustomLayout(customLayout: CustomLayout?): CustomLayout? =
        customLayout?.takeIf { it.worksWith(dialSectionMode) }

    private fun resolveChordMap(mode: KeyboardMode, layout: LayoutType, customLayout: CustomLayout?): Map<Direction, List<String>> {
        val activeCustomLayout = activeCustomLayout(customLayout)
        val effectiveLayout = if (layout == LayoutType.EFFICIENCY && !KeyboardLanguageProfiles.supportsEfficiencyLayout(activeLanguage)) {
            LayoutType.LOGICAL
        } else {
            layout
        }

        // Symbols mode (6-section only)
        if (mode == KeyboardMode.SYMBOLS) {
            return languageMaps().symbolsNormal
        }
        if (mode == KeyboardMode.SYMBOLS_SHIFTED) {
            return languageMaps().symbolsShifted
        }

        if (dialSectionMode == DialSectionMode.SIX_SECTION) {
            return when {
                effectiveLayout == LayoutType.CUSTOM && activeCustomLayout != null -> {
                    if (mode == KeyboardMode.NORMAL) activeCustomLayout.normalChordMap
                    else activeCustomLayout.shiftedChordMap
                }
                effectiveLayout == LayoutType.EFFICIENCY && mode == KeyboardMode.NORMAL -> efficiencyNormalMap6
                effectiveLayout == LayoutType.EFFICIENCY -> efficiencyShiftedMap6
                mode == KeyboardMode.NORMAL -> normalMap6
                else -> shiftedMap6
            }
        }

        // 8-section (original)
        return when {
            effectiveLayout == LayoutType.CUSTOM && activeCustomLayout != null -> {
                if (mode == KeyboardMode.NORMAL) activeCustomLayout.normalChordMap
                else activeCustomLayout.shiftedChordMap
            }
            effectiveLayout == LayoutType.EFFICIENCY && mode == KeyboardMode.NORMAL -> efficiencyNormalMap
            effectiveLayout == LayoutType.EFFICIENCY -> efficiencyShiftedMap
            mode == KeyboardMode.NORMAL -> languageMaps().normal
            else -> languageMaps().shifted
        }
    }

    /** The maps that depend on the language. */
    private class LanguageMaps(
        val normal: Map<Direction, List<String>>,
        val shifted: Map<Direction, List<String>>,
        val symbolsNormal: Map<Direction, List<String>>,
        val symbolsShifted: Map<Direction, List<String>>
    )

    private val builtLanguageMaps = mutableMapOf<KeyboardLanguage, LanguageMaps>()

    private fun languageMaps(): LanguageMaps = builtLanguageMaps.getOrPut(activeLanguage) {
        val language = activeLanguage
        LanguageMaps(
            normal = applyOverlay(normalMap, KeyboardLanguageProfiles.logical8NormalOverlay(language)),
            shifted = applyOverlay(shiftedMap, KeyboardLanguageProfiles.logical8ShiftedOverlay(language)),
            symbolsNormal = applyOverlay(symbolsNormalMap6, KeyboardLanguageProfiles.symbols6NormalOverlay(language)),
            symbolsShifted = applyOverlay(
                symbolsShiftedMap6,
                KeyboardLanguageProfiles.symbols6ShiftedOverlay(language, symbolsNormalMap6, symbolsShiftedMap6)
            )
        )
    }

    private fun applyOverlay(
        baseMap: Map<Direction, List<String>>,
        overlay: Map<Direction, Map<Int, String>>
    ): Map<Direction, List<String>> {
        if (overlay.isEmpty()) return baseMap

        return baseMap.mapValues { (direction, values) ->
            val rowOverlay = overlay[direction].orEmpty()
            if (rowOverlay.isEmpty()) {
                values
            } else {
                values.mapIndexed { index, value -> rowOverlay[index] ?: value }
            }
        }
    }

    fun getCharactersForDirection(dir: Direction, mode: KeyboardMode, layout: LayoutType = LayoutType.LOGICAL, customLayout: CustomLayout? = null): List<String> {
        val currentMap = resolveChordMap(mode, layout, customLayout)
        return currentMap[dir] ?: emptyList()
    }

    /**
     * Returns the character at position [rightDir] across ALL left-dial groups.
     * Used for right-dial-only preview: e.g. holding right-dial N (index 0)
     * returns the first character from every left-dial group.
     * Each entry in the returned list is a pair of (leftDirection, character).
     */
    fun getCharactersAtPosition(rightDir: Direction, mode: KeyboardMode, layout: LayoutType = LayoutType.LOGICAL, customLayout: CustomLayout? = null): List<Pair<Direction, String>> {
        val index = getRightIndex(rightDir)
        if (index == -1) return emptyList()
        val currentMap = resolveChordMap(mode, layout, customLayout)
        val allLeftDirs = getDirections()
        return allLeftDirs.mapNotNull { leftDir ->
            val chars = currentMap[leftDir] ?: return@mapNotNull null
            val ch = chars.getOrNull(index) ?: ""
            if (ch.isNotBlank()) leftDir to ch else null
        }
    }

    // --- Part 3: Action mapping (uses cross-platform InputAction) ---

    // Note: Return type is Any because a single swipe may return a character (String) or a command (InputAction)
    fun getSingleSwipeResult(dir: Direction, mode: KeyboardMode, customLayout: CustomLayout? = null): Any? {
        val activeCustomLayout = activeCustomLayout(customLayout)
        if (activeCustomLayout != null) {
            val map = if (mode != KeyboardMode.NORMAL) activeCustomLayout.singleSwipeShiftedMap else activeCustomLayout.singleSwipeNormalMap
            val binding = map[dir] ?: return null
            return when (binding) {
                is SingleSwipeBinding.Character -> binding.char
                is SingleSwipeBinding.Action -> binding.action
            }
        }

        if (dialSectionMode == DialSectionMode.SIX_SECTION) {
            return getSingleSwipeResult6(dir, mode)
        }

        val isShifted = mode != KeyboardMode.NORMAL
        return when (dir) {
            Direction.N  -> if (isShifted) InputAction.MOVE_END else InputAction.MOVE_HOME
            Direction.NE -> if (isShifted) "<" else ","
            Direction.E  -> InputAction.SPACE
            Direction.SE -> if (isShifted) ">" else "."
            Direction.S  -> InputAction.ENTER
            Direction.SW -> InputAction.TOGGLE_SHIFT
            Direction.W  -> InputAction.BACKSPACE
            Direction.NW -> InputAction.TOGGLE_CAPS
            else -> null
        }
    }

    // 6-section single-swipe actions (rotated to match 8-section horizontal feel):
    // NE (upper-right) = Shift
    // SE (right)       = Spacebar
    // S  (lower-right) = Period
    // SW (lower-left)  = Enter
    // NW (left)        = Backspace
    // N  (upper-left)  = Symbols toggle
    private fun getSingleSwipeResult6(dir: Direction, mode: KeyboardMode): Any? {
        val isShifted = mode != KeyboardMode.NORMAL && mode != KeyboardMode.SYMBOLS && mode != KeyboardMode.SYMBOLS_SHIFTED
        return when (dir) {
            Direction.NE -> InputAction.TOGGLE_SHIFT
            Direction.SE -> InputAction.SPACE
            Direction.S  -> if (isShifted) ">" else "."
            Direction.SW -> InputAction.ENTER
            Direction.NW -> InputAction.BACKSPACE
            Direction.N  -> InputAction.TOGGLE_SYMBOLS
            else -> null
        }
    }

    /**
     * What the action dial shows for a swipe: the character that it types, or the name of its action in
     * [activeLanguage]. A soft hyphen (U+00AD) in a name is a place where a line may end, and then shows as "-".
     */
    fun getSingleSwipeLabel(dir: Direction, mode: KeyboardMode, customLayout: CustomLayout? = null): String {
        return when (val result = getSingleSwipeResult(dir, mode, customLayout)) {
            is String -> result
            is InputAction -> {
                // Many translations start with a small letter, because other texts use them inside a sentence
                val name = ErickAppTranslations.text(activeLanguage, getActionLabel(result, mode))
                    .replaceFirstChar { it.uppercase() }
                longWords.fold(name) { text, (word, withBreak) -> text.replace(word, withBreak) }
            }
            else -> ""
        }
    }

    /** The English name, which is the key of its translations. */
    private fun getActionLabel(action: InputAction, mode: KeyboardMode): String {
        val isCaps = mode == KeyboardMode.CAPS_LOCKED
        val isShifted = isCaps || mode == KeyboardMode.SHIFTED || mode == KeyboardMode.SYMBOLS_SHIFTED
        val isSymbols = mode == KeyboardMode.SYMBOLS || mode == KeyboardMode.SYMBOLS_SHIFTED
        return when (action) {
            InputAction.SPACE -> "Space"
            InputAction.ENTER -> if (isShifted) "New Line" else "Enter"
            InputAction.BACKSPACE -> "Backspace"
            InputAction.DELETE_FORWARD -> "Delete Forward"
            InputAction.DELETE_WORD -> "Delete Word"
            // The built-in 6-section dial has no Caps key, so there Shift turns Caps Lock off
            InputAction.TOGGLE_SHIFT -> if (isCaps && dialSectionMode == DialSectionMode.SIX_SECTION) "Caps Off" else "Shift"
            InputAction.TOGGLE_CAPS -> if (isCaps) "Caps Off" else "Caps"
            InputAction.TOGGLE_SYMBOLS -> if (isSymbols) "ABC" else "#+="
            InputAction.TOGGLE_EMOJI -> "Emoji"
            InputAction.MOVE_HOME -> "Home"
            InputAction.MOVE_END -> "End"
            InputAction.DPAD_UP -> "Move Up"
            InputAction.DPAD_DOWN -> "Move Down"
            InputAction.DPAD_LEFT -> "Move Left"
            InputAction.DPAD_RIGHT -> "Move Right"
            InputAction.PAGE_UP -> "Page Up"
            InputAction.PAGE_DOWN -> "Page Down"
            InputAction.TAB -> "Tab"
        }
    }
}

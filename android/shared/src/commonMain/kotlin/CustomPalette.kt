package com.vatoo.erick.shared

/** One of the three numbers of a color, in the order of the hex text. */
enum class ColorPart { RED, GREEN, BLUE }

/** A color that the user can change. [spokenName], the name for screen readers, is already in the language of the user. */
data class PaletteSlot(val label: String, val spokenName: String)

/**
 * The colors of the user, one for each direction of the dial. The platform stores one text: it passes the text to
 * [colors] and stores what [store] returns. A color is a text such as "#E69F00", as [colors] gives it.
 */
object CustomPalette {
    /** The stored text of a user who changed nothing: the colors of the default palette. */
    const val DEFAULT_COLORS = "#E60012,#F39800,#FFF100,#009944,#0068B7,#1D2088,#920783,#000000"

    private const val HEX_SIGNS = "0123456789ABCDEF"
    private const val HEX_LENGTH = 6
    private const val MAX_PART = 255

    private val defaultColors = DEFAULT_COLORS.split(",")

    // In the order of the colors. These are the places on the screen: with 6 sections, [Direction] does not name them.
    private val eightPlaces = listOf(
        "N" to "Up", "NE" to "Up-right", "E" to "Right", "SE" to "Down-right",
        "S" to "Down", "SW" to "Down-left", "W" to "Left", "NW" to "Up-left"
    )
    private val sixPlaces = listOf(
        "NW" to "Up-left", "NE" to "Up-right", "E" to "Right",
        "SE" to "Down-right", "SW" to "Down-left", "W" to "Left"
    )

    /** The colors that the dial uses. With 6 sections these are the first six, and the other two stay stored. */
    fun slots(sectionMode: DialSectionMode, language: KeyboardLanguage): List<PaletteSlot> {
        fun t(english: String) = ErickAppTranslations.text(language, english)
        val places = if (sectionMode == DialSectionMode.SIX_SECTION) sixPlaces else eightPlaces
        return places.mapIndexed { index, (label, name) -> PaletteSlot(label, "${t("Color")} ${index + 1}, ${t(name)}") }
    }

    /** Always eight valid colors. A missing or damaged color gets the default color of its place. */
    fun colors(stored: String?): List<String> {
        val texts = stored.orEmpty().split(",").map { it.trim() }
        return defaultColors.mapIndexed { index, default ->
            texts.getOrNull(index)?.takeIf(::isComplete)?.let { "#" + cleanHexText(it) } ?: default
        }
    }

    fun store(colors: List<String>): String = colors(colors.joinToString(",")).joinToString(",")

    fun withColor(colors: List<String>, index: Int, color: String): List<String> =
        colors.mapIndexed { i, old -> if (i == index) color else old }

    /** Whether a hex text, with or without "#", is a whole color. */
    fun isComplete(hexText: String): Boolean {
        val signs = hexText.removePrefix("#")
        return signs.length == HEX_LENGTH && signs.all { it.uppercaseChar() in HEX_SIGNS }
    }

    /** What a hex field shows after the user typed [text], without the "#". */
    fun cleanHexText(text: String): String = text.uppercase().filter { it in HEX_SIGNS }.take(HEX_LENGTH)

    /** What the field of a [ColorPart] shows after the user typed [text]: a number from 0 to 255, or nothing. */
    fun cleanNumberText(text: String): String =
        text.filter { it.isDigit() }.take(3).toIntOrNull()?.coerceAtMost(MAX_PART)?.toString().orEmpty()

    fun part(color: String, part: ColorPart): Int = color.removePrefix("#").substring(part.ordinal * 2).take(2).toInt(16)

    /** The same color with another number for [part]. A number outside 0 to 255 counts as the nearest one. */
    fun withPart(color: String, part: ColorPart, value: Int): String {
        val (red, green, blue) = ColorPart.entries.map { if (it == part) value else part(color, it) }
        return color(red, green, blue)
    }

    fun color(red: Int, green: Int, blue: Int): String = "#" + listOf(red, green, blue).joinToString("") {
        it.coerceIn(0, MAX_PART).toString(16).padStart(2, '0').uppercase()
    }
}

package com.vatoo.erick.shared

private const val ZERO_WIDTH_JOINER = 0x200D
private val FLAG_LETTERS = 0x1F1E6..0x1F1FF
private val SKIN_TONES = 0x1F3FB..0x1F3FF
private val FLAG_TAGS = 0xE0020..0xE007F
private val MARKS = setOf(CharCategory.NON_SPACING_MARK, CharCategory.COMBINING_SPACING_MARK, CharCategory.ENCLOSING_MARK)

/** The first character as a user sees it. An emoji or a letter with a separate accent can be several [Char]s. */
fun firstWholeCharacter(text: String): String =
    if (text.isEmpty()) "" else text.substring(0, wholeCharacterEnd(text, 0))

/**
 * What a field for one character keeps when its text changes from [old] to [typed]: the new character replaces the old one.
 * The user can type in front of the old character or behind it.
 */
fun replacedCharacter(old: String, typed: String): String {
    val withoutOld = if (firstWholeCharacter(typed) == old) typed.removePrefix(old) else typed
    return firstWholeCharacter(withoutOld.ifEmpty { typed })
}

/** The start of [text] with at most [maxLength] [Char]s. It leaves out a character that does not fit as a whole. */
internal fun limitedToWholeCharacters(text: String, maxLength: Int): String {
    var end = 0
    while (end < text.length) {
        val next = wholeCharacterEnd(text, end)
        if (next > maxLength) break
        end = next
    }
    return text.substring(0, end)
}

/** Where the character that the user sees at [start] ends. It must be the start of a character. */
internal fun wholeCharacterEnd(text: String, start: Int): Int {
    var end = start + codePointLength(text, start)
    if (codePoint(text, start) in FLAG_LETTERS && end < text.length && codePoint(text, end) in FLAG_LETTERS) end += 2
    while (end < text.length) {
        val next = codePoint(text, end)
        if (!belongsToTheCharacterBefore(next)) break
        end += codePointLength(text, end)
        if (next == ZERO_WIDTH_JOINER && end < text.length) end += codePointLength(text, end)
    }
    return end
}

private fun belongsToTheCharacterBefore(codePoint: Int): Boolean =
    codePoint == ZERO_WIDTH_JOINER || codePoint in SKIN_TONES || codePoint in FLAG_TAGS ||
        (codePoint <= 0xFFFF && codePoint.toChar().category in MARKS)

private fun codePointLength(text: String, index: Int): Int =
    if (text[index].isHighSurrogate() && index + 1 < text.length && text[index + 1].isLowSurrogate()) 2 else 1

private fun codePoint(text: String, index: Int): Int =
    if (codePointLength(text, index) == 1) text[index].code
    else 0x10000 + ((text[index].code - 0xD800) shl 10) + (text[index + 1].code - 0xDC00)

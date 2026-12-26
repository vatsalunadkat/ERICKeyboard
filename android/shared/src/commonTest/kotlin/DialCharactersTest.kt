package com.vatoo.erick.shared

import kotlin.test.Test
import kotlin.test.assertEquals

class DialCharactersTest {

    private val asciiSigns = ('!'..'~').map { it.toString() }

    private val specialLetters = mapOf(
        KeyboardLanguage.ENGLISH to "",
        KeyboardLanguage.SPANISH to "á é í ó ú ü ñ ¿ ¡",
        KeyboardLanguage.PORTUGUESE to "á à â ã ç é ê í ó ô õ ú",
        KeyboardLanguage.FRENCH to "à â é è ê ë î ï ô ù û ü ç œ",
        KeyboardLanguage.GERMAN to "ä ö ü ß",
        KeyboardLanguage.ITALIAN to "à è é ì ò ù",
        KeyboardLanguage.NORWEGIAN_BOKMAL to "æ ø å é",
        KeyboardLanguage.DANISH to "æ ø å é",
        KeyboardLanguage.SWEDISH to "å ä ö é",
        KeyboardLanguage.FINNISH to "ä ö å"
    ).mapValues { (_, letters) -> letters.split(' ').filter { it.isNotEmpty() } }

    private val firstSymbolsPageSigns = ". , ? ! ' \" - : ; ( ) / @ # * + = $ % &".split(' ')

    private val typographicSigns = "« » “ ” ‘ ’ … – — € £ °".split(' ')

    private fun capital(letter: String): String = if (letter == "ß") "ẞ" else letter.uppercase()

    private fun logic(language: KeyboardLanguage, dialMode: DialSectionMode) = KeyboardLogic().apply {
        activeLanguage = language
        dialSectionMode = dialMode
    }

    private fun pages(dialMode: DialSectionMode): List<KeyboardMode> =
        listOf(KeyboardMode.NORMAL, KeyboardMode.SHIFTED) +
            if (dialMode == DialSectionMode.SIX_SECTION) {
                listOf(KeyboardMode.SYMBOLS, KeyboardMode.SYMBOLS_SHIFTED)
            } else {
                emptyList()
            }

    private fun chords(logic: KeyboardLogic, page: KeyboardMode, layout: LayoutType): List<String> =
        logic.getDirections().flatMap { logic.getCharactersForDirection(it, page, layout) }.filter { it.isNotEmpty() }

    private fun singleSwipes(logic: KeyboardLogic, page: KeyboardMode): List<String> =
        logic.getDirections().mapNotNull { logic.getSingleSwipeResult(it, page) as? String }

    @Test
    fun theDialsTypeEveryAsciiSignAndSpecialLetterInEveryLanguage() {
        val missing = mutableListOf<String>()
        for (language in KeyboardLanguage.entries) {
            val letters = specialLetters.getValue(language)
            val wanted = asciiSigns + letters + letters.map(::capital)
            for (dialMode in DialSectionMode.entries) {
                for (layout in listOf(LayoutType.LOGICAL, LayoutType.EFFICIENCY)) {
                    val logic = logic(language, dialMode)
                    val typed = pages(dialMode)
                        .flatMap { chords(logic, it, layout) + singleSwipes(logic, it) }
                        .toSet()
                    val notTyped = wanted.filterNot { it in typed }
                    if (notTyped.isNotEmpty()) missing += "$language $dialMode $layout: ${notTyped.joinToString(" ")}"
                }
            }
        }
        assertEquals("", missing.joinToString("\n"))
    }

    @Test
    fun noCharacterStandsTwiceOnAPage() {
        for (language in KeyboardLanguage.entries) {
            for (dialMode in DialSectionMode.entries) {
                for (layout in listOf(LayoutType.LOGICAL, LayoutType.EFFICIENCY)) {
                    val logic = logic(language, dialMode)
                    for (page in pages(dialMode)) {
                        val repeated = chords(logic, page, layout).groupingBy { it }.eachCount().filterValues { it > 1 }.keys
                        assertEquals(emptySet(), repeated, "$language $dialMode $layout $page")
                    }
                }
            }
        }
    }

    @Test
    fun theCommonSignsStayOnTheFirstSymbolsPageAndTheTypographicSignsOnItsShiftPage() {
        for (language in KeyboardLanguage.entries) {
            val logic = logic(language, DialSectionMode.SIX_SECTION)
            val first = chords(logic, KeyboardMode.SYMBOLS, LayoutType.LOGICAL) + singleSwipes(logic, KeyboardMode.SYMBOLS)
            val shifted = chords(logic, KeyboardMode.SYMBOLS_SHIFTED, LayoutType.LOGICAL)
            assertEquals(emptyList(), firstSymbolsPageSigns.filterNot { it in first }, "$language")
            assertEquals(emptyList(), typographicSigns.filterNot { it in shifted }, "$language")
        }
    }

    @Test
    fun aCapitalSpecialLetterHasThePlaceOfTheSmallOneInSymbols() {
        for (language in KeyboardLanguage.entries) {
            val logic = logic(language, DialSectionMode.SIX_SECTION)
            for (letter in specialLetters.getValue(language).filter { capital(it) != it }) {
                for (direction in logic.getDirections()) {
                    val index = logic.getCharactersForDirection(direction, KeyboardMode.SYMBOLS).indexOf(letter)
                    if (index >= 0) {
                        val shifted = logic.getCharactersForDirection(direction, KeyboardMode.SYMBOLS_SHIFTED)
                        assertEquals(capital(letter), shifted[index], "$language $letter")
                    }
                }
            }
        }
    }
}

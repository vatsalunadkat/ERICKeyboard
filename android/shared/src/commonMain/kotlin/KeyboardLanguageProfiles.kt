package com.vatoo.erick.shared

data class KeyboardLanguageProfile(
    val displayName: String,
    val languageCode: String,
    val logical8Extras: List<String> = emptyList(),
    val symbols6Extras: List<String> = emptyList(),
    val defaultSuggestions: List<String> = emptyList()
)

object KeyboardLanguageProfiles {
    private val logical8ExtraSlots = listOf(
        Direction.N to 5,
        Direction.N to 6,
        Direction.NE to 5,
        Direction.NE to 6,
        Direction.E to 5,
        Direction.E to 6,
        Direction.SE to 5,
        Direction.SE to 6,
        Direction.S to 5,
        Direction.S to 6,
        Direction.SW to 5,
        Direction.SW to 6,
        Direction.SW to 7,
        Direction.W to 5,
        Direction.W to 6,
        Direction.W to 7,
        Direction.NW to 5,
        Direction.NW to 6,
        Direction.NW to 7
    )

    /** The places of Symbols for special letters: the four empty ones, then those of ^ ~ ` | \ { } < > _ [ ] */
    private val symbols6ExtraSlots = listOf(
        Direction.N to 3,
        Direction.NE to 4,
        Direction.SE to 5,
        Direction.SW to 1,
        Direction.SW to 0,
        Direction.NE to 5,
        Direction.NW to 2,
        Direction.SW to 3,
        Direction.SE to 2,
        Direction.S to 5,
        Direction.NE to 2,
        Direction.N to 2,
        Direction.N to 1,
        Direction.N to 4,
        Direction.NW to 4,
        Direction.S to 1
    )

    /** Signs of the Shift page of Symbols that stay in each language. */
    private val keptShiftedSigns = listOf("«", "»", "“", "”", "‘", "’", "…", "–", "—", "€", "£", "°")

    /** Signs of the Shift page of Symbols that a moved sign replaces, in this order. */
    private val replaceableShiftedSigns = listOf(
        "∑", "π", "‰", "∞", "µ", "√", "≠", "\u0394", "≤", "≥", "→", "←", "¥", "¢", "·", "×", "÷", "±", "¿", "¡"
    )

    private val profiles = mapOf(
        KeyboardLanguage.ENGLISH to KeyboardLanguageProfile(
            displayName = "English",
            languageCode = "en"
        ),
        KeyboardLanguage.SPANISH to KeyboardLanguageProfile(
            displayName = "Spanish",
            languageCode = "es",
            logical8Extras = listOf("á", "é", "í", "ó", "ú", "ü", "ñ", "¿", "¡"),
            symbols6Extras = listOf("á", "é", "í", "ó", "ú", "ü", "ñ", "¿", "¡"),
            defaultSuggestions = listOf("Hola", "Gracias", "Quiero")
        ),
        // The Brazilian variant: "você", "celular", "trem", "ônibus"
        KeyboardLanguage.PORTUGUESE to KeyboardLanguageProfile(
            displayName = "Portuguese",
            languageCode = "pt",
            logical8Extras = listOf("á", "à", "â", "ã", "ç", "é", "ê", "í", "ó", "ô", "õ", "ú"),
            symbols6Extras = listOf("á", "à", "â", "ã", "ç", "é", "ê", "í", "ó", "ô", "õ", "ú"),
            defaultSuggestions = listOf("Olá", "Obrigado", "Quero")
        ),
        KeyboardLanguage.FRENCH to KeyboardLanguageProfile(
            displayName = "French",
            languageCode = "fr",
            logical8Extras = listOf("à", "â", "é", "è", "ê", "ë", "î", "ï", "ô", "ù", "û", "ü", "ç", "œ"),
            symbols6Extras = listOf("à", "â", "é", "è", "ê", "ë", "î", "ï", "ô", "ù", "û", "ü", "ç", "œ"),
            defaultSuggestions = listOf("Bonjour", "Merci", "Je")
        ),
        KeyboardLanguage.GERMAN to KeyboardLanguageProfile(
            displayName = "German",
            languageCode = "de",
            logical8Extras = listOf("ä", "ö", "ü", "ß"),
            symbols6Extras = listOf("ä", "ö", "ü", "ß"),
            defaultSuggestions = listOf("Hallo", "Danke", "Ich")
        ),
        KeyboardLanguage.ITALIAN to KeyboardLanguageProfile(
            displayName = "Italian",
            languageCode = "it",
            logical8Extras = listOf("à", "è", "é", "ì", "ò", "ù"),
            symbols6Extras = listOf("à", "è", "é", "ì", "ò", "ù"),
            defaultSuggestions = listOf("Ciao", "Grazie", "Io")
        ),
        KeyboardLanguage.NORWEGIAN_BOKMAL to KeyboardLanguageProfile(
            displayName = "Norwegian Bokmal",
            languageCode = "nb",
            logical8Extras = listOf("æ", "ø", "å", "é"),
            symbols6Extras = listOf("æ", "ø", "å", "é"),
            defaultSuggestions = listOf("Hei", "Takk", "Jeg")
        ),
        KeyboardLanguage.DANISH to KeyboardLanguageProfile(
            displayName = "Danish",
            languageCode = "da",
            logical8Extras = listOf("æ", "ø", "å", "é"),
            symbols6Extras = listOf("æ", "ø", "å", "é"),
            defaultSuggestions = listOf("Hej", "Tak", "Jeg")
        ),
        KeyboardLanguage.SWEDISH to KeyboardLanguageProfile(
            displayName = "Swedish",
            languageCode = "sv",
            logical8Extras = listOf("å", "ä", "ö", "é"),
            symbols6Extras = listOf("å", "ä", "ö", "é"),
            defaultSuggestions = listOf("Hej", "Tack", "Jag")
        ),
        KeyboardLanguage.FINNISH to KeyboardLanguageProfile(
            displayName = "Finnish",
            languageCode = "fi",
            logical8Extras = listOf("ä", "ö", "å"),
            symbols6Extras = listOf("ä", "ö", "å"),
            defaultSuggestions = listOf("Hei", "Kiitos", "Minä")
        )
    )

    fun profile(language: KeyboardLanguage): KeyboardLanguageProfile = profiles.getValue(language)

    fun localeTag(language: KeyboardLanguage): String = profile(language).languageCode

    fun supportsEfficiencyLayout(language: KeyboardLanguage): Boolean {
        return language == KeyboardLanguage.ENGLISH
    }

    fun logical8NormalOverlay(language: KeyboardLanguage): Map<Direction, Map<Int, String>> {
        return buildOverlay(profile(language).logical8Extras, logical8ExtraSlots)
    }

    fun logical8ShiftedOverlay(language: KeyboardLanguage): Map<Direction, Map<Int, String>> {
        return buildOverlay(profile(language).logical8Extras.map(::uppercaseVariant), logical8ExtraSlots)
    }

    fun symbols6NormalOverlay(language: KeyboardLanguage): Map<Direction, Map<Int, String>> {
        return buildOverlay(profile(language).symbols6Extras, symbols6ExtraSlots)
    }

    /**
     * Capital letters have the places of their small letters. A sign that loses its place, on this page
     * or on the first one, moves to the place of a rarer sign.
     */
    fun symbols6ShiftedOverlay(
        language: KeyboardLanguage,
        normalMap: Map<Direction, List<String>>,
        shiftedMap: Map<Direction, List<String>>
    ): Map<Direction, Map<Int, String>> {
        val letters = profile(language).symbols6Extras
        val capitals = letters.zip(symbols6ExtraSlots)
            .filter { (letter, _) -> uppercaseVariant(letter) != letter }
            .associate { (letter, place) -> place to uppercaseVariant(letter) }

        fun Map<Direction, List<String>>.sign(place: Pair<Direction, Int>) = getValue(place.first)[place.second]
        fun placeOf(sign: String) = shiftedMap.firstNotNullOf { (direction, signs) ->
            signs.indexOf(sign).takeIf { it >= 0 }?.let { direction to it }
        }

        val movedSigns = symbols6ExtraSlots.take(letters.size).map { normalMap.sign(it) }.filter { it.isNotEmpty() } +
            keptShiftedSigns.filter { placeOf(it) in capitals }
        val freePlaces = replaceableShiftedSigns.map(::placeOf).filterNot { it in capitals }
        check(movedSigns.size <= freePlaces.size) { "$language: no place for ${movedSigns.drop(freePlaces.size)}" }

        return (capitals + freePlaces.zip(movedSigns)).entries
            .groupBy { it.key.first }
            .mapValues { (_, entries) -> entries.associate { it.key.second to it.value } }
    }

    private fun buildOverlay(
        values: List<String>,
        slots: List<Pair<Direction, Int>>
    ): Map<Direction, Map<Int, String>> {
        if (values.isEmpty()) return emptyMap()

        val overlay = mutableMapOf<Direction, MutableMap<Int, String>>()
        values.forEachIndexed { index, value ->
            val (direction, slot) = slots[index]
            overlay.getOrPut(direction) { mutableMapOf() }[slot] = value
        }
        return overlay
    }

    private fun uppercaseVariant(value: String): String {
        return when (value) {
            "ß" -> "ẞ"
            else -> if (value.any { it.isLetter() }) value.uppercase() else value
        }
    }
}
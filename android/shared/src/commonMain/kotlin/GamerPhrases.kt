package com.vatoo.erick.shared

/** A group of phrases on the wheel of gamer mode. Pass [title] through [ErickAppTranslations]. */
enum class GamerPhraseGroup(val title: String) {
    CALLOUTS("Callouts"),
    COUNTS("Counts"),
    REQUESTS("Requests"),
    REACTIONS("Reactions"),
    SOCIAL("Social")
}

/**
 * The phrases of gamer mode. The platform stores one text with the changes of the user: it passes the text to
 * these functions and stores what [change] returns. An empty or damaged text means the default phrases.
 */
object GamerPhrases {
    const val PHRASES_PER_GROUP = 5
    const val MAX_LENGTH = 24

    private const val LAUGH = "\uD83D\uDE02"
    private const val THUMBS_UP = "\uD83D\uDC4D"

    // One list for each group, in the order of GamerPhraseGroup. ERICK types them, so they keep their accents.
    private val defaultPhrases: Map<KeyboardLanguage, List<List<String>>> = mapOf(
        KeyboardLanguage.ENGLISH to listOf(
            listOf("Enemy here", "Behind you", "Watch out", "Incoming", "All clear"),
            listOf("1 left", "2 left", "3 left", "4 left", "All down"),
            listOf("Need help", "Need healing", "Cover me", "Wait for me", "Follow me"),
            listOf("Nice!", "Thanks!", "Sorry!", "Yes", "No"),
            listOf("Good game", "Good luck", "One more?", LAUGH, THUMBS_UP)
        ),
        KeyboardLanguage.SPANISH to listOf(
            listOf("Enemigo aquí", "Detrás de ti", "Cuidado", "Ya vienen", "Todo despejado"),
            listOf("Queda 1", "Quedan 2", "Quedan 3", "Quedan 4", "Todos eliminados"),
            listOf("Necesito ayuda", "Necesito curación", "Cúbreme", "Espérame", "Sígueme"),
            listOf("¡Genial!", "¡Gracias!", "¡Perdón!", "Sí", "No"),
            listOf("Buena partida", "Buena suerte", "¿Otra?", LAUGH, THUMBS_UP)
        ),
        KeyboardLanguage.PORTUGUESE to listOf(
            listOf("Inimigo aqui", "Atrás de você", "Cuidado", "Estão vindo", "Tudo limpo"),
            listOf("Resta 1", "Restam 2", "Restam 3", "Restam 4", "Todos eliminados"),
            listOf("Preciso de ajuda", "Preciso de cura", "Me dá cobertura", "Espera por mim", "Me segue"),
            listOf("Boa!", "Valeu!", "Desculpa!", "Sim", "Não"),
            listOf("Bom jogo", "Boa sorte", "Mais uma?", LAUGH, THUMBS_UP)
        ),
        KeyboardLanguage.FRENCH to listOf(
            listOf("Ennemi ici", "Derrière toi", "Attention", "Ils arrivent", "Zone dégagée"),
            listOf("Plus que 1", "Plus que 2", "Plus que 3", "Plus que 4", "Tous éliminés"),
            listOf("Besoin d'aide", "Besoin de soins", "Couvrez-moi", "Attendez-moi", "Suivez-moi"),
            listOf("Super !", "Merci !", "Désolé !", "Oui", "Non"),
            listOf("Bien joué", "Bonne chance", "Encore une ?", LAUGH, THUMBS_UP)
        ),
        KeyboardLanguage.GERMAN to listOf(
            listOf("Gegner hier", "Hinter dir", "Pass auf", "Sie kommen", "Alles frei"),
            listOf("Noch 1", "Noch 2", "Noch 3", "Noch 4", "Alle erledigt"),
            listOf("Brauche Hilfe", "Brauche Heilung", "Gebt mir Deckung", "Wartet auf mich", "Folgt mir"),
            listOf("Stark!", "Danke!", "Sorry!", "Ja", "Nein"),
            listOf("Gutes Spiel", "Viel Glück", "Noch eine Runde?", LAUGH, THUMBS_UP)
        ),
        KeyboardLanguage.ITALIAN to listOf(
            listOf("Nemico qui", "Dietro di te", "Attento", "Arrivano", "Tutto libero"),
            listOf("Ne resta 1", "Ne restano 2", "Ne restano 3", "Ne restano 4", "Tutti eliminati"),
            listOf("Mi serve aiuto", "Mi servono cure", "Coprimi", "Aspettami", "Seguimi"),
            listOf("Grande!", "Grazie!", "Scusa!", "Sì", "No"),
            listOf("Bella partita", "Buona fortuna", "Un'altra?", LAUGH, THUMBS_UP)
        ),
        KeyboardLanguage.NORWEGIAN_BOKMAL to listOf(
            listOf("Fiende her", "Bak deg", "Pass på", "De kommer", "Alt klart"),
            listOf("1 igjen", "2 igjen", "3 igjen", "4 igjen", "Alle er nede"),
            listOf("Trenger hjelp", "Trenger healing", "Dekk meg", "Vent på meg", "Følg meg"),
            listOf("Bra!", "Takk!", "Beklager!", "Ja", "Nei"),
            listOf("Bra spilt", "Lykke til", "En til?", LAUGH, THUMBS_UP)
        ),
        KeyboardLanguage.DANISH to listOf(
            listOf("Fjende her", "Bag dig", "Pas på", "De kommer", "Alt klart"),
            listOf("1 tilbage", "2 tilbage", "3 tilbage", "4 tilbage", "Alle er nede"),
            listOf("Har brug for hjælp", "Har brug for healing", "Dæk mig", "Vent på mig", "Følg mig"),
            listOf("Flot!", "Tak!", "Undskyld!", "Ja", "Nej"),
            listOf("Godt spillet", "Held og lykke", "En til?", LAUGH, THUMBS_UP)
        ),
        KeyboardLanguage.SWEDISH to listOf(
            listOf("Fiende här", "Bakom dig", "Se upp", "De kommer", "Allt klart"),
            listOf("1 kvar", "2 kvar", "3 kvar", "4 kvar", "Alla är nere"),
            listOf("Behöver hjälp", "Behöver healing", "Täck mig", "Vänta på mig", "Följ mig"),
            listOf("Snyggt!", "Tack!", "Förlåt!", "Ja", "Nej"),
            listOf("Bra spelat", "Lycka till", "En till?", LAUGH, THUMBS_UP)
        ),
        KeyboardLanguage.FINNISH to listOf(
            listOf("Vihollinen täällä", "Takanasi", "Varo", "Ne tulevat", "Alue selvä"),
            listOf("1 jäljellä", "2 jäljellä", "3 jäljellä", "4 jäljellä", "Kaikki kaatuneet"),
            listOf("Tarvitsen apua", "Tarvitsen parannusta", "Suojaa minua", "Odota minua", "Seuraa minua"),
            listOf("Hienoa!", "Kiitos!", "Anteeksi!", "Kyllä", "Ei"),
            listOf("Hyvä peli", "Onnea peliin", "Vielä yksi?", LAUGH, THUMBS_UP)
        )
    )

    fun defaults(language: KeyboardLanguage, group: GamerPhraseGroup): List<String> =
        defaultPhrases.getValue(language)[group.ordinal]

    /** The five phrases that the wheel shows. A phrase of the user is the same in every language. */
    fun phrases(stored: String, language: KeyboardLanguage, group: GamerPhraseGroup): List<String> =
        phrases(readChanges(stored), language, group)

    internal fun phrases(
        changes: Map<String, String>,
        language: KeyboardLanguage,
        group: GamerPhraseGroup
    ): List<String> = defaults(language, group).mapIndexed { index, phrase -> changes[key(group, index)] ?: phrase }

    /**
     * Changes one phrase and returns the new text to store. An empty phrase, or the default one of [language],
     * removes the change, so that the phrase follows the keyboard language again.
     */
    fun change(stored: String, language: KeyboardLanguage, group: GamerPhraseGroup, index: Int, text: String): String {
        val phrase = clean(text)
        val changes = if (phrase.isEmpty() || phrase == defaults(language, group).getOrNull(index)) {
            readChanges(stored) - key(group, index)
        } else {
            readChanges(stored) + (key(group, index) to phrase)
        }
        return changes.entries.joinToString(",", "{", "}") { "${JsonText.escape(it.key)}:${JsonText.escape(it.value)}" }
    }

    /** For the text field of the editor, while the user types. */
    fun limitLength(text: String): String = limitedToWholeCharacters(text, MAX_LENGTH)

    /** The changed phrases by their [key]. An entry that is not a phrase is left out. */
    internal fun readChanges(stored: String): Map<String, String> {
        if (!JsonText.isValid(stored)) return emptyMap()
        val fields = JsonText.parseObject(stored)
        return buildMap {
            for (group in GamerPhraseGroup.entries) for (index in 0 until PHRASES_PER_GROUP) {
                val value = fields[key(group, index)]?.takeIf { it.startsWith("\"") } ?: continue
                val phrase = clean(JsonText.unescape(value))
                if (phrase.isNotEmpty()) put(key(group, index), phrase)
            }
        }
    }

    /** A phrase is one line. */
    private fun clean(text: String): String {
        val line = text.map { if (it.isWhitespace() || it.isISOControl()) ' ' else it }.joinToString("").trim()
        return limitLength(line).trimEnd()
    }

    private fun key(group: GamerPhraseGroup, index: Int): String = "${group.name}_$index"
}

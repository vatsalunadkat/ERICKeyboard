package com.vatoo.erick.shared

/** A word that ERICK learned: how often the user typed it, and whether it counts as added by the user. */
data class LearnedWord(val word: String, val count: Int, val added: Boolean)

/**
 * What the Learned Words screen does. The functions work on the stored text with the profiles of all languages
 * ([PredictionProfileBundle]). A platform reads the text, calls a function and stores the result.
 */
object LearnedWords {
    /** A platform refuses a larger file before it reads it. */
    const val MAX_FILE_BYTES = 5 * 1024 * 1024

    /** Returns the learned words of [language] in the order of the file. A platform sorts them for the language. */
    fun words(bundle: String, language: KeyboardLanguage): List<LearnedWord> = profile(bundle, language).sortedWords()

    /** Returns the [words] that contain [query], in upper or lower case. An empty query returns all words. */
    fun search(words: List<LearnedWord>, query: String): List<LearnedWord> {
        val text = query.trim().replace('\u2019', '\'')
        return words.filter { it.word.contains(text, ignoreCase = true) }
    }

    fun canAdd(word: String): Boolean = normalizeEnteredWord(word) != null

    /** Adds [word] with a count of 1. A word that is there already keeps its count and is marked as added. */
    fun addWord(bundle: String, language: KeyboardLanguage, word: String): String {
        val normalized = normalizeEnteredWord(word) ?: return bundle
        return change(bundle, language) { it.mergeWord(normalized, count = 1, added = true) }
    }

    /** Deletes [word] and every word pair with it. The dictionary of ERICK can still suggest the word. */
    fun deleteWord(bundle: String, language: KeyboardLanguage, word: String): String =
        change(bundle, language) { it.removeWord(word) }

    fun clearWords(bundle: String, language: KeyboardLanguage): String =
        PredictionProfileBundle.serialize(PredictionProfileBundle.deserialize(bundle) - language, stored = bundle)

    fun fileName(language: KeyboardLanguage): String =
        "erick-learned-words-${language.name.lowercase().replace('_', '-')}.json"

    fun exportFile(bundle: String, language: KeyboardLanguage): String =
        LearnedWordsFile.write(language, profile(bundle, language))

    fun readFile(text: String): LearnedWordsFile = LearnedWordsFile.read(text)

    /** Merges [file] into the profile of the language that it names. */
    fun merge(bundle: String, file: LearnedWordsFile.Read): String =
        change(bundle, file.language) { it.merge(file.profile) }

    private fun profile(bundle: String, language: KeyboardLanguage): LearnedProfile =
        LearnedProfile.parse(PredictionProfileBundle.deserialize(bundle)[language].orEmpty())

    private fun change(bundle: String, language: KeyboardLanguage, action: (LearnedProfile) -> Unit): String {
        val profiles = PredictionProfileBundle.deserialize(bundle)
        val profile = LearnedProfile.parse(profiles[language].orEmpty()).also(action)
        return PredictionProfileBundle.serialize(profiles + (language to profile.serialize()), stored = bundle)
    }
}

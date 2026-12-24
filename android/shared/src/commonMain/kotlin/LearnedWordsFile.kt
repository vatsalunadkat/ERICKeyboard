package com.vatoo.erick.shared

/** Why ERICK refuses a file. [message] is the English text for the user, with a translation in [ErickAppTranslations]. */
enum class LearnedWordsFileProblem(val message: String) {
    TOO_LARGE("The file is larger than 5 MB."),
    BROKEN("ERICK cannot read this file. It may be damaged."),
    WRONG_FORMAT("This is not a file with learned words from ERICK."),
    NEWER_VERSION("This file is from a newer version of ERICK. Update ERICK, then import it again."),
    UNKNOWN_LANGUAGE("ERICK does not know the language of this file.")
}

/** An exported file with the learned words of one language. The User Guide describes the format. */
sealed class LearnedWordsFile {
    /** The counts are numbers of entries: words and word pairs together. */
    class Read internal constructor(
        val language: KeyboardLanguage,
        internal val profile: LearnedProfile,
        val mergedCount: Int,
        val skippedCount: Int
    ) : LearnedWordsFile()

    class Refused(val problem: LearnedWordsFileProblem) : LearnedWordsFile()

    internal companion object {
        private const val FORMAT = "erick-learned-words"
        private const val VERSION = 1
        private const val MAX_COUNT = 1_000_000

        fun write(language: KeyboardLanguage, profile: LearnedProfile): String {
            val words = profile.sortedWords()
                .map { """{"word": ${JsonText.escape(it.word)}, "count": ${it.count}, "added": ${it.added}}""" }
            val pairs = buildList {
                profile.forEachSortedPair { first, second, count ->
                    add("""{"first": ${JsonText.escape(first)}, "second": ${JsonText.escape(second)}, "count": $count}""")
                }
            }
            return buildString {
                appendLine("{")
                appendLine("  \"format\": \"$FORMAT\",")
                appendLine("  \"version\": $VERSION,")
                appendLine("  \"language\": \"${language.name}\",")
                appendLine("  \"words\": ${lines(words)},")
                appendLine("  \"pairs\": ${lines(pairs)}")
                appendLine("}")
            }
        }

        private fun lines(entries: List<String>): String =
            if (entries.isEmpty()) "[]" else entries.joinToString(",\n", "[\n", "\n  ]") { "    $it" }

        fun read(text: String): LearnedWordsFile {
            // Some editors on Windows put this mark at the start of a file
            val json = text.removePrefix("\uFEFF")
            if (!JsonText.isValid(json)) return Refused(LearnedWordsFileProblem.BROKEN)

            val fields = JsonText.parseObject(json)
            val version = wholeNumber(fields["version"])
            if (string(fields["format"]) != FORMAT || version == null) return Refused(LearnedWordsFileProblem.WRONG_FORMAT)
            // Before the rest, because a newer version may have another shape
            if (version > VERSION) return Refused(LearnedWordsFileProblem.NEWER_VERSION)
            val words = fields["words"] ?: "[]"
            val pairs = fields["pairs"] ?: "[]"
            if (!words.startsWith("[") || !pairs.startsWith("[")) return Refused(LearnedWordsFileProblem.WRONG_FORMAT)
            val language = KeyboardLanguage.entries.firstOrNull { it.name == string(fields["language"]) }
                ?: return Refused(LearnedWordsFileProblem.UNKNOWN_LANGUAGE)

            val profile = LearnedProfile()
            val results = JsonText.splitArray(words).map { mergeWord(profile, JsonText.parseObject(it)) } +
                JsonText.splitArray(pairs).map { mergePair(profile, JsonText.parseObject(it)) }
            return Read(language, profile, mergedCount = results.count { it }, skippedCount = results.count { !it })
        }

        /** Returns false when the entry is not valid. */
        private fun mergeWord(profile: LearnedProfile, entry: Map<String, String>): Boolean {
            val word = word(entry["word"]) ?: return false
            val count = wholeNumber(entry["count"]) ?: return false
            val added = (entry["added"] ?: "false").toBooleanStrictOrNull() ?: return false
            profile.mergeWord(word, count, added)
            return true
        }

        /** Call this after the words: a pair with a word that the file does not list is not valid. */
        private fun mergePair(profile: LearnedProfile, entry: Map<String, String>): Boolean {
            val first = word(entry["first"]) ?: return false
            val second = word(entry["second"]) ?: return false
            if (first !in profile.wordCounts || second !in profile.wordCounts) return false
            val count = wholeNumber(entry["count"]) ?: return false
            profile.mergePair(first, second, count)
            return true
        }

        private fun string(value: String?): String? = value?.takeIf { it.startsWith("\"") }?.let(JsonText::unescape)

        private fun word(value: String?): String? = string(value)?.let(::normalizeEnteredWord)

        /** Returns a whole number of 1 or more, limited to [MAX_COUNT], or null for any other value. */
        private fun wholeNumber(value: String?): Int? {
            val number = value?.toDoubleOrNull() ?: return null
            return if (number >= 1 && number % 1 == 0.0) number.coerceAtMost(MAX_COUNT.toDouble()).toInt() else null
        }
    }
}

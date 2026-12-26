package com.vatoo.erick.shared

/** The learned words and word pairs of one language, and the only code that knows the form of their stored text. */
internal class LearnedProfile {
    /** Word -> how often the user typed it. */
    val wordCounts = mutableMapOf<String, Int>()
    val addedWords = mutableSetOf<String>()
    /** First word -> second word -> how often the user typed the two in this order. */
    val pairCounts = mutableMapOf<String, MutableMap<String, Int>>()

    // What a newer version of ERICK stored and this one does not know. It goes back into the stored text.
    private var version = "$VERSION"
    /** Section -> the lines in it that this version cannot read. The lines before the first section have "". */
    private val unknownLines = mutableMapOf<String, MutableList<String>>()
    /** Word, or both words of a pair with a tab between -> what follows the known columns of its line. */
    private val unknownColumns = mutableMapOf<String, String>()
    /** Word -> the third column of its line, when it is not "0" or "1". */
    private val unknownFlags = mutableMapOf<String, String>()

    /** The higher count wins, and a word that is already marked as added stays so. */
    fun mergeWord(word: String, count: Int, added: Boolean) {
        wordCounts[word] = maxOf(wordCounts[word] ?: 0, count)
        if (added) addedWords += word
    }

    fun mergePair(first: String, second: String, count: Int) {
        val counts = pairCounts.getOrPut(first) { mutableMapOf() }
        counts[second] = maxOf(counts[second] ?: 0, count)
    }

    fun merge(other: LearnedProfile) {
        other.wordCounts.forEach { (word, count) -> mergeWord(word, count, added = word in other.addedWords) }
        other.pairCounts.forEach { (first, counts) ->
            counts.forEach { (second, count) -> mergePair(first, second, count) }
        }
    }

    fun removeWord(word: String) {
        wordCounts -= word
        addedWords -= word
        pairCounts -= word
        pairCounts.values.forEach { it -= word }
        unknownColumns.keys.removeAll { word in it.split('\t') }
        unknownFlags -= word
        // The user wants the word gone, so its lines in a section that this version does not know go too
        (unknownLines - META).values.forEach { lines ->
            lines.removeAll { line ->
                line.trim().substringBefore('\t').split(' ').any { it.equals(word, ignoreCase = true) }
            }
        }
    }

    fun sortedWords(): List<LearnedWord> = wordCounts.keys.sorted()
        .map { LearnedWord(it, wordCounts.getValue(it), added = it in addedWords) }

    /** Calls [action] with the first word, the second word and the count of each pair, in alphabetical order. */
    fun forEachSortedPair(action: (String, String, Int) -> Unit) {
        pairCounts.keys.sorted().forEach { first ->
            pairCounts.getValue(first).entries.sortedBy { it.key }.forEach { action(first, it.key, it.value) }
        }
    }

    fun serialize(): String = buildString {
        appendUnknownLines("")
        appendLine(META)
        appendLine("version\t$version")
        appendUnknownLines(META)
        appendLine(WORDS)
        sortedWords().forEach {
            val flag = if (it.added) "1" else unknownFlags[it.word] ?: "0"
            appendLine("${it.word}\t${it.count}\t$flag${unknownColumns[it.word].orEmpty()}")
        }
        appendUnknownLines(WORDS)
        appendLine(PAIRS)
        forEachSortedPair { first, second, count ->
            appendLine("$first\t$second\t$count${unknownColumns["$first\t$second"].orEmpty()}")
        }
        appendUnknownLines(PAIRS)
        (unknownLines.keys - setOf("", META, WORDS, PAIRS)).forEach {
            appendLine(it)
            appendUnknownLines(it)
        }
    }

    private fun StringBuilder.appendUnknownLines(section: String) {
        unknownLines[section]?.forEach { appendLine(it) }
    }

    /** Returns whether this version knows the line. */
    private fun read(line: String, section: String): Boolean {
        val parts = line.split('\t', limit = 4)
        if (section == META && parts[0] == "version") {
            version = versionToStore(line.substringAfter('\t', missingDelimiterValue = ""), VERSION)
            return true
        }
        if (parts.size < 3 || parts[0].isBlank()) return false
        val key = when (section) {
            WORDS -> {
                val count = parts[1].toIntOrNull() ?: 0
                if (count <= 0) return false
                mergeWord(parts[0], count, added = parts[2] == "1")
                if (parts[2] != "0" && parts[2] != "1") unknownFlags[parts[0]] = parts[2]
                parts[0]
            }
            PAIRS -> {
                val count = parts[2].toIntOrNull() ?: 0
                if (count <= 0 || parts[1].isBlank()) return false
                mergePair(parts[0], parts[1], count)
                "${parts[0]}\t${parts[1]}"
            }
            else -> return false
        }
        if (parts.size > 3) unknownColumns[key] = "\t${parts[3]}"
        return true
    }

    companion object {
        private const val VERSION = 2
        private const val META = "[meta]"
        private const val WORDS = "[words]"
        private const val PAIRS = "[bigrams]"

        /** Keeps a line that it cannot read, so that [serialize] writes it back. */
        fun parse(serialized: String): LearnedProfile {
            val profile = LearnedProfile()
            var section = ""
            serialized.lineSequence().filter { it.isNotBlank() }.forEach { line ->
                val text = line.trim()
                if (text.startsWith('[') && text.endsWith(']')) {
                    section = text
                    profile.unknownLines.getOrPut(section) { mutableListOf() }
                } else if (!profile.read(text, section)) {
                    profile.unknownLines.getOrPut(section) { mutableListOf() } += line
                }
            }
            return profile
        }
    }
}

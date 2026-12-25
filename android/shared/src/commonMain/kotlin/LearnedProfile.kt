package com.vatoo.erick.shared

/** The learned words and word pairs of one language, and the only code that knows the form of their stored text. */
internal class LearnedProfile {
    /** Word -> how often the user typed it. */
    val wordCounts = mutableMapOf<String, Int>()
    val addedWords = mutableSetOf<String>()
    /** First word -> second word -> how often the user typed the two in this order. */
    val pairCounts = mutableMapOf<String, MutableMap<String, Int>>()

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
        appendLine("[meta]")
        appendLine("version\t2")
        appendLine("[words]")
        sortedWords().forEach { appendLine("${it.word}\t${it.count}\t${if (it.added) 1 else 0}") }
        appendLine("[bigrams]")
        forEachSortedPair { first, second, count -> appendLine("$first\t$second\t$count") }
    }

    companion object {
        /** Leaves out a line that it cannot read. */
        fun parse(serialized: String): LearnedProfile {
            val profile = LearnedProfile()
            var section = ""
            serialized.lineSequence().map { it.trim() }.filter { it.isNotEmpty() }.forEach { line ->
                if (line in SECTIONS) {
                    section = line
                    return@forEach
                }
                val parts = line.split('\t')
                if (parts.size < 3 || parts[0].isBlank()) return@forEach
                when (section) {
                    "[words]" -> {
                        val count = parts[1].toIntOrNull() ?: 0
                        if (count > 0) profile.mergeWord(parts[0], count, added = parts[2] == "1")
                    }
                    "[bigrams]" -> {
                        val count = parts[2].toIntOrNull() ?: 0
                        if (count > 0 && parts[1].isNotBlank()) profile.mergePair(parts[0], parts[1], count)
                    }
                }
            }
            return profile
        }

        private val SECTIONS = setOf("[meta]", "[words]", "[bigrams]")
    }
}

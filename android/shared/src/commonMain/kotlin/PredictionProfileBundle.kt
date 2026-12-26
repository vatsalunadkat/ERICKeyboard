package com.vatoo.erick.shared

/** Returns [stored], the version of a newer ERICK, or [own] when it is lower or missing. It can be no whole number. */
internal fun versionToStore(stored: String, own: Int): String {
    val isOlder = stored.isEmpty() || stored.toIntOrNull()?.let { it < own } == true
    return if (isOlder) "$own" else stored
}

object PredictionProfileBundle {
    private const val HEADER = "[prediction-profiles]"
    private const val VERSION = 1

    /** [stored] is the text that the result replaces. What this version does not know in it stays as it is. */
    fun serialize(profiles: Map<KeyboardLanguage, String>, stored: String = ""): String {
        val storedLines = linesOf(stored).orEmpty()
        val unknownLines = storedLines.filter { versionIn(it) == null && profileIn(it) == null }
        if (profiles.isEmpty() && unknownLines.isEmpty()) return ""
        val unknownColumns = storedLines.mapNotNull { line -> profileIn(line)?.let { it.first to columnsAfterProfile(line) } }
            .toMap().filterValues { it.isNotEmpty() }

        return buildString {
            appendLine(HEADER)
            appendLine("version\t${versionToStore(storedLines.firstNotNullOfOrNull(::versionIn).orEmpty(), VERSION)}")
            profiles.entries
                .filter { it.value.isNotBlank() || it.key in unknownColumns }
                .sortedBy { it.key.name }
                .forEach { (language, serializedProfile) ->
                    append("profile\t")
                    append(language.name)
                    append('\t')
                    append(escape(serializedProfile))
                    appendLine(unknownColumns[language].orEmpty())
                }
            unknownLines.forEach { appendLine(it) }
        }
    }

    fun deserialize(serialized: String): Map<KeyboardLanguage, String> {
        if (serialized.isBlank()) return emptyMap()

        val lines = linesOf(serialized) ?: return mapOf(KeyboardLanguage.ENGLISH to serialized)
        return lines.mapNotNull(::profileIn).toMap()
    }

    /** The lines below the header, or null for a text without one: a profile from before the bundle. */
    private fun linesOf(serialized: String): List<String>? {
        val lines = serialized.lines()
        return if (lines.first() == HEADER) lines.drop(1).filter { it.isNotBlank() } else null
    }

    private fun versionIn(line: String): String? =
        line.trim().takeIf { it.substringBefore('\t') == "version" }?.substringAfter('\t', missingDelimiterValue = "")

    private fun profileIn(line: String): Pair<KeyboardLanguage, String>? {
        val parts = line.trim().split('\t', limit = 4)
        if (parts.size < 3 || parts[0] != "profile") return null
        val language = KeyboardLanguage.entries.find { it.name == parts[1] } ?: return null
        return language to unescape(parts[2])
    }

    /** What a newer version stored behind the profile, with the tab before it. */
    private fun columnsAfterProfile(line: String): String =
        line.trim().split('\t', limit = 4).getOrNull(3)?.let { "\t$it" }.orEmpty()

    private fun escape(value: String): String {
        return value
            .replace("\\", "\\\\")
            .replace("\t", "\\t")
            .replace("\n", "\\n")
    }

    private fun unescape(value: String): String {
        val result = StringBuilder()
        var index = 0
        while (index < value.length) {
            val current = value[index]
            if (current == '\\' && index + 1 < value.length) {
                when (value[index + 1]) {
                    'n' -> {
                        result.append('\n')
                        index += 2
                        continue
                    }
                    't' -> {
                        result.append('\t')
                        index += 2
                        continue
                    }
                    '\\' -> {
                        result.append('\\')
                        index += 2
                        continue
                    }
                }
            }
            result.append(current)
            index += 1
        }
        return result.toString()
    }
}
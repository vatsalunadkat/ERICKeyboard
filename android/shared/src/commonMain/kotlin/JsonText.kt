package com.vatoo.erick.shared

/**
 * JSON helpers in plain Kotlin, without a dependency. Apart from [isValid], they accept broken text and leave out
 * what they cannot read.
 */
internal object JsonText {
    private const val MAX_DEPTH = 64
    private val scalar = Regex("""true|false|null|-?(0|[1-9][0-9]*)(\.[0-9]+)?([eE][+-]?[0-9]+)?""")

    fun escape(s: String): String {
        val sb = StringBuilder("\"")
        for (c in s) {
            when (c) {
                '"' -> sb.append("\\\"")
                '\\' -> sb.append("\\\\")
                '\n' -> sb.append("\\n")
                '\r' -> sb.append("\\r")
                '\t' -> sb.append("\\t")
                else -> sb.append(c)
            }
        }
        sb.append("\"")
        return sb.toString()
    }

    fun unescape(s: String): String {
        var v = s.trim()
        if (v.length >= 2 && v.startsWith("\"") && v.endsWith("\"")) {
            v = v.substring(1, v.length - 1)
        }
        if ('\\' !in v) return v

        val sb = StringBuilder()
        var i = 0
        while (i < v.length) {
            if (v[i] != '\\' || i + 1 == v.length) {
                sb.append(v[i])
                i++
                continue
            }
            val code = if (v[i + 1] == 'u' && i + 6 <= v.length) v.substring(i + 2, i + 6).toIntOrNull(16) else null
            if (code != null) {
                sb.append(code.toChar())
                i += 6
                continue
            }
            when (val c = v[i + 1]) {
                'n' -> sb.append('\n')
                'r' -> sb.append('\r')
                't' -> sb.append('\t')
                'b' -> sb.append('\b')
                'f' -> sb.append('\u000C')
                else -> sb.append(c)
            }
            i += 2
        }
        return sb.toString()
    }

    /**
     * Parse a JSON object string into a map of key -> raw value strings.
     * Handles nested objects/arrays by tracking brace/bracket depth.
     */
    fun parseObject(json: String): Map<String, String> {
        val trimmed = json.trim()
        if (!trimmed.startsWith("{") || !trimmed.endsWith("}")) return emptyMap()
        val inner = trimmed.substring(1, trimmed.length - 1)

        val result = mutableMapOf<String, String>()
        var i = 0
        while (i < inner.length) {
            // Skip whitespace
            while (i < inner.length && inner[i].isWhitespace()) i++
            if (i >= inner.length) break

            // Parse key
            if (inner[i] != '"') { i++; continue }
            val keyEnd = findClosingQuote(inner, i)
            if (keyEnd == -1) break
            val key = unescape(inner.substring(i, keyEnd + 1))
            i = keyEnd + 1

            // Skip colon
            while (i < inner.length && (inner[i] == ':' || inner[i].isWhitespace())) i++

            // Parse value
            val valueStart = i
            i = skipValue(inner, i)
            val value = inner.substring(valueStart, i).trim()
            result[key] = value

            // Skip comma
            while (i < inner.length && (inner[i] == ',' || inner[i].isWhitespace())) i++
        }
        return result
    }

    fun parseStringArray(json: String): List<String> {
        val trimmed = json.trim()
        if (!trimmed.startsWith("[") || !trimmed.endsWith("]")) return emptyList()
        val inner = trimmed.substring(1, trimmed.length - 1).trim()
        if (inner.isEmpty()) return emptyList()

        val result = mutableListOf<String>()
        var i = 0
        while (i < inner.length) {
            while (i < inner.length && inner[i].isWhitespace()) i++
            if (i >= inner.length) break
            if (inner[i] == '"') {
                val end = findClosingQuote(inner, i)
                if (end == -1) break
                result.add(unescape(inner.substring(i, end + 1)))
                i = end + 1
            } else {
                i++
            }
            while (i < inner.length && (inner[i] == ',' || inner[i].isWhitespace())) i++
        }
        return result
    }

    /** Splits a JSON array into the raw text of its values. */
    fun splitArray(json: String): List<String> {
        val trimmed = json.trim()
        if (!trimmed.startsWith("[") || !trimmed.endsWith("]")) return emptyList()
        val inner = trimmed.substring(1, trimmed.length - 1)

        val results = mutableListOf<String>()
        var i = 0
        while (i < inner.length) {
            val end = if (inner[i] == ',' || inner[i].isWhitespace()) i else skipValue(inner, i)
            if (end <= i) { i++; continue }
            results.add(inner.substring(i, end).trim())
            i = end
        }
        return results
    }

    private fun findClosingQuote(s: String, start: Int): Int {
        var i = start + 1
        while (i < s.length) {
            if (s[i] == '\\') { i += 2; continue }
            if (s[i] == '"') return i
            i++
        }
        return -1
    }

    private fun skipValue(s: String, start: Int): Int {
        if (start >= s.length) return start
        return when (s[start]) {
            '"' -> findClosingQuote(s, start) + 1
            '{' -> skipBraced(s, start, '{', '}')
            '[' -> skipBraced(s, start, '[', ']')
            else -> {
                // null, number, boolean
                var i = start
                while (i < s.length && s[i] != ',' && s[i] != '}' && s[i] != ']') i++
                i
            }
        }
    }

    private fun skipBraced(s: String, start: Int, open: Char, close: Char): Int {
        var depth = 0
        var inString = false
        var i = start
        while (i < s.length) {
            val c = s[i]
            if (inString) {
                if (c == '\\') { i += 2; continue }
                if (c == '"') inString = false
            } else {
                if (c == '"') inString = true
                else if (c == open) depth++
                else if (c == close) { depth--; if (depth == 0) return i + 1 }
            }
            i++
        }
        return i
    }

    /** Whether [json] is one complete JSON value. Text that is nested very deep counts as not valid. */
    fun isValid(json: String): Boolean {
        val end = valueEnd(json, skipSpace(json, 0), depth = 0)
        return end != -1 && skipSpace(json, end) == json.length
    }

    /** Returns the index after the value at [start], or -1 when it is not valid. */
    private fun valueEnd(s: String, start: Int, depth: Int): Int = when (s.getOrNull(start)) {
        null -> -1
        '"' -> stringEnd(s, start)
        '{' -> containerEnd(s, start, close = '}', depth + 1)
        '[' -> containerEnd(s, start, close = ']', depth + 1)
        else -> skipValue(s, start).takeIf { scalar.matches(s.substring(start, it).trimEnd()) } ?: -1
    }

    private fun containerEnd(s: String, start: Int, close: Char, depth: Int): Int {
        if (depth > MAX_DEPTH) return -1
        var i = skipSpace(s, start + 1)
        if (s.getOrNull(i) == close) return i + 1
        while (true) {
            if (close == '}') {
                i = if (s.getOrNull(i) == '"') stringEnd(s, i) else -1
                if (i == -1) return -1
                i = skipSpace(s, i)
                if (s.getOrNull(i) != ':') return -1
                i = skipSpace(s, i + 1)
            }
            i = valueEnd(s, i, depth)
            if (i == -1) return -1
            i = skipSpace(s, i)
            when (s.getOrNull(i)) {
                close -> return i + 1
                ',' -> i = skipSpace(s, i + 1)
                else -> return -1
            }
        }
    }

    private fun stringEnd(s: String, start: Int): Int {
        var i = start + 1
        while (i < s.length) {
            when {
                s[i] == '"' -> return i + 1
                s[i] < ' ' -> return -1
                s[i] != '\\' -> i++
                (s.getOrNull(i + 1) ?: return -1) in "\"\\/bfnrt" -> i += 2
                s[i + 1] == 'u' && i + 6 <= s.length && s.substring(i + 2, i + 6).all(::isHexDigit) -> i += 6
                else -> return -1
            }
        }
        return -1
    }

    private fun isHexDigit(c: Char): Boolean = c in '0'..'9' || c in 'a'..'f' || c in 'A'..'F'

    private fun skipSpace(s: String, start: Int): Int {
        var i = start
        while (i < s.length && s[i] in " \t\r\n") i++
        return i
    }
}

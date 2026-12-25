package com.vatoo.erick.shared

/**
 * Manual JSON serializer/deserializer for CustomLayout objects.
 * Uses no external dependencies — pure Kotlin string manipulation.
 */
object CustomLayoutSerializer {

    fun serializeAll(layouts: List<CustomLayout>): String {
        val sb = StringBuilder()
        sb.append("[")
        layouts.forEachIndexed { i, layout ->
            if (i > 0) sb.append(",")
            sb.append(serializeOne(layout))
        }
        sb.append("]")
        return sb.toString()
    }

    fun deserializeAll(json: String): List<CustomLayout> {
        val trimmed = json.trim()
        if (trimmed.isEmpty() || trimmed == "[]") return emptyList()

        val results = mutableListOf<CustomLayout>()
        // Split top-level array into individual objects
        val objects = JsonText.splitArray(trimmed).filter { it.startsWith("{") }
        for (obj in objects) {
            try {
                val layout = deserializeOne(obj)
                if (layout != null) results.add(layout)
            } catch (_: Exception) {
                // Skip malformed entries
            }
        }
        return results
    }

    private fun serializeOne(layout: CustomLayout): String {
        val sb = StringBuilder()
        sb.append("{")
        sb.append("\"id\":${JsonText.escape(layout.id)},")
        sb.append("\"name\":${JsonText.escape(layout.name)},")
        sb.append("\"sectionCount\":${layout.sectionCount},")
        sb.append("\"normalChordMap\":${serializeChordMap(layout.normalChordMap)},")
        sb.append("\"shiftedChordMap\":${serializeChordMap(layout.shiftedChordMap)},")
        sb.append("\"singleSwipeNormalMap\":${serializeSwipeMap(layout.singleSwipeNormalMap)},")
        sb.append("\"singleSwipeShiftedMap\":${serializeSwipeMap(layout.singleSwipeShiftedMap)}")
        sb.append("}")
        return sb.toString()
    }

    private fun deserializeOne(json: String): CustomLayout? {
        val fields = JsonText.parseObject(json)
        val id = JsonText.unescape(fields["id"] ?: return null)
        val name = JsonText.unescape(fields["name"] ?: return null)
        val sectionCount = fields["sectionCount"]?.trim()?.toIntOrNull() ?: 8
        val normalChord = parseChordMap(fields["normalChordMap"] ?: return null)
        val shiftedChord = parseChordMap(fields["shiftedChordMap"] ?: return null)
        val singleNormal = parseSwipeMap(fields["singleSwipeNormalMap"] ?: "{}")
        val singleShifted = parseSwipeMap(fields["singleSwipeShiftedMap"] ?: "{}")
        return CustomLayout(id, name, normalChord, shiftedChord, singleNormal, singleShifted, sectionCount)
    }

    // --- Chord map: {"N":["a","b",...], "NE":[...], ...} ---

    private fun serializeChordMap(map: Map<Direction, List<String>>): String {
        val sb = StringBuilder()
        sb.append("{")
        var first = true
        for ((dir, chars) in map) {
            if (!first) sb.append(",")
            first = false
            sb.append("\"${dir.name}\":[")
            chars.forEachIndexed { i, c ->
                if (i > 0) sb.append(",")
                sb.append(JsonText.escape(c))
            }
            sb.append("]")
        }
        sb.append("}")
        return sb.toString()
    }

    private fun parseChordMap(json: String): Map<Direction, List<String>> {
        val result = mutableMapOf<Direction, List<String>>()
        val fields = JsonText.parseObject(json)
        for ((key, value) in fields) {
            val dir = Direction.entries.firstOrNull { it.name == key } ?: continue
            result[dir] = JsonText.parseStringArray(value)
        }
        return result
    }

    // --- Swipe map: {"N":"action:MOVE_HOME", "NE":"char:,", ...} ---

    private fun serializeSwipeMap(map: Map<Direction, SingleSwipeBinding>): String {
        val sb = StringBuilder()
        sb.append("{")
        var first = true
        for ((dir, binding) in map) {
            if (!first) sb.append(",")
            first = false
            sb.append("\"${dir.name}\":${JsonText.escape(binding.toSerializable())}")
        }
        sb.append("}")
        return sb.toString()
    }

    private fun parseSwipeMap(json: String): Map<Direction, SingleSwipeBinding> {
        val result = mutableMapOf<Direction, SingleSwipeBinding>()
        val fields = JsonText.parseObject(json)
        for ((key, value) in fields) {
            val dir = Direction.entries.firstOrNull { it.name == key } ?: continue
            val binding = SingleSwipeBinding.fromSerializable(JsonText.unescape(value)) ?: continue
            result[dir] = binding
        }
        return result
    }
}

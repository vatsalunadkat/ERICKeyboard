package com.vatoo.erick.shared

import kotlin.random.Random

/**
 * A user-created custom layout defining all chord mappings and single-swipe actions.
 *
 * Chord maps: Map<Direction, List<String>> where each direction has characters
 * indexed by the right-dial direction order.
 * For 8-section: N=0, NE=1, E=2, SE=3, S=4, SW=5, W=6, NW=7 (8 chars per direction)
 * For 6-section: N=0, NE=1, SE=2, S=3, SW=4, NW=5 (6 chars per direction)
 *
 * Single-swipe map: Map<Direction, SingleSwipeBinding> where each entry is either
 * a character string or an InputAction.
 */
data class CustomLayout(
    val id: String,
    val name: String,
    val normalChordMap: Map<Direction, List<String>>,
    val shiftedChordMap: Map<Direction, List<String>>,
    val singleSwipeNormalMap: Map<Direction, SingleSwipeBinding>,
    val singleSwipeShiftedMap: Map<Direction, SingleSwipeBinding>,
    val sectionCount: Int = 8  // 8 or 6
) {
    /** On dials with another number of sections, [KeyboardLogic] uses the standard layout instead. */
    fun worksWith(mode: DialSectionMode): Boolean =
        sectionCount == if (mode == DialSectionMode.SIX_SECTION) 6 else 8
}

/**
 * Represents a single-swipe binding: either a character to commit or a system action.
 */
sealed class SingleSwipeBinding {
    data class Character(val char: String) : SingleSwipeBinding()
    data class Action(val action: InputAction) : SingleSwipeBinding()

    fun toSerializable(): String {
        return when (this) {
            is Character -> "char:$char"
            is Action -> "action:${action.name}"
        }
    }

    companion object {
        fun fromSerializable(s: String): SingleSwipeBinding? {
            return when {
                s.startsWith("char:") -> Character(s.removePrefix("char:"))
                s.startsWith("action:") -> {
                    val name = s.removePrefix("action:")
                    val action = InputAction.entries.firstOrNull { it.name == name }
                    if (action != null) Action(action) else null
                }
                else -> null
            }
        }
    }
}

/**
 * Manages custom layouts: CRUD operations, validation, duplication from built-in layouts,
 * and JSON serialization. Platform-level persistence is handled via [CustomLayoutStorage].
 */
class CustomLayoutManager internal constructor(
    private val storage: CustomLayoutStorage,
    private val random: Random
) {
    constructor(storage: CustomLayoutStorage) : this(storage, Random.Default)

    private val layouts = mutableMapOf<String, CustomLayout>()

    /** Load all layouts from platform storage. Call once at startup. */
    fun loadAll() {
        layouts.clear()
        val json = storage.loadAllLayoutsJson()
        if (json.isNotEmpty()) {
            val parsed = CustomLayoutSerializer.deserializeAll(json)
            parsed.forEach { layouts[it.id] = it }
        }
    }

    /** Reads the stored layouts first, because another settings screen can have changed them since [loadAll]. */
    private fun change(edit: () -> Unit) {
        loadAll()
        edit()
        persistAll()
    }

    /** Persist all layouts to platform storage. */
    private fun persistAll() {
        storage.saveAllLayoutsJson(CustomLayoutSerializer.serializeAll(layouts.values.toList()))
    }

    fun getAll(): List<CustomLayout> = layouts.values.toList()

    fun getById(id: String): CustomLayout? = layouts[id]

    /** Stores the layout, or returns why not. After a problem, the stored layouts are as they were. */
    fun save(layout: CustomLayout): List<CustomLayoutProblem> {
        val problems = validateLayout(layout)
        if (problems.isNotEmpty()) return problems
        change { layouts[layout.id] = layout }
        return emptyList()
    }

    fun delete(id: String) {
        change { layouts.remove(id) }
    }

    fun rename(id: String, newName: String): Boolean {
        val trimmed = newName.trim()
        if (trimmed.isEmpty() || trimmed.length > MAX_NAME_LENGTH) return false
        change { layouts[id]?.let { layouts[id] = it.copy(name = trimmed) } }
        return id in layouts
    }

    /**
     * Clone a built-in layout (Logical or Efficiency) into a new CustomLayout.
     * Without a name, it gets a general one in [language].
     */
    fun duplicateFromBuiltIn(
        sourceLayout: LayoutType,
        customName: String,
        sectionCount: Int = 8,
        language: KeyboardLanguage = KeyboardLanguage.ENGLISH
    ): CustomLayout {
        val logic = KeyboardLogic()
        val directions = if (sectionCount == 6) {
            logic.dialSectionMode = DialSectionMode.SIX_SECTION
            KeyboardLogic.directions6
        } else {
            logic.dialSectionMode = DialSectionMode.EIGHT_SECTION
            KeyboardLogic.directions8
        }

        val normalChord = mutableMapOf<Direction, List<String>>()
        val shiftedChord = mutableMapOf<Direction, List<String>>()
        for (dir in directions) {
            normalChord[dir] = logic.getCharactersForDirection(dir, KeyboardMode.NORMAL, sourceLayout)
            shiftedChord[dir] = logic.getCharactersForDirection(dir, KeyboardMode.SHIFTED, sourceLayout)
        }

        // Single-swipe maps are the same for all built-in layouts
        val singleNormal = mutableMapOf<Direction, SingleSwipeBinding>()
        val singleShifted = mutableMapOf<Direction, SingleSwipeBinding>()
        for (dir in directions) {
            val normalResult = logic.getSingleSwipeResult(dir, KeyboardMode.NORMAL)
            if (normalResult != null) {
                singleNormal[dir] = when (normalResult) {
                    is String -> SingleSwipeBinding.Character(normalResult)
                    is InputAction -> SingleSwipeBinding.Action(normalResult)
                    else -> SingleSwipeBinding.Character(normalResult.toString())
                }
            }
            val shiftedResult = logic.getSingleSwipeResult(dir, KeyboardMode.SHIFTED)
            if (shiftedResult != null) {
                singleShifted[dir] = when (shiftedResult) {
                    is String -> SingleSwipeBinding.Character(shiftedResult)
                    is InputAction -> SingleSwipeBinding.Action(shiftedResult)
                    else -> SingleSwipeBinding.Character(shiftedResult.toString())
                }
            }
        }

        return CustomLayout(
            id = newId(),
            name = customName.trim().ifEmpty { ErickAppTranslations.text(language, "Custom Layout") },
            normalChordMap = normalChord,
            shiftedChordMap = shiftedChord,
            singleSwipeNormalMap = singleNormal,
            singleSwipeShiftedMap = singleShifted,
            sectionCount = sectionCount
        )
    }

    /**
     * Create a new custom layout pre-populated with the Logical (A–Z) layout.
     */
    fun createBlank(
        name: String,
        sectionCount: Int = 8,
        language: KeyboardLanguage = KeyboardLanguage.ENGLISH
    ): CustomLayout {
        return duplicateFromBuiltIn(LayoutType.LOGICAL, name, sectionCount, language)
    }

    /** Random, because a restart or a second settings screen would start a counter again. [save] replaces a layout with the same id. */
    private fun newId(): String =
        generateSequence { "custom_${random.nextLong().toULong().toString(36)}" }.first { it !in layouts }

    companion object {
        const val MAX_NAME_LENGTH = 30

        /** Cuts the end of a name that is too long, but never cuts an emoji in half. */
        fun limitedName(name: String): String {
            var end = 0
            while (end < name.length) {
                val next = wholeCharacterEnd(name, end)
                if (next > MAX_NAME_LENGTH) break
                end = next
            }
            return name.substring(0, end)
        }

        /**
         * Validate a custom layout and return its problems (empty = valid).
         */
        fun validateLayout(layout: CustomLayout): List<CustomLayoutProblem> {
            val problems = mutableListOf<CustomLayoutProblem>()
            val sc = layout.sectionCount
            val directions = if (sc == 6) KeyboardLogic.directions6 else KeyboardLogic.directions8

            if (layout.name.isBlank()) problems.add(CustomLayoutProblem.NoName)
            if (layout.name.length > MAX_NAME_LENGTH) problems.add(CustomLayoutProblem.LongName)

            // Each mode needs every direction, with exactly the right number of entries
            if (directions.any { layout.normalChordMap[it]?.size != sc || layout.shiftedChordMap[it]?.size != sc }) {
                problems.add(CustomLayoutProblem.Incomplete)
            }

            val normal = doubleCharacters(layout.normalChordMap)
            val shifted = doubleCharacters(layout.shiftedChordMap)
            if (normal.isNotEmpty() || shifted.isNotEmpty()) {
                problems.add(CustomLayoutProblem.DoubleCharacters(normal, shifted))
            }

            return problems
        }

        /** Sorted by direction, because a map from iOS has no fixed order. */
        private fun doubleCharacters(chordMap: Map<Direction, List<String>>): List<String> {
            val characters = chordMap.entries.sortedBy { it.key }.flatMap { it.value }.filter { it.isNotEmpty() }
            return characters.groupingBy { it }.eachCount().filterValues { it > 1 }.keys.toList()
        }
    }
}

/**
 * Platform-specific storage interface for custom layouts.
 * Android implements via DataStore/SharedPreferences, iOS via UserDefaults.
 */
interface CustomLayoutStorage {
    fun loadAllLayoutsJson(): String
    fun saveAllLayoutsJson(json: String)
}

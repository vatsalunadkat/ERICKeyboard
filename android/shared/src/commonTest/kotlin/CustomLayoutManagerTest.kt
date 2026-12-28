package com.vatoo.erick.shared

import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

class CustomLayoutManagerTest {
    private class MemoryStorage(var json: String = "") : CustomLayoutStorage {
        override fun loadAllLayoutsJson(): String = json
        override fun saveAllLayoutsJson(json: String) {
            this.json = json
        }
    }

    @Test
    fun newLayoutKeepsALayoutFromBeforeARestart() {
        // The first id that every start of the app gave before.
        val stored = CustomLayout("custom_1_1c", "Mine", emptyMap(), emptyMap(), emptyMap(), emptyMap())
        val storage = MemoryStorage(CustomLayoutSerializer.serializeAll(listOf(stored)))

        CustomLayoutManager(storage).run {
            loadAll()
            save(createBlank("New", language = KeyboardLanguage.ENGLISH))
        }

        val names = CustomLayoutManager(storage).run {
            loadAll()
            getAll().map { it.name }
        }
        assertEquals(listOf("Mine", "New"), names)
    }

    @Test
    fun newLayoutNeverTakesAnIdThatIsInUse() {
        val storage = MemoryStorage()
        CustomLayoutManager(storage, Random(1)).run { save(createBlank("Mine", language = KeyboardLanguage.ENGLISH)) }

        // The same random numbers again.
        CustomLayoutManager(storage, Random(1)).run {
            loadAll()
            save(createBlank("New", language = KeyboardLanguage.ENGLISH))
            assertEquals(listOf("Mine", "New"), getAll().map { it.name })
        }
    }

    @Test
    fun editKeepsTheIdAndReplacesTheLayout() {
        val storage = MemoryStorage()
        val manager = CustomLayoutManager(storage)
        val layout = manager.createBlank("Mine", language = KeyboardLanguage.ENGLISH)
        manager.save(layout)

        manager.save(layout.copy(name = "Changed"))

        assertEquals(listOf(layout.id to "Changed"), manager.getAll().map { it.id to it.name })
    }

    @Test
    fun changeKeepsWhatAnotherScreenStored() {
        val storage = MemoryStorage()
        val first = CustomLayoutManager(storage).apply { loadAll() }
        val second = CustomLayoutManager(storage).apply { loadAll() }
        fun stored() = CustomLayoutManager(storage).run {
            loadAll()
            getAll().map { it.name }
        }

        val a = first.createBlank("A", language = KeyboardLanguage.ENGLISH).also { first.save(it) }
        val b = second.createBlank("B", language = KeyboardLanguage.ENGLISH).also { second.save(it) }
        assertEquals(listOf("A", "B"), stored())

        first.rename(a.id, "A2")
        assertEquals(listOf("A2", "B"), stored())

        second.delete(b.id)
        assertEquals(listOf("A2"), stored())
    }

    private val validLayout = CustomLayoutManager(MemoryStorage()).createBlank("Mine", language = KeyboardLanguage.ENGLISH)

    private fun Map<Direction, List<String>>.with(direction: Direction, place: Int, character: String) =
        this + (direction to getValue(direction).toMutableList().also { it[place] = character })

    /** The built-in layout has "a" and "b", and "A" and "B", in the first two places of [Direction.N]. */
    private fun layoutWithDoubles() = validLayout.copy(
        normalChordMap = validLayout.normalChordMap.with(Direction.NE, 0, "a").with(Direction.S, 3, "b").with(Direction.W, 0, "a"),
        shiftedChordMap = validLayout.shiftedChordMap.with(Direction.E, 1, "B")
    )

    @Test
    fun builtInLayoutsAreValid() {
        val manager = CustomLayoutManager(MemoryStorage())
        for (source in listOf(LayoutType.LOGICAL, LayoutType.EFFICIENCY)) for (sections in listOf(6, 8)) {
            assertEquals(emptyList(), CustomLayoutManager.validateLayout(manager.duplicateFromBuiltIn(source, "Mine", sections, KeyboardLanguage.ENGLISH)))
        }
    }

    @Test
    fun copyOfLogicalHasTheLettersOfTheLanguage() {
        val manager = CustomLayoutManager(MemoryStorage())
        for (language in KeyboardLanguage.entries) for (sections in listOf(6, 8)) {
            val typed = KeyboardLogic().apply {
                activeLanguage = language
                dialSectionMode = if (sections == 6) DialSectionMode.SIX_SECTION else DialSectionMode.EIGHT_SECTION
            }
            val copies = listOf(
                manager.duplicateFromBuiltIn(LayoutType.LOGICAL, "Mine", sections, language),
                manager.createBlank("Mine", sections, language)
            )
            for (copy in copies) {
                for ((direction, letters) in copy.normalChordMap) {
                    assertEquals(typed.getCharactersForDirection(direction, KeyboardMode.NORMAL, LayoutType.LOGICAL), letters, "$language, $sections, $direction")
                }
                for ((direction, letters) in copy.shiftedChordMap) {
                    assertEquals(typed.getCharactersForDirection(direction, KeyboardMode.SHIFTED, LayoutType.LOGICAL), letters, "$language, $sections, $direction")
                }
                assertEquals(emptyList(), CustomLayoutManager.validateLayout(copy), "$language, $sections")
            }
        }
        val german = manager.createBlank("Mine", language = KeyboardLanguage.GERMAN)
        assertEquals(setOf("ä", "ö", "ü", "ß"), german.normalChordMap.values.flatten().filter { it in "äöüß" && it.isNotEmpty() }.toSet())
    }

    /** ERICK has Efficiency only for English, so a copy of it is the English layout in each language. */
    @Test
    fun copyOfEfficiencyIsTheSameInEachLanguage() {
        val manager = CustomLayoutManager(MemoryStorage())
        val english = manager.duplicateFromBuiltIn(LayoutType.EFFICIENCY, "Mine", language = KeyboardLanguage.ENGLISH)
        val german = manager.duplicateFromBuiltIn(LayoutType.EFFICIENCY, "Mine", language = KeyboardLanguage.GERMAN)

        assertEquals(english.normalChordMap, german.normalChordMap)
        assertEquals(english.shiftedChordMap, german.shiftedChordMap)
        assertNotEquals(manager.createBlank("Mine", language = KeyboardLanguage.ENGLISH).normalChordMap, german.normalChordMap)
    }

    @Test
    fun nameMustHaveOneTo30Characters() {
        fun problems(name: String) = CustomLayoutManager.validateLayout(validLayout.copy(name = name))

        assertEquals(30, CustomLayoutManager.MAX_NAME_LENGTH)
        assertEquals(emptyList(), problems("n".repeat(30)))
        assertEquals(listOf<CustomLayoutProblem>(CustomLayoutProblem.LongName), problems("n".repeat(31)))
        assertEquals(listOf<CustomLayoutProblem>(CustomLayoutProblem.NoName), problems(" "))
    }

    @Test
    fun doubleCharactersOfBothModesAreOneProblem() {
        assertEquals(
            listOf<CustomLayoutProblem>(CustomLayoutProblem.DoubleCharacters(normal = listOf("a", "b"), shifted = listOf("B"))),
            CustomLayoutManager.validateLayout(layoutWithDoubles())
        )
    }

    @Test
    fun doubleCharactersHaveTheOrderOfTheDirections() {
        val layout = layoutWithDoubles()
        // iOS gives a map without a fixed order. Here "b" comes before "a".
        val reversed = layout.normalChordMap.with(Direction.NW, 0, "b").entries.reversed().associate { it.key to it.value }

        assertEquals(
            listOf<CustomLayoutProblem>(CustomLayoutProblem.DoubleCharacters(normal = listOf("a", "b"), shifted = listOf("B"))),
            CustomLayoutManager.validateLayout(layout.copy(normalChordMap = reversed))
        )
    }

    @Test
    fun aLayoutWithoutANameGetsATranslatedOne() {
        val manager = CustomLayoutManager(MemoryStorage())

        assertEquals("Custom Layout", manager.createBlank(" ", language = KeyboardLanguage.ENGLISH).name)
        assertEquals("Benutzerdefiniertes Layout", manager.createBlank("", language = KeyboardLanguage.GERMAN).name)
        assertEquals("Mine", manager.createBlank(" Mine ", language = KeyboardLanguage.GERMAN).name)
        for (language in KeyboardLanguage.entries) {
            assertEquals(emptyList(), CustomLayoutManager.validateLayout(manager.createBlank("", language = language)))
        }
    }

    @Test
    fun emptyPlacesAndTheSameCharacterInBothModesAreFine() {
        val layout = validLayout.copy(
            normalChordMap = validLayout.normalChordMap.with(Direction.N, 0, "").with(Direction.N, 1, ""),
            shiftedChordMap = validLayout.shiftedChordMap.with(Direction.N, 0, "a")
        )

        assertEquals(emptyList(), CustomLayoutManager.validateLayout(layout))
    }

    @Test
    fun missingDirectionsAndWrongCountsAreOneProblem() {
        val layout = validLayout.copy(
            normalChordMap = validLayout.normalChordMap - Direction.N - Direction.E,
            shiftedChordMap = validLayout.shiftedChordMap + (Direction.S to listOf("1"))
        )

        assertEquals(listOf<CustomLayoutProblem>(CustomLayoutProblem.Incomplete), CustomLayoutManager.validateLayout(layout))
        for (broken in listOf(
            layout.copy(shiftedChordMap = validLayout.shiftedChordMap),
            layout.copy(normalChordMap = validLayout.normalChordMap)
        )) {
            assertEquals(listOf<CustomLayoutProblem>(CustomLayoutProblem.Incomplete), CustomLayoutManager.validateLayout(broken))
        }
    }

    @Test
    fun refusedSaveKeepsTheStoredLayout() {
        val storage = MemoryStorage()
        val manager = CustomLayoutManager(storage)
        assertEquals(emptyList(), manager.save(validLayout))
        val before = storage.json

        val problems = manager.save(layoutWithDoubles().copy(name = "Changed"))

        assertEquals(CustomLayoutManager.validateLayout(layoutWithDoubles()), problems)
        assertEquals(before, storage.json)
        assertEquals(validLayout, manager.getById(validLayout.id))

        assertEquals(emptyList(), manager.save(validLayout.copy(name = "Changed")))
        assertEquals("Changed", manager.getById(validLayout.id)?.name)
    }

    @Test
    fun problemsInEnglish() {
        fun text(vararg problems: CustomLayoutProblem) = CustomLayoutProblem.text(problems.toList(), KeyboardLanguage.ENGLISH)
        val doubles = "These characters are in more than one place. Keep each one in only one place:"

        assertEquals("The layout needs a name.", text(CustomLayoutProblem.NoName))
        assertEquals("The layout is incomplete because of an error in ERICK.", text(CustomLayoutProblem.Incomplete))
        assertEquals("$doubles\nNormal: a ,", text(CustomLayoutProblem.DoubleCharacters(listOf("a", ","), emptyList())))
        assertEquals("$doubles\nShifted: Space", text(CustomLayoutProblem.DoubleCharacters(emptyList(), listOf(" "))))
        assertEquals(
            "The name is longer than 30 characters.\n$doubles\nNormal: a\nShifted: B",
            text(CustomLayoutProblem.LongName, CustomLayoutProblem.DoubleCharacters(listOf("a"), listOf("B")))
        )
    }

    @Test
    fun problemsAreTranslatedInEveryLanguage() {
        val problems = listOf(
            CustomLayoutProblem.NoName,
            CustomLayoutProblem.LongName,
            CustomLayoutProblem.DoubleCharacters(listOf("a"), listOf("B")),
            CustomLayoutProblem.Incomplete
        )
        for (language in KeyboardLanguage.entries - KeyboardLanguage.ENGLISH) {
            for (text in problems.map { it.message } + "Layout not saved" + "Custom Layout" + "Swipe") {
                // The Danish texts all use the English word "swipe", so this one is the same on purpose
                if (language == KeyboardLanguage.DANISH && text == "Swipe") continue
                val translation = ErickAppTranslations.text(language, text)
                assertNotEquals(text, translation, "Missing translation for $language")
            }
        }
        assertEquals(
            "Diese Zeichen sind an mehr als einer Stelle. Lass jedes nur an einer Stelle:\nNormal: a\nUmschalt: Leerzeichen",
            CustomLayoutProblem.text(listOf(CustomLayoutProblem.DoubleCharacters(listOf("a"), listOf(" "))), KeyboardLanguage.GERMAN)
        )
    }
}

package com.vatoo.erick.shared

import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals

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
            save(createBlank("New"))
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
        CustomLayoutManager(storage, Random(1)).run { save(createBlank("Mine")) }

        // The same random numbers again.
        CustomLayoutManager(storage, Random(1)).run {
            loadAll()
            save(createBlank("New"))
            assertEquals(listOf("Mine", "New"), getAll().map { it.name })
        }
    }

    @Test
    fun editKeepsTheIdAndReplacesTheLayout() {
        val storage = MemoryStorage()
        val manager = CustomLayoutManager(storage)
        val layout = manager.createBlank("Mine")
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

        val a = first.createBlank("A").also { first.save(it) }
        val b = second.createBlank("B").also { second.save(it) }
        assertEquals(listOf("A", "B"), stored())

        first.rename(a.id, "A2")
        assertEquals(listOf("A2", "B"), stored())

        second.delete(b.id)
        assertEquals(listOf("A2"), stored())
    }
}

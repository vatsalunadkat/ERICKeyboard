package com.vatoo.erick.shared

import kotlin.test.Test
import kotlin.test.assertEquals

class CustomLayoutSerializerTest {

    @Test
    fun layoutsRoundTripWithEveryEscapedCharacter() {
        val layouts = listOf("Mine", "a \"b\" \\ {c}, [d]\n\t\r", "back\\new").mapIndexed { index, name ->
            CustomLayout(
                id = "id-$index",
                name = name,
                normalChordMap = mapOf(Direction.N to listOf("a", "\"", "\\", "]", "}")),
                shiftedChordMap = mapOf(Direction.N to listOf("A", "'", "|", "[", "{")),
                singleSwipeNormalMap = mapOf(Direction.E to SingleSwipeBinding.Action(InputAction.SPACE)),
                singleSwipeShiftedMap = mapOf(Direction.E to SingleSwipeBinding.Character("\\")),
                sectionCount = 8
            )
        }

        assertEquals(layouts, CustomLayoutSerializer.deserializeAll(CustomLayoutSerializer.serializeAll(layouts)))
    }

    @Test
    fun aBrokenLayoutDoesNotHideTheOthers() {
        val good = CustomLayout("id", "Good", emptyMap(), emptyMap(), emptyMap(), emptyMap(), 6)
        val json = CustomLayoutSerializer.serializeAll(listOf(good))

        assertEquals(listOf(good), CustomLayoutSerializer.deserializeAll("[{\"id\":\"x\"}, 7, " + json.drop(1)))
    }
}

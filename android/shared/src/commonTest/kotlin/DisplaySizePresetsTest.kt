package com.vatoo.erick.shared

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class DisplaySizePresetsTest {

    @Test
    fun storageKeysDoNotChange() {
        assertEquals(listOf("default", "large", "extra_large"), TextSizePreset.entries.map { it.key })
        assertEquals(listOf("default", "large", "maximum"), DialSizePreset.entries.map { it.key })
    }

    @Test
    fun everyKeyGivesItsPreset() {
        TextSizePreset.entries.forEach { assertEquals(it, TextSizePreset.fromKey(it.key)) }
        DialSizePreset.entries.forEach { assertEquals(it, DialSizePreset.fromKey(it.key)) }
    }

    @Test
    fun unknownOrMissingKeyGivesDefault() {
        listOf(null, "", "LARGE", "huge").forEach { key ->
            assertEquals(TextSizePreset.DEFAULT, TextSizePreset.fromKey(key))
            assertEquals(DialSizePreset.DEFAULT, DialSizePreset.fromKey(key))
        }
        assertEquals(TextSizePreset.DEFAULT, TextSizePreset.fromKey("maximum"))
        assertEquals(DialSizePreset.DEFAULT, DialSizePreset.fromKey("extra_large"))
    }

    @Test
    fun defaultChangesNothing() {
        assertEquals(1f, TextSizePreset.DEFAULT.labelScale)
        assertEquals(1f, TextSizePreset.DEFAULT.previewScale)
        assertEquals(1f, DialSizePreset.DEFAULT.emptySpaceScale)
        assertEquals(0.9f, DialSizePreset.DEFAULT.fillFraction(defaultFraction = 0.9f, largestFraction = 0.98f))
        assertEquals(0.98f, DialSizePreset.DEFAULT.fillFraction(defaultFraction = 0.98f, largestFraction = 0.976f))
    }

    @Test
    fun textGrowsFromPresetToPreset() {
        assertEquals(listOf(1f, 1.2f, 1.4f), TextSizePreset.entries.map { it.labelScale })
        assertEquals(listOf(1f, 1.25f, 1.5f), TextSizePreset.entries.map { it.previewScale })
    }

    @Test
    fun dialGrowsAndItsEmptySpaceShrinksFromPresetToPreset() {
        val spaces = DialSizePreset.entries.map { it.emptySpaceScale }
        val fills = DialSizePreset.entries.map { it.fillFraction(defaultFraction = 0.9f, largestFraction = 0.98f) }

        assertEquals(spaces.sortedDescending().distinct(), spaces)
        assertEquals(fills.sorted().distinct(), fills)
        assertTrue(spaces.last() > 0f, "The dials must not touch each other")
        assertEquals(0.98f, fills.last(), absoluteTolerance = 0.0001f)
    }
}

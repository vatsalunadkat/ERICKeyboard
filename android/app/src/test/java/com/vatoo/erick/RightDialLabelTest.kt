package com.vatoo.erick

import org.junit.Assert.assertEquals
import org.junit.Test

class RightDialLabelTest {

    @Test
    fun englishLabelsKeepTheirLines() {
        assertEquals(listOf("Back", "space"), getRightDialLabelLines("Backspace"))
        assertEquals(listOf("New", "Line"), getRightDialLabelLines("New Line"))
        assertEquals(listOf("Caps", "Off"), getRightDialLabelLines("Caps Off"))
        assertEquals(listOf("Delete", "Forward"), getRightDialLabelLines("Delete Forward"))
        assertEquals(listOf("Space"), getRightDialLabelLines("Space"))
        assertEquals(listOf("#+="), getRightDialLabelLines("#+="))
        assertEquals(emptyList<String>(), getRightDialLabelLines(""))
        assertEquals(emptyList<String>(), getRightDialLabelLines(" "))
    }

    @Test
    fun aLongWordBreaksWithAHyphen() {
        assertEquals(listOf("Leer-", "zeichen"), getRightDialLabelLines("Leer\u00ADzeichen"))
    }

    @Test
    fun aLabelOfSeveralWordsHasTwoLinesOfSimilarLength() {
        assertEquals(listOf("Sin Bloq", "Mayús"), getRightDialLabelLines("Sin Bloq Mayús"))
        assertEquals(listOf("Feststell-", "taste aus"), getRightDialLabelLines("Feststell\u00ADtaste aus"))
        // Without a break at the soft hyphen, nothing of it shows
        assertEquals(listOf("Eine lange", "Feststelltaste"), getRightDialLabelLines("Eine lange Fest\u00ADstelltaste"))
    }

    @Test
    fun aLabelGetsTheFirstSizeThatFits() {
        assertEquals(16f, sizeOfLabel(maxWidth = 80f, maxHeight = 20f), 0.001f)
        assertEquals(14f, sizeOfLabel(maxWidth = 79f, maxHeight = 20f), 0.001f)
        assertEquals(12f, sizeOfLabel(maxWidth = 80f, maxHeight = 12f), 0.001f)
    }

    @Test
    fun aLabelThatIsTooLargeAtTheSmallestSizeShrinksUntilItFits() {
        assertEquals(6f, sizeOfLabel(maxWidth = 30f, maxHeight = 20f), 0.001f)
        assertEquals(4f, sizeOfLabel(maxWidth = 30f, maxHeight = 4f), 0.001f)
    }

    /** The size of a text that is five times as wide as high. */
    private fun sizeOfLabel(maxWidth: Float, maxHeight: Float): Float =
        fittedTextSize(maxWidth, maxHeight, preferredSizes = listOf(16f, 14f, 12f)) { size -> size * 5 to size }
}

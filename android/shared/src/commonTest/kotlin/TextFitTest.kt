package com.vatoo.erick.shared

import kotlin.math.max
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class TextFitTest {

    // --- One text ---

    @Test
    fun textGrowsToItsTargetWhenThereIsRoom() {
        assertEquals(1.5f, TextFit.scale(targetScale = 1.5f, width = 40f, height = 19f, maxWidth = 78f, maxHeight = 40f))
    }

    @Test
    fun textStopsAtTheWidthOrTheHeight() {
        assertEquals(1.3f, TextFit.scale(targetScale = 1.5f, width = 60f, height = 19f, maxWidth = 78f, maxHeight = 40f))
        assertEquals(1.25f, TextFit.scale(targetScale = 1.5f, width = 40f, height = 32f, maxWidth = 78f, maxHeight = 40f))
    }

    @Test
    fun textIsNeverSmallerThanAtDefault() {
        assertEquals(1f, TextFit.scale(targetScale = 1.5f, width = 110f, height = 19f, maxWidth = 78f, maxHeight = 40f))
        assertEquals(1f, TextFit.scale(targetScale = 1.5f, width = 40f, height = 50f, maxWidth = 78f, maxHeight = 40f))
        assertEquals(1f, TextFit.scale(targetScale = 1.5f, width = 40f, height = 19f, maxWidth = 0f, maxHeight = 40f))
    }

    @Test
    fun aLowerLimitMakesATextSmallerUntilItFits() {
        assertEquals(0.5f, TextFit.scale(1f, width = 120f, height = 30f, maxWidth = 60f, maxHeight = 40f, minScale = 0f))
        assertEquals(0.8f, TextFit.scale(1.5f, width = 50f, height = 50f, maxWidth = 60f, maxHeight = 40f, minScale = 0f))
        assertEquals(0.7f, TextFit.scale(1f, width = 120f, height = 30f, maxWidth = 60f, maxHeight = 40f, minScale = 0.7f))
        // A text that fits keeps its size
        assertEquals(1.25f, TextFit.scale(1.25f, width = 40f, height = 20f, maxWidth = 60f, maxHeight = 40f, minScale = 0f))
        // Without a text, or before the bar has a width, there is nothing to fit
        assertEquals(1f, TextFit.scale(1f, width = 0f, height = 20f, maxWidth = 60f, maxHeight = 40f, minScale = 0f))
        assertEquals(1f, TextFit.scale(1f, width = 40f, height = 20f, maxWidth = -1f, maxHeight = 40f, minScale = 0f))
    }

    @Test
    fun defaultTargetAndEmptyTextStayAtOne() {
        assertEquals(1f, TextFit.scale(targetScale = 1f, width = 40f, height = 19f, maxWidth = 78f, maxHeight = 40f))
        assertEquals(1f, TextFit.scale(targetScale = 1.5f, width = 0f, height = 19f, maxWidth = 78f, maxHeight = 40f))
    }

    // --- The live preview ---

    private val sevenLetters = List(7) { 10f }
    private val eightLetters = List(8) { 10f }
    private val widthOfEightCells = 8 * CELL + 7 * SPACING

    @Test
    fun defaultPreviewKeepsItsSizes() {
        assertEquals(PreviewBarFit(1f, 1f, 1f, 1f), preview(eightLetters, maxWidth = widthOfEightCells))
    }

    @Test
    fun defaultPreviewShrinksAsAWholeWhenItIsTooWide() {
        val fit = preview(eightLetters, maxWidth = 176f)

        assertEquals((176f - 8) / widthOfEightCells, fit.textScale)
        assertEquals(PreviewBarFit(fit.textScale, fit.textScale, fit.textScale, fit.textScale), fit)
    }

    @Test
    fun previewWithoutALayoutKeepsItsSizes() {
        TextSizePreset.entries.forEach { preset ->
            assertEquals(PreviewBarFit(1f, 1f, 1f, 1f), preview(eightLetters, maxWidth = 0f, preset = preset))
        }
        assertEquals(PreviewBarFit(1f, 1f, 1f, 1f), preview(emptyList(), maxWidth = 100f, preset = TextSizePreset.LARGE))
    }

    @Test
    fun largerPresetsGrowTheTextInsideCellsOfTheSameWidth() {
        val large = preview(sevenLetters, maxWidth = 216f, preset = TextSizePreset.LARGE)
        val extraLarge = preview(sevenLetters, maxWidth = 216f, preset = TextSizePreset.EXTRA_LARGE)

        assertEquals(1.25f, large.textScale, absoluteTolerance = 0.001f)
        assertEquals(1.5f, extraLarge.textScale, absoluteTolerance = 0.001f)
        assertEquals(1f, extraLarge.cellScale)
    }

    @Test
    fun previewNeverLeavesItsSpaceAndIsNeverSmallerThanAtDefault() {
        val textSets = listOf(sevenLetters, eightLetters, List(8) { 15f }, listOf(15f, 9f, 15f, 6f, 18f, 9f), listOf(12f))
        for (widths in textSets) for (maxWidth in listOf(120f, 176f, 216f, 300f)) for (maxHeight in listOf(20f, 32f, 40f)) {
            val atDefault = preview(widths, maxWidth, maxHeight)
            for (preset in TextSizePreset.entries) for (highEmphasis in listOf(false, true)) {
                val fit = preview(widths, maxWidth, maxHeight, preset, highEmphasis)
                val case = "$widths in $maxWidth x $maxHeight, $preset, high emphasis $highEmphasis"

                assertTrue(fit.textScale >= atDefault.textScale, "Smaller than at Default: $case")
                assertTrue(fit.highlightScale >= atDefault.highlightScale, "Smaller than at Default: $case")
                assertTrue(usedWidth(widths, fit) <= maxWidth + 0.01f, "Too wide: $case")
                if (atDefault.textScale * TEXT_HEIGHT <= maxHeight) {
                    assertTrue(fit.textScale * TEXT_HEIGHT <= maxHeight + 0.01f, "Too high: $case")
                }
                if (atDefault.highlightScale * HIGHLIGHT_HEIGHT <= maxHeight) {
                    assertTrue(fit.highlightScale * HIGHLIGHT_HEIGHT <= maxHeight + 0.01f, "Too high: $case")
                }
            }
        }
    }

    @Test
    fun highEmphasisGrowsOnlyTheActiveCharacter() {
        TextSizePreset.entries.forEach { preset ->
            val normal = preview(sevenLetters, maxWidth = 300f, maxHeight = 60f, preset = preset)
            val emphasized = preview(sevenLetters, maxWidth = 300f, maxHeight = 60f, preset = preset, highEmphasis = true)

            assertEquals(normal.textScale, emphasized.textScale, absoluteTolerance = 0.001f)
            assertEquals(
                normal.highlightScale * HighEmphasis.ACTIVE_CHARACTER_SCALE,
                emphasized.highlightScale,
                absoluteTolerance = 0.001f,
            )
        }
    }

    // --- The place of a character in the bar ---

    @Test
    fun characterMovesAsAskedWhileItStaysInTheBar() {
        assertEquals(-2f, TextFit.inkOffset(wanted = -2f, inkTop = -12f, inkBottom = 14f, maxHeight = 40f))
        assertEquals(-2f, TextFit.inkOffset(wanted = -2f, inkTop = -18f, inkBottom = 11f, maxHeight = 40f))
    }

    @Test
    fun accentOnACapitalKeepsTheCharacterFromMovingOutOfTheBar() {
        assertEquals(-1f, TextFit.inkOffset(wanted = -2.5f, inkTop = -19f, inkBottom = 11f, maxHeight = 40f))
        assertEquals(1.5f, TextFit.inkOffset(wanted = -2.5f, inkTop = -21.5f, inkBottom = 11f, maxHeight = 40f))
    }

    @Test
    fun tailOfACharacterStaysInTheBarToo() {
        assertEquals(-3f, TextFit.inkOffset(wanted = -2f, inkTop = -10f, inkBottom = 23f, maxHeight = 40f))
    }

    @Test
    fun characterThatIsHigherThanTheBarIsCentered() {
        assertEquals(6f, TextFit.inkOffset(wanted = -2f, inkTop = -28f, inkBottom = 16f, maxHeight = 40f))
    }

    // --- A question with its buttons ---

    @Test
    fun questionGrowsWithItsButtonsWhileOneLineFits() {
        assertEquals(1.5f, question(width = 80f, longestLine = 50f, preset = TextSizePreset.EXTRA_LARGE, maxWidth = 260f))
        assertEquals(1f, question(width = 80f, longestLine = 50f, preset = TextSizePreset.DEFAULT, maxWidth = 260f))
    }

    @Test
    fun questionUsesTwoLinesOnlyWhenBothFitTheHeight() {
        val twoLines = question(width = 140f, longestLine = 80f, preset = TextSizePreset.EXTRA_LARGE, maxWidth = 236f)
        val tooLow = question(width = 140f, longestLine = 80f, preset = TextSizePreset.EXTRA_LARGE, maxWidth = 236f, maxHeight = 30f)

        assertEquals(1.25f, twoLines, absoluteTolerance = 0.011f) // two lines of 16 in a height of 40
        assertEquals(1f, tooLow)
    }

    @Test
    fun questionIsNeverSmallerThanAtDefault() {
        assertEquals(1f, question(width = 400f, longestLine = 380f, preset = TextSizePreset.EXTRA_LARGE, maxWidth = 236f))
        assertEquals(1f, question(width = 80f, longestLine = 50f, preset = TextSizePreset.EXTRA_LARGE, maxWidth = 0f))
    }

    @Test
    fun aLowerLimitMakesAQuestionSmallerUntilItFitsWithItsButtons() {
        for (preset in TextSizePreset.entries) for (maxWidth in listOf(150f, 180f, 210f)) {
            val scale = question(width = 200f, longestLine = 120f, preset, maxWidth, minScale = 0.4f)
            val room = maxWidth - max(48f, 30f * scale + 16f) - max(48f, 40f * scale + 16f)
            assertTrue(scale > 0.4f && scale < 1f, "$preset, $maxWidth: $scale")
            assertTrue(200f * scale <= room || (120f * scale <= room && 32f * scale <= 40f), "$preset, $maxWidth: $scale")
        }
        assertEquals(0.4f, question(width = 400f, longestLine = 380f, TextSizePreset.DEFAULT, maxWidth = 100f, minScale = 0.4f))
        assertEquals(1f, question(width = 80f, longestLine = 50f, TextSizePreset.DEFAULT, maxWidth = 260f, minScale = 0.4f))
    }

    private fun question(
        width: Float,
        longestLine: Float,
        preset: TextSizePreset,
        maxWidth: Float,
        maxHeight: Float = 40f,
        minScale: Float = 1f,
    ) = TextFit.question(
        textWidth = width,
        longestLineWidth = longestLine,
        lineHeight = 16f,
        buttonTextWidths = listOf(30f, 40f),
        buttonPadding = 16f,
        minButtonWidth = 48f,
        maxWidth = maxWidth,
        maxHeight = maxHeight,
        preset = preset,
        minScale = minScale,
    )

    private fun preview(
        widths: List<Float>,
        maxWidth: Float,
        maxHeight: Float = 40f,
        preset: TextSizePreset = TextSizePreset.DEFAULT,
        highEmphasis: Boolean = false,
    ) = TextFit.previewBar(
        textWidths = widths,
        highlightIndex = 1,
        textHeight = TEXT_HEIGHT,
        highlightHeight = HIGHLIGHT_HEIGHT,
        cellWidth = CELL,
        spacing = SPACING,
        maxWidth = maxWidth,
        maxHeight = maxHeight,
        preset = preset,
        highEmphasis = highEmphasis,
    )

    private fun usedWidth(widths: List<Float>, fit: PreviewBarFit): Float {
        val cells = widths.mapIndexed { index, width ->
            max(CELL * fit.cellScale, width * if (index == 1) fit.highlightScale else fit.textScale)
        }
        return cells.sum() + SPACING * fit.spacingScale * (widths.size - 1)
    }

    private companion object {
        const val CELL = 20f
        const val SPACING = 8f
        const val TEXT_HEIGHT = 20f
        const val HIGHLIGHT_HEIGHT = 26.6f
    }
}

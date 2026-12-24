package com.vatoo.erick.shared

import kotlin.test.Test
import kotlin.test.assertEquals

class KeyboardHeightScaleTest {

    private val everyPercentage = (75..150 step 5).toList()

    @Test
    fun rangeIsSeventyFiveToOneHundredFiftyPercentWithDefaultOneHundred() {
        assertEquals(75, KeyboardHeightScale.percentage(KeyboardHeightScale.MIN))
        assertEquals(150, KeyboardHeightScale.percentage(KeyboardHeightScale.MAX))
        assertEquals(100, KeyboardHeightScale.percentage(KeyboardHeightScale.DEFAULT))
    }

    @Test
    fun everyStepKeepsItsValueAndShowsItsPercentage() {
        everyPercentage.forEach { percent ->
            val scale = percent / 100f
            assertEquals(scale, KeyboardHeightScale.normalize(scale))
            assertEquals(percent, KeyboardHeightScale.percentage(scale))
        }
    }

    @Test
    fun addingStepsFromTheMinimumReachesEveryPercentage() {
        val percentages = everyPercentage.indices.map { index ->
            KeyboardHeightScale.percentage(KeyboardHeightScale.MIN + index * KeyboardHeightScale.STEP)
        }

        assertEquals(everyPercentage, percentages)
    }

    @Test
    fun valueBetweenStepsRoundsToTheNearestStep() {
        assertEquals(1.1f, KeyboardHeightScale.normalize(1.08f))
        assertEquals(1.05f, KeyboardHeightScale.normalize(1.07f))
        assertEquals(110, KeyboardHeightScale.percentage(1.08f))
    }

    @Test
    fun valueOutsideTheRangeIsLimited() {
        assertEquals(KeyboardHeightScale.MIN, KeyboardHeightScale.normalize(0f))
        assertEquals(KeyboardHeightScale.MIN, KeyboardHeightScale.normalize(-3f))
        assertEquals(KeyboardHeightScale.MAX, KeyboardHeightScale.normalize(9f))
        assertEquals(KeyboardHeightScale.MIN, KeyboardHeightScale.normalize(Float.NEGATIVE_INFINITY))
        assertEquals(KeyboardHeightScale.MAX, KeyboardHeightScale.normalize(Float.POSITIVE_INFINITY))
    }

    @Test
    fun valueThatIsNotANumberFallsBackToTheDefault() {
        assertEquals(KeyboardHeightScale.DEFAULT, KeyboardHeightScale.normalize(Float.NaN))
        assertEquals(100, KeyboardHeightScale.percentage(Float.NaN))
    }

    @Test
    fun targetHeightScalesTheDefaultHeight() {
        assertEquals(210f, targetHeight(scale = 0.75f))
        assertEquals(420f, targetHeight(scale = 1.5f))
    }

    @Test
    fun targetHeightUsesTheNearestValidScale() {
        assertEquals(420f, targetHeight(scale = 9f))
        assertEquals(280f, targetHeight(scale = Float.NaN))
    }

    @Test
    fun defaultScaleKeepsTheDefaultHeightEvenAboveTheScreenLimit() {
        assertEquals(280f, targetHeight(scale = 1f))
        assertEquals(280f, targetHeight(scale = 1f, screenHeight = 390f))
    }

    @Test
    fun largerScaleStopsAtSixtyPercentOfTheScreen() {
        assertEquals(400f, targetHeight(scale = 1.5f, screenHeight = 667f), absoluteTolerance = 0.5f)
    }

    @Test
    fun largerScaleNeverGoesBelowTheDefaultHeight() {
        assertEquals(280f, targetHeight(scale = 1.05f, screenHeight = 390f))
        assertEquals(280f, targetHeight(scale = 1.5f, screenHeight = 390f))
    }

    @Test
    fun smallerScaleIgnoresTheScreenLimit() {
        assertEquals(252f, targetHeight(scale = 0.9f, screenHeight = 390f), absoluteTolerance = 0.01f)
    }

    private fun targetHeight(scale: Float, screenHeight: Float = 844f): Float =
        KeyboardHeightScale.targetHeight(defaultHeight = 280f, scale = scale, screenHeight = screenHeight)
}

package com.vatoo.erick

import com.vatoo.erick.shared.Direction
import com.vatoo.erick.shared.GamerPhraseGroup
import com.vatoo.erick.shared.GamerPhrases
import com.vatoo.erick.shared.KeyboardLanguage
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.tan
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GamerWheelGeometryTest {
    // N, NE, SE, S, SW, NW
    private val centers = listOf(240, 300, 0, 60, 120, 180)

    // Width and height: a phone, a phone at 75%, a phone in landscape, and a narrow, high area
    private val areas = listOf(1080f to 560f, 1080f to 380f, 2300f to 300f, 600f to 900f)

    private val longestPhrase = "W".repeat(GamerPhrases.MAX_LENGTH)
    private val phrases = KeyboardLanguage.entries.flatMap { language ->
        GamerPhraseGroup.entries.flatMap { GamerPhrases.defaults(language, it) }
    } + longestPhrase

    private fun fit(label: String, center: Int, width: Float, height: Float, inset: Float = 12f) =
        fitWheelLabel(label, center, width, height, inset, CENTER_RADIUS, LINE_HEIGHT) { it.length * LETTER_WIDTH }

    private fun degreesFrom(center: Int, x: Float, y: Float): Double {
        val degrees = atan2(y.toDouble(), x.toDouble()) * 180 / PI
        return abs((degrees - center + 540) % 360 - 180)
    }

    private fun areaOf(shape: List<WheelPoint>): Float = abs(
        shape.indices.sumOf { index ->
            val from = shape[index]
            val to = shape[(index + 1) % shape.size]
            (from.x * to.y - to.x * from.y).toDouble()
        }
    ).toFloat() / 2

    @Test
    fun theSixFieldsFillTheWholeArea() {
        for ((width, height) in areas) {
            val sum = centers.map { areaOf(wheelFieldShape(it, width, height, inset = 0f)) }.sum()
            assertEquals("$width x $height", width * height, sum, width * height * 0.001f)
        }
    }

    @Test
    fun aFieldStaysBetweenItsLinesAndInsideTheArea() {
        for ((width, height) in areas) for (center in centers) {
            val shape = wheelFieldShape(center, width, height, inset = 6f)
            assertTrue(shape.size >= 3)
            for ((x, y) in shape) {
                assertTrue(abs(x) <= width / 2 - 5.9f && abs(y) <= height / 2 - 5.9f)
                assertTrue("$center: $x, $y", degreesFrom(center, x, y) <= 30.1)
            }
        }
    }

    @Test
    fun everyLabelIsInsideItsFieldAndOutsideTheCenter() {
        for ((width, height) in areas) for (center in centers) for (phrase in phrases) {
            val name = "$phrase at $center in $width x $height"
            val label = fit(phrase, center, width, height)
            assertTrue(name, label.textSize > 0f)
            assertTrue(name, label.lines.maxOf { it.length } * LETTER_WIDTH * label.textSize <= label.width + 0.1f)
            assertTrue(name, label.lines.size * LINE_HEIGHT * label.textSize <= label.height + 0.1f)
            for (x in listOf(label.centerX - label.width / 2, label.centerX + label.width / 2)) {
                for (y in listOf(label.centerY - label.height / 2, label.centerY + label.height / 2)) {
                    assertTrue(name, abs(x) <= width / 2 - 11.9f && abs(y) <= height / 2 - 11.9f)
                    assertTrue(name, degreesFrom(center, x, y) <= 30.0)
                    assertTrue(name, hypot(x, y) >= CENTER_RADIUS)
                }
            }
        }
    }

    @Test
    fun aLabelIsAsLargeAsItsFieldAllows() {
        // In a wide, low area, the field N is a triangle with a right angle at the top
        val height = 300f
        val triangleHeight = height / 2
        val triangleWidth = triangleHeight / tan(PI / 6).toFloat()
        val largest = 1 / (3 * LETTER_WIDTH / triangleWidth + LINE_HEIGHT / triangleHeight)
        val label = fitWheelLabel("Yes", 240, 2300f, height, 0f, 0f, LINE_HEIGHT) { it.length * LETTER_WIDTH }
        assertEquals(largest, label.textSize, largest * 0.01f)
    }

    @Test
    fun aLabelBreaksOnlyAtASpaceAndOnlyWhenThatMakesItLarger() {
        assertEquals(listOf("Need", "healing"), fit("Need healing", 240, 1080f, 560f).lines)
        assertEquals(listOf("1 left"), fit("1 left", 240, 1080f, 560f).lines)
        assertEquals(listOf(longestPhrase), fit(longestPhrase, 240, 1080f, 560f).lines)
        for (center in centers) {
            assertEquals("Has brug for healing", fit("Has brug for healing", center, 1080f, 560f).lines.joinToString(" "))
        }
    }

    private fun fitPage(labels: List<String>, width: Float, height: Float) =
        fitWheelLabels(labels, centers, width, height, 12f, CENTER_RADIUS, LINE_HEIGHT) { it.length * LETTER_WIDTH }

    @Test
    fun noLabelIsMuchLargerThanTheSmallestOneOfItsPage() {
        for ((width, height) in areas) for (language in KeyboardLanguage.entries) for (group in GamerPhraseGroup.entries) {
            val labels = GamerPhrases.defaults(language, group) + "Back"
            val name = "$labels in $width x $height"
            val alone = labels.zip(centers) { label, center -> fit(label, center, width, height).textSize }
            val sizes = fitPage(labels, width, height).map { it.textSize }
            assertEquals(name, alone.min(), sizes.min(), alone.min() * 0.001f)
            assertTrue(name, sizes.max() <= sizes.min() * 1.3f + 0.01f)
            // A label is only smaller than it could be because of the limit
            sizes.zip(alone) { size, free ->
                assertEquals(name, minOf(free, alone.min() * 1.3f), size, free * 0.001f)
            }
        }
    }

    @Test
    fun aLimitedLabelStaysInItsFieldAndUsesOneLineWhenItCan() {
        for ((width, height) in areas) {
            val labels = List(5) { longestPhrase } + "All clear"
            val limited = fitPage(labels, width, height).last()
            assertEquals(listOf("All clear"), limited.lines)
            for (x in listOf(limited.centerX - limited.width / 2, limited.centerX + limited.width / 2)) {
                for (y in listOf(limited.centerY - limited.height / 2, limited.centerY + limited.height / 2)) {
                    assertTrue(abs(x) <= width / 2 - 11.9f && degreesFrom(centers.last(), x, y) <= 30.0)
                }
            }
        }
    }

    @Test
    fun aPageWithoutRoomGivesNoText() {
        assertTrue(fitPage(List(6) { "Yes" }, 0f, 0f).all { it.textSize == 0f })
    }

    @Test
    fun aPointBelongsToTheFieldOfItsRealAngle() {
        assertEquals(Direction.N, wheelDirectionAt(-10f, -200f, CENTER_RADIUS))
        assertEquals(Direction.NE, wheelDirectionAt(10f, -200f, CENTER_RADIUS))
        assertEquals(Direction.SE, wheelDirectionAt(500f, -100f, CENTER_RADIUS))
        assertEquals(Direction.SE, wheelDirectionAt(500f, 100f, CENTER_RADIUS))
        assertEquals(Direction.S, wheelDirectionAt(10f, 200f, CENTER_RADIUS))
        assertEquals(Direction.SW, wheelDirectionAt(-10f, 200f, CENTER_RADIUS))
        assertEquals(Direction.NW, wheelDirectionAt(-500f, 100f, CENTER_RADIUS))
        assertNull(wheelDirectionAt(0f, CENTER_RADIUS, CENTER_RADIUS))
    }

    private companion object {
        // 40 dp on a phone with density 3, as the areas
        const val CENTER_RADIUS = 120f
        const val LETTER_WIDTH = 0.55f
        const val LINE_HEIGHT = 1.17f
    }
}

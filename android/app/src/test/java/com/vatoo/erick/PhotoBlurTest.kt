package com.vatoo.erick

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.sqrt

class PhotoBlurTest {

    @Test
    fun noBlurKeepsEveryPixel() {
        val pixels = intArrayOf(gray(0), gray(80), gray(160), gray(255))

        assertArrayEquals(pixels, blurred(pixels, width = 2, height = 2, sigma = 0f))
    }

    @Test
    fun oneColorStaysTheSameUpToTheEdges() {
        val color = 0xFF12AB9C.toInt()

        assertTrue(blurred(IntArray(30 * 20) { color }, width = 30, height = 20, sigma = 20f).all { it == color })
    }

    @Test
    fun aDotSpreadsAsAGaussianBlurInBothDirections() {
        val width = 201
        val height = 151
        val centerX = 100
        val centerY = 75
        // A column of light blurs along x only, and a row of light along y only
        val column = blurred(IntArray(width * height) { if (it % width == centerX) WHITE else BLACK }, width, height, 10f)
        val row = blurred(IntArray(width * height) { if (it / width == centerY) WHITE else BLACK }, width, height, 10f)

        assertEquals(10f, spread(List(width) { x -> column[centerY * width + x] and 0xFF }), 1f)
        assertEquals(10f, spread(List(height) { y -> row[y * width + centerX] and 0xFF }), 1f)
    }

    @Test
    fun eachColorChannelBlursOnItsOwn() {
        val width = 40
        val pixels = IntArray(width * 4) { if (it % width < 20) 0xFFFF0000.toInt() else 0xFF0000FF.toInt() }

        val result = blurred(pixels, width, height = 4, sigma = 3f)

        assertEquals(0xFFFF0000.toInt(), result[0])
        assertEquals(0xFF0000FF.toInt(), result[width - 1])
        assertTrue(result.all { it ushr 24 == 0xFF && it shr 8 and 0xFF == 0 })
        val edge = result[20]
        assertEquals(255f, ((edge shr 16 and 0xFF) + (edge and 0xFF)).toFloat(), 3f)
    }

    @Test
    fun blurLargerThanThePhotoStillWorks() {
        assertEquals(3 * 2, blurred(IntArray(3 * 2) { gray(it * 40) }, width = 3, height = 2, sigma = 20f).size)
    }

    private fun blurred(pixels: IntArray, width: Int, height: Int, sigma: Float): IntArray =
        pixels.copyOf().also { blurPhoto(it, width, height, sigma) }

    /** The standard deviation of the light around its center. */
    private fun spread(light: List<Int>): Float {
        val total = light.sum().toFloat()
        val center = light.withIndex().sumOf { (index, value) -> (index * value).toDouble() } / total
        return sqrt(light.withIndex().sumOf { (index, value) -> (index - center) * (index - center) * value } / total).toFloat()
    }

    private fun gray(value: Int): Int = 0xFF shl 24 or (value shl 16) or (value shl 8) or value

    private companion object {
        const val WHITE = -1
        const val BLACK = 0xFF shl 24
    }
}

package com.vatoo.erick

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class KeyboardFitTest {

    @Test
    fun textKeepsItsSizeAtNormalOrSmallerSystemText() {
        assertEquals(20f, textSizeInBox(20f, 20f, 22f, 27f, 32f, 32f), 0f)
        assertEquals(17f, textSizeInBox(20f, 17f, 22f, 27f, 32f, 32f), 0f)
    }

    @Test
    fun largerSystemTextGrowsOnlyAsFarAsTheBoxAllows() {
        // The width is the limit, then the height
        assertEquals(15f, textSizeInBox(12f, 24f, 24f, 16f, 30f, 32f), 0.001f)
        assertEquals(21f, textSizeInBox(15f, 30f, 10f, 20f, Float.MAX_VALUE, 28f), 0.001f)
        // Room for all of it
        assertEquals(18f, textSizeInBox(12f, 18f, 10f, 16f, 32f, 32f), 0.001f)
    }

    @Test
    fun onlyASizeFromTheXmlIsRoundedToWholePixels() {
        // 15 sp at a density of 2.625
        assertEquals(39f, textPixels(39.375f, fromXml = true), 0f)
        assertEquals(32f, textPixels(31.5f, fromXml = true), 0f)
        assertEquals(52.5f, textPixels(52.5f, fromXml = false), 0f)
    }

    @Test
    fun onlyALightKeyboardAsksForDarkSystemIcons() {
        assertTrue(hasLightNavigationBar(isDarkMode = false, sdk = 26))
        assertFalse(hasLightNavigationBar(isDarkMode = true, sdk = 36))
        // Android 7 has only white icons
        assertFalse(hasLightNavigationBar(isDarkMode = false, sdk = 25))
    }
}

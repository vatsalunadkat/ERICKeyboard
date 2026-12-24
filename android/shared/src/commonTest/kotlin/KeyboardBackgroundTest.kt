package com.vatoo.erick.shared

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class KeyboardBackgroundTest {

    @Test
    fun overlayGoesFromZeroToEightyPercentAndStartsAtForty() {
        assertEquals(0, KeyboardBackground.overlayPercent(0))
        assertEquals(80, KeyboardBackground.overlayPercent(80))
        assertEquals(40, KeyboardBackground.overlayPercent(null))
        assertEquals(40, KeyboardBackground.DEFAULT_OVERLAY_PERCENT)
    }

    @Test
    fun overlayOutsideTheRangeIsLimited() {
        assertEquals(0, KeyboardBackground.overlayPercent(-1))
        assertEquals(80, KeyboardBackground.overlayPercent(81))
        assertEquals(0, KeyboardBackground.overlayPercent(Int.MIN_VALUE))
        assertEquals(80, KeyboardBackground.overlayPercent(Int.MAX_VALUE))
    }

    @Test
    fun everyStepOfTheOverlaySliderIsAValidOverlay() {
        val range = KeyboardBackground.MIN_OVERLAY_PERCENT..KeyboardBackground.MAX_OVERLAY_PERCENT
        val steps = range step KeyboardBackground.OVERLAY_STEP_PERCENT

        assertEquals(KeyboardBackground.MAX_OVERLAY_PERCENT, steps.last)
        assertTrue(KeyboardBackground.DEFAULT_OVERLAY_PERCENT in steps)
        steps.forEach { assertEquals(it, KeyboardBackground.overlayPercent(it)) }
    }

    @Test
    fun blurGoesFromZeroToTwentyAndStartsAtZero() {
        assertEquals(0, KeyboardBackground.blur(0))
        assertEquals(20, KeyboardBackground.blur(20))
        assertEquals(0, KeyboardBackground.blur(null))
        assertEquals(0, KeyboardBackground.DEFAULT_BLUR)
    }

    @Test
    fun blurOutsideTheRangeIsLimited() {
        assertEquals(0, KeyboardBackground.blur(-5))
        assertEquals(20, KeyboardBackground.blur(21))
    }

    @Test
    fun knownOverlayStylesStayAsTheyAre() {
        listOf("auto", "dark", "light").forEach { assertEquals(it, KeyboardBackground.overlayStyle(it)) }
    }

    @Test
    fun unknownOrMissingOverlayStyleIsAuto() {
        assertEquals("auto", KeyboardBackground.overlayStyle(null))
        assertEquals("auto", KeyboardBackground.overlayStyle(""))
        assertEquals("auto", KeyboardBackground.overlayStyle("DARK"))
        assertEquals("auto", KeyboardBackground.overlayStyle("sepia"))
    }

    @Test
    fun autoOverlayHasTheBrightnessOfTheTheme() {
        assertTrue(KeyboardBackground.isOverlayDark(style = "auto", isDarkTheme = true))
        assertFalse(KeyboardBackground.isOverlayDark(style = "auto", isDarkTheme = false))
    }

    @Test
    fun unknownOverlayStyleFollowsTheTheme() {
        assertTrue(KeyboardBackground.isOverlayDark(style = "sepia", isDarkTheme = true))
        assertFalse(KeyboardBackground.isOverlayDark(style = null, isDarkTheme = false))
    }

    @Test
    fun chosenOverlayStyleIgnoresTheTheme() {
        listOf(true, false).forEach { isDarkTheme ->
            assertTrue(KeyboardBackground.isOverlayDark(style = "dark", isDarkTheme = isDarkTheme))
            assertFalse(KeyboardBackground.isOverlayDark(style = "light", isDarkTheme = isDarkTheme))
        }
    }

    @Test
    fun textIsHardToReadBelowTwentyPercentOverlay() {
        assertTrue(KeyboardBackground.isHardToRead(0))
        assertTrue(KeyboardBackground.isHardToRead(19))
        assertFalse(KeyboardBackground.isHardToRead(20))
        assertFalse(KeyboardBackground.isHardToRead(KeyboardBackground.DEFAULT_OVERLAY_PERCENT))
    }

    @Test
    fun storedPhotoHasAShortSideOf1080OrLess() {
        assertEquals(PhotoSize(1440, 1080), KeyboardBackground.storedSize(4032, 3024))
        assertEquals(PhotoSize(1080, 1440), KeyboardBackground.storedSize(3024, 4032))
        assertEquals(PhotoSize(1080, 1080), KeyboardBackground.storedSize(5000, 5000))
    }

    @Test
    fun storedPhotoHasALongSideOf2160OrLess() {
        assertEquals(PhotoSize(2160, 540), KeyboardBackground.storedSize(8000, 2000))
        assertEquals(PhotoSize(540, 2160), KeyboardBackground.storedSize(2000, 8000))
        assertEquals(PhotoSize(2160, 1080), KeyboardBackground.storedSize(4320, 2160))
    }

    @Test
    fun smallPhotoIsNeverMadeLarger() {
        assertEquals(PhotoSize(640, 480), KeyboardBackground.storedSize(640, 480))
        assertEquals(PhotoSize(1080, 2160), KeyboardBackground.storedSize(1080, 2160))
        assertEquals(PhotoSize(1, 1), KeyboardBackground.storedSize(1, 1))
    }

    @Test
    fun storedPhotoAlwaysHasAPixelInEachDirection() {
        assertEquals(PhotoSize(2160, 1), KeyboardBackground.storedSize(50_000, 1))
    }

    @Test
    fun blurOfTheStoredPhotoFollowsItsShortSide() {
        assertEquals(20f, KeyboardBackground.blurSigma(blur = 20, size = PhotoSize(1440, 1080)))
        assertEquals(10f, KeyboardBackground.blurSigma(blur = 20, size = PhotoSize(540, 2160)))
        assertEquals(0f, KeyboardBackground.blurSigma(blur = 0, size = PhotoSize(1440, 1080)))
    }
}

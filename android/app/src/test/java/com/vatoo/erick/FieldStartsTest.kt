package com.vatoo.erick

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FieldStartsTest {
    private val portrait = 1
    private val landscape = 2
    private val starts = FieldStarts(portrait)

    private fun isNew(
        nowMs: Long,
        fieldId: Int = 7,
        packageName: String = "com.example",
        hasEditor: Boolean = true,
        restarting: Boolean = false,
    ) = starts.isNewField(packageName, fieldId, hasEditor, restarting, nowMs)

    /** Android restarts the old field itself, before the app builds its screen again. */
    private fun rotate(orientation: Int, nowMs: Long) {
        starts.onOrientation(orientation, nowMs)
        assertFalse(isNew(nowMs, restarting = true))
    }

    @Test
    fun theSameFieldAfterEachRotationIsNotNew() {
        assertTrue(isNew(nowMs = 0))
        rotate(landscape, nowMs = 10_000)
        assertFalse(isNew(nowMs = 13_000))
        rotate(portrait, nowMs = 20_000)
        assertFalse(isNew(nowMs = 20_500))
    }

    @Test
    fun anotherFieldAfterARotationIsNew() {
        for ((fieldId, packageName) in listOf(8 to "com.example", 7 to "com.other")) {
            isNew(nowMs = 0)
            starts.onOrientation(if (fieldId == 8) landscape else portrait, nowMs = 10_000)
            assertTrue(isNew(nowMs = 10_500, fieldId = fieldId, packageName = packageName))
            // It took the place of the field from before the rotation
            assertTrue(isNew(nowMs = 10_600))
        }
    }

    @Test
    fun aFieldThatStartsLongAfterTheRotationIsNew() {
        isNew(nowMs = 0)
        rotate(landscape, nowMs = 10_000)
        assertTrue(isNew(nowMs = 13_001))
    }

    @Test
    fun onlyTheFirstFieldAfterTheRotationIsTheSame() {
        isNew(nowMs = 0)
        rotate(landscape, nowMs = 10_000)
        assertFalse(isNew(nowMs = 10_500))
        // Two fields of a list can have the same id
        assertTrue(isNew(nowMs = 11_000))
    }

    @Test
    fun withoutARotationEachStartIsNew() {
        assertTrue(isNew(nowMs = 0))
        // Another change of the configuration, such as the dark theme
        starts.onOrientation(portrait, nowMs = 1_000)
        assertTrue(isNew(nowMs = 1_500))
    }

    @Test
    fun aStartWithoutAnEditorBetweenDoesNotEndTheRotation() {
        isNew(nowMs = 0)
        rotate(landscape, nowMs = 10_000)
        assertFalse(isNew(nowMs = 10_200, fieldId = 0, hasEditor = false))
        assertFalse(isNew(nowMs = 10_500))
        // Without a rotation, it is the end of the field
        assertTrue(isNew(nowMs = 11_000, fieldId = 0, hasEditor = false))
    }

    @Test
    fun aRestartedFieldIsTheOneThatTheRotationKeeps() {
        isNew(nowMs = 0)
        assertFalse(isNew(nowMs = 1_000, fieldId = 8, restarting = true))
        starts.onOrientation(landscape, nowMs = 10_000)
        assertFalse(isNew(nowMs = 10_500, fieldId = 8))
    }

    @Test
    fun theFirstFieldAfterARotationWithoutAFieldIsNew() {
        starts.onOrientation(landscape, nowMs = 0)
        assertTrue(isNew(nowMs = 500))
    }
}

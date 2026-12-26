package com.vatoo.erick.shared

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class LessonSettingsTest {

    private val users = PracticeLessonSetup(sixSectionDial = false, layoutType = "efficiency", inputMode = "confirm")
    private val lessonA = PracticeLessonSetup(sixSectionDial = true, layoutType = "logical", inputMode = "instant")
    private val lessonB = PracticeLessonSetup(sixSectionDial = false, layoutType = "logical", inputMode = "assisted")

    /** Stores what the shared code returns, like the platforms do. */
    private class Store(var settings: PracticeLessonSetup) {
        var stored: String? = null

        fun write(update: LessonSettingsUpdate?) {
            if (update == null) return
            settings = update.settings
            stored = update.stored
        }

        fun start(id: String, setup: PracticeLessonSetup, pause: LessonPause? = null) =
            write(LessonSettings.start(id, setup, settings, stored, pause))
        fun apply(id: String, setup: PracticeLessonSetup) = write(LessonSettings.apply(id, setup, settings, stored))
        fun end(id: String) = write(LessonSettings.end(id, settings, stored))
        fun keep(id: String) = write(LessonSettings.keep(id, settings, stored))
        fun restore() = write(LessonSettings.restore(settings, stored))
        fun canKeep(id: String) = LessonSettings.canKeep(id, stored)

        /** The screen of the lesson stops, and remembers the result until it comes back. */
        fun stop(id: String, setup: PracticeLessonSetup): LessonPause =
            LessonSettings.pause(id, setup, settings, stored).also { end(id) }
    }

    @Test
    fun aLessonUsesItsSettingsAndGivesTheUsersBack() {
        val store = Store(users)

        store.start("a", lessonA)
        assertEquals(lessonA, store.settings)

        store.end("a")
        assertEquals(users, store.settings)
        assertNull(store.stored)
    }

    @Test
    fun theLessonSettingsComeBackWhenTheUserReturns() {
        val store = Store(users)

        repeat(2) {
            store.start("a", lessonA)
            assertEquals(lessonA, store.settings)
            store.end("a")
            assertEquals(users, store.settings)
        }
    }

    @Test
    fun aSettingThatTheUserChangesDuringTheLessonStays() {
        val store = Store(users)
        store.start("a", lessonA)

        store.settings = store.settings.copy(inputMode = "assisted")
        store.end("a")

        assertEquals(users.copy(inputMode = "assisted"), store.settings)
    }

    @Test
    fun aSettingThatTheUserChangesWhileTheScreenIsStoppedStays() {
        val store = Store(users)
        store.start("a", lessonA)
        val pause = store.stop("a", lessonA)
        assertEquals(users, store.settings)

        store.settings = store.settings.copy(inputMode = "assisted")
        store.start("a", lessonA, pause)
        assertEquals(lessonA.copy(inputMode = "assisted"), store.settings)

        store.end("a")
        assertEquals(users.copy(inputMode = "assisted"), store.settings)
        assertNull(store.stored)
    }

    @Test
    fun aChangeToTheValueOfTheLessonStaysToo() {
        val store = Store(users)
        store.start("a", lessonA)
        val pause = store.stop("a", lessonA)

        store.settings = store.settings.copy(layoutType = lessonA.layoutType)
        store.start("a", lessonA, pause)
        assertEquals(lessonA, store.settings)

        store.end("a")
        assertEquals(users.copy(layoutType = lessonA.layoutType), store.settings)
    }

    @Test
    fun withoutAChangeTheLessonComesBackAsItWas() {
        val store = Store(users)
        store.start("a", lessonA)

        store.start("a", lessonA, store.stop("a", lessonA))
        assertEquals(lessonA, store.settings)

        store.end("a")
        assertEquals(users, store.settings)
    }

    /** The first change is made in the settings of the keyboard, and the second one behind the gear. */
    @Test
    fun aChangeStaysWhenTheScreenStopsMoreThanOnce() {
        val store = Store(users)
        store.start("a", lessonA)
        store.settings = store.settings.copy(inputMode = "assisted")

        store.start("a", lessonA, store.stop("a", lessonA))
        assertEquals(lessonA.copy(inputMode = "assisted"), store.settings)

        val pause = store.stop("a", lessonA)
        store.settings = store.settings.copy(layoutType = "custom")
        store.start("a", lessonA, pause)
        assertEquals(PracticeLessonSetup(sixSectionDial = true, layoutType = "custom", inputMode = "assisted"), store.settings)

        store.start("a", lessonA, store.stop("a", lessonA))
        assertEquals(PracticeLessonSetup(sixSectionDial = true, layoutType = "custom", inputMode = "assisted"), store.settings)

        store.end("a")
        assertEquals(PracticeLessonSetup(sixSectionDial = false, layoutType = "custom", inputMode = "assisted"), store.settings)
    }

    @Test
    fun aChangeAfterKeepingTheSettingsStays() {
        val store = Store(users)
        store.start("a", lessonA)
        store.keep("a")
        val pause = store.stop("a", lessonA)

        store.settings = store.settings.copy(sixSectionDial = false)
        store.start("a", lessonA, pause)

        assertEquals(lessonA.copy(sixSectionDial = false), store.settings)
    }

    /** iOS shows the next lesson before the first one stops, and the first one again before the next one stops. */
    @Test
    fun theSettingsOfTheNextLessonAreNoChangeOfTheUser() {
        val store = Store(users)
        store.start("a", lessonA)
        store.start("b", lessonB)
        val pause = store.stop("a", lessonA)
        assertEquals(lessonB, store.settings)

        store.start("a", lessonA, pause)
        store.end("b")
        assertEquals(lessonA, store.settings)

        store.end("a")
        assertEquals(users, store.settings)
    }

    /** iOS does this: each of the two steps can be the last one before the system stops the app. */
    @Test
    fun theNextLessonCanStartAfterARestore() {
        val store = Store(users)
        store.start("a", lessonA)

        store.restore()
        assertEquals(users, store.settings)
        store.start("b", lessonB)
        store.end("a")
        assertEquals(lessonB, store.settings)

        store.end("b")
        assertEquals(users, store.settings)
    }

    @Test
    fun aSecondStartOfTheOpenLessonChangesNothing() {
        val store = Store(users)
        store.start("a", lessonA)
        store.settings = store.settings.copy(inputMode = "assisted")

        assertNull(LessonSettings.start("a", lessonA, store.settings, store.stored))
    }

    @Test
    fun applyingTheSettingsAgainKeepsTheChangeForAfterTheLesson() {
        val store = Store(users)
        store.start("a", lessonA)
        store.settings = store.settings.copy(inputMode = "assisted")

        store.apply("a", lessonA)
        assertEquals(lessonA, store.settings)

        store.end("a")
        assertEquals(users.copy(inputMode = "assisted"), store.settings)
    }

    @Test
    fun theNextLessonDoesNotTakeTheSettingsOfTheFirstForTheUsers() {
        // Android ends the first lesson before the next one starts, and iOS after it
        for (endsFirst in listOf(true, false)) {
            val store = Store(users)
            store.start("a", lessonA)

            if (endsFirst) store.end("a")
            store.start("b", lessonB)
            if (!endsFirst) store.end("a")
            assertEquals(lessonB, store.settings)

            store.end("b")
            assertEquals(users, store.settings)
            assertNull(store.stored)
        }
    }

    @Test
    fun aChangeInTheFirstLessonStaysAfterTheNextLesson() {
        val store = Store(users)
        store.start("a", lessonA)
        store.settings = store.settings.copy(layoutType = "custom")

        store.start("b", lessonB)
        store.end("b")

        assertEquals(users.copy(layoutType = "custom"), store.settings)
    }

    @Test
    fun keptSettingsAreTheUsersOwn() {
        val store = Store(users)
        store.start("a", lessonA)
        assertTrue(store.canKeep("a"))

        store.keep("a")
        assertEquals(lessonA, store.settings)
        assertNull(store.stored)
        assertFalse(store.canKeep("a"))

        store.end("a")
        assertEquals(lessonA, store.settings)

        store.start("b", lessonB)
        store.end("b")
        assertEquals(lessonA, store.settings)
    }

    @Test
    fun thereIsNothingToKeepWhenTheUserAlreadyHasTheSettings() {
        val store = Store(lessonA)
        store.start("a", lessonA)

        assertFalse(store.canKeep("a"))
        assertFalse(store.canKeep("b"))
    }

    @Test
    fun theNextStartOfTheAppGivesTheSettingsBack() {
        val store = Store(users)
        store.start("a", lessonA)

        store.restore()
        assertEquals(users, store.settings)
        assertNull(store.stored)

        assertNull(LessonSettings.restore(store.settings, store.stored))
    }

    /** iOS writes the settings one by one, so the system can stop the app between two of them. */
    @Test
    fun aRestoreFinishesWhatAnEarlierOneStarted() {
        val store = Store(users)
        store.start("a", lessonA)
        store.settings = lessonA.copy(sixSectionDial = users.sixSectionDial)

        store.restore()

        assertEquals(users, store.settings)
    }

    @Test
    fun aStoredTextThatCannotBeReadIsRemovedAndChangesNoSetting() {
        for (broken in listOf("", "a", "a;true;logical", "a;x;logical;instant;false;efficiency;confirm")) {
            assertEquals(LessonSettingsUpdate(users, null), LessonSettings.restore(users, broken))
            assertFalse(LessonSettings.canKeep("a", broken))

            val store = Store(users).apply { stored = broken }
            store.start("a", lessonA)
            store.end("a")
            assertEquals(users, store.settings)
        }
    }
}

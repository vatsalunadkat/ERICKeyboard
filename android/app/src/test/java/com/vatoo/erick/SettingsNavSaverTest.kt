package com.vatoo.erick

import androidx.compose.runtime.saveable.SaverScope
import com.vatoo.erick.shared.CustomLayoutManager
import com.vatoo.erick.shared.CustomLayoutStorage
import com.vatoo.erick.shared.KeyboardLanguage
import com.vatoo.erick.shared.Direction
import org.junit.Assert.assertEquals
import org.junit.Test

class SettingsNavSaverTest {
    private object NoStorage : CustomLayoutStorage {
        override fun loadAllLayoutsJson() = ""
        override fun saveAllLayoutsJson(json: String) = Unit
    }

    private fun afterRotation(screen: SettingsNav): SettingsNav? {
        val scope = object : SaverScope {
            override fun canBeSaved(value: Any) = true
        }
        val saved = with(settingsNavSaver) { scope.save(screen) }
        return settingsNavSaver.restore(saved!!)
    }

    @Test
    fun theLayoutEditorStaysOpenWithItsEdits() {
        val layout = CustomLayoutManager(NoStorage).createBlank("Mine", language = KeyboardLanguage.ENGLISH)
        // Edits that ERICK does not save yet: an empty place, a space, an emoji and a double character
        val edited = layout.copy(
            name = " \"Mine\" ",
            normalChordMap = layout.normalChordMap + (Direction.N to listOf("", " ", "\uD83D\uDE00", "a", "a", ",", "]", "\\"))
        )

        assertEquals(SettingsNav.CustomLayoutEditor(edited), afterRotation(SettingsNav.CustomLayoutEditor(edited)))
    }

    @Test
    fun theOtherScreensDoAsBefore() {
        assertEquals(SettingsNav.LearnedWords, afterRotation(SettingsNav.LearnedWords))
        assertEquals(SettingsNav.TextAndDialSize, afterRotation(SettingsNav.TextAndDialSize))
        assertEquals(SettingsNav.CustomPaletteEditor, afterRotation(SettingsNav.CustomPaletteEditor))
        assertEquals(SettingsNav.Main, afterRotation(SettingsNav.Main))
        assertEquals(SettingsNav.Main, afterRotation(SettingsNav.CustomLayoutList))
    }
}

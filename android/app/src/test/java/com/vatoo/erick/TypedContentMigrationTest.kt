package com.vatoo.erick

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.preferencesOf
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class TypedContentMigrationTest {

    @get:Rule
    val folder = TemporaryFolder()

    private val otherSetting = booleanPreferencesKey("dark_theme")
    private val settings by lazy { PreferenceDataStoreFactory.create { folder.root.resolve("settings.preferences_pb") } }

    @Test
    fun theBlockedWordsAndTheRecentEmojisMoveOutOfTheSettings() = runBlocking {
        settings.edit {
            it[BLOCKED_WORDS_KEY] = setOf("hello")
            it[RECENT_EMOJIS_KEY] = "[\"x\"]"
            it[otherSetting] = true
        }
        val typedContent = PreferenceDataStoreFactory.create(migrations = listOf(TypedContentMigration(settings))) {
            folder.root.resolve("typed_content.preferences_pb")
        }

        assertEquals(
            preferencesOf(BLOCKED_WORDS_KEY to setOf("hello"), RECENT_EMOJIS_KEY to "[\"x\"]"),
            typedContent.data.first()
        )
        assertEquals(preferencesOf(otherSetting to true), settings.data.first())
        assertFalse(TypedContentMigration(settings).shouldMigrate(typedContent.data.first()))
    }

    @Test
    fun wordsFromAnOldBackupJoinTheNewOnes() = runBlocking {
        settings.edit {
            it[BLOCKED_WORDS_KEY] = setOf("old")
            it[RECENT_EMOJIS_KEY] = "[\"old\"]"
        }
        val current = preferencesOf(BLOCKED_WORDS_KEY to setOf("new"), RECENT_EMOJIS_KEY to "[\"new\"]")
        val migration = TypedContentMigration(settings)

        assertTrue(migration.shouldMigrate(current))
        assertEquals(
            preferencesOf(BLOCKED_WORDS_KEY to setOf("new", "old"), RECENT_EMOJIS_KEY to "[\"new\"]"),
            migration.migrate(current)
        )
    }
}

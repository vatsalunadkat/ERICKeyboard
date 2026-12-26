package com.vatoo.erick

import android.content.Context
import androidx.datastore.core.DataMigration
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first

internal val RECENT_EMOJIS_KEY = stringPreferencesKey("recent_emojis")
internal val BLOCKED_WORDS_KEY = stringSetPreferencesKey("blocked_words")

/**
 * The blocked words and the recent emojis. They have a file of their own, because a cloud backup must not hold them:
 * the backup rules in `res/xml` leave out this file and that of [PredictionProfileStore] by their names.
 */
internal val Context.typedContentStore: DataStore<Preferences> by preferencesDataStore(
    name = "typed_content",
    produceMigrations = { context -> listOf(TypedContentMigration(context.dataStore)) },
)

/** Takes both out of [settings], where ERICK kept them before. An old backup can also bring them back there. */
internal class TypedContentMigration(private val settings: DataStore<Preferences>) : DataMigration<Preferences> {
    override suspend fun shouldMigrate(currentData: Preferences): Boolean {
        val old = settings.data.first()
        return RECENT_EMOJIS_KEY in old || BLOCKED_WORDS_KEY in old
    }

    override suspend fun migrate(currentData: Preferences): Preferences {
        val old = settings.data.first()
        return currentData.toMutablePreferences().apply {
            old[BLOCKED_WORDS_KEY]?.let { this[BLOCKED_WORDS_KEY] = this[BLOCKED_WORDS_KEY].orEmpty() + it }
            if (RECENT_EMOJIS_KEY !in this) old[RECENT_EMOJIS_KEY]?.let { this[RECENT_EMOJIS_KEY] = it }
        }
    }

    override suspend fun cleanUp() {
        settings.edit {
            it.remove(RECENT_EMOJIS_KEY)
            it.remove(BLOCKED_WORDS_KEY)
        }
    }
}

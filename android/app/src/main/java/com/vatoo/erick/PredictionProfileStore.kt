package com.vatoo.erick

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.conflate

/**
 * The stored text with the learned words of all languages. The keyboard and the Learned Words screen both change it.
 * Load, change and save it on the main thread without a pause between, so that neither loses a change of the other.
 */
class PredictionProfileStore(context: Context) {
    private val preferences = context.getSharedPreferences("prediction_profile", Context.MODE_PRIVATE)

    /** The stored text now, and again after each change. */
    val changes: Flow<String> = preferences.storedTextChanges(::load)

    fun load(): String = preferences.getString(PROFILE_KEY, "") ?: ""

    fun save(profile: String) {
        preferences.edit().putString(PROFILE_KEY, profile).apply()
    }

    private companion object {
        const val PROFILE_KEY = "serialized_prediction_profile"
    }
}

/** What [load] reads now, and again after each change of these preferences. */
internal fun SharedPreferences.storedTextChanges(load: () -> String): Flow<String> = callbackFlow {
    val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ -> trySend(load()) }
    registerOnSharedPreferenceChangeListener(listener)
    trySend(load())
    awaitClose { unregisterOnSharedPreferenceChangeListener(listener) }
}.conflate()

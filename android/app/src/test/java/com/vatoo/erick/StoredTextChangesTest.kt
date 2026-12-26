package com.vatoo.erick

import android.content.SharedPreferences
import android.content.SharedPreferences.OnSharedPreferenceChangeListener
import java.lang.reflect.Proxy
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StoredTextChangesTest {
    private val listeners = mutableListOf<OnSharedPreferenceChangeListener>()
    private var stored = "first"
    private val preferences = Proxy.newProxyInstance(
        javaClass.classLoader, arrayOf(SharedPreferences::class.java),
    ) { _, method, arguments ->
        val listener = arguments[0] as OnSharedPreferenceChangeListener
        when (method.name) {
            "registerOnSharedPreferenceChangeListener" -> listeners += listener
            "unregisterOnSharedPreferenceChangeListener" -> listeners -= listener
            else -> error(method.name)
        }
        null
    } as SharedPreferences

    @Test
    fun theStoredTextComesAtTheStartAndAfterEachChange() = runBlocking {
        val seen = mutableListOf<String>()
        val job = launch(Dispatchers.Unconfined) { preferences.storedTextChanges { stored }.collect { seen += it } }

        stored = "second"
        listeners.toList().forEach { it.onSharedPreferenceChanged(preferences, "key") }
        job.cancel()
        job.join()

        assertEquals(listOf("first", "second"), seen)
        assertTrue(listeners.isEmpty())
    }
}

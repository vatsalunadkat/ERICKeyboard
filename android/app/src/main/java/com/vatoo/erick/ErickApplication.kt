package com.vatoo.erick

import android.app.Application
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class ErickApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // No lesson is open yet: if the system stopped the app during one, its settings are still on the keyboard
        lessonSettingsScope.launch { PreferencesManager(this@ErickApplication).restoreLessonSettings() }
    }

    companion object {
        /** Lives as long as the app, so a write finishes after its screen is gone. The main thread keeps the writes in order. */
        val lessonSettingsScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    }
}

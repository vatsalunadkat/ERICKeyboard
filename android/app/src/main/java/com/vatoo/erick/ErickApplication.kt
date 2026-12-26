package com.vatoo.erick

import android.app.Application
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.UserManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class ErickApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        val users = getSystemService(UserManager::class.java)
        // The keyboard can start the app before the first unlock. The settings cannot be read then: DataStore would
        // take them for empty, and give that to each reader until the next change.
        if (!users.isUserUnlocked) {
            registerReceiver(object : BroadcastReceiver() {
                override fun onReceive(context: Context, intent: Intent) {
                    unregisterReceiver(this)
                    restoreLessonSettings()
                }
            }, IntentFilter(Intent.ACTION_USER_UNLOCKED))
        }
        // Asked again, because the unlock can happen before the receiver is there. A second restore changes nothing.
        if (users.isUserUnlocked) restoreLessonSettings()
    }

    /** No lesson is open yet: if the system stopped the app during one, its settings are still on the keyboard. */
    private fun restoreLessonSettings() {
        lessonSettingsScope.launch { PreferencesManager(this@ErickApplication).restoreLessonSettings() }
    }

    companion object {
        /** Lives as long as the app, so a write finishes after its screen is gone. The main thread keeps the writes in order. */
        val lessonSettingsScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    }
}

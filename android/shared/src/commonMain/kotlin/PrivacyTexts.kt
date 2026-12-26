package com.vatoo.erick.shared

/** What both apps and the iOS keyboard say about privacy, in English: the keys of [ErickAppTranslations]. */
object PrivacyTexts {
    const val NOT_SENT = "ERICK does not send what you type to anybody."
    const val STORED = "On your device, ERICK stores your settings, your background image, and the words that it learns."
    // The iOS keyboard has settings of its own, without the learned words
    const val LEARNED_WORDS = "You can see and delete the learned words in the settings of the ERICK app."
    const val SOURCE_CODE = "Everyone can read the source code of ERICK on GitHub."

    /** The backup rules of the Android app. */
    const val ANDROID_BACKUP = "The cloud backup does not contain the learned words, the blocked words, or the recent " +
        "emojis. From Android 9 on, a direct transfer to a new device takes them along."

    /** These are in the App Group settings, which a backup contains. */
    const val IOS_BACKUP =
        "A backup of your iPhone or iPad, also in iCloud, contains the learned words, the blocked words, and the recent emojis."

    val android = listOf(NOT_SENT, STORED, LEARNED_WORDS, ANDROID_BACKUP, SOURCE_CODE)
    val ios = listOf(NOT_SENT, STORED, LEARNED_WORDS, IOS_BACKUP, SOURCE_CODE)
}

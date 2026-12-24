package com.vatoo.erick

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.vatoo.erick.shared.HapticPulse
import kotlin.math.roundToInt

private const val MAX_AMPLITUDE = 255

internal fun Context.phoneVibrator(): Vibrator =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        (getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager).defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
    }

/** Plays the pulses once. The system stops a pattern of this app that is still playing, so patterns never queue. */
internal fun Vibrator.play(pulses: List<HapticPulse>) {
    if (pulses.isEmpty()) return
    // Pause, vibration, pause, vibration and so on, as both vibration APIs expect it
    val timings = pulses.flatMap { listOf(it.pauseMillis, it.lengthMillis) }.toLongArray()

    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
        @Suppress("DEPRECATION")
        vibrate(timings, -1)
    } else if (hasAmplitudeControl()) {
        val amplitudes = pulses.flatMap { listOf(0, (it.strength * MAX_AMPLITUDE).roundToInt()) }.toIntArray()
        vibrate(VibrationEffect.createWaveform(timings, amplitudes, -1))
    } else {
        vibrate(VibrationEffect.createWaveform(timings, -1))
    }
}

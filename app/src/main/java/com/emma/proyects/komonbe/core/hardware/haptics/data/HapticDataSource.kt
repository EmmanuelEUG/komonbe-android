package com.emma.proyects.komonbe.core.hardware.haptics.data

import android.os.VibrationEffect
import android.os.Vibrator
import com.emma.proyects.komonbe.core.hardware.haptics.domain.model.HapticFeedbackType
import kotlinx.coroutines.delay
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Raw Android Vibrator actuator DataSource with try/finally cleanup if coroutine cancels mid-pulse.
 */
@Singleton
class HapticDataSource @Inject constructor(
    private val vibrator: Vibrator?,
) {
    fun isAvailable(): Boolean = vibrator?.hasVibrator() == true

    suspend fun playTimings(type: HapticFeedbackType) {
        val target = vibrator?.takeIf { it.hasVibrator() } ?: return
        val timings = type.timingsMs
        val totalMs = timings.sum()
        try {
            if (timings.size <= 2) {
                target.vibrate(
                    VibrationEffect.createOneShot(
                        totalMs.coerceAtLeast(35L),
                        VibrationEffect.DEFAULT_AMPLITUDE,
                    ),
                )
            } else {
                target.vibrate(VibrationEffect.createWaveform(timings, -1))
            }
            if (totalMs > 0L) {
                delay(totalMs)
            }
        } finally {
            runCatching { target.cancel() }
        }
    }
}

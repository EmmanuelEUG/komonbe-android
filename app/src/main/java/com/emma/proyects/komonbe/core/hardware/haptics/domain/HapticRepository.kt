package com.emma.proyects.komonbe.core.hardware.haptics.domain

import com.emma.proyects.komonbe.core.hardware.haptics.domain.model.HapticFeedbackType

/**
 * Pure domain contract for tactile actuator feedback (VibratorManager / Vibrator).
 */
interface HapticRepository {
    fun isHapticAvailable(): Boolean
    suspend fun playFeedback(type: HapticFeedbackType): Result<Unit>
}

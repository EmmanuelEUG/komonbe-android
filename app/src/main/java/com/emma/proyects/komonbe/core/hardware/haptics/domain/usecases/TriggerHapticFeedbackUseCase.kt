package com.emma.proyects.komonbe.core.hardware.haptics.domain.usecases

import com.emma.proyects.komonbe.core.hardware.haptics.domain.HapticRepository
import com.emma.proyects.komonbe.core.hardware.haptics.domain.model.HapticFeedbackType
import javax.inject.Inject

/**
 * Triggers non-blocking actuator vibration cues tied to KomonBe domain events (reservations,
 * trip start, and CoDi settlement confirmation).
 */
class TriggerHapticFeedbackUseCase @Inject constructor(
    private val hapticRepository: HapticRepository,
) {
    suspend operator fun invoke(type: HapticFeedbackType) {
        if (hapticRepository.isHapticAvailable()) {
            hapticRepository.playFeedback(type)
        }
    }
}

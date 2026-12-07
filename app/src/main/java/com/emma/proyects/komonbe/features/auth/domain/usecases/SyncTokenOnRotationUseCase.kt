package com.emma.proyects.komonbe.features.auth.domain.usecases

import com.emma.proyects.komonbe.features.auth.domain.repositories.AuthRepository
import javax.inject.Inject

class SyncTokenOnRotationUseCase @Inject constructor(
    private val authRepository: AuthRepository,
) {
    suspend operator fun invoke(token: String, deviceName: String = "Android Device") {
        val session = authRepository.getSavedSession()
        if (session != null && session.pushNotificationsEnabled) {
            authRepository.registerDevice(deviceToken = token, deviceName = deviceName)
        }
    }
}

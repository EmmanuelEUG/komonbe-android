package com.emma.proyects.komonbe.features.notifications.domain.usecases

import com.emma.proyects.komonbe.features.notifications.domain.repositories.PushRepository
import javax.inject.Inject

class SyncDevicePushTokenUseCase @Inject constructor(
    private val pushRepository: PushRepository,
) {
    suspend operator fun invoke(enabled: Boolean = true): Result<Boolean> =
        pushRepository.syncTokenForSessionIfAvailable(enabled = enabled)
}

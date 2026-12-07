package com.emma.proyects.komonbe.features.auth.domain.usecases

import com.emma.proyects.komonbe.core.network.SessionExpiryHandler
import com.emma.proyects.komonbe.features.auth.domain.repositories.AuthRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject

class ObserveSessionExpiryUseCase @Inject constructor(
    private val sessionExpiryHandler: SessionExpiryHandler,
    private val authRepository: AuthRepository,
) {
    operator fun invoke(): Flow<Unit> = sessionExpiryHandler.sessionExpiredEvents
        .onEach { authRepository.clearLocalSessionOnly() }
}

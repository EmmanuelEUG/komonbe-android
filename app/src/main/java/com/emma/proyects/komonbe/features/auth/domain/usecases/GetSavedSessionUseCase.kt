package com.emma.proyects.komonbe.features.auth.domain.usecases

import com.emma.proyects.komonbe.features.auth.domain.entities.AuthSession
import com.emma.proyects.komonbe.features.auth.domain.repositories.AuthRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetSavedSessionUseCase @Inject constructor(
    private val repository: AuthRepository,
) {
    suspend operator fun invoke(): AuthSession? = repository.getSavedSession()

    fun observe(): Flow<AuthSession?> = repository.observeSession()
}

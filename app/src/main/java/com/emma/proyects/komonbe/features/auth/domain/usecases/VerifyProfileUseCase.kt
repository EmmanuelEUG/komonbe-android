package com.emma.proyects.komonbe.features.auth.domain.usecases

import com.emma.proyects.komonbe.features.auth.domain.entities.User
import com.emma.proyects.komonbe.features.auth.domain.repositories.AuthRepository
import javax.inject.Inject

class VerifyProfileUseCase @Inject constructor(
    private val repository: AuthRepository,
) {
    suspend operator fun invoke(): Result<User> = repository.fetchMyProfile()
}

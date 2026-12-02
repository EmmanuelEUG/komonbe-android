package com.emma.proyects.komonbe.features.auth.domain.usecases

import com.emma.proyects.komonbe.core.network.ApiException
import com.emma.proyects.komonbe.features.auth.domain.entities.AuthSession
import com.emma.proyects.komonbe.features.auth.domain.repositories.AuthRepository
import com.emma.proyects.komonbe.features.auth.domain.validation.AuthFormValidator
import javax.inject.Inject

class LoginUseCase @Inject constructor(
    private val repository: AuthRepository,
) {
    suspend operator fun invoke(email: String, password: String): Result<AuthSession> {
        val fieldErrors = AuthFormValidator.validateLogin(email, password)
        if (fieldErrors.isNotEmpty()) {
            return Result.failure(
                ApiException(
                    code = "CLIENT_VALIDATION_ERROR",
                    message = fieldErrors.values.first(),
                    fieldErrors = fieldErrors,
                ),
            )
        }
        return repository.login(email.trim().lowercase(), password)
    }
}

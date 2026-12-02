package com.emma.proyects.komonbe.features.auth.domain.usecases

import com.emma.proyects.komonbe.core.network.ApiException
import com.emma.proyects.komonbe.features.auth.domain.entities.AuthSession
import com.emma.proyects.komonbe.features.auth.domain.entities.RegisterParams
import com.emma.proyects.komonbe.features.auth.domain.repositories.AuthRepository
import com.emma.proyects.komonbe.features.auth.domain.validation.AuthFormValidator
import javax.inject.Inject

class RegisterUseCase @Inject constructor(
    private val repository: AuthRepository,
) {
    suspend operator fun invoke(params: RegisterParams): Result<AuthSession> {
        val fieldErrors = AuthFormValidator.validateRegister(params)
        if (fieldErrors.isNotEmpty()) {
            return Result.failure(
                ApiException(
                    code = "CLIENT_VALIDATION_ERROR",
                    message = fieldErrors.values.first(),
                    fieldErrors = fieldErrors,
                ),
            )
        }
        return repository.register(
            params.copy(
                fullName = params.fullName.trim(),
                email = params.email.trim().lowercase(),
                vehicleBrand = params.vehicleBrand.trim(),
                vehicleModel = params.vehicleModel.trim(),
                vehiclePlates = params.vehiclePlates.trim().uppercase(),
            ),
        )
    }
}

package com.emma.proyects.komonbe.features.auth.domain.usecases

import com.emma.proyects.komonbe.core.network.ApiException
import com.emma.proyects.komonbe.features.auth.domain.entities.UpdateVehicleParams
import com.emma.proyects.komonbe.features.auth.domain.entities.Vehicle
import com.emma.proyects.komonbe.features.auth.domain.repositories.AuthRepository
import com.emma.proyects.komonbe.features.auth.domain.validation.AuthFormValidator
import javax.inject.Inject

class UpdateVehicleUseCase @Inject constructor(
    private val repository: AuthRepository,
) {
    suspend operator fun invoke(params: UpdateVehicleParams): Result<Vehicle> {
        val fieldErrors = AuthFormValidator.validateVehicleUpdate(params)
        if (fieldErrors.isNotEmpty()) {
            return Result.failure(
                ApiException(
                    code = "CLIENT_VALIDATION_ERROR",
                    message = fieldErrors.values.first(),
                    fieldErrors = fieldErrors,
                ),
            )
        }
        return repository.updateVehicle(
            params.copy(
                brand = params.brand.trim(),
                model = params.model.trim(),
                plates = params.plates.trim().uppercase(),
            ),
        )
    }
}

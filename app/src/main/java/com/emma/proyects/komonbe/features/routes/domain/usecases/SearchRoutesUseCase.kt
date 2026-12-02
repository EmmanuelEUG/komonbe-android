package com.emma.proyects.komonbe.features.routes.domain.usecases

import com.emma.proyects.komonbe.core.network.ApiException
import com.emma.proyects.komonbe.features.routes.domain.entities.RouteMatch
import com.emma.proyects.komonbe.features.routes.domain.entities.RouteSearchFilter
import com.emma.proyects.komonbe.features.routes.domain.repositories.RoutesRepository
import javax.inject.Inject

class SearchRoutesUseCase @Inject constructor(
    private val repository: RoutesRepository,
) {
    suspend operator fun invoke(filter: RouteSearchFilter): Result<List<RouteMatch>> {
        if (filter.maxWalkMeters !in 100..2000) {
            return Result.failure(
                ApiException(
                    code = "CLIENT_VALIDATION_ERROR",
                    message = "El radio de caminata debe estar entre 100 y 2000 metros",
                ),
            )
        }
        if (filter.seats !in 1..4) {
            return Result.failure(
                ApiException(
                    code = "CLIENT_VALIDATION_ERROR",
                    message = "Los asientos solicitados deben estar entre 1 y 4",
                ),
            )
        }
        if (filter.origin == filter.destination) {
            return Result.failure(
                ApiException(
                    code = "CLIENT_VALIDATION_ERROR",
                    message = "El punto de origen (A) y destino (B) deben ser distintos",
                ),
            )
        }
        return repository.searchRoutes(filter)
    }
}

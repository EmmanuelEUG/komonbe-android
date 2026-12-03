package com.emma.proyects.komonbe.features.routes.domain.usecases

import com.emma.proyects.komonbe.features.routes.domain.entities.TripRoute
import com.emma.proyects.komonbe.features.routes.domain.repositories.RoutesRepository
import javax.inject.Inject

class GetRouteDetailsUseCase @Inject constructor(
    private val repository: RoutesRepository,
) {
    suspend operator fun invoke(routeId: Int): Result<TripRoute> =
        repository.getRouteDetails(routeId)
}

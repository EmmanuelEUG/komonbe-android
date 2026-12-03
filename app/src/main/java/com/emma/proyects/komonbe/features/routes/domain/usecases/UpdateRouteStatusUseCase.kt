package com.emma.proyects.komonbe.features.routes.domain.usecases

import com.emma.proyects.komonbe.features.routes.domain.entities.RouteStatus
import com.emma.proyects.komonbe.features.routes.domain.entities.TripRoute
import com.emma.proyects.komonbe.features.routes.domain.repositories.RoutesRepository
import javax.inject.Inject

class UpdateRouteStatusUseCase @Inject constructor(
    private val repository: RoutesRepository,
) {
    suspend operator fun invoke(routeId: Int, status: RouteStatus): Result<TripRoute> =
        repository.updateRouteStatus(routeId = routeId, status = status)
}

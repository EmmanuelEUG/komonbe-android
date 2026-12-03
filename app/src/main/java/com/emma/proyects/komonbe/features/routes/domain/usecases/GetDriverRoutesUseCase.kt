package com.emma.proyects.komonbe.features.routes.domain.usecases

import com.emma.proyects.komonbe.features.routes.domain.entities.DriverRouteWithBookings
import com.emma.proyects.komonbe.features.routes.domain.repositories.RoutesRepository
import javax.inject.Inject

class GetDriverRoutesUseCase @Inject constructor(
    private val repository: RoutesRepository,
) {
    suspend operator fun invoke(): Result<List<DriverRouteWithBookings>> =
        repository.getDriverActiveRoutes()
}

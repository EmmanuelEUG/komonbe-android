package com.emma.proyects.komonbe.features.routes.domain.usecases

import com.emma.proyects.komonbe.features.routes.domain.entities.DriverRouteWithBookings
import com.emma.proyects.komonbe.features.routes.domain.repositories.RoutesRepository
import javax.inject.Inject

/** Marks paid bookings on a route as pending refund QR and triggers passenger notifications before cancel. */
class RequestRouteRefundsUseCase @Inject constructor(
    private val repository: RoutesRepository,
) {
    suspend operator fun invoke(routeId: Int): Result<DriverRouteWithBookings> {
        if (routeId <= 0) {
            return Result.failure(IllegalArgumentException("Ruta inválida para solicitar reembolsos"))
        }
        return repository.requestRouteRefunds(routeId)
    }
}

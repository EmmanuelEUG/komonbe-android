package com.emma.proyects.komonbe.features.routes.domain.usecases

import com.emma.proyects.komonbe.features.routes.domain.entities.CreateRouteParams
import com.emma.proyects.komonbe.features.routes.domain.entities.TripRoute
import com.emma.proyects.komonbe.features.routes.domain.repositories.RoutesRepository
import javax.inject.Inject

class PublishRouteUseCase @Inject constructor(
    private val repository: RoutesRepository,
) {
    suspend operator fun invoke(params: CreateRouteParams): Result<TripRoute> =
        repository.publishRoute(params)
}

package com.emma.proyects.komonbe.features.routes.domain.usecases

import com.emma.proyects.komonbe.features.routes.domain.entities.RoutePreview
import com.emma.proyects.komonbe.features.routes.domain.entities.RoutePreviewParams
import com.emma.proyects.komonbe.features.routes.domain.repositories.RoutesRepository
import javax.inject.Inject

class PreviewRouteUseCase @Inject constructor(
    private val repository: RoutesRepository,
) {
    suspend operator fun invoke(params: RoutePreviewParams): Result<RoutePreview> =
        repository.previewRoute(params)
}

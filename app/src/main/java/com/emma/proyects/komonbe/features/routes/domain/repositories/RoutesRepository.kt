package com.emma.proyects.komonbe.features.routes.domain.repositories

import com.emma.proyects.komonbe.features.routes.domain.entities.RouteMatch
import com.emma.proyects.komonbe.features.routes.domain.entities.RouteSearchFilter

interface RoutesRepository {
    suspend fun searchRoutes(filter: RouteSearchFilter): Result<List<RouteMatch>>
}

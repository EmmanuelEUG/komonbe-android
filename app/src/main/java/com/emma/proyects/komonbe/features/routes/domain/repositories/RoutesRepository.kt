package com.emma.proyects.komonbe.features.routes.domain.repositories

import com.emma.proyects.komonbe.features.routes.domain.entities.CreateRouteParams
import com.emma.proyects.komonbe.features.routes.domain.entities.DriverRouteWithBookings
import com.emma.proyects.komonbe.features.routes.domain.entities.RouteMatch
import com.emma.proyects.komonbe.features.routes.domain.entities.RoutePreview
import com.emma.proyects.komonbe.features.routes.domain.entities.RoutePreviewParams
import com.emma.proyects.komonbe.features.routes.domain.entities.RouteSearchFilter
import com.emma.proyects.komonbe.features.routes.domain.entities.RouteStatus
import com.emma.proyects.komonbe.features.routes.domain.entities.TripRoute

interface RoutesRepository {
    suspend fun previewRoute(params: RoutePreviewParams): Result<RoutePreview>
    suspend fun publishRoute(params: CreateRouteParams): Result<TripRoute>
    suspend fun getDriverActiveRoutes(): Result<List<DriverRouteWithBookings>>
    suspend fun getRouteDetails(routeId: Int): Result<TripRoute>
    suspend fun updateRouteStatus(routeId: Int, status: RouteStatus): Result<TripRoute>
    suspend fun requestRouteRefunds(routeId: Int): Result<DriverRouteWithBookings> =
        Result.failure(UnsupportedOperationException("Solicitud de reembolso no implementada"))
    suspend fun searchRoutes(filter: RouteSearchFilter): Result<List<RouteMatch>>
}

package com.emma.proyects.komonbe.features.routes.data.repositories

import com.emma.proyects.komonbe.core.di.ApiBaseUrl
import com.emma.proyects.komonbe.core.network.ApiErrorParser
import com.emma.proyects.komonbe.core.network.executeApiCall
import com.emma.proyects.komonbe.features.routes.data.datasources.remote.api.RoutesApi
import com.emma.proyects.komonbe.features.routes.data.datasources.remote.mapper.toDomain
import com.emma.proyects.komonbe.features.routes.data.datasources.remote.models.CreateRouteRequestDto
import com.emma.proyects.komonbe.features.routes.data.datasources.remote.models.RoutePreviewRequestDto
import com.emma.proyects.komonbe.features.routes.data.datasources.remote.models.UpdateRouteStatusRequestDto
import com.emma.proyects.komonbe.features.routes.domain.entities.CreateRouteParams
import com.emma.proyects.komonbe.features.routes.domain.entities.DriverRouteWithBookings
import com.emma.proyects.komonbe.features.routes.domain.entities.RouteMatch
import com.emma.proyects.komonbe.features.routes.domain.entities.RoutePreview
import com.emma.proyects.komonbe.features.routes.domain.entities.RoutePreviewParams
import com.emma.proyects.komonbe.features.routes.domain.entities.RouteSearchFilter
import com.emma.proyects.komonbe.features.routes.domain.entities.RouteStatus
import com.emma.proyects.komonbe.features.routes.domain.entities.TripRoute
import com.emma.proyects.komonbe.features.routes.domain.repositories.RoutesRepository
import javax.inject.Inject

class RoutesRepositoryImpl @Inject constructor(
    private val api: RoutesApi,
    private val errorParser: ApiErrorParser,
    @param:ApiBaseUrl private val baseUrl: String,
) : RoutesRepository {

    override suspend fun previewRoute(params: RoutePreviewParams): Result<RoutePreview> =
        executeApiCall(errorParser, baseUrl) {
            api.previewRoute(
                RoutePreviewRequestDto(
                    originLat = params.origin.lat,
                    originLng = params.origin.lng,
                    destinationLat = params.destination.lat,
                    destinationLng = params.destination.lng,
                ),
            ).toDomain()
        }

    override suspend fun publishRoute(params: CreateRouteParams): Result<TripRoute> =
        executeApiCall(errorParser, baseUrl) {
            api.createRoute(
                CreateRouteRequestDto(
                    originName = params.originName,
                    destinationName = params.destinationName,
                    originLat = params.origin.lat,
                    originLng = params.origin.lng,
                    destinationLat = params.destination.lat,
                    destinationLng = params.destination.lng,
                    departureTime = params.departureTimeIso,
                    availableSeats = params.availableSeats,
                ),
            ).toDomain()
        }

    override suspend fun getDriverActiveRoutes(): Result<List<DriverRouteWithBookings>> =
        executeApiCall(errorParser, baseUrl) {
            api.getDriverActiveRoutes().map { it.toDomain() }
        }

    override suspend fun getRouteDetails(routeId: Int): Result<TripRoute> =
        executeApiCall(errorParser, baseUrl) {
            api.getRouteDetails(routeId).toDomain()
        }

    override suspend fun updateRouteStatus(routeId: Int, status: RouteStatus): Result<TripRoute> =
        executeApiCall(errorParser, baseUrl) {
            api.updateRouteStatus(
                routeId = routeId,
                request = UpdateRouteStatusRequestDto(status = status.apiValue),
            ).toDomain()
        }

    override suspend fun searchRoutes(filter: RouteSearchFilter): Result<List<RouteMatch>> =
        executeApiCall(errorParser, baseUrl) {
            api.searchRoutes(
                originLat = filter.origin.lat,
                originLng = filter.origin.lng,
                destLat = filter.destination.lat,
                destLng = filter.destination.lng,
                desiredArrivalTime = filter.desiredArrivalTimeIso,
                maxWalkMeters = filter.maxWalkMeters,
                seats = filter.seats,
            ).map { it.toDomain() }
        }
}

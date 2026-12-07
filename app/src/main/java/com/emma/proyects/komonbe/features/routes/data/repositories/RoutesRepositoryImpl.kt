package com.emma.proyects.komonbe.features.routes.data.repositories

import com.emma.proyects.komonbe.core.database.dao.RouteDao
import com.emma.proyects.komonbe.core.database.mapper.toDomain
import com.emma.proyects.komonbe.core.database.mapper.toRoomEntity
import com.emma.proyects.komonbe.core.di.ApiBaseUrl
import com.emma.proyects.komonbe.core.network.ApiErrorParser
import com.emma.proyects.komonbe.core.network.ApiException
import com.emma.proyects.komonbe.core.network.executeApiCall
import com.emma.proyects.komonbe.features.routes.data.datasources.remote.api.RoutesApi
import com.emma.proyects.komonbe.features.routes.data.datasources.remote.mapper.toDomain
import com.emma.proyects.komonbe.features.routes.data.datasources.remote.models.CreateRouteRequestDto
import com.emma.proyects.komonbe.features.routes.data.datasources.remote.models.RoutePreviewRequestDto
import com.emma.proyects.komonbe.features.routes.data.datasources.remote.models.UpdateRouteStatusRequestDto
import com.emma.proyects.komonbe.features.routes.data.datasources.remote.models.WaypointDto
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

private val ROUTE_OFFLINE_CODES = setOf("CONNECTION_ERROR", "TIMEOUT_ERROR", "NETWORK_IO_ERROR")

class RoutesRepositoryImpl @Inject constructor(
    private val api: RoutesApi,
    private val routeDao: RouteDao,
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
                    waypoints = params.waypoints.map { WaypointDto(it.lat, it.lng) },
                ),
            ).toDomain()
        }

    override suspend fun publishRoute(params: CreateRouteParams): Result<TripRoute> =
        executeApiCall(errorParser, baseUrl) {
            val route = api.createRoute(
                CreateRouteRequestDto(
                    originName = params.originName,
                    destinationName = params.destinationName,
                    originLat = params.origin.lat,
                    originLng = params.origin.lng,
                    destinationLat = params.destination.lat,
                    destinationLng = params.destination.lng,
                    departureTime = params.departureTimeIso,
                    availableSeats = params.availableSeats,
                    waypoints = params.waypoints.map { WaypointDto(it.lat, it.lng) },
                ),
            ).toDomain()
            runCatching { routeDao.upsertAll(listOf(route.toRoomEntity(System.currentTimeMillis()))) }
            route
        }

    override suspend fun getDriverActiveRoutes(): Result<List<DriverRouteWithBookings>> {
        val networkResult = executeApiCall(errorParser, baseUrl) {
            api.getDriverActiveRoutes().map { it.toDomain() }
        }
        return networkResult.fold(
            onSuccess = { remoteRoutes ->
                val now = System.currentTimeMillis()
                runCatching {
                    routeDao.upsertAll(remoteRoutes.map { it.route.toRoomEntity(now) })
                }
                Result.success(remoteRoutes)
            },
            onFailure = { throwable ->
                val code = (throwable as? ApiException)?.code
                if (code in ROUTE_OFFLINE_CODES) {
                    val cached = runCatching { routeDao.getAll().map { it.toDomain() } }.getOrDefault(emptyList())
                    if (cached.isNotEmpty()) {
                        return Result.success(cached.map { DriverRouteWithBookings(route = it, passengers = emptyList()) })
                    }
                }
                Result.failure(throwable)
            },
        )
    }

    override suspend fun getRouteDetails(routeId: Int): Result<TripRoute> {
        val networkResult = executeApiCall(errorParser, baseUrl) {
            api.getRouteDetails(routeId).toDomain()
        }
        return networkResult.fold(
            onSuccess = { route ->
                runCatching { routeDao.upsertAll(listOf(route.toRoomEntity(System.currentTimeMillis()))) }
                Result.success(route)
            },
            onFailure = { throwable ->
                val cached = runCatching { routeDao.findById(routeId)?.toDomain() }.getOrNull()
                if (cached != null) Result.success(cached) else Result.failure(throwable)
            },
        )
    }

    override suspend fun updateRouteStatus(routeId: Int, status: RouteStatus): Result<TripRoute> =
        executeApiCall(errorParser, baseUrl) {
            val updated = api.updateRouteStatus(
                routeId = routeId,
                request = UpdateRouteStatusRequestDto(status = status.apiValue),
            ).toDomain()
            runCatching { routeDao.upsertAll(listOf(updated.toRoomEntity(System.currentTimeMillis()))) }
            updated
        }

    override suspend fun requestRouteRefunds(routeId: Int): Result<DriverRouteWithBookings> =
        executeApiCall(errorParser, baseUrl) {
            api.requestRouteRefunds(routeId).toDomain()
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

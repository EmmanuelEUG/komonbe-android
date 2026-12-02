package com.emma.proyects.komonbe.features.routes.data.repositories

import com.emma.proyects.komonbe.core.di.ApiBaseUrl
import com.emma.proyects.komonbe.core.network.ApiErrorParser
import com.emma.proyects.komonbe.core.network.executeApiCall
import com.emma.proyects.komonbe.features.routes.data.datasources.remote.api.RoutesApi
import com.emma.proyects.komonbe.features.routes.data.datasources.remote.mapper.toDomain
import com.emma.proyects.komonbe.features.routes.domain.entities.RouteMatch
import com.emma.proyects.komonbe.features.routes.domain.entities.RouteSearchFilter
import com.emma.proyects.komonbe.features.routes.domain.repositories.RoutesRepository
import javax.inject.Inject

class RoutesRepositoryImpl @Inject constructor(
    private val api: RoutesApi,
    private val errorParser: ApiErrorParser,
    @param:ApiBaseUrl private val baseUrl: String,
) : RoutesRepository {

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

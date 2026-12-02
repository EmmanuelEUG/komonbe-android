package com.emma.proyects.komonbe.features.routes.data.datasources.remote.api

import com.emma.proyects.komonbe.features.routes.data.datasources.remote.models.RouteSearchResultDto
import retrofit2.http.GET
import retrofit2.http.Query

interface RoutesApi {
    @GET("api/v1/routes/search")
    suspend fun searchRoutes(
        @Query("originLat") originLat: Double,
        @Query("originLng") originLng: Double,
        @Query("destLat") destLat: Double,
        @Query("destLng") destLng: Double,
        @Query("desiredArrivalTime") desiredArrivalTime: String,
        @Query("maxWalkMeters") maxWalkMeters: Int,
        @Query("seats") seats: Int,
    ): List<RouteSearchResultDto>
}

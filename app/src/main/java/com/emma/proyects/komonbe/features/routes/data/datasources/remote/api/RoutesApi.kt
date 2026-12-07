package com.emma.proyects.komonbe.features.routes.data.datasources.remote.api

import com.emma.proyects.komonbe.features.routes.data.datasources.remote.models.CreateRouteRequestDto
import com.emma.proyects.komonbe.features.routes.data.datasources.remote.models.DriverRouteWithBookingsDto
import com.emma.proyects.komonbe.features.routes.data.datasources.remote.models.RoutePreviewRequestDto
import com.emma.proyects.komonbe.features.routes.data.datasources.remote.models.RoutePreviewResponseDto
import com.emma.proyects.komonbe.features.routes.data.datasources.remote.models.RouteSearchResultDto
import com.emma.proyects.komonbe.features.routes.data.datasources.remote.models.TripRouteResponseDto
import com.emma.proyects.komonbe.features.routes.data.datasources.remote.models.UpdateRouteStatusRequestDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface RoutesApi {
    @POST("api/v1/routes/preview")
    suspend fun previewRoute(
        @Body request: RoutePreviewRequestDto,
    ): RoutePreviewResponseDto

    @POST("api/v1/routes")
    suspend fun createRoute(
        @Body request: CreateRouteRequestDto,
    ): TripRouteResponseDto

    @GET("api/v1/routes/driver/active")
    suspend fun getDriverActiveRoutes(): List<DriverRouteWithBookingsDto>

    @GET("api/v1/routes/{routeId}")
    suspend fun getRouteDetails(
        @Path("routeId") routeId: Int,
    ): TripRouteResponseDto

    @PATCH("api/v1/routes/{routeId}/status")
    suspend fun updateRouteStatus(
        @Path("routeId") routeId: Int,
        @Body request: UpdateRouteStatusRequestDto,
    ): TripRouteResponseDto

    @POST("api/v1/routes/{routeId}/request-refunds")
    suspend fun requestRouteRefunds(
        @Path("routeId") routeId: Int,
    ): DriverRouteWithBookingsDto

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

package com.emma.proyects.komonbe.features.auth.data.datasources.remote.api

import com.emma.proyects.komonbe.features.auth.data.datasources.remote.models.AuthResponseDto
import com.emma.proyects.komonbe.features.auth.data.datasources.remote.models.DeviceRegistrationResponseDto
import com.emma.proyects.komonbe.features.auth.data.datasources.remote.models.LoginRequestDto
import com.emma.proyects.komonbe.features.auth.data.datasources.remote.models.RegisterDeviceRequestDto
import com.emma.proyects.komonbe.features.auth.data.datasources.remote.models.RegisterRequestDto
import com.emma.proyects.komonbe.features.auth.data.datasources.remote.models.RegisterVehicleRequestDto
import com.emma.proyects.komonbe.features.auth.data.datasources.remote.models.UnregisterDeviceResponseDto
import com.emma.proyects.komonbe.features.auth.data.datasources.remote.models.UpdateFcmTokenRequestDto
import com.emma.proyects.komonbe.features.auth.data.datasources.remote.models.UpdateFcmTokenResponseDto
import com.emma.proyects.komonbe.features.auth.data.datasources.remote.models.UserProfileResponseDto
import com.emma.proyects.komonbe.features.auth.data.datasources.remote.models.VehicleDto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT

interface AuthApi {
    @POST("api/v1/auth/register")
    suspend fun register(@Body request: RegisterRequestDto): AuthResponseDto

    @POST("api/v1/auth/login")
    suspend fun login(@Body request: LoginRequestDto): AuthResponseDto

    @GET("api/v1/users/me")
    suspend fun getMyProfile(): UserProfileResponseDto

    @PUT("api/v1/users/vehicle")
    suspend fun updateVehicle(@Body request: RegisterVehicleRequestDto): VehicleDto

    @PUT("api/v1/users/fcm-token")
    suspend fun updateFcmToken(@Body request: UpdateFcmTokenRequestDto): UpdateFcmTokenResponseDto

    @POST("api/v1/devices")
    suspend fun registerDevice(@Body request: RegisterDeviceRequestDto): DeviceRegistrationResponseDto

    @DELETE("api/v1/devices")
    suspend fun unregisterDevice(): UnregisterDeviceResponseDto
}

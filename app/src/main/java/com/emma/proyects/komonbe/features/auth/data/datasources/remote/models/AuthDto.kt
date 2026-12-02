package com.emma.proyects.komonbe.features.auth.data.datasources.remote.models

data class VehicleDto(
    val id: Int = 0,
    val brand: String = "",
    val model: String = "",
    val plates: String = "",
    val passengerCapacity: Int = 4,
)

data class RegisterVehicleRequestDto(
    val brand: String,
    val model: String,
    val plates: String,
    val passengerCapacity: Int,
)

data class RegisterRequestDto(
    val fullName: String,
    val email: String,
    val password: String,
    val role: String,
    val vehicle: RegisterVehicleRequestDto? = null,
)

data class LoginRequestDto(
    val email: String,
    val password: String,
)

data class UserDto(
    val id: Int = 0,
    val fullName: String = "",
    val email: String = "",
    val role: String = "PASSENGER",
    val vehicle: VehicleDto? = null,
)

data class AuthResponseDto(
    val accessToken: String = "",
    val tokenType: String = "Bearer",
    val expiresInSeconds: Long = 0L,
    val user: UserDto = UserDto(),
)

data class UserStatsDto(
    val totalTripsAsDriver: Int = 0,
    val totalTripsAsPassenger: Int = 0,
)

data class UserProfileResponseDto(
    val id: Int = 0,
    val fullName: String = "",
    val email: String = "",
    val role: String = "PASSENGER",
    val vehicle: VehicleDto? = null,
    val stats: UserStatsDto = UserStatsDto(),
)

data class ErrorResponseDto(
    val code: String? = null,
    val message: String? = null,
    val timestamp: String? = null,
    val fieldErrors: Map<String, String>? = null,
)

data class UpdateFcmTokenRequestDto(
    val fcmToken: String? = null,
)

data class UpdateFcmTokenResponseDto(
    val updated: Boolean = false,
)

package com.emma.proyects.komonbe.features.auth.data.datasources.remote.models

import kotlinx.serialization.Serializable

@Serializable
data class VehicleDto(
    val id: Int = 0,
    val brand: String = "",
    val model: String = "",
    val plates: String = "",
    val passengerCapacity: Int = 4,
)

@Serializable
data class RegisterVehicleRequestDto(
    val brand: String,
    val model: String,
    val plates: String,
    val passengerCapacity: Int,
)

@Serializable
data class RegisterRequestDto(
    val fullName: String,
    val email: String,
    val password: String,
    val role: String,
    val vehicle: RegisterVehicleRequestDto? = null,
)

@Serializable
data class LoginRequestDto(
    val email: String,
    val password: String,
)

@Serializable
data class UserDto(
    val id: Int = 0,
    val fullName: String = "",
    val email: String = "",
    val role: String = "PASSENGER",
    val vehicle: VehicleDto? = null,
)

@Serializable
data class AuthResponseDto(
    val accessToken: String = "",
    val tokenType: String = "Bearer",
    val expiresInSeconds: Long = 0L,
    val user: UserDto = UserDto(),
)

@Serializable
data class UserStatsDto(
    val totalTripsAsDriver: Int = 0,
    val totalTripsAsPassenger: Int = 0,
)

@Serializable
data class UserProfileResponseDto(
    val id: Int = 0,
    val fullName: String = "",
    val email: String = "",
    val role: String = "PASSENGER",
    val vehicle: VehicleDto? = null,
    val stats: UserStatsDto = UserStatsDto(),
)

@Serializable
data class ErrorResponseDto(
    val code: String? = null,
    val message: String? = null,
    val timestamp: String? = null,
    val fieldErrors: Map<String, String>? = null,
)

@Serializable
data class UpdateFcmTokenRequestDto(
    val fcmToken: String? = null,
)

@Serializable
data class UpdateFcmTokenResponseDto(
    val updated: Boolean = false,
)

@Serializable
data class RegisterDeviceRequestDto(
    val deviceToken: String,
    val platform: String = "ANDROID",
    val deviceName: String = "Android Device",
)

@Serializable
data class DeviceRegistrationResponseDto(
    val id: Int = 0,
    val userId: Int = 0,
    val platform: String = "ANDROID",
    val deviceName: String = "Android Device",
    val active: Boolean = true,
    val updatedAt: String = "",
)

@Serializable
data class UnregisterDeviceResponseDto(
    val deactivatedCount: Int = 0,
    val unregistered: Boolean = false,
)

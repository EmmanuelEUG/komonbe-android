package com.emma.proyects.komonbe.features.auth.domain.entities

enum class UserRole {
    PASSENGER,
    DRIVER,
}

data class Vehicle(
    val id: Int = 0,
    val brand: String,
    val model: String,
    val plates: String,
    val passengerCapacity: Int,
) {
    fun displayLabel(): String = "$brand $model • $plates"
}

data class User(
    val id: Int,
    val fullName: String,
    val email: String,
    val role: UserRole,
    val vehicle: Vehicle? = null,
    val totalTripsAsDriver: Int = 0,
    val totalTripsAsPassenger: Int = 0,
) {
    fun initials(): String = computeInitials(fullName)
}

fun computeInitials(fullName: String): String {
    val parts = fullName.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
    return when {
        parts.isEmpty() -> "KB"
        parts.size == 1 -> parts.first().take(2).uppercase()
        else -> "${parts.first().first()}${parts.last().first()}".uppercase()
    }
}

data class AuthSession(
    val accessToken: String,
    val expiresInSeconds: Long,
    val user: User,
    val pushNotificationsEnabled: Boolean = true,
)

data class RegisterParams(
    val fullName: String,
    val email: String,
    val password: String,
    val role: UserRole,
    val vehicleBrand: String = "",
    val vehicleModel: String = "",
    val vehiclePlates: String = "",
    val passengerCapacity: Int = 4,
)

data class UpdateVehicleParams(
    val brand: String,
    val model: String,
    val plates: String,
    val passengerCapacity: Int,
)

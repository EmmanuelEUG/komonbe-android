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
)

data class AuthSession(
    val accessToken: String,
    val expiresInSeconds: Long,
    val user: User,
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

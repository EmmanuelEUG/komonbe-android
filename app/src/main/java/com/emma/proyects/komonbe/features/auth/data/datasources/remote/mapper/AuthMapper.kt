package com.emma.proyects.komonbe.features.auth.data.datasources.remote.mapper

import com.emma.proyects.komonbe.features.auth.data.datasources.remote.models.AuthResponseDto
import com.emma.proyects.komonbe.features.auth.data.datasources.remote.models.RegisterRequestDto
import com.emma.proyects.komonbe.features.auth.data.datasources.remote.models.RegisterVehicleRequestDto
import com.emma.proyects.komonbe.features.auth.data.datasources.remote.models.UserDto
import com.emma.proyects.komonbe.features.auth.data.datasources.remote.models.UserProfileResponseDto
import com.emma.proyects.komonbe.features.auth.data.datasources.remote.models.VehicleDto
import com.emma.proyects.komonbe.features.auth.domain.entities.AuthSession
import com.emma.proyects.komonbe.features.auth.domain.entities.RegisterParams
import com.emma.proyects.komonbe.features.auth.domain.entities.UpdateVehicleParams
import com.emma.proyects.komonbe.features.auth.domain.entities.User
import com.emma.proyects.komonbe.features.auth.domain.entities.UserRole
import com.emma.proyects.komonbe.features.auth.domain.entities.Vehicle

fun String.toUserRole(): UserRole =
    if (trim().equals("DRIVER", ignoreCase = true)) UserRole.DRIVER else UserRole.PASSENGER

fun VehicleDto.toDomain(): Vehicle = Vehicle(
    id = id,
    brand = brand,
    model = model,
    plates = plates,
    passengerCapacity = passengerCapacity,
)

fun UserDto.toDomain(): User = User(
    id = id,
    fullName = fullName,
    email = email,
    role = role.toUserRole(),
    vehicle = vehicle?.toDomain(),
)

fun AuthResponseDto.toDomain(): AuthSession = AuthSession(
    accessToken = accessToken,
    expiresInSeconds = expiresInSeconds,
    user = user.toDomain(),
)

fun UserProfileResponseDto.toDomain(): User = User(
    id = id,
    fullName = fullName,
    email = email,
    role = role.toUserRole(),
    vehicle = vehicle?.toDomain(),
    totalTripsAsDriver = stats.totalTripsAsDriver,
    totalTripsAsPassenger = stats.totalTripsAsPassenger,
)

fun RegisterParams.toRequestDto(): RegisterRequestDto = RegisterRequestDto(
    fullName = fullName.trim(),
    email = email.trim().lowercase(),
    password = password,
    role = role.name,
    vehicle = if (role == UserRole.DRIVER) {
        buildVehicleRequestDto(
            brand = vehicleBrand,
            model = vehicleModel,
            plates = vehiclePlates,
            passengerCapacity = passengerCapacity,
        )
    } else {
        null
    },
)

fun UpdateVehicleParams.toRequestDto(): RegisterVehicleRequestDto = buildVehicleRequestDto(
    brand = brand,
    model = model,
    plates = plates,
    passengerCapacity = passengerCapacity,
)

private fun buildVehicleRequestDto(
    brand: String,
    model: String,
    plates: String,
    passengerCapacity: Int,
): RegisterVehicleRequestDto = RegisterVehicleRequestDto(
    brand = brand.trim(),
    model = model.trim(),
    plates = plates.trim().uppercase(),
    passengerCapacity = passengerCapacity,
)

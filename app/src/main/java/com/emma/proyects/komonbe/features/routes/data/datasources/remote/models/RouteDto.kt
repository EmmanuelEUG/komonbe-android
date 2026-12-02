package com.emma.proyects.komonbe.features.routes.data.datasources.remote.models

data class RouteSearchResultDto(
    val routeId: Int = 0,
    val driverName: String = "",
    val vehicleLabel: String = "",
    val originName: String = "",
    val destinationName: String = "",
    val encodedPolyline: String = "",
    val departureTime: String = "",
    val estimatedPickupTime: String = "",
    val estimatedDropoffTime: String = "",
    val pickupLat: Double = 0.0,
    val pickupLng: Double = 0.0,
    val dropoffLat: Double = 0.0,
    val dropoffLng: Double = 0.0,
    val walkToPickupMeters: Int = 0,
    val walkFromDropoffMeters: Int = 0,
    val subDistanceKm: Double = 0.0,
    val availableSeats: Int = 0,
    val driverContribution: Double = 0.0,
    val serviceFee: Double = 0.0,
    val totalSeatPrice: Double = 0.0,
)

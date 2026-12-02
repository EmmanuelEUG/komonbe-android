package com.emma.proyects.komonbe.features.routes.domain.entities

data class LatLngPoint(
    val lat: Double,
    val lng: Double,
)

data class PlacePreset(
    val label: String,
    val point: LatLngPoint,
)

data class RouteSearchFilter(
    val origin: LatLngPoint,
    val destination: LatLngPoint,
    val desiredArrivalTimeIso: String,
    val maxWalkMeters: Int = 500,
    val seats: Int = 1,
)

data class RouteMatch(
    val routeId: Int,
    val driverName: String,
    val vehicleLabel: String,
    val originName: String,
    val destinationName: String,
    val encodedPolyline: String,
    val routePath: List<LatLngPoint>,
    val departureTime: String,
    val estimatedPickupTime: String,
    val estimatedDropoffTime: String,
    val pickupPoint: LatLngPoint,
    val dropoffPoint: LatLngPoint,
    val walkToPickupMeters: Int,
    val walkFromDropoffMeters: Int,
    val subDistanceKm: Double,
    val availableSeats: Int,
    val driverContribution: Double,
    val serviceFee: Double,
    val totalSeatPrice: Double,
)

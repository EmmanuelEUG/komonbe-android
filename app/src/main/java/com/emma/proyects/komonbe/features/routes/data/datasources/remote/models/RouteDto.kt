package com.emma.proyects.komonbe.features.routes.data.datasources.remote.models

import kotlinx.serialization.Serializable

@Serializable
data class WaypointDto(
    val lat: Double,
    val lng: Double,
)

@Serializable
data class RoutePreviewRequestDto(
    val originLat: Double,
    val originLng: Double,
    val destinationLat: Double,
    val destinationLng: Double,
    val waypoints: List<WaypointDto> = emptyList(),
)

@Serializable
data class RoutePreviewResponseDto(
    val encodedPolyline: String = "",
    val distanceMeters: Int = 0,
    val durationSeconds: Int = 0,
    val estimatedTotalTco: Double = 0.0,
    val driverContributionPerSeat: Double = 0.0,
    val serviceFeePerSeat: Double = 0.0,
    val totalSeatPrice: Double = 0.0,
)

@Serializable
data class CreateRouteRequestDto(
    val originName: String,
    val destinationName: String,
    val originLat: Double,
    val originLng: Double,
    val destinationLat: Double,
    val destinationLng: Double,
    val departureTime: String,
    val availableSeats: Int,
    val waypoints: List<WaypointDto> = emptyList(),
)

@Serializable
data class TripRouteResponseDto(
    val id: Int = 0,
    val driverId: Int = 0,
    val driverName: String = "",
    val vehicleLabel: String = "",
    val originName: String = "",
    val destinationName: String = "",
    val encodedPolyline: String = "",
    val distanceKm: Double = 0.0,
    val durationSeconds: Int = 0,
    val departureTime: String = "",
    val estimatedArrivalTime: String = "",
    val totalSeatsOffered: Int = 0,
    val availableSeats: Int = 0,
    val fullRouteDriverContribution: Double = 0.0,
    val fullRouteServiceFee: Double = 0.0,
    val fullRouteSeatPrice: Double = 0.0,
    val status: String = "ACTIVE",
)

@Serializable
data class DriverPassengerBookingDto(
    val bookingId: Int = 0,
    val passengerName: String = "",
    val pickupLabel: String = "",
    val dropoffLabel: String = "",
    val pickupLat: Double = 0.0,
    val pickupLng: Double = 0.0,
    val dropoffLat: Double = 0.0,
    val dropoffLng: Double = 0.0,
    val subDistanceKm: Double = 0.0,
    val driverContribution: Double = 0.0,
    val totalAmount: Double = 0.0,
    val status: String = "RESERVED",
)

@Serializable
data class DriverRouteWithBookingsDto(
    val route: TripRouteResponseDto = TripRouteResponseDto(),
    val passengers: List<DriverPassengerBookingDto> = emptyList(),
)

@Serializable
data class UpdateRouteStatusRequestDto(
    val status: String,
)

@Serializable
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

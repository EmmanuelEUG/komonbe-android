package com.emma.proyects.komonbe.features.routes.domain.entities

data class LatLngPoint(
    val lat: Double,
    val lng: Double,
)

data class PlacePreset(
    val label: String,
    val point: LatLngPoint,
)

enum class RouteStatus(val apiValue: String, val label: String) {
    ACTIVE("ACTIVE", "Ruta Activa"),
    FULL("FULL", "Cupo Lleno"),
    IN_PROGRESS("IN_PROGRESS", "En Progreso"),
    COMPLETED("COMPLETED", "Finalizada"),
    CANCELLED("CANCELLED", "Cancelada");

    companion object {
        fun fromApi(raw: String): RouteStatus =
            entries.firstOrNull { it.apiValue.equals(raw.trim(), ignoreCase = true) } ?: ACTIVE
    }
}

data class RoutePreviewParams(
    val origin: LatLngPoint,
    val destination: LatLngPoint,
    val waypoints: List<LatLngPoint> = emptyList(),
)

data class RoutePreview(
    val encodedPolyline: String,
    val routePath: List<LatLngPoint>,
    val distanceMeters: Int,
    val durationSeconds: Int,
    val estimatedTotalTco: Double,
    val driverContributionPerSeat: Double,
    val serviceFeePerSeat: Double,
    val totalSeatPrice: Double,
)

data class CreateRouteParams(
    val originName: String,
    val destinationName: String,
    val origin: LatLngPoint,
    val destination: LatLngPoint,
    val departureTimeIso: String,
    val availableSeats: Int,
    val waypoints: List<LatLngPoint> = emptyList(),
)

data class TripRoute(
    val id: Int,
    val driverId: Int,
    val driverName: String,
    val vehicleLabel: String,
    val originName: String,
    val destinationName: String,
    val encodedPolyline: String,
    val routePath: List<LatLngPoint>,
    val distanceKm: Double,
    val durationSeconds: Int,
    val departureTime: String,
    val estimatedArrivalTime: String,
    val totalSeatsOffered: Int,
    val availableSeats: Int,
    val fullRouteDriverContribution: Double,
    val fullRouteServiceFee: Double,
    val fullRouteSeatPrice: Double,
    val status: RouteStatus,
)

data class DriverPassengerBooking(
    val bookingId: Int,
    val passengerName: String,
    val pickupLabel: String,
    val dropoffLabel: String,
    val pickupPoint: LatLngPoint,
    val dropoffPoint: LatLngPoint,
    val subDistanceKm: Double,
    val driverContribution: Double,
    val totalAmount: Double,
    val status: String,
)

data class DriverRouteWithBookings(
    val route: TripRoute,
    val passengers: List<DriverPassengerBooking>,
) {
    /** Active seat reservations on this route excluding cancelled, failed, and refunded entries. */
    fun activeBookings(): List<DriverPassengerBooking> = passengers.filter {
        !it.status.equals("CANCELLED", ignoreCase = true) &&
            !it.status.equals("FAILED", ignoreCase = true) &&
            !it.status.equals("REFUNDED", ignoreCase = true)
    }
}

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

package com.emma.proyects.komonbe.features.bookings.presentation.screens

import com.emma.proyects.komonbe.features.routes.domain.entities.DriverPassengerBooking
import com.emma.proyects.komonbe.features.routes.domain.entities.DriverRouteWithBookings
import com.emma.proyects.komonbe.features.routes.domain.entities.LatLngPoint
import com.emma.proyects.komonbe.features.routes.domain.entities.RouteStatus

data class DriverTripsUIState(
    val routes: List<DriverRouteWithBookings> = emptyList(),
    val selectedRouteId: Int? = null,
    val isViewingDetail: Boolean = false,
    val liveDriverPoint: LatLngPoint? = null,
    val liveSpeedKmh: Double = 0.0,
    val previewPassenger: DriverPassengerBooking? = null,
    val isLoading: Boolean = false,
    val isUpdatingStatus: Boolean = false,
    val error: String? = null,
    val statusMessage: String? = null,
    val cameraFocusTrigger: Int = 0,
) {
    val visibleRoutes: List<DriverRouteWithBookings>
        get() = routes.filter {
            it.route.status != RouteStatus.CANCELLED && it.route.status != RouteStatus.COMPLETED
        }

    val activeRouteEntry: DriverRouteWithBookings?
        get() = visibleRoutes.firstOrNull { it.route.id == selectedRouteId }
            ?: visibleRoutes.firstOrNull { it.route.status == RouteStatus.IN_PROGRESS }
            ?: visibleRoutes.firstOrNull()

    val bookedCount: Int
        get() = activeRouteEntry?.passengers?.count { !it.status.equals("CANCELLED", ignoreCase = true) } ?: 0

    val paidCount: Int
        get() = activeRouteEntry?.passengers?.count { it.status.equals("PAID", ignoreCase = true) } ?: 0

    val expectedToCollectTotal: Double
        get() = activeRouteEntry?.passengers
            ?.filter { !it.status.equals("CANCELLED", ignoreCase = true) }
            ?.sumOf { it.totalAmount }
            ?: 0.0
}

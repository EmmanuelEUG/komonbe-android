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
    val isRefundScannerOpen: Boolean = false,
    val refundTargetPassenger: DriverPassengerBooking? = null,
    val hasCameraHardware: Boolean = true,
    val isRefundingQr: Boolean = false,
    val refundQrError: String? = null,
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

    val activePassengers: List<DriverPassengerBooking>
        get() = activeRouteEntry?.activeBookings().orEmpty()

    val bookedCount: Int
        get() = activePassengers.size

    val paidCount: Int
        get() = activePassengers.count { it.status.equals("PAID", ignoreCase = true) }

    val unpaidPassengersCount: Int
        get() = activePassengers.count { !it.status.equals("PAID", ignoreCase = true) }

    val hasUnpaidPassengers: Boolean
        get() = unpaidPassengersCount > 0

    val unrefundedPaidCount: Int
        get() = activePassengers.count {
            it.status.equals("PAID", ignoreCase = true) ||
                it.status.equals("REFUND_PENDING", ignoreCase = true)
        }

    val hasUnrefundedPaidPassengers: Boolean
        get() = unrefundedPaidCount > 0

    val expectedToCollectTotal: Double
        get() = activePassengers.sumOf { it.totalAmount }
}

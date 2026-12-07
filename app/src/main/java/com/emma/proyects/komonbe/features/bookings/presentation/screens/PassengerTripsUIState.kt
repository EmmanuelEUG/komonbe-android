package com.emma.proyects.komonbe.features.bookings.presentation.screens

import com.emma.proyects.komonbe.features.bookings.domain.entities.Booking
import com.emma.proyects.komonbe.features.bookings.domain.entities.BookingStatus
import com.emma.proyects.komonbe.features.routes.domain.entities.LiveRouteLocation
import com.emma.proyects.komonbe.features.routes.domain.entities.RouteStatus
import com.emma.proyects.komonbe.features.routes.domain.entities.TripRoute

data class PassengerTripsUIState(
    val bookings: List<Booking> = emptyList(),
    val selectedBookingId: Int? = null,
    val activeRoute: TripRoute? = null,
    val liveDriverLocation: LiveRouteLocation? = null,
    val isLoading: Boolean = false,
    val isCancelling: Boolean = false,
    val isOfflineMode: Boolean = false,
    val isQrScannerOpen: Boolean = false,
    val hasCameraHardware: Boolean = true,
    val isPayingQr: Boolean = false,
    val qrPayError: String? = null,
    val error: String? = null,
    val statusMessage: String? = null,
    val cameraFocusTrigger: Int = 0,
) {
    val activeBookings: List<Booking>
        get() = bookings.filter { item ->
            val inactiveStatus = item.status == BookingStatus.CANCELLED ||
                item.status == BookingStatus.FAILED
            val matchedRoute = activeRoute?.takeIf { it.id == item.routeId }
            val finishedRoute = matchedRoute?.let {
                it.status == RouteStatus.COMPLETED || it.status == RouteStatus.CANCELLED
            } == true
            !inactiveStatus && !finishedRoute
        }

    val activeBooking: Booking?
        get() = activeBookings.firstOrNull { it.bookingId == selectedBookingId }
            ?: activeBookings.firstOrNull {
                it.status == BookingStatus.RESERVED ||
                    it.status == BookingStatus.PENDING_PAYMENT ||
                    it.status == BookingStatus.PAID
            }
            ?: activeBookings.firstOrNull()
}

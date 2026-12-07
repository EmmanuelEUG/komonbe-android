package com.emma.proyects.komonbe.features.bookings.presentation.screens

import com.emma.proyects.komonbe.features.bookings.domain.entities.Booking
import com.emma.proyects.komonbe.features.bookings.domain.entities.BookingStatus
import com.emma.proyects.komonbe.features.routes.domain.entities.LiveRouteLocation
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
    val activeBooking: Booking?
        get() = bookings.firstOrNull { it.bookingId == selectedBookingId }
            ?: bookings.firstOrNull {
                it.status == BookingStatus.RESERVED ||
                    it.status == BookingStatus.PENDING_PAYMENT ||
                    it.status == BookingStatus.PAID
            }
            ?: bookings.firstOrNull()
}

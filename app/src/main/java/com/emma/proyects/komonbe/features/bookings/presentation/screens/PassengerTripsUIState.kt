package com.emma.proyects.komonbe.features.bookings.presentation.screens

import com.emma.proyects.komonbe.features.bookings.domain.entities.Booking
import com.emma.proyects.komonbe.features.bookings.domain.entities.BookingStatus
import com.emma.proyects.komonbe.features.bookings.domain.entities.CodiOrder
import com.emma.proyects.komonbe.features.routes.domain.entities.LiveRouteLocation
import com.emma.proyects.komonbe.features.routes.domain.entities.RouteStatus
import com.emma.proyects.komonbe.features.routes.domain.entities.TripRoute

data class PassengerTripsUIState(
    val bookings: List<Booking> = emptyList(),
    val selectedBookingId: Int? = null,
    val activeRoute: TripRoute? = null,
    val routeStatuses: Map<Int, RouteStatus> = emptyMap(),
    val liveDriverLocation: LiveRouteLocation? = null,
    val isLoading: Boolean = false,
    val isCancelling: Boolean = false,
    val isOfflineMode: Boolean = false,
    val isQrScannerOpen: Boolean = false,
    val hasCameraHardware: Boolean = true,
    val isPayingQr: Boolean = false,
    val qrPayError: String? = null,
    val isRefundSheetOpen: Boolean = false,
    val isLoadingRefundQr: Boolean = false,
    val refundOrder: CodiOrder? = null,
    val refundError: String? = null,
    val error: String? = null,
    val statusMessage: String? = null,
    val cameraFocusTrigger: Int = 0,
) {
    val activeBookings: List<Booking>
        get() = bookings.filter { item ->
            val inactiveStatus = item.status == BookingStatus.CANCELLED ||
                item.status == BookingStatus.FAILED ||
                item.status == BookingStatus.REFUNDED
            val resolvedRouteStatus = routeStatuses[item.routeId]
                ?: activeRoute?.takeIf { it.id == item.routeId }?.status
            val finishedRoute = resolvedRouteStatus == RouteStatus.COMPLETED ||
                resolvedRouteStatus == RouteStatus.CANCELLED
            !inactiveStatus && !finishedRoute
        }

    val activeBooking: Booking?
        get() = activeBookings.firstOrNull { it.bookingId == selectedBookingId }
            ?: activeBookings.firstOrNull {
                it.status == BookingStatus.REFUND_PENDING ||
                    it.status == BookingStatus.RESERVED ||
                    it.status == BookingStatus.PENDING_PAYMENT ||
                    it.status == BookingStatus.PAID
            }
            ?: activeBookings.firstOrNull()
}

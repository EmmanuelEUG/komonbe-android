package com.emma.proyects.komonbe.features.bookings.presentation.screens

import com.emma.proyects.komonbe.features.auth.domain.entities.UserRole
import com.emma.proyects.komonbe.features.bookings.domain.entities.Booking
import com.emma.proyects.komonbe.features.bookings.domain.entities.BookingStatus
import com.emma.proyects.komonbe.features.routes.domain.entities.DriverRouteWithBookings
import com.emma.proyects.komonbe.features.routes.domain.entities.RouteStatus
import com.emma.proyects.komonbe.features.routes.domain.entities.TripRoute

enum class TripHistoryFilter(val label: String) {
    ALL("Todos"),
    ACTIVE("Activos"),
    FINISHED("Finalizados"),
}

data class TripHistoryUIState(
    val role: UserRole? = null,
    val driverRoutes: List<DriverRouteWithBookings> = emptyList(),
    val passengerBookings: List<Booking> = emptyList(),
    val passengerRoutesById: Map<Int, TripRoute> = emptyMap(),
    val selectedFilter: TripHistoryFilter = TripHistoryFilter.ALL,
    val isLoading: Boolean = true,
    val isOfflineMode: Boolean = false,
    val error: String? = null,
) {
    val filteredDriverRoutes: List<DriverRouteWithBookings>
        get() = when (selectedFilter) {
            TripHistoryFilter.ALL -> driverRoutes
            TripHistoryFilter.ACTIVE -> driverRoutes.filter { !it.route.isFinishedOrCancelled() }
            TripHistoryFilter.FINISHED -> driverRoutes.filter { it.route.isFinishedOrCancelled() }
        }

    val filteredPassengerBookings: List<Booking>
        get() = when (selectedFilter) {
            TripHistoryFilter.ALL -> passengerBookings
            TripHistoryFilter.ACTIVE -> passengerBookings.filter {
                !it.isFinishedOrCancelled(passengerRoutesById[it.routeId])
            }
            TripHistoryFilter.FINISHED -> passengerBookings.filter {
                it.isFinishedOrCancelled(passengerRoutesById[it.routeId])
            }
        }

    val totalCount: Int
        get() = if (role == UserRole.DRIVER) driverRoutes.size else passengerBookings.size

    val isFilteredListEmpty: Boolean
        get() = if (role == UserRole.DRIVER) {
            filteredDriverRoutes.isEmpty()
        } else {
            filteredPassengerBookings.isEmpty()
        }
}

private fun TripRoute.isFinishedOrCancelled(): Boolean =
    status == RouteStatus.COMPLETED || status == RouteStatus.CANCELLED

private fun Booking.isFinishedOrCancelled(route: TripRoute?): Boolean =
    status == BookingStatus.CANCELLED ||
        status == BookingStatus.FAILED ||
        status == BookingStatus.REFUNDED ||
        route?.status == RouteStatus.COMPLETED ||
        route?.status == RouteStatus.CANCELLED

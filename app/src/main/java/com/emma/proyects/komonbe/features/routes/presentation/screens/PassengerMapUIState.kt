package com.emma.proyects.komonbe.features.routes.presentation.screens

import com.emma.proyects.komonbe.features.bookings.domain.entities.Booking
import com.emma.proyects.komonbe.features.routes.domain.entities.LatLngPoint
import com.emma.proyects.komonbe.features.routes.domain.entities.PlacePreset
import com.emma.proyects.komonbe.features.routes.domain.entities.RouteMatch
import java.util.Locale

enum class MapPointTarget {
    ORIGIN,
    DESTINATION,
}

data class PassengerMapUIState(
    val originLabel: String = DEFAULT_ORIGIN.label,
    val originPoint: LatLngPoint = DEFAULT_ORIGIN.point,
    val isResolvingOrigin: Boolean = false,
    val destinationLabel: String = DEFAULT_DESTINATION.label,
    val destinationPoint: LatLngPoint = DEFAULT_DESTINATION.point,
    val isResolvingDestination: Boolean = false,
    val activePointTarget: MapPointTarget = MapPointTarget.ORIGIN,
    val desiredHour: Int = 19,
    val desiredMinute: Int = 30,
    val maxWalkMeters: Int = 500,
    val requestedSeats: Int = 1,
    val presets: List<PlacePreset> = DEFAULT_CHIAPAS_PRESETS,
    val isLoading: Boolean = false,
    val hasSearched: Boolean = false,
    val results: List<RouteMatch> = emptyList(),
    val selectedRouteId: Int? = null,
    val detailMatch: RouteMatch? = null,
    val isReserving: Boolean = false,
    val reservationError: String? = null,
    val createdBooking: Booking? = null,
    val error: String? = null,
    val infoNotice: String? = null,
    val cameraFocusTrigger: Int = 0,
    val hasInitializedGps: Boolean = false,
    val hasUserMovedOrigin: Boolean = false,
) {
    val selectedMatch: RouteMatch?
        get() = results.firstOrNull { it.routeId == selectedRouteId } ?: results.firstOrNull()

    val formattedArrivalTime: String
        get() {
            val period = if (desiredHour >= 12) "PM" else "AM"
            val hour12 = when {
                desiredHour == 0 -> 12
                desiredHour > 12 -> desiredHour - 12
                else -> desiredHour
            }
            return String.format(Locale.US, "%02d:%02d %s", hour12, desiredMinute, period)
        }

    companion object {
        val DEFAULT_ORIGIN = PlacePreset(
            label = "5a Norte / Plaza Las Américas",
            point = LatLngPoint(lat = 16.7592, lng = -93.1445),
        )

        val DEFAULT_DESTINATION = PlacePreset(
            label = "Libramiento Sur / Terán",
            point = LatLngPoint(lat = 16.7372, lng = -93.1538),
        )

        val DEFAULT_CHIAPAS_PRESETS = listOf(
            DEFAULT_ORIGIN,
            PlacePreset(
                label = "Parque Central Tuxtla",
                point = LatLngPoint(lat = 16.7530, lng = -93.1157),
            ),
            PlacePreset(
                label = "Plaza Cristal",
                point = LatLngPoint(lat = 16.7544, lng = -93.1490),
            ),
            DEFAULT_DESTINATION,
            PlacePreset(
                label = "Suchiapa Centro",
                point = LatLngPoint(lat = 16.6214, lng = -93.0992),
            ),
            PlacePreset(
                label = "UP Chiapas (Suchiapa)",
                point = LatLngPoint(lat = 16.6156, lng = -93.0906),
            ),
        )
    }
}

package com.emma.proyects.komonbe.features.routes.presentation.screens

import com.emma.proyects.komonbe.features.routes.domain.entities.LatLngPoint
import com.emma.proyects.komonbe.features.routes.domain.entities.PlacePreset
import com.emma.proyects.komonbe.features.routes.domain.entities.RoutePreview
import com.emma.proyects.komonbe.features.routes.domain.entities.TripRoute
import java.util.Locale

data class DriverWaypoint(
    val letter: Char,
    val point: LatLngPoint,
    val label: String,
    val isResolving: Boolean = false,
)

sealed interface DriverPointTarget {
    data object Origin : DriverPointTarget
    data class Waypoint(val index: Int) : DriverPointTarget
    data object Destination : DriverPointTarget
}

data class DriverMapUIState(
    val originLabel: String = DEFAULT_DRIVER_ORIGIN.label,
    val originPoint: LatLngPoint = DEFAULT_DRIVER_ORIGIN.point,
    val isResolvingOrigin: Boolean = false,
    val destinationLabel: String = DEFAULT_DRIVER_DESTINATION.label,
    val destinationPoint: LatLngPoint = DEFAULT_DRIVER_DESTINATION.point,
    val isResolvingDestination: Boolean = false,
    val waypoints: List<DriverWaypoint> = emptyList(),
    val activeDriverTarget: DriverPointTarget = DriverPointTarget.Destination,
    val departureHour: Int = 7,
    val departureMinute: Int = 0,
    val availableSeats: Int = 4,
    val presets: List<PlacePreset> = PassengerMapUIState.DEFAULT_CHIAPAS_PRESETS,
    val preview: RoutePreview? = null,
    val isPreviewLoading: Boolean = false,
    val isPublishing: Boolean = false,
    val activeRoutesCount: Int = 0,
    val publishedRoute: TripRoute? = null,
    val infoNotice: String? = null,
    val error: String? = null,
    val cameraFocusTrigger: Int = 0,
    val hasInitializedGps: Boolean = false,
    val hasUserMovedOrigin: Boolean = false,
) {
    val activePointTarget: MapPointTarget
        get() = when (activeDriverTarget) {
            DriverPointTarget.Origin -> MapPointTarget.ORIGIN
            is DriverPointTarget.Waypoint,
            DriverPointTarget.Destination,
            -> MapPointTarget.DESTINATION
        }

    val canAddWaypoint: Boolean
        get() = waypoints.size < 26

    val nextWaypointLetter: Char
        get() = ('A'.code + waypoints.size).toChar()

    val formattedDepartureTime: String
        get() = formatClock12(departureHour, departureMinute)

    val formattedEstimatedArrival: String
        get() {
            val totalMinutes = (departureHour * 60) + departureMinute + ((preview?.durationSeconds ?: 1800) / 60)
            val wrapped = ((totalMinutes % (24 * 60)) + (24 * 60)) % (24 * 60)
            return formatClock12(wrapped / 60, wrapped % 60)
        }

    val distanceKm: Double
        get() = (preview?.distanceMeters ?: 0) / 1000.0

    val prorationDivisor: Int
        get() = availableSeats.coerceIn(1, 4) + 1

    private fun formatClock12(hour24: Int, minute: Int): String {
        val period = if (hour24 >= 12) "PM" else "AM"
        val hour12 = when {
            hour24 == 0 -> 12
            hour24 > 12 -> hour24 - 12
            else -> hour24
        }
        return String.format(Locale.US, "%02d:%02d %s", hour12, minute, period)
    }

    companion object {
        val DEFAULT_DRIVER_ORIGIN = PlacePreset(
            label = "Parque Central Tuxtla",
            point = LatLngPoint(lat = 16.7530, lng = -93.1157),
        )

        val DEFAULT_DRIVER_DESTINATION = PlacePreset(
            label = "Suchiapa Centro",
            point = LatLngPoint(lat = 16.6214, lng = -93.0992),
        )
    }
}

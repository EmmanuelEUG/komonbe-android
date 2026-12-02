package com.emma.proyects.komonbe.features.routes.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emma.proyects.komonbe.features.routes.domain.entities.LatLngPoint
import com.emma.proyects.komonbe.features.routes.domain.entities.PlacePreset
import com.emma.proyects.komonbe.features.routes.domain.entities.RouteMatch
import com.emma.proyects.komonbe.features.routes.domain.entities.RouteSearchFilter
import com.emma.proyects.komonbe.features.routes.domain.usecases.SearchRoutesUseCase
import com.emma.proyects.komonbe.features.routes.domain.utils.RouteFormatters
import com.emma.proyects.komonbe.features.routes.presentation.screens.MapPointTarget
import com.emma.proyects.komonbe.features.routes.presentation.screens.PassengerMapUIState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class PassengerMapViewModel @Inject constructor(
    private val searchRoutesUseCase: SearchRoutesUseCase,
) : ViewModel() {

    private val initialTargetTime = LocalTime.now().plusHours(2)

    private val _uiState = MutableStateFlow(
        PassengerMapUIState(
            desiredHour = initialTargetTime.hour,
            desiredMinute = (initialTargetTime.minute / 15) * 15,
        ),
    )
    val uiState = _uiState.asStateFlow()

    fun selectPointTarget(target: MapPointTarget) {
        _uiState.update { it.copy(activePointTarget = target) }
    }

    fun onMapTapped(point: LatLngPoint) {
        val coordLabel = String.format(
            Locale.US,
            "Punto %s (%.4f, %.4f)",
            if (_uiState.value.activePointTarget == MapPointTarget.ORIGIN) "A" else "B",
            point.lat,
            point.lng,
        )
        _uiState.update { state ->
            when (state.activePointTarget) {
                MapPointTarget.ORIGIN -> state.copy(
                    originPoint = point,
                    originLabel = coordLabel,
                    activePointTarget = MapPointTarget.DESTINATION,
                    error = null,
                )
                MapPointTarget.DESTINATION -> state.copy(
                    destinationPoint = point,
                    destinationLabel = coordLabel,
                    error = null,
                )
            }
        }
    }

    fun selectPreset(preset: PlacePreset) {
        _uiState.update { state ->
            when (state.activePointTarget) {
                MapPointTarget.ORIGIN -> state.copy(
                    originPoint = preset.point,
                    originLabel = preset.label,
                    activePointTarget = MapPointTarget.DESTINATION,
                    cameraFocusTrigger = state.cameraFocusTrigger + 1,
                    error = null,
                )
                MapPointTarget.DESTINATION -> state.copy(
                    destinationPoint = preset.point,
                    destinationLabel = preset.label,
                    cameraFocusTrigger = state.cameraFocusTrigger + 1,
                    error = null,
                )
            }
        }
    }

    fun swapOriginAndDestination() {
        _uiState.update { state ->
            state.copy(
                originLabel = state.destinationLabel,
                originPoint = state.destinationPoint,
                destinationLabel = state.originLabel,
                destinationPoint = state.originPoint,
                cameraFocusTrigger = state.cameraFocusTrigger + 1,
                error = null,
            )
        }
    }

    fun onArrivalTimeSelected(hour: Int, minute: Int) {
        _uiState.update {
            it.copy(
                desiredHour = hour.coerceIn(0, 23),
                desiredMinute = minute.coerceIn(0, 59),
                error = null,
            )
        }
    }

    fun onWalkRadiusSelected(meters: Int) {
        _uiState.update {
            it.copy(
                maxWalkMeters = meters,
                error = null,
            )
        }
    }

    fun onSeatsSelected(seats: Int) {
        _uiState.update {
            it.copy(
                requestedSeats = seats.coerceIn(1, 4),
                error = null,
            )
        }
    }

    fun onCenterMapClick() {
        _uiState.update { it.copy(cameraFocusTrigger = it.cameraFocusTrigger + 1) }
    }

    fun selectRoute(routeId: Int) {
        _uiState.update {
            it.copy(
                selectedRouteId = routeId,
                cameraFocusTrigger = it.cameraFocusTrigger + 1,
            )
        }
    }

    fun expandWalkRadiusAndRetry() {
        val currentMeters = _uiState.value.maxWalkMeters
        val nextMeters = when {
            currentMeters < 500 -> 500
            currentMeters < 1000 -> 1000
            else -> 2000
        }
        _uiState.update { it.copy(maxWalkMeters = nextMeters) }
        searchRoutes()
    }

    fun onReservePreviewClick(match: RouteMatch) {
        _uiState.update {
            it.copy(
                infoNotice = "Siguiente avance: Detalle de subtramo (${RouteFormatters.formatKm(match.subDistanceKm)}) y reserva por ${RouteFormatters.formatMxn(match.totalSeatPrice)} MXN al abordar.",
            )
        }
    }

    fun dismissInfoNotice() {
        _uiState.update { it.copy(infoNotice = null) }
    }

    fun searchRoutes() {
        val snapshot = _uiState.value
        if (snapshot.isLoading) return

        val desiredArrivalIso = buildNextArrivalInstantIso(
            hour = snapshot.desiredHour,
            minute = snapshot.desiredMinute,
        )

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    error = null,
                    infoNotice = null,
                )
            }

            val result = searchRoutesUseCase(
                RouteSearchFilter(
                    origin = snapshot.originPoint,
                    destination = snapshot.destinationPoint,
                    desiredArrivalTimeIso = desiredArrivalIso,
                    maxWalkMeters = snapshot.maxWalkMeters,
                    seats = snapshot.requestedSeats,
                ),
            )

            _uiState.update { state ->
                result.fold(
                    onSuccess = { matches ->
                        state.copy(
                            isLoading = false,
                            hasSearched = true,
                            results = matches,
                            selectedRouteId = matches.firstOrNull()?.routeId,
                            error = null,
                            cameraFocusTrigger = state.cameraFocusTrigger + 1,
                        )
                    },
                    onFailure = { throwable ->
                        state.copy(
                            isLoading = false,
                            hasSearched = true,
                            results = emptyList(),
                            selectedRouteId = null,
                            error = throwable.message ?: "No se pudieron buscar rutas compatibles",
                        )
                    },
                )
            }
        }
    }

    internal fun buildNextArrivalInstantIso(
        hour: Int,
        minute: Int,
        zoneId: ZoneId = ZoneId.systemDefault(),
        now: ZonedDateTime = ZonedDateTime.now(zoneId),
    ): String {
        val targetTime = LocalTime.of(hour.coerceIn(0, 23), minute.coerceIn(0, 59))
        val targetDate = if (!targetTime.isAfter(now.toLocalTime())) {
            LocalDate.from(now).plusDays(1)
        } else {
            LocalDate.from(now)
        }
        return ZonedDateTime.of(targetDate, targetTime, zoneId)
            .toInstant()
            .let { instant: Instant -> instant.toString() }
    }
}

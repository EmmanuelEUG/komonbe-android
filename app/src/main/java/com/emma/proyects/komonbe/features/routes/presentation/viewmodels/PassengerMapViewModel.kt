package com.emma.proyects.komonbe.features.routes.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emma.proyects.komonbe.core.hardware.gps.domain.usecases.GetLastKnownGpsUseCase
import com.emma.proyects.komonbe.core.hardware.gps.domain.usecases.ObserveGpsLocationUseCase
import com.emma.proyects.komonbe.core.hardware.haptics.domain.model.HapticFeedbackType
import com.emma.proyects.komonbe.core.hardware.haptics.domain.usecases.TriggerHapticFeedbackUseCase
import com.emma.proyects.komonbe.features.bookings.domain.entities.CreateBookingParams
import com.emma.proyects.komonbe.features.bookings.domain.usecases.ReserveSeatUseCase
import com.emma.proyects.komonbe.features.routes.domain.entities.LatLngPoint
import com.emma.proyects.komonbe.features.routes.domain.entities.PlacePreset
import com.emma.proyects.komonbe.features.routes.domain.entities.RouteMatch
import com.emma.proyects.komonbe.features.routes.domain.entities.RouteSearchFilter
import com.emma.proyects.komonbe.features.routes.domain.usecases.SearchRoutesUseCase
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
    private val reserveSeatUseCase: ReserveSeatUseCase,
    private val getLastKnownGpsUseCase: GetLastKnownGpsUseCase,
    private val observeGpsLocationUseCase: ObserveGpsLocationUseCase,
    private val triggerHapticFeedbackUseCase: TriggerHapticFeedbackUseCase,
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
                    hasUserMovedOrigin = true,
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

    fun onOriginDragged(point: LatLngPoint) {
        val coordLabel = String.format(Locale.US, "Punto A (%.4f, %.4f)", point.lat, point.lng)
        _uiState.update {
            it.copy(
                originPoint = point,
                originLabel = coordLabel,
                hasUserMovedOrigin = true,
                error = null,
            )
        }
    }

    fun onDestinationDragged(point: LatLngPoint) {
        val coordLabel = String.format(Locale.US, "Punto B (%.4f, %.4f)", point.lat, point.lng)
        _uiState.update {
            it.copy(
                destinationPoint = point,
                destinationLabel = coordLabel,
                error = null,
            )
        }
    }

    fun onOriginMarkerClicked() {
        _uiState.update {
            it.copy(
                activePointTarget = MapPointTarget.ORIGIN,
                infoNotice = "Punto A seleccionado: arrastra el pin o toca el mapa para moverlo.",
            )
        }
    }

    fun onDestinationMarkerClicked() {
        _uiState.update {
            it.copy(
                activePointTarget = MapPointTarget.DESTINATION,
                infoNotice = "Punto B seleccionado: arrastra el pin o toca el mapa para moverlo.",
            )
        }
    }

    fun selectPreset(preset: PlacePreset) {
        _uiState.update { state ->
            when (state.activePointTarget) {
                MapPointTarget.ORIGIN -> state.copy(
                    originPoint = preset.point,
                    originLabel = preset.label,
                    activePointTarget = MapPointTarget.DESTINATION,
                    hasUserMovedOrigin = true,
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
                hasUserMovedOrigin = true,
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

    fun initializeOriginWithGps() {
        if (_uiState.value.hasUserMovedOrigin || _uiState.value.hasInitializedGps) return
        resolveAndApplyGpsAsOrigin(force = false)
    }

    fun onCenterMapClick() {
        resolveAndApplyGpsAsOrigin(force = true)
    }

    private fun resolveAndApplyGpsAsOrigin(force: Boolean) {
        val quick = getLastKnownGpsUseCase()
        if (quick != null) {
            applyGpsOrigin(quick.point, force = force)
            return
        }
        viewModelScope.launch {
            val fresh = observeGpsLocationUseCase.resolveCurrentLocation()
            if (fresh != null) {
                applyGpsOrigin(fresh.point, force = force)
            } else {
                _uiState.update { it.copy(cameraFocusTrigger = it.cameraFocusTrigger + 1) }
            }
        }
    }

    private fun applyGpsOrigin(point: LatLngPoint, force: Boolean) {
        _uiState.update { state ->
            if (!force && state.hasUserMovedOrigin) {
                state.copy(hasInitializedGps = true)
            } else {
                state.copy(
                    originPoint = point,
                    originLabel = "Mi ubicación actual",
                    activePointTarget = MapPointTarget.DESTINATION,
                    hasInitializedGps = true,
                    hasUserMovedOrigin = false,
                    cameraFocusTrigger = state.cameraFocusTrigger + 1,
                    error = null,
                )
            }
        }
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

    fun openTripDetailSheet(match: RouteMatch) {
        _uiState.update {
            it.copy(
                selectedRouteId = match.routeId,
                detailMatch = match,
                reservationError = null,
                error = null,
            )
        }
    }

    fun dismissTripDetailSheet() {
        if (_uiState.value.isReserving) return
        _uiState.update {
            it.copy(
                detailMatch = null,
                reservationError = null,
            )
        }
    }

    fun confirmReservation() {
        val snapshot = _uiState.value
        val match = snapshot.detailMatch ?: return
        if (snapshot.isReserving) return

        viewModelScope.launch {
            _uiState.update { it.copy(isReserving = true, reservationError = null) }
            val result = reserveSeatUseCase(
                CreateBookingParams(
                    routeId = match.routeId,
                    pickupPoint = match.pickupPoint,
                    dropoffPoint = match.dropoffPoint,
                    pickupLabel = snapshot.originLabel,
                    dropoffLabel = snapshot.destinationLabel,
                ),
            )
            _uiState.update { state ->
                result.fold(
                    onSuccess = { booking ->
                        viewModelScope.launch {
                            triggerHapticFeedbackUseCase(HapticFeedbackType.BOOKING_RESERVED)
                        }
                        state.copy(
                            isReserving = false,
                            detailMatch = null,
                            reservationError = null,
                            createdBooking = booking,
                            infoNotice = "Asiento reservado (#${booking.bookingId}). Pagas al abordar con QR CoDi.",
                        )
                    },
                    onFailure = { throwable ->
                        state.copy(
                            isReserving = false,
                            reservationError = throwable.message ?: "No se pudo completar la reserva",
                        )
                    },
                )
            }
        }
    }

    fun consumeCreatedBooking() {
        _uiState.update { it.copy(createdBooking = null) }
    }

    fun dismissInfoNotice() {
        _uiState.update { it.copy(infoNotice = null) }
    }

    fun searchRoutes() {
        val snapshot = _uiState.value
        if (snapshot.isLoading) return
        if (snapshot.originPoint == snapshot.destinationPoint) {
            _uiState.update {
                it.copy(error = "El punto de origen (A) y destino (B) deben ser distintos")
            }
            return
        }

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

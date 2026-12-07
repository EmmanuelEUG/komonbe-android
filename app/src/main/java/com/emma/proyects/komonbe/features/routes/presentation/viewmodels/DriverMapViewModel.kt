package com.emma.proyects.komonbe.features.routes.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emma.proyects.komonbe.core.hardware.gps.domain.usecases.GetLastKnownGpsUseCase
import com.emma.proyects.komonbe.features.auth.domain.usecases.ObserveSessionUseCase
import com.emma.proyects.komonbe.features.routes.domain.entities.CreateRouteParams
import com.emma.proyects.komonbe.features.routes.domain.entities.LatLngPoint
import com.emma.proyects.komonbe.features.routes.domain.entities.PlacePreset
import com.emma.proyects.komonbe.features.routes.domain.entities.RoutePreviewParams
import com.emma.proyects.komonbe.features.routes.domain.usecases.GetDriverRoutesUseCase
import com.emma.proyects.komonbe.features.routes.domain.usecases.PreviewRouteUseCase
import com.emma.proyects.komonbe.features.routes.domain.usecases.PublishRouteUseCase
import com.emma.proyects.komonbe.features.routes.presentation.screens.DriverMapUIState
import com.emma.proyects.komonbe.features.routes.presentation.screens.MapPointTarget
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class DriverMapViewModel @Inject constructor(
    private val previewRouteUseCase: PreviewRouteUseCase,
    private val publishRouteUseCase: PublishRouteUseCase,
    private val getDriverRoutesUseCase: GetDriverRoutesUseCase,
    private val observeSessionUseCase: ObserveSessionUseCase,
    private val getLastKnownGpsUseCase: GetLastKnownGpsUseCase,
) : ViewModel() {

    private val defaultDeparture = LocalTime.now().plusHours(1)

    private val _uiState = MutableStateFlow(
        DriverMapUIState(
            departureHour = defaultDeparture.hour,
            departureMinute = (defaultDeparture.minute / 15) * 15,
        ),
    )
    val uiState = _uiState.asStateFlow()

    private var previewJob: Job? = null

    init {
        loadInitialContext()
        refreshPreview()
    }

    private fun loadInitialContext() {
        viewModelScope.launch {
            val savedSeats = observeSessionUseCase().firstOrNull()
                ?.user
                ?.vehicle
                ?.passengerCapacity
                ?.coerceIn(1, 4)
            if (savedSeats != null) {
                _uiState.update { it.copy(availableSeats = savedSeats) }
            }
            refreshActiveRoutesCount()
        }
    }

    fun refreshActiveRoutesCount() {
        viewModelScope.launch {
            getDriverRoutesUseCase().onSuccess { routes ->
                _uiState.update { it.copy(activeRoutesCount = routes.size) }
            }
        }
    }

    fun selectPointTarget(target: MapPointTarget) {
        _uiState.update { it.copy(activePointTarget = target) }
    }

    fun onMapTapped(point: LatLngPoint) {
        val label = String.format(
            Locale.US,
            "%s (%.4f, %.4f)",
            if (_uiState.value.activePointTarget == MapPointTarget.ORIGIN) "Origen" else "Destino",
            point.lat,
            point.lng,
        )
        _uiState.update { state ->
            when (state.activePointTarget) {
                MapPointTarget.ORIGIN -> state.copy(
                    originPoint = point,
                    originLabel = label,
                    activePointTarget = MapPointTarget.DESTINATION,
                    error = null,
                    cameraFocusTrigger = state.cameraFocusTrigger + 1,
                )
                MapPointTarget.DESTINATION -> state.copy(
                    destinationPoint = point,
                    destinationLabel = label,
                    error = null,
                    cameraFocusTrigger = state.cameraFocusTrigger + 1,
                )
            }
        }
        refreshPreview()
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
        refreshPreview()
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
        refreshPreview()
    }

    fun onCenterMapOnGps() {
        val sample = getLastKnownGpsUseCase()
        if (sample != null && _uiState.value.activePointTarget == MapPointTarget.ORIGIN) {
            _uiState.update {
                it.copy(
                    originPoint = sample.point,
                    originLabel = "Mi ubicación actual",
                    cameraFocusTrigger = it.cameraFocusTrigger + 1,
                    error = null,
                )
            }
            refreshPreview()
        } else {
            _uiState.update { it.copy(cameraFocusTrigger = it.cameraFocusTrigger + 1) }
        }
    }

    fun onDepartureTimeSelected(hour: Int, minute: Int) {
        _uiState.update {
            it.copy(
                departureHour = hour.coerceIn(0, 23),
                departureMinute = minute.coerceIn(0, 59),
                error = null,
            )
        }
    }

    fun onSeatsSelected(seats: Int) {
        _uiState.update {
            it.copy(
                availableSeats = seats.coerceIn(1, 4),
                error = null,
            )
        }
    }

    fun refreshPreview() {
        val snapshot = _uiState.value
        previewJob?.cancel()
        previewJob = viewModelScope.launch {
            _uiState.update { it.copy(isPreviewLoading = true) }
            val result = previewRouteUseCase(
                RoutePreviewParams(
                    origin = snapshot.originPoint,
                    destination = snapshot.destinationPoint,
                ),
            )
            _uiState.update { state ->
                result.fold(
                    onSuccess = { preview ->
                        state.copy(
                            isPreviewLoading = false,
                            preview = preview,
                            cameraFocusTrigger = state.cameraFocusTrigger + 1,
                        )
                    },
                    onFailure = {
                        state.copy(isPreviewLoading = false)
                    },
                )
            }
        }
    }

    fun publishRoute() {
        val snapshot = _uiState.value
        if (snapshot.isPublishing) return
        if (snapshot.originPoint == snapshot.destinationPoint) {
            _uiState.update { it.copy(error = "El origen y destino no pueden ser iguales") }
            return
        }

        val departureIso = buildNextDepartureInstantIso(
            hour = snapshot.departureHour,
            minute = snapshot.departureMinute,
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isPublishing = true, error = null) }
            val result = publishRouteUseCase(
                CreateRouteParams(
                    originName = snapshot.originLabel,
                    destinationName = snapshot.destinationLabel,
                    origin = snapshot.originPoint,
                    destination = snapshot.destinationPoint,
                    departureTimeIso = departureIso,
                    availableSeats = snapshot.availableSeats,
                ),
            )
            _uiState.update { state ->
                result.fold(
                    onSuccess = { created ->
                        state.copy(
                            isPublishing = false,
                            activeRoutesCount = state.activeRoutesCount + 1,
                            publishedRoute = created,
                            error = null,
                        )
                    },
                    onFailure = { throwable ->
                        state.copy(
                            isPublishing = false,
                            error = throwable.message ?: "No se pudo publicar la ruta",
                        )
                    },
                )
            }
        }
    }

    fun consumePublishedRoute() {
        _uiState.update { it.copy(publishedRoute = null) }
    }

    internal fun buildNextDepartureInstantIso(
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
        return ZonedDateTime.of(targetDate, targetTime, zoneId).toInstant().toString()
    }
}

package com.emma.proyects.komonbe.features.routes.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emma.proyects.komonbe.core.hardware.gps.domain.usecases.GetLastKnownGpsUseCase
import com.emma.proyects.komonbe.core.hardware.gps.domain.usecases.ObserveGpsLocationUseCase
import com.emma.proyects.komonbe.features.auth.domain.usecases.ObserveSessionUseCase
import com.emma.proyects.komonbe.features.routes.domain.entities.CreateRouteParams
import com.emma.proyects.komonbe.features.routes.domain.entities.LatLngPoint
import com.emma.proyects.komonbe.features.routes.domain.entities.PlacePreset
import com.emma.proyects.komonbe.features.routes.domain.entities.RoutePreviewParams
import com.emma.proyects.komonbe.features.routes.domain.entities.RouteStatus
import com.emma.proyects.komonbe.features.routes.domain.usecases.GetDriverRoutesUseCase
import com.emma.proyects.komonbe.features.routes.domain.usecases.PreviewRouteUseCase
import com.emma.proyects.komonbe.features.routes.domain.usecases.PublishRouteUseCase
import com.emma.proyects.komonbe.features.routes.presentation.screens.DriverMapUIState
import com.emma.proyects.komonbe.features.routes.presentation.screens.DriverPointTarget
import com.emma.proyects.komonbe.features.routes.presentation.screens.DriverWaypoint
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
    private val observeGpsLocationUseCase: ObserveGpsLocationUseCase,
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
                val activeCount = routes.count {
                    it.route.status != RouteStatus.CANCELLED && it.route.status != RouteStatus.COMPLETED
                }
                _uiState.update { it.copy(activeRoutesCount = activeCount) }
            }
        }
    }

    fun selectPointTarget(target: MapPointTarget) {
        selectDriverTarget(
            when (target) {
                MapPointTarget.ORIGIN -> DriverPointTarget.Origin
                MapPointTarget.DESTINATION -> DriverPointTarget.Destination
            },
        )
    }

    fun selectDriverTarget(target: DriverPointTarget) {
        val hint = when (target) {
            DriverPointTarget.Origin -> "Toca el mapa para mover Origen o arrastra el pin"
            DriverPointTarget.Destination -> "Toca el mapa para mover Destino o arrastra el pin"
            is DriverPointTarget.Waypoint -> {
                val letter = _uiState.value.waypoints.getOrNull(target.index)?.letter ?: 'A'
                "Toca el mapa para mover el punto $letter o arrastra su pin"
            }
        }
        _uiState.update {
            it.copy(
                activeDriverTarget = target,
                infoNotice = hint,
            )
        }
    }

    fun onMapTapped(point: LatLngPoint) {
        _uiState.update { state ->
            when (val target = state.activeDriverTarget) {
                DriverPointTarget.Origin -> {
                    val label = String.format(Locale.US, "Origen (%.4f, %.4f)", point.lat, point.lng)
                    state.copy(
                        originPoint = point,
                        originLabel = label,
                        activeDriverTarget = DriverPointTarget.Destination,
                        hasUserMovedOrigin = true,
                        infoNotice = null,
                        error = null,
                    )
                }
                DriverPointTarget.Destination -> {
                    val label = String.format(Locale.US, "Destino (%.4f, %.4f)", point.lat, point.lng)
                    state.copy(
                        destinationPoint = point,
                        destinationLabel = label,
                        infoNotice = null,
                        error = null,
                    )
                }
                is DriverPointTarget.Waypoint -> {
                    val updated = state.waypoints.toMutableList()
                    val existing = updated.getOrNull(target.index)
                    if (existing != null) {
                        val wpLabel = String.format(
                            Locale.US,
                            "Punto %s (%.4f, %.4f)",
                            existing.letter,
                            point.lat,
                            point.lng,
                        )
                        updated[target.index] = existing.copy(point = point, label = wpLabel)
                    }
                    state.copy(
                        waypoints = updated,
                        infoNotice = null,
                        error = null,
                    )
                }
            }
        }
        refreshPreview()
    }

    fun onOriginDragged(point: LatLngPoint) {
        val label = String.format(Locale.US, "Origen (%.4f, %.4f)", point.lat, point.lng)
        _uiState.update {
            it.copy(
                originPoint = point,
                originLabel = label,
                hasUserMovedOrigin = true,
                infoNotice = null,
                error = null,
            )
        }
        refreshPreview()
    }

    fun onDestinationDragged(point: LatLngPoint) {
        val label = String.format(Locale.US, "Destino (%.4f, %.4f)", point.lat, point.lng)
        _uiState.update {
            it.copy(
                destinationPoint = point,
                destinationLabel = label,
                infoNotice = null,
                error = null,
            )
        }
        refreshPreview()
    }

    fun onWaypointDragged(letterId: String, point: LatLngPoint) {
        val letterChar = letterId.firstOrNull() ?: return
        _uiState.update { state ->
            val updated = state.waypoints.map { wp ->
                if (wp.letter == letterChar) {
                    val label = String.format(Locale.US, "Punto %s (%.4f, %.4f)", wp.letter, point.lat, point.lng)
                    wp.copy(point = point, label = label)
                } else {
                    wp
                }
            }
            state.copy(waypoints = updated, infoNotice = null, error = null)
        }
        refreshPreview()
    }

    fun onWaypointPinTapped(letterId: String) {
        val letterChar = letterId.firstOrNull() ?: return
        val idx = _uiState.value.waypoints.indexOfFirst { it.letter == letterChar }
        if (idx >= 0) {
            selectDriverTarget(DriverPointTarget.Waypoint(idx))
        }
    }

    fun addWaypoint() {
        val current = _uiState.value
        if (!current.canAddWaypoint) return

        val anchorA = current.waypoints.lastOrNull()?.point ?: current.originPoint
        val anchorB = current.destinationPoint
        val midPoint = LatLngPoint(
            lat = (anchorA.lat + anchorB.lat) / 2.0,
            lng = (anchorA.lng + anchorB.lng) / 2.0,
        )
        val letter = current.nextWaypointLetter
        val newIndex = current.waypoints.size
        val wp = DriverWaypoint(
            letter = letter,
            point = midPoint,
            label = "Desvío $letter",
        )
        _uiState.update { state ->
            state.copy(
                waypoints = state.waypoints + wp,
                activeDriverTarget = DriverPointTarget.Waypoint(newIndex),
                infoNotice = "Punto $letter agregado: toca el mapa o arrástralo para ajustar la ruta.",
                error = null,
            )
        }
        refreshPreview()
    }

    fun removeWaypoint(index: Int) {
        val current = _uiState.value
        if (index !in current.waypoints.indices) return
        val renumbered = current.waypoints
            .filterIndexed { i, _ -> i != index }
            .mapIndexed { idx, wp ->
                val newLetter = ('A'.code + idx).toChar()
                val newLabel = if (wp.label.startsWith("Desvío ")) {
                    "Desvío $newLetter"
                } else {
                    wp.label.replace(Regex("^Punto [A-Z]"), "Punto $newLetter")
                }
                wp.copy(letter = newLetter, label = newLabel)
            }
        _uiState.update { state ->
            state.copy(
                waypoints = renumbered,
                activeDriverTarget = DriverPointTarget.Destination,
                infoNotice = null,
                error = null,
            )
        }
        refreshPreview()
    }

    fun selectPreset(preset: PlacePreset) {
        _uiState.update { state ->
            when (val target = state.activeDriverTarget) {
                DriverPointTarget.Origin -> state.copy(
                    originPoint = preset.point,
                    originLabel = preset.label,
                    activeDriverTarget = DriverPointTarget.Destination,
                    hasUserMovedOrigin = true,
                    cameraFocusTrigger = state.cameraFocusTrigger + 1,
                    error = null,
                )
                DriverPointTarget.Destination -> state.copy(
                    destinationPoint = preset.point,
                    destinationLabel = preset.label,
                    cameraFocusTrigger = state.cameraFocusTrigger + 1,
                    error = null,
                )
                is DriverPointTarget.Waypoint -> {
                    val updated = state.waypoints.toMutableList()
                    val existing = updated.getOrNull(target.index)
                    if (existing != null) {
                        updated[target.index] = existing.copy(point = preset.point, label = preset.label)
                    }
                    state.copy(
                        waypoints = updated,
                        cameraFocusTrigger = state.cameraFocusTrigger + 1,
                        error = null,
                    )
                }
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
                waypoints = state.waypoints.reversed().mapIndexed { idx, wp ->
                    wp.copy(letter = ('A'.code + idx).toChar())
                },
                hasUserMovedOrigin = true,
                cameraFocusTrigger = state.cameraFocusTrigger + 1,
                error = null,
            )
        }
        refreshPreview()
    }

    fun initializeOriginWithGps() {
        if (_uiState.value.hasUserMovedOrigin || _uiState.value.hasInitializedGps) return
        resolveAndApplyGpsAsOrigin(force = false)
    }

    fun onCenterMapOnGps() {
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
        var applied = false
        _uiState.update { state ->
            if (!force && state.hasUserMovedOrigin) {
                state.copy(hasInitializedGps = true)
            } else {
                applied = true
                state.copy(
                    originPoint = point,
                    originLabel = "Mi ubicación actual",
                    activeDriverTarget = DriverPointTarget.Destination,
                    hasInitializedGps = true,
                    hasUserMovedOrigin = false,
                    cameraFocusTrigger = state.cameraFocusTrigger + 1,
                    error = null,
                )
            }
        }
        if (applied) {
            refreshPreview()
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

    fun dismissInfoNotice() {
        _uiState.update { it.copy(infoNotice = null) }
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
                    waypoints = snapshot.waypoints.map { it.point },
                ),
            )
            _uiState.update { state ->
                result.fold(
                    onSuccess = { preview ->
                        state.copy(
                            isPreviewLoading = false,
                            preview = preview,
                            cameraFocusTrigger = if (state.preview == null) state.cameraFocusTrigger + 1 else state.cameraFocusTrigger,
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
        if (snapshot.originPoint == snapshot.destinationPoint && snapshot.waypoints.isEmpty()) {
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
                    waypoints = snapshot.waypoints.map { it.point },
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

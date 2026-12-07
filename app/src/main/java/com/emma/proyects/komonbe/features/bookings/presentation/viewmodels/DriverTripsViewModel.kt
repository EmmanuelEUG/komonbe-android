package com.emma.proyects.komonbe.features.bookings.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emma.proyects.komonbe.core.hardware.gps.domain.usecases.GetLastKnownGpsUseCase
import com.emma.proyects.komonbe.core.hardware.gps.domain.usecases.ObserveGpsLocationUseCase
import com.emma.proyects.komonbe.core.hardware.haptics.domain.model.HapticFeedbackType
import com.emma.proyects.komonbe.core.hardware.haptics.domain.usecases.TriggerHapticFeedbackUseCase
import com.emma.proyects.komonbe.features.bookings.presentation.screens.DriverTripsUIState
import com.emma.proyects.komonbe.features.notifications.domain.usecases.ObservePushAlertsUseCase
import com.emma.proyects.komonbe.features.routes.domain.entities.DriverPassengerBooking
import com.emma.proyects.komonbe.features.routes.domain.entities.DriverRouteWithBookings
import com.emma.proyects.komonbe.features.routes.domain.entities.LatLngPoint
import com.emma.proyects.komonbe.features.routes.domain.entities.LiveRouteLocation
import com.emma.proyects.komonbe.features.routes.domain.entities.RouteStatus
import com.emma.proyects.komonbe.features.routes.domain.usecases.GetDriverRoutesUseCase
import com.emma.proyects.komonbe.features.routes.domain.usecases.LiveDriverGpsUseCase
import com.emma.proyects.komonbe.features.routes.domain.usecases.UpdateRouteStatusUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DriverTripsViewModel @Inject constructor(
    private val getDriverRoutesUseCase: GetDriverRoutesUseCase,
    private val updateRouteStatusUseCase: UpdateRouteStatusUseCase,
    private val getLastKnownGpsUseCase: GetLastKnownGpsUseCase,
    private val observeGpsLocationUseCase: ObserveGpsLocationUseCase,
    private val liveDriverGpsUseCase: LiveDriverGpsUseCase,
    private val observePushAlertsUseCase: ObservePushAlertsUseCase,
    private val triggerHapticFeedbackUseCase: TriggerHapticFeedbackUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(DriverTripsUIState(isLoading = true))
    val uiState = _uiState.asStateFlow()

    private var gpsBroadcastJob: Job? = null
    private var streamingRouteId: Int? = null

    init {
        refreshRoutes()
        observePushUpdates()
    }

    private fun observePushUpdates() {
        viewModelScope.launch {
            observePushAlertsUseCase().collect { notif ->
                _uiState.update { it.copy(statusMessage = "${notif.title}: ${notif.body}") }
                refreshRoutes()
            }
        }
    }

    fun refreshRoutes() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val result = getDriverRoutesUseCase()
            result.fold(
                onSuccess = { entries ->
                    _uiState.update { state ->
                        val nextSelectedId = entries.firstOrNull { it.route.id == state.selectedRouteId }?.route?.id
                            ?: entries.firstOrNull { it.route.status == RouteStatus.IN_PROGRESS }?.route?.id
                            ?: entries.firstOrNull()?.route?.id
                        state.copy(
                            routes = entries,
                            selectedRouteId = nextSelectedId,
                            isLoading = false,
                            error = null,
                            cameraFocusTrigger = state.cameraFocusTrigger + 1,
                        )
                    }
                    syncLiveGpsPublisher()
                },
                onFailure = { throwable ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = throwable.message ?: "No se pudieron cargar tus viajes de conductor",
                        )
                    }
                },
            )
        }
    }

    fun selectRoute(routeId: Int) {
        _uiState.update {
            it.copy(
                selectedRouteId = routeId,
                error = null,
                cameraFocusTrigger = it.cameraFocusTrigger + 1,
            )
        }
        syncLiveGpsPublisher()
    }

    fun openPassengerMapPreview(passenger: DriverPassengerBooking) {
        _uiState.update { it.copy(previewPassenger = passenger) }
    }

    fun dismissPassengerMapPreview() {
        _uiState.update { it.copy(previewPassenger = null) }
    }

    fun startTrip() {
        val route = _uiState.value.activeRouteEntry?.route ?: return
        if (_uiState.value.isUpdatingStatus) return

        viewModelScope.launch {
            _uiState.update { it.copy(isUpdatingStatus = true, error = null, statusMessage = null) }
            val result = updateRouteStatusUseCase(route.id, RouteStatus.IN_PROGRESS)
            result.fold(
                onSuccess = {
                    viewModelScope.launch { triggerHapticFeedbackUseCase(HapticFeedbackType.TRIP_STARTED) }
                    _uiState.update {
                        it.copy(
                            isUpdatingStatus = false,
                            statusMessage = "Viaje iniciado • Push FCM enviado a pasajeros y GPS Firebase activo",
                        )
                    }
                    refreshRoutes()
                },
                onFailure = { throwable ->
                    _uiState.update {
                        it.copy(
                            isUpdatingStatus = false,
                            error = throwable.message ?: "No se pudo iniciar el viaje",
                        )
                    }
                },
            )
        }
    }

    fun completeTrip() {
        val route = _uiState.value.activeRouteEntry?.route ?: return
        if (_uiState.value.isUpdatingStatus) return

        viewModelScope.launch {
            _uiState.update { it.copy(isUpdatingStatus = true, error = null, statusMessage = null) }
            stopGpsPublisher(clearRouteId = route.id)
            val result = updateRouteStatusUseCase(route.id, RouteStatus.COMPLETED)
            result.fold(
                onSuccess = {
                    viewModelScope.launch { triggerHapticFeedbackUseCase(HapticFeedbackType.PAYMENT_CONFIRMED) }
                    _uiState.update {
                        it.copy(
                            isUpdatingStatus = false,
                            statusMessage = "Viaje finalizado con éxito",
                        )
                    }
                    refreshRoutes()
                },
                onFailure = { throwable ->
                    _uiState.update {
                        it.copy(
                            isUpdatingStatus = false,
                            error = throwable.message ?: "No se pudo finalizar el viaje",
                        )
                    }
                },
            )
        }
    }

    fun dismissStatusMessage() {
        _uiState.update { it.copy(statusMessage = null) }
    }

    private fun syncLiveGpsPublisher() {
        val entry: DriverRouteWithBookings? = _uiState.value.activeRouteEntry
        if (entry == null || entry.route.status != RouteStatus.IN_PROGRESS) {
            stopGpsPublisher(clearRouteId = streamingRouteId)
            return
        }

        val route = entry.route
        if (streamingRouteId == route.id && gpsBroadcastJob?.isActive == true) {
            return
        }

        gpsBroadcastJob?.cancel()
        streamingRouteId = route.id

        gpsBroadcastJob = viewModelScope.launch {
            val initialSample = getLastKnownGpsUseCase()
            val seedPoint: LatLngPoint = initialSample?.point
                ?: route.routePath.firstOrNull()
                ?: LatLngPoint(16.7530, -93.1157)
            val seedSpeed = initialSample?.speedKmh ?: 0.0

            _uiState.update { it.copy(liveDriverPoint = seedPoint, liveSpeedKmh = seedSpeed) }
            liveDriverGpsUseCase.publish(
                LiveRouteLocation(
                    routeId = route.id,
                    driverId = route.driverId,
                    lat = seedPoint.lat,
                    lng = seedPoint.lng,
                    speedKmh = seedSpeed,
                    heading = initialSample?.headingDeg ?: 0.0,
                    timestampEpochMs = System.currentTimeMillis(),
                ),
            )

            observeGpsLocationUseCase().collect { sample ->
                _uiState.update {
                    it.copy(
                        liveDriverPoint = sample.point,
                        liveSpeedKmh = sample.speedKmh,
                    )
                }
                liveDriverGpsUseCase.publish(
                    LiveRouteLocation(
                        routeId = route.id,
                        driverId = route.driverId,
                        lat = sample.point.lat,
                        lng = sample.point.lng,
                        speedKmh = sample.speedKmh,
                        heading = sample.headingDeg,
                        timestampEpochMs = System.currentTimeMillis(),
                    ),
                )
            }
        }
    }

    private fun stopGpsPublisher(clearRouteId: Int?) {
        gpsBroadcastJob?.cancel()
        gpsBroadcastJob = null
        streamingRouteId = null
        _uiState.update { it.copy(liveDriverPoint = null, liveSpeedKmh = 0.0) }
        if (clearRouteId != null) {
            viewModelScope.launch {
                liveDriverGpsUseCase.clear(clearRouteId)
            }
        }
    }

    override fun onCleared() {
        gpsBroadcastJob?.cancel()
        super.onCleared()
    }
}

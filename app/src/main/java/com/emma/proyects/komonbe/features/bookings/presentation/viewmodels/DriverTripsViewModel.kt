package com.emma.proyects.komonbe.features.bookings.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emma.proyects.komonbe.core.hardware.gps.domain.usecases.GetLastKnownGpsUseCase
import com.emma.proyects.komonbe.core.hardware.gps.domain.usecases.ObserveGpsLocationUseCase
import com.emma.proyects.komonbe.core.hardware.haptics.domain.model.HapticFeedbackType
import com.emma.proyects.komonbe.core.hardware.haptics.domain.usecases.TriggerHapticFeedbackUseCase
import com.emma.proyects.komonbe.core.hardware.qrscanner.domain.model.ScannedCodiQr
import com.emma.proyects.komonbe.core.hardware.qrscanner.domain.usecases.ScanCodiQrUseCase
import com.emma.proyects.komonbe.features.bookings.domain.usecases.RefundBookingByQrUseCase
import com.emma.proyects.komonbe.features.bookings.presentation.screens.DriverTripsUIState
import com.emma.proyects.komonbe.features.notifications.domain.usecases.ObservePushAlertsUseCase
import com.emma.proyects.komonbe.features.routes.domain.entities.DriverPassengerBooking
import com.emma.proyects.komonbe.features.routes.domain.entities.DriverRouteWithBookings
import com.emma.proyects.komonbe.features.routes.domain.entities.LatLngPoint
import com.emma.proyects.komonbe.features.routes.domain.entities.LiveRouteLocation
import com.emma.proyects.komonbe.features.routes.domain.entities.RouteStatus
import com.emma.proyects.komonbe.features.routes.domain.usecases.GetDriverRoutesUseCase
import com.emma.proyects.komonbe.features.routes.domain.usecases.LiveDriverGpsUseCase
import com.emma.proyects.komonbe.features.routes.domain.usecases.RequestRouteRefundsUseCase
import com.emma.proyects.komonbe.features.routes.domain.usecases.UpdateRouteStatusUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class DriverTripsViewModel @Inject constructor(
    private val getDriverRoutesUseCase: GetDriverRoutesUseCase,
    private val updateRouteStatusUseCase: UpdateRouteStatusUseCase,
    private val requestRouteRefundsUseCase: RequestRouteRefundsUseCase,
    private val refundBookingByQrUseCase: RefundBookingByQrUseCase,
    private val scanCodiQrUseCase: ScanCodiQrUseCase,
    private val getLastKnownGpsUseCase: GetLastKnownGpsUseCase,
    private val observeGpsLocationUseCase: ObserveGpsLocationUseCase,
    private val liveDriverGpsUseCase: LiveDriverGpsUseCase,
    private val observePushAlertsUseCase: ObservePushAlertsUseCase,
    private val triggerHapticFeedbackUseCase: TriggerHapticFeedbackUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        DriverTripsUIState(
            isLoading = true,
            hasCameraHardware = scanCodiQrUseCase.isCameraAvailable(),
        ),
    )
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
                    val ordered = entries.sortedWith(
                        compareBy<DriverRouteWithBookings> {
                            when (it.route.status) {
                                RouteStatus.IN_PROGRESS -> 0
                                RouteStatus.ACTIVE, RouteStatus.FULL -> 1
                                RouteStatus.COMPLETED -> 2
                                RouteStatus.CANCELLED -> 3
                            }
                        }.thenByDescending { it.route.id },
                    )
                    _uiState.update { state ->
                        val activeVisible = ordered.filter {
                            it.route.status != RouteStatus.CANCELLED && it.route.status != RouteStatus.COMPLETED
                        }
                        val nextSelectedId = activeVisible.firstOrNull { it.route.id == state.selectedRouteId }?.route?.id
                            ?: activeVisible.firstOrNull { it.route.status == RouteStatus.IN_PROGRESS }?.route?.id
                            ?: activeVisible.firstOrNull()?.route?.id
                        val stillValidDetail = state.isViewingDetail && activeVisible.any { it.route.id == nextSelectedId }
                        state.copy(
                            routes = ordered,
                            selectedRouteId = nextSelectedId,
                            isViewingDetail = stillValidDetail,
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

    fun openRouteDetail(routeId: Int) {
        _uiState.update {
            it.copy(
                selectedRouteId = routeId,
                isViewingDetail = true,
                error = null,
                cameraFocusTrigger = it.cameraFocusTrigger + 1,
            )
        }
        syncLiveGpsPublisher()
    }

    fun closeRouteDetail() {
        _uiState.update {
            it.copy(
                isViewingDetail = false,
                previewPassenger = null,
                error = null,
            )
        }
    }

    fun selectRoute(routeId: Int) {
        openRouteDetail(routeId)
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
        if (_uiState.value.hasUnpaidPassengers) {
            val pending = _uiState.value.unpaidPassengersCount
            viewModelScope.launch { triggerHapticFeedbackUseCase(HapticFeedbackType.ACTION_ERROR) }
            _uiState.update {
                it.copy(
                    error = "Faltan $pending pasajero(s) por pagar con CoDi antes de iniciar el viaje.",
                    statusMessage = null,
                )
            }
            return
        }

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
                            isViewingDetail = false,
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

    fun cancelRoute() {
        val route = _uiState.value.activeRouteEntry?.route ?: return
        if (_uiState.value.isUpdatingStatus) return

        viewModelScope.launch {
            _uiState.update { it.copy(isUpdatingStatus = true, error = null, statusMessage = null) }
            if (_uiState.value.hasUnrefundedPaidPassengers) {
                val pendingCount = _uiState.value.unrefundedPaidCount
                val refundReqResult = requestRouteRefundsUseCase(route.id)
                refundReqResult.fold(
                    onSuccess = {
                        _uiState.update {
                            it.copy(
                                isUpdatingStatus = false,
                                statusMessage = "Tienes $pendingCount pasajero(s) pagado(s). Se generó su QR de reembolso; escanéalo para devolver el dinero y poder cancelar.",
                            )
                        }
                        refreshRoutes()
                    },
                    onFailure = { throwable ->
                        _uiState.update {
                            it.copy(
                                isUpdatingStatus = false,
                                error = throwable.message ?: "No se pudo solicitar el reembolso QR a los pasajeros",
                            )
                        }
                    },
                )
                return@launch
            }

            stopGpsPublisher(clearRouteId = route.id)
            val result = updateRouteStatusUseCase(route.id, RouteStatus.CANCELLED)
            result.fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(
                            isUpdatingStatus = false,
                            isViewingDetail = false,
                            statusMessage = "Ruta #${route.id} cancelada",
                        )
                    }
                    refreshRoutes()
                },
                onFailure = { throwable ->
                    _uiState.update {
                        it.copy(
                            isUpdatingStatus = false,
                            error = throwable.message ?: "No se pudo cancelar la ruta",
                        )
                    }
                },
            )
        }
    }

    fun openRefundScanner(passenger: DriverPassengerBooking) {
        val routeId = _uiState.value.activeRouteEntry?.route?.id
        _uiState.update {
            it.copy(
                isRefundScannerOpen = true,
                refundTargetPassenger = passenger,
                hasCameraHardware = scanCodiQrUseCase.isCameraAvailable(),
                refundQrError = null,
            )
        }
        if (routeId != null && passenger.status.equals("PAID", ignoreCase = true)) {
            viewModelScope.launch {
                requestRouteRefundsUseCase(routeId).onSuccess { refreshRoutes() }
            }
        }
    }

    fun dismissRefundScanner() {
        if (_uiState.value.isRefundingQr) return
        _uiState.update {
            it.copy(
                isRefundScannerOpen = false,
                refundTargetPassenger = null,
                refundQrError = null,
            )
        }
    }

    fun decodeCameraQrFrame(yuvBytes: ByteArray, width: Int, height: Int): ScannedCodiQr? =
        scanCodiQrUseCase.decodeCameraFrame(yuvBytes, width, height)

    fun submitRefundQr(rawPayload: String) {
        if (_uiState.value.isRefundingQr) return
        val parsed = scanCodiQrUseCase.parseRawPayload(rawPayload)
        if (parsed == null) {
            _uiState.update {
                it.copy(refundQrError = "El QR escaneado no corresponde a un reembolso CoDi válido (RMB-...).")
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isRefundingQr = true, refundQrError = null, error = null) }
            val result = refundBookingByQrUseCase(parsed.rawPayload)
            result.fold(
                onSuccess = { confirmation ->
                    viewModelScope.launch {
                        triggerHapticFeedbackUseCase(HapticFeedbackType.PAYMENT_CONFIRMED)
                    }
                    val formattedAmount = String.format(Locale.US, "%.2f", confirmation.amountPaid)
                    _uiState.update {
                        it.copy(
                            isRefundingQr = false,
                            isRefundScannerOpen = false,
                            refundTargetPassenger = null,
                            refundQrError = null,
                            statusMessage = "Reembolso CoDi de $$formattedAmount MXN enviado a ${confirmation.passengerName}.",
                        )
                    }
                    refreshRoutes()
                },
                onFailure = { throwable ->
                    viewModelScope.launch {
                        triggerHapticFeedbackUseCase(HapticFeedbackType.ACTION_ERROR)
                    }
                    _uiState.update {
                        it.copy(
                            isRefundingQr = false,
                            refundQrError = throwable.message ?: "No se pudo completar el reembolso QR CoDi",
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

package com.emma.proyects.komonbe.features.bookings.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emma.proyects.komonbe.core.hardware.haptics.domain.model.HapticFeedbackType
import com.emma.proyects.komonbe.core.hardware.haptics.domain.usecases.TriggerHapticFeedbackUseCase
import com.emma.proyects.komonbe.core.hardware.qrscanner.domain.model.ScannedCodiQr
import com.emma.proyects.komonbe.core.hardware.qrscanner.domain.usecases.ScanCodiQrUseCase
import com.emma.proyects.komonbe.features.bookings.domain.entities.BookingStatus
import com.emma.proyects.komonbe.features.bookings.domain.entities.CodiOrder
import com.emma.proyects.komonbe.features.bookings.domain.usecases.CancelBookingUseCase
import com.emma.proyects.komonbe.features.bookings.domain.usecases.CreatePassengerRefundQrUseCase
import com.emma.proyects.komonbe.features.bookings.domain.usecases.GetPassengerBookingsUseCase
import com.emma.proyects.komonbe.features.bookings.domain.usecases.ObserveBookingsOfflineModeUseCase
import com.emma.proyects.komonbe.features.bookings.domain.usecases.PayByCodiQrUseCase
import com.emma.proyects.komonbe.features.bookings.presentation.screens.PassengerTripsUIState
import com.emma.proyects.komonbe.features.notifications.domain.usecases.ObservePushAlertsUseCase
import com.emma.proyects.komonbe.features.routes.domain.entities.RouteStatus
import com.emma.proyects.komonbe.features.routes.domain.entities.TripRoute
import com.emma.proyects.komonbe.features.routes.domain.usecases.GetRouteDetailsUseCase
import com.emma.proyects.komonbe.features.routes.domain.usecases.LiveDriverGpsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class PassengerTripsViewModel @Inject constructor(
    private val getPassengerBookingsUseCase: GetPassengerBookingsUseCase,
    private val cancelBookingUseCase: CancelBookingUseCase,
    private val getRouteDetailsUseCase: GetRouteDetailsUseCase,
    private val liveDriverGpsUseCase: LiveDriverGpsUseCase,
    private val observePushAlertsUseCase: ObservePushAlertsUseCase,
    private val observeBookingsOfflineModeUseCase: ObserveBookingsOfflineModeUseCase,
    private val scanCodiQrUseCase: ScanCodiQrUseCase,
    private val payByCodiQrUseCase: PayByCodiQrUseCase,
    private val createPassengerRefundQrUseCase: CreatePassengerRefundQrUseCase,
    private val triggerHapticFeedbackUseCase: TriggerHapticFeedbackUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        PassengerTripsUIState(
            isLoading = true,
            hasCameraHardware = scanCodiQrUseCase.isCameraAvailable(),
        ),
    )
    val uiState = _uiState.asStateFlow()

    private var gpsObserverJob: Job? = null
    private var observedRouteId: Int? = null

    init {
        observeOfflineStatus()
        refreshBookings()
        observePushNotifications()
    }

    private fun observeOfflineStatus() {
        viewModelScope.launch {
            observeBookingsOfflineModeUseCase().collect { offline ->
                _uiState.update { it.copy(isOfflineMode = offline) }
            }
        }
    }

    private fun observePushNotifications() {
        viewModelScope.launch {
            observePushAlertsUseCase().collect { notif ->
                _uiState.update { it.copy(statusMessage = "${notif.title}: ${notif.body}") }
                refreshBookings()
            }
        }
    }

    fun refreshBookings() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val result = getPassengerBookingsUseCase()
            result.fold(
                onSuccess = { list ->
                    val candidateRouteIds = list
                        .filter { it.status != BookingStatus.CANCELLED && it.status != BookingStatus.FAILED }
                        .map { it.routeId }
                    val resolvedRoutes = getRouteDetailsUseCase.resolveByIds(candidateRouteIds)
                    val resolvedStatuses = resolvedRoutes.mapValues { it.value.status }
                    _uiState.update { state ->
                        val activeCandidates = list.filter { item ->
                            val inactiveStatus = item.status == BookingStatus.CANCELLED ||
                                item.status == BookingStatus.FAILED ||
                                item.status == BookingStatus.REFUNDED
                            val routeStatus = resolvedStatuses[item.routeId]
                            val finishedRoute = routeStatus == RouteStatus.COMPLETED ||
                                routeStatus == RouteStatus.CANCELLED
                            !inactiveStatus && !finishedRoute
                        }
                        val nextSelectedId = activeCandidates.firstOrNull { it.bookingId == state.selectedBookingId }?.bookingId
                            ?: activeCandidates.firstOrNull { it.status == BookingStatus.REFUND_PENDING }?.bookingId
                            ?: activeCandidates.firstOrNull()?.bookingId
                        val selectedRefunded = list.firstOrNull { it.bookingId == state.refundOrder?.bookingId }
                            ?.status == BookingStatus.REFUNDED
                        state.copy(
                            bookings = list,
                            routeStatuses = resolvedStatuses,
                            selectedBookingId = nextSelectedId,
                            isRefundSheetOpen = if (selectedRefunded) false else state.isRefundSheetOpen,
                            statusMessage = if (selectedRefunded) {
                                "Reembolso CoDi acreditado. El conductor devolvió tu pago."
                            } else {
                                state.statusMessage
                            },
                            isLoading = false,
                            error = null,
                        )
                    }
                    syncActiveRouteAndLiveGps(cachedRoutes = resolvedRoutes)
                },
                onFailure = { throwable ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = throwable.message ?: "No se pudieron cargar tus reservas",
                        )
                    }
                },
            )
        }
    }

    fun selectBooking(bookingId: Int) {
        _uiState.update { it.copy(selectedBookingId = bookingId, error = null) }
        viewModelScope.launch { syncActiveRouteAndLiveGps() }
    }

    fun openQrScanner() {
        _uiState.update {
            it.copy(
                isQrScannerOpen = true,
                hasCameraHardware = scanCodiQrUseCase.isCameraAvailable(),
                qrPayError = null,
            )
        }
    }

    fun dismissQrScanner() {
        if (_uiState.value.isPayingQr) return
        _uiState.update { it.copy(isQrScannerOpen = false, qrPayError = null) }
    }

    fun openRefundQrSheet() {
        val booking = _uiState.value.activeBooking ?: return
        if (booking.status != BookingStatus.PAID && booking.status != BookingStatus.REFUND_PENDING) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isRefundSheetOpen = true,
                    isLoadingRefundQr = true,
                    refundError = null,
                    refundOrder = null,
                )
            }
            val result = createPassengerRefundQrUseCase(booking.bookingId)
            result.fold(
                onSuccess = { order ->
                    _uiState.update {
                        it.copy(
                            isLoadingRefundQr = false,
                            refundOrder = order,
                            refundError = null,
                        )
                    }
                    refreshBookings()
                },
                onFailure = { throwable ->
                    _uiState.update {
                        it.copy(
                            isLoadingRefundQr = false,
                            refundError = throwable.message ?: "No se pudo generar el QR de reembolso CoDi",
                        )
                    }
                },
            )
        }
    }

    fun dismissRefundQrSheet() {
        _uiState.update {
            it.copy(
                isRefundSheetOpen = false,
                isLoadingRefundQr = false,
                refundError = null,
            )
        }
    }

    fun decodeCameraQrFrame(yuvBytes: ByteArray, width: Int, height: Int): ScannedCodiQr? =
        scanCodiQrUseCase.decodeCameraFrame(yuvBytes, width, height)

    fun submitQrPayment(rawPayload: String) {
        if (_uiState.value.isPayingQr) return
        val parsed = scanCodiQrUseCase.parseRawPayload(rawPayload)
        if (parsed == null) {
            _uiState.update {
                it.copy(qrPayError = "El QR escaneado no corresponde a un cobro CoDi de KomonBe.")
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isPayingQr = true, qrPayError = null, error = null) }
            val result = payByCodiQrUseCase(parsed.rawPayload)
            result.fold(
                onSuccess = { confirmation ->
                    viewModelScope.launch {
                        triggerHapticFeedbackUseCase(HapticFeedbackType.PAYMENT_CONFIRMED)
                    }
                    val formattedAmount = String.format(Locale.US, "%.2f", confirmation.amountPaid)
                    _uiState.update {
                        it.copy(
                            isPayingQr = false,
                            isQrScannerOpen = false,
                            qrPayError = null,
                            statusMessage = "¡Pago CoDi de $$formattedAmount MXN completado! Conductor notificado.",
                        )
                    }
                    refreshBookings()
                },
                onFailure = { throwable ->
                    viewModelScope.launch {
                        triggerHapticFeedbackUseCase(HapticFeedbackType.ACTION_ERROR)
                    }
                    _uiState.update {
                        it.copy(
                            isPayingQr = false,
                            qrPayError = throwable.message ?: "No se pudo completar el pago QR CoDi",
                        )
                    }
                },
            )
        }
    }

    fun cancelActiveBooking() {
        val booking = _uiState.value.activeBooking ?: return
        if (_uiState.value.isCancelling) return

        viewModelScope.launch {
            _uiState.update { it.copy(isCancelling = true, error = null, statusMessage = null) }
            val result = cancelBookingUseCase(booking.bookingId)
            result.fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(
                            isCancelling = false,
                            statusMessage = "Reserva cancelada y asiento liberado",
                        )
                    }
                    refreshBookings()
                },
                onFailure = { throwable ->
                    _uiState.update {
                        it.copy(
                            isCancelling = false,
                            error = throwable.message ?: "No se pudo cancelar la reserva",
                        )
                    }
                },
            )
        }
    }

    fun dismissStatusMessage() {
        _uiState.update { it.copy(statusMessage = null) }
    }

    private suspend fun syncActiveRouteAndLiveGps(
        cachedRoutes: Map<Int, TripRoute> = emptyMap(),
    ) {
        val active = _uiState.value.activeBooking
        if (active == null) {
            gpsObserverJob?.cancel()
            observedRouteId = null
            _uiState.update { it.copy(activeRoute = null, liveDriverLocation = null) }
            return
        }

        val routeResult = cachedRoutes[active.routeId]?.let { Result.success(it) }
            ?: getRouteDetailsUseCase(active.routeId)
        routeResult.onSuccess { route ->
            _uiState.update {
                it.copy(
                    activeRoute = route,
                    routeStatuses = it.routeStatuses + (route.id to route.status),
                    cameraFocusTrigger = it.cameraFocusTrigger + 1,
                )
            }
        }

        if (observedRouteId != active.routeId) {
            observedRouteId = active.routeId
            gpsObserverJob?.cancel()
            gpsObserverJob = viewModelScope.launch {
                liveDriverGpsUseCase.observe(active.routeId).collect { location ->
                    _uiState.update { it.copy(liveDriverLocation = location) }
                }
            }
        }
    }
}

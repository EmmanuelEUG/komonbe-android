package com.emma.proyects.komonbe.features.bookings.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emma.proyects.komonbe.core.firebase.FirebasePushManager
import com.emma.proyects.komonbe.core.firebase.LiveGpsRepository
import com.emma.proyects.komonbe.features.bookings.domain.usecases.CancelBookingUseCase
import com.emma.proyects.komonbe.features.bookings.domain.usecases.GetPassengerBookingsUseCase
import com.emma.proyects.komonbe.features.bookings.presentation.screens.PassengerTripsUIState
import com.emma.proyects.komonbe.features.routes.domain.usecases.GetRouteDetailsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PassengerTripsViewModel @Inject constructor(
    private val getPassengerBookingsUseCase: GetPassengerBookingsUseCase,
    private val cancelBookingUseCase: CancelBookingUseCase,
    private val getRouteDetailsUseCase: GetRouteDetailsUseCase,
    private val liveGpsRepository: LiveGpsRepository,
    private val firebasePushManager: FirebasePushManager,
) : ViewModel() {

    private val _uiState = MutableStateFlow(PassengerTripsUIState(isLoading = true))
    val uiState = _uiState.asStateFlow()

    private var gpsObserverJob: Job? = null
    private var observedRouteId: Int? = null

    init {
        refreshBookings()
        observePushNotifications()
    }

    private fun observePushNotifications() {
        viewModelScope.launch {
            firebasePushManager.inAppNotifications.collect { notif ->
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
                    _uiState.update { state ->
                        val nextSelectedId = list.firstOrNull { it.bookingId == state.selectedBookingId }?.bookingId
                            ?: list.firstOrNull { it.status.name != "CANCELLED" }?.bookingId
                            ?: list.firstOrNull()?.bookingId
                        state.copy(
                            bookings = list,
                            selectedBookingId = nextSelectedId,
                            isLoading = false,
                            error = null,
                        )
                    }
                    syncActiveRouteAndLiveGps()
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

    private suspend fun syncActiveRouteAndLiveGps() {
        val active = _uiState.value.activeBooking
        if (active == null) {
            gpsObserverJob?.cancel()
            observedRouteId = null
            _uiState.update { it.copy(activeRoute = null, liveDriverLocation = null) }
            return
        }

        getRouteDetailsUseCase(active.routeId).onSuccess { route ->
            _uiState.update {
                it.copy(
                    activeRoute = route,
                    cameraFocusTrigger = it.cameraFocusTrigger + 1,
                )
            }
        }

        if (observedRouteId != active.routeId) {
            observedRouteId = active.routeId
            gpsObserverJob?.cancel()
            gpsObserverJob = viewModelScope.launch {
                liveGpsRepository.observeRouteLocation(active.routeId).collect { location ->
                    _uiState.update { it.copy(liveDriverLocation = location) }
                }
            }
        }
    }
}

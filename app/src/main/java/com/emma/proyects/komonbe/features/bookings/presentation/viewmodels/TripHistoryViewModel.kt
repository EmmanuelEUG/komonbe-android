package com.emma.proyects.komonbe.features.bookings.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emma.proyects.komonbe.features.auth.domain.entities.UserRole
import com.emma.proyects.komonbe.features.auth.domain.usecases.ObserveSessionUseCase
import com.emma.proyects.komonbe.features.bookings.domain.usecases.GetPassengerBookingsUseCase
import com.emma.proyects.komonbe.features.bookings.domain.usecases.ObserveBookingsOfflineModeUseCase
import com.emma.proyects.komonbe.features.bookings.presentation.screens.TripHistoryFilter
import com.emma.proyects.komonbe.features.bookings.presentation.screens.TripHistoryUIState
import com.emma.proyects.komonbe.features.routes.domain.entities.DriverRouteWithBookings
import com.emma.proyects.komonbe.features.routes.domain.entities.RouteStatus
import com.emma.proyects.komonbe.features.routes.domain.usecases.GetDriverRoutesUseCase
import com.emma.proyects.komonbe.features.routes.domain.usecases.GetRouteDetailsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel dedicado exclusivamente al historial de viajes y reservas de la sesión activa.
 * Centraliza la carga por rol y el filtrado fuera de la capa Compose.
 */
@HiltViewModel
class TripHistoryViewModel @Inject constructor(
    private val observeSessionUseCase: ObserveSessionUseCase,
    private val getDriverRoutesUseCase: GetDriverRoutesUseCase,
    private val getPassengerBookingsUseCase: GetPassengerBookingsUseCase,
    private val getRouteDetailsUseCase: GetRouteDetailsUseCase,
    private val observeBookingsOfflineModeUseCase: ObserveBookingsOfflineModeUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(TripHistoryUIState())
    val uiState = _uiState.asStateFlow()

    private var loadJob: Job? = null

    init {
        observeRoleChanges()
        observeOfflineFlag()
    }

    private fun observeRoleChanges() {
        viewModelScope.launch {
            observeSessionUseCase()
                .map { it?.user?.role }
                .distinctUntilChanged()
                .collect { role ->
                    _uiState.update { state ->
                        state.copy(
                            role = role,
                            driverRoutes = if (role == UserRole.DRIVER) state.driverRoutes else emptyList(),
                            passengerBookings = if (role == UserRole.PASSENGER) state.passengerBookings else emptyList(),
                            passengerRoutesById = if (role == UserRole.PASSENGER) state.passengerRoutesById else emptyMap(),
                            isLoading = role != null,
                            error = null,
                        )
                    }
                    if (role != null) {
                        loadForRole(role)
                    }
                }
        }
    }

    private fun observeOfflineFlag() {
        viewModelScope.launch {
            observeBookingsOfflineModeUseCase().collect { offline ->
                _uiState.update { it.copy(isOfflineMode = offline) }
            }
        }
    }

    fun selectFilter(filter: TripHistoryFilter) {
        _uiState.update { it.copy(selectedFilter = filter) }
    }

    fun refresh() {
        val role = _uiState.value.role ?: return
        loadForRole(role)
    }

    private fun loadForRole(role: UserRole) {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            when (role) {
                UserRole.DRIVER -> loadDriverHistory()
                UserRole.PASSENGER -> loadPassengerHistory()
            }
        }
    }

    private suspend fun loadDriverHistory() {
        getDriverRoutesUseCase().fold(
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
                _uiState.update {
                    it.copy(
                        driverRoutes = ordered,
                        isLoading = false,
                        error = null,
                    )
                }
            },
            onFailure = { throwable ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = throwable.message ?: "No se pudo cargar tu historial de conductor",
                    )
                }
            },
        )
    }

    private suspend fun loadPassengerHistory() {
        getPassengerBookingsUseCase().fold(
            onSuccess = { bookings ->
                val routesById = getRouteDetailsUseCase.resolveByIds(bookings.map { it.routeId })
                _uiState.update {
                    it.copy(
                        passengerBookings = bookings.sortedByDescending { booking -> booking.bookingId },
                        passengerRoutesById = routesById,
                        isLoading = false,
                        error = null,
                    )
                }
            },
            onFailure = { throwable ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = throwable.message ?: "No se pudo cargar tu historial de reservas",
                    )
                }
            },
        )
    }
}

package com.emma.proyects.komonbe.features.auth.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emma.proyects.komonbe.core.network.ApiException
import com.emma.proyects.komonbe.features.auth.domain.entities.UpdateVehicleParams
import com.emma.proyects.komonbe.features.auth.domain.entities.UserRole
import com.emma.proyects.komonbe.features.auth.domain.usecases.GetSavedSessionUseCase
import com.emma.proyects.komonbe.features.auth.domain.usecases.LogoutUseCase
import com.emma.proyects.komonbe.features.auth.domain.usecases.UpdateFcmTokenUseCase
import com.emma.proyects.komonbe.features.auth.domain.usecases.UpdateVehicleUseCase
import com.emma.proyects.komonbe.features.auth.domain.usecases.VerifyProfileUseCase
import com.emma.proyects.komonbe.features.auth.presentation.screens.ProfileUIState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val getSavedSessionUseCase: GetSavedSessionUseCase,
    private val verifyProfileUseCase: VerifyProfileUseCase,
    private val updateVehicleUseCase: UpdateVehicleUseCase,
    private val updateFcmTokenUseCase: UpdateFcmTokenUseCase,
    private val logoutUseCase: LogoutUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUIState(isLoading = true))
    val uiState = _uiState.asStateFlow()

    init {
        loadInitialProfile()
    }

    fun refreshProfile() {
        val current = _uiState.value
        if (current.isLoading || current.isRefreshing) return
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshing = true, error = null, statusMessage = null) }
            syncRemoteProfile()
        }
    }

    fun openEditVehicleSheet() {
        val user = _uiState.value.user ?: return
        if (user.role != UserRole.DRIVER) return
        val vehicle = user.vehicle
        _uiState.update {
            it.copy(
                isEditVehicleSheetOpen = true,
                editBrand = vehicle?.brand.orEmpty(),
                editModel = vehicle?.model.orEmpty(),
                editPlates = vehicle?.plates.orEmpty(),
                editPassengerCapacity = vehicle?.passengerCapacity ?: 4,
                vehicleFieldErrors = emptyMap(),
                vehicleSaveError = null,
                statusMessage = null,
            )
        }
    }

    fun dismissEditVehicleSheet() {
        if (_uiState.value.isSavingVehicle) return
        _uiState.update {
            it.copy(
                isEditVehicleSheetOpen = false,
                vehicleFieldErrors = emptyMap(),
                vehicleSaveError = null,
            )
        }
    }

    fun onEditBrandChange(value: String) {
        _uiState.update {
            it.copy(
                editBrand = value,
                vehicleFieldErrors = it.vehicleFieldErrors - "brand",
                vehicleSaveError = null,
            )
        }
    }

    fun onEditModelChange(value: String) {
        _uiState.update {
            it.copy(
                editModel = value,
                vehicleFieldErrors = it.vehicleFieldErrors - "model",
                vehicleSaveError = null,
            )
        }
    }

    fun onEditPlatesChange(value: String) {
        _uiState.update {
            it.copy(
                editPlates = value,
                vehicleFieldErrors = it.vehicleFieldErrors - "plates",
                vehicleSaveError = null,
            )
        }
    }

    fun onEditCapacitySelected(capacity: Int) {
        _uiState.update {
            it.copy(
                editPassengerCapacity = capacity,
                vehicleFieldErrors = it.vehicleFieldErrors - "passengerCapacity",
                vehicleSaveError = null,
            )
        }
    }

    fun saveVehicleChanges() {
        val state = _uiState.value
        if (state.isSavingVehicle) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isSavingVehicle = true,
                    vehicleFieldErrors = emptyMap(),
                    vehicleSaveError = null,
                    statusMessage = null,
                )
            }

            val result = updateVehicleUseCase(
                UpdateVehicleParams(
                    brand = state.editBrand,
                    model = state.editModel,
                    plates = state.editPlates,
                    passengerCapacity = state.editPassengerCapacity,
                ),
            )

            _uiState.update { current ->
                result.fold(
                    onSuccess = { updatedVehicle ->
                        current.copy(
                            user = current.user?.copy(vehicle = updatedVehicle),
                            isSavingVehicle = false,
                            isEditVehicleSheetOpen = false,
                            vehicleFieldErrors = emptyMap(),
                            vehicleSaveError = null,
                            statusMessage = "Vehículo actualizado: ${updatedVehicle.displayLabel()}",
                        )
                    },
                    onFailure = { throwable ->
                        val apiError = throwable as? ApiException
                        val fieldErrors = apiError?.fieldErrors.orEmpty()
                        current.copy(
                            isSavingVehicle = false,
                            vehicleFieldErrors = fieldErrors,
                            vehicleSaveError = if (apiError?.code == "CLIENT_VALIDATION_ERROR" && fieldErrors.isNotEmpty()) {
                                null
                            } else {
                                throwable.message ?: "No se pudo actualizar el vehículo"
                            },
                        )
                    },
                )
            }
        }
    }

    fun onPushNotificationsToggle(enabled: Boolean) {
        val current = _uiState.value
        if (current.isUpdatingPush) return

        val tokenPayload = if (enabled) {
            "komonbe-android-device-${current.user?.id ?: 0}"
        } else {
            null
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isUpdatingPush = true,
                    error = null,
                    statusMessage = null,
                )
            }

            val result = updateFcmTokenUseCase(tokenPayload)
            _uiState.update { state ->
                result.fold(
                    onSuccess = {
                        state.copy(
                            pushNotificationsEnabled = enabled,
                            isUpdatingPush = false,
                            statusMessage = if (enabled) {
                                "Avisos push activados en tu cuenta"
                            } else {
                                "Avisos push pausados"
                            },
                        )
                    },
                    onFailure = { throwable ->
                        state.copy(
                            isUpdatingPush = false,
                            error = throwable.message ?: "No se pudieron actualizar las notificaciones",
                        )
                    },
                )
            }
        }
    }

    fun onTripHistoryClick() {
        _uiState.update {
            it.copy(
                statusMessage = "El historial y comprobantes CoDi estarán disponibles al activar Mis Viajes.",
            )
        }
    }

    fun clearStatusMessage() {
        _uiState.update { it.copy(statusMessage = null) }
    }

    fun logout() {
        if (_uiState.value.isLoading) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            logoutUseCase()
            _uiState.update { it.copy(isLoading = false, isLoggedOut = true) }
        }
    }

    private fun loadInitialProfile() {
        viewModelScope.launch {
            val saved = getSavedSessionUseCase()
            _uiState.update {
                it.copy(
                    user = saved?.user,
                    pushNotificationsEnabled = saved?.pushNotificationsEnabled ?: true,
                    isLoading = false,
                )
            }
            if (saved != null) {
                syncRemoteProfile()
            }
        }
    }

    private suspend fun syncRemoteProfile() {
        val result = verifyProfileUseCase()
        _uiState.update { current ->
            result.fold(
                onSuccess = { remoteUser ->
                    current.copy(
                        user = remoteUser,
                        isLoading = false,
                        isRefreshing = false,
                        isServerVerified = true,
                        error = null,
                    )
                },
                onFailure = { throwable ->
                    current.copy(
                        isLoading = false,
                        isRefreshing = false,
                        isServerVerified = false,
                        error = throwable.message ?: "No se pudo sincronizar tu perfil",
                    )
                },
            )
        }
    }
}

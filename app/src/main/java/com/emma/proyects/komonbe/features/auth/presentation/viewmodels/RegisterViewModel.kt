package com.emma.proyects.komonbe.features.auth.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emma.proyects.komonbe.core.network.ApiException
import com.emma.proyects.komonbe.features.auth.domain.entities.RegisterParams
import com.emma.proyects.komonbe.features.auth.domain.entities.UserRole
import com.emma.proyects.komonbe.features.auth.domain.usecases.RegisterUseCase
import com.emma.proyects.komonbe.features.auth.presentation.screens.RegisterUIState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val registerUseCase: RegisterUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUIState())
    val uiState = _uiState.asStateFlow()

    fun onRoleSelected(role: UserRole) {
        _uiState.update { state ->
            val cleanedErrors = if (role == UserRole.PASSENGER) {
                state.fieldErrors.filterKeys { !it.startsWith("vehicle") }
            } else {
                state.fieldErrors
            }
            state.copy(selectedRole = role, fieldErrors = cleanedErrors, error = null)
        }
    }

    fun onFullNameChange(value: String) = updateField("fullName") { copy(fullName = value) }

    fun onEmailChange(value: String) = updateField("email") { copy(email = value) }

    fun onPasswordChange(value: String) = updateField("password") { copy(password = value) }

    fun togglePasswordVisibility() {
        _uiState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
    }

    fun onVehicleBrandChange(value: String) = updateField("vehicle.brand") {
        copy(vehicleBrand = value)
    }

    fun onVehicleModelChange(value: String) = updateField("vehicle.model") {
        copy(vehicleModel = value)
    }

    fun onVehiclePlatesChange(value: String) = updateField("vehicle.plates") {
        copy(vehiclePlates = value.uppercase())
    }

    fun onPassengerCapacitySelected(capacity: Int) = updateField("vehicle.passengerCapacity") {
        copy(passengerCapacity = capacity)
    }

    fun onRegisterClick() {
        val current = _uiState.value
        if (current.isLoading) return

        _uiState.update {
            it.copy(isLoading = true, fieldErrors = emptyMap(), error = null)
        }

        val params = RegisterParams(
            fullName = current.fullName,
            email = current.email,
            password = current.password,
            role = current.selectedRole,
            vehicleBrand = current.vehicleBrand,
            vehicleModel = current.vehicleModel,
            vehiclePlates = current.vehiclePlates,
            passengerCapacity = current.passengerCapacity,
        )

        viewModelScope.launch {
            val result = registerUseCase(params)
            _uiState.update { currentState ->
                result.fold(
                    onSuccess = {
                        currentState.copy(isLoading = false, isSuccess = true)
                    },
                    onFailure = { throwable ->
                        val apiError = throwable as? ApiException
                        val fieldErrors = apiError?.fieldErrors.orEmpty()
                        val onlyClientFieldErrors = apiError?.code == "CLIENT_VALIDATION_ERROR" &&
                            fieldErrors.isNotEmpty()
                        currentState.copy(
                            isLoading = false,
                            fieldErrors = fieldErrors,
                            error = if (onlyClientFieldErrors) null else throwable.message ?: "Error al crear cuenta",
                        )
                    },
                )
            }
        }
    }

    private inline fun updateField(
        errorKey: String,
        transform: RegisterUIState.() -> RegisterUIState,
    ) {
        _uiState.update { current ->
            current.transform().copy(
                fieldErrors = current.fieldErrors - errorKey,
                error = null,
            )
        }
    }
}

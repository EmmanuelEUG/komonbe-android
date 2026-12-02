package com.emma.proyects.komonbe.features.auth.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emma.proyects.komonbe.core.network.ApiException
import com.emma.proyects.komonbe.features.auth.domain.usecases.LoginUseCase
import com.emma.proyects.komonbe.features.auth.presentation.screens.LoginUIState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUIState())
    val uiState = _uiState.asStateFlow()

    fun onEmailChange(value: String) {
        _uiState.update { it.copy(email = value, emailError = null, error = null) }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value, passwordError = null, error = null) }
    }

    fun togglePasswordVisibility() {
        _uiState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
    }

    fun onLoginClick() {
        val current = _uiState.value
        if (current.isLoading) return

        _uiState.update {
            it.copy(
                isLoading = true,
                emailError = null,
                passwordError = null,
                error = null,
            )
        }

        viewModelScope.launch {
            val result = loginUseCase(current.email, current.password)
            _uiState.update { currentState ->
                result.fold(
                    onSuccess = {
                        currentState.copy(isLoading = false, isSuccess = true)
                    },
                    onFailure = { throwable ->
                        val apiError = throwable as? ApiException
                        val fieldErrors = apiError?.fieldErrors.orEmpty()
                        val emailErr = fieldErrors["email"]
                        val passwordErr = fieldErrors["password"]
                        val onlyFieldErrors = apiError?.code == "CLIENT_VALIDATION_ERROR" &&
                            (emailErr != null || passwordErr != null)
                        currentState.copy(
                            isLoading = false,
                            emailError = emailErr,
                            passwordError = passwordErr,
                            error = if (onlyFieldErrors) null else throwable.message ?: "Error al iniciar sesión",
                        )
                    },
                )
            }
        }
    }
}

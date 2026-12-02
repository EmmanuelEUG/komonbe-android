package com.emma.proyects.komonbe.features.auth.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emma.proyects.komonbe.features.auth.domain.usecases.GetSavedSessionUseCase
import com.emma.proyects.komonbe.features.auth.domain.usecases.LogoutUseCase
import com.emma.proyects.komonbe.features.auth.domain.usecases.VerifyProfileUseCase
import com.emma.proyects.komonbe.features.auth.presentation.screens.PendingProgressUIState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PendingProgressViewModel @Inject constructor(
    private val getSavedSessionUseCase: GetSavedSessionUseCase,
    private val verifyProfileUseCase: VerifyProfileUseCase,
    private val logoutUseCase: LogoutUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(PendingProgressUIState())
    val uiState = _uiState.asStateFlow()

    init {
        loadAndVerifySession()
    }

    fun verifySessionWithBackend() {
        if (_uiState.value.isLoading) return
        viewModelScope.launch {
            verifyFromBackend()
        }
    }

    fun logout() {
        if (_uiState.value.isLoading) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            logoutUseCase()
            _uiState.update { it.copy(isLoading = false, isLoggedOut = true) }
        }
    }

    private fun loadAndVerifySession() {
        viewModelScope.launch {
            val saved = getSavedSessionUseCase()
            _uiState.update { it.copy(user = saved?.user) }
            if (saved != null) {
                verifyFromBackend()
            }
        }
    }

    private suspend fun verifyFromBackend() {
        _uiState.update { it.copy(isLoading = true, statusMessage = null, error = null) }
        val result = verifyProfileUseCase()
        _uiState.update { currentState ->
            result.fold(
                onSuccess = { user ->
                    currentState.copy(
                        user = user,
                        isLoading = false,
                        isServerVerified = true,
                        statusMessage = "Token JWT autenticado con Ktor (/api/v1/users/me)",
                        error = null,
                    )
                },
                onFailure = { throwable ->
                    currentState.copy(
                        isLoading = false,
                        isServerVerified = false,
                        statusMessage = null,
                        error = throwable.message ?: "No se pudo verificar el perfil",
                    )
                },
            )
        }
    }
}

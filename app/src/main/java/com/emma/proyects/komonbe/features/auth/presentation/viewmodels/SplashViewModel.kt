package com.emma.proyects.komonbe.features.auth.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emma.proyects.komonbe.features.auth.domain.usecases.GetSavedSessionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface SplashDestination {
    data object Loading : SplashDestination
    data object Login : SplashDestination
    data object PendingProgress : SplashDestination
}

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val getSavedSessionUseCase: GetSavedSessionUseCase,
) : ViewModel() {

    private val _destination = MutableStateFlow<SplashDestination>(SplashDestination.Loading)
    val destination = _destination.asStateFlow()

    init {
        checkSession()
    }

    private fun checkSession() {
        viewModelScope.launch {
            val sessionDeferred = async { getSavedSessionUseCase() }
            delay(SPLASH_MIN_DURATION_MS)
            val session = sessionDeferred.await()
            _destination.value = if (session != null) {
                SplashDestination.PendingProgress
            } else {
                SplashDestination.Login
            }
        }
    }

    private companion object {
        const val SPLASH_MIN_DURATION_MS = 1400L
    }
}

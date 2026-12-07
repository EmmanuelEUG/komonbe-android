package com.emma.proyects.komonbe.core.navigation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emma.proyects.komonbe.features.auth.domain.usecases.ObserveSessionExpiryUseCase
import com.emma.proyects.komonbe.features.auth.domain.usecases.ObserveSessionUseCase
import com.emma.proyects.komonbe.features.notifications.domain.entities.PushAlert
import com.emma.proyects.komonbe.features.notifications.domain.usecases.ObservePushAlertsUseCase
import com.emma.proyects.komonbe.features.notifications.domain.usecases.SyncDevicePushTokenUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Coordinates FCM token lifecycle with the active session, surfaces foreground notifications,
 * and triggers forced Login navigation upon HTTP 401 session expiration.
 */
@HiltViewModel
class MainAppViewModel @Inject constructor(
    private val observeSessionUseCase: ObserveSessionUseCase,
    private val observePushAlertsUseCase: ObservePushAlertsUseCase,
    private val syncDevicePushTokenUseCase: SyncDevicePushTokenUseCase,
    private val observeSessionExpiryUseCase: ObserveSessionExpiryUseCase,
) : ViewModel() {

    val notifications = observePushAlertsUseCase()

    private val _hasActiveSession = MutableStateFlow(false)
    val hasActiveSession = _hasActiveSession.asStateFlow()

    private val _sessionExpiredNavEvents = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val sessionExpiredNavEvents: SharedFlow<Unit> = _sessionExpiredNavEvents.asSharedFlow()

    init {
        viewModelScope.launch {
            observeSessionUseCase()
                .map { session -> session?.let { it.accessToken to it.pushNotificationsEnabled } }
                .distinctUntilChanged()
                .collect { activeState ->
                    _hasActiveSession.value = !activeState?.first.isNullOrBlank()
                    if (activeState != null && activeState.first.isNotBlank() && activeState.second) {
                        syncDevicePushTokenUseCase(enabled = true)
                    }
                }
        }

        viewModelScope.launch {
            observeSessionExpiryUseCase().collect {
                _hasActiveSession.value = false
                _sessionExpiredNavEvents.tryEmit(Unit)
            }
        }
    }
}

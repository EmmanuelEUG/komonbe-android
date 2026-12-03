package com.emma.proyects.komonbe.core.navigation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emma.proyects.komonbe.core.firebase.FirebasePushManager
import com.emma.proyects.komonbe.core.firebase.InAppPushNotification
import com.emma.proyects.komonbe.features.auth.domain.repositories.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Coordinates the Firebase Cloud Messaging token lifecycle with the active user session and surfaces
 * foreground push notifications to the application shell.
 *
 * *(El cliente WebSocket `KomonBeWebSocketClient` permanece desacoplado en `core/realtime` como "por implementar").*
 */
@HiltViewModel
class MainAppViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val firebasePushManager: FirebasePushManager,
) : ViewModel() {

    val notifications: SharedFlow<InAppPushNotification> = firebasePushManager.inAppNotifications

    private val _hasActiveSession = MutableStateFlow(false)
    val hasActiveSession = _hasActiveSession.asStateFlow()

    init {
        viewModelScope.launch {
            authRepository.observeSession()
                .map { session -> session?.let { it.accessToken to it.pushNotificationsEnabled } }
                .distinctUntilChanged()
                .collect { activeState ->
                    _hasActiveSession.value = !activeState?.first.isNullOrBlank()
                    if (activeState != null && activeState.first.isNotBlank() && activeState.second) {
                        firebasePushManager.syncTokenForSessionIfAvailable(enabled = true)
                    }
                }
        }
    }
}

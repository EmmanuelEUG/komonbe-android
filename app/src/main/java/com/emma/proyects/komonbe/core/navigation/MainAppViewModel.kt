package com.emma.proyects.komonbe.core.navigation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emma.proyects.komonbe.core.realtime.KomonBeWebSocketClient
import com.emma.proyects.komonbe.core.realtime.RealtimeConnectionState
import com.emma.proyects.komonbe.core.realtime.RealtimeNotificationEvent
import com.emma.proyects.komonbe.features.auth.domain.repositories.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Coordinates the persistent JWT WebSocket lifecycle with the active user session and surfaces
 * real-time notification events and live connection status to the application shell.
 */
@HiltViewModel
class MainAppViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val webSocketClient: KomonBeWebSocketClient,
) : ViewModel() {

    val connectionState: StateFlow<RealtimeConnectionState> = webSocketClient.connectionState
    val notifications: SharedFlow<RealtimeNotificationEvent> = webSocketClient.notifications

    init {
        viewModelScope.launch {
            authRepository.observeSession()
                .map { session -> session?.accessToken }
                .distinctUntilChanged()
                .collect { accessToken ->
                    if (!accessToken.isNullOrBlank()) {
                        webSocketClient.connect()
                    } else {
                        webSocketClient.disconnect()
                    }
                }
        }
    }
}

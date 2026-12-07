package com.emma.proyects.komonbe.core.network

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Coordinates automatic session invalidation when an authenticated API request receives HTTP 401.
 */
interface SessionExpiryHandler {
    val sessionExpiredEvents: SharedFlow<Unit>
    fun notifySessionExpired()
}

@Singleton
class DefaultSessionExpiryHandler @Inject constructor() : SessionExpiryHandler {
    private val _sessionExpiredEvents = MutableSharedFlow<Unit>(extraBufferCapacity = 4)
    override val sessionExpiredEvents: SharedFlow<Unit> = _sessionExpiredEvents.asSharedFlow()

    override fun notifySessionExpired() {
        _sessionExpiredEvents.tryEmit(Unit)
    }
}

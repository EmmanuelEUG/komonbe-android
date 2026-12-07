package com.emma.proyects.komonbe.features.notifications.domain.repositories

import com.emma.proyects.komonbe.features.notifications.domain.entities.PushAlert
import kotlinx.coroutines.flow.Flow

/**
 * Pure domain contract managing FCM device token sync and foreground push stream.
 */
interface PushRepository {
    fun isPushConfigured(): Boolean
    fun observeInAppAlerts(): Flow<PushAlert>
    suspend fun emitInAppAlert(alert: PushAlert)
    suspend fun fetchCurrentTokenOrNull(): String?
    suspend fun syncTokenForSessionIfAvailable(enabled: Boolean = true): Result<Boolean>
}

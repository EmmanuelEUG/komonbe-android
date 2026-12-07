package com.emma.proyects.komonbe.core.firebase

import android.content.Context
import android.os.Build
import com.emma.proyects.komonbe.features.auth.domain.repositories.AuthRepository
import com.emma.proyects.komonbe.features.notifications.domain.entities.PushAlert
import com.emma.proyects.komonbe.features.notifications.domain.repositories.PushRepository
import com.google.firebase.FirebaseApp
import com.google.firebase.messaging.FirebaseMessaging
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume

/**
 * Safely manages Firebase Cloud Messaging registration (/api/v1/devices + FCM token) and
 * in-app notification emission behind [PushRepository].
 */
@Singleton
class FirebasePushManager @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val authRepository: AuthRepository,
) : PushRepository {
    private val _inAppAlerts = MutableSharedFlow<PushAlert>(extraBufferCapacity = 32)

    override fun isPushConfigured(): Boolean = runCatching {
        FirebaseApp.getApps(context).isNotEmpty()
    }.getOrDefault(false)

    override fun observeInAppAlerts(): Flow<PushAlert> = _inAppAlerts.asSharedFlow()

    override suspend fun emitInAppAlert(alert: PushAlert) {
        _inAppAlerts.emit(alert)
    }

    override suspend fun fetchCurrentTokenOrNull(): String? {
        if (!isPushConfigured()) return null
        return runCatching {
            suspendCancellableCoroutine<String?> { continuation ->
                FirebaseMessaging.getInstance().token
                    .addOnSuccessListener { token ->
                        if (continuation.isActive) continuation.resume(token)
                    }
                    .addOnFailureListener {
                        if (continuation.isActive) continuation.resume(null)
                    }
            }
        }.getOrNull()
    }

    override suspend fun syncTokenForSessionIfAvailable(enabled: Boolean): Result<Boolean> {
        if (!enabled) {
            return authRepository.updateFcmToken(null)
        }
        val fcmToken = fetchCurrentTokenOrNull() ?: return Result.success(false)
        val deviceName = "${Build.MANUFACTURER} ${Build.MODEL}".trim().ifBlank { "Android Device" }
        return authRepository.registerDevice(deviceToken = fcmToken, deviceName = deviceName)
    }
}

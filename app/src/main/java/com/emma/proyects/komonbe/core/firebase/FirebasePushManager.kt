package com.emma.proyects.komonbe.core.firebase

import android.content.Context
import com.emma.proyects.komonbe.features.auth.domain.repositories.AuthRepository
import com.google.firebase.FirebaseApp
import com.google.firebase.messaging.FirebaseMessaging
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume

data class InAppPushNotification(
    val eventType: String,
    val title: String,
    val body: String,
    val routeId: Int? = null,
    val bookingId: Int? = null,
)

/**
 * Safely manages Firebase Cloud Messaging registration and in-app notification emission.
 * Guards every Firebase SDK call so builds without `google-services.json` degrade cleanly without crashing.
 */
@Singleton
class FirebasePushManager @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val authRepository: AuthRepository,
) {
    private val _inAppNotifications = MutableSharedFlow<InAppPushNotification>(extraBufferCapacity = 32)
    val inAppNotifications = _inAppNotifications.asSharedFlow()

    fun isFirebaseConfigured(): Boolean = runCatching {
        FirebaseApp.getApps(context).isNotEmpty()
    }.getOrDefault(false)

    suspend fun emitInAppNotification(notification: InAppPushNotification) {
        _inAppNotifications.emit(notification)
    }

    suspend fun fetchCurrentTokenOrNull(): String? {
        if (!isFirebaseConfigured()) return null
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

    suspend fun syncTokenForSessionIfAvailable(enabled: Boolean = true): Result<Boolean> {
        if (!enabled) {
            return authRepository.updateFcmToken(null)
        }
        val fcmToken = fetchCurrentTokenOrNull() ?: return Result.success(false)
        return authRepository.updateFcmToken(fcmToken)
    }
}

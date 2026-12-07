package com.emma.proyects.komonbe.core.firebase

import android.os.Build
import com.emma.proyects.komonbe.features.auth.domain.usecases.SyncTokenOnRotationUseCase
import com.emma.proyects.komonbe.features.notifications.domain.entities.PushAlert
import com.emma.proyects.komonbe.features.notifications.domain.repositories.PushRepository
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Receives incoming Firebase Cloud Messaging pushes and token rotations from KomonBe backend.
 */
@AndroidEntryPoint
class KomonBeMessagingService : FirebaseMessagingService() {

    @Inject
    lateinit var syncTokenOnRotationUseCase: SyncTokenOnRotationUseCase

    @Inject
    lateinit var pushRepository: PushRepository

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        serviceScope.launch {
            val deviceName = "${Build.MANUFACTURER} ${Build.MODEL}".trim().ifBlank { "Android Device" }
            syncTokenOnRotationUseCase(token, deviceName)
        }
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        val data = message.data
        val title = message.notification?.title ?: data["title"] ?: "KomonBe"
        val body = message.notification?.body ?: data["body"] ?: "Tienes una actualización en tu viaje"
        val eventType = data["eventType"].orEmpty()
        val routeId = data["routeId"]?.toIntOrNull()
        val bookingId = data["bookingId"]?.toIntOrNull()

        KomonBeNotificationChannel.showNotification(
            context = applicationContext,
            title = title,
            body = body,
            notificationId = routeId ?: bookingId ?: System.currentTimeMillis().toInt(),
            eventType = eventType,
            routeId = routeId,
            bookingId = bookingId,
        )

        serviceScope.launch {
            pushRepository.emitInAppAlert(
                PushAlert(
                    eventType = eventType,
                    title = title,
                    body = body,
                    routeId = routeId,
                    bookingId = bookingId,
                ),
            )
        }
    }
}

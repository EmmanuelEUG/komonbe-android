package com.emma.proyects.komonbe

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.emma.proyects.komonbe.core.firebase.KomonBeNotificationChannel
import com.emma.proyects.komonbe.core.navigation.MainAppScreen
import com.emma.proyects.komonbe.core.navigation.PushDeepLink
import com.emma.proyects.komonbe.ui.theme.KomonBeTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.MutableStateFlow

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val pendingDeepLink = MutableStateFlow<PushDeepLink?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        extractDeepLink(intent)
        enableEdgeToEdge()
        setContent {
            val deepLink by pendingDeepLink.collectAsStateWithLifecycle()
            KomonBeTheme {
                MainAppScreen(
                    pendingDeepLink = deepLink,
                    onConsumeDeepLink = { pendingDeepLink.value = null },
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        extractDeepLink(intent)
    }

    private fun extractDeepLink(intent: Intent?) {
        val eventType = intent?.getStringExtra(KomonBeNotificationChannel.EXTRA_EVENT_TYPE)
            ?.takeIf { it.isNotBlank() }
            ?: return
        val routeId = intent.getIntExtra(KomonBeNotificationChannel.EXTRA_ROUTE_ID, -1)
            .takeIf { it > 0 }
        val bookingId = intent.getIntExtra(KomonBeNotificationChannel.EXTRA_BOOKING_ID, -1)
            .takeIf { it > 0 }
        pendingDeepLink.value = PushDeepLink(
            eventType = eventType,
            routeId = routeId,
            bookingId = bookingId,
        )
    }
}

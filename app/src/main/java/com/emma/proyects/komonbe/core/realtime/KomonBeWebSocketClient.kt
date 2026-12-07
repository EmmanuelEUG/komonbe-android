package com.emma.proyects.komonbe.core.realtime

import com.emma.proyects.komonbe.core.di.ApiBaseUrl
import com.emma.proyects.komonbe.core.network.TokenProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.min

/**
 * POR IMPLEMENTAR (DESHABILITADO EN RUNTIME):
 * Persistent JWT-authenticated WebSocket client receiving in-app push events and broadcasting
 * or consuming live driver GPS telemetry over OkHttp.
 * Permanece desacoplado de MainAppViewModel mientras Push Notifications y GPS en vivo
 * operan vía Firebase Cloud Messaging (FCM) y Firebase Realtime Database.
 */
@Singleton
class KomonBeWebSocketClient @Inject constructor(
    private val okHttpClient: OkHttpClient,
    private val json: Json,
    private val tokenProvider: TokenProvider,
    @param:ApiBaseUrl private val baseUrl: String,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _connectionState = MutableStateFlow(RealtimeConnectionState.DISCONNECTED)
    val connectionState = _connectionState.asStateFlow()

    private val _notifications = MutableSharedFlow<RealtimeNotificationEvent>(extraBufferCapacity = 32)
    val notifications = _notifications.asSharedFlow()

    private val _liveLocationsByRoute = MutableStateFlow<Map<Int, LiveDriverLocationEvent>>(emptyMap())
    val liveLocationsByRoute = _liveLocationsByRoute.asStateFlow()

    @Volatile
    private var activeSocket: WebSocket? = null

    @Volatile
    private var shouldStayConnected: Boolean = false

    @Volatile
    private var reconnectAttempt: Int = 0

    private var reconnectJob: Job? = null

    @Synchronized
    fun connect() {
        val token = tokenProvider.currentToken()
        if (token.isNullOrBlank()) return

        shouldStayConnected = true
        if (activeSocket != null || _connectionState.value == RealtimeConnectionState.CONNECTING) {
            return
        }

        reconnectJob?.cancel()
        openSocket()
    }

    @Synchronized
    fun disconnect() {
        shouldStayConnected = false
        reconnectAttempt = 0
        reconnectJob?.cancel()
        reconnectJob = null
        activeSocket?.close(NORMAL_CLOSURE_CODE, "Sesión finalizada")
        activeSocket = null
        _connectionState.value = RealtimeConnectionState.DISCONNECTED
        _liveLocationsByRoute.value = emptyMap()
    }

    fun sendDriverLocation(
        routeId: Int,
        lat: Double,
        lng: Double,
        speedKmh: Double = 0.0,
        heading: Double = 0.0,
    ): Boolean {
        val socket = activeSocket ?: return false
        val frame = OutgoingWsFrameDto(
            type = "GPS_LOCATION_UPDATE",
            routeId = routeId,
            lat = lat,
            lng = lng,
            speedKmh = speedKmh,
            heading = heading,
            timestamp = Instant.now().toString(),
        )
        return socket.send(json.encodeToString(frame))
    }

    fun sendPing(): Boolean {
        val socket = activeSocket ?: return false
        val frame = OutgoingWsFrameDto(
            type = "PING",
            timestamp = Instant.now().toString(),
        )
        return socket.send(json.encodeToString(frame))
    }

    internal fun handleIncomingRawMessage(text: String) {
        val frame = runCatching { json.decodeFromString<IncomingWsFrameDto>(text) }.getOrNull() ?: return
        when (frame.type.uppercase()) {
            "CONNECTED" -> {
                reconnectAttempt = 0
                _connectionState.value = RealtimeConnectionState.CONNECTED
            }

            "NOTIFICATION_EVENT" -> {
                val title = frame.title?.takeIf { it.isNotBlank() } ?: return
                val body = frame.body.orEmpty()
                _notifications.tryEmit(
                    RealtimeNotificationEvent(
                        eventType = frame.eventType.orEmpty(),
                        title = title,
                        body = body,
                        routeId = frame.routeId,
                        bookingId = frame.bookingId,
                        data = frame.data,
                        timestamp = frame.timestamp,
                    ),
                )
            }

            "GPS_LOCATION_BROADCAST" -> {
                val routeId = frame.routeId ?: return
                val driverId = frame.driverId ?: return
                val lat = frame.lat ?: return
                val lng = frame.lng ?: return
                val locationEvent = LiveDriverLocationEvent(
                    routeId = routeId,
                    driverId = driverId,
                    lat = lat,
                    lng = lng,
                    speedKmh = frame.speedKmh ?: 0.0,
                    heading = frame.heading ?: 0.0,
                    timestamp = frame.timestamp,
                )
                _liveLocationsByRoute.update { current -> current + (routeId to locationEvent) }
            }
        }
    }

    private fun openSocket() {
        val token = tokenProvider.currentToken()
        if (!shouldStayConnected || token.isNullOrBlank()) {
            _connectionState.value = RealtimeConnectionState.DISCONNECTED
            return
        }

        _connectionState.value = RealtimeConnectionState.CONNECTING
        val wsUrl = WebSocketUrlResolver.resolve(baseUrl)
        val request = Request.Builder().url(wsUrl).build()

        activeSocket = okHttpClient.newWebSocket(
            request,
            object : WebSocketListener() {
                override fun onOpen(webSocket: WebSocket, response: Response) {
                    reconnectAttempt = 0
                    _connectionState.value = RealtimeConnectionState.CONNECTED
                }

                override fun onMessage(webSocket: WebSocket, text: String) {
                    handleIncomingRawMessage(text)
                }

                override fun onClosing(webSocket: WebSocket, code: Int, reason: String) {
                    webSocket.close(NORMAL_CLOSURE_CODE, null)
                }

                override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                    onSocketDisconnected(webSocket)
                }

                override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                    onSocketDisconnected(webSocket)
                }
            },
        )
    }

    @Synchronized
    private fun onSocketDisconnected(socket: WebSocket) {
        if (activeSocket === socket) {
            activeSocket = null
        }
        _connectionState.value = RealtimeConnectionState.DISCONNECTED
        if (shouldStayConnected && !tokenProvider.currentToken().isNullOrBlank()) {
            scheduleReconnect()
        }
    }

    private fun scheduleReconnect() {
        reconnectJob?.cancel()
        val delayMs = min(30_000L, 2_000L * (1L shl reconnectAttempt.coerceAtMost(4)))
        reconnectAttempt++
        reconnectJob = scope.launch {
            delay(delayMs)
            openSocket()
        }
    }

    private companion object {
        const val NORMAL_CLOSURE_CODE = 1000
    }
}

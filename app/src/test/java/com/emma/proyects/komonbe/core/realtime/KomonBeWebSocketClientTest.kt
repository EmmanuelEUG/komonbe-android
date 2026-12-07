package com.emma.proyects.komonbe.core.realtime

import com.emma.proyects.komonbe.core.network.TokenProvider
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class KomonBeWebSocketClientTest {

    private lateinit var okHttpClient: OkHttpClient
    private lateinit var mockWebSocket: WebSocket
    private lateinit var tokenProvider: TokenProvider
    private lateinit var client: KomonBeWebSocketClient
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    @Before
    fun setup() {
        okHttpClient = mockk()
        mockWebSocket = mockk(relaxed = true)
        tokenProvider = mockk()
        client = KomonBeWebSocketClient(
            okHttpClient = okHttpClient,
            json = json,
            tokenProvider = tokenProvider,
            baseUrl = "https://komonbe.example.com/",
        )
    }

    @Test
    fun `connect opens WebSocket when JWT present and skips when token missing`() {
        every { tokenProvider.currentToken() } returns null
        client.connect()
        assertEquals(RealtimeConnectionState.DISCONNECTED, client.connectionState.value)

        val requestSlot = slot<Request>()
        val listenerSlot = slot<WebSocketListener>()
        every { tokenProvider.currentToken() } returns "jwt-123"
        every { okHttpClient.newWebSocket(capture(requestSlot), capture(listenerSlot)) } returns mockWebSocket

        client.connect()
        assertEquals("https://komonbe.example.com/ws/komonbe", requestSlot.captured.url.toString())
        assertEquals(RealtimeConnectionState.CONNECTING, client.connectionState.value)

        client.handleIncomingRawMessage("""{"type":"CONNECTED","userId":7,"timestamp":"2026-12-02T15:20:00Z"}""")
        assertEquals(RealtimeConnectionState.CONNECTED, client.connectionState.value)
    }

    @Test
    fun `handleIncomingRawMessage emits notification and caches live GPS broadcast by routeId`() =
        runTest(UnconfinedTestDispatcher()) {
            var captured: RealtimeNotificationEvent? = null
            val collectJob = launch {
                captured = client.notifications.first()
            }

            client.handleIncomingRawMessage(
                """
                {
                  "type": "NOTIFICATION_EVENT",
                  "eventType": "TRIP_STARTED",
                  "title": "¡Tu viaje ha iniciado!",
                  "body": "Luis salió hacia Suchiapa.",
                  "routeId": 12,
                  "bookingId": 45,
                  "timestamp": "2026-12-02T15:20:00Z"
                }
                """.trimIndent(),
            )
            collectJob.join()

            assertEquals("TRIP_STARTED", captured?.eventType)
            assertEquals("¡Tu viaje ha iniciado!", captured?.title)
            assertEquals(12, captured?.routeId)

            client.handleIncomingRawMessage(
                """
                {
                  "type": "GPS_LOCATION_BROADCAST",
                  "routeId": 12,
                  "driverId": 1,
                  "lat": 16.7481,
                  "lng": -93.1140,
                  "speedKmh": 36.2,
                  "heading": 120.0,
                  "timestamp": "2026-12-02T15:20:05Z"
                }
                """.trimIndent(),
            )

            val live = client.liveLocationsByRoute.value[12]
            assertEquals(16.7481, live?.lat ?: 0.0, 1e-5)
            assertEquals(-93.1140, live?.lng ?: 0.0, 1e-5)
            assertEquals(36.2, live?.speedKmh ?: 0.0, 1e-3)
        }

    @Test
    fun `sendDriverLocation serializes GPS_LOCATION_UPDATE when connected and disconnects cleanly`() {
        assertFalse(client.sendDriverLocation(12, 16.74, -93.11))

        val payloadSlot = slot<String>()
        every { tokenProvider.currentToken() } returns "jwt-123"
        every { okHttpClient.newWebSocket(any(), any()) } returns mockWebSocket
        every { mockWebSocket.send(capture(payloadSlot)) } returns true

        client.connect()
        assertTrue(client.sendDriverLocation(routeId = 12, lat = 16.7481, lng = -93.1140, speedKmh = 28.0))
        assertTrue(payloadSlot.captured.contains("\"type\":\"GPS_LOCATION_UPDATE\""))
        assertTrue(payloadSlot.captured.contains("\"routeId\":12"))

        client.disconnect()
        assertEquals(RealtimeConnectionState.DISCONNECTED, client.connectionState.value)
        assertTrue(client.liveLocationsByRoute.value.isEmpty())
    }
}

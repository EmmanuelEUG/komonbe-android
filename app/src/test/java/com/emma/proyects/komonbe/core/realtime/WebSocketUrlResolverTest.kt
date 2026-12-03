package com.emma.proyects.komonbe.core.realtime

import org.junit.Assert.assertEquals
import org.junit.Test

class WebSocketUrlResolverTest {

    @Test
    fun `resolve converts https URL to wss WebSocket path cleanly`() {
        assertEquals(
            "wss://komonbe.example.com/ws/komonbe",
            WebSocketUrlResolver.resolve("https://komonbe.example.com/"),
        )
    }

    @Test
    fun `resolve converts http URL without trailing slash to ws endpoint`() {
        assertEquals(
            "ws://10.0.2.2:8080/ws/komonbe",
            WebSocketUrlResolver.resolve("http://10.0.2.2:8080"),
        )
    }
}

package com.emma.proyects.komonbe.core.network

import org.junit.Assert.assertEquals
import org.junit.Test

class BaseUrlResolverTest {

    @Test
    fun `resolve auto returns emulator host on emulator and localhost on physical device`() {
        assertEquals("http://10.0.2.2:8080/", BaseUrlResolver.resolve("auto", isEmulator = true))
        assertEquals("http://127.0.0.1:8080/", BaseUrlResolver.resolve("auto", isEmulator = false))
    }

    @Test
    fun `resolve keeps explicit URL and ensures trailing slash`() {
        assertEquals(
            "https://demo.ngrok-free.app/",
            BaseUrlResolver.resolve("https://demo.ngrok-free.app", isEmulator = false),
        )
    }
}

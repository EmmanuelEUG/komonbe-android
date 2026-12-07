package com.emma.proyects.komonbe.core.network

import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AuthInterceptorTest {

    @Test
    fun `notifies SessionExpiryHandler on 401 when request carries Bearer token`() = runTest {
        val handler = DefaultSessionExpiryHandler()
        var receivedEvent = false
        val job = launch(UnconfinedTestDispatcher(testScheduler)) {
            handler.sessionExpiredEvents.first()
            receivedEvent = true
        }

        val interceptor = AuthInterceptor(
            tokenProvider = TokenProvider { "jwt-token-valido" },
            sessionExpiryHandler = handler,
        )

        val chain = mockk<Interceptor.Chain>()
        val request = Request.Builder().url("https://komonbe.52.207.159.193.sslip.io/api/v1/bookings").build()
        every { chain.request() } returns request
        every { chain.proceed(any()) } answers {
            val sent = firstArg<Request>()
            assertEquals("Bearer jwt-token-valido", sent.header("Authorization"))
            Response.Builder()
                .request(sent)
                .protocol(Protocol.HTTP_1_1)
                .code(401)
                .message("Unauthorized")
                .body("""{"code":"UNAUTHORIZED"}""".toResponseBody("application/json".toMediaType()))
                .build()
        }

        val response = interceptor.intercept(chain)
        job.join()

        assertEquals(401, response.code)
        assertTrue(receivedEvent)
    }

    @Test
    fun `does not notify SessionExpiryHandler on 401 for unauthenticated login endpoint`() {
        val spyHandler = mockk<SessionExpiryHandler>(relaxed = true)
        val interceptor = AuthInterceptor(
            tokenProvider = TokenProvider { null },
            sessionExpiryHandler = spyHandler,
        )

        val chain = mockk<Interceptor.Chain>()
        val request = Request.Builder().url("https://komonbe.52.207.159.193.sslip.io/api/v1/auth/login").build()
        every { chain.request() } returns request
        every { chain.proceed(any()) } answers {
            val sent = firstArg<Request>()
            assertTrue(sent.header("Authorization") == null)
            Response.Builder()
                .request(sent)
                .protocol(Protocol.HTTP_1_1)
                .code(401)
                .message("Unauthorized")
                .body("{}".toResponseBody("application/json".toMediaType()))
                .build()
        }

        val response = interceptor.intercept(chain)
        assertEquals(401, response.code)
        verify(exactly = 0) { spyHandler.notifySessionExpired() }
    }
}

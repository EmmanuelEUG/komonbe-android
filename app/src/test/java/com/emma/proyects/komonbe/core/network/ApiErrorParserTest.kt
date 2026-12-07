package com.emma.proyects.komonbe.core.network

import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.ConnectException
import java.net.SocketTimeoutException

class ApiErrorParserTest {

    private val parser = ApiErrorParser(Json { ignoreUnknownKeys = true })

    @Test
    fun `parseHttpError extracts Ktor ErrorResponseDto code message and fieldErrors`() {
        val rawJson = """
            {
              "code": "INVALID_REGISTRATION_DATA",
              "message": "Las placas del vehículo son obligatorias",
              "timestamp": "2026-11-26T10:00:00Z",
              "fieldErrors": {
                "vehicle.plates": "Las placas del vehículo son obligatorias"
              }
            }
        """.trimIndent()

        val result = parser.parseHttpError(400, rawJson)
        assertEquals("INVALID_REGISTRATION_DATA", result.code)
        assertEquals("Las placas del vehículo son obligatorias", result.message)
        assertEquals("Las placas del vehículo son obligatorias", result.fieldErrors["vehicle.plates"])
    }

    @Test
    fun `parseHttpError falls back cleanly when body is malformed`() {
        val result = parser.parseHttpError(409, "not-json")
        assertEquals("HTTP_409", result.code)
        assertTrue(result.message.contains("Ya existe"))
    }

    @Test
    fun `fromThrowable maps ConnectException and SocketTimeoutException to Spanish messages`() {
        val connError = parser.fromThrowable(ConnectException("refused"), "http://10.0.2.2:8080/")
        assertEquals("CONNECTION_ERROR", connError.code)
        assertTrue(connError.message.contains("http://10.0.2.2:8080/"))

        val timeoutError = parser.fromThrowable(SocketTimeoutException("timeout"), "http://10.0.2.2:8080/")
        assertEquals("TIMEOUT_ERROR", timeoutError.code)
    }
}

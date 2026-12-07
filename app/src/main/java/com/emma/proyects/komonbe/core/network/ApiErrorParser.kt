package com.emma.proyects.komonbe.core.network

import com.emma.proyects.komonbe.features.auth.data.datasources.remote.models.ErrorResponseDto
import kotlinx.serialization.json.Json
import retrofit2.HttpException
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

/**
 * Translates Ktor ErrorResponseDto JSON and network exceptions into structured ApiException.
 */
class ApiErrorParser(
    private val json: Json,
) {
    fun parseHttpError(statusCode: Int, errorBody: String?): ApiException {
        if (!errorBody.isNullOrBlank()) {
            val parsed = runCatching { json.decodeFromString<ErrorResponseDto>(errorBody) }.getOrNull()
            if (parsed != null && !parsed.message.isNullOrBlank()) {
                return ApiException(
                    code = parsed.code,
                    message = parsed.message,
                    fieldErrors = parsed.fieldErrors.orEmpty(),
                )
            }
        }
        return ApiException(
            code = "HTTP_$statusCode",
            message = defaultHttpMessage(statusCode),
        )
    }

    fun fromThrowable(throwable: Throwable, baseUrl: String): ApiException = when (throwable) {
        is ApiException -> throwable
        is HttpException -> parseHttpError(
            statusCode = throwable.code(),
            errorBody = runCatching { throwable.response()?.errorBody()?.string() }.getOrNull(),
        )
        is ConnectException, is UnknownHostException -> ApiException(
            code = "CONNECTION_ERROR",
            message = "No se pudo conectar con el servidor KomonBe ($baseUrl). Verifica que el backend esté activo.",
        )
        is SocketTimeoutException -> ApiException(
            code = "TIMEOUT_ERROR",
            message = "El servidor tardó demasiado en responder. Intenta de nuevo.",
        )
        is IOException -> ApiException(
            code = "NETWORK_IO_ERROR",
            message = "Error de red al comunicarte con KomonBe. Verifica tu conexión.",
        )
        else -> ApiException(
            code = "UNKNOWN_ERROR",
            message = throwable.message?.takeIf { it.isNotBlank() }
                ?: "Ocurrió un error inesperado al procesar la solicitud.",
        )
    }

    private fun defaultHttpMessage(statusCode: Int): String = when (statusCode) {
        400 -> "Revisa los datos ingresados e inténtalo de nuevo."
        401 -> "Credenciales inválidas o sesión expirada."
        403 -> "No tienes permisos para realizar esta acción."
        404 -> "Servicio no encontrado en el servidor."
        409 -> "Ya existe una cuenta registrada con estos datos."
        in 500..599 -> "El servidor KomonBe encontró un error interno ($statusCode)."
        else -> "Error de comunicación ($statusCode)."
    }
}

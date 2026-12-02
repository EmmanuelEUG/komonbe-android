package com.emma.proyects.komonbe.core.network

import kotlinx.coroutines.CancellationException

/**
 * Executes a suspend repository operation and maps transport/HTTP failures via [ApiErrorParser],
 * rethrowing [CancellationException] so structured concurrency is never swallowed.
 */
suspend inline fun <T> executeApiCall(
    errorParser: ApiErrorParser,
    baseUrl: String,
    crossinline block: suspend () -> T,
): Result<T> = try {
    Result.success(block())
} catch (ce: CancellationException) {
    throw ce
} catch (t: Throwable) {
    Result.failure(errorParser.fromThrowable(t, baseUrl))
}

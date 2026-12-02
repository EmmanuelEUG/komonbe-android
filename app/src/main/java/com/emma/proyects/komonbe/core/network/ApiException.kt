package com.emma.proyects.komonbe.core.network

/**
 * Structured API or validation exception carrying backend error code and field-level messages.
 */
class ApiException(
    val code: String?,
    override val message: String,
    val fieldErrors: Map<String, String> = emptyMap(),
) : Exception(message)

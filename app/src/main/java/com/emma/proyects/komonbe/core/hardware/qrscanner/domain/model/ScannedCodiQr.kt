package com.emma.proyects.komonbe.core.hardware.qrscanner.domain.model

/**
 * Pure domain representation of a scanned Banxico / KomonBe CoDi payment QR payload.
 */
data class ScannedCodiQr(
    val rawPayload: String,
    val codiReference: String,
    val amountMxn: Double? = null,
    val isSandboxCheckoutUrl: Boolean = false,
)

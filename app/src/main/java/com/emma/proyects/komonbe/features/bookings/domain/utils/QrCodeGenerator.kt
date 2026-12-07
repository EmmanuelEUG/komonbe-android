package com.emma.proyects.komonbe.features.bookings.domain.utils

import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.common.BitMatrix
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel

/**
 * Generates high-error-correction ZXing QR matrices for CoDi checkouts in pure Kotlin (domain-safe).
 */
object QrCodeGenerator {

    fun encodeMatrix(payload: String, sizePx: Int = 512): BitMatrix {
        require(payload.isNotBlank()) { "El payload QR no puede estar vacío" }
        val hints = mapOf(
            EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.H,
            EncodeHintType.MARGIN to 2,
            EncodeHintType.CHARACTER_SET to "UTF-8",
        )
        return QRCodeWriter().encode(payload, BarcodeFormat.QR_CODE, sizePx, sizePx, hints)
    }
}

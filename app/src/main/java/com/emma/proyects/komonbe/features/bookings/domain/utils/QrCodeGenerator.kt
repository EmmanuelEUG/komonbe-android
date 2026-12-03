package com.emma.proyects.komonbe.features.bookings.domain.utils

import android.graphics.Bitmap
import android.graphics.Color
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.common.BitMatrix
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel

/**
 * Generates high-error-correction ZXing QR matrices and Android Bitmaps for CoDi checkouts.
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

    fun generateBitmap(payload: String, sizePx: Int = 512): Bitmap? {
        if (payload.isBlank()) return null
        return runCatching {
            val matrix = encodeMatrix(payload = payload, sizePx = sizePx)
            val width = matrix.width
            val height = matrix.height
            val pixels = IntArray(width * height)
            for (y in 0 until height) {
                val offset = y * width
                for (x in 0 until width) {
                    pixels[offset + x] = if (matrix[x, y]) Color.parseColor("#111827") else Color.WHITE
                }
            }
            Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).apply {
                setPixels(pixels, 0, width, 0, 0, width, height)
            }
        }.getOrNull()
    }
}

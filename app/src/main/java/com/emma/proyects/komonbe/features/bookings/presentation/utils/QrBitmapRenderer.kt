package com.emma.proyects.komonbe.features.bookings.presentation.utils

import android.graphics.Bitmap
import android.graphics.Color
import com.emma.proyects.komonbe.features.bookings.domain.utils.QrCodeGenerator

/**
 * Converts a pure ZXing [com.google.zxing.common.BitMatrix] from domain into an Android [Bitmap]
 * inside the presentation layer so `domain/` stays free of `android.*` dependencies.
 */
object QrBitmapRenderer {
    fun generateBitmap(payload: String, sizePx: Int = 512): Bitmap? {
        if (payload.isBlank()) return null
        return runCatching {
            val matrix = QrCodeGenerator.encodeMatrix(payload = payload, sizePx = sizePx)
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

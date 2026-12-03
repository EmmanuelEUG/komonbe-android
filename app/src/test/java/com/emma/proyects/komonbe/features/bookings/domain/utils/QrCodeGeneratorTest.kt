package com.emma.proyects.komonbe.features.bookings.domain.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class QrCodeGeneratorTest {

    @Test
    fun `encodeMatrix builds crisp square BitMatrix containing both dark and light modules`() {
        val matrix = QrCodeGenerator.encodeMatrix(
            payload = "CODI://PAY?ref=KMB-20261203-0045&amount=18.59",
            sizePx = 256,
        )

        assertEquals(256, matrix.width)
        assertEquals(256, matrix.height)

        var blackCount = 0
        for (y in 0 until matrix.height) {
            for (x in 0 until matrix.width) {
                if (matrix[x, y]) blackCount++
            }
        }
        assertTrue(blackCount > 500 && blackCount < 256 * 256)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `encodeMatrix rejects blank qr payload`() {
        QrCodeGenerator.encodeMatrix("   ")
    }
}

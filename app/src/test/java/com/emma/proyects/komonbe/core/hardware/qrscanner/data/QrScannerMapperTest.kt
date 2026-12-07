package com.emma.proyects.komonbe.core.hardware.qrscanner.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class QrScannerMapperTest {

    @Test
    fun `parses signed KomonBe sandbox checkout URL cleanly`() {
        val url = "https://komonbe.52.207.159.193.sslip.io/sandbox/codi/pay?ref=KMB-84920&sig=a1b2c3d4"
        val parsed = QrScannerMapper.parseCodiPayload(url)

        assertNotNull(parsed)
        assertEquals("KMB-84920", parsed?.codiReference)
        assertTrue(parsed?.isSandboxCheckoutUrl == true)
        assertEquals(url, parsed?.rawPayload)
    }

    @Test
    fun `parses Banxico JSON payload cleanly`() {
        val json = """{"TYP":"CODI","MOD":"P2P","REF":"KMB-55410","AMO":24.50}"""
        val parsed = QrScannerMapper.parseCodiPayload(json)

        assertNotNull(parsed)
        assertEquals("KMB-55410", parsed?.codiReference)
        assertEquals(24.50, parsed?.amountMxn ?: 0.0, 0.001)
        assertFalse(parsed?.isSandboxCheckoutUrl == true)
    }

    @Test
    fun `parses plain KMB reference string and rejects unrelated QR strings`() {
        val plain = QrScannerMapper.parseCodiPayload("KMB-99102")
        assertNotNull(plain)
        assertEquals("KMB-99102", plain?.codiReference)

        assertNull(QrScannerMapper.parseCodiPayload("https://example.com/menu"))
        assertNull(QrScannerMapper.parseCodiPayload("   "))
    }
}

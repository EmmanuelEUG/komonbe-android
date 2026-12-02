package com.emma.proyects.komonbe.features.routes.domain.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PolylineDecoderTest {

    @Test
    fun `decode returns empty list for blank string`() {
        assertTrue(PolylineDecoder.decode("   ").isEmpty())
    }

    @Test
    fun `decode parses canonical Google encoded polyline accurately`() {
        val points = PolylineDecoder.decode("_p~iF~ps|U_ulLnnqC_mqNvxq`@")
        assertEquals(3, points.size)
        assertEquals(38.5, points[0].lat, 1e-4)
        assertEquals(-120.2, points[0].lng, 1e-4)
        assertEquals(40.7, points[1].lat, 1e-4)
        assertEquals(-120.95, points[1].lng, 1e-4)
        assertEquals(43.252, points[2].lat, 1e-4)
        assertEquals(-126.453, points[2].lng, 1e-4)
    }

    @Test
    fun `decode handles truncated polyline safely without crashing`() {
        val points = PolylineDecoder.decode("_p~iF")
        assertTrue(points.isEmpty())
    }
}

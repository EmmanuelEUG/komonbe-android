package com.emma.proyects.komonbe.features.routes.domain.utils

import com.emma.proyects.komonbe.features.routes.domain.entities.LatLngPoint
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Decodes Google Encoded Polyline Algorithm strings (1e5 precision) into geographic coordinates.
 */
object PolylineDecoder {
    fun decode(encoded: String): List<LatLngPoint> {
        if (encoded.isBlank()) return emptyList()

        val points = mutableListOf<LatLngPoint>()
        var index = 0
        val length = encoded.length
        var lat = 0
        var lng = 0

        while (index < length) {
            val dLat = nextSignedValue(encoded, index) ?: break
            lat += dLat.first
            index = dLat.second

            val dLng = nextSignedValue(encoded, index) ?: break
            lng += dLng.first
            index = dLng.second

            points += LatLngPoint(
                lat = lat / 1e5,
                lng = lng / 1e5,
            )
        }
        return points
    }

    private fun nextSignedValue(encoded: String, startIndex: Int): Pair<Int, Int>? {
        var index = startIndex
        var shift = 0
        var result = 0
        while (index < encoded.length) {
            val b = encoded[index++].code - 63
            if (b < 0) return null
            result = result or ((b and 0x1F) shl shift)
            shift += 5
            if (b < 0x20) {
                val delta = if ((result and 1) != 0) (result shr 1).inv() else (result shr 1)
                return delta to index
            }
        }
        return null
    }
}

object RouteFormatters {
    private val clockFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("hh:mm a", Locale.US)

    fun formatIsoClock(
        isoInstant: String,
        zoneId: ZoneId = ZoneId.systemDefault(),
    ): String = runCatching {
        Instant.parse(isoInstant)
            .atZone(zoneId)
            .toLocalTime()
            .format(clockFormatter)
    }.getOrElse { isoInstant }

    fun formatMxn(amount: Double): String = String.format(Locale.US, "$%.2f", amount)

    fun formatKm(distanceKm: Double): String = String.format(Locale.US, "%.1f km", distanceKm)
}

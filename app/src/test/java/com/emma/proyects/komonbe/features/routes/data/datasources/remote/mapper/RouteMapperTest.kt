package com.emma.proyects.komonbe.features.routes.data.datasources.remote.mapper

import com.emma.proyects.komonbe.features.routes.data.datasources.remote.models.RouteSearchResultDto
import org.junit.Assert.assertEquals
import org.junit.Test

class RouteMapperTest {

    @Test
    fun `RouteSearchResultDto maps fields, coordinates and decodes polyline`() {
        val domain = RouteSearchResultDto(
            routeId = 42,
            driverName = "Luis Hernández",
            vehicleLabel = "Chevrolet Aveo • DSK-712-B",
            originName = "Parque Central",
            destinationName = "Suchiapa",
            encodedPolyline = "_p~iF~ps|U_ulLnnqC",
            departureTime = "2026-12-02T12:30:00Z",
            estimatedPickupTime = "2026-12-02T12:36:00Z",
            estimatedDropoffTime = "2026-12-02T12:54:00Z",
            pickupLat = 16.7590,
            pickupLng = -93.1440,
            dropoffLat = 16.7375,
            dropoffLng = -93.1535,
            walkToPickupMeters = 185,
            walkFromDropoffMeters = 90,
            subDistanceKm = 12.5,
            availableSeats = 3,
            driverContribution = 16.90,
            serviceFee = 1.69,
            totalSeatPrice = 18.59,
        ).toDomain()

        assertEquals(42, domain.routeId)
        assertEquals("Luis Hernández", domain.driverName)
        assertEquals(2, domain.routePath.size)
        assertEquals(16.7590, domain.pickupPoint.lat, 1e-6)
        assertEquals(-93.1535, domain.dropoffPoint.lng, 1e-6)
        assertEquals(185, domain.walkToPickupMeters)
        assertEquals(18.59, domain.totalSeatPrice, 1e-4)
    }
}

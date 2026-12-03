package com.emma.proyects.komonbe.features.bookings.data.datasources.remote.mapper

import com.emma.proyects.komonbe.features.bookings.data.datasources.remote.models.BookingDto
import com.emma.proyects.komonbe.features.bookings.data.datasources.remote.models.CodiOrderResponseDto
import com.emma.proyects.komonbe.features.bookings.data.datasources.remote.models.PaymentStatusResponseDto
import com.emma.proyects.komonbe.features.bookings.domain.entities.BookingStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class BookingMapperTest {

    @Test
    fun `BookingDto maps fields and status cleanly`() {
        val dto = BookingDto(
            bookingId = 45,
            routeId = 12,
            subDistanceKm = 12.5,
            amount = 18.59,
            driverContribution = 16.90,
            serviceFee = 1.69,
            status = "RESERVED",
            driverName = "Emmanuel",
            vehicleLabel = "Nissan Versa • DSK-892-A",
            estimatedPickupTime = "2026-12-03T12:36:00Z",
            estimatedDropoffTime = "2026-12-03T12:54:00Z",
            pickupLat = 16.7592,
            pickupLng = -93.1445,
            dropoffLat = 16.7372,
            dropoffLng = -93.1538,
            codiReference = null,
        )

        val mapped = dto.toDomain()
        assertEquals(45, mapped.bookingId)
        assertEquals(BookingStatus.RESERVED, mapped.status)
        assertNotNull(mapped.pickupPoint)
        assertEquals(16.7592, mapped.pickupPoint!!.lat, 1e-6)
        assertEquals(18.59, mapped.amount, 1e-2)
    }

    @Test
    fun `CodiOrderResponseDto and PaymentStatusResponseDto map PAID status cleanly`() {
        val orderDto = CodiOrderResponseDto(
            bookingId = 45,
            routeId = 12,
            passengerName = "Ana López",
            subDistanceKm = 12.5,
            codiReference = "KMB-1234",
            qrPayload = "CODI://PAY?ref=KMB-1234",
            amount = 18.59,
            driverContribution = 16.90,
            serviceFee = 1.69,
            status = "PENDING_PAYMENT",
            paymentProvider = "api.pey",
            expiresAt = "2026-12-03T13:00:00Z",
        )
        val statusDto = PaymentStatusResponseDto(
            bookingId = 45,
            codiReference = "KMB-1234",
            status = "PAID",
            paidAt = "2026-12-03T12:58:00Z",
        )

        assertEquals(BookingStatus.PENDING_PAYMENT, orderDto.toDomain().status)
        assertEquals(BookingStatus.PAID, statusDto.toDomain().status)
        assertEquals("2026-12-03T12:58:00Z", statusDto.toDomain().paidAt)
    }
}

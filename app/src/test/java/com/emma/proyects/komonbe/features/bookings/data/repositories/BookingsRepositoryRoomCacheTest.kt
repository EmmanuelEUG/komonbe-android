package com.emma.proyects.komonbe.features.bookings.data.repositories

import com.emma.proyects.komonbe.core.database.dao.BookingDao
import com.emma.proyects.komonbe.core.database.entity.CachedBookingEntity
import com.emma.proyects.komonbe.core.network.ApiErrorParser
import com.emma.proyects.komonbe.features.bookings.data.datasources.remote.api.BookingsApi
import com.emma.proyects.komonbe.features.bookings.data.datasources.remote.models.BookingDto
import com.emma.proyects.komonbe.features.bookings.domain.entities.BookingStatus
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.just
import io.mockk.mockk
import io.mockk.runs
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.net.ConnectException

class BookingsRepositoryRoomCacheTest {

    private lateinit var api: BookingsApi
    private lateinit var bookingDao: BookingDao
    private lateinit var repository: BookingsRepositoryImpl

    private val cachedEntity = CachedBookingEntity(
        bookingId = 77,
        routeId = 15,
        subDistanceKm = 8.4,
        amount = 14.50,
        driverContribution = 13.18,
        serviceFee = 1.32,
        status = "RESERVED",
        driverName = "Carlos",
        vehicleLabel = "Aveo • ABC-123",
        estimatedPickupTime = "2026-12-06T08:00:00Z",
        estimatedDropoffTime = "2026-12-06T08:30:00Z",
        pickupLat = 16.75,
        pickupLng = -93.11,
        dropoffLat = 16.62,
        dropoffLng = -93.09,
        codiReference = null,
        cachedAtEpochMs = 1700000000000L,
    )

    @Before
    fun setup() {
        api = mockk()
        bookingDao = mockk {
            coEvery { replaceAll(any()) } just runs
            coEvery { upsertAll(any()) } just runs
            coEvery { updateStatus(any(), any()) } just runs
            coEvery { clearAll() } just runs
        }
        val errorParser = ApiErrorParser(Json { ignoreUnknownKeys = true })
        repository = BookingsRepositoryImpl(
            api = api,
            bookingDao = bookingDao,
            errorParser = errorParser,
            baseUrl = "https://komonbe.52.207.159.193.sslip.io/",
        )
    }

    @Test
    fun `getMyBookings caches remote data into Room and clears offline flag`() = runTest {
        coEvery { api.getMyBookings() } returns listOf(
            BookingDto(
                bookingId = 77,
                routeId = 15,
                subDistanceKm = 8.4,
                amount = 14.50,
                driverContribution = 13.18,
                serviceFee = 1.32,
                status = "RESERVED",
                driverName = "Carlos",
                vehicleLabel = "Aveo • ABC-123",
                estimatedPickupTime = "2026-12-06T08:00:00Z",
                estimatedDropoffTime = "2026-12-06T08:30:00Z",
            ),
        )

        val result = repository.getMyBookings()

        assertTrue(result.isSuccess)
        assertEquals(1, result.getOrThrow().size)
        assertFalse(repository.observeOfflineCacheFlag().first())
        coVerify(exactly = 1) { bookingDao.replaceAll(match { it.size == 1 && it.first().bookingId == 77 }) }
    }

    @Test
    fun `getMyBookings falls back to Room cache and enables offline banner on network error`() = runTest {
        coEvery { api.getMyBookings() } throws ConnectException("Sin internet")
        coEvery { bookingDao.getAll() } returns listOf(cachedEntity)

        val result = repository.getMyBookings()

        assertTrue(result.isSuccess)
        val bookings = result.getOrThrow()
        assertEquals(1, bookings.size)
        assertEquals(77, bookings.first().bookingId)
        assertEquals(BookingStatus.RESERVED, bookings.first().status)
        assertTrue(repository.observeOfflineCacheFlag().first())
    }
}

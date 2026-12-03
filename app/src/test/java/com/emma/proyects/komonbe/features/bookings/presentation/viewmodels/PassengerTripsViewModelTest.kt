package com.emma.proyects.komonbe.features.bookings.presentation.viewmodels

import com.emma.proyects.komonbe.core.firebase.FirebasePushManager
import com.emma.proyects.komonbe.core.firebase.InAppPushNotification
import com.emma.proyects.komonbe.core.firebase.LiveDriverLocation
import com.emma.proyects.komonbe.core.firebase.LiveGpsRepository
import com.emma.proyects.komonbe.features.bookings.domain.entities.Booking
import com.emma.proyects.komonbe.features.bookings.domain.entities.BookingStatus
import com.emma.proyects.komonbe.features.bookings.domain.repositories.BookingsRepository
import com.emma.proyects.komonbe.features.bookings.domain.usecases.CancelBookingUseCase
import com.emma.proyects.komonbe.features.bookings.domain.usecases.GetPassengerBookingsUseCase
import com.emma.proyects.komonbe.features.routes.domain.entities.LatLngPoint
import com.emma.proyects.komonbe.features.routes.domain.entities.RouteStatus
import com.emma.proyects.komonbe.features.routes.domain.entities.TripRoute
import com.emma.proyects.komonbe.features.routes.domain.repositories.RoutesRepository
import com.emma.proyects.komonbe.features.routes.domain.usecases.GetRouteDetailsUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PassengerTripsViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private lateinit var bookingsRepository: BookingsRepository
    private lateinit var routesRepository: RoutesRepository
    private lateinit var liveGpsRepository: LiveGpsRepository
    private lateinit var firebasePushManager: FirebasePushManager
    private lateinit var pushFlow: MutableSharedFlow<InAppPushNotification>
    private lateinit var gpsFlow: MutableStateFlow<LiveDriverLocation?>

    private val sampleBooking = Booking(
        bookingId = 45,
        routeId = 12,
        subDistanceKm = 12.5,
        amount = 18.59,
        driverContribution = 16.90,
        serviceFee = 1.69,
        status = BookingStatus.RESERVED,
        driverName = "Emmanuel",
        vehicleLabel = "Nissan Versa",
        estimatedPickupTime = "2026-12-03T13:00:00Z",
        estimatedDropoffTime = "2026-12-03T13:30:00Z",
        pickupPoint = LatLngPoint(16.7530, -93.1157),
        dropoffPoint = LatLngPoint(16.6214, -93.0992),
        codiReference = null,
    )

    private val sampleRoute = TripRoute(
        id = 12,
        driverId = 1,
        driverName = "Emmanuel",
        vehicleLabel = "Nissan Versa",
        originName = "Parque Central",
        destinationName = "Suchiapa",
        encodedPolyline = "",
        routePath = emptyList(),
        distanceKm = 20.0,
        durationSeconds = 1800,
        departureTime = "2026-12-03T12:50:00Z",
        estimatedArrivalTime = "2026-12-03T13:35:00Z",
        totalSeatsOffered = 4,
        availableSeats = 3,
        fullRouteDriverContribution = 27.04,
        fullRouteServiceFee = 2.70,
        fullRouteSeatPrice = 29.74,
        status = RouteStatus.IN_PROGRESS,
    )

    @Before
    fun setup() {
        Dispatchers.setMain(dispatcher)
        bookingsRepository = mockk()
        routesRepository = mockk()
        liveGpsRepository = mockk()
        pushFlow = MutableSharedFlow(extraBufferCapacity = 4)
        gpsFlow = MutableStateFlow(null)
        firebasePushManager = mockk {
            every { inAppNotifications } returns pushFlow
        }
        every { liveGpsRepository.observeRouteLocation(12) } returns gpsFlow
        coEvery { routesRepository.getRouteDetails(12) } returns Result.success(sampleRoute)
        coEvery { bookingsRepository.getMyBookings() } returns Result.success(listOf(sampleBooking))
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel() = PassengerTripsViewModel(
        getPassengerBookingsUseCase = GetPassengerBookingsUseCase(bookingsRepository),
        cancelBookingUseCase = CancelBookingUseCase(bookingsRepository),
        getRouteDetailsUseCase = GetRouteDetailsUseCase(routesRepository),
        liveGpsRepository = liveGpsRepository,
        firebasePushManager = firebasePushManager,
    )

    @Test
    fun `observes Firebase Realtime GPS telemetry for active booking`() = runTest(dispatcher) {
        val vm = createViewModel()
        advanceUntilIdle()

        assertEquals(45, vm.uiState.value.activeBooking?.bookingId)
        assertNotNull(vm.uiState.value.activeRoute)

        gpsFlow.value = LiveDriverLocation(
            routeId = 12,
            driverId = 1,
            lat = 16.7100,
            lng = -93.1050,
            speedKmh = 38.0,
            heading = 180.0,
            timestampEpochMs = 1700000000000L,
        )
        advanceUntilIdle()

        assertEquals(16.7100, vm.uiState.value.liveDriverLocation!!.lat, 1e-5)
        assertEquals(38.0, vm.uiState.value.liveDriverLocation!!.speedKmh, 1e-2)
    }

    @Test
    fun `cancelActiveBooking updates status and refreshes list`() = runTest(dispatcher) {
        val cancelled = sampleBooking.copy(status = BookingStatus.CANCELLED)
        coEvery { bookingsRepository.cancelBooking(45) } returns Result.success(cancelled)
        coEvery { bookingsRepository.getMyBookings() } returnsMany listOf(
            Result.success(listOf(sampleBooking)),
            Result.success(listOf(cancelled)),
        )

        val vm = createViewModel()
        advanceUntilIdle()
        vm.cancelActiveBooking()
        advanceUntilIdle()

        coVerify(exactly = 1) { bookingsRepository.cancelBooking(45) }
        assertEquals("Reserva cancelada y asiento liberado", vm.uiState.value.statusMessage)
    }
}

package com.emma.proyects.komonbe.features.bookings.presentation.viewmodels

import com.emma.proyects.komonbe.core.network.ApiException
import com.emma.proyects.komonbe.features.auth.domain.entities.AuthSession
import com.emma.proyects.komonbe.features.auth.domain.entities.User
import com.emma.proyects.komonbe.features.auth.domain.entities.UserRole
import com.emma.proyects.komonbe.features.auth.domain.repositories.AuthRepository
import com.emma.proyects.komonbe.features.auth.domain.usecases.ObserveSessionUseCase
import com.emma.proyects.komonbe.features.bookings.domain.entities.Booking
import com.emma.proyects.komonbe.features.bookings.domain.entities.BookingStatus
import com.emma.proyects.komonbe.features.bookings.domain.repositories.BookingsRepository
import com.emma.proyects.komonbe.features.bookings.domain.usecases.GetPassengerBookingsUseCase
import com.emma.proyects.komonbe.features.bookings.domain.usecases.ObserveBookingsOfflineModeUseCase
import com.emma.proyects.komonbe.features.bookings.presentation.screens.TripHistoryFilter
import com.emma.proyects.komonbe.features.routes.domain.entities.DriverRouteWithBookings
import com.emma.proyects.komonbe.features.routes.domain.entities.LatLngPoint
import com.emma.proyects.komonbe.features.routes.domain.entities.RouteStatus
import com.emma.proyects.komonbe.features.routes.domain.entities.TripRoute
import com.emma.proyects.komonbe.features.routes.domain.repositories.RoutesRepository
import com.emma.proyects.komonbe.features.routes.domain.usecases.GetDriverRoutesUseCase
import com.emma.proyects.komonbe.features.routes.domain.usecases.GetRouteDetailsUseCase
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TripHistoryViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private lateinit var authRepository: AuthRepository
    private lateinit var routesRepository: RoutesRepository
    private lateinit var bookingsRepository: BookingsRepository
    private lateinit var sessionFlow: MutableStateFlow<AuthSession?>
    private lateinit var offlineFlow: MutableStateFlow<Boolean>

    private val baseRoute = TripRoute(
        id = 10,
        driverId = 1,
        driverName = "Emmanuel",
        vehicleLabel = "Nissan Versa • ABC-123",
        originName = "Parque Central",
        destinationName = "Suchiapa",
        encodedPolyline = "",
        routePath = emptyList(),
        distanceKm = 20.0,
        durationSeconds = 1800,
        departureTime = "2026-12-07T07:00:00Z",
        estimatedArrivalTime = "2026-12-07T07:30:00Z",
        totalSeatsOffered = 4,
        availableSeats = 2,
        fullRouteDriverContribution = 25.0,
        fullRouteServiceFee = 2.5,
        fullRouteSeatPrice = 27.5,
        status = RouteStatus.ACTIVE,
    )

    private val baseBooking = Booking(
        bookingId = 101,
        routeId = 10,
        subDistanceKm = 12.0,
        amount = 22.0,
        driverContribution = 20.0,
        serviceFee = 2.0,
        status = BookingStatus.PAID,
        driverName = "Emmanuel",
        vehicleLabel = "Nissan Versa • ABC-123",
        estimatedPickupTime = "2026-12-07T07:10:00Z",
        estimatedDropoffTime = "2026-12-07T07:30:00Z",
        pickupPoint = LatLngPoint(16.75, -93.11),
        dropoffPoint = LatLngPoint(16.62, -93.09),
        codiReference = "CODI-001",
    )

    @Before
    fun setup() {
        Dispatchers.setMain(dispatcher)
        sessionFlow = MutableStateFlow(null)
        offlineFlow = MutableStateFlow(false)
        authRepository = mockk {
            every { observeSession() } returns sessionFlow
        }
        routesRepository = mockk {
            coEvery { getRouteDetails(any()) } returns Result.success(baseRoute)
        }
        bookingsRepository = mockk {
            every { observeOfflineCacheFlag() } returns offlineFlow
        }
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel() = TripHistoryViewModel(
        observeSessionUseCase = ObserveSessionUseCase(authRepository),
        getDriverRoutesUseCase = GetDriverRoutesUseCase(routesRepository),
        getPassengerBookingsUseCase = GetPassengerBookingsUseCase(bookingsRepository),
        getRouteDetailsUseCase = GetRouteDetailsUseCase(routesRepository),
        observeBookingsOfflineModeUseCase = ObserveBookingsOfflineModeUseCase(bookingsRepository),
    )

    @Test
    fun `driver history loads routes and filters between active and finished`() = runTest(dispatcher) {
        val activeEntry = DriverRouteWithBookings(route = baseRoute.copy(id = 11, status = RouteStatus.ACTIVE), passengers = emptyList())
        val completedEntry = DriverRouteWithBookings(route = baseRoute.copy(id = 12, status = RouteStatus.COMPLETED), passengers = emptyList())
        val cancelledEntry = DriverRouteWithBookings(route = baseRoute.copy(id = 13, status = RouteStatus.CANCELLED), passengers = emptyList())
        coEvery { routesRepository.getDriverActiveRoutes() } returns Result.success(
            listOf(completedEntry, activeEntry, cancelledEntry),
        )

        val vm = createViewModel()
        sessionFlow.value = AuthSession(
            accessToken = "jwt",
            expiresInSeconds = 3600L,
            user = User(1, "Emmanuel", "e@gmail.com", UserRole.DRIVER, null),
        )
        advanceUntilIdle()

        assertEquals(3, vm.uiState.value.totalCount)
        assertEquals(listOf(11, 12, 13), vm.uiState.value.filteredDriverRoutes.map { it.route.id })

        vm.selectFilter(TripHistoryFilter.ACTIVE)
        assertEquals(listOf(11), vm.uiState.value.filteredDriverRoutes.map { it.route.id })

        vm.selectFilter(TripHistoryFilter.FINISHED)
        assertEquals(listOf(12, 13), vm.uiState.value.filteredDriverRoutes.map { it.route.id })
        assertNull(vm.uiState.value.error)
        assertFalse(vm.uiState.value.isLoading)
    }

    @Test
    fun `passenger history separates active vs cancelled and failed bookings and reflects offline flag`() = runTest(dispatcher) {
        val reserved = baseBooking.copy(bookingId = 201, status = BookingStatus.RESERVED)
        val cancelled = baseBooking.copy(bookingId = 202, status = BookingStatus.CANCELLED)
        val failed = baseBooking.copy(bookingId = 203, status = BookingStatus.FAILED)
        coEvery { bookingsRepository.getMyBookings() } returns Result.success(listOf(reserved, cancelled, failed))

        val vm = createViewModel()
        sessionFlow.value = AuthSession(
            accessToken = "jwt",
            expiresInSeconds = 3600L,
            user = User(2, "Ana", "a@gmail.com", UserRole.PASSENGER, null),
        )
        offlineFlow.value = true
        advanceUntilIdle()

        assertTrue(vm.uiState.value.isOfflineMode)
        assertEquals(listOf(203, 202, 201), vm.uiState.value.filteredPassengerBookings.map { it.bookingId })

        vm.selectFilter(TripHistoryFilter.ACTIVE)
        assertEquals(listOf(201), vm.uiState.value.filteredPassengerBookings.map { it.bookingId })

        vm.selectFilter(TripHistoryFilter.FINISHED)
        assertEquals(listOf(203, 202), vm.uiState.value.filteredPassengerBookings.map { it.bookingId })
    }

    @Test
    fun `refresh exposes API error cleanly`() = runTest(dispatcher) {
        coEvery { bookingsRepository.getMyBookings() } returns Result.failure(
            ApiException(code = "SERVER_ERROR", message = "Error temporal"),
        )

        val vm = createViewModel()
        sessionFlow.value = AuthSession(
            accessToken = "jwt",
            expiresInSeconds = 3600L,
            user = User(2, "Ana", "a@gmail.com", UserRole.PASSENGER, null),
        )
        advanceUntilIdle()

        assertEquals("Error temporal", vm.uiState.value.error)
        assertFalse(vm.uiState.value.isLoading)
        assertTrue(vm.uiState.value.isFilteredListEmpty)
    }

    @Test
    fun `passenger history classifies PAID booking as finished when its route is COMPLETED or CANCELLED`() =
        runTest(dispatcher) {
            val activePaid = baseBooking.copy(bookingId = 301, routeId = 10, status = BookingStatus.PAID)
            val completedPaid = baseBooking.copy(bookingId = 302, routeId = 20, status = BookingStatus.PAID)
            val cancelledRoutePaid = baseBooking.copy(bookingId = 303, routeId = 30, status = BookingStatus.RESERVED)

            coEvery { bookingsRepository.getMyBookings() } returns Result.success(
                listOf(activePaid, completedPaid, cancelledRoutePaid),
            )
            coEvery { routesRepository.getRouteDetails(10) } returns Result.success(
                baseRoute.copy(id = 10, status = RouteStatus.IN_PROGRESS),
            )
            coEvery { routesRepository.getRouteDetails(20) } returns Result.success(
                baseRoute.copy(id = 20, status = RouteStatus.COMPLETED),
            )
            coEvery { routesRepository.getRouteDetails(30) } returns Result.success(
                baseRoute.copy(id = 30, status = RouteStatus.CANCELLED),
            )

            val vm = createViewModel()
            sessionFlow.value = AuthSession(
                accessToken = "jwt",
                expiresInSeconds = 3600L,
                user = User(2, "Ana", "a@gmail.com", UserRole.PASSENGER, null),
            )
            advanceUntilIdle()

            vm.selectFilter(TripHistoryFilter.ACTIVE)
            assertEquals(listOf(301), vm.uiState.value.filteredPassengerBookings.map { it.bookingId })

            vm.selectFilter(TripHistoryFilter.FINISHED)
            assertEquals(listOf(303, 302), vm.uiState.value.filteredPassengerBookings.map { it.bookingId })
            assertEquals(RouteStatus.COMPLETED, vm.uiState.value.passengerRoutesById[20]?.status)
        }

    @Test
    fun `passenger history treats REFUNDED booking as finished even if route is still ACTIVE`() =
        runTest(dispatcher) {
            val refundedBooking = baseBooking.copy(
                bookingId = 304,
                routeId = 10,
                status = BookingStatus.REFUNDED,
                refundReference = "RMB-20261207-0304",
            )
            coEvery { bookingsRepository.getMyBookings() } returns Result.success(listOf(refundedBooking))
            coEvery { routesRepository.getRouteDetails(10) } returns Result.success(
                baseRoute.copy(id = 10, status = RouteStatus.ACTIVE),
            )

            val vm = createViewModel()
            sessionFlow.value = AuthSession(
                accessToken = "jwt",
                expiresInSeconds = 3600L,
                user = User(2, "Ana", "a@gmail.com", UserRole.PASSENGER, null),
            )
            advanceUntilIdle()

            vm.selectFilter(TripHistoryFilter.ACTIVE)
            assertTrue(vm.uiState.value.filteredPassengerBookings.isEmpty())

            vm.selectFilter(TripHistoryFilter.FINISHED)
            assertEquals(listOf(304), vm.uiState.value.filteredPassengerBookings.map { it.bookingId })
        }
}

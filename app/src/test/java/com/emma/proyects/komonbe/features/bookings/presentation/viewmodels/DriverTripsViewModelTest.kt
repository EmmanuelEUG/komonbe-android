package com.emma.proyects.komonbe.features.bookings.presentation.viewmodels

import com.emma.proyects.komonbe.core.hardware.gps.domain.GpsRepository
import com.emma.proyects.komonbe.core.hardware.gps.domain.model.GpsLocationModel
import com.emma.proyects.komonbe.core.hardware.gps.domain.usecases.GetLastKnownGpsUseCase
import com.emma.proyects.komonbe.core.hardware.gps.domain.usecases.ObserveGpsLocationUseCase
import com.emma.proyects.komonbe.core.hardware.haptics.domain.HapticRepository
import com.emma.proyects.komonbe.core.hardware.haptics.domain.usecases.TriggerHapticFeedbackUseCase
import com.emma.proyects.komonbe.core.hardware.qrscanner.data.QrScannerMapper
import com.emma.proyects.komonbe.core.hardware.qrscanner.domain.QrScannerRepository
import com.emma.proyects.komonbe.core.hardware.qrscanner.domain.usecases.ScanCodiQrUseCase
import com.emma.proyects.komonbe.features.bookings.domain.entities.BookingStatus
import com.emma.proyects.komonbe.features.bookings.domain.entities.PaymentConfirmation
import com.emma.proyects.komonbe.features.bookings.domain.repositories.BookingsRepository
import com.emma.proyects.komonbe.features.bookings.domain.usecases.RefundBookingByQrUseCase
import com.emma.proyects.komonbe.features.notifications.domain.entities.PushAlert
import com.emma.proyects.komonbe.features.notifications.domain.repositories.PushRepository
import com.emma.proyects.komonbe.features.notifications.domain.usecases.ObservePushAlertsUseCase
import com.emma.proyects.komonbe.features.routes.domain.entities.DriverPassengerBooking
import com.emma.proyects.komonbe.features.routes.domain.entities.DriverRouteWithBookings
import com.emma.proyects.komonbe.features.routes.domain.entities.LatLngPoint
import com.emma.proyects.komonbe.features.routes.domain.entities.RouteStatus
import com.emma.proyects.komonbe.features.routes.domain.entities.TripRoute
import com.emma.proyects.komonbe.features.routes.domain.repositories.RealtimeGpsRepository
import com.emma.proyects.komonbe.features.routes.domain.repositories.RoutesRepository
import com.emma.proyects.komonbe.features.routes.domain.usecases.GetDriverRoutesUseCase
import com.emma.proyects.komonbe.features.routes.domain.usecases.LiveDriverGpsUseCase
import com.emma.proyects.komonbe.features.routes.domain.usecases.RequestRouteRefundsUseCase
import com.emma.proyects.komonbe.features.routes.domain.usecases.UpdateRouteStatusUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.runs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DriverTripsViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private lateinit var routesRepository: RoutesRepository
    private lateinit var bookingsRepository: BookingsRepository
    private lateinit var gpsRepository: GpsRepository
    private lateinit var realtimeGpsRepository: RealtimeGpsRepository
    private lateinit var pushRepository: PushRepository
    private lateinit var hapticRepository: HapticRepository
    private lateinit var qrScannerRepository: QrScannerRepository

    private val baseRoute = TripRoute(
        id = 12,
        driverId = 1,
        driverName = "Emmanuel",
        vehicleLabel = "Nissan Versa",
        originName = "Parque Central",
        destinationName = "Suchiapa",
        encodedPolyline = "",
        routePath = listOf(LatLngPoint(16.7530, -93.1157)),
        distanceKm = 20.0,
        durationSeconds = 1800,
        departureTime = "2026-12-03T12:50:00Z",
        estimatedArrivalTime = "2026-12-03T13:35:00Z",
        totalSeatsOffered = 4,
        availableSeats = 3,
        fullRouteDriverContribution = 27.04,
        fullRouteServiceFee = 2.70,
        fullRouteSeatPrice = 29.74,
        status = RouteStatus.ACTIVE,
    )

    private val entryActive = DriverRouteWithBookings(
        route = baseRoute,
        passengers = listOf(
            DriverPassengerBooking(
                bookingId = 45,
                passengerName = "Ana López",
                pickupLabel = "Parque Central",
                dropoffLabel = "Plaza Cristal",
                pickupPoint = LatLngPoint(16.7530, -93.1157),
                dropoffPoint = LatLngPoint(16.7544, -93.1490),
                subDistanceKm = 12.5,
                driverContribution = 16.90,
                totalAmount = 18.59,
                status = "RESERVED",
            ),
        ),
    )

    @Before
    fun setup() {
        Dispatchers.setMain(dispatcher)
        routesRepository = mockk()
        bookingsRepository = mockk()
        qrScannerRepository = mockk {
            every { hasCameraHardware() } returns true
            every { hasCameraPermission() } returns true
            every { parseCodiPayload(any()) } answers { QrScannerMapper.parseCodiPayload(firstArg()) }
        }
        gpsRepository = mockk {
            every { hasLocationPermission() } returns true
            every { getLastKnownLocation() } returns GpsLocationModel(
                point = LatLngPoint(16.7530, -93.1157),
                speedKmh = 35.0,
                headingDeg = 120.0,
            )
            every { observeLocationStream(any(), any()) } returns flowOf(
                GpsLocationModel(LatLngPoint(16.7400, -93.1100), 40.0, 140.0),
            )
        }
        realtimeGpsRepository = mockk {
            coEvery { publishDriverLocation(any()) } just runs
            coEvery { clearRouteLocation(any()) } just runs
        }
        pushRepository = mockk {
            every { observeInAppAlerts() } returns MutableSharedFlow<PushAlert>()
        }
        hapticRepository = mockk {
            every { isHapticAvailable() } returns false
            coEvery { playFeedback(any()) } returns Result.success(Unit)
        }
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel() = DriverTripsViewModel(
        getDriverRoutesUseCase = GetDriverRoutesUseCase(routesRepository),
        updateRouteStatusUseCase = UpdateRouteStatusUseCase(routesRepository),
        requestRouteRefundsUseCase = RequestRouteRefundsUseCase(routesRepository),
        refundBookingByQrUseCase = RefundBookingByQrUseCase(bookingsRepository),
        scanCodiQrUseCase = ScanCodiQrUseCase(qrScannerRepository),
        getLastKnownGpsUseCase = GetLastKnownGpsUseCase(gpsRepository),
        observeGpsLocationUseCase = ObserveGpsLocationUseCase(gpsRepository),
        liveDriverGpsUseCase = LiveDriverGpsUseCase(realtimeGpsRepository),
        observePushAlertsUseCase = ObservePushAlertsUseCase(pushRepository),
        triggerHapticFeedbackUseCase = TriggerHapticFeedbackUseCase(hapticRepository),
    )

    @Test
    fun `startTrip transitions route to IN_PROGRESS only after all passengers paid and streams GPS`() = runTest(dispatcher) {
        val paidPassenger = entryActive.passengers.first().copy(status = "PAID")
        val paidEntry = entryActive.copy(passengers = listOf(paidPassenger))
        val inProgressRoute = baseRoute.copy(status = RouteStatus.IN_PROGRESS)
        val entryInProgress = paidEntry.copy(route = inProgressRoute)

        coEvery { routesRepository.getDriverActiveRoutes() } returnsMany listOf(
            Result.success(listOf(paidEntry)),
            Result.success(listOf(entryInProgress)),
        )
        coEvery { routesRepository.updateRouteStatus(12, RouteStatus.IN_PROGRESS) } returns Result.success(inProgressRoute)

        val vm = createViewModel()
        advanceUntilIdle()
        assertEquals(RouteStatus.ACTIVE, vm.uiState.value.activeRouteEntry?.route?.status)
        assertEquals(false, vm.uiState.value.hasUnpaidPassengers)

        vm.startTrip()
        advanceUntilIdle()

        assertEquals(RouteStatus.IN_PROGRESS, vm.uiState.value.activeRouteEntry?.route?.status)
        coVerify(atLeast = 1) { realtimeGpsRepository.publishDriverLocation(match { it.routeId == 12 }) }
    }

    @Test
    fun `startTrip blocks transition to IN_PROGRESS when any booked passenger has not paid`() = runTest(dispatcher) {
        val reservedPassenger = entryActive.passengers.first().copy(status = "RESERVED")
        val pendingPassenger = reservedPassenger.copy(bookingId = 46, status = "PENDING_PAYMENT")
        val mixedEntry = entryActive.copy(passengers = listOf(reservedPassenger.copy(status = "PAID"), pendingPassenger))

        coEvery { routesRepository.getDriverActiveRoutes() } returns Result.success(listOf(mixedEntry))

        val vm = createViewModel()
        advanceUntilIdle()
        assertEquals(1, vm.uiState.value.unpaidPassengersCount)
        assertEquals(true, vm.uiState.value.hasUnpaidPassengers)

        vm.startTrip()
        advanceUntilIdle()

        coVerify(exactly = 0) { routesRepository.updateRouteStatus(any(), any()) }
        assertEquals(RouteStatus.ACTIVE, vm.uiState.value.activeRouteEntry?.route?.status)
        assertEquals(
            "Faltan 1 pasajero(s) por pagar con CoDi antes de iniciar el viaje.",
            vm.uiState.value.error,
        )
    }

    @Test
    fun `completeTrip clears Firebase live route node and updates backend status`() = runTest(dispatcher) {
        val inProgressRoute = baseRoute.copy(status = RouteStatus.IN_PROGRESS)
        val completedRoute = baseRoute.copy(status = RouteStatus.COMPLETED)
        coEvery { routesRepository.getDriverActiveRoutes() } returnsMany listOf(
            Result.success(listOf(entryActive.copy(route = inProgressRoute))),
            Result.success(emptyList()),
        )
        coEvery { routesRepository.updateRouteStatus(12, RouteStatus.COMPLETED) } returns Result.success(completedRoute)

        val vm = createViewModel()
        advanceUntilIdle()
        vm.completeTrip()
        advanceUntilIdle()

        coVerify(exactly = 1) { realtimeGpsRepository.clearRouteLocation(12) }
        coVerify(exactly = 1) { routesRepository.updateRouteStatus(12, RouteStatus.COMPLETED) }
    }

    @Test
    fun `unstarted zero-passenger route stays visible and opens map detail then cancels`() = runTest(dispatcher) {
        val emptyEntry = DriverRouteWithBookings(route = baseRoute.copy(id = 33, status = RouteStatus.ACTIVE), passengers = emptyList())
        val cancelledRoute = emptyEntry.route.copy(status = RouteStatus.CANCELLED)
        coEvery { routesRepository.getDriverActiveRoutes() } returnsMany listOf(
            Result.success(listOf(emptyEntry)),
            Result.success(emptyList()),
        )
        coEvery { routesRepository.updateRouteStatus(33, RouteStatus.CANCELLED) } returns Result.success(cancelledRoute)

        val vm = createViewModel()
        advanceUntilIdle()

        assertEquals(1, vm.uiState.value.visibleRoutes.size)
        assertEquals(33, vm.uiState.value.visibleRoutes.first().route.id)
        assertEquals(false, vm.uiState.value.isViewingDetail)

        vm.openRouteDetail(33)
        assertEquals(true, vm.uiState.value.isViewingDetail)
        assertEquals(33, vm.uiState.value.activeRouteEntry?.route?.id)

        vm.closeRouteDetail()
        assertEquals(false, vm.uiState.value.isViewingDetail)

        vm.openRouteDetail(33)
        vm.cancelRoute()
        advanceUntilIdle()

        assertEquals(false, vm.uiState.value.isViewingDetail)
        assertEquals("Ruta #33 cancelada", vm.uiState.value.statusMessage)
        coVerify(exactly = 1) { routesRepository.updateRouteStatus(33, RouteStatus.CANCELLED) }
    }

    @Test
    fun `cancelled booking is excluded from activePassengers when same passenger rebooks`() =
        runTest(dispatcher) {
            val cancelledBooking = DriverPassengerBooking(
                bookingId = 44,
                passengerName = "Emiliano Maza Alcántara",
                pickupLabel = "Mi ubicación",
                dropoffLabel = "UPChiapas",
                pickupPoint = LatLngPoint(16.7530, -93.1157),
                dropoffPoint = LatLngPoint(16.6156, -93.0912),
                subDistanceKm = 14.2,
                driverContribution = 19.17,
                totalAmount = 21.09,
                status = "CANCELLED",
            )
            val activeRebooked = cancelledBooking.copy(bookingId = 45, status = "RESERVED")
            val entry = DriverRouteWithBookings(
                route = baseRoute.copy(availableSeats = 2, totalSeatsOffered = 3),
                passengers = listOf(cancelledBooking, activeRebooked),
            )
            coEvery { routesRepository.getDriverActiveRoutes() } returns Result.success(listOf(entry))

            val vm = createViewModel()
            advanceUntilIdle()

            assertEquals(1, vm.uiState.value.bookedCount)
            assertEquals(listOf(45), vm.uiState.value.activePassengers.map { it.bookingId })
            assertEquals(21.09, vm.uiState.value.expectedToCollectTotal, 0.01)
        }

    @Test
    fun `cancelRoute requests refund QR while PAID passenger exists and cancels only after refund`() =
        runTest(dispatcher) {
            val paidPassenger = entryActive.passengers.first().copy(status = "PAID")
            val refundPendingPassenger = paidPassenger.copy(status = "REFUND_PENDING")
            val paidEntry = entryActive.copy(passengers = listOf(paidPassenger))
            val pendingEntry = entryActive.copy(passengers = listOf(refundPendingPassenger))
            val refundedClearedEntry = entryActive.copy(passengers = emptyList())
            val cancelledRoute = baseRoute.copy(status = RouteStatus.CANCELLED)

            coEvery { routesRepository.getDriverActiveRoutes() } returnsMany listOf(
                Result.success(listOf(paidEntry)),
                Result.success(listOf(pendingEntry)),
                Result.success(listOf(refundedClearedEntry)),
                Result.success(emptyList()),
            )
            coEvery { routesRepository.requestRouteRefunds(12) } returns Result.success(pendingEntry)
            coEvery { bookingsRepository.refundByCodiQr(any()) } returns Result.success(
                PaymentConfirmation(
                    bookingId = 45,
                    routeId = 12,
                    status = BookingStatus.REFUNDED,
                    paidAt = "2026-12-07T14:00:00Z",
                    passengerName = "Ana López",
                    amountPaid = 18.59,
                    driverNotified = true,
                    passengerNotified = true,
                ),
            )
            coEvery { routesRepository.updateRouteStatus(12, RouteStatus.CANCELLED) } returns Result.success(cancelledRoute)

            val vm = createViewModel()
            advanceUntilIdle()

            // First cancel attempt sees PAID passenger -> requests refund QR instead of cancelling route
            vm.cancelRoute()
            advanceUntilIdle()
            coVerify(exactly = 1) { routesRepository.requestRouteRefunds(12) }
            coVerify(exactly = 0) { routesRepository.updateRouteStatus(12, RouteStatus.CANCELLED) }

            // Driver scans passenger's refund QR
            vm.openRefundScanner(refundPendingPassenger)
            vm.submitRefundQr("RMB-20261207-0045")
            advanceUntilIdle()
            coVerify(exactly = 1) { bookingsRepository.refundByCodiQr("RMB-20261207-0045") }

            // Now unrefunded count is 0 -> cancelRoute succeeds
            vm.cancelRoute()
            advanceUntilIdle()
            coVerify(exactly = 1) { routesRepository.updateRouteStatus(12, RouteStatus.CANCELLED) }
        }
}

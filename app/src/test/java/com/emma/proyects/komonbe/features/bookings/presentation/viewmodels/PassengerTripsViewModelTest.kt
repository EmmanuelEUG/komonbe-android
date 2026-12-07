package com.emma.proyects.komonbe.features.bookings.presentation.viewmodels

import com.emma.proyects.komonbe.core.hardware.haptics.domain.HapticRepository
import com.emma.proyects.komonbe.core.hardware.haptics.domain.usecases.TriggerHapticFeedbackUseCase
import com.emma.proyects.komonbe.core.hardware.qrscanner.data.QrScannerMapper
import com.emma.proyects.komonbe.core.hardware.qrscanner.domain.QrScannerRepository
import com.emma.proyects.komonbe.core.hardware.qrscanner.domain.usecases.ScanCodiQrUseCase
import com.emma.proyects.komonbe.features.bookings.domain.entities.Booking
import com.emma.proyects.komonbe.features.bookings.domain.entities.BookingStatus
import com.emma.proyects.komonbe.features.bookings.domain.entities.CodiOrder
import com.emma.proyects.komonbe.features.bookings.domain.entities.PaymentConfirmation
import com.emma.proyects.komonbe.features.bookings.domain.repositories.BookingsRepository
import com.emma.proyects.komonbe.features.bookings.domain.usecases.CancelBookingUseCase
import com.emma.proyects.komonbe.features.bookings.domain.usecases.CreatePassengerRefundQrUseCase
import com.emma.proyects.komonbe.features.bookings.domain.usecases.GetPassengerBookingsUseCase
import com.emma.proyects.komonbe.features.bookings.domain.usecases.ObserveBookingsOfflineModeUseCase
import com.emma.proyects.komonbe.features.bookings.domain.usecases.PayByCodiQrUseCase
import com.emma.proyects.komonbe.features.notifications.domain.entities.PushAlert
import com.emma.proyects.komonbe.features.notifications.domain.repositories.PushRepository
import com.emma.proyects.komonbe.features.notifications.domain.usecases.ObservePushAlertsUseCase
import com.emma.proyects.komonbe.features.routes.domain.entities.LatLngPoint
import com.emma.proyects.komonbe.features.routes.domain.entities.LiveRouteLocation
import com.emma.proyects.komonbe.features.routes.domain.entities.RouteStatus
import com.emma.proyects.komonbe.features.routes.domain.entities.TripRoute
import com.emma.proyects.komonbe.features.routes.domain.repositories.RealtimeGpsRepository
import com.emma.proyects.komonbe.features.routes.domain.repositories.RoutesRepository
import com.emma.proyects.komonbe.features.routes.domain.usecases.GetRouteDetailsUseCase
import com.emma.proyects.komonbe.features.routes.domain.usecases.LiveDriverGpsUseCase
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
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PassengerTripsViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private lateinit var bookingsRepository: BookingsRepository
    private lateinit var routesRepository: RoutesRepository
    private lateinit var realtimeGpsRepository: RealtimeGpsRepository
    private lateinit var pushRepository: PushRepository
    private lateinit var qrScannerRepository: QrScannerRepository
    private lateinit var hapticRepository: HapticRepository
    private lateinit var pushFlow: MutableSharedFlow<PushAlert>
    private lateinit var offlineFlow: MutableStateFlow<Boolean>
    private lateinit var gpsFlow: MutableStateFlow<LiveRouteLocation?>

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
        realtimeGpsRepository = mockk()
        pushFlow = MutableSharedFlow(extraBufferCapacity = 4)
        offlineFlow = MutableStateFlow(false)
        gpsFlow = MutableStateFlow(null)
        pushRepository = mockk {
            every { observeInAppAlerts() } returns pushFlow
        }
        qrScannerRepository = mockk {
            every { hasCameraHardware() } returns true
            every { hasCameraPermission() } returns true
            every { parseCodiPayload(any()) } answers { QrScannerMapper.parseCodiPayload(firstArg()) }
        }
        hapticRepository = mockk {
            every { isHapticAvailable() } returns false
            coEvery { playFeedback(any()) } returns Result.success(Unit)
        }
        every { bookingsRepository.observeOfflineCacheFlag() } returns offlineFlow
        every { realtimeGpsRepository.observeRouteLocation(12) } returns gpsFlow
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
        liveDriverGpsUseCase = LiveDriverGpsUseCase(realtimeGpsRepository),
        observePushAlertsUseCase = ObservePushAlertsUseCase(pushRepository),
        observeBookingsOfflineModeUseCase = ObserveBookingsOfflineModeUseCase(bookingsRepository),
        scanCodiQrUseCase = ScanCodiQrUseCase(qrScannerRepository),
        payByCodiQrUseCase = PayByCodiQrUseCase(bookingsRepository),
        createPassengerRefundQrUseCase = CreatePassengerRefundQrUseCase(bookingsRepository),
        triggerHapticFeedbackUseCase = TriggerHapticFeedbackUseCase(hapticRepository),
    )

    @Test
    fun `observes Firebase Realtime GPS telemetry for active booking`() = runTest(dispatcher) {
        val vm = createViewModel()
        advanceUntilIdle()

        assertEquals(45, vm.uiState.value.activeBooking?.bookingId)
        assertNotNull(vm.uiState.value.activeRoute)

        gpsFlow.value = LiveRouteLocation(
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
    fun `submitQrPayment validates sandbox QR URL and refreshes bookings on success`() = runTest(dispatcher) {
        val paidBooking = sampleBooking.copy(status = BookingStatus.PAID, codiReference = "KMB-94821")
        coEvery { bookingsRepository.payByCodiQr(any()) } returns Result.success(
            PaymentConfirmation(
                bookingId = 45,
                routeId = 12,
                status = BookingStatus.PAID,
                paidAt = "2026-12-06T12:00:00Z",
                passengerName = "Ana López",
                amountPaid = 18.59,
                driverNotified = true,
                passengerNotified = true,
            ),
        )
        coEvery { bookingsRepository.getMyBookings() } returnsMany listOf(
            Result.success(listOf(sampleBooking)),
            Result.success(listOf(paidBooking)),
        )

        val vm = createViewModel()
        advanceUntilIdle()

        vm.openQrScanner()
        vm.submitQrPayment("https://komonbe.52.207.159.193.sslip.io/sandbox/codi/pay?ref=KMB-94821&sig=abc")
        advanceUntilIdle()

        coVerify(exactly = 1) { bookingsRepository.payByCodiQr(match { it.contains("KMB-94821") }) }
        assertEquals(BookingStatus.PAID, vm.uiState.value.activeBooking?.status)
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

    @Test
    fun `completed route removes PAID bookings from activeBookings`() = runTest(dispatcher) {
        val completedRoute = sampleRoute.copy(status = RouteStatus.COMPLETED)
        val paidBooking1 = sampleBooking.copy(bookingId = 2, routeId = 12, status = BookingStatus.PAID)
        val paidBooking2 = sampleBooking.copy(bookingId = 3, routeId = 12, status = BookingStatus.PAID)
        coEvery { routesRepository.getRouteDetails(12) } returns Result.success(completedRoute)
        coEvery { bookingsRepository.getMyBookings() } returns Result.success(listOf(paidBooking2, paidBooking1))

        val vm = createViewModel()
        advanceUntilIdle()

        assertTrue(vm.uiState.value.activeBookings.isEmpty())
        assertNull(vm.uiState.value.activeBooking)
    }

    @Test
    fun `openRefundQrSheet requests passenger refund QR order cleanly`() = runTest(dispatcher) {
        val refundPending = sampleBooking.copy(status = BookingStatus.REFUND_PENDING)
        val refundOrder = CodiOrder(
            bookingId = 45,
            routeId = 12,
            passengerName = "Ana López",
            subDistanceKm = 12.5,
            codiReference = "RMB-20261207-0045",
            qrPayload = "https://komonbe.52.207.159.193.sslip.io/sandbox/codi/refund?ref=RMB-20261207-0045&sig=abc",
            amount = 18.59,
            driverContribution = 16.90,
            serviceFee = 1.69,
            status = BookingStatus.REFUND_PENDING,
            paymentProvider = "api.pey",
            expiresAt = "2026-12-07T18:00:00Z",
        )
        coEvery { bookingsRepository.getMyBookings() } returns Result.success(listOf(refundPending))
        coEvery { bookingsRepository.createRefundQr(45) } returns Result.success(refundOrder)

        val vm = createViewModel()
        advanceUntilIdle()

        vm.openRefundQrSheet()
        advanceUntilIdle()

        assertTrue(vm.uiState.value.isRefundSheetOpen)
        assertEquals("RMB-20261207-0045", vm.uiState.value.refundOrder?.codiReference)
    }
}

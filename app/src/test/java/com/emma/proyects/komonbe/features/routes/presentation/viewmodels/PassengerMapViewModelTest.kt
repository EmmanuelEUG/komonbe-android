package com.emma.proyects.komonbe.features.routes.presentation.viewmodels

import com.emma.proyects.komonbe.core.hardware.gps.domain.GpsRepository
import com.emma.proyects.komonbe.core.hardware.gps.domain.model.GpsLocationModel
import com.emma.proyects.komonbe.core.hardware.gps.domain.usecases.GetLastKnownGpsUseCase
import com.emma.proyects.komonbe.core.hardware.gps.domain.usecases.ObserveGpsLocationUseCase
import com.emma.proyects.komonbe.core.hardware.gps.domain.usecases.ReverseGeocodeLocationUseCase
import com.emma.proyects.komonbe.core.hardware.haptics.domain.HapticRepository
import com.emma.proyects.komonbe.core.hardware.haptics.domain.usecases.TriggerHapticFeedbackUseCase
import com.emma.proyects.komonbe.core.network.ApiException
import com.emma.proyects.komonbe.features.bookings.domain.entities.Booking
import com.emma.proyects.komonbe.features.bookings.domain.entities.BookingStatus
import com.emma.proyects.komonbe.features.bookings.domain.repositories.BookingsRepository
import com.emma.proyects.komonbe.features.bookings.domain.usecases.ReserveSeatUseCase
import com.emma.proyects.komonbe.features.routes.domain.entities.LatLngPoint
import com.emma.proyects.komonbe.features.routes.domain.entities.PlacePreset
import com.emma.proyects.komonbe.features.routes.domain.entities.RouteMatch
import com.emma.proyects.komonbe.features.routes.domain.repositories.RoutesRepository
import com.emma.proyects.komonbe.features.routes.domain.usecases.SearchRoutesUseCase
import com.emma.proyects.komonbe.features.routes.presentation.screens.MapPointTarget
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flowOf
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
class PassengerMapViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private lateinit var routesRepository: RoutesRepository
    private lateinit var bookingsRepository: BookingsRepository
    private lateinit var gpsRepository: GpsRepository
    private lateinit var hapticRepository: HapticRepository
    private lateinit var viewModel: PassengerMapViewModel

    private val sampleMatch = RouteMatch(
        routeId = 7,
        driverName = "Luis Hernández",
        vehicleLabel = "Chevrolet Aveo • DSK-712-B",
        originName = "Parque Central",
        destinationName = "Suchiapa",
        encodedPolyline = "",
        routePath = emptyList(),
        departureTime = "2026-12-02T12:30:00Z",
        estimatedPickupTime = "2026-12-02T12:36:00Z",
        estimatedDropoffTime = "2026-12-02T12:54:00Z",
        pickupPoint = LatLngPoint(16.7590, -93.1440),
        dropoffPoint = LatLngPoint(16.7375, -93.1535),
        walkToPickupMeters = 185,
        walkFromDropoffMeters = 90,
        subDistanceKm = 12.5,
        availableSeats = 3,
        driverContribution = 16.90,
        serviceFee = 1.69,
        totalSeatPrice = 18.59,
    )

    @Before
    fun setup() {
        Dispatchers.setMain(dispatcher)
        routesRepository = mockk()
        bookingsRepository = mockk()
        gpsRepository = mockk {
            every { getLastKnownLocation() } returns null
            every { hasLocationPermission() } returns false
            every { observeLocationStream(any(), any()) } returns emptyFlow()
            coEvery { reverseGeocode(any()) } returns null
        }
        hapticRepository = mockk {
            every { isHapticAvailable() } returns false
            coEvery { playFeedback(any()) } returns Result.success(Unit)
        }
        viewModel = PassengerMapViewModel(
            searchRoutesUseCase = SearchRoutesUseCase(routesRepository),
            reserveSeatUseCase = ReserveSeatUseCase(bookingsRepository),
            getLastKnownGpsUseCase = GetLastKnownGpsUseCase(gpsRepository),
            observeGpsLocationUseCase = ObserveGpsLocationUseCase(gpsRepository),
            reverseGeocodeLocationUseCase = ReverseGeocodeLocationUseCase(gpsRepository),
            triggerHapticFeedbackUseCase = TriggerHapticFeedbackUseCase(hapticRepository),
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `onMapTapped updates origin first and toggles activePointTarget to destination`() {
        val pickedOrigin = LatLngPoint(16.7511, -93.1122)
        viewModel.onMapTapped(pickedOrigin)

        val state = viewModel.uiState.value
        assertEquals(pickedOrigin, state.originPoint)
        assertTrue(state.originLabel.startsWith("Punto A"))
        assertEquals(MapPointTarget.DESTINATION, state.activePointTarget)
    }

    @Test
    fun `swapOriginAndDestination exchanges origin and destination cleanly`() {
        val before = viewModel.uiState.value
        viewModel.swapOriginAndDestination()
        val after = viewModel.uiState.value

        assertEquals(before.destinationLabel, after.originLabel)
        assertEquals(before.destinationPoint, after.originPoint)
        assertEquals(before.originLabel, after.destinationLabel)
        assertEquals(before.originPoint, after.destinationPoint)
    }

    @Test
    fun `searchRoutes stops client-side if origin and destination match`() = runTest(dispatcher) {
        val samePoint = LatLngPoint(16.7530, -93.1157)
        viewModel.selectPointTarget(MapPointTarget.ORIGIN)
        viewModel.onMapTapped(samePoint)
        viewModel.selectPointTarget(MapPointTarget.DESTINATION)
        viewModel.onMapTapped(samePoint)

        viewModel.searchRoutes()
        advanceUntilIdle()

        assertEquals(
            "El punto de origen (A) y destino (B) deben ser distintos",
            viewModel.uiState.value.error,
        )
        coVerify(exactly = 0) { routesRepository.searchRoutes(any()) }
    }

    @Test
    fun `searchRoutes populates results and selects first match on success`() = runTest(dispatcher) {
        coEvery { routesRepository.searchRoutes(any()) } returns Result.success(listOf(sampleMatch))

        viewModel.searchRoutes()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertTrue(state.hasSearched)
        assertEquals(listOf(sampleMatch), state.results)
        assertEquals(sampleMatch, state.selectedMatch)
        assertNull(state.error)
    }

    @Test
    fun `expandWalkRadiusAndRetry increases radius from 500 to 1000 and searches again`() =
        runTest(dispatcher) {
            coEvery { routesRepository.searchRoutes(any()) } returnsMany listOf(
                Result.success(emptyList()),
                Result.success(listOf(sampleMatch)),
            )

            viewModel.searchRoutes()
            advanceUntilIdle()
            assertTrue(viewModel.uiState.value.results.isEmpty())

            viewModel.expandWalkRadiusAndRetry()
            advanceUntilIdle()

            assertEquals(1000, viewModel.uiState.value.maxWalkMeters)
            assertEquals(1, viewModel.uiState.value.results.size)
            coVerify(exactly = 2) { routesRepository.searchRoutes(any()) }
        }

    @Test
    fun `searchRoutes exposes API error cleanly`() = runTest(dispatcher) {
        coEvery { routesRepository.searchRoutes(any()) } returns Result.failure(
            ApiException(code = "NETWORK_IO_ERROR", message = "Error de red"),
        )

        viewModel.searchRoutes()
        advanceUntilIdle()

        assertEquals("Error de red", viewModel.uiState.value.error)
        assertTrue(viewModel.uiState.value.results.isEmpty())
    }

    @Test
    fun `openTripDetailSheet and confirmReservation creates RESERVED booking and navigates`() = runTest(dispatcher) {
        val reservedBooking = Booking(
            bookingId = 99,
            routeId = 7,
            subDistanceKm = 12.5,
            amount = 18.59,
            driverContribution = 16.90,
            serviceFee = 1.69,
            status = BookingStatus.RESERVED,
            driverName = "Luis Hernández",
            vehicleLabel = "Chevrolet Aveo • DSK-712-B",
            estimatedPickupTime = "2026-12-02T12:36:00Z",
            estimatedDropoffTime = "2026-12-02T12:54:00Z",
            pickupPoint = sampleMatch.pickupPoint,
            dropoffPoint = sampleMatch.dropoffPoint,
            codiReference = null,
        )
        coEvery { bookingsRepository.reserveSeat(any()) } returns Result.success(reservedBooking)

        viewModel.openTripDetailSheet(sampleMatch)
        assertEquals(sampleMatch, viewModel.uiState.value.detailMatch)

        viewModel.confirmReservation()
        advanceUntilIdle()

        assertNull(viewModel.uiState.value.detailMatch)
        assertEquals(99, viewModel.uiState.value.createdBooking?.bookingId)
        assertTrue(viewModel.uiState.value.infoNotice.orEmpty().contains("#99"))
    }

    @Test
    fun `initializeOriginWithGps updates origin when live GPS arrives`() = runTest(dispatcher) {
        val gpsPoint = LatLngPoint(16.7625, -93.1245)
        every { gpsRepository.hasLocationPermission() } returns true
        every { gpsRepository.getLastKnownLocation() } returns null
        every { gpsRepository.observeLocationStream(any(), any()) } returns flowOf(
            GpsLocationModel(point = gpsPoint, speedKmh = 0.0, headingDeg = 0.0),
        )

        viewModel.initializeOriginWithGps()
        advanceUntilIdle()

        assertEquals(gpsPoint, viewModel.uiState.value.originPoint)
        assertEquals("Mi ubicación actual", viewModel.uiState.value.originLabel)
        assertTrue(viewModel.uiState.value.hasInitializedGps)
    }

    @Test
    fun `onOriginDragged and onOriginMarkerClicked update origin point and active target`() {
        val draggedPoint = LatLngPoint(16.7488, -93.1333)
        viewModel.onOriginMarkerClicked()
        assertEquals(MapPointTarget.ORIGIN, viewModel.uiState.value.activePointTarget)

        viewModel.onOriginDragged(draggedPoint)
        assertEquals(draggedPoint, viewModel.uiState.value.originPoint)
        assertTrue(viewModel.uiState.value.originLabel.contains("16.7488"))
        assertTrue(viewModel.uiState.value.hasUserMovedOrigin)
    }

    @Test
    fun `onMapTapped resolves human-readable street label via ReverseGeocodeLocationUseCase`() = runTest(dispatcher) {
        val pickedOrigin = LatLngPoint(16.7511, -93.1122)
        coEvery { gpsRepository.reverseGeocode(pickedOrigin) } returns "Blvd. Belisario Domínguez, Terán"

        viewModel.onMapTapped(pickedOrigin)
        assertTrue(viewModel.uiState.value.isResolvingOrigin)
        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.isResolvingOrigin)
        assertEquals("Blvd. Belisario Domínguez, Terán", viewModel.uiState.value.originLabel)
    }

    @Test
    fun `selectPreset clears resolving flag and keeps preset label`() = runTest(dispatcher) {
        val pickedOrigin = LatLngPoint(16.7511, -93.1122)
        coEvery { gpsRepository.reverseGeocode(pickedOrigin) } coAnswers {
            kotlinx.coroutines.delay(5_000)
            "Calle tardía"
        }

        viewModel.onMapTapped(pickedOrigin)
        assertTrue(viewModel.uiState.value.isResolvingOrigin)

        viewModel.selectPointTarget(MapPointTarget.ORIGIN)
        val preset = PlacePreset("Plaza Cristal", LatLngPoint(16.7544, -93.1490))
        viewModel.selectPreset(preset)
        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.isResolvingOrigin)
        assertEquals("Plaza Cristal", viewModel.uiState.value.originLabel)
        assertEquals(preset.point, viewModel.uiState.value.originPoint)
    }
}

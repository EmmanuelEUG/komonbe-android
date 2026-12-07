package com.emma.proyects.komonbe.features.routes.presentation.viewmodels

import com.emma.proyects.komonbe.core.hardware.gps.domain.GpsRepository
import com.emma.proyects.komonbe.core.hardware.gps.domain.model.GpsLocationModel
import com.emma.proyects.komonbe.core.hardware.gps.domain.usecases.GetLastKnownGpsUseCase
import com.emma.proyects.komonbe.core.hardware.gps.domain.usecases.ObserveGpsLocationUseCase
import com.emma.proyects.komonbe.core.hardware.gps.domain.usecases.ReverseGeocodeLocationUseCase
import com.emma.proyects.komonbe.features.auth.domain.entities.AuthSession
import com.emma.proyects.komonbe.features.auth.domain.entities.User
import com.emma.proyects.komonbe.features.auth.domain.entities.UserRole
import com.emma.proyects.komonbe.features.auth.domain.entities.Vehicle
import com.emma.proyects.komonbe.features.auth.domain.repositories.AuthRepository
import com.emma.proyects.komonbe.features.auth.domain.usecases.ObserveSessionUseCase
import com.emma.proyects.komonbe.features.routes.domain.entities.LatLngPoint
import com.emma.proyects.komonbe.features.routes.domain.entities.RoutePreview
import com.emma.proyects.komonbe.features.routes.domain.entities.RouteStatus
import com.emma.proyects.komonbe.features.routes.domain.entities.TripRoute
import com.emma.proyects.komonbe.features.routes.domain.repositories.RoutesRepository
import com.emma.proyects.komonbe.features.routes.domain.usecases.GetDriverRoutesUseCase
import com.emma.proyects.komonbe.features.routes.domain.usecases.PreviewRouteUseCase
import com.emma.proyects.komonbe.features.routes.domain.usecases.PublishRouteUseCase
import com.emma.proyects.komonbe.features.routes.presentation.screens.DriverPointTarget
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
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DriverMapViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private lateinit var routesRepository: RoutesRepository
    private lateinit var authRepository: AuthRepository
    private lateinit var gpsRepository: GpsRepository

    private val samplePreview = RoutePreview(
        encodedPolyline = "_p~iF~ps|U_ulLnnqC_mqNvxq`@",
        routePath = listOf(LatLngPoint(16.7530, -93.1157), LatLngPoint(16.6214, -93.0992)),
        distanceMeters = 20000,
        durationSeconds = 2100,
        estimatedTotalTco = 135.2,
        driverContributionPerSeat = 27.04,
        serviceFeePerSeat = 2.70,
        totalSeatPrice = 29.74,
    )

    private val sampleTrip = TripRoute(
        id = 21,
        driverId = 7,
        driverName = "Emmanuel",
        vehicleLabel = "Nissan Versa",
        originName = "Parque Central",
        destinationName = "Suchiapa",
        encodedPolyline = "_p~iF~ps|U",
        routePath = emptyList(),
        distanceKm = 20.0,
        durationSeconds = 2100,
        departureTime = "2026-12-03T13:00:00Z",
        estimatedArrivalTime = "2026-12-03T13:35:00Z",
        totalSeatsOffered = 3,
        availableSeats = 3,
        fullRouteDriverContribution = 27.04,
        fullRouteServiceFee = 2.70,
        fullRouteSeatPrice = 29.74,
        status = RouteStatus.ACTIVE,
    )

    @Before
    fun setup() {
        Dispatchers.setMain(dispatcher)
        routesRepository = mockk()
        authRepository = mockk()
        gpsRepository = mockk {
            every { getLastKnownLocation() } returns null
            every { hasLocationPermission() } returns false
            every { observeLocationStream(any(), any()) } returns emptyFlow()
            coEvery { reverseGeocode(any()) } returns null
        }

        val session = AuthSession(
            accessToken = "jwt",
            expiresInSeconds = 3600L,
            user = User(
                id = 7,
                fullName = "Emmanuel",
                email = "e@gmail.com",
                role = UserRole.DRIVER,
                vehicle = Vehicle(1, "Nissan", "Versa", "DSK-123-A", 3),
            ),
        )
        every { authRepository.observeSession() } returns flowOf(session)
        coEvery { routesRepository.getDriverActiveRoutes() } returns Result.success(emptyList())
        coEvery { routesRepository.previewRoute(any()) } returns Result.success(samplePreview)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel() = DriverMapViewModel(
        previewRouteUseCase = PreviewRouteUseCase(routesRepository),
        publishRouteUseCase = PublishRouteUseCase(routesRepository),
        getDriverRoutesUseCase = GetDriverRoutesUseCase(routesRepository),
        observeSessionUseCase = ObserveSessionUseCase(authRepository),
        getLastKnownGpsUseCase = GetLastKnownGpsUseCase(gpsRepository),
        observeGpsLocationUseCase = ObserveGpsLocationUseCase(gpsRepository),
        reverseGeocodeLocationUseCase = ReverseGeocodeLocationUseCase(gpsRepository),
    )

    @Test
    fun `init loads saved vehicle capacity and route preview`() = runTest(dispatcher) {
        val vm = createViewModel()
        advanceUntilIdle()

        assertEquals(3, vm.uiState.value.availableSeats)
        assertNotNull(vm.uiState.value.preview)
        assertEquals(20.0, vm.uiState.value.distanceKm, 0.01)
    }

    @Test
    fun `publishRoute rejects matching origin and destination`() = runTest(dispatcher) {
        val vm = createViewModel()
        advanceUntilIdle()

        val same = LatLngPoint(16.7530, -93.1157)
        vm.selectPointTarget(MapPointTarget.ORIGIN)
        vm.onMapTapped(same)
        vm.selectPointTarget(MapPointTarget.DESTINATION)
        vm.onMapTapped(same)
        vm.publishRoute()
        advanceUntilIdle()

        assertEquals("El origen y destino no pueden ser iguales", vm.uiState.value.error)
        coVerify(exactly = 0) { routesRepository.publishRoute(any()) }
    }

    @Test
    fun `publishRoute emits publishedRoute and increments active count on success`() = runTest(dispatcher) {
        coEvery { routesRepository.publishRoute(any()) } returns Result.success(sampleTrip)
        val vm = createViewModel()
        advanceUntilIdle()

        vm.publishRoute()
        advanceUntilIdle()

        assertEquals(21, vm.uiState.value.publishedRoute?.id)
        assertEquals(1, vm.uiState.value.activeRoutesCount)
    }

    @Test
    fun `addWaypoint adds A and B and removeWaypoint renumbers remaining stops`() = runTest(dispatcher) {
        val vm = createViewModel()
        advanceUntilIdle()

        vm.addWaypoint()
        vm.addWaypoint()
        advanceUntilIdle()

        assertEquals(2, vm.uiState.value.waypoints.size)
        assertEquals('A', vm.uiState.value.waypoints[0].letter)
        assertEquals('B', vm.uiState.value.waypoints[1].letter)

        vm.removeWaypoint(0)
        advanceUntilIdle()

        assertEquals(1, vm.uiState.value.waypoints.size)
        assertEquals('A', vm.uiState.value.waypoints[0].letter)
        coVerify(atLeast = 2) {
            routesRepository.previewRoute(match { it.waypoints.isNotEmpty() })
        }
    }

    @Test
    fun `initializeOriginWithGps updates origin when GPS location is available`() = runTest(dispatcher) {
        val gpsPoint = LatLngPoint(16.7599, -93.1201)
        every { gpsRepository.hasLocationPermission() } returns true
        every { gpsRepository.getLastKnownLocation() } returns null
        every { gpsRepository.observeLocationStream(any(), any()) } returns flowOf(
            GpsLocationModel(point = gpsPoint, speedKmh = 0.0, headingDeg = 0.0),
        )

        val vm = createViewModel()
        vm.initializeOriginWithGps()
        advanceUntilIdle()

        assertEquals(gpsPoint, vm.uiState.value.originPoint)
        assertEquals("Mi ubicación actual", vm.uiState.value.originLabel)
    }

    @Test
    fun `onOriginDragged and onWaypointDragged resolve street labels via ReverseGeocodeLocationUseCase`() =
        runTest(dispatcher) {
            val draggedOrigin = LatLngPoint(16.7611, -93.1222)
            val draggedWaypoint = LatLngPoint(16.7011, -93.1022)
            coEvery { gpsRepository.reverseGeocode(draggedOrigin) } returns "Av. Central Pte, Tuxtla"
            coEvery { gpsRepository.reverseGeocode(draggedWaypoint) } returns "Carretera Villaflores Km 5"

            val vm = createViewModel()
            advanceUntilIdle()

            vm.addWaypoint()
            advanceUntilIdle()

            vm.onOriginDragged(draggedOrigin)
            vm.onWaypointDragged("A", draggedWaypoint)
            advanceUntilIdle()

            assertEquals("Av. Central Pte, Tuxtla", vm.uiState.value.originLabel)
            assertEquals("Carretera Villaflores Km 5", vm.uiState.value.waypoints.first().label)
        }
}

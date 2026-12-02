package com.emma.proyects.komonbe.features.auth.presentation.viewmodels

import com.emma.proyects.komonbe.core.network.ApiException
import com.emma.proyects.komonbe.features.auth.domain.entities.AuthSession
import com.emma.proyects.komonbe.features.auth.domain.entities.UpdateVehicleParams
import com.emma.proyects.komonbe.features.auth.domain.entities.User
import com.emma.proyects.komonbe.features.auth.domain.entities.UserRole
import com.emma.proyects.komonbe.features.auth.domain.entities.Vehicle
import com.emma.proyects.komonbe.features.auth.domain.repositories.AuthRepository
import com.emma.proyects.komonbe.features.auth.domain.usecases.GetSavedSessionUseCase
import com.emma.proyects.komonbe.features.auth.domain.usecases.LogoutUseCase
import com.emma.proyects.komonbe.features.auth.domain.usecases.UpdateFcmTokenUseCase
import com.emma.proyects.komonbe.features.auth.domain.usecases.UpdateVehicleUseCase
import com.emma.proyects.komonbe.features.auth.domain.usecases.VerifyProfileUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.just
import io.mockk.mockk
import io.mockk.runs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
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
class ProfileViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private lateinit var authRepository: AuthRepository

    private val driverVehicle = Vehicle(
        id = 10,
        brand = "Nissan",
        model = "Versa 2022",
        plates = "DSK-892-A",
        passengerCapacity = 4,
    )

    private val driverUser = User(
        id = 7,
        fullName = "Emmanuel Urbina",
        email = "emmanuel.urbina@gmail.com",
        role = UserRole.DRIVER,
        vehicle = driverVehicle,
        totalTripsAsDriver = 12,
        totalTripsAsPassenger = 5,
    )

    @Before
    fun setup() {
        Dispatchers.setMain(dispatcher)
        authRepository = mockk()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(): ProfileViewModel = ProfileViewModel(
        getSavedSessionUseCase = GetSavedSessionUseCase(authRepository),
        verifyProfileUseCase = VerifyProfileUseCase(authRepository),
        updateVehicleUseCase = UpdateVehicleUseCase(authRepository),
        updateFcmTokenUseCase = UpdateFcmTokenUseCase(authRepository),
        logoutUseCase = LogoutUseCase(authRepository),
    )

    @Test
    fun `init loads cached session and syncs remote profile with trip stats`() = runTest(dispatcher) {
        val cachedUser = driverUser.copy(totalTripsAsDriver = 0, totalTripsAsPassenger = 0)
        coEvery { authRepository.getSavedSession() } returns AuthSession(
            accessToken = "jwt-1",
            expiresInSeconds = 3600L,
            user = cachedUser,
            pushNotificationsEnabled = false,
        )
        coEvery { authRepository.fetchMyProfile() } returns Result.success(driverUser)

        val viewModel = createViewModel()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(driverUser, state.user)
        assertEquals(17, state.totalTrips)
        assertTrue(state.isServerVerified)
        assertFalse(state.pushNotificationsEnabled)
        assertFalse(state.isLoading)
    }

    @Test
    fun `openEditVehicleSheet only opens for DRIVER and pre-populates current vehicle`() = runTest(dispatcher) {
        coEvery { authRepository.getSavedSession() } returns AuthSession("jwt-1", 3600L, driverUser)
        coEvery { authRepository.fetchMyProfile() } returns Result.success(driverUser)

        val viewModel = createViewModel()
        advanceUntilIdle()
        viewModel.openEditVehicleSheet()

        val state = viewModel.uiState.value
        assertTrue(state.isEditVehicleSheetOpen)
        assertEquals("Nissan", state.editBrand)
        assertEquals("Versa 2022", state.editModel)
        assertEquals("DSK-892-A", state.editPlates)
        assertEquals(4, state.editPassengerCapacity)
    }

    @Test
    fun `openEditVehicleSheet stays closed for PASSENGER role`() = runTest(dispatcher) {
        val passenger = driverUser.copy(role = UserRole.PASSENGER, vehicle = null)
        coEvery { authRepository.getSavedSession() } returns AuthSession("jwt-1", 3600L, passenger)
        coEvery { authRepository.fetchMyProfile() } returns Result.success(passenger)

        val viewModel = createViewModel()
        advanceUntilIdle()
        viewModel.openEditVehicleSheet()

        assertFalse(viewModel.uiState.value.isEditVehicleSheetOpen)
    }

    @Test
    fun `saveVehicleChanges validates blank plates client-side without calling repository`() = runTest(dispatcher) {
        coEvery { authRepository.getSavedSession() } returns AuthSession("jwt-1", 3600L, driverUser)
        coEvery { authRepository.fetchMyProfile() } returns Result.success(driverUser)

        val viewModel = createViewModel()
        advanceUntilIdle()
        viewModel.openEditVehicleSheet()
        viewModel.onEditPlatesChange("   ")
        viewModel.saveVehicleChanges()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state.isEditVehicleSheetOpen)
        assertEquals("Las placas del vehículo son obligatorias", state.vehicleFieldErrors["plates"])
        assertNull(state.vehicleSaveError)
        coVerify(exactly = 0) { authRepository.updateVehicle(any()) }
    }

    @Test
    fun `saveVehicleChanges updates user vehicle and closes sheet on success`() = runTest(dispatcher) {
        val updatedVehicle = Vehicle(
            id = 10,
            brand = "Toyota",
            model = "Corolla 2023",
            plates = "XYZ-987-B",
            passengerCapacity = 3,
        )
        coEvery { authRepository.getSavedSession() } returns AuthSession("jwt-1", 3600L, driverUser)
        coEvery { authRepository.fetchMyProfile() } returns Result.success(driverUser)
        coEvery {
            authRepository.updateVehicle(
                UpdateVehicleParams("Toyota", "Corolla 2023", "XYZ-987-B", 3),
            )
        } returns Result.success(updatedVehicle)

        val viewModel = createViewModel()
        advanceUntilIdle()
        viewModel.openEditVehicleSheet()
        viewModel.onEditBrandChange(" Toyota ")
        viewModel.onEditModelChange(" Corolla 2023 ")
        viewModel.onEditPlatesChange(" xyz-987-b ")
        viewModel.onEditCapacitySelected(3)
        viewModel.saveVehicleChanges()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isEditVehicleSheetOpen)
        assertEquals(updatedVehicle, state.user?.vehicle)
        assertEquals("Vehículo actualizado: Toyota Corolla 2023 • XYZ-987-B", state.statusMessage)
    }

    @Test
    fun `saveVehicleChanges surfaces backend fieldErrors without closing sheet`() = runTest(dispatcher) {
        coEvery { authRepository.getSavedSession() } returns AuthSession("jwt-1", 3600L, driverUser)
        coEvery { authRepository.fetchMyProfile() } returns Result.success(driverUser)
        coEvery { authRepository.updateVehicle(any()) } returns Result.failure(
            ApiException(
                code = "VALIDATION_ERROR",
                message = "Datos del vehículo inválidos",
                fieldErrors = mapOf("plates" to "Formato de placas inválido"),
            ),
        )

        val viewModel = createViewModel()
        advanceUntilIdle()
        viewModel.openEditVehicleSheet()
        viewModel.saveVehicleChanges()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state.isEditVehicleSheetOpen)
        assertEquals("Formato de placas inválido", state.vehicleFieldErrors["plates"])
        assertEquals("Datos del vehículo inválidos", state.vehicleSaveError)
    }

    @Test
    fun `onPushNotificationsToggle updates remote fcm token and reverts visually if request fails`() =
        runTest(dispatcher) {
            coEvery { authRepository.getSavedSession() } returns AuthSession("jwt-1", 3600L, driverUser, true)
            coEvery { authRepository.fetchMyProfile() } returns Result.success(driverUser)
            coEvery { authRepository.updateFcmToken(null) } returns Result.success(true)
            coEvery { authRepository.updateFcmToken("komonbe-android-device-7") } returns Result.failure(
                ApiException(code = "NETWORK_ERROR", message = "Sin conexión al servidor"),
            )

            val viewModel = createViewModel()
            advanceUntilIdle()

            viewModel.onPushNotificationsToggle(false)
            advanceUntilIdle()
            assertFalse(viewModel.uiState.value.pushNotificationsEnabled)
            assertEquals("Avisos push pausados", viewModel.uiState.value.statusMessage)

            viewModel.onPushNotificationsToggle(true)
            advanceUntilIdle()
            assertFalse(viewModel.uiState.value.pushNotificationsEnabled)
            assertEquals("Sin conexión al servidor", viewModel.uiState.value.error)
        }

    @Test
    fun `logout clears session and sets isLoggedOut true`() = runTest(dispatcher) {
        coEvery { authRepository.getSavedSession() } returns AuthSession("jwt-1", 3600L, driverUser)
        coEvery { authRepository.fetchMyProfile() } returns Result.success(driverUser)
        coEvery { authRepository.logout() } just runs

        val viewModel = createViewModel()
        advanceUntilIdle()
        viewModel.logout()
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.isLoggedOut)
        coVerify(exactly = 1) { authRepository.logout() }
    }
}

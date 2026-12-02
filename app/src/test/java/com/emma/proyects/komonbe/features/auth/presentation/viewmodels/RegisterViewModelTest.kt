package com.emma.proyects.komonbe.features.auth.presentation.viewmodels

import com.emma.proyects.komonbe.features.auth.domain.entities.AuthSession
import com.emma.proyects.komonbe.features.auth.domain.entities.User
import com.emma.proyects.komonbe.features.auth.domain.entities.UserRole
import com.emma.proyects.komonbe.features.auth.domain.entities.Vehicle
import com.emma.proyects.komonbe.features.auth.domain.repositories.AuthRepository
import com.emma.proyects.komonbe.features.auth.domain.usecases.RegisterUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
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
class RegisterViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private lateinit var authRepository: AuthRepository
    private lateinit var viewModel: RegisterViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(dispatcher)
        authRepository = mockk()
        viewModel = RegisterViewModel(RegisterUseCase(authRepository))
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `switching to driver requires vehicle fields and switching back clears vehicle errors`() =
        runTest(dispatcher) {
            viewModel.onRoleSelected(UserRole.DRIVER)
            viewModel.onFullNameChange("Emmanuel Urbina")
            viewModel.onEmailChange("emmanuel@gmail.com")
            viewModel.onPasswordChange("Password123!")
            viewModel.onRegisterClick()
            advanceUntilIdle()

            assertEquals("La marca del vehículo es obligatoria", viewModel.uiState.value.fieldErrors["vehicle.brand"])
            coVerify(exactly = 0) { authRepository.register(any()) }

            viewModel.onRoleSelected(UserRole.PASSENGER)
            assertNull(viewModel.uiState.value.fieldErrors["vehicle.brand"])
        }

    @Test
    fun `driver registration uppercases plates and sets isSuccess true`() = runTest(dispatcher) {
        val session = AuthSession(
            accessToken = "jwt-driver",
            expiresInSeconds = 86400,
            user = User(
                id = 2,
                fullName = "Emmanuel Urbina",
                email = "emmanuel@gmail.com",
                role = UserRole.DRIVER,
                vehicle = Vehicle(1, "Nissan", "Versa 2022", "DSK-892-A", 3),
            ),
        )
        coEvery { authRepository.register(any()) } returns Result.success(session)

        viewModel.onRoleSelected(UserRole.DRIVER)
        viewModel.onFullNameChange("Emmanuel Urbina")
        viewModel.onEmailChange("emmanuel@gmail.com")
        viewModel.onPasswordChange("Password123!")
        viewModel.onVehicleBrandChange("Nissan")
        viewModel.onVehicleModelChange("Versa 2022")
        viewModel.onVehiclePlatesChange("dsk-892-a")
        viewModel.onPassengerCapacitySelected(3)
        assertEquals("DSK-892-A", viewModel.uiState.value.vehiclePlates)

        viewModel.onRegisterClick()
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.isSuccess)
        assertFalse(viewModel.uiState.value.isLoading)
    }
}

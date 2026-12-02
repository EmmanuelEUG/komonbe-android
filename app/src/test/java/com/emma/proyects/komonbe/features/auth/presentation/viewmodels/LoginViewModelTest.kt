package com.emma.proyects.komonbe.features.auth.presentation.viewmodels

import com.emma.proyects.komonbe.core.network.ApiException
import com.emma.proyects.komonbe.features.auth.domain.entities.AuthSession
import com.emma.proyects.komonbe.features.auth.domain.entities.User
import com.emma.proyects.komonbe.features.auth.domain.entities.UserRole
import com.emma.proyects.komonbe.features.auth.domain.repositories.AuthRepository
import com.emma.proyects.komonbe.features.auth.domain.usecases.LoginUseCase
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
class LoginViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private lateinit var authRepository: AuthRepository
    private lateinit var viewModel: LoginViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(dispatcher)
        authRepository = mockk()
        viewModel = LoginViewModel(LoginUseCase(authRepository))
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `onLoginClick with invalid email stops before calling repository and sets emailError`() =
        runTest(dispatcher) {
            viewModel.onEmailChange("no-valido")
            viewModel.onPasswordChange("")
            viewModel.onLoginClick()
            advanceUntilIdle()

            val state = viewModel.uiState.value
            assertEquals("El formato del correo electrónico no es válido", state.emailError)
            assertEquals("Ingresa tu contraseña", state.passwordError)
            assertNull(state.error)
            assertFalse(state.isSuccess)
            coVerify(exactly = 0) { authRepository.login(any(), any()) }
        }

    @Test
    fun `onLoginClick with valid credentials marks isSuccess true`() = runTest(dispatcher) {
        val session = AuthSession(
            accessToken = "jwt-abc",
            expiresInSeconds = 86400,
            user = User(1, "Ana López", "ana@gmail.com", UserRole.PASSENGER),
        )
        coEvery { authRepository.login("ana@gmail.com", "Password123!") } returns Result.success(session)

        viewModel.onEmailChange("Ana@Gmail.com")
        viewModel.onPasswordChange("Password123!")
        viewModel.onLoginClick()
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.isSuccess)
        assertFalse(viewModel.uiState.value.isLoading)
    }

    @Test
    fun `onLoginClick surfaces backend authentication error in uiState error`() = runTest(dispatcher) {
        coEvery { authRepository.login("ana@gmail.com", "WrongPass1!") } returns Result.failure(
            ApiException(
                code = "INVALID_CREDENTIALS",
                message = "Correo o contraseña incorrectos",
            ),
        )

        viewModel.onEmailChange("ana@gmail.com")
        viewModel.onPasswordChange("WrongPass1!")
        viewModel.onLoginClick()
        advanceUntilIdle()

        assertEquals("Correo o contraseña incorrectos", viewModel.uiState.value.error)
        assertFalse(viewModel.uiState.value.isLoading)
        assertFalse(viewModel.uiState.value.isSuccess)
    }
}

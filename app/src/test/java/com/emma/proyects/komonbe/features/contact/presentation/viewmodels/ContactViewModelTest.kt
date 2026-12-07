package com.emma.proyects.komonbe.features.contact.presentation.viewmodels

import com.emma.proyects.komonbe.core.hardware.haptics.domain.HapticRepository
import com.emma.proyects.komonbe.core.hardware.haptics.domain.model.HapticFeedbackType
import com.emma.proyects.komonbe.core.hardware.haptics.domain.usecases.TriggerHapticFeedbackUseCase
import com.emma.proyects.komonbe.features.auth.domain.entities.AuthSession
import com.emma.proyects.komonbe.features.auth.domain.entities.User
import com.emma.proyects.komonbe.features.auth.domain.entities.UserRole
import com.emma.proyects.komonbe.features.auth.domain.repositories.AuthRepository
import com.emma.proyects.komonbe.features.auth.domain.usecases.ObserveSessionUseCase
import com.emma.proyects.komonbe.features.contact.domain.entities.ContactCategory
import com.emma.proyects.komonbe.features.contact.domain.entities.ContactTicket
import com.emma.proyects.komonbe.features.contact.domain.entities.SupportChannels
import com.emma.proyects.komonbe.features.contact.domain.repositories.ContactRepository
import com.emma.proyects.komonbe.features.contact.domain.usecases.GetMyContactTicketsUseCase
import com.emma.proyects.komonbe.features.contact.domain.usecases.SubmitContactTicketUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ContactViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private lateinit var contactRepository: ContactRepository
    private lateinit var authRepository: AuthRepository
    private lateinit var hapticRepository: HapticRepository

    private val sampleSession = AuthSession(
        accessToken = "jwt",
        expiresInSeconds = 3600L,
        user = User(
            id = 5,
            fullName = "Emma Estudiante",
            email = "emma@upchiapas.edu.mx",
            role = UserRole.PASSENGER,
            vehicle = null,
        ),
    )

    private val sampleTicket = ContactTicket(
        id = 101,
        name = "Emma Estudiante",
        email = "emma@upchiapas.edu.mx",
        subject = "Duda con pago CoDi",
        message = "Quisiera confirmar mi comprobante de pago en la ruta.",
        category = ContactCategory.SOPORTE,
        createdAt = "2026-12-06T12:00:00Z",
    )

    @Before
    fun setup() {
        Dispatchers.setMain(dispatcher)
        contactRepository = mockk()
        authRepository = mockk()
        hapticRepository = mockk {
            every { isHapticAvailable() } returns true
            coEvery { playFeedback(any()) } returns Result.success(Unit)
        }
        every { authRepository.observeSession() } returns flowOf(sampleSession)
        coEvery { contactRepository.getMyContactMessages() } returns Result.success(emptyList())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel() = ContactViewModel(
        submitContactTicketUseCase = SubmitContactTicketUseCase(contactRepository),
        getMyContactTicketsUseCase = GetMyContactTicketsUseCase(contactRepository),
        observeSessionUseCase = ObserveSessionUseCase(authRepository),
        triggerHapticFeedbackUseCase = TriggerHapticFeedbackUseCase(hapticRepository),
    )

    @Test
    fun `prefills user name and email from active session and validates short fields`() = runTest(dispatcher) {
        val vm = createViewModel()
        advanceUntilIdle()

        assertEquals("Emma Estudiante", vm.uiState.value.name)
        assertEquals("emma@upchiapas.edu.mx", vm.uiState.value.email)
        assertTrue(vm.uiState.value.isAuthenticated)

        vm.onSubjectChange("ab")
        vm.onMessageChange("corto")
        vm.onSubmitClick()
        advanceUntilIdle()

        assertTrue(vm.uiState.value.fieldErrors.containsKey("subject"))
        assertTrue(vm.uiState.value.fieldErrors.containsKey("message"))
        coVerify(exactly = 0) { contactRepository.submitContactMessage(any(), any()) }
        coVerify(exactly = 1) { hapticRepository.playFeedback(HapticFeedbackType.ACTION_ERROR) }
    }

    @Test
    fun `submits valid ticket triggers success haptic and clears subject and message`() = runTest(dispatcher) {
        coEvery { contactRepository.submitContactMessage(any(), true) } returns Result.success(sampleTicket)

        val vm = createViewModel()
        advanceUntilIdle()

        vm.onCategorySelected(ContactCategory.REPORTE)
        vm.onSubjectChange("Duda con pago CoDi")
        vm.onMessageChange("Quisiera confirmar mi comprobante de pago en la ruta.")
        vm.onSubmitClick()
        advanceUntilIdle()

        assertFalse(vm.uiState.value.isSubmitting)
        assertEquals("", vm.uiState.value.subject)
        assertEquals("", vm.uiState.value.message)
        assertNotNull(vm.uiState.value.successMessage)
        assertEquals(1, vm.uiState.value.myTickets.size)
        coVerify(exactly = 1) { hapticRepository.playFeedback(HapticFeedbackType.BOOKING_RESERVED) }
    }

    @Test
    fun `keeps 9601172632 phone and WhatsApp channels even if legacy server returns 9611234567`() =
        runTest(dispatcher) {
            val legacyResponseTicket = sampleTicket.copy(
                supportChannels = SupportChannels(
                    email = "soporte@komonbe.mx",
                    phone = "+529611234567",
                    whatsappNumber = "529611234567",
                ),
            )
            coEvery { contactRepository.submitContactMessage(any(), true) } returns Result.success(
                legacyResponseTicket,
            )

            val vm = createViewModel()
            advanceUntilIdle()

            assertEquals("+529601172632", vm.uiState.value.supportChannels.phone)
            assertEquals("529601172632", vm.uiState.value.supportChannels.whatsappNumber)

            vm.onSubjectChange("Consulta de ruta")
            vm.onMessageChange("Necesito ayuda para confirmar mi viaje de prueba.")
            vm.onSubmitClick()
            advanceUntilIdle()

            assertEquals("+529601172632", vm.uiState.value.supportChannels.phone)
            assertEquals("529601172632", vm.uiState.value.supportChannels.whatsappNumber)
        }
}

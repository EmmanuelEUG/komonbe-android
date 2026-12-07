package com.emma.proyects.komonbe.features.bookings.presentation.viewmodels

import androidx.lifecycle.SavedStateHandle
import com.emma.proyects.komonbe.core.hardware.haptics.domain.HapticRepository
import com.emma.proyects.komonbe.core.hardware.haptics.domain.usecases.TriggerHapticFeedbackUseCase
import com.emma.proyects.komonbe.features.bookings.domain.entities.BookingStatus
import com.emma.proyects.komonbe.features.bookings.domain.entities.CodiOrder
import com.emma.proyects.komonbe.features.bookings.domain.entities.PaymentStatusResult
import com.emma.proyects.komonbe.features.bookings.domain.repositories.BookingsRepository
import com.emma.proyects.komonbe.features.bookings.domain.usecases.CheckPaymentStatusUseCase
import com.emma.proyects.komonbe.features.bookings.domain.usecases.CreateCodiOrderUseCase
import com.emma.proyects.komonbe.features.notifications.domain.entities.PushAlert
import com.emma.proyects.komonbe.features.notifications.domain.repositories.PushRepository
import com.emma.proyects.komonbe.features.notifications.domain.usecases.ObservePushAlertsUseCase
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DriverQrViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private lateinit var bookingsRepository: BookingsRepository
    private lateinit var pushRepository: PushRepository
    private lateinit var hapticRepository: HapticRepository

    private val sampleOrder = CodiOrder(
        bookingId = 45,
        routeId = 12,
        passengerName = "Ana López",
        subDistanceKm = 12.5,
        codiReference = "KMB-94821",
        qrPayload = "CODI://PAY?ref=KMB-94821&amount=18.59",
        amount = 18.59,
        driverContribution = 16.90,
        serviceFee = 1.69,
        status = BookingStatus.PENDING_PAYMENT,
        paymentProvider = "api.pey",
        expiresAt = "2020-01-01T00:00:00Z", // already expired so countdown loop stops immediately
    )

    @Before
    fun setup() {
        Dispatchers.setMain(dispatcher)
        bookingsRepository = mockk()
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

    private fun createViewModel() = DriverQrViewModel(
        savedStateHandle = SavedStateHandle(mapOf("bookingId" to 45)),
        createCodiOrderUseCase = CreateCodiOrderUseCase(bookingsRepository),
        checkPaymentStatusUseCase = CheckPaymentStatusUseCase(bookingsRepository),
        observePushAlertsUseCase = ObservePushAlertsUseCase(pushRepository),
        triggerHapticFeedbackUseCase = TriggerHapticFeedbackUseCase(hapticRepository),
        defaultDispatcher = dispatcher,
    )

    @Test
    fun `loads CodiOrder and confirms PAID state cleanly`() = runTest(dispatcher) {
        coEvery { bookingsRepository.createCodiOrder(45) } returns Result.success(sampleOrder)
        coEvery { bookingsRepository.checkPaymentStatus(45) } returnsMany listOf(
            Result.success(PaymentStatusResult(45, "KMB-94821", BookingStatus.PENDING_PAYMENT, null)),
            Result.success(PaymentStatusResult(45, "KMB-94821", BookingStatus.PAID, "2026-12-03T13:10:00Z")),
        )

        val vm = createViewModel()
        runCurrent()

        assertEquals("KMB-94821", vm.uiState.value.order?.codiReference)
        assertFalse(vm.uiState.value.isPaid)

        vm.confirmPaymentStatus()
        runCurrent()
        assertFalse(vm.uiState.value.isPaid)
        assertTrue(vm.uiState.value.error.orEmpty().contains("Cobro aún pendiente"))

        vm.confirmPaymentStatus()
        runCurrent()
        assertTrue(vm.uiState.value.isPaid)
        assertEquals("2026-12-03T13:10:00Z", vm.uiState.value.paidAtLabel)
        advanceUntilIdle()
    }

    @Test
    fun `silent background polling settles PAID automatically without tapping manual button`() = runTest(dispatcher) {
        coEvery { bookingsRepository.createCodiOrder(45) } returns Result.success(sampleOrder)
        coEvery { bookingsRepository.checkPaymentStatus(45) } returns Result.success(
            PaymentStatusResult(45, "KMB-94821", BookingStatus.PAID, "2026-12-06T15:30:00Z"),
        )

        val vm = createViewModel()
        runCurrent()
        assertFalse(vm.uiState.value.isPaid)

        advanceTimeBy(2_600L)
        runCurrent()

        assertTrue(vm.uiState.value.isPaid)
        assertEquals("2026-12-06T15:30:00Z", vm.uiState.value.paidAtLabel)
        advanceUntilIdle()
    }
}

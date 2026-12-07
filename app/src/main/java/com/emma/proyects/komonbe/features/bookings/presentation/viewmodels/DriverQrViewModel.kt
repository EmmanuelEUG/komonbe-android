package com.emma.proyects.komonbe.features.bookings.presentation.viewmodels

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emma.proyects.komonbe.core.di.DefaultDispatcher
import com.emma.proyects.komonbe.core.hardware.haptics.domain.model.HapticFeedbackType
import com.emma.proyects.komonbe.core.hardware.haptics.domain.usecases.TriggerHapticFeedbackUseCase
import com.emma.proyects.komonbe.features.bookings.domain.entities.BookingStatus
import com.emma.proyects.komonbe.features.bookings.domain.usecases.CheckPaymentStatusUseCase
import com.emma.proyects.komonbe.features.bookings.domain.usecases.CreateCodiOrderUseCase
import com.emma.proyects.komonbe.features.bookings.presentation.screens.DriverQrUIState
import com.emma.proyects.komonbe.features.bookings.presentation.utils.QrBitmapRenderer
import com.emma.proyects.komonbe.features.notifications.domain.usecases.ObservePushAlertsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.Duration
import java.time.Instant
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class DriverQrViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val createCodiOrderUseCase: CreateCodiOrderUseCase,
    private val checkPaymentStatusUseCase: CheckPaymentStatusUseCase,
    private val observePushAlertsUseCase: ObservePushAlertsUseCase,
    private val triggerHapticFeedbackUseCase: TriggerHapticFeedbackUseCase,
    @param:DefaultDispatcher private val defaultDispatcher: CoroutineDispatcher,
) : ViewModel() {

    private val bookingId: Int = savedStateHandle.get<Int>("bookingId")
        ?: savedStateHandle.get<String>("bookingId")?.toIntOrNull()
        ?: 0

    private val _uiState = MutableStateFlow(DriverQrUIState(bookingId = bookingId, isLoading = true))
    val uiState = _uiState.asStateFlow()

    private var countdownJob: Job? = null
    private var autoPollJob: Job? = null

    init {
        loadCodiOrder()
        observePaymentPush()
    }

    private fun observePaymentPush() {
        viewModelScope.launch {
            observePushAlertsUseCase().collect { notif ->
                if (notif.bookingId == null || notif.bookingId == bookingId) {
                    if (notif.eventType.contains("PAID", ignoreCase = true) ||
                        notif.eventType.contains("CODI", ignoreCase = true)
                    ) {
                        confirmPaymentStatus()
                    }
                }
            }
        }
    }

    fun loadCodiOrder() {
        if (bookingId <= 0) {
            _uiState.update {
                it.copy(
                    isLoading = false,
                    error = "Reserva inválida para generar código CoDi",
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val result = createCodiOrderUseCase(bookingId)
            result.fold(
                onSuccess = { order ->
                    val bitmap = withContext(defaultDispatcher) {
                        QrBitmapRenderer.generateBitmap(order.qrPayload, sizePx = 520)
                    }
                    val alreadyPaid = order.status == BookingStatus.PAID
                    _uiState.update {
                        it.copy(
                            order = order,
                            qrBitmap = bitmap,
                            isPaid = alreadyPaid,
                            isLoading = false,
                            error = null,
                        )
                    }
                    if (!alreadyPaid) {
                        startCountdown(order.expiresAt)
                        startSilentPaymentPolling()
                    }
                },
                onFailure = { throwable ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = throwable.message ?: "No se pudo generar el QR CoDi",
                        )
                    }
                },
            )
        }
    }

    fun confirmPaymentStatus() {
        if (bookingId <= 0 || _uiState.value.isVerifyingPayment) return
        viewModelScope.launch {
            _uiState.update { it.copy(isVerifyingPayment = true, error = null) }
            val result = checkPaymentStatusUseCase(bookingId)
            _uiState.update { state ->
                result.fold(
                    onSuccess = { paymentStatus ->
                        val paid = paymentStatus.status == BookingStatus.PAID
                        if (paid && !state.isPaid) {
                            autoPollJob?.cancel()
                            viewModelScope.launch {
                                triggerHapticFeedbackUseCase(HapticFeedbackType.PAYMENT_CONFIRMED)
                            }
                        }
                        state.copy(
                            isVerifyingPayment = false,
                            isPaid = paid,
                            paidAtLabel = paymentStatus.paidAt,
                            error = if (!paid) {
                                "Cobro aún pendiente (${paymentStatus.status.label}). Pide al pasajero escanear este QR CoDi."
                            } else {
                                null
                            },
                        )
                    },
                    onFailure = { throwable ->
                        state.copy(
                            isVerifyingPayment = false,
                            error = throwable.message ?: "No se pudo verificar el estado del pago",
                        )
                    },
                )
            }
        }
    }

    private fun startSilentPaymentPolling() {
        autoPollJob?.cancel()
        autoPollJob = viewModelScope.launch {
            // Limite acotado (~5 min) para no mantener corrutinas indefinidas ni colgar runTest.
            repeat(120) {
                if (!isActive || _uiState.value.isPaid) return@launch
                delay(2_500L)
                if (!isActive || _uiState.value.isPaid) return@launch
                checkPaymentStatusUseCase(bookingId).onSuccess { statusResult ->
                    if (statusResult.status == BookingStatus.PAID) {
                        triggerHapticFeedbackUseCase(HapticFeedbackType.PAYMENT_CONFIRMED)
                        _uiState.update {
                            it.copy(
                                isPaid = true,
                                paidAtLabel = statusResult.paidAt,
                                isVerifyingPayment = false,
                                error = null,
                            )
                        }
                        return@launch
                    }
                }
            }
        }
    }

    private fun startCountdown(expiresAtIso: String) {
        countdownJob?.cancel()
        val expiresAt = runCatching { Instant.parse(expiresAtIso) }.getOrNull() ?: return
        countdownJob = viewModelScope.launch {
            while (isActive && !_uiState.value.isPaid) {
                val secondsLeft = Duration.between(Instant.now(), expiresAt).seconds.coerceAtLeast(0L)
                val mins = secondsLeft / 60L
                val secs = secondsLeft % 60L
                _uiState.update {
                    it.copy(
                        countdownLabel = String.format(Locale.US, "%02d:%02d min", mins, secs),
                    )
                }
                if (secondsLeft == 0L) break
                delay(1000L)
            }
        }
    }

    override fun onCleared() {
        countdownJob?.cancel()
        autoPollJob?.cancel()
        super.onCleared()
    }
}

package com.emma.proyects.komonbe.features.bookings.domain.usecases

import com.emma.proyects.komonbe.features.bookings.domain.entities.PaymentConfirmation
import com.emma.proyects.komonbe.features.bookings.domain.repositories.BookingsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class PayByCodiQrUseCase @Inject constructor(
    private val repository: BookingsRepository,
) {
    suspend operator fun invoke(qrPayload: String): Result<PaymentConfirmation> {
        val clean = qrPayload.trim()
        if (clean.isBlank()) {
            return Result.failure(IllegalArgumentException("Código QR vacío o inválido"))
        }
        return repository.payByCodiQr(clean)
    }
}

class ObserveBookingsOfflineModeUseCase @Inject constructor(
    private val repository: BookingsRepository,
) {
    operator fun invoke(): Flow<Boolean> = repository.observeOfflineCacheFlag()
}

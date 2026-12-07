package com.emma.proyects.komonbe.features.bookings.domain.usecases

import com.emma.proyects.komonbe.features.bookings.domain.entities.PaymentConfirmation
import com.emma.proyects.komonbe.features.bookings.domain.repositories.BookingsRepository
import javax.inject.Inject

/** Submits the passenger's scanned refund CoDi QR so the driver returns paid funds before cancellation. */
class RefundBookingByQrUseCase @Inject constructor(
    private val repository: BookingsRepository,
) {
    suspend operator fun invoke(qrPayload: String): Result<PaymentConfirmation> {
        val clean = qrPayload.trim()
        if (clean.isBlank()) {
            return Result.failure(IllegalArgumentException("Código QR de reembolso vacío o inválido"))
        }
        return repository.refundByCodiQr(clean)
    }
}

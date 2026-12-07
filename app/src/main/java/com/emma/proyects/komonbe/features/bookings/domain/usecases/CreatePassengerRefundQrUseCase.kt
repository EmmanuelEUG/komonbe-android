package com.emma.proyects.komonbe.features.bookings.domain.usecases

import com.emma.proyects.komonbe.features.bookings.domain.entities.CodiOrder
import com.emma.proyects.komonbe.features.bookings.domain.repositories.BookingsRepository
import javax.inject.Inject

/** Generates or fetches the passenger's refund CoDi QR so the driver can return paid funds. */
class CreatePassengerRefundQrUseCase @Inject constructor(
    private val repository: BookingsRepository,
) {
    suspend operator fun invoke(bookingId: Int): Result<CodiOrder> {
        if (bookingId <= 0) {
            return Result.failure(IllegalArgumentException("Reserva inválida para generar QR de reembolso"))
        }
        return repository.createRefundQr(bookingId)
    }
}

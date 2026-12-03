package com.emma.proyects.komonbe.features.bookings.domain.usecases

import com.emma.proyects.komonbe.features.bookings.domain.entities.PaymentStatusResult
import com.emma.proyects.komonbe.features.bookings.domain.repositories.BookingsRepository
import javax.inject.Inject

class CheckPaymentStatusUseCase @Inject constructor(
    private val repository: BookingsRepository,
) {
    suspend operator fun invoke(bookingId: Int): Result<PaymentStatusResult> =
        repository.checkPaymentStatus(bookingId)
}

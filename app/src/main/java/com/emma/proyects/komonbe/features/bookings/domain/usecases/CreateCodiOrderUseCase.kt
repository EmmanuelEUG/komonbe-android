package com.emma.proyects.komonbe.features.bookings.domain.usecases

import com.emma.proyects.komonbe.features.bookings.domain.entities.CodiOrder
import com.emma.proyects.komonbe.features.bookings.domain.repositories.BookingsRepository
import javax.inject.Inject

class CreateCodiOrderUseCase @Inject constructor(
    private val repository: BookingsRepository,
) {
    suspend operator fun invoke(bookingId: Int): Result<CodiOrder> =
        repository.createCodiOrder(bookingId)
}

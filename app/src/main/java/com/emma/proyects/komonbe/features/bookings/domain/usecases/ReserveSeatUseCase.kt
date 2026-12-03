package com.emma.proyects.komonbe.features.bookings.domain.usecases

import com.emma.proyects.komonbe.features.bookings.domain.entities.Booking
import com.emma.proyects.komonbe.features.bookings.domain.entities.CreateBookingParams
import com.emma.proyects.komonbe.features.bookings.domain.repositories.BookingsRepository
import javax.inject.Inject

class ReserveSeatUseCase @Inject constructor(
    private val repository: BookingsRepository,
) {
    suspend operator fun invoke(params: CreateBookingParams): Result<Booking> =
        repository.reserveSeat(params)
}

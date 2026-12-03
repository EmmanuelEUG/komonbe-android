package com.emma.proyects.komonbe.features.bookings.domain.usecases

import com.emma.proyects.komonbe.features.bookings.domain.entities.Booking
import com.emma.proyects.komonbe.features.bookings.domain.repositories.BookingsRepository
import javax.inject.Inject

class CancelBookingUseCase @Inject constructor(
    private val repository: BookingsRepository,
) {
    suspend operator fun invoke(bookingId: Int): Result<Booking> =
        repository.cancelBooking(bookingId)
}

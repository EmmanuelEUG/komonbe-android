package com.emma.proyects.komonbe.features.bookings.domain.usecases

import com.emma.proyects.komonbe.features.bookings.domain.entities.Booking
import com.emma.proyects.komonbe.features.bookings.domain.repositories.BookingsRepository
import javax.inject.Inject

class GetPassengerBookingsUseCase @Inject constructor(
    private val repository: BookingsRepository,
) {
    suspend operator fun invoke(): Result<List<Booking>> =
        repository.getMyBookings()
}

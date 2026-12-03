package com.emma.proyects.komonbe.features.bookings.domain.repositories

import com.emma.proyects.komonbe.features.bookings.domain.entities.Booking
import com.emma.proyects.komonbe.features.bookings.domain.entities.CodiOrder
import com.emma.proyects.komonbe.features.bookings.domain.entities.CreateBookingParams
import com.emma.proyects.komonbe.features.bookings.domain.entities.PaymentStatusResult

interface BookingsRepository {
    suspend fun reserveSeat(params: CreateBookingParams): Result<Booking>
    suspend fun getMyBookings(): Result<List<Booking>>
    suspend fun cancelBooking(bookingId: Int): Result<Booking>
    suspend fun createCodiOrder(bookingId: Int): Result<CodiOrder>
    suspend fun checkPaymentStatus(bookingId: Int): Result<PaymentStatusResult>
}

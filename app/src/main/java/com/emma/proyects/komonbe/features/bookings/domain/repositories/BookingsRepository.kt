package com.emma.proyects.komonbe.features.bookings.domain.repositories

import com.emma.proyects.komonbe.features.bookings.domain.entities.Booking
import com.emma.proyects.komonbe.features.bookings.domain.entities.CodiOrder
import com.emma.proyects.komonbe.features.bookings.domain.entities.CreateBookingParams
import com.emma.proyects.komonbe.features.bookings.domain.entities.PaymentConfirmation
import com.emma.proyects.komonbe.features.bookings.domain.entities.PaymentStatusResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

interface BookingsRepository {
    fun observeOfflineCacheFlag(): Flow<Boolean> = flowOf(false)
    suspend fun reserveSeat(params: CreateBookingParams): Result<Booking>
    suspend fun getMyBookings(): Result<List<Booking>>
    suspend fun cancelBooking(bookingId: Int): Result<Booking>
    suspend fun createCodiOrder(bookingId: Int): Result<CodiOrder>
    suspend fun createRefundQr(bookingId: Int): Result<CodiOrder> =
        Result.failure(UnsupportedOperationException("QR de reembolso no implementado"))
    suspend fun payByCodiQr(qrPayload: String): Result<PaymentConfirmation> =
        Result.failure(UnsupportedOperationException("Pago QR CoDi no implementado"))
    suspend fun refundByCodiQr(qrPayload: String): Result<PaymentConfirmation> =
        Result.failure(UnsupportedOperationException("Reembolso QR CoDi no implementado"))
    suspend fun checkPaymentStatus(bookingId: Int): Result<PaymentStatusResult>
}

package com.emma.proyects.komonbe.features.bookings.data.datasources.remote.api

import com.emma.proyects.komonbe.features.bookings.data.datasources.remote.models.BookingConfirmationDto
import com.emma.proyects.komonbe.features.bookings.data.datasources.remote.models.BookingDto
import com.emma.proyects.komonbe.features.bookings.data.datasources.remote.models.CodiOrderResponseDto
import com.emma.proyects.komonbe.features.bookings.data.datasources.remote.models.CreateBookingRequestDto
import com.emma.proyects.komonbe.features.bookings.data.datasources.remote.models.PayCodiQrRequestDto
import com.emma.proyects.komonbe.features.bookings.data.datasources.remote.models.PaymentStatusResponseDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path

interface BookingsApi {
    @POST("api/v1/bookings")
    suspend fun reserveSeat(
        @Body request: CreateBookingRequestDto,
    ): BookingDto

    @GET("api/v1/bookings/passenger/mine")
    suspend fun getMyBookings(): List<BookingDto>

    @PATCH("api/v1/bookings/{bookingId}/cancel")
    suspend fun cancelBooking(
        @Path("bookingId") bookingId: Int,
    ): BookingDto

    @POST("api/v1/bookings/{bookingId}/codi-order")
    suspend fun createCodiOrder(
        @Path("bookingId") bookingId: Int,
    ): CodiOrderResponseDto

    @POST("api/v1/bookings/{bookingId}/refund-qr")
    suspend fun createRefundQr(
        @Path("bookingId") bookingId: Int,
    ): CodiOrderResponseDto

    @POST("api/v1/bookings/codi-pay")
    suspend fun payByCodiQr(
        @Body request: PayCodiQrRequestDto,
    ): BookingConfirmationDto

    @POST("api/v1/bookings/codi-refund")
    suspend fun refundByCodiQr(
        @Body request: PayCodiQrRequestDto,
    ): BookingConfirmationDto

    @GET("api/v1/bookings/{bookingId}/payment-status")
    suspend fun checkPaymentStatus(
        @Path("bookingId") bookingId: Int,
    ): PaymentStatusResponseDto
}

package com.emma.proyects.komonbe.features.bookings.data.repositories

import com.emma.proyects.komonbe.core.di.ApiBaseUrl
import com.emma.proyects.komonbe.core.network.ApiErrorParser
import com.emma.proyects.komonbe.core.network.executeApiCall
import com.emma.proyects.komonbe.features.bookings.data.datasources.remote.api.BookingsApi
import com.emma.proyects.komonbe.features.bookings.data.datasources.remote.mapper.toDomain
import com.emma.proyects.komonbe.features.bookings.data.datasources.remote.models.CreateBookingRequestDto
import com.emma.proyects.komonbe.features.bookings.domain.entities.Booking
import com.emma.proyects.komonbe.features.bookings.domain.entities.CodiOrder
import com.emma.proyects.komonbe.features.bookings.domain.entities.CreateBookingParams
import com.emma.proyects.komonbe.features.bookings.domain.entities.PaymentStatusResult
import com.emma.proyects.komonbe.features.bookings.domain.repositories.BookingsRepository
import javax.inject.Inject

class BookingsRepositoryImpl @Inject constructor(
    private val api: BookingsApi,
    private val errorParser: ApiErrorParser,
    @param:ApiBaseUrl private val baseUrl: String,
) : BookingsRepository {

    override suspend fun reserveSeat(params: CreateBookingParams): Result<Booking> =
        executeApiCall(errorParser, baseUrl) {
            api.reserveSeat(
                CreateBookingRequestDto(
                    routeId = params.routeId,
                    pickupLat = params.pickupPoint.lat,
                    pickupLng = params.pickupPoint.lng,
                    dropoffLat = params.dropoffPoint.lat,
                    dropoffLng = params.dropoffPoint.lng,
                    pickupLabel = params.pickupLabel,
                    dropoffLabel = params.dropoffLabel,
                ),
            ).toDomain()
        }

    override suspend fun getMyBookings(): Result<List<Booking>> =
        executeApiCall(errorParser, baseUrl) {
            api.getMyBookings().map { it.toDomain() }
        }

    override suspend fun cancelBooking(bookingId: Int): Result<Booking> =
        executeApiCall(errorParser, baseUrl) {
            api.cancelBooking(bookingId).toDomain()
        }

    override suspend fun createCodiOrder(bookingId: Int): Result<CodiOrder> =
        executeApiCall(errorParser, baseUrl) {
            api.createCodiOrder(bookingId).toDomain()
        }

    override suspend fun checkPaymentStatus(bookingId: Int): Result<PaymentStatusResult> =
        executeApiCall(errorParser, baseUrl) {
            api.checkPaymentStatus(bookingId).toDomain()
        }
}

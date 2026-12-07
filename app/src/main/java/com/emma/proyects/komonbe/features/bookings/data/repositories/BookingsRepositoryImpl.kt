package com.emma.proyects.komonbe.features.bookings.data.repositories

import com.emma.proyects.komonbe.core.database.dao.BookingDao
import com.emma.proyects.komonbe.core.database.mapper.toDomain
import com.emma.proyects.komonbe.core.database.mapper.toRoomEntity
import com.emma.proyects.komonbe.core.di.ApiBaseUrl
import com.emma.proyects.komonbe.core.network.ApiErrorParser
import com.emma.proyects.komonbe.core.network.ApiException
import com.emma.proyects.komonbe.core.network.executeApiCall
import com.emma.proyects.komonbe.features.bookings.data.datasources.remote.api.BookingsApi
import com.emma.proyects.komonbe.features.bookings.data.datasources.remote.mapper.toDomain
import com.emma.proyects.komonbe.features.bookings.data.datasources.remote.models.CreateBookingRequestDto
import com.emma.proyects.komonbe.features.bookings.data.datasources.remote.models.PayCodiQrRequestDto
import com.emma.proyects.komonbe.features.bookings.domain.entities.Booking
import com.emma.proyects.komonbe.features.bookings.domain.entities.BookingStatus
import com.emma.proyects.komonbe.features.bookings.domain.entities.CodiOrder
import com.emma.proyects.komonbe.features.bookings.domain.entities.CreateBookingParams
import com.emma.proyects.komonbe.features.bookings.domain.entities.PaymentConfirmation
import com.emma.proyects.komonbe.features.bookings.domain.entities.PaymentStatusResult
import com.emma.proyects.komonbe.features.bookings.domain.repositories.BookingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

private val OFFLINE_ERROR_CODES = setOf("CONNECTION_ERROR", "TIMEOUT_ERROR", "NETWORK_IO_ERROR")

class BookingsRepositoryImpl @Inject constructor(
    private val api: BookingsApi,
    private val bookingDao: BookingDao,
    private val errorParser: ApiErrorParser,
    @param:ApiBaseUrl private val baseUrl: String,
) : BookingsRepository {

    private val _isOfflineCache = MutableStateFlow(false)

    override fun observeOfflineCacheFlag(): Flow<Boolean> = _isOfflineCache.asStateFlow()

    override suspend fun reserveSeat(params: CreateBookingParams): Result<Booking> =
        executeApiCall(errorParser, baseUrl) {
            val booking = api.reserveSeat(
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
            runCatching {
                bookingDao.upsertAll(listOf(booking.toRoomEntity(System.currentTimeMillis())))
            }
            _isOfflineCache.value = false
            booking
        }

    override suspend fun getMyBookings(): Result<List<Booking>> {
        val networkResult = executeApiCall(errorParser, baseUrl) {
            api.getMyBookings().map { it.toDomain() }
        }
        return networkResult.fold(
            onSuccess = { remoteBookings ->
                val now = System.currentTimeMillis()
                runCatching {
                    bookingDao.replaceAll(remoteBookings.map { it.toRoomEntity(now) })
                }
                _isOfflineCache.value = false
                Result.success(remoteBookings)
            },
            onFailure = { throwable ->
                val code = (throwable as? ApiException)?.code
                if (code in OFFLINE_ERROR_CODES) {
                    val cached = runCatching { bookingDao.getAll().map { it.toDomain() } }.getOrDefault(emptyList())
                    if (cached.isNotEmpty()) {
                        _isOfflineCache.value = true
                        return Result.success(cached)
                    }
                }
                Result.failure(throwable)
            },
        )
    }

    override suspend fun cancelBooking(bookingId: Int): Result<Booking> =
        executeApiCall(errorParser, baseUrl) {
            val updated = api.cancelBooking(bookingId).toDomain()
            runCatching { bookingDao.updateStatus(updated.bookingId, updated.status.name) }
            updated
        }

    override suspend fun createCodiOrder(bookingId: Int): Result<CodiOrder> =
        executeApiCall(errorParser, baseUrl) {
            api.createCodiOrder(bookingId).toDomain()
        }

    override suspend fun createRefundQr(bookingId: Int): Result<CodiOrder> =
        executeApiCall(errorParser, baseUrl) {
            val order = api.createRefundQr(bookingId).toDomain()
            runCatching { bookingDao.updateStatus(order.bookingId, BookingStatus.REFUND_PENDING.name) }
            order
        }

    override suspend fun payByCodiQr(qrPayload: String): Result<PaymentConfirmation> =
        executeApiCall(errorParser, baseUrl) {
            val confirmation = api.payByCodiQr(PayCodiQrRequestDto(qrPayload = qrPayload)).toDomain()
            if (confirmation.status == BookingStatus.PAID) {
                runCatching { bookingDao.updateStatus(confirmation.bookingId, BookingStatus.PAID.name) }
            }
            confirmation
        }

    override suspend fun refundByCodiQr(qrPayload: String): Result<PaymentConfirmation> =
        executeApiCall(errorParser, baseUrl) {
            val confirmation = api.refundByCodiQr(PayCodiQrRequestDto(qrPayload = qrPayload)).toDomain()
            if (confirmation.status == BookingStatus.REFUNDED) {
                runCatching { bookingDao.updateStatus(confirmation.bookingId, BookingStatus.REFUNDED.name) }
            }
            confirmation
        }

    override suspend fun checkPaymentStatus(bookingId: Int): Result<PaymentStatusResult> =
        executeApiCall(errorParser, baseUrl) {
            api.checkPaymentStatus(bookingId).toDomain()
        }
}

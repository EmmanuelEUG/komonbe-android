package com.emma.proyects.komonbe.features.bookings.data.datasources.remote.models

import kotlinx.serialization.Serializable

@Serializable
data class CreateBookingRequestDto(
    val routeId: Int,
    val pickupLat: Double,
    val pickupLng: Double,
    val dropoffLat: Double,
    val dropoffLng: Double,
    val pickupLabel: String? = null,
    val dropoffLabel: String? = null,
)

@Serializable
data class BookingDto(
    val bookingId: Int = 0,
    val routeId: Int = 0,
    val subDistanceKm: Double = 0.0,
    val amount: Double = 0.0,
    val driverContribution: Double = 0.0,
    val serviceFee: Double = 0.0,
    val status: String = "RESERVED",
    val driverName: String = "",
    val vehicleLabel: String = "",
    val estimatedPickupTime: String = "",
    val estimatedDropoffTime: String = "",
    val pickupLat: Double? = null,
    val pickupLng: Double? = null,
    val dropoffLat: Double? = null,
    val dropoffLng: Double? = null,
    val codiReference: String? = null,
    val refundReference: String? = null,
    val refundQrPayload: String? = null,
)

@Serializable
data class CodiOrderResponseDto(
    val bookingId: Int = 0,
    val routeId: Int = 0,
    val passengerName: String = "",
    val subDistanceKm: Double = 0.0,
    val codiReference: String = "",
    val qrPayload: String = "",
    val amount: Double = 0.0,
    val driverContribution: Double = 0.0,
    val serviceFee: Double = 0.0,
    val status: String = "PENDING_PAYMENT",
    val paymentProvider: String = "api.pey",
    val expiresAt: String = "",
)

@Serializable
data class PayCodiQrRequestDto(
    val qrPayload: String,
)

@Serializable
data class BookingConfirmationDto(
    val bookingId: Int = 0,
    val routeId: Int = 0,
    val status: String = "PAID",
    val paidAt: String? = null,
    val passengerName: String = "",
    val amountPaid: Double = 0.0,
    val driverNotified: Boolean = false,
    val passengerNotified: Boolean = false,
)

@Serializable
data class PaymentStatusResponseDto(
    val bookingId: Int = 0,
    val codiReference: String? = null,
    val status: String = "PENDING_PAYMENT",
    val paidAt: String? = null,
)

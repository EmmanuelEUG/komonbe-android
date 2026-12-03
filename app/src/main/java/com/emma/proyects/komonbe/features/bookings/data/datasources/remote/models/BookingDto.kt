package com.emma.proyects.komonbe.features.bookings.data.datasources.remote.models

data class CreateBookingRequestDto(
    val routeId: Int,
    val pickupLat: Double,
    val pickupLng: Double,
    val dropoffLat: Double,
    val dropoffLng: Double,
    val pickupLabel: String? = null,
    val dropoffLabel: String? = null,
)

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
)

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

data class PaymentStatusResponseDto(
    val bookingId: Int = 0,
    val codiReference: String? = null,
    val status: String = "PENDING_PAYMENT",
    val paidAt: String? = null,
)

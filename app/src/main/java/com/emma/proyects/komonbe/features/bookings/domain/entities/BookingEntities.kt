package com.emma.proyects.komonbe.features.bookings.domain.entities

import com.emma.proyects.komonbe.features.routes.domain.entities.LatLngPoint

enum class BookingStatus(val apiValue: String, val label: String) {
    RESERVED("RESERVED", "RESERVADO • SIN CARGO"),
    PENDING_PAYMENT("PENDING_PAYMENT", "COBRO CODI PENDIENTE"),
    PAID("PAID", "PAGADO • CODI OK"),
    REFUND_PENDING("REFUND_PENDING", "REEMBOLSO CODI PENDIENTE"),
    REFUNDED("REFUNDED", "REEMBOLSADO • CODI OK"),
    CANCELLED("CANCELLED", "CANCELADO"),
    FAILED("FAILED", "FALLIDO");

    companion object {
        fun fromApi(raw: String): BookingStatus =
            entries.firstOrNull { it.apiValue.equals(raw.trim(), ignoreCase = true) } ?: RESERVED
    }
}

data class CreateBookingParams(
    val routeId: Int,
    val pickupPoint: LatLngPoint,
    val dropoffPoint: LatLngPoint,
    val pickupLabel: String? = null,
    val dropoffLabel: String? = null,
)

data class Booking(
    val bookingId: Int,
    val routeId: Int,
    val subDistanceKm: Double,
    val amount: Double,
    val driverContribution: Double,
    val serviceFee: Double,
    val status: BookingStatus,
    val driverName: String,
    val vehicleLabel: String,
    val estimatedPickupTime: String,
    val estimatedDropoffTime: String,
    val pickupPoint: LatLngPoint?,
    val dropoffPoint: LatLngPoint?,
    val codiReference: String?,
    val refundReference: String? = null,
    val refundQrPayload: String? = null,
)

data class CodiOrder(
    val bookingId: Int,
    val routeId: Int,
    val passengerName: String,
    val subDistanceKm: Double,
    val codiReference: String,
    val qrPayload: String,
    val amount: Double,
    val driverContribution: Double,
    val serviceFee: Double,
    val status: BookingStatus,
    val paymentProvider: String,
    val expiresAt: String,
)

data class PaymentStatusResult(
    val bookingId: Int,
    val codiReference: String?,
    val status: BookingStatus,
    val paidAt: String?,
)

data class PaymentConfirmation(
    val bookingId: Int,
    val routeId: Int,
    val status: BookingStatus,
    val paidAt: String?,
    val passengerName: String,
    val amountPaid: Double,
    val driverNotified: Boolean,
    val passengerNotified: Boolean,
)

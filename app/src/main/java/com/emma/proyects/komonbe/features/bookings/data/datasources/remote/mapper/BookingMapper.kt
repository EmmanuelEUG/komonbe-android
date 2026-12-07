package com.emma.proyects.komonbe.features.bookings.data.datasources.remote.mapper

import com.emma.proyects.komonbe.features.bookings.data.datasources.remote.models.BookingConfirmationDto
import com.emma.proyects.komonbe.features.bookings.data.datasources.remote.models.BookingDto
import com.emma.proyects.komonbe.features.bookings.data.datasources.remote.models.CodiOrderResponseDto
import com.emma.proyects.komonbe.features.bookings.data.datasources.remote.models.PaymentStatusResponseDto
import com.emma.proyects.komonbe.features.bookings.domain.entities.Booking
import com.emma.proyects.komonbe.features.bookings.domain.entities.BookingStatus
import com.emma.proyects.komonbe.features.bookings.domain.entities.CodiOrder
import com.emma.proyects.komonbe.features.bookings.domain.entities.PaymentConfirmation
import com.emma.proyects.komonbe.features.bookings.domain.entities.PaymentStatusResult
import com.emma.proyects.komonbe.features.routes.domain.entities.LatLngPoint

fun BookingDto.toDomain(): Booking = Booking(
    bookingId = bookingId,
    routeId = routeId,
    subDistanceKm = subDistanceKm,
    amount = amount,
    driverContribution = driverContribution,
    serviceFee = serviceFee,
    status = BookingStatus.fromApi(status),
    driverName = driverName,
    vehicleLabel = vehicleLabel,
    estimatedPickupTime = estimatedPickupTime,
    estimatedDropoffTime = estimatedDropoffTime,
    pickupPoint = if (pickupLat != null && pickupLng != null) LatLngPoint(pickupLat, pickupLng) else null,
    dropoffPoint = if (dropoffLat != null && dropoffLng != null) LatLngPoint(dropoffLat, dropoffLng) else null,
    codiReference = codiReference,
    refundReference = refundReference,
    refundQrPayload = refundQrPayload,
)

fun CodiOrderResponseDto.toDomain(): CodiOrder = CodiOrder(
    bookingId = bookingId,
    routeId = routeId,
    passengerName = passengerName,
    subDistanceKm = subDistanceKm,
    codiReference = codiReference,
    qrPayload = qrPayload,
    amount = amount,
    driverContribution = driverContribution,
    serviceFee = serviceFee,
    status = BookingStatus.fromApi(status),
    paymentProvider = paymentProvider,
    expiresAt = expiresAt,
)

fun PaymentStatusResponseDto.toDomain(): PaymentStatusResult = PaymentStatusResult(
    bookingId = bookingId,
    codiReference = codiReference,
    status = BookingStatus.fromApi(status),
    paidAt = paidAt,
)

fun BookingConfirmationDto.toDomain(): PaymentConfirmation = PaymentConfirmation(
    bookingId = bookingId,
    routeId = routeId,
    status = BookingStatus.fromApi(status),
    paidAt = paidAt,
    passengerName = passengerName,
    amountPaid = amountPaid,
    driverNotified = driverNotified,
    passengerNotified = passengerNotified,
)

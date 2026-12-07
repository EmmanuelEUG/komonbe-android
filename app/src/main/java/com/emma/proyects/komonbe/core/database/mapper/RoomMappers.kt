package com.emma.proyects.komonbe.core.database.mapper

import com.emma.proyects.komonbe.core.database.entity.CachedBookingEntity
import com.emma.proyects.komonbe.core.database.entity.CachedRouteEntity
import com.emma.proyects.komonbe.features.bookings.domain.entities.Booking
import com.emma.proyects.komonbe.features.bookings.domain.entities.BookingStatus
import com.emma.proyects.komonbe.features.routes.domain.entities.LatLngPoint
import com.emma.proyects.komonbe.features.routes.domain.entities.RouteStatus
import com.emma.proyects.komonbe.features.routes.domain.entities.TripRoute
import com.emma.proyects.komonbe.features.routes.domain.utils.PolylineDecoder

fun Booking.toRoomEntity(nowEpochMs: Long): CachedBookingEntity = CachedBookingEntity(
    bookingId = bookingId,
    routeId = routeId,
    subDistanceKm = subDistanceKm,
    amount = amount,
    driverContribution = driverContribution,
    serviceFee = serviceFee,
    status = status.name,
    driverName = driverName,
    vehicleLabel = vehicleLabel,
    estimatedPickupTime = estimatedPickupTime,
    estimatedDropoffTime = estimatedDropoffTime,
    pickupLat = pickupPoint?.lat,
    pickupLng = pickupPoint?.lng,
    dropoffLat = dropoffPoint?.lat,
    dropoffLng = dropoffPoint?.lng,
    codiReference = codiReference,
    cachedAtEpochMs = nowEpochMs,
)

fun CachedBookingEntity.toDomain(): Booking = Booking(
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
)

fun TripRoute.toRoomEntity(nowEpochMs: Long): CachedRouteEntity = CachedRouteEntity(
    routeId = id,
    driverId = driverId,
    driverName = driverName,
    vehicleLabel = vehicleLabel,
    originName = originName,
    destinationName = destinationName,
    encodedPolyline = encodedPolyline,
    distanceKm = distanceKm,
    durationSeconds = durationSeconds,
    departureTime = departureTime,
    estimatedArrivalTime = estimatedArrivalTime,
    totalSeatsOffered = totalSeatsOffered,
    availableSeats = availableSeats,
    fullRouteDriverContribution = fullRouteDriverContribution,
    fullRouteServiceFee = fullRouteServiceFee,
    fullRouteSeatPrice = fullRouteSeatPrice,
    status = status.apiValue,
    cachedAtEpochMs = nowEpochMs,
)

fun CachedRouteEntity.toDomain(): TripRoute = TripRoute(
    id = routeId,
    driverId = driverId,
    driverName = driverName,
    vehicleLabel = vehicleLabel,
    originName = originName,
    destinationName = destinationName,
    encodedPolyline = encodedPolyline,
    routePath = PolylineDecoder.decode(encodedPolyline),
    distanceKm = distanceKm,
    durationSeconds = durationSeconds,
    departureTime = departureTime,
    estimatedArrivalTime = estimatedArrivalTime,
    totalSeatsOffered = totalSeatsOffered,
    availableSeats = availableSeats,
    fullRouteDriverContribution = fullRouteDriverContribution,
    fullRouteServiceFee = fullRouteServiceFee,
    fullRouteSeatPrice = fullRouteSeatPrice,
    status = RouteStatus.fromApi(status),
)

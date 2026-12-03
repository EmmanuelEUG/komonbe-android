package com.emma.proyects.komonbe.features.routes.data.datasources.remote.mapper

import com.emma.proyects.komonbe.features.routes.data.datasources.remote.models.DriverPassengerBookingDto
import com.emma.proyects.komonbe.features.routes.data.datasources.remote.models.DriverRouteWithBookingsDto
import com.emma.proyects.komonbe.features.routes.data.datasources.remote.models.RoutePreviewResponseDto
import com.emma.proyects.komonbe.features.routes.data.datasources.remote.models.RouteSearchResultDto
import com.emma.proyects.komonbe.features.routes.data.datasources.remote.models.TripRouteResponseDto
import com.emma.proyects.komonbe.features.routes.domain.entities.DriverPassengerBooking
import com.emma.proyects.komonbe.features.routes.domain.entities.DriverRouteWithBookings
import com.emma.proyects.komonbe.features.routes.domain.entities.LatLngPoint
import com.emma.proyects.komonbe.features.routes.domain.entities.RouteMatch
import com.emma.proyects.komonbe.features.routes.domain.entities.RoutePreview
import com.emma.proyects.komonbe.features.routes.domain.entities.RouteStatus
import com.emma.proyects.komonbe.features.routes.domain.entities.TripRoute
import com.emma.proyects.komonbe.features.routes.domain.utils.PolylineDecoder

fun RouteSearchResultDto.toDomain(): RouteMatch = RouteMatch(
    routeId = routeId,
    driverName = driverName,
    vehicleLabel = vehicleLabel,
    originName = originName,
    destinationName = destinationName,
    encodedPolyline = encodedPolyline,
    routePath = PolylineDecoder.decode(encodedPolyline),
    departureTime = departureTime,
    estimatedPickupTime = estimatedPickupTime,
    estimatedDropoffTime = estimatedDropoffTime,
    pickupPoint = LatLngPoint(lat = pickupLat, lng = pickupLng),
    dropoffPoint = LatLngPoint(lat = dropoffLat, lng = dropoffLng),
    walkToPickupMeters = walkToPickupMeters,
    walkFromDropoffMeters = walkFromDropoffMeters,
    subDistanceKm = subDistanceKm,
    availableSeats = availableSeats,
    driverContribution = driverContribution,
    serviceFee = serviceFee,
    totalSeatPrice = totalSeatPrice,
)

fun RoutePreviewResponseDto.toDomain(): RoutePreview = RoutePreview(
    encodedPolyline = encodedPolyline,
    routePath = PolylineDecoder.decode(encodedPolyline),
    distanceMeters = distanceMeters,
    durationSeconds = durationSeconds,
    estimatedTotalTco = estimatedTotalTco,
    driverContributionPerSeat = driverContributionPerSeat,
    serviceFeePerSeat = serviceFeePerSeat,
    totalSeatPrice = totalSeatPrice,
)

fun TripRouteResponseDto.toDomain(): TripRoute = TripRoute(
    id = id,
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

fun DriverPassengerBookingDto.toDomain(): DriverPassengerBooking = DriverPassengerBooking(
    bookingId = bookingId,
    passengerName = passengerName,
    pickupLabel = pickupLabel,
    dropoffLabel = dropoffLabel,
    pickupPoint = LatLngPoint(lat = pickupLat, lng = pickupLng),
    dropoffPoint = LatLngPoint(lat = dropoffLat, lng = dropoffLng),
    subDistanceKm = subDistanceKm,
    driverContribution = driverContribution,
    totalAmount = totalAmount,
    status = status,
)

fun DriverRouteWithBookingsDto.toDomain(): DriverRouteWithBookings = DriverRouteWithBookings(
    route = route.toDomain(),
    passengers = passengers.map { it.toDomain() },
)

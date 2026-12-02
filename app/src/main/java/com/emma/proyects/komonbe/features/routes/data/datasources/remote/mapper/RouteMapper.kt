package com.emma.proyects.komonbe.features.routes.data.datasources.remote.mapper

import com.emma.proyects.komonbe.features.routes.data.datasources.remote.models.RouteSearchResultDto
import com.emma.proyects.komonbe.features.routes.domain.entities.LatLngPoint
import com.emma.proyects.komonbe.features.routes.domain.entities.RouteMatch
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

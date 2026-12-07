package com.emma.proyects.komonbe.features.routes.domain.entities

/**
 * Pure domain representation of live driver GPS telemetry synchronized via Firebase Realtime Database.
 */
data class LiveRouteLocation(
    val routeId: Int = 0,
    val driverId: Int = 0,
    val lat: Double = 0.0,
    val lng: Double = 0.0,
    val speedKmh: Double = 0.0,
    val heading: Double = 0.0,
    val timestampEpochMs: Long = 0L,
)

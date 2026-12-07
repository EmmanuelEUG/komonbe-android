package com.emma.proyects.komonbe.core.hardware.gps.domain.model

import com.emma.proyects.komonbe.features.routes.domain.entities.LatLngPoint

/**
 * Pure Kotlin domain representation of a hardware GPS reading.
 */
data class GpsLocationModel(
    val point: LatLngPoint,
    val speedKmh: Double,
    val headingDeg: Double,
)

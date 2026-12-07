package com.emma.proyects.komonbe.core.hardware.gps.data

import android.location.Location
import com.emma.proyects.komonbe.core.hardware.gps.domain.model.GpsLocationModel
import com.emma.proyects.komonbe.features.routes.domain.entities.LatLngPoint

fun Location.toDomain(): GpsLocationModel = GpsLocationModel(
    point = LatLngPoint(lat = latitude, lng = longitude),
    speedKmh = speed.coerceAtLeast(0f) * 3.6,
    headingDeg = if (hasBearing()) bearing.toDouble() else 0.0,
)

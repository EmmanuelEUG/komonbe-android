package com.emma.proyects.komonbe.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room SQLite entity caching published routes so trip details remain available offline.
 */
@Entity(tableName = "cached_routes")
data class CachedRouteEntity(
    @PrimaryKey val routeId: Int,
    val driverId: Int,
    val driverName: String,
    val vehicleLabel: String,
    val originName: String,
    val destinationName: String,
    val encodedPolyline: String,
    val distanceKm: Double,
    val durationSeconds: Int,
    val departureTime: String,
    val estimatedArrivalTime: String,
    val totalSeatsOffered: Int,
    val availableSeats: Int,
    val fullRouteDriverContribution: Double,
    val fullRouteServiceFee: Double,
    val fullRouteSeatPrice: Double,
    val status: String,
    val cachedAtEpochMs: Long,
)

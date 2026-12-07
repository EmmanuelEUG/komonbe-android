package com.emma.proyects.komonbe.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room SQLite entity caching passenger bookings for offline viewing when connectivity drops.
 */
@Entity(tableName = "cached_bookings")
data class CachedBookingEntity(
    @PrimaryKey val bookingId: Int,
    val routeId: Int,
    val subDistanceKm: Double,
    val amount: Double,
    val driverContribution: Double,
    val serviceFee: Double,
    val status: String,
    val driverName: String,
    val vehicleLabel: String,
    val estimatedPickupTime: String,
    val estimatedDropoffTime: String,
    val pickupLat: Double?,
    val pickupLng: Double?,
    val dropoffLat: Double?,
    val dropoffLng: Double?,
    val codiReference: String?,
    val cachedAtEpochMs: Long,
)

package com.emma.proyects.komonbe.core.hardware.gps.domain

import com.emma.proyects.komonbe.core.hardware.gps.domain.model.GpsLocationModel
import com.emma.proyects.komonbe.features.routes.domain.entities.LatLngPoint
import kotlinx.coroutines.flow.Flow

/**
 * Pure domain contract for Android GPS hardware (no android.* imports).
 */
interface GpsRepository {
    fun hasGpsFeature(): Boolean
    fun hasLocationPermission(): Boolean
    fun getLastKnownLocation(): GpsLocationModel?
    fun observeLocationStream(minTimeMs: Long = 3_500L, minDistanceMeters: Float = 5f): Flow<GpsLocationModel>
    suspend fun reverseGeocode(point: LatLngPoint): String?
}

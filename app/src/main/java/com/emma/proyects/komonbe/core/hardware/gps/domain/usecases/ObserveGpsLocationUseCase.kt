package com.emma.proyects.komonbe.core.hardware.gps.domain.usecases

import com.emma.proyects.komonbe.core.hardware.gps.domain.GpsRepository
import com.emma.proyects.komonbe.core.hardware.gps.domain.model.GpsLocationModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.withTimeoutOrNull
import javax.inject.Inject

class ObserveGpsLocationUseCase @Inject constructor(
    private val gpsRepository: GpsRepository,
) {
    operator fun invoke(
        minTimeMs: Long = 3_500L,
        minDistanceMeters: Float = 5f,
    ): Flow<GpsLocationModel> = gpsRepository.observeLocationStream(minTimeMs, minDistanceMeters)

    /**
     * Resolves the freshest available location: falls back from active GPS/network updates to cached lastKnown.
     */
    suspend fun resolveCurrentLocation(timeoutMs: Long = 4_500L): GpsLocationModel? {
        if (!gpsRepository.hasLocationPermission()) return null
        gpsRepository.getLastKnownLocation()?.let { return it }
        return withTimeoutOrNull(timeoutMs) {
            gpsRepository.observeLocationStream(minTimeMs = 1_000L, minDistanceMeters = 0f).firstOrNull()
        }
    }
}

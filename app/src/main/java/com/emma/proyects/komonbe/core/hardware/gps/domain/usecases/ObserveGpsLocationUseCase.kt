package com.emma.proyects.komonbe.core.hardware.gps.domain.usecases

import com.emma.proyects.komonbe.core.hardware.gps.domain.GpsRepository
import com.emma.proyects.komonbe.core.hardware.gps.domain.model.GpsLocationModel
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveGpsLocationUseCase @Inject constructor(
    private val gpsRepository: GpsRepository,
) {
    operator fun invoke(
        minTimeMs: Long = 3_500L,
        minDistanceMeters: Float = 5f,
    ): Flow<GpsLocationModel> = gpsRepository.observeLocationStream(minTimeMs, minDistanceMeters)
}

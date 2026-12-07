package com.emma.proyects.komonbe.core.hardware.gps.domain.usecases

import com.emma.proyects.komonbe.core.hardware.gps.domain.GpsRepository
import com.emma.proyects.komonbe.features.routes.domain.entities.LatLngPoint
import javax.inject.Inject

class ReverseGeocodeLocationUseCase @Inject constructor(
    private val gpsRepository: GpsRepository,
) {
    suspend operator fun invoke(point: LatLngPoint): String? =
        gpsRepository.reverseGeocode(point)
}

package com.emma.proyects.komonbe.core.hardware.gps.domain.usecases

import com.emma.proyects.komonbe.core.hardware.gps.domain.GpsRepository
import com.emma.proyects.komonbe.core.hardware.gps.domain.model.GpsLocationModel
import javax.inject.Inject

class GetLastKnownGpsUseCase @Inject constructor(
    private val gpsRepository: GpsRepository,
) {
    fun hasPermission(): Boolean = gpsRepository.hasLocationPermission()
    operator fun invoke(): GpsLocationModel? = gpsRepository.getLastKnownLocation()
}

package com.emma.proyects.komonbe.core.hardware.gps.data

import com.emma.proyects.komonbe.core.hardware.gps.domain.GpsRepository
import com.emma.proyects.komonbe.core.hardware.gps.domain.model.GpsLocationModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class GpsRepositoryImpl @Inject constructor(
    private val dataSource: GpsDataSource,
) : GpsRepository {
    override fun hasGpsFeature(): Boolean = dataSource.hasGpsFeature()

    override fun hasLocationPermission(): Boolean = dataSource.hasLocationPermission()

    override fun getLastKnownLocation(): GpsLocationModel? =
        dataSource.getLastKnownLocation()?.toDomain()

    override fun observeLocationStream(
        minTimeMs: Long,
        minDistanceMeters: Float,
    ): Flow<GpsLocationModel> = dataSource.getLocationStream(minTimeMs, minDistanceMeters)
        .map { it.toDomain() }
}

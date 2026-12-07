package com.emma.proyects.komonbe.features.routes.domain.usecases

import com.emma.proyects.komonbe.features.routes.domain.entities.LiveRouteLocation
import com.emma.proyects.komonbe.features.routes.domain.repositories.RealtimeGpsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class LiveDriverGpsUseCase @Inject constructor(
    private val realtimeGpsRepository: RealtimeGpsRepository,
) {
    suspend fun publish(location: LiveRouteLocation) = realtimeGpsRepository.publishDriverLocation(location)
    suspend fun clear(routeId: Int) = realtimeGpsRepository.clearRouteLocation(routeId)
    fun observe(routeId: Int): Flow<LiveRouteLocation?> = realtimeGpsRepository.observeRouteLocation(routeId)
}

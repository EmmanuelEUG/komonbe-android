package com.emma.proyects.komonbe.features.routes.domain.repositories

import com.emma.proyects.komonbe.features.routes.domain.entities.LiveRouteLocation
import kotlinx.coroutines.flow.Flow

/**
 * Pure domain contract for publishing and observing real-time vehicle GPS coordinates during IN_PROGRESS trips.
 */
interface RealtimeGpsRepository {
    val isRealtimeConfigured: Boolean
    suspend fun publishDriverLocation(location: LiveRouteLocation)
    suspend fun clearRouteLocation(routeId: Int)
    fun observeRouteLocation(routeId: Int): Flow<LiveRouteLocation?>
}

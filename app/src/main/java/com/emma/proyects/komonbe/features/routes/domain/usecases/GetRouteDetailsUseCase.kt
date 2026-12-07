package com.emma.proyects.komonbe.features.routes.domain.usecases

import com.emma.proyects.komonbe.features.routes.domain.entities.TripRoute
import com.emma.proyects.komonbe.features.routes.domain.repositories.RoutesRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import javax.inject.Inject

class GetRouteDetailsUseCase @Inject constructor(
    private val repository: RoutesRepository,
) {
    suspend operator fun invoke(routeId: Int): Result<TripRoute> =
        repository.getRouteDetails(routeId)

    /** Resolves unique route details concurrently, ignoring individual lookup failures. */
    suspend fun resolveByIds(routeIds: Collection<Int>): Map<Int, TripRoute> {
        val uniqueIds = routeIds.distinct()
        if (uniqueIds.isEmpty()) return emptyMap()
        return coroutineScope {
            uniqueIds.map { routeId ->
                async {
                    invoke(routeId).getOrNull()?.let { routeId to it }
                }
            }.awaitAll().filterNotNull().toMap()
        }
    }
}

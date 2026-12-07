package com.emma.proyects.komonbe.core.firebase

import android.content.Context
import com.emma.proyects.komonbe.features.routes.domain.entities.LiveRouteLocation
import com.emma.proyects.komonbe.features.routes.domain.repositories.RealtimeGpsRepository
import com.google.firebase.FirebaseApp
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Coordinates real-time driver GPS telemetry through Firebase Realtime Database under
 * `live_routes/{routeId}`, with a safe local fallback bus when Firebase isn't configured yet.
 */
@Singleton
class FirebaseLiveGpsRepository @Inject constructor(
    @param:ApplicationContext private val context: Context,
) : RealtimeGpsRepository {

    private val localLocations = MutableStateFlow<Map<Int, LiveRouteLocation>>(emptyMap())

    override val isRealtimeConfigured: Boolean
        get() = runCatching { FirebaseApp.getApps(context).isNotEmpty() }.getOrDefault(false)

    override suspend fun publishDriverLocation(location: LiveRouteLocation) {
        localLocations.update { it + (location.routeId to location) }
        if (!isRealtimeConfigured) return

        runCatching {
            val payload = mapOf(
                "routeId" to location.routeId,
                "driverId" to location.driverId,
                "lat" to location.lat,
                "lng" to location.lng,
                "speedKmh" to location.speedKmh,
                "heading" to location.heading,
                "timestampEpochMs" to location.timestampEpochMs,
            )
            FirebaseDatabase.getInstance()
                .getReference("live_routes")
                .child(location.routeId.toString())
                .setValue(payload)
        }
    }

    override suspend fun clearRouteLocation(routeId: Int) {
        localLocations.update { it - routeId }
        if (!isRealtimeConfigured) return

        runCatching {
            FirebaseDatabase.getInstance()
                .getReference("live_routes")
                .child(routeId.toString())
                .removeValue()
        }
    }

    override fun observeRouteLocation(routeId: Int): Flow<LiveRouteLocation?> {
        if (!isRealtimeConfigured) {
            return localLocations.map { it[routeId] }
        }

        return callbackFlow {
            val ref = runCatching {
                FirebaseDatabase.getInstance()
                    .getReference("live_routes")
                    .child(routeId.toString())
            }.getOrNull()

            if (ref == null) {
                trySend(localLocations.value[routeId])
                close()
                return@callbackFlow
            }

            val listener = object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    if (!snapshot.exists()) {
                        trySend(null)
                        return
                    }
                    val lat = snapshot.child("lat").getValue(Double::class.java)
                    val lng = snapshot.child("lng").getValue(Double::class.java)
                    if (lat == null || lng == null) {
                        trySend(null)
                        return
                    }
                    trySend(
                        LiveRouteLocation(
                            routeId = routeId,
                            driverId = snapshot.child("driverId").getValue(Int::class.java) ?: 0,
                            lat = lat,
                            lng = lng,
                            speedKmh = snapshot.child("speedKmh").getValue(Double::class.java) ?: 0.0,
                            heading = snapshot.child("heading").getValue(Double::class.java) ?: 0.0,
                            timestampEpochMs = snapshot.child("timestampEpochMs").getValue(Long::class.java) ?: 0L,
                        ),
                    )
                }

                override fun onCancelled(error: DatabaseError) {
                    trySend(localLocations.value[routeId])
                }
            }

            ref.addValueEventListener(listener)
            awaitClose {
                runCatching { ref.removeEventListener(listener) }
            }
        }
    }
}

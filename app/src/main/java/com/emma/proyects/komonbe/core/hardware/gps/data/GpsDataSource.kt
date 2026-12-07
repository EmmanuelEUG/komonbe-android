package com.emma.proyects.komonbe.core.hardware.gps.data

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.os.Looper
import androidx.core.content.ContextCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Raw Android LocationManager hardware DataSource wrapping continuous GPS callbacks via callbackFlow + awaitClose.
 */
@Singleton
class GpsDataSource @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val locationManager: LocationManager?,
) {
    fun hasGpsFeature(): Boolean =
        context.packageManager.hasSystemFeature(PackageManager.FEATURE_LOCATION_GPS) ||
            context.packageManager.hasSystemFeature(PackageManager.FEATURE_LOCATION)

    fun hasLocationPermission(): Boolean {
        val fine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION,
        ) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION,
        ) == PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }

    @SuppressLint("MissingPermission")
    fun getLastKnownLocation(): Location? {
        if (!hasLocationPermission()) return null
        val manager = locationManager ?: return null
        val providers = listOf(
            LocationManager.GPS_PROVIDER,
            LocationManager.NETWORK_PROVIDER,
            LocationManager.PASSIVE_PROVIDER,
        )
        return providers.mapNotNull { provider ->
            runCatching { manager.getLastKnownLocation(provider) }.getOrNull()
        }.maxByOrNull { it.time }
    }

    @SuppressLint("MissingPermission")
    fun getLocationStream(
        minTimeMs: Long = 3_500L,
        minDistanceMeters: Float = 5f,
    ): Flow<Location> = callbackFlow {
        if (!hasLocationPermission()) {
            close(SecurityException("Permisos de ubicación no concedidos"))
            return@callbackFlow
        }
        val manager = locationManager
        if (manager == null) {
            close(IllegalStateException("Servicio LocationManager no disponible"))
            return@callbackFlow
        }

        getLastKnownLocation()?.let { trySend(it) }

        val listener = object : LocationListener {
            override fun onLocationChanged(location: Location) {
                trySend(location)
            }

            @Deprecated("Deprecated in Android API")
            override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) = Unit
        }

        val enabledProviders = buildList {
            if (runCatching { manager.isProviderEnabled(LocationManager.GPS_PROVIDER) }.getOrDefault(false)) {
                add(LocationManager.GPS_PROVIDER)
            }
            if (runCatching { manager.isProviderEnabled(LocationManager.NETWORK_PROVIDER) }.getOrDefault(false)) {
                add(LocationManager.NETWORK_PROVIDER)
            }
            if (isEmpty() && runCatching { manager.isProviderEnabled(LocationManager.PASSIVE_PROVIDER) }.getOrDefault(false)) {
                add(LocationManager.PASSIVE_PROVIDER)
            }
        }

        if (enabledProviders.isNotEmpty()) {
            try {
                enabledProviders.forEach { provider ->
                    manager.requestLocationUpdates(
                        provider,
                        minTimeMs,
                        minDistanceMeters,
                        listener,
                        Looper.getMainLooper(),
                    )
                }
            } catch (sec: SecurityException) {
                close(sec)
                return@callbackFlow
            }
        }

        awaitClose {
            runCatching { manager.removeUpdates(listener) }
        }
    }
}

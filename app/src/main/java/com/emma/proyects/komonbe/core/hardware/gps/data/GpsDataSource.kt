package com.emma.proyects.komonbe.core.hardware.gps.data

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.os.Looper
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume
import kotlin.time.Duration.Companion.seconds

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

    /**
     * Resolves a human-readable street/colony reference for [lat]/[lng] using Android [Geocoder],
     * returning null when geocoding services are unavailable or return no street data.
     */
    suspend fun reverseGeocode(
        lat: Double,
        lng: Double,
    ): String? = withContext(Dispatchers.IO) {
        if (!Geocoder.isPresent()) return@withContext null
        runCatching {
            val geocoder = Geocoder(context, Locale.forLanguageTag("es-MX"))
            val address = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                withTimeoutOrNull(5.seconds) {
                    getFromLocationTiramisu(geocoder, lat, lng)
                }
            } else {
                @Suppress("DEPRECATION")
                geocoder.getFromLocation(lat, lng, 1)?.firstOrNull()
            }
            address?.toReadableReference()
        }.getOrNull()
    }

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    private suspend fun getFromLocationTiramisu(
        geocoder: Geocoder,
        lat: Double,
        lng: Double,
    ): Address? = suspendCancellableCoroutine { continuation ->
        val listener = object : Geocoder.GeocodeListener {
            override fun onGeocode(addresses: MutableList<Address>) {
                if (continuation.isActive) {
                    continuation.resume(addresses.firstOrNull())
                }
            }

            override fun onError(errorMessage: String?) {
                if (continuation.isActive) {
                    continuation.resume(null)
                }
            }
        }
        try {
            geocoder.getFromLocation(lat, lng, 1, listener)
        } catch (_: Exception) {
            if (continuation.isActive) {
                continuation.resume(null)
            }
        }
    }

    private fun Address.toReadableReference(): String? {
        val street = thoroughfare?.trim()?.takeIf { it.isNotEmpty() }
        val streetNumber = subThoroughfare?.trim()?.takeIf { it.isNotEmpty() }
        val feature = featureName?.trim()?.takeIf { it.isNotEmpty() }
        val colony = subLocality?.trim()?.takeIf { it.isNotEmpty() }
        val city = locality?.trim()?.takeIf { it.isNotEmpty() }
            ?: subAdminArea?.trim()?.takeIf { it.isNotEmpty() }

        val streetPart = when {
            street != null && streetNumber != null -> "$street $streetNumber"
            street != null -> street
            feature != null &&
                !feature.equals(colony, ignoreCase = true) &&
                !feature.equals(city, ignoreCase = true) -> feature
            else -> null
        }

        val parts = buildList {
            streetPart?.let(::add)
            if (colony != null && !colony.equals(streetPart, ignoreCase = true)) {
                add(colony)
            }
            if (size < 2 &&
                city != null &&
                !city.equals(streetPart, ignoreCase = true) &&
                !city.equals(colony, ignoreCase = true)
            ) {
                add(city)
            }
        }

        return parts.joinToString(", ")
            .takeIf { it.isNotBlank() }
            ?: getAddressLine(0)
                ?.split(',')
                ?.take(2)
                ?.joinToString(", ") { it.trim() }
                ?.takeIf { it.isNotBlank() }
    }
}

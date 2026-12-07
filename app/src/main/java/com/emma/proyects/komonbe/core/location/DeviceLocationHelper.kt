package com.emma.proyects.komonbe.core.location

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
import com.emma.proyects.komonbe.features.routes.domain.entities.LatLngPoint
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

data class DeviceGpsSample(
    val point: LatLngPoint,
    val speedKmh: Double,
    val headingDeg: Double,
)

/**
 * Lightweight Android LocationManager wrapper providing last known GPS fixes and live updates
 * when location permissions are granted, without requiring proprietary Play Services FusedLocation.
 */
@Singleton
class DeviceLocationHelper @Inject constructor(
    @param:ApplicationContext private val context: Context,
) {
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
    fun getLastKnownSample(): DeviceGpsSample? {
        if (!hasLocationPermission()) return null
        val manager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return null
        val providers = listOf(
            LocationManager.GPS_PROVIDER,
            LocationManager.NETWORK_PROVIDER,
            LocationManager.PASSIVE_PROVIDER,
        )
        val bestLocation = providers.mapNotNull { provider ->
            runCatching { manager.getLastKnownLocation(provider) }.getOrNull()
        }.maxByOrNull { it.time }

        return bestLocation?.toSample()
    }

    @SuppressLint("MissingPermission")
    fun observeGpsSamples(
        minTimeMs: Long = 3500L,
        minDistanceMeters: Float = 5f,
    ): Flow<DeviceGpsSample> = callbackFlow {
        if (!hasLocationPermission()) {
            close()
            return@callbackFlow
        }
        val manager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
        if (manager == null) {
            close()
            return@callbackFlow
        }

        getLastKnownSample()?.let { trySend(it) }

        val listener = object : LocationListener {
            override fun onLocationChanged(location: Location) {
                trySend(location.toSample())
            }

            @Deprecated("Deprecated in Android API")
            override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) = Unit
        }

        val activeProvider = when {
            runCatching { manager.isProviderEnabled(LocationManager.GPS_PROVIDER) }.getOrDefault(false) ->
                LocationManager.GPS_PROVIDER
            runCatching { manager.isProviderEnabled(LocationManager.NETWORK_PROVIDER) }.getOrDefault(false) ->
                LocationManager.NETWORK_PROVIDER
            else -> null
        }

        if (activeProvider != null) {
            runCatching {
                manager.requestLocationUpdates(
                    activeProvider,
                    minTimeMs,
                    minDistanceMeters,
                    listener,
                    Looper.getMainLooper(),
                )
            }
        }

        awaitClose {
            runCatching { manager.removeUpdates(listener) }
        }
    }

    suspend fun reverseGeocode(
        lat: Double,
        lng: Double,
    ): String = withContext(Dispatchers.IO) {
        val fallback = formatCoordinates(lat, lng)
        if (!Geocoder.isPresent()) return@withContext fallback

        runCatching {
            @Suppress("DEPRECATION")
            val geocoder = Geocoder(context, Locale("es", "MX"))
            val address = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                withTimeoutOrNull(5.seconds) {
                    getFromLocationTiramisu(geocoder, lat, lng)
                }
            } else {
                @Suppress("DEPRECATION")
                geocoder.getFromLocation(lat, lng, 1)?.firstOrNull()
            }
            address?.toReadableReference() ?: fallback
        }.getOrDefault(fallback)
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

        if (parts.isNotEmpty()) {
            return parts.joinToString(", ")
        }

        return runCatching { getAddressLine(0) }
            .getOrNull()
            ?.trim()
            ?.takeIf { it.isNotEmpty() }
    }

    private fun formatCoordinates(lat: Double, lng: Double): String =
        String.format(Locale.US, "%.4f, %.4f", lat, lng)

    private fun Location.toSample(): DeviceGpsSample = DeviceGpsSample(
        point = LatLngPoint(lat = latitude, lng = longitude),
        speedKmh = speed.coerceAtLeast(0f) * 3.6,
        headingDeg = if (hasBearing()) bearing.toDouble() else 0.0,
    )
}

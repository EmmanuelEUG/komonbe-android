package com.emma.proyects.komonbe.core.realtime

import kotlinx.serialization.Serializable

enum class RealtimeConnectionState {
    DISCONNECTED,
    CONNECTING,
    CONNECTED,
}

@Serializable
data class OutgoingWsFrameDto(
    val type: String,
    val routeId: Int? = null,
    val lat: Double? = null,
    val lng: Double? = null,
    val speedKmh: Double? = null,
    val heading: Double? = null,
    val timestamp: String? = null,
)

@Serializable
data class IncomingWsFrameDto(
    val type: String = "",
    val userId: Int? = null,
    val eventType: String? = null,
    val title: String? = null,
    val body: String? = null,
    val code: String? = null,
    val message: String? = null,
    val routeId: Int? = null,
    val bookingId: Int? = null,
    val driverId: Int? = null,
    val lat: Double? = null,
    val lng: Double? = null,
    val speedKmh: Double? = null,
    val heading: Double? = null,
    val data: Map<String, String> = emptyMap(),
    val timestamp: String = "",
)

data class RealtimeNotificationEvent(
    val eventType: String,
    val title: String,
    val body: String,
    val routeId: Int? = null,
    val bookingId: Int? = null,
    val data: Map<String, String> = emptyMap(),
    val timestamp: String = "",
)

data class LiveDriverLocationEvent(
    val routeId: Int,
    val driverId: Int,
    val lat: Double,
    val lng: Double,
    val speedKmh: Double = 0.0,
    val heading: Double = 0.0,
    val timestamp: String = "",
)

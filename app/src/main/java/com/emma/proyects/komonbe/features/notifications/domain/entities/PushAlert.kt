package com.emma.proyects.komonbe.features.notifications.domain.entities

/**
 * Pure domain model representing an incoming push notification event.
 */
data class PushAlert(
    val eventType: String,
    val title: String,
    val body: String,
    val routeId: Int? = null,
    val bookingId: Int? = null,
)

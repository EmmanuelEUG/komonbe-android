package com.emma.proyects.komonbe.core.hardware.haptics.domain.model

/**
 * Business-oriented haptic feedback cues (pure Kotlin domain enum, no android.* imports).
 */
enum class HapticFeedbackType(val timingsMs: LongArray) {
    BOOKING_RESERVED(longArrayOf(0L, 45L, 50L, 65L)),
    TRIP_STARTED(longArrayOf(0L, 80L, 60L, 80L)),
    PAYMENT_CONFIRMED(longArrayOf(0L, 60L, 50L, 120L)),
    ACTION_ERROR(longArrayOf(0L, 140L)),
}

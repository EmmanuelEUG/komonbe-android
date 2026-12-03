package com.emma.proyects.komonbe.features.bookings.presentation.screens

import android.graphics.Bitmap
import com.emma.proyects.komonbe.features.bookings.domain.entities.CodiOrder

data class DriverQrUIState(
    val bookingId: Int = 0,
    val order: CodiOrder? = null,
    val qrBitmap: Bitmap? = null,
    val countdownLabel: String = "09:59 min",
    val isPaid: Boolean = false,
    val paidAtLabel: String? = null,
    val isLoading: Boolean = false,
    val isVerifyingPayment: Boolean = false,
    val error: String? = null,
)

package com.emma.proyects.komonbe.features.auth.presentation.screens

import com.emma.proyects.komonbe.features.auth.domain.entities.User

data class PendingProgressUIState(
    val user: User? = null,
    val isLoading: Boolean = false,
    val isServerVerified: Boolean = false,
    val statusMessage: String? = null,
    val error: String? = null,
    val isLoggedOut: Boolean = false,
)

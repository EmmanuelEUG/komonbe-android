package com.emma.proyects.komonbe.features.auth.presentation.screens

import com.emma.proyects.komonbe.features.auth.domain.entities.UserRole

data class RegisterUIState(
    val selectedRole: UserRole = UserRole.PASSENGER,
    val fullName: String = "",
    val email: String = "",
    val password: String = "",
    val isPasswordVisible: Boolean = false,
    val vehicleBrand: String = "",
    val vehicleModel: String = "",
    val vehiclePlates: String = "",
    val passengerCapacity: Int = 4,
    val fieldErrors: Map<String, String> = emptyMap(),
    val error: String? = null,
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
)

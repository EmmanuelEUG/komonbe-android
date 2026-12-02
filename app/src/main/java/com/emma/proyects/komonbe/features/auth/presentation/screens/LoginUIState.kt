package com.emma.proyects.komonbe.features.auth.presentation.screens

data class LoginUIState(
    val email: String = "",
    val password: String = "",
    val isPasswordVisible: Boolean = false,
    val emailError: String? = null,
    val passwordError: String? = null,
    val error: String? = null,
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
)

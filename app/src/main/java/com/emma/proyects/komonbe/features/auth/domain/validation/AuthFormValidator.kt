package com.emma.proyects.komonbe.features.auth.domain.validation

import com.emma.proyects.komonbe.features.auth.domain.entities.RegisterParams
import com.emma.proyects.komonbe.features.auth.domain.entities.UserRole

object AuthFormValidator {
    private val emailRegex = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    fun validateLogin(email: String, password: String): Map<String, String> = buildMap {
        val cleanEmail = email.trim()
        when {
            cleanEmail.isBlank() -> put("email", "Ingresa tu correo electrónico")
            !emailRegex.matches(cleanEmail) -> put("email", "El formato del correo electrónico no es válido")
        }
        if (password.isBlank()) {
            put("password", "Ingresa tu contraseña")
        }
    }

    fun validateRegister(params: RegisterParams): Map<String, String> = buildMap {
        val cleanName = params.fullName.trim()
        val cleanEmail = params.email.trim()

        if (cleanName.length < 2) {
            put("fullName", "Ingresa tu nombre completo (mínimo 2 caracteres)")
        }
        when {
            cleanEmail.isBlank() -> put("email", "Ingresa tu correo electrónico")
            !emailRegex.matches(cleanEmail) -> put("email", "El formato del correo electrónico no es válido")
        }
        if (params.password.length < 8) {
            put("password", "La contraseña debe tener al menos 8 caracteres")
        }
        if (params.role == UserRole.DRIVER) {
            if (params.vehicleBrand.isBlank()) {
                put("vehicle.brand", "La marca del vehículo es obligatoria")
            }
            if (params.vehicleModel.isBlank()) {
                put("vehicle.model", "El modelo del vehículo es obligatorio")
            }
            if (params.vehiclePlates.isBlank()) {
                put("vehicle.plates", "Las placas del vehículo son obligatorias")
            }
            if (params.passengerCapacity !in 1..4) {
                put("vehicle.passengerCapacity", "La capacidad debe ser entre 1 y 4 asientos")
            }
        }
    }
}

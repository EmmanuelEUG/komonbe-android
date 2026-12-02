package com.emma.proyects.komonbe.features.auth.domain.validation

import com.emma.proyects.komonbe.features.auth.domain.entities.RegisterParams
import com.emma.proyects.komonbe.features.auth.domain.entities.UpdateVehicleParams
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
            validateVehicleFields(
                brand = params.vehicleBrand,
                model = params.vehicleModel,
                plates = params.vehiclePlates,
                passengerCapacity = params.passengerCapacity,
                keyPrefix = "vehicle.",
                target = this,
            )
        }
    }

    fun validateVehicleUpdate(params: UpdateVehicleParams): Map<String, String> = buildMap {
        validateVehicleFields(
            brand = params.brand,
            model = params.model,
            plates = params.plates,
            passengerCapacity = params.passengerCapacity,
            keyPrefix = "",
            target = this,
        )
    }

    private fun validateVehicleFields(
        brand: String,
        model: String,
        plates: String,
        passengerCapacity: Int,
        keyPrefix: String,
        target: MutableMap<String, String>,
    ) {
        if (brand.isBlank()) {
            target["${keyPrefix}brand"] = "La marca del vehículo es obligatoria"
        }
        if (model.isBlank()) {
            target["${keyPrefix}model"] = "El modelo del vehículo es obligatorio"
        }
        if (plates.isBlank()) {
            target["${keyPrefix}plates"] = "Las placas del vehículo son obligatorias"
        }
        if (passengerCapacity !in 1..4) {
            target["${keyPrefix}passengerCapacity"] = "La capacidad debe ser entre 1 y 4 asientos"
        }
    }
}

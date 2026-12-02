package com.emma.proyects.komonbe.features.auth.domain.validation

import com.emma.proyects.komonbe.features.auth.domain.entities.RegisterParams
import com.emma.proyects.komonbe.features.auth.domain.entities.UpdateVehicleParams
import com.emma.proyects.komonbe.features.auth.domain.entities.UserRole
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthFormValidatorTest {

    @Test
    fun `validateLogin accepts any valid global email and non-empty password`() {
        val errors = AuthFormValidator.validateLogin("emmanuel.urbina@gmail.com", "Password123!")
        assertTrue(errors.isEmpty())
    }

    @Test
    fun `validateLogin reports missing or malformed email and blank password`() {
        val errors = AuthFormValidator.validateLogin("correo-invalido", "   ")
        assertEquals("El formato del correo electrónico no es válido", errors["email"])
        assertEquals("Ingresa tu contraseña", errors["password"])
    }

    @Test
    fun `validateRegister succeeds for passenger without vehicle details`() {
        val errors = AuthFormValidator.validateRegister(
            RegisterParams(
                fullName = "Ana López",
                email = "ana@hotmail.com",
                password = "Password123!",
                role = UserRole.PASSENGER,
            ),
        )
        assertTrue(errors.isEmpty())
    }

    @Test
    fun `validateRegister requires vehicle fields and capacity 1 to 4 for driver`() {
        val errors = AuthFormValidator.validateRegister(
            RegisterParams(
                fullName = "A",
                email = "invalid",
                password = "short",
                role = UserRole.DRIVER,
                vehicleBrand = "",
                vehicleModel = "",
                vehiclePlates = "",
                passengerCapacity = 5,
            ),
        )
        assertEquals("Ingresa tu nombre completo (mínimo 2 caracteres)", errors["fullName"])
        assertEquals("El formato del correo electrónico no es válido", errors["email"])
        assertEquals("La contraseña debe tener al menos 8 caracteres", errors["password"])
        assertEquals("La marca del vehículo es obligatoria", errors["vehicle.brand"])
        assertEquals("El modelo del vehículo es obligatorio", errors["vehicle.model"])
        assertEquals("Las placas del vehículo son obligatorias", errors["vehicle.plates"])
        assertEquals("La capacidad debe ser entre 1 y 4 asientos", errors["vehicle.passengerCapacity"])
    }

    @Test
    fun `validateRegister succeeds for valid driver with vehicle`() {
        val errors = AuthFormValidator.validateRegister(
            RegisterParams(
                fullName = "Emmanuel Urbina López",
                email = "emmanuel.urbina@gmail.com",
                password = "Password123!",
                role = UserRole.DRIVER,
                vehicleBrand = "Nissan",
                vehicleModel = "Versa 2022",
                vehiclePlates = "DSK-892-A",
                passengerCapacity = 4,
            ),
        )
        assertTrue(errors.isEmpty())
    }

    @Test
    fun `validateVehicleUpdate accepts valid vehicle data and rejects invalid bounds`() {
        val validErrors = AuthFormValidator.validateVehicleUpdate(
            UpdateVehicleParams(
                brand = "Nissan",
                model = "Versa 2024",
                plates = "DSK-123-A",
                passengerCapacity = 3,
            ),
        )
        assertTrue(validErrors.isEmpty())

        val invalidErrors = AuthFormValidator.validateVehicleUpdate(
            UpdateVehicleParams(
                brand = " ",
                model = "",
                plates = "",
                passengerCapacity = 0,
            ),
        )
        assertEquals("La marca del vehículo es obligatoria", invalidErrors["brand"])
        assertEquals("El modelo del vehículo es obligatorio", invalidErrors["model"])
        assertEquals("Las placas del vehículo son obligatorias", invalidErrors["plates"])
        assertEquals("La capacidad debe ser entre 1 y 4 asientos", invalidErrors["passengerCapacity"])
    }
}

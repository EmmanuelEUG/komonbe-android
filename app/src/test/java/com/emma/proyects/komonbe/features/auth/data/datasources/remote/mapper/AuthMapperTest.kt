package com.emma.proyects.komonbe.features.auth.data.datasources.remote.mapper

import com.emma.proyects.komonbe.features.auth.data.datasources.remote.models.AuthResponseDto
import com.emma.proyects.komonbe.features.auth.data.datasources.remote.models.UserDto
import com.emma.proyects.komonbe.features.auth.data.datasources.remote.models.VehicleDto
import com.emma.proyects.komonbe.features.auth.domain.entities.RegisterParams
import com.emma.proyects.komonbe.features.auth.domain.entities.UserRole
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AuthMapperTest {

    @Test
    fun `toRequestDto sets null vehicle for PASSENGER and normalizes email`() {
        val dto = RegisterParams(
            fullName = "  Ana López  ",
            email = " ANA@GMAIL.COM ",
            password = "Password123!",
            role = UserRole.PASSENGER,
            vehicleBrand = "Ignored",
        ).toRequestDto()

        assertEquals("Ana López", dto.fullName)
        assertEquals("ana@gmail.com", dto.email)
        assertEquals("PASSENGER", dto.role)
        assertNull(dto.vehicle)
    }

    @Test
    fun `toRequestDto normalizes vehicle plates to uppercase for DRIVER`() {
        val dto = RegisterParams(
            fullName = "Emmanuel Urbina",
            email = "emmanuel@gmail.com",
            password = "Password123!",
            role = UserRole.DRIVER,
            vehicleBrand = " Nissan ",
            vehicleModel = " Versa 2022 ",
            vehiclePlates = " dsk-892-a ",
            passengerCapacity = 4,
        ).toRequestDto()

        assertEquals("DRIVER", dto.role)
        assertEquals("Nissan", dto.vehicle?.brand)
        assertEquals("Versa 2022", dto.vehicle?.model)
        assertEquals("DSK-892-A", dto.vehicle?.plates)
        assertEquals(4, dto.vehicle?.passengerCapacity)
    }

    @Test
    fun `AuthResponseDto maps cleanly to domain AuthSession`() {
        val session = AuthResponseDto(
            accessToken = "jwt-123",
            expiresInSeconds = 86400L,
            user = UserDto(
                id = 7,
                fullName = "Luis Hernández",
                email = "luis@gmail.com",
                role = "DRIVER",
                vehicle = VehicleDto(
                    id = 3,
                    brand = "Chevrolet",
                    model = "Aveo",
                    plates = "DSE-123-B",
                    passengerCapacity = 4,
                ),
            ),
        ).toDomain()

        assertEquals("jwt-123", session.accessToken)
        assertEquals(UserRole.DRIVER, session.user.role)
        assertEquals("Chevrolet Aveo • DSE-123-B", session.user.vehicle?.displayLabel())
    }
}

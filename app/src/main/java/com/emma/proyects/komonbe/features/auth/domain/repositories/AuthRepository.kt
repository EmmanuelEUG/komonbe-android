package com.emma.proyects.komonbe.features.auth.domain.repositories

import com.emma.proyects.komonbe.features.auth.domain.entities.AuthSession
import com.emma.proyects.komonbe.features.auth.domain.entities.RegisterParams
import com.emma.proyects.komonbe.features.auth.domain.entities.UpdateVehicleParams
import com.emma.proyects.komonbe.features.auth.domain.entities.User
import com.emma.proyects.komonbe.features.auth.domain.entities.Vehicle
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    suspend fun login(email: String, password: String): Result<AuthSession>
    suspend fun register(params: RegisterParams): Result<AuthSession>
    suspend fun fetchMyProfile(): Result<User>
    suspend fun updateVehicle(params: UpdateVehicleParams): Result<Vehicle>
    suspend fun updateFcmToken(fcmToken: String?): Result<Boolean>
    fun observeSession(): Flow<AuthSession?>
    suspend fun getSavedSession(): AuthSession?
    suspend fun logout()
}

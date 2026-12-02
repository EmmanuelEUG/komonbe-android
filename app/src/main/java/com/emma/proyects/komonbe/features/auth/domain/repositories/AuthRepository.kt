package com.emma.proyects.komonbe.features.auth.domain.repositories

import com.emma.proyects.komonbe.features.auth.domain.entities.AuthSession
import com.emma.proyects.komonbe.features.auth.domain.entities.RegisterParams
import com.emma.proyects.komonbe.features.auth.domain.entities.User
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    suspend fun login(email: String, password: String): Result<AuthSession>
    suspend fun register(params: RegisterParams): Result<AuthSession>
    suspend fun fetchMyProfile(): Result<User>
    fun observeSession(): Flow<AuthSession?>
    suspend fun getSavedSession(): AuthSession?
    suspend fun logout()
}

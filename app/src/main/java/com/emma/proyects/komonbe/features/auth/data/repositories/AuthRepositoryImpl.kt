package com.emma.proyects.komonbe.features.auth.data.repositories

import com.emma.proyects.komonbe.core.di.ApiBaseUrl
import com.emma.proyects.komonbe.core.network.ApiErrorParser
import com.emma.proyects.komonbe.features.auth.data.datasources.local.SessionLocalDataSource
import com.emma.proyects.komonbe.features.auth.data.datasources.remote.api.AuthApi
import com.emma.proyects.komonbe.features.auth.data.datasources.remote.mapper.toDomain
import com.emma.proyects.komonbe.features.auth.data.datasources.remote.mapper.toRequestDto
import com.emma.proyects.komonbe.features.auth.data.datasources.remote.models.LoginRequestDto
import com.emma.proyects.komonbe.features.auth.data.datasources.remote.models.UpdateFcmTokenRequestDto
import com.emma.proyects.komonbe.features.auth.domain.entities.AuthSession
import com.emma.proyects.komonbe.features.auth.domain.entities.RegisterParams
import com.emma.proyects.komonbe.features.auth.domain.entities.UpdateVehicleParams
import com.emma.proyects.komonbe.features.auth.domain.entities.User
import com.emma.proyects.komonbe.features.auth.domain.entities.Vehicle
import com.emma.proyects.komonbe.features.auth.domain.repositories.AuthRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val api: AuthApi,
    private val localDataSource: SessionLocalDataSource,
    private val errorParser: ApiErrorParser,
    @param:ApiBaseUrl private val baseUrl: String,
) : AuthRepository {

    override suspend fun login(email: String, password: String): Result<AuthSession> =
        executeAndHandleErrors {
            val session = api.login(LoginRequestDto(email = email, password = password)).toDomain()
            localDataSource.saveSession(session)
            session
        }

    override suspend fun register(params: RegisterParams): Result<AuthSession> =
        executeAndHandleErrors {
            val session = api.register(params.toRequestDto()).toDomain()
            localDataSource.saveSession(session)
            session
        }

    override suspend fun fetchMyProfile(): Result<User> =
        executeAndHandleErrors {
            val user = api.getMyProfile().toDomain()
            localDataSource.updateUser(user)
            user
        }

    override suspend fun updateVehicle(params: UpdateVehicleParams): Result<Vehicle> =
        executeAndHandleErrors {
            val updatedVehicle = api.updateVehicle(params.toRequestDto()).toDomain()
            localDataSource.updateVehicle(updatedVehicle)
            updatedVehicle
        }

    override suspend fun updateFcmToken(fcmToken: String?): Result<Boolean> =
        executeAndHandleErrors {
            val cleanToken = fcmToken?.trim()?.takeIf { it.isNotBlank() }
            val updated = api.updateFcmToken(UpdateFcmTokenRequestDto(fcmToken = cleanToken)).updated
            if (updated) {
                localDataSource.setPushNotificationsEnabled(cleanToken != null)
            }
            updated
        }

    override fun observeSession(): Flow<AuthSession?> = localDataSource.observeSession()

    override suspend fun getSavedSession(): AuthSession? = localDataSource.getSession()

    override suspend fun logout() {
        try {
            api.updateFcmToken(UpdateFcmTokenRequestDto(fcmToken = null))
        } catch (ce: CancellationException) {
            throw ce
        } catch (_: Throwable) {
            // Best-effort remote cleanup: offline or expired token must still clear local session.
        }
        localDataSource.clearSession()
    }

    private suspend inline fun <T> executeAndHandleErrors(crossinline block: suspend () -> T): Result<T> =
        try {
            Result.success(block())
        } catch (ce: CancellationException) {
            throw ce
        } catch (t: Throwable) {
            Result.failure(errorParser.fromThrowable(t, baseUrl))
        }
}

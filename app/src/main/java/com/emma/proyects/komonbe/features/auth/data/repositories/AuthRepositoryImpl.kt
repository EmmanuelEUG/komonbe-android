package com.emma.proyects.komonbe.features.auth.data.repositories

import com.emma.proyects.komonbe.core.database.dao.BookingDao
import com.emma.proyects.komonbe.core.database.dao.RouteDao
import com.emma.proyects.komonbe.core.di.ApiBaseUrl
import com.emma.proyects.komonbe.core.network.ApiErrorParser
import com.emma.proyects.komonbe.core.network.executeApiCall
import com.emma.proyects.komonbe.features.auth.data.datasources.local.SessionLocalDataSource
import com.emma.proyects.komonbe.features.auth.data.datasources.remote.api.AuthApi
import com.emma.proyects.komonbe.features.auth.data.datasources.remote.mapper.toDomain
import com.emma.proyects.komonbe.features.auth.data.datasources.remote.mapper.toRequestDto
import com.emma.proyects.komonbe.features.auth.data.datasources.remote.models.LoginRequestDto
import com.emma.proyects.komonbe.features.auth.data.datasources.remote.models.RegisterDeviceRequestDto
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
    private val bookingDao: BookingDao,
    private val routeDao: RouteDao,
    private val errorParser: ApiErrorParser,
    @param:ApiBaseUrl private val baseUrl: String,
) : AuthRepository {

    override suspend fun login(email: String, password: String): Result<AuthSession> =
        executeApiCall(errorParser, baseUrl) {
            val session = api.login(LoginRequestDto(email = email, password = password)).toDomain()
            localDataSource.saveSession(session)
            session
        }

    override suspend fun register(params: RegisterParams): Result<AuthSession> =
        executeApiCall(errorParser, baseUrl) {
            val session = api.register(params.toRequestDto()).toDomain()
            localDataSource.saveSession(session)
            session
        }

    override suspend fun fetchMyProfile(): Result<User> =
        executeApiCall(errorParser, baseUrl) {
            val user = api.getMyProfile().toDomain()
            localDataSource.updateUser(user)
            user
        }

    override suspend fun updateVehicle(params: UpdateVehicleParams): Result<Vehicle> =
        executeApiCall(errorParser, baseUrl) {
            val updatedVehicle = api.updateVehicle(params.toRequestDto()).toDomain()
            localDataSource.updateVehicle(updatedVehicle)
            updatedVehicle
        }

    override suspend fun updateFcmToken(fcmToken: String?): Result<Boolean> =
        executeApiCall(errorParser, baseUrl) {
            val cleanToken = fcmToken?.trim()?.takeIf { it.isNotBlank() }
            val updated = api.updateFcmToken(UpdateFcmTokenRequestDto(fcmToken = cleanToken)).updated
            if (updated) {
                localDataSource.setPushNotificationsEnabled(cleanToken != null)
            }
            updated
        }

    override suspend fun registerDevice(deviceToken: String, deviceName: String): Result<Boolean> {
        val cleanToken = deviceToken.trim()
        if (cleanToken.isBlank()) return Result.success(false)
        val deviceResult = executeApiCall(errorParser, baseUrl) {
            api.registerDevice(
                RegisterDeviceRequestDto(
                    deviceToken = cleanToken,
                    platform = "ANDROID",
                    deviceName = deviceName,
                ),
            ).active
        }
        return if (deviceResult.isSuccess) {
            localDataSource.setPushNotificationsEnabled(true)
            deviceResult
        } else {
            // Backward compatibility with servers running pre-v1.1 /users/fcm-token only
            updateFcmToken(cleanToken)
        }
    }

    override fun observeSession(): Flow<AuthSession?> = localDataSource.observeSession()

    override suspend fun getSavedSession(): AuthSession? = localDataSource.getSession()

    override suspend fun logout() {
        try {
            api.unregisterDevice()
        } catch (ce: CancellationException) {
            throw ce
        } catch (_: Throwable) {
            runCatching { api.updateFcmToken(UpdateFcmTokenRequestDto(fcmToken = null)) }
        }
        clearLocalSessionOnly()
    }

    override suspend fun clearLocalSessionOnly() {
        localDataSource.clearSession()
        runCatching { bookingDao.clearAll() }
        runCatching { routeDao.clearAll() }
    }
}

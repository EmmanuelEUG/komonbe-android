package com.emma.proyects.komonbe.features.auth.data.datasources.local

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.emma.proyects.komonbe.core.network.TokenProvider
import com.emma.proyects.komonbe.features.auth.domain.entities.AuthSession
import com.emma.proyects.komonbe.features.auth.domain.entities.User
import com.emma.proyects.komonbe.features.auth.domain.entities.UserRole
import com.emma.proyects.komonbe.features.auth.domain.entities.Vehicle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SessionLocalDataSource @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) : TokenProvider {

    @Volatile
    private var cachedToken: String? = null

    override fun currentToken(): String? = cachedToken

    fun observeSession(): Flow<AuthSession?> = dataStore.data.map { prefs ->
        val session = prefs.toAuthSession()
        cachedToken = session?.accessToken
        session
    }

    suspend fun getSession(): AuthSession? = observeSession().firstOrNull()

    suspend fun saveSession(session: AuthSession) {
        cachedToken = session.accessToken
        dataStore.edit { prefs ->
            prefs[KEY_ACCESS_TOKEN] = session.accessToken
            prefs[KEY_EXPIRES_IN] = session.expiresInSeconds
            prefs[KEY_PUSH_ENABLED] = session.pushNotificationsEnabled
            writeUserFields(prefs, session.user)
        }
    }

    suspend fun updateUser(user: User) {
        dataStore.edit { prefs ->
            writeUserFields(prefs, user)
        }
    }

    suspend fun updateVehicle(vehicle: Vehicle) {
        dataStore.edit { prefs ->
            writeVehicleFields(prefs, vehicle)
        }
    }

    suspend fun setPushNotificationsEnabled(enabled: Boolean) {
        dataStore.edit { prefs ->
            prefs[KEY_PUSH_ENABLED] = enabled
        }
    }

    suspend fun clearSession() {
        cachedToken = null
        dataStore.edit { it.clear() }
    }

    private fun writeUserFields(prefs: MutablePreferences, user: User) {
        prefs[KEY_USER_ID] = user.id
        prefs[KEY_FULL_NAME] = user.fullName
        prefs[KEY_EMAIL] = user.email
        prefs[KEY_ROLE] = user.role.name
        prefs[KEY_TRIPS_DRIVER] = user.totalTripsAsDriver
        prefs[KEY_TRIPS_PASSENGER] = user.totalTripsAsPassenger
        writeVehicleFields(prefs, user.vehicle)
    }

    private fun writeVehicleFields(prefs: MutablePreferences, vehicle: Vehicle?) {
        if (vehicle != null) {
            prefs[KEY_VEHICLE_ID] = vehicle.id
            prefs[KEY_VEHICLE_BRAND] = vehicle.brand
            prefs[KEY_VEHICLE_MODEL] = vehicle.model
            prefs[KEY_VEHICLE_PLATES] = vehicle.plates
            prefs[KEY_VEHICLE_CAPACITY] = vehicle.passengerCapacity
        } else {
            prefs.remove(KEY_VEHICLE_ID)
            prefs.remove(KEY_VEHICLE_BRAND)
            prefs.remove(KEY_VEHICLE_MODEL)
            prefs.remove(KEY_VEHICLE_PLATES)
            prefs.remove(KEY_VEHICLE_CAPACITY)
        }
    }

    private fun Preferences.toAuthSession(): AuthSession? {
        val token = this[KEY_ACCESS_TOKEN]?.takeIf { it.isNotBlank() } ?: return null
        val userId = this[KEY_USER_ID] ?: return null
        val fullName = this[KEY_FULL_NAME] ?: return null
        val email = this[KEY_EMAIL] ?: return null
        val roleName = this[KEY_ROLE] ?: return null
        val role = if (roleName == UserRole.DRIVER.name) UserRole.DRIVER else UserRole.PASSENGER

        val brand = this[KEY_VEHICLE_BRAND]
        val model = this[KEY_VEHICLE_MODEL]
        val plates = this[KEY_VEHICLE_PLATES]
        val capacity = this[KEY_VEHICLE_CAPACITY]
        val vehicle = if (brand != null && model != null && plates != null && capacity != null) {
            Vehicle(
                id = this[KEY_VEHICLE_ID] ?: 0,
                brand = brand,
                model = model,
                plates = plates,
                passengerCapacity = capacity,
            )
        } else {
            null
        }

        return AuthSession(
            accessToken = token,
            expiresInSeconds = this[KEY_EXPIRES_IN] ?: 0L,
            user = User(
                id = userId,
                fullName = fullName,
                email = email,
                role = role,
                vehicle = vehicle,
                totalTripsAsDriver = this[KEY_TRIPS_DRIVER] ?: 0,
                totalTripsAsPassenger = this[KEY_TRIPS_PASSENGER] ?: 0,
            ),
            pushNotificationsEnabled = this[KEY_PUSH_ENABLED] ?: true,
        )
    }

    private companion object {
        val KEY_ACCESS_TOKEN = stringPreferencesKey("access_token")
        val KEY_EXPIRES_IN = longPreferencesKey("expires_in_seconds")
        val KEY_USER_ID = intPreferencesKey("user_id")
        val KEY_FULL_NAME = stringPreferencesKey("full_name")
        val KEY_EMAIL = stringPreferencesKey("email")
        val KEY_ROLE = stringPreferencesKey("role")
        val KEY_VEHICLE_ID = intPreferencesKey("vehicle_id")
        val KEY_VEHICLE_BRAND = stringPreferencesKey("vehicle_brand")
        val KEY_VEHICLE_MODEL = stringPreferencesKey("vehicle_model")
        val KEY_VEHICLE_PLATES = stringPreferencesKey("vehicle_plates")
        val KEY_VEHICLE_CAPACITY = intPreferencesKey("vehicle_capacity")
        val KEY_TRIPS_DRIVER = intPreferencesKey("trips_as_driver")
        val KEY_TRIPS_PASSENGER = intPreferencesKey("trips_as_passenger")
        val KEY_PUSH_ENABLED = booleanPreferencesKey("push_notifications_enabled")
    }
}

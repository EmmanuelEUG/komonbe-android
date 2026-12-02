package com.emma.proyects.komonbe.features.auth.presentation.screens

import com.emma.proyects.komonbe.features.auth.domain.entities.User

data class ProfileUIState(
    val user: User? = null,
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val isServerVerified: Boolean = false,
    val pushNotificationsEnabled: Boolean = true,
    val isUpdatingPush: Boolean = false,
    val isEditVehicleSheetOpen: Boolean = false,
    val editBrand: String = "",
    val editModel: String = "",
    val editPlates: String = "",
    val editPassengerCapacity: Int = 4,
    val isSavingVehicle: Boolean = false,
    val vehicleFieldErrors: Map<String, String> = emptyMap(),
    val vehicleSaveError: String? = null,
    val statusMessage: String? = null,
    val error: String? = null,
    val isLoggedOut: Boolean = false,
) {
    val totalTrips: Int
        get() = (user?.totalTripsAsDriver ?: 0) + (user?.totalTripsAsPassenger ?: 0)
}

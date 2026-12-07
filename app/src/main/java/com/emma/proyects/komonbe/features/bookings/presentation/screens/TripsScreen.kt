package com.emma.proyects.komonbe.features.bookings.presentation.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.emma.proyects.komonbe.features.auth.domain.entities.UserRole
import com.emma.proyects.komonbe.features.routes.presentation.viewmodels.ExploreViewModel
import com.emma.proyects.komonbe.ui.theme.IndigoMaya

/**
 * Role-aware container for the "Mis Viajes" tab routing passengers to [PassengerActiveTripScreen]
 * and drivers to [DriverTripsScreen].
 */
@Composable
fun TripsScreen(
    onOpenCheckoutQr: (Int) -> Unit,
    onNavigateToExplore: () -> Unit,
    modifier: Modifier = Modifier,
    onNavigateToHistory: () -> Unit = {},
    exploreViewModel: ExploreViewModel = hiltViewModel(),
) {
    val role by exploreViewModel.userRole.collectAsStateWithLifecycle()

    when (role) {
        UserRole.PASSENGER -> PassengerActiveTripScreen(
            onNavigateToExplore = onNavigateToExplore,
            onNavigateToHistory = onNavigateToHistory,
            modifier = modifier,
        )
        UserRole.DRIVER -> DriverTripsScreen(
            onOpenCheckoutQr = onOpenCheckoutQr,
            onNavigateToExplore = onNavigateToExplore,
            onNavigateToHistory = onNavigateToHistory,
            modifier = modifier,
        )
        null -> Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            CircularProgressIndicator(color = IndigoMaya)
        }
    }
}

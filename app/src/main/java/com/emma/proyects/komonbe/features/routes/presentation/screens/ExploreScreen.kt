package com.emma.proyects.komonbe.features.routes.presentation.screens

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
import com.emma.proyects.komonbe.features.auth.presentation.screens.PendingProgressScreen
import com.emma.proyects.komonbe.features.auth.presentation.screens.PendingSection
import com.emma.proyects.komonbe.features.routes.presentation.viewmodels.ExploreViewModel
import com.emma.proyects.komonbe.ui.theme.IndigoMaya

@Composable
fun ExploreScreen(
    onNavigateToProfile: () -> Unit,
    onLoggedOut: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ExploreViewModel = hiltViewModel(),
) {
    val role by viewModel.userRole.collectAsStateWithLifecycle()

    when (role) {
        UserRole.PASSENGER -> PassengerMapScreen(
            onNavigateToProfile = onNavigateToProfile,
            modifier = modifier,
        )
        UserRole.DRIVER -> PendingProgressScreen(
            section = PendingSection.EXPLORE,
            onNavigateToProfile = onNavigateToProfile,
            onLoggedOut = onLoggedOut,
        )
        null -> Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            CircularProgressIndicator(color = IndigoMaya)
        }
    }
}

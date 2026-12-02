package com.emma.proyects.komonbe.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.emma.proyects.komonbe.features.auth.presentation.screens.LoginScreen
import com.emma.proyects.komonbe.features.auth.presentation.screens.PendingProgressScreen
import com.emma.proyects.komonbe.features.auth.presentation.screens.PendingSection
import com.emma.proyects.komonbe.features.auth.presentation.screens.ProfileScreen
import com.emma.proyects.komonbe.features.auth.presentation.screens.RegisterScreen
import com.emma.proyects.komonbe.features.auth.presentation.screens.SplashScreen
import com.emma.proyects.komonbe.features.routes.presentation.screens.ExploreScreen

@Composable
fun AppNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    startDestination: String = Screen.Splash.route,
) {
    val navigateToProfileTab: () -> Unit = {
        navController.navigate(Screen.Profile.route) {
            popUpTo(Screen.Explore.route) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val navigateToLoginReset: () -> Unit = {
        navController.navigate(Screen.Login.route) {
            popUpTo(navController.graph.id) { inclusive = true }
            launchSingleTop = true
        }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier,
    ) {
        composable(Screen.Splash.route) {
            SplashScreen(
                onNavigateToLogin = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                },
                onNavigateToHome = {
                    navController.navigate(Screen.Explore.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                },
            )
        }

        composable(Screen.Login.route) {
            LoginScreen(
                onNavigateToRegister = {
                    navController.navigate(Screen.Register.route)
                },
                onLoginSuccess = {
                    navController.navigate(Screen.Explore.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
            )
        }

        composable(Screen.Register.route) {
            RegisterScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onRegisterSuccess = {
                    navController.navigate(Screen.Explore.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
            )
        }

        composable(Screen.Explore.route) {
            ExploreScreen(
                onNavigateToProfile = navigateToProfileTab,
                onLoggedOut = navigateToLoginReset,
            )
        }

        composable(Screen.Trips.route) {
            PendingProgressScreen(
                section = PendingSection.TRIPS,
                onNavigateToProfile = navigateToProfileTab,
                onLoggedOut = navigateToLoginReset,
            )
        }

        composable(Screen.Profile.route) {
            ProfileScreen(
                onLoggedOut = navigateToLoginReset,
            )
        }
    }
}

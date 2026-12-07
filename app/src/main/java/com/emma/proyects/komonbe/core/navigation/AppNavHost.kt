package com.emma.proyects.komonbe.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.emma.proyects.komonbe.features.auth.presentation.screens.LoginScreen
import com.emma.proyects.komonbe.features.auth.presentation.screens.ProfileScreen
import com.emma.proyects.komonbe.features.auth.presentation.screens.RegisterScreen
import com.emma.proyects.komonbe.features.auth.presentation.screens.SplashScreen
import com.emma.proyects.komonbe.features.bookings.presentation.screens.DriverCheckoutQrScreen
import com.emma.proyects.komonbe.features.bookings.presentation.screens.TripHistoryScreen
import com.emma.proyects.komonbe.features.bookings.presentation.screens.TripsScreen
import com.emma.proyects.komonbe.features.contact.presentation.screens.ContactScreen
import com.emma.proyects.komonbe.features.routes.presentation.screens.ExploreScreen

@Composable
fun AppNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    startDestination: String = Screen.Splash.route,
) {
    val navigateToTab: (String) -> Unit = { targetRoute ->
        navController.navigate(targetRoute) {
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
                onNavigateToContact = {
                    navController.navigate(Screen.Contact.route)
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
                onNavigateToTrips = { navigateToTab(Screen.Trips.route) },
                onNavigateToProfile = { navigateToTab(Screen.Profile.route) },
            )
        }

        composable(Screen.Trips.route) {
            TripsScreen(
                onOpenCheckoutQr = { bookingId ->
                    navController.navigate(Screen.DriverQr.createRoute(bookingId))
                },
                onNavigateToExplore = { navigateToTab(Screen.Explore.route) },
                onNavigateToHistory = {
                    navController.navigate(Screen.TripHistory.route)
                },
            )
        }

        composable(
            route = Screen.DriverQr.route,
            arguments = listOf(navArgument("bookingId") { type = NavType.IntType }),
        ) {
            DriverCheckoutQrScreen(
                onNavigateBack = { navController.popBackStack() },
            )
        }

        composable(Screen.TripHistory.route) {
            TripHistoryScreen(
                onNavigateBack = { navController.popBackStack() },
            )
        }

        composable(Screen.Profile.route) {
            ProfileScreen(
                onLoggedOut = navigateToLoginReset,
                onNavigateToTrips = { navigateToTab(Screen.Trips.route) },
                onNavigateToTripHistory = {
                    navController.navigate(Screen.TripHistory.route)
                },
                onNavigateToContact = { navController.navigate(Screen.Contact.route) },
            )
        }

        composable(Screen.Contact.route) {
            ContactScreen(
                onNavigateBack = { navController.popBackStack() },
            )
        }
    }
}

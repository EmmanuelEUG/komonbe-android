package com.emma.proyects.komonbe.core.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ConfirmationNumber
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(
    val route: String,
    val title: String,
    val icon: ImageVector? = null,
) {
    data object Splash : Screen(
        route = "splash",
        title = "Inicio",
    )

    data object Login : Screen(
        route = "login",
        title = "Iniciar sesión",
    )

    data object Register : Screen(
        route = "register",
        title = "Crear cuenta",
    )

    data object Explore : Screen(
        route = "explore",
        title = "Explorar",
        icon = Icons.Outlined.Search,
    )

    data object Trips : Screen(
        route = "trips",
        title = "Mis Viajes",
        icon = Icons.Outlined.ConfirmationNumber,
    )

    data object Profile : Screen(
        route = "profile",
        title = "Mi Cuenta",
        icon = Icons.Outlined.Person,
    )

    data object Contact : Screen(
        route = "contact",
        title = "Contáctame",
    )

    data object DriverQr : Screen(
        route = "driver_qr/{bookingId}",
        title = "Cobro CoDi",
    ) {
        fun createRoute(bookingId: Int): String = "driver_qr/$bookingId"
    }

    data object TripHistory : Screen(
        route = "trip_history",
        title = "Historial de viajes",
    )

    companion object {
        val bottomNavItems: List<Screen> = listOf(Explore, Trips, Profile)
        val bottomNavRoutes: Set<String> = bottomNavItems.mapTo(mutableSetOf()) { it.route }
    }
}

package com.emma.proyects.komonbe.core.navigation

sealed class Screen(
    val route: String,
    val title: String,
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

    data object PendingProgress : Screen(
        route = "pending_progress",
        title = "Avance MVP",
    )
}

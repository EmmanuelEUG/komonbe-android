package com.emma.proyects.komonbe.core.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController

@Composable
fun MainAppScreen() {
    val navController = rememberNavController()
    AppNavHost(
        navController = navController,
        modifier = Modifier.fillMaxSize(),
    )
}

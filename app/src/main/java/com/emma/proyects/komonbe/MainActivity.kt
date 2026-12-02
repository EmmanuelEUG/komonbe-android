package com.emma.proyects.komonbe

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.emma.proyects.komonbe.core.navigation.MainAppScreen
import com.emma.proyects.komonbe.ui.theme.KomonBeTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KomonBeTheme {
                MainAppScreen()
            }
        }
    }
}

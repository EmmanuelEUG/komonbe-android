package com.emma.proyects.komonbe.core.navigation

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.emma.proyects.komonbe.core.permissions.HardwarePermissionStatus
import com.emma.proyects.komonbe.core.permissions.PermissionRationaleOrSettingsDialog
import com.emma.proyects.komonbe.core.permissions.evaluatePermissionStatus
import com.emma.proyects.komonbe.core.permissions.openAppPermissionSettings

data class PushDeepLink(
    val eventType: String,
    val routeId: Int? = null,
    val bookingId: Int? = null,
)

@Composable
fun MainAppScreen(
    pendingDeepLink: PushDeepLink? = null,
    onConsumeDeepLink: () -> Unit = {},
    viewModel: MainAppViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val showBottomBar = currentRoute in Screen.bottomNavRoutes
    val hasActiveSession by viewModel.hasActiveSession.collectAsStateWithLifecycle()
    var askedPushPermission by rememberSaveable { mutableStateOf(false) }
    var showPushDialog by rememberSaveable { mutableStateOf(false) }
    var pushStatus by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                evaluatePermissionStatus(context, Manifest.permission.POST_NOTIFICATIONS, askedPushPermission)
            } else {
                HardwarePermissionStatus.GRANTED
            },
        )
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (!granted && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pushStatus = evaluatePermissionStatus(context, Manifest.permission.POST_NOTIFICATIONS, true)
            showPushDialog = true
        }
    }

    LifecycleResumeEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pushStatus = evaluatePermissionStatus(context, Manifest.permission.POST_NOTIFICATIONS, askedPushPermission)
            if (pushStatus == HardwarePermissionStatus.GRANTED) {
                showPushDialog = false
            }
        }
        onPauseOrDispose { }
    }

    LaunchedEffect(hasActiveSession, askedPushPermission) {
        if (
            hasActiveSession &&
            !askedPushPermission &&
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
        ) {
            pushStatus = evaluatePermissionStatus(context, Manifest.permission.POST_NOTIFICATIONS, false)
            askedPushPermission = true
            if (pushStatus != HardwarePermissionStatus.GRANTED) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.notifications.collect { event ->
            val summary = if (event.body.isNotBlank()) {
                "${event.title}: ${event.body}"
            } else {
                event.title
            }
            snackbarHostState.showSnackbar(message = summary)
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.sessionExpiredNavEvents.collect {
            navController.navigate(Screen.Login.route) {
                popUpTo(navController.graph.id) { inclusive = true }
                launchSingleTop = true
            }
            snackbarHostState.showSnackbar("Tu sesión expiró. Inicia sesión nuevamente.")
        }
    }

    LaunchedEffect(pendingDeepLink, hasActiveSession) {
        val link = pendingDeepLink ?: return@LaunchedEffect
        if (!hasActiveSession) return@LaunchedEffect
        val target = when {
            link.eventType.equals("PAYMENT_RECEIVED_DRIVER", ignoreCase = true) && link.bookingId != null ->
                Screen.DriverQr.createRoute(link.bookingId)
            else -> Screen.Trips.route
        }
        navController.navigate(target) {
            launchSingleTop = true
        }
        onConsumeDeepLink()
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = {
            if (showBottomBar) {
                SnackbarHost(hostState = snackbarHostState)
            }
        },
        bottomBar = {
            if (showBottomBar) {
                AppBottomNavigationBar(navController = navController)
            }
        },
    ) { innerPadding ->
        AppNavHost(
            navController = navController,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        )
    }

    if (showPushDialog && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        PermissionRationaleOrSettingsDialog(
            title = "Notificaciones de viaje",
            rationaleMessage = "Permite las notificaciones para enterarte al instante cuando reserven tu ruta, inicie el viaje o llegue un pago CoDi.",
            permanentlyDeniedMessage = "Desactivaste las notificaciones permanentemente. Actívalas en Ajustes para recibir alertas en tiempo real.",
            isPermanentlyDenied = pushStatus == HardwarePermissionStatus.PERMANENTLY_DENIED,
            onRetryPermission = {
                showPushDialog = false
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            },
            onOpenSettings = {
                showPushDialog = false
                context.openAppPermissionSettings()
            },
            onDismiss = { showPushDialog = false },
        )
    }
}

package com.emma.proyects.komonbe.core.permissions

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LifecycleResumeEffect

/**
 * Runtime permission state handling first request, temporary rejection (rationale),
 * and permanent denial requiring redirect to Android app settings.
 */
enum class HardwarePermissionStatus {
    GRANTED,
    SHOULD_SHOW_RATIONALE,
    PERMANENTLY_DENIED,
    NOT_REQUESTED,
}

fun Context.findActivity(): Activity? {
    var current: Context = this
    while (current is ContextWrapper) {
        if (current is Activity) return current
        current = current.baseContext
    }
    return null
}

fun evaluatePermissionStatus(
    context: Context,
    permission: String,
    hasRequestedBefore: Boolean,
): HardwarePermissionStatus {
    val granted = ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
    if (granted) return HardwarePermissionStatus.GRANTED

    val activity = context.findActivity()
    val showRationale = activity?.let {
        ActivityCompat.shouldShowRequestPermissionRationale(it, permission)
    } ?: false

    return when {
        showRationale -> HardwarePermissionStatus.SHOULD_SHOW_RATIONALE
        hasRequestedBefore -> HardwarePermissionStatus.PERMANENTLY_DENIED
        else -> HardwarePermissionStatus.NOT_REQUESTED
    }
}

fun Context.openAppPermissionSettings() {
    val intent = Intent(
        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
        Uri.fromParts("package", packageName, null),
    ).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    startActivity(intent)
}

@Composable
fun PermissionRationaleOrSettingsDialog(
    title: String,
    rationaleMessage: String,
    permanentlyDeniedMessage: String,
    isPermanentlyDenied: Boolean,
    onRetryPermission: () -> Unit,
    onOpenSettings: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Text(
                text = if (isPermanentlyDenied) permanentlyDeniedMessage else rationaleMessage,
            )
        },
        confirmButton = {
            if (isPermanentlyDenied) {
                TextButton(onClick = onOpenSettings) {
                    Text("Abrir Ajustes")
                }
            } else {
                TextButton(onClick = onRetryPermission) {
                    Text("Permitir acceso")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Ahora no")
            }
        },
    )
}

@Composable
fun rememberLocationPermissionRequester(
    autoRequestOnEnter: Boolean = false,
    onPermissionGranted: () -> Unit,
): () -> Unit {
    val context = LocalContext.current
    val latestOnGranted by rememberUpdatedState(onPermissionGranted)
    var hasRequested by rememberSaveable { mutableStateOf(false) }

    fun currentLocationGranted(): Boolean {
        val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }

    var status by remember {
        mutableStateOf(
            if (currentLocationGranted()) HardwarePermissionStatus.GRANTED
            else evaluatePermissionStatus(context, Manifest.permission.ACCESS_FINE_LOCATION, hasRequested),
        )
    }
    var showDialog by rememberSaveable { mutableStateOf(false) }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) { results ->
        hasRequested = true
        val granted = results[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            results[Manifest.permission.ACCESS_COARSE_LOCATION] == true ||
            currentLocationGranted()
        status = if (granted) {
            HardwarePermissionStatus.GRANTED
        } else {
            evaluatePermissionStatus(context, Manifest.permission.ACCESS_FINE_LOCATION, true)
        }
        if (granted) {
            showDialog = false
            latestOnGranted()
        } else {
            showDialog = true
        }
    }

    LaunchedEffect(autoRequestOnEnter) {
        if (!autoRequestOnEnter) return@LaunchedEffect
        if (currentLocationGranted()) {
            status = HardwarePermissionStatus.GRANTED
            latestOnGranted()
        } else if (!hasRequested) {
            val evaluated = evaluatePermissionStatus(context, Manifest.permission.ACCESS_FINE_LOCATION, false)
            status = evaluated
            if (evaluated == HardwarePermissionStatus.NOT_REQUESTED) {
                launcher.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION,
                    ),
                )
            } else {
                showDialog = true
            }
        }
    }

    LifecycleResumeEffect(Unit) {
        val previous = status
        status = if (currentLocationGranted()) {
            HardwarePermissionStatus.GRANTED
        } else {
            evaluatePermissionStatus(context, Manifest.permission.ACCESS_FINE_LOCATION, hasRequested)
        }
        if (previous != HardwarePermissionStatus.GRANTED && status == HardwarePermissionStatus.GRANTED) {
            showDialog = false
            latestOnGranted()
        }
        onPauseOrDispose { }
    }

    if (showDialog) {
        PermissionRationaleOrSettingsDialog(
            title = "Permiso de ubicación (GPS)",
            rationaleMessage = "KomonBe utiliza tu ubicación actual como punto de origen en el mapa y para transmitir ubicación en tiempo real durante el viaje.",
            permanentlyDeniedMessage = "Desactivaste el permiso de ubicación permanentemente. Abre Ajustes para activar la ubicación del dispositivo.",
            isPermanentlyDenied = status == HardwarePermissionStatus.PERMANENTLY_DENIED,
            onRetryPermission = {
                showDialog = false
                launcher.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION,
                    ),
                )
            },
            onOpenSettings = {
                showDialog = false
                context.openAppPermissionSettings()
            },
            onDismiss = { showDialog = false },
        )
    }

    return remember(launcher) {
        {
            val current = if (currentLocationGranted()) {
                HardwarePermissionStatus.GRANTED
            } else {
                evaluatePermissionStatus(context, Manifest.permission.ACCESS_FINE_LOCATION, hasRequested)
            }
            status = current
            when (current) {
                HardwarePermissionStatus.GRANTED -> latestOnGranted()
                HardwarePermissionStatus.SHOULD_SHOW_RATIONALE,
                HardwarePermissionStatus.PERMANENTLY_DENIED -> showDialog = true
                HardwarePermissionStatus.NOT_REQUESTED -> launcher.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION,
                    ),
                )
            }
        }
    }
}

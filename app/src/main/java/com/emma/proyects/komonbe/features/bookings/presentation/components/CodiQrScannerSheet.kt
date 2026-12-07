package com.emma.proyects.komonbe.features.bookings.presentation.components

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.emma.proyects.komonbe.core.hardware.qrscanner.domain.model.ScannedCodiQr
import com.emma.proyects.komonbe.core.permissions.HardwarePermissionStatus
import com.emma.proyects.komonbe.core.permissions.PermissionRationaleOrSettingsDialog
import com.emma.proyects.komonbe.core.permissions.evaluatePermissionStatus
import com.emma.proyects.komonbe.core.permissions.openAppPermissionSettings
import com.emma.proyects.komonbe.features.auth.presentation.components.InlineErrorBanner
import com.emma.proyects.komonbe.ui.theme.HighlandMist
import com.emma.proyects.komonbe.ui.theme.IndigoMaya
import com.emma.proyects.komonbe.ui.theme.LightThreadOutline
import com.emma.proyects.komonbe.ui.theme.MountainSlate
import com.emma.proyects.komonbe.ui.theme.ObsidianInk
import com.emma.proyects.komonbe.ui.theme.QuetzalTurquoise
import com.emma.proyects.komonbe.ui.theme.SurfaceCard
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Interactive CameraX + ZXing QR CoDi Scanner sheet for passengers paying at boarding time.
 * Enforces runtime CAMERA permission with rationale/settings redirect and releases the camera on exit.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CodiQrScannerSheet(
    expectedAmountMxn: Double,
    hasCameraHardware: Boolean,
    isPaying: Boolean,
    error: String?,
    onDecodeCameraFrame: (ByteArray, Int, Int) -> ScannedCodiQr?,
    onSubmitScannedPayload: (String) -> Unit,
    onDismiss: () -> Unit,
    title: String = "Escanear QR CoDi del conductor",
    amountSummaryPrefix: String = "Total a liquidar",
    permissionBlockedMessage: String = "Permiso de cámara bloqueado. Habilítalo en Ajustes para escanear el QR CoDi del conductor.",
    permissionPromptMessage: String = "Autoriza la cámara para escanear el código QR CoDi en el celular del conductor.",
    processingMessage: String = "Procesando pago CoDi...",
    manualPlaceholder: String = "Referencia KMB-... o URL QR",
    manualActionLabel: String = "Pagar",
    rationaleMessage: String = "KomonBe utiliza la cámara únicamente mientras escaneas el código QR CoDi y la libera al cerrar esta pantalla.",
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var hasRequestedCamera by rememberSaveable { mutableStateOf(false) }
    var permissionStatus by remember {
        mutableStateOf(evaluatePermissionStatus(context, Manifest.permission.CAMERA, hasRequestedCamera))
    }
    var showPermissionDialog by rememberSaveable { mutableStateOf(false) }
    var manualReference by rememberSaveable { mutableStateOf("") }
    var showManualEntry by rememberSaveable { mutableStateOf(!hasCameraHardware) }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        hasRequestedCamera = true
        permissionStatus = evaluatePermissionStatus(context, Manifest.permission.CAMERA, hasRequestedCamera)
        if (!granted) {
            showPermissionDialog = true
        }
    }

    LifecycleResumeEffect(Unit) {
        permissionStatus = evaluatePermissionStatus(context, Manifest.permission.CAMERA, hasRequestedCamera)
        if (permissionStatus == HardwarePermissionStatus.GRANTED) {
            showPermissionDialog = false
        }
        onPauseOrDispose { }
    }

    ModalBottomSheet(
        onDismissRequest = { if (!isPaying) onDismiss() },
        sheetState = sheetState,
        containerColor = SurfaceCard,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Outlined.QrCodeScanner,
                    contentDescription = null,
                    tint = IndigoMaya,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = ObsidianInk,
                    )
                    Text(
                        text = "$amountSummaryPrefix: ${"$"}${String.format(java.util.Locale.US, "%.2f", expectedAmountMxn)} MXN • 0% comisión",
                        style = MaterialTheme.typography.bodySmall,
                        color = MountainSlate,
                    )
                }
                IconButton(onClick = { if (!isPaying) onDismiss() }) {
                    Icon(Icons.Outlined.Close, contentDescription = "Cerrar escáner")
                }
            }

            if (hasCameraHardware && permissionStatus == HardwarePermissionStatus.GRANTED) {
                CameraQrPreviewBox(
                    isPaused = isPaying,
                    onDecodeCameraFrame = onDecodeCameraFrame,
                    onQrDetected = { scanned -> onSubmitScannedPayload(scanned.rawPayload) },
                )
            } else if (hasCameraHardware) {
                Surface(
                    color = HighlandMist,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, LightThreadOutline),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CameraAlt,
                            contentDescription = null,
                            tint = IndigoMaya,
                            modifier = Modifier.size(36.dp),
                        )
                        Text(
                            text = if (permissionStatus == HardwarePermissionStatus.PERMANENTLY_DENIED) {
                                permissionBlockedMessage
                            } else {
                                permissionPromptMessage
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = ObsidianInk,
                            textAlign = TextAlign.Center,
                        )
                        Button(
                            onClick = {
                                if (permissionStatus == HardwarePermissionStatus.PERMANENTLY_DENIED) {
                                    context.openAppPermissionSettings()
                                } else {
                                    cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = IndigoMaya),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Text(
                                text = if (permissionStatus == HardwarePermissionStatus.PERMANENTLY_DENIED) {
                                    "Abrir Ajustes"
                                } else {
                                    "Activar cámara QR"
                                },
                                color = Color.White,
                            )
                        }
                    }
                }
            }

            if (isPaying) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = QuetzalTurquoise, strokeWidth = 2.dp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(processingMessage, color = QuetzalTurquoise, fontWeight = FontWeight.SemiBold)
                }
            }

            error?.let { InlineErrorBanner(message = it) }

            TextButton(
                onClick = { showManualEntry = !showManualEntry },
                modifier = Modifier.align(Alignment.CenterHorizontally),
            ) {
                Text(
                    text = if (showManualEntry) "Ocultar ingreso manual" else "¿Sin cámara? Ingresar código CoDi manual",
                    color = IndigoMaya,
                )
            }

            if (showManualEntry) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedTextField(
                        value = manualReference,
                        onValueChange = { manualReference = it },
                        placeholder = { Text(manualPlaceholder) },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                    )
                    OutlinedButton(
                        onClick = { onSubmitScannedPayload(manualReference) },
                        enabled = !isPaying && manualReference.isNotBlank(),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Text(manualActionLabel, color = QuetzalTurquoise, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
        }
    }

    if (showPermissionDialog) {
        PermissionRationaleOrSettingsDialog(
            title = "Permiso de cámara requerido",
            rationaleMessage = rationaleMessage,
            permanentlyDeniedMessage = "Desactivaste el permiso de cámara de forma permanente. Ábrelo en Ajustes para escanear códigos QR CoDi.",
            isPermanentlyDenied = permissionStatus == HardwarePermissionStatus.PERMANENTLY_DENIED,
            onRetryPermission = {
                showPermissionDialog = false
                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
            },
            onOpenSettings = {
                showPermissionDialog = false
                context.openAppPermissionSettings()
            },
            onDismiss = { showPermissionDialog = false },
        )
    }
}

@Composable
private fun CameraQrPreviewBox(
    isPaused: Boolean,
    onDecodeCameraFrame: (ByteArray, Int, Int) -> ScannedCodiQr?,
    onQrDetected: (ScannedCodiQr) -> Unit,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val latestOnDecode by rememberUpdatedState(onDecodeCameraFrame)
    val latestOnDetected by rememberUpdatedState(onQrDetected)
    val latestIsPaused by rememberUpdatedState(isPaused)
    val deliveredOnce = remember { AtomicBoolean(false) }
    val analyzerExecutor = remember { Executors.newSingleThreadExecutor() }
    var cameraProviderRef by remember { mutableStateOf<ProcessCameraProvider?>(null) }

    val previewView = remember(context) {
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
    }

    DisposableEffect(lifecycleOwner, previewView) {
        val mainExecutor = ContextCompat.getMainExecutor(context)
        val future = ProcessCameraProvider.getInstance(context)
        val listener = Runnable {
            val provider = runCatching { future.get() }.getOrNull() ?: return@Runnable
            cameraProviderRef = provider

            val preview = Preview.Builder().build().also {
                it.surfaceProvider = previewView.surfaceProvider
            }

            val analysis = ImageAnalysis.Builder()
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .build()

            analysis.setAnalyzer(analyzerExecutor) { imageProxy ->
                try {
                    if (!latestIsPaused && !deliveredOnce.get()) {
                        val yPlane = imageProxy.planes[0]
                        val buffer = yPlane.buffer
                        val w = imageProxy.width
                        val h = imageProxy.height
                        val rowStride = yPlane.rowStride
                        val yuvBytes = ByteArray(w * h)
                        if (rowStride == w) {
                            if (buffer.remaining() >= yuvBytes.size) {
                                buffer.get(yuvBytes, 0, yuvBytes.size)
                            }
                        } else {
                            val rowBuf = ByteArray(rowStride)
                            for (row in 0 until h) {
                                val remaining = buffer.remaining()
                                if (remaining < w) break
                                val toRead = minOf(rowStride, remaining)
                                buffer.get(rowBuf, 0, toRead)
                                System.arraycopy(rowBuf, 0, yuvBytes, row * w, w)
                            }
                        }
                        val decoded = latestOnDecode(yuvBytes, w, h)
                        if (decoded != null && deliveredOnce.compareAndSet(false, true)) {
                            mainExecutor.execute { latestOnDetected(decoded) }
                        }
                    }
                } finally {
                    imageProxy.close()
                }
            }

            runCatching {
                provider.unbindAll()
                provider.bindToLifecycle(
                    lifecycleOwner,
                    CameraSelector.DEFAULT_BACK_CAMERA,
                    preview,
                    analysis,
                )
            }
        }
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            future.addListener(listener, mainExecutor)
        }

        onDispose {
            runCatching { cameraProviderRef?.unbindAll() }
            runCatching { analyzerExecutor.shutdown() }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(230.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color.Black),
        contentAlignment = Alignment.Center,
    ) {
        AndroidView(
            factory = { previewView },
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .size(160.dp)
                .border(2.5.dp, QuetzalTurquoise, RoundedCornerShape(14.dp)),
        )
    }
}

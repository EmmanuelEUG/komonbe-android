package com.emma.proyects.komonbe.features.bookings.presentation.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.ConfirmationNumber
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.BottomSheetScaffold
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberStandardBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.emma.proyects.komonbe.features.auth.domain.entities.computeInitials
import com.emma.proyects.komonbe.features.auth.presentation.components.InlineErrorBanner
import com.emma.proyects.komonbe.features.auth.presentation.components.KomonBePrimaryButton
import com.emma.proyects.komonbe.features.auth.presentation.components.KomonBeSuccessBanner
import com.emma.proyects.komonbe.features.auth.presentation.components.TzotzilGrecaBorder
import com.emma.proyects.komonbe.features.auth.presentation.components.TzotzilPatternBackground
import com.emma.proyects.komonbe.features.auth.presentation.components.TzotzilPatternStyle
import com.emma.proyects.komonbe.features.bookings.domain.entities.Booking
import com.emma.proyects.komonbe.features.bookings.domain.entities.BookingStatus
import com.emma.proyects.komonbe.features.bookings.domain.entities.CodiOrder
import com.emma.proyects.komonbe.features.bookings.presentation.components.CodiQrScannerSheet
import com.emma.proyects.komonbe.features.bookings.presentation.utils.QrBitmapRenderer
import com.emma.proyects.komonbe.features.bookings.presentation.viewmodels.PassengerTripsViewModel
import com.emma.proyects.komonbe.features.routes.domain.entities.LatLngPoint
import com.emma.proyects.komonbe.features.routes.domain.entities.RouteStatus
import com.emma.proyects.komonbe.features.routes.domain.utils.RouteFormatters
import com.emma.proyects.komonbe.features.routes.presentation.components.KomonBeMapView
import com.emma.proyects.komonbe.ui.theme.AlertRed
import com.emma.proyects.komonbe.ui.theme.HighlandMist
import com.emma.proyects.komonbe.ui.theme.IndigoMaya
import com.emma.proyects.komonbe.ui.theme.IndigoMayaLight
import com.emma.proyects.komonbe.ui.theme.JadeLight
import com.emma.proyects.komonbe.ui.theme.KomonBeTheme
import com.emma.proyects.komonbe.ui.theme.LightThreadOutline
import com.emma.proyects.komonbe.ui.theme.MountainSlate
import com.emma.proyects.komonbe.ui.theme.ObsidianInk
import com.emma.proyects.komonbe.ui.theme.OnJadeContainer
import com.emma.proyects.komonbe.ui.theme.OnTextileLilacContainer
import com.emma.proyects.komonbe.ui.theme.QuetzalTurquoise
import com.emma.proyects.komonbe.ui.theme.SurfaceCard
import com.emma.proyects.komonbe.ui.theme.TextileLilac
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale

/**
 * Pantalla 06: Active passenger booking map with live Firebase Realtime GPS and Push FCM sync.
 */
@Composable
fun PassengerActiveTripScreen(
    onNavigateToExplore: () -> Unit,
    modifier: Modifier = Modifier,
    onNavigateToHistory: () -> Unit = {},
    viewModel: PassengerTripsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    PassengerActiveTripContent(
        uiState = uiState,
        onRefreshClick = viewModel::refreshBookings,
        onSelectBooking = viewModel::selectBooking,
        onOpenQrScanner = viewModel::openQrScanner,
        onOpenRefundQr = viewModel::openRefundQrSheet,
        onCancelBooking = viewModel::cancelActiveBooking,
        onDismissStatus = viewModel::dismissStatusMessage,
        onNavigateToExplore = onNavigateToExplore,
        onNavigateToHistory = onNavigateToHistory,
        modifier = modifier,
    )

    if (uiState.isQrScannerOpen) {
        val amount = uiState.activeBooking?.amount ?: 0.0
        CodiQrScannerSheet(
            expectedAmountMxn = amount,
            hasCameraHardware = uiState.hasCameraHardware,
            isPaying = uiState.isPayingQr,
            error = uiState.qrPayError,
            onDecodeCameraFrame = viewModel::decodeCameraQrFrame,
            onSubmitScannedPayload = viewModel::submitQrPayment,
            onDismiss = viewModel::dismissQrScanner,
        )
    }

    if (uiState.isRefundSheetOpen) {
        PassengerRefundQrSheet(
            isLoading = uiState.isLoadingRefundQr,
            order = uiState.refundOrder,
            error = uiState.refundError,
            onRetry = viewModel::openRefundQrSheet,
            onDismiss = viewModel::dismissRefundQrSheet,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PassengerActiveTripContent(
    uiState: PassengerTripsUIState,
    onRefreshClick: () -> Unit,
    onSelectBooking: (Int) -> Unit,
    onOpenQrScanner: () -> Unit = {},
    onOpenRefundQr: () -> Unit = {},
    onCancelBooking: () -> Unit,
    onDismissStatus: () -> Unit,
    onNavigateToExplore: () -> Unit,
    modifier: Modifier = Modifier,
    onNavigateToHistory: () -> Unit = {},
) {
    val booking = uiState.activeBooking
    val activeBookings = uiState.activeBookings

    if (booking == null) {
        TzotzilPatternBackground(
            style = TzotzilPatternStyle.LIGHT_MIST,
            modifier = modifier.fillMaxSize(),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center,
            ) {
                Surface(
                    color = SurfaceCard,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, LightThreadOutline),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        if (uiState.isLoading) {
                            CircularProgressIndicator(color = IndigoMaya)
                            Text("Cargando tus viajes...", color = MountainSlate)
                        } else {
                            Icon(
                                imageVector = Icons.Outlined.ConfirmationNumber,
                                contentDescription = null,
                                tint = IndigoMaya,
                                modifier = Modifier.size(44.dp),
                            )
                            Text(
                                text = "Aún no tienes reservas activas",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = ObsidianInk,
                            )
                            Text(
                                text = "Explora los trayectos compartidos en Tuxtla y Suchiapa y aparta tu asiento sin pagar por adelantado.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MountainSlate,
                            )
                            uiState.error?.let { InlineErrorBanner(message = it) }
                            KomonBePrimaryButton(
                                text = "Buscar viajes disponibles",
                                onClick = onNavigateToExplore,
                            )
                            OutlinedButton(
                                onClick = onRefreshClick,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text("Actualizar lista", color = IndigoMaya)
                            }
                            TextButton(
                                onClick = onNavigateToHistory,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.History,
                                    contentDescription = null,
                                    tint = IndigoMaya,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Ver historial de viajes",
                                    color = IndigoMaya,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                    }
                }
            }
        }
        return
    }

    val route = uiState.activeRoute?.takeIf { it.id == booking.routeId }
    val pickupPoint = booking.pickupPoint ?: route?.routePath?.firstOrNull() ?: LatLngPoint(16.7530, -93.1157)
    val dropoffPoint = booking.dropoffPoint ?: route?.routePath?.lastOrNull() ?: LatLngPoint(16.6214, -93.0992)
    val sheetState = rememberStandardBottomSheetState(
        initialValue = SheetValue.Expanded,
        skipHiddenState = true,
    )
    val scaffoldState = rememberBottomSheetScaffoldState(bottomSheetState = sheetState)

    BottomSheetScaffold(
        modifier = modifier.fillMaxSize(),
        scaffoldState = scaffoldState,
        sheetPeekHeight = 110.dp,
        sheetSwipeEnabled = true,
        sheetDragHandle = null,
        sheetShape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
        sheetContainerColor = SurfaceCard,
        sheetShadowElevation = 10.dp,
        sheetContent = {
            Column(modifier = Modifier.fillMaxWidth()) {
                TzotzilGrecaBorder()
                TzotzilPatternBackground(
                    style = TzotzilPatternStyle.LIGHT_MIST,
                    fillMaxSize = false,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 360.dp)
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.CenterHorizontally)
                                .size(width = 40.dp, height = 4.dp)
                                .clip(RoundedCornerShape(50))
                                .background(LightThreadOutline),
                        )

                        if (activeBookings.size > 1) {
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                contentPadding = PaddingValues(vertical = 2.dp),
                            ) {
                                items(activeBookings, key = { it.bookingId }) { item ->
                                    val selected = item.bookingId == booking.bookingId
                                    Surface(
                                        color = if (selected) IndigoMayaLight else HighlandMist,
                                        shape = RoundedCornerShape(50),
                                        border = BorderStroke(
                                            1.dp,
                                            if (selected) IndigoMaya else LightThreadOutline,
                                        ),
                                        modifier = Modifier.clickable { onSelectBooking(item.bookingId) },
                                    ) {
                                        Text(
                                            text = "Reserva #${item.bookingId}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ObsidianInk,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        )
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(IndigoMayaLight),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = computeInitials(booking.driverName),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = IndigoMaya,
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = booking.driverName,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = ObsidianInk,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = booking.vehicleLabel,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MountainSlate,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Surface(
                                color = JadeLight,
                                shape = RoundedCornerShape(50),
                            ) {
                                Text(
                                    text = "Asiento 1",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = OnJadeContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                )
                            }
                        }

                        Surface(
                            color = HighlandMist,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, LightThreadOutline),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = "Sub-trayecto: ${RouteFormatters.formatKm(booking.subDistanceKm)}",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = ObsidianInk,
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "Conductor: ${RouteFormatters.formatMxn(booking.driverContribution)} + App 10%: ${RouteFormatters.formatMxn(booking.serviceFee)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MountainSlate,
                                        modifier = Modifier.weight(1f),
                                    )
                                    Text(
                                        text = "${RouteFormatters.formatMxn(booking.amount)} MXN",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = IndigoMaya,
                                        maxLines = 1,
                                        softWrap = false,
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Outlined.Info,
                                        contentDescription = null,
                                        tint = IndigoMaya,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Sube ${RouteFormatters.formatIsoClock(booking.estimatedPickupTime)} • Baja ${RouteFormatters.formatIsoClock(booking.estimatedDropoffTime)} • QR CoDi al abordar",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = IndigoMaya,
                                    )
                                }
                            }
                        }

                        if (uiState.isOfflineMode) {
                            Surface(
                                color = IndigoMayaLight,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.CloudOff,
                                        contentDescription = null,
                                        tint = IndigoMaya,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Sin conexión · Mostrando reservas guardadas en caché Room",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = IndigoMaya,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }
                            }
                        }

                        uiState.statusMessage?.let { msg ->
                            KomonBeSuccessBanner(message = msg, onDismiss = onDismissStatus)
                        }
                        uiState.error?.let { err ->
                            InlineErrorBanner(message = err)
                        }

                        if (booking.status == BookingStatus.RESERVED ||
                            booking.status == BookingStatus.PENDING_PAYMENT
                        ) {
                            Button(
                                onClick = onOpenQrScanner,
                                enabled = !uiState.isPayingQr && !uiState.isOfflineMode,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = QuetzalTurquoise,
                                    contentColor = Color.White,
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 50.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.QrCodeScanner,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp),
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Pagar CoDi (Escanear QR del conductor)",
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }

                        if (booking.status == BookingStatus.REFUND_PENDING) {
                            Surface(
                                color = IndigoMayaLight,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, IndigoMaya.copy(alpha = 0.45f)),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Text(
                                        text = "El conductor solicitó cancelar el viaje. Muestra este QR CoDi al conductor para recibir la devolución de ${RouteFormatters.formatMxn(booking.amount)} MXN.",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = IndigoMaya,
                                    )
                                    Button(
                                        onClick = onOpenRefundQr,
                                        enabled = !uiState.isOfflineMode,
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = IndigoMaya,
                                            contentColor = Color.White,
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.QrCode2,
                                            contentDescription = null,
                                            modifier = Modifier.size(20.dp),
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Mostrar mi QR de reembolso CoDi",
                                            fontWeight = FontWeight.Bold,
                                            textAlign = TextAlign.Center,
                                        )
                                    }
                                }
                            }
                        } else if (booking.status == BookingStatus.PAID) {
                            OutlinedButton(
                                onClick = onOpenRefundQr,
                                enabled = !uiState.isOfflineMode,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, IndigoMaya),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 46.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.QrCode2,
                                    contentDescription = null,
                                    tint = IndigoMaya,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Generar QR de reembolso CoDi",
                                    color = IndigoMaya,
                                    fontWeight = FontWeight.SemiBold,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            if (booking.status == BookingStatus.RESERVED ||
                                booking.status == BookingStatus.PENDING_PAYMENT
                            ) {
                                OutlinedButton(
                                    onClick = onCancelBooking,
                                    enabled = !uiState.isCancelling,
                                    border = BorderStroke(1.2.dp, AlertRed),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp),
                                ) {
                                    if (uiState.isCancelling) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(18.dp),
                                            color = AlertRed,
                                            strokeWidth = 2.dp,
                                        )
                                    } else {
                                        Text(
                                            text = "Cancelar reserva",
                                            color = AlertRed,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                        )
                                    }
                                }
                            }

                            Button(
                                onClick = onRefreshClick,
                                enabled = !uiState.isLoading,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = IndigoMaya,
                                    contentColor = Color.White,
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Refresh,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Actualizar",
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }
        },
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize()) {
            KomonBeMapView(
                origin = pickupPoint,
                destination = dropoffPoint,
                cameraFocusTrigger = uiState.cameraFocusTrigger,
                routePath = route?.routePath ?: listOf(pickupPoint, dropoffPoint),
                liveDriverPoint = uiState.liveDriverLocation?.let { LatLngPoint(it.lat, it.lng) },
                modifier = Modifier.fillMaxSize(),
            )

            Surface(
                color = SurfaceCard,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, LightThreadOutline),
                shadowElevation = 6.dp,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 10.dp)
                    .fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        val statusBg = when (booking.status) {
                            BookingStatus.PAID, BookingStatus.REFUNDED -> JadeLight
                            BookingStatus.CANCELLED, BookingStatus.FAILED -> Color(0xFFFEE2E2)
                            BookingStatus.REFUND_PENDING -> IndigoMayaLight
                            else -> TextileLilac
                        }
                        val statusFg = when (booking.status) {
                            BookingStatus.PAID, BookingStatus.REFUNDED -> OnJadeContainer
                            BookingStatus.CANCELLED, BookingStatus.FAILED -> AlertRed
                            BookingStatus.REFUND_PENDING -> IndigoMaya
                            else -> OnTextileLilacContainer
                        }
                        Surface(
                            color = statusBg,
                            shape = RoundedCornerShape(50),
                        ) {
                            Text(
                                text = booking.status.label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = statusFg,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                        val routeTitle = route?.let { "${it.originName} → ${it.destinationName}" }
                            ?: "Reserva #${booking.bookingId}"
                        Text(
                            text = routeTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = ObsidianInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        val routeStatusLabel = route?.status?.label ?: "Ruta #${booking.routeId}"
                        Text(
                            text = "$routeStatusLabel • Tramo ${RouteFormatters.formatKm(booking.subDistanceKm)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MountainSlate,
                        )
                    }

                    IconButton(
                        onClick = onNavigateToHistory,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(IndigoMayaLight),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.History,
                            contentDescription = "Historial de viajes",
                            tint = IndigoMaya,
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    IconButton(
                        onClick = onRefreshClick,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(IndigoMayaLight),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Refresh,
                            contentDescription = "Actualizar reserva",
                            tint = IndigoMaya,
                        )
                    }
                }
            }

            val gpsBannerText = when {
                uiState.liveDriverLocation != null ->
                    String.format(
                        Locale.US,
                        "GPS en vivo vía Firebase • %.0f km/h",
                        uiState.liveDriverLocation.speedKmh,
                    )
                route?.status == RouteStatus.IN_PROGRESS ->
                    "Viaje en curso • Esperando señal GPS en Firebase"
                else ->
                    "Push FCM activo • GPS en vivo al iniciar viaje"
            }
            Surface(
                color = SurfaceCard,
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, LightThreadOutline),
                shadowElevation = 3.dp,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(innerPadding)
                    .padding(start = 14.dp, bottom = 12.dp),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.NotificationsActive,
                        contentDescription = null,
                        tint = QuetzalTurquoise,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = gpsBannerText,
                        style = MaterialTheme.typography.labelSmall,
                        color = ObsidianInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PassengerRefundQrSheet(
    isLoading: Boolean,
    order: CodiOrder?,
    error: String?,
    onRetry: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val qrBitmap by produceState<android.graphics.Bitmap?>(initialValue = null, key1 = order?.qrPayload) {
        value = order?.qrPayload?.let { payload ->
            withContext(Dispatchers.Default) {
                QrBitmapRenderer.generateBitmap(payload, sizePx = 520)
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SurfaceCard,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "QR CoDi de reembolso",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = ObsidianInk,
            )
            Text(
                text = "El conductor debe escanear este QR para devolver tu pago antes de cancelar el viaje.",
                style = MaterialTheme.typography.bodySmall,
                color = MountainSlate,
                textAlign = TextAlign.Center,
            )

            when {
                isLoading -> {
                    CircularProgressIndicator(color = IndigoMaya)
                    Text("Generando QR de reembolso CoDi...", color = MountainSlate)
                }
                error != null -> {
                    InlineErrorBanner(message = error)
                    OutlinedButton(onClick = onRetry, modifier = Modifier.fillMaxWidth()) {
                        Text("Reintentar", color = IndigoMaya)
                    }
                }
                order != null -> {
                    Text(
                        text = "${RouteFormatters.formatMxn(order.amount)} MXN",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = QuetzalTurquoise,
                    )
                    Text(
                        text = "Referencia: ${order.codiReference}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MountainSlate,
                    )
                    Box(
                        modifier = Modifier
                            .size(220.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White)
                            .padding(8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        val bmp = qrBitmap
                        if (bmp != null) {
                            Image(
                                bitmap = bmp.asImageBitmap(),
                                contentDescription = "Código QR CoDi de reembolso",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.fillMaxSize(),
                            )
                        } else {
                            CircularProgressIndicator(color = IndigoMaya)
                        }
                    }
                }
            }

            OutlinedButton(
                onClick = onDismiss,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Cerrar", color = IndigoMaya)
            }
            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun PassengerActiveTripPreview() {
    KomonBeTheme {
        PassengerActiveTripContent(
            uiState = PassengerTripsUIState(
                bookings = listOf(
                    Booking(
                        bookingId = 45,
                        routeId = 12,
                        subDistanceKm = 12.5,
                        amount = 18.59,
                        driverContribution = 16.90,
                        serviceFee = 1.69,
                        status = BookingStatus.RESERVED,
                        driverName = "Emmanuel Urbina",
                        vehicleLabel = "Nissan Versa Gris • ABC-123-D",
                        estimatedPickupTime = "2026-12-03T14:30:00Z",
                        estimatedDropoffTime = "2026-12-03T15:05:00Z",
                        pickupPoint = LatLngPoint(16.7530, -93.1157),
                        dropoffPoint = LatLngPoint(16.7544, -93.1490),
                        codiReference = null,
                    ),
                ),
            ),
            onRefreshClick = {},
            onSelectBooking = {},
            onCancelBooking = {},
            onDismissStatus = {},
            onNavigateToExplore = {},
        )
    }
}

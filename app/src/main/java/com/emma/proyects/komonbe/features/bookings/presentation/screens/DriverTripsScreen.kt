package com.emma.proyects.komonbe.features.bookings.presentation.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.EventSeat
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Route
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomSheetScaffold
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.material3.rememberStandardBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.emma.proyects.komonbe.core.permissions.rememberLocationPermissionRequester
import com.emma.proyects.komonbe.features.auth.domain.entities.computeInitials
import com.emma.proyects.komonbe.features.auth.presentation.components.InlineErrorBanner
import com.emma.proyects.komonbe.features.auth.presentation.components.KomonBePrimaryButton
import com.emma.proyects.komonbe.features.auth.presentation.components.KomonBeSuccessBanner
import com.emma.proyects.komonbe.features.auth.presentation.components.TzotzilGrecaBorder
import com.emma.proyects.komonbe.features.auth.presentation.components.TzotzilPatternBackground
import com.emma.proyects.komonbe.features.auth.presentation.components.TzotzilPatternStyle
import com.emma.proyects.komonbe.features.bookings.presentation.components.CodiQrScannerSheet
import com.emma.proyects.komonbe.features.bookings.presentation.viewmodels.DriverTripsViewModel
import com.emma.proyects.komonbe.features.routes.domain.entities.DriverPassengerBooking
import com.emma.proyects.komonbe.features.routes.domain.entities.DriverRouteWithBookings
import com.emma.proyects.komonbe.features.routes.domain.entities.LatLngPoint
import com.emma.proyects.komonbe.features.routes.domain.entities.RouteStatus
import com.emma.proyects.komonbe.features.routes.domain.entities.TripRoute
import com.emma.proyects.komonbe.features.routes.domain.utils.RouteFormatters
import com.emma.proyects.komonbe.features.routes.presentation.components.KomonBeMapView
import com.emma.proyects.komonbe.features.routes.presentation.components.MapPinOverlay
import com.emma.proyects.komonbe.ui.theme.AlertRed
import com.emma.proyects.komonbe.ui.theme.AlertRedContainer
import com.emma.proyects.komonbe.ui.theme.HighlandMist
import com.emma.proyects.komonbe.ui.theme.IndigoMaya
import com.emma.proyects.komonbe.ui.theme.IndigoMayaLight
import com.emma.proyects.komonbe.ui.theme.JadeLight
import com.emma.proyects.komonbe.ui.theme.KomonBeTheme
import com.emma.proyects.komonbe.ui.theme.LightThreadOutline
import com.emma.proyects.komonbe.ui.theme.MountainSlate
import com.emma.proyects.komonbe.ui.theme.ObsidianInk
import com.emma.proyects.komonbe.ui.theme.OnAlertRedContainer
import com.emma.proyects.komonbe.ui.theme.OnIndigoMayaContainer
import com.emma.proyects.komonbe.ui.theme.OnJadeContainer
import com.emma.proyects.komonbe.ui.theme.OnTextileLilacContainer
import com.emma.proyects.komonbe.ui.theme.QuetzalTurquoise
import com.emma.proyects.komonbe.ui.theme.SurfaceCard
import com.emma.proyects.komonbe.ui.theme.TextileLilac
import com.emma.proyects.komonbe.ui.theme.ZinacantanPurple

/**
 * Pantallas 07 y 08:
 * - Listado de Cards de todos los viajes publicados por el conductor (incluso sin iniciar y con 0 pasajeros).
 * - Al dar clic en una Card se abre el mapa con el trayecto trazado, la información completa del viaje,
 *   pasajeros reservados y controles de inicio/cobro CoDi/finalización.
 */
@Composable
fun DriverTripsScreen(
    onOpenCheckoutQr: (Int) -> Unit,
    onNavigateToExplore: () -> Unit,
    modifier: Modifier = Modifier,
    onNavigateToHistory: () -> Unit = {},
    viewModel: DriverTripsViewModel = hiltViewModel(),
) {
    val uiState = viewModel.uiState.collectAsStateWithLifecycle().value
    val requestLocationPermission = rememberLocationPermissionRequester {
        viewModel.refreshRoutes()
    }

    LaunchedEffect(Unit) {
        viewModel.refreshRoutes()
    }

    LaunchedEffect(uiState.activeRouteEntry?.route?.status) {
        if (uiState.activeRouteEntry?.route?.status == RouteStatus.IN_PROGRESS) {
            requestLocationPermission()
        }
    }

    DriverTripsContent(
        uiState = uiState,
        onRefresh = viewModel::refreshRoutes,
        onOpenRouteDetail = viewModel::openRouteDetail,
        onCloseRouteDetail = viewModel::closeRouteDetail,
        onStartTrip = {
            requestLocationPermission()
            viewModel.startTrip()
        },
        onCompleteTrip = viewModel::completeTrip,
        onCancelRoute = viewModel::cancelRoute,
        onPreviewPassengerMap = viewModel::openPassengerMapPreview,
        onDismissPassengerPreview = viewModel::dismissPassengerMapPreview,
        onOpenCheckoutQr = onOpenCheckoutQr,
        onOpenRefundScanner = viewModel::openRefundScanner,
        onDismissStatus = viewModel::dismissStatusMessage,
        onNavigateToExplore = onNavigateToExplore,
        onNavigateToHistory = onNavigateToHistory,
        modifier = modifier,
    )

    if (uiState.isRefundScannerOpen) {
        val targetAmount = uiState.refundTargetPassenger?.totalAmount ?: 0.0
        CodiQrScannerSheet(
            expectedAmountMxn = targetAmount,
            hasCameraHardware = uiState.hasCameraHardware,
            isPaying = uiState.isRefundingQr,
            error = uiState.refundQrError,
            onDecodeCameraFrame = viewModel::decodeCameraQrFrame,
            onSubmitScannedPayload = viewModel::submitRefundQr,
            onDismiss = viewModel::dismissRefundScanner,
            title = "Escanear QR de reembolso",
            amountSummaryPrefix = "Reembolso a devolver",
            permissionBlockedMessage = "Permiso de cámara bloqueado. Habilítalo en Ajustes para escanear el QR de reembolso del pasajero.",
            permissionPromptMessage = "Autoriza la cámara para escanear el QR de reembolso en el celular del pasajero.",
            processingMessage = "Procesando reembolso CoDi...",
            manualPlaceholder = "Referencia RMB-... o URL QR",
            manualActionLabel = "Reembolsar",
            rationaleMessage = "KomonBe utiliza la cámara únicamente mientras escaneas el QR de reembolso CoDi del pasajero.",
        )
    }
}

@Composable
fun DriverTripsContent(
    uiState: DriverTripsUIState,
    onRefresh: () -> Unit,
    onOpenRouteDetail: (Int) -> Unit,
    onCloseRouteDetail: () -> Unit,
    onStartTrip: () -> Unit,
    onCompleteTrip: () -> Unit,
    onCancelRoute: () -> Unit,
    onPreviewPassengerMap: (DriverPassengerBooking) -> Unit,
    onDismissPassengerPreview: () -> Unit,
    onOpenCheckoutQr: (Int) -> Unit,
    onDismissStatus: () -> Unit,
    onNavigateToExplore: () -> Unit,
    modifier: Modifier = Modifier,
    onNavigateToHistory: () -> Unit = {},
    onOpenRefundScanner: (DriverPassengerBooking) -> Unit = {},
) {
    val visibleRoutes = uiState.visibleRoutes
    val activeEntry = uiState.activeRouteEntry

    if (uiState.isViewingDetail && activeEntry != null) {
        DriverRouteDetailMapScreen(
            uiState = uiState,
            entry = activeEntry,
            onBackToCards = onCloseRouteDetail,
            onRefresh = onRefresh,
            onStartTrip = onStartTrip,
            onCompleteTrip = onCompleteTrip,
            onCancelRoute = onCancelRoute,
            onPreviewPassengerMap = onPreviewPassengerMap,
            onOpenCheckoutQr = onOpenCheckoutQr,
            onOpenRefundScanner = onOpenRefundScanner,
            onDismissStatus = onDismissStatus,
            modifier = modifier,
        )
    } else {
        DriverPublishedRoutesListScreen(
            uiState = uiState,
            routes = visibleRoutes,
            onRefresh = onRefresh,
            onOpenRouteDetail = onOpenRouteDetail,
            onDismissStatus = onDismissStatus,
            onNavigateToExplore = onNavigateToExplore,
            onNavigateToHistory = onNavigateToHistory,
            modifier = modifier,
        )
    }

    uiState.previewPassenger?.let { passenger ->
        val routeForPreview = activeEntry?.route
        AlertDialog(
            onDismissRequest = onDismissPassengerPreview,
            containerColor = SurfaceCard,
            title = {
                Text(
                    text = "Punto de ${passenger.passengerName}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = ObsidianInk,
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Sube: ${passenger.pickupLabel} -> Baja: ${passenger.dropoffLabel}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MountainSlate,
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                            .clip(RoundedCornerShape(14.dp)),
                    ) {
                        KomonBeMapView(
                            origin = passenger.pickupPoint,
                            destination = passenger.dropoffPoint,
                            routePath = routeForPreview?.routePath.orEmpty(),
                            cameraFocusTrigger = 1,
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = onDismissPassengerPreview) {
                    Text("Cerrar", color = IndigoMaya, fontWeight = FontWeight.SemiBold)
                }
            },
        )
    }
}

@Composable
private fun DriverPublishedRoutesListScreen(
    uiState: DriverTripsUIState,
    routes: List<DriverRouteWithBookings>,
    onRefresh: () -> Unit,
    onOpenRouteDetail: (Int) -> Unit,
    onDismissStatus: () -> Unit,
    onNavigateToExplore: () -> Unit,
    modifier: Modifier = Modifier,
    onNavigateToHistory: () -> Unit = {},
) {
    Column(modifier = modifier.fillMaxSize()) {
        TzotzilPatternBackground(
            style = TzotzilPatternStyle.INDIGO_SPLASH,
            fillMaxSize = false,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Mis Viajes Publicados",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                    )
                    Text(
                        text = "${routes.size} ${if (routes.size == 1) "viaje compartido" else "viajes compartidos"} • Toca una card para ver el mapa",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.86f),
                    )
                }
                IconButton(
                    onClick = onNavigateToHistory,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.14f)),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.History,
                        contentDescription = "Historial de viajes",
                        tint = Color.White,
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(
                    onClick = onRefresh,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.14f)),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Refresh,
                        contentDescription = "Actualizar mis viajes",
                        tint = Color.White,
                    )
                }
            }
        }

        TzotzilGrecaBorder()

        TzotzilPatternBackground(
            style = TzotzilPatternStyle.LIGHT_MIST,
            fillMaxSize = false,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
        ) {
            if (routes.isEmpty()) {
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
                                Text("Cargando viajes publicados...", color = MountainSlate)
                            } else {
                                Icon(
                                    imageVector = Icons.Outlined.DirectionsCar,
                                    contentDescription = null,
                                    tint = IndigoMaya,
                                    modifier = Modifier.size(44.dp),
                                )
                                Text(
                                    text = "Aún no tienes viajes publicados",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = ObsidianInk,
                                )
                                Text(
                                    text = "Cuando publiques un viaje compartido en Explorar, aparecerá aquí al instante como una card para abrir su ruta y gestionar pasajeros.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MountainSlate,
                                )
                                uiState.statusMessage?.let { KomonBeSuccessBanner(it, onDismiss = onDismissStatus) }
                                uiState.error?.let { InlineErrorBanner(message = it) }
                                KomonBePrimaryButton(
                                    text = "Publicar viaje compartido",
                                    onClick = onNavigateToExplore,
                                )
                                OutlinedButton(
                                    onClick = onRefresh,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Text("Actualizar", color = IndigoMaya)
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
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    uiState.statusMessage?.let { msg ->
                        item { KomonBeSuccessBanner(message = msg, onDismiss = onDismissStatus) }
                    }
                    uiState.error?.let { err ->
                        item { InlineErrorBanner(message = err) }
                    }

                    items(routes, key = { it.route.id }) { item ->
                        DriverPublishedTripCard(
                            entry = item,
                            onClick = { onOpenRouteDetail(item.route.id) },
                        )
                    }

                    item {
                        OutlinedButton(
                            onClick = onNavigateToExplore,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, IndigoMaya),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Add,
                                contentDescription = null,
                                tint = IndigoMaya,
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Publicar otro viaje compartido",
                                color = IndigoMaya,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DriverPublishedTripCard(
    entry: DriverRouteWithBookings,
    onClick: () -> Unit,
) {
    val route = entry.route
    val activePassengers = entry.activeBookings()
    val statusBadge = when (route.status) {
        RouteStatus.IN_PROGRESS -> "En curso • GPS vivo" to JadeLight
        RouteStatus.COMPLETED -> "Finalizada" to HighlandMist
        RouteStatus.FULL -> "Cupo lleno" to TextileLilac
        RouteStatus.ACTIVE -> "Publicada • Sin iniciar" to IndigoMayaLight
        RouteStatus.CANCELLED -> "Cancelada" to HighlandMist
    }
    val statusTextColor = when (route.status) {
        RouteStatus.IN_PROGRESS -> OnJadeContainer
        RouteStatus.FULL -> OnTextileLilacContainer
        RouteStatus.ACTIVE -> OnIndigoMayaContainer
        else -> MountainSlate
    }

    Surface(
        color = SurfaceCard,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.2.dp, if (route.status == RouteStatus.IN_PROGRESS) QuetzalTurquoise else LightThreadOutline),
        shadowElevation = 3.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    color = statusBadge.second,
                    shape = RoundedCornerShape(50),
                ) {
                    Text(
                        text = statusBadge.first,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = statusTextColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = "Viaje #${route.id}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MountainSlate,
                    fontWeight = FontWeight.Medium,
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.Route,
                    contentDescription = null,
                    tint = QuetzalTurquoise,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "${route.originName} -> ${route.destinationName}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = ObsidianInk,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.Schedule,
                        contentDescription = null,
                        tint = MountainSlate,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${RouteFormatters.formatIsoClock(route.departureTime)} - ${RouteFormatters.formatIsoClock(route.estimatedArrivalTime)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MountainSlate,
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.EventSeat,
                        contentDescription = null,
                        tint = MountainSlate,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${route.availableSeats}/${route.totalSeatsOffered} asientos libres",
                        style = MaterialTheme.typography.bodySmall,
                        color = MountainSlate,
                    )
                }
            }

            Surface(
                color = HighlandMist,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "${RouteFormatters.formatKm(route.distanceKm)} • ${activePassengers.size} ${if (activePassengers.size == 1) "pasajero" else "pasajeros"}",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = ObsidianInk,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = "${RouteFormatters.formatMxn(route.fullRouteSeatPrice)}/asiento",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = IndigoMaya,
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.End,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Map,
                    contentDescription = null,
                    tint = IndigoMaya,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Ver ruta trazada en mapa y detalles",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = IndigoMaya,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun DriverRouteDetailMapScreen(
    uiState: DriverTripsUIState,
    entry: DriverRouteWithBookings,
    onBackToCards: () -> Unit,
    onRefresh: () -> Unit,
    onStartTrip: () -> Unit,
    onCompleteTrip: () -> Unit,
    onCancelRoute: () -> Unit,
    onPreviewPassengerMap: (DriverPassengerBooking) -> Unit,
    onOpenCheckoutQr: (Int) -> Unit,
    onOpenRefundScanner: (DriverPassengerBooking) -> Unit,
    onDismissStatus: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val route = entry.route
    val isInProgress = route.status == RouteStatus.IN_PROGRESS
    val isCompleted = route.status == RouteStatus.COMPLETED
    val originPoint = route.routePath.firstOrNull() ?: LatLngPoint(16.7530, -93.1157)
    val destPoint = route.routePath.lastOrNull() ?: LatLngPoint(16.6214, -93.0992)

    val sheetState = rememberStandardBottomSheetState(
        initialValue = SheetValue.Expanded,
        skipHiddenState = true,
    )
    val scaffoldState = rememberBottomSheetScaffoldState(bottomSheetState = sheetState)
    val activePassengers = uiState.activePassengers
    val nextPendingPassenger = activePassengers.firstOrNull {
        !it.status.equals("PAID", ignoreCase = true) &&
            !it.status.equals("REFUND_PENDING", ignoreCase = true)
    }

    BottomSheetScaffold(
        modifier = modifier.fillMaxSize(),
        scaffoldState = scaffoldState,
        sheetPeekHeight = 112.dp,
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
                            .heightIn(max = 430.dp)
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

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${route.originName} -> ${route.destinationName}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = ObsidianInk,
                                )
                                Text(
                                    text = "${RouteFormatters.formatKm(route.distanceKm)} • Salida ${RouteFormatters.formatIsoClock(route.departureTime)} • Llegada ${RouteFormatters.formatIsoClock(route.estimatedArrivalTime)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MountainSlate,
                                )
                            }
                        }

                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            SummaryStatPill(
                                text = "${uiState.bookedCount} pasajeros",
                                containerColor = QuetzalTurquoise,
                                contentColor = Color.White,
                            )
                            SummaryStatPill(
                                text = "${RouteFormatters.formatMxn(route.fullRouteSeatPrice)} trayecto",
                                containerColor = IndigoMayaLight,
                                contentColor = IndigoMaya,
                            )
                            SummaryStatPill(
                                text = "${route.availableSeats}/${route.totalSeatsOffered} libres",
                                containerColor = ZinacantanPurple,
                                contentColor = Color.White,
                            )
                        }

                        uiState.statusMessage?.let { KomonBeSuccessBanner(it, onDismiss = onDismissStatus) }
                        uiState.error?.let { InlineErrorBanner(it) }

                        Text(
                            text = "Pasajeros reservados",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = ObsidianInk,
                        )

                        if (activePassengers.isEmpty()) {
                            Surface(
                                color = SurfaceCard,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, LightThreadOutline),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = if (isInProgress) {
                                        "Viaje en curso sin reservas registradas por ahora."
                                    } else {
                                        "Aún no hay pasajeros reservados en este viaje. Tu ruta ya está publicada y visible para pasajeros cercanos."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MountainSlate,
                                    modifier = Modifier.padding(14.dp),
                                )
                            }
                        } else {
                            activePassengers.forEach { passenger ->
                                DriverBookingPassengerCard(
                                    passenger = passenger,
                                    onPreviewMap = { onPreviewPassengerMap(passenger) },
                                    onCollectCodi = { onOpenCheckoutQr(passenger.bookingId) },
                                    onRefundQr = { onOpenRefundScanner(passenger) },
                                )
                            }
                        }

                        if (!isCompleted) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Outlined.NotificationsActive,
                                    contentDescription = null,
                                    tint = QuetzalTurquoise,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Push FCM y GPS en vivo se activan automáticamente al iniciar.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MountainSlate,
                                )
                            }
                        }

                        when {
                            isInProgress -> {
                                Button(
                                    onClick = onCompleteTrip,
                                    enabled = !uiState.isUpdatingStatus,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = QuetzalTurquoise,
                                        contentColor = Color.White,
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 52.dp),
                                ) {
                                    Icon(imageVector = Icons.Outlined.Flag, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Finalizar viaje en destino",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }
                            }
                            !isCompleted -> {
                                Button(
                                    onClick = onStartTrip,
                                    enabled = !uiState.isUpdatingStatus && !uiState.hasUnpaidPassengers,
                                    shape = RoundedCornerShape(14.dp),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = IndigoMaya,
                                        contentColor = Color.White,
                                        disabledContainerColor = MountainSlate.copy(alpha = 0.25f),
                                        disabledContentColor = ObsidianInk.copy(alpha = 0.65f),
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 52.dp),
                                ) {
                                    if (uiState.isUpdatingStatus) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(20.dp),
                                            color = Color.White,
                                            strokeWidth = 2.dp,
                                        )
                                    } else {
                                        Icon(imageVector = Icons.Outlined.PlayArrow, contentDescription = null)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = if (uiState.hasUnpaidPassengers) {
                                                "Esperando pago CoDi (${uiState.paidCount}/${uiState.bookedCount})"
                                            } else {
                                                "Iniciar viaje (${uiState.bookedCount} reservas)"
                                            },
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                fontSize = 13.sp,
                                                lineHeight = 18.sp,
                                            ),
                                            fontWeight = FontWeight.SemiBold,
                                            textAlign = TextAlign.Center,
                                        )
                                    }
                                }
                                if (uiState.hasUnpaidPassengers) {
                                    Text(
                                        text = "Cobra el QR CoDi a todos los pasajeros reservados antes de iniciar el viaje.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = AlertRed,
                                    )
                                }
                                OutlinedButton(
                                    onClick = onCancelRoute,
                                    enabled = !uiState.isUpdatingStatus,
                                    shape = RoundedCornerShape(14.dp),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                                    border = BorderStroke(1.dp, AlertRed.copy(alpha = 0.6f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 52.dp),
                                ) {
                                    Icon(
                                        imageVector = if (uiState.hasUnrefundedPaidPassengers) {
                                            Icons.Outlined.QrCodeScanner
                                        } else {
                                            Icons.Outlined.DeleteOutline
                                        },
                                        contentDescription = null,
                                        tint = AlertRed,
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (uiState.hasUnrefundedPaidPassengers) {
                                            "Solicitar QR de reembolso y cancelar (${uiState.unrefundedPaidCount})"
                                        } else {
                                            "Cancelar ruta publicada"
                                        },
                                        color = AlertRed,
                                        fontSize = 13.sp,
                                        lineHeight = 18.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        textAlign = TextAlign.Center,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize()) {
            KomonBeMapView(
                origin = originPoint,
                destination = destPoint,
                cameraFocusTrigger = uiState.cameraFocusTrigger,
                routePath = route.routePath.ifEmpty { listOf(originPoint, destPoint) },
                liveDriverPoint = if (isInProgress) uiState.liveDriverPoint ?: originPoint else null,
                originBadge = "Or",
                destinationBadge = "Ds",
                extraPins = activePassengers.map { passenger ->
                    MapPinOverlay(
                        point = passenger.pickupPoint,
                        badge = "P",
                        title = "Abordaje: ${passenger.passengerName}",
                    )
                },
                modifier = Modifier.fillMaxSize(),
            )

            Surface(
                color = IndigoMaya,
                shape = RoundedCornerShape(18.dp),
                shadowElevation = 6.dp,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 10.dp)
                    .fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(
                        onClick = onBackToCards,
                        modifier = Modifier.size(38.dp),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Volver a Mis Viajes",
                            tint = Color.White,
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isInProgress) {
                            "Viaje en curso • ${uiState.paidCount}/${uiState.bookedCount} pagados"
                        } else {
                            "Viaje #${route.id} • ${route.status.label}"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Surface(
                        color = QuetzalTurquoise,
                        shape = RoundedCornerShape(50),
                    ) {
                        Text(
                            text = RouteFormatters.formatKm(route.distanceKm),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    IconButton(
                        onClick = onRefresh,
                        modifier = Modifier.size(34.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Refresh,
                            contentDescription = "Actualizar viaje",
                            tint = Color.White,
                        )
                    }
                }
            }

            if (isInProgress) {
                Surface(
                    color = SurfaceCard,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, ZinacantanPurple),
                    shadowElevation = 3.dp,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(innerPadding)
                        .padding(start = 14.dp, bottom = 12.dp),
                ) {
                    val hudSubtitle = if (nextPendingPassenger != null) {
                        "Abordaje: ${nextPendingPassenger.passengerName} • GPS Firebase activo"
                    } else {
                        "GPS Firebase activo (${RouteFormatters.formatKm(route.distanceKm)})"
                    }
                    Text(
                        text = hudSubtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = ZinacantanPurple,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun DriverBookingPassengerCard(
    passenger: DriverPassengerBooking,
    onPreviewMap: () -> Unit,
    onCollectCodi: () -> Unit,
    onRefundQr: () -> Unit,
) {
    val normalizedStatus = passenger.status.trim().uppercase()
    val paid = normalizedStatus == "PAID"
    val refundPending = normalizedStatus == "REFUND_PENDING"
    val requiresRefund = paid || refundPending
    val (statusLabel, statusBg, statusFg) = when (normalizedStatus) {
        "PAID" -> Triple("PAGADO", JadeLight, OnJadeContainer)
        "REFUND_PENDING" -> Triple("REEMBOLSO PENDIENTE", IndigoMayaLight, OnIndigoMayaContainer)
        "REFUNDED" -> Triple("REEMBOLSADO", JadeLight, OnJadeContainer)
        "PENDING_PAYMENT" -> Triple("COBRO PENDIENTE", IndigoMayaLight, OnIndigoMayaContainer)
        "CANCELLED" -> Triple("CANCELADO", AlertRedContainer, OnAlertRedContainer)
        "FAILED" -> Triple("FALLIDO", AlertRedContainer, OnAlertRedContainer)
        else -> Triple("RESERVADO", TextileLilac, OnTextileLilacContainer)
    }
    Surface(
        color = SurfaceCard,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, if (requiresRefund) QuetzalTurquoise else LightThreadOutline),
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(IndigoMayaLight),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = computeInitials(passenger.passengerName),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = IndigoMaya,
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = passenger.passengerName,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = ObsidianInk,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Surface(
                        color = statusBg,
                        shape = RoundedCornerShape(50),
                    ) {
                        Text(
                            text = statusLabel,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = statusFg,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                    }
                }
            }
            Text(
                text = "Subtramo: ${RouteFormatters.formatKm(passenger.subDistanceKm)} • ${passenger.pickupLabel} -> ${passenger.dropoffLabel}",
                style = MaterialTheme.typography.bodySmall,
                color = MountainSlate,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = onPreviewMap,
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                    border = BorderStroke(1.dp, IndigoMaya),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 44.dp),
                ) {
                    PassengerCardActionLabel(text = "Ver punto", color = IndigoMaya)
                }

                if (!requiresRefund) {
                    Button(
                        onClick = onCollectCodi,
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = JadeLight,
                            contentColor = OnJadeContainer,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 44.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.QrCode2,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        PassengerCardActionLabel(text = "Cobrar ${RouteFormatters.formatMxn(passenger.totalAmount)}")
                    }
                } else {
                    Button(
                        onClick = onRefundQr,
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (refundPending) QuetzalTurquoise else IndigoMayaLight,
                            contentColor = if (refundPending) Color.White else IndigoMaya,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 44.dp),
                    ) {
                        Icon(
                            imageVector = if (refundPending) Icons.Outlined.QrCodeScanner else Icons.Outlined.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        PassengerCardActionLabel(
                            text = if (refundPending) "Escanear reembolso" else "Reembolsar QR",
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PassengerCardActionLabel(
    text: String,
    color: Color = Color.Unspecified,
) {
    Text(
        text = text,
        color = color,
        style = MaterialTheme.typography.labelMedium.copy(lineHeight = 16.sp),
        fontWeight = FontWeight.SemiBold,
        textAlign = TextAlign.Center,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
    )
}

@Composable
private fun SummaryStatPill(
    text: String,
    containerColor: Color,
    contentColor: Color,
) {
    Surface(
        color = containerColor,
        shape = RoundedCornerShape(50),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = contentColor,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
        )
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun DriverTripsCardsPreview() {
    KomonBeTheme {
        DriverTripsContent(
            uiState = DriverTripsUIState(
                routes = listOf(
                    DriverRouteWithBookings(
                        route = TripRoute(
                            id = 12,
                            driverId = 1,
                            driverName = "Emmanuel",
                            vehicleLabel = "Nissan Versa",
                            originName = "Mi ubicación actual",
                            destinationName = "Suchiapa Centro",
                            encodedPolyline = "",
                            routePath = emptyList(),
                            distanceKm = 20.0,
                            durationSeconds = 1800,
                            departureTime = "2026-12-03T13:00:00Z",
                            estimatedArrivalTime = "2026-12-03T13:30:00Z",
                            totalSeatsOffered = 4,
                            availableSeats = 4,
                            fullRouteDriverContribution = 27.04,
                            fullRouteServiceFee = 2.70,
                            fullRouteSeatPrice = 29.74,
                            status = RouteStatus.ACTIVE,
                        ),
                        passengers = emptyList(),
                    ),
                ),
            ),
            onRefresh = {},
            onOpenRouteDetail = {},
            onCloseRouteDetail = {},
            onStartTrip = {},
            onCompleteTrip = {},
            onCancelRoute = {},
            onPreviewPassengerMap = {},
            onDismissPassengerPreview = {},
            onOpenCheckoutQr = {},
            onDismissStatus = {},
            onNavigateToExplore = {},
        )
    }
}

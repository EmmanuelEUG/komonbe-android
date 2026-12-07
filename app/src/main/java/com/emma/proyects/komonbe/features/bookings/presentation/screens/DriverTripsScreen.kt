package com.emma.proyects.komonbe.features.bookings.presentation.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material.icons.outlined.Refresh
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
import com.emma.proyects.komonbe.features.bookings.presentation.viewmodels.DriverTripsViewModel
import com.emma.proyects.komonbe.features.routes.domain.entities.DriverPassengerBooking
import com.emma.proyects.komonbe.features.routes.domain.entities.DriverRouteWithBookings
import com.emma.proyects.komonbe.features.routes.domain.entities.LatLngPoint
import com.emma.proyects.komonbe.features.routes.domain.entities.RouteStatus
import com.emma.proyects.komonbe.features.routes.domain.entities.TripRoute
import com.emma.proyects.komonbe.features.routes.domain.utils.RouteFormatters
import com.emma.proyects.komonbe.features.routes.presentation.components.KomonBeMapView
import com.emma.proyects.komonbe.features.routes.presentation.components.MapPinOverlay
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
import com.emma.proyects.komonbe.ui.theme.ZinacantanPurple

private val HIDDEN_DRIVER_TRIP_STATUSES = setOf("FINALIZADA", "COMPLETED", "CANCELLED")

private fun isActiveOrUpcomingRoute(route: TripRoute): Boolean {
    val name = route.status.name.uppercase()
    val label = route.status.label.uppercase()
    return name !in HIDDEN_DRIVER_TRIP_STATUSES && label !in HIDDEN_DRIVER_TRIP_STATUSES
}

private fun isActiveOrUpcomingPassengerStatus(status: String): Boolean {
    return status.uppercase() !in HIDDEN_DRIVER_TRIP_STATUSES
}

/**
 * Pantallas 07 y 08: Driver bookings management (ACTIVE/FULL) and in-progress trip HUD with live
 * Firebase Realtime GPS publishing and CoDi checkout QR actions.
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

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { _ ->
        viewModel.refreshRoutes()
    }

    LaunchedEffect(uiState.activeRouteEntry?.route?.status) {
        if (uiState.activeRouteEntry?.route?.status == RouteStatus.IN_PROGRESS) {
            locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    DriverTripsContent(
        uiState = uiState,
        onRefresh = viewModel::refreshRoutes,
        onSelectRoute = viewModel::selectRoute,
        onStartTrip = {
            locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
            viewModel.startTrip()
        },
        onCompleteTrip = viewModel::completeTrip,
        onPreviewPassengerMap = viewModel::openPassengerMapPreview,
        onDismissPassengerPreview = viewModel::dismissPassengerMapPreview,
        onOpenCheckoutQr = onOpenCheckoutQr,
        onDismissStatus = viewModel::dismissStatusMessage,
        onNavigateToExplore = onNavigateToExplore,
        onNavigateToHistory = onNavigateToHistory,
        modifier = modifier,
    )
}

@Composable
fun DriverTripsContent(
    uiState: DriverTripsUIState,
    onRefresh: () -> Unit,
    onSelectRoute: (Int) -> Unit,
    onStartTrip: () -> Unit,
    onCompleteTrip: () -> Unit,
    onPreviewPassengerMap: (DriverPassengerBooking) -> Unit,
    onDismissPassengerPreview: () -> Unit,
    onOpenCheckoutQr: (Int) -> Unit,
    onDismissStatus: () -> Unit,
    onNavigateToExplore: () -> Unit,
    modifier: Modifier = Modifier,
    onNavigateToHistory: () -> Unit = {},
) {
    val activeRoutes = uiState.routes.filter { isActiveOrUpcomingRoute(it.route) }
    val activeEntry = activeRoutes.firstOrNull { it.route.id == uiState.selectedRouteId }
        ?: activeRoutes.firstOrNull { it.route.status == RouteStatus.IN_PROGRESS }
        ?: activeRoutes.firstOrNull()

    LaunchedEffect(activeEntry?.route?.id, uiState.selectedRouteId) {
        val entryId = activeEntry?.route?.id
        if (
            entryId != null &&
            uiState.selectedRouteId != null &&
            activeRoutes.none { it.route.id == uiState.selectedRouteId }
        ) {
            onSelectRoute(entryId)
        }
    }

    if (activeEntry == null) {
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
                            Text("Cargando rutas publicadas...", color = MountainSlate)
                        } else {
                            Icon(
                                imageVector = Icons.Outlined.DirectionsCar,
                                contentDescription = null,
                                tint = IndigoMaya,
                                modifier = Modifier.size(44.dp),
                            )
                            Text(
                                text = "Sin rutas activas por ahora",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = ObsidianInk,
                            )
                            Text(
                                text = "Publica un viaje desde el mapa de conductor para recibir reservas de pasajeros sin comisiones bancarias.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MountainSlate,
                            )
                            uiState.error?.let { InlineErrorBanner(message = it) }
                            KomonBePrimaryButton(
                                text = "Publicar nueva ruta",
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
        }
        return
    }

    val visibleEntry = activeEntry.copy(
        passengers = activeEntry.passengers.filter { isActiveOrUpcomingPassengerStatus(it.status) },
    )

    if (visibleEntry.route.status == RouteStatus.IN_PROGRESS) {
        DriverInProgressTripScreen(
            uiState = uiState,
            entry = visibleEntry,
            onRefresh = onRefresh,
            onCompleteTrip = onCompleteTrip,
            onOpenCheckoutQr = onOpenCheckoutQr,
            onDismissStatus = onDismissStatus,
            onNavigateToHistory = onNavigateToHistory,
            modifier = modifier,
        )
    } else {
        DriverBookingsScreen(
            uiState = uiState,
            activeRoutes = activeRoutes,
            entry = visibleEntry,
            onRefresh = onRefresh,
            onSelectRoute = onSelectRoute,
            onStartTrip = onStartTrip,
            onPreviewPassengerMap = onPreviewPassengerMap,
            onOpenCheckoutQr = onOpenCheckoutQr,
            onDismissStatus = onDismissStatus,
            onNavigateToHistory = onNavigateToHistory,
            modifier = modifier,
        )
    }

    uiState.previewPassenger?.let { passenger ->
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
                            routePath = activeEntry.route.routePath,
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DriverBookingsScreen(
    uiState: DriverTripsUIState,
    activeRoutes: List<DriverRouteWithBookings>,
    entry: DriverRouteWithBookings,
    onRefresh: () -> Unit,
    onSelectRoute: (Int) -> Unit,
    onStartTrip: () -> Unit,
    onPreviewPassengerMap: (DriverPassengerBooking) -> Unit,
    onOpenCheckoutQr: (Int) -> Unit,
    onDismissStatus: () -> Unit,
    onNavigateToHistory: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val route = entry.route
    val bookedCount = entry.passengers.size
    val expectedToCollectTotal = entry.passengers.sumOf { it.totalAmount }

    Column(modifier = modifier.fillMaxSize()) {
        TzotzilPatternBackground(
            style = TzotzilPatternStyle.INDIGO_SPLASH,
            fillMaxSize = false,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Pasajeros y Reservas",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                        )
                        Text(
                            text = "${route.originName} -> ${route.destinationName} (${RouteFormatters.formatKm(route.distanceKm)})",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.85f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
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
                            contentDescription = "Actualizar reservas",
                            tint = Color.White,
                        )
                    }
                }

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    SummaryStatPill(
                        text = "$bookedCount reservados",
                        containerColor = QuetzalTurquoise,
                        contentColor = Color.White,
                    )
                    SummaryStatPill(
                        text = "${RouteFormatters.formatMxn(expectedToCollectTotal)} por cobrar",
                        containerColor = IndigoMayaLight,
                        contentColor = IndigoMaya,
                    )
                    SummaryStatPill(
                        text = "${route.availableSeats} libres",
                        containerColor = ZinacantanPurple,
                        contentColor = Color.White,
                    )
                }

                if (activeRoutes.size > 1) {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        contentPadding = PaddingValues(vertical = 2.dp),
                    ) {
                        items(activeRoutes, key = { it.route.id }) { item ->
                            val selected = item.route.id == route.id
                            Surface(
                                color = if (selected) Color.White else Color.White.copy(alpha = 0.18f),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier.clickable { onSelectRoute(item.route.id) },
                            ) {
                                Text(
                                    text = "Ruta #${item.route.id}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (selected) IndigoMaya else Color.White,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                )
                            }
                        }
                    }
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
            Column(modifier = Modifier.fillMaxSize()) {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    uiState.statusMessage?.let { msg ->
                        item { KomonBeSuccessBanner(message = msg, onDismiss = onDismissStatus) }
                    }
                    uiState.error?.let { err ->
                        item { InlineErrorBanner(message = err) }
                    }

                    if (entry.passengers.isEmpty()) {
                        item {
                            Surface(
                                color = SurfaceCard,
                                shape = RoundedCornerShape(18.dp),
                                border = BorderStroke(1.dp, LightThreadOutline),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier.padding(20.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(
                                        text = "Esperando reservas de pasajeros",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = ObsidianInk,
                                    )
                                    Text(
                                        text = "Tu ruta está publicada y visible para pasajeros cercanos. Recibirás una notificación Push FCM en cuanto aparten asiento.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MountainSlate,
                                    )
                                }
                            }
                        }
                    } else {
                        items(entry.passengers, key = { it.bookingId }) { passenger ->
                            DriverBookingPassengerCard(
                                passenger = passenger,
                                onPreviewMap = { onPreviewPassengerMap(passenger) },
                                onCollectCodi = { onOpenCheckoutQr(passenger.bookingId) },
                            )
                        }
                    }
                }

                Surface(
                    color = SurfaceCard,
                    shadowElevation = 8.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Button(
                            onClick = onStartTrip,
                            enabled = !uiState.isUpdatingStatus,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = IndigoMaya,
                                contentColor = Color.White,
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
                                Icon(
                                    imageVector = Icons.Outlined.PlayArrow,
                                    contentDescription = null,
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Iniciar viaje ($bookedCount reservas • Push FCM)",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                        Text(
                            text = "Los cobros QR CoDi se activan cuando cada pasajero aborda",
                            style = MaterialTheme.typography.labelSmall,
                            color = MountainSlate,
                        )
                    }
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
) {
    val paid = passenger.status.equals("PAID", ignoreCase = true)
    Surface(
        color = SurfaceCard,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, LightThreadOutline),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(if (paid) JadeLight else IndigoMayaLight),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = computeInitials(passenger.passengerName),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (paid) OnJadeContainer else IndigoMaya,
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = passenger.passengerName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = ObsidianInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "1 asiento • Tramo ${RouteFormatters.formatKm(passenger.subDistanceKm)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MountainSlate,
                    )
                }
                Surface(
                    color = if (paid) JadeLight else TextileLilac,
                    shape = RoundedCornerShape(50),
                ) {
                    Text(
                        text = if (paid) "PAGADO" else "RESERVADO",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (paid) OnJadeContainer else OnTextileLilacContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = "• Sube: ${passenger.pickupLabel}",
                    style = MaterialTheme.typography.bodySmall,
                    color = ObsidianInk,
                )
                Text(
                    text = "• Baja: ${passenger.dropoffLabel}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MountainSlate,
                )
            }

            Surface(
                color = HighlandMist,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val appFee = (passenger.totalAmount - passenger.driverContribution).coerceAtLeast(0.0)
                    Text(
                        text = "Tu aportación: ${RouteFormatters.formatMxn(passenger.driverContribution)} • App: ${RouteFormatters.formatMxn(appFee)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MountainSlate,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = RouteFormatters.formatMxn(passenger.totalAmount),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = IndigoMaya,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = onPreviewMap,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, IndigoMaya),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 44.dp),
                ) {
                    Text(
                        text = "Ver punto en mapa",
                        color = IndigoMaya,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                    )
                }

                if (!paid) {
                    Button(
                        onClick = onCollectCodi,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = JadeLight,
                            contentColor = OnJadeContainer,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 44.dp),
                    ) {
                        Text(
                            text = "Cobro CoDi al subir",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DriverInProgressTripScreen(
    uiState: DriverTripsUIState,
    entry: DriverRouteWithBookings,
    onRefresh: () -> Unit,
    onCompleteTrip: () -> Unit,
    onOpenCheckoutQr: (Int) -> Unit,
    onDismissStatus: () -> Unit,
    onNavigateToHistory: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val route = entry.route
    val bookedCount = entry.passengers.size
    val paidCount = entry.passengers.count { it.status.equals("PAID", ignoreCase = true) }
    val originPoint = route.routePath.firstOrNull() ?: LatLngPoint(16.7530, -93.1157)
    val destPoint = route.routePath.lastOrNull() ?: LatLngPoint(16.6214, -93.0992)
    val sheetState = rememberStandardBottomSheetState(
        initialValue = SheetValue.Expanded,
        skipHiddenState = true,
    )
    val scaffoldState = rememberBottomSheetScaffoldState(bottomSheetState = sheetState)

    val nextPendingPassenger = entry.passengers.firstOrNull { !it.status.equals("PAID", ignoreCase = true) }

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
                            .heightIn(max = 390.dp)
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
                            Text(
                                text = "Pasajeros en este viaje",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = ObsidianInk,
                                modifier = Modifier.weight(1f),
                            )
                            Surface(
                                color = JadeLight,
                                shape = RoundedCornerShape(50),
                            ) {
                                Text(
                                    text = "Push FCM activo",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = OnJadeContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                )
                            }
                        }

                        uiState.statusMessage?.let { KomonBeSuccessBanner(it, onDismiss = onDismissStatus) }
                        uiState.error?.let { InlineErrorBanner(it) }

                        if (entry.passengers.isEmpty()) {
                            Text(
                                text = "No hay pasajeros reservados en este trayecto en curso.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MountainSlate,
                            )
                        } else {
                            entry.passengers.forEach { passenger ->
                                val isPaid = passenger.status.equals("PAID", ignoreCase = true)
                                Surface(
                                    color = if (isPaid) JadeLight.copy(alpha = 0.55f) else SurfaceCard,
                                    shape = RoundedCornerShape(16.dp),
                                    border = BorderStroke(
                                        width = 1.2.dp,
                                        color = if (isPaid) QuetzalTurquoise else IndigoMaya,
                                    ),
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
                                                    .size(40.dp)
                                                    .clip(CircleShape)
                                                    .background(if (isPaid) SurfaceCard else IndigoMayaLight),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Text(
                                                    text = computeInitials(passenger.passengerName),
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (isPaid) QuetzalTurquoise else IndigoMaya,
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "${passenger.passengerName} • ${RouteFormatters.formatKm(passenger.subDistanceKm)}",
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = ObsidianInk,
                                                )
                                                Text(
                                                    text = "${passenger.pickupLabel} -> ${passenger.dropoffLabel}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MountainSlate,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                            }
                                            Surface(
                                                color = if (isPaid) QuetzalTurquoise else TextileLilac,
                                                shape = RoundedCornerShape(50),
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                ) {
                                                    if (isPaid) {
                                                        Icon(
                                                            imageVector = Icons.Outlined.CheckCircle,
                                                            contentDescription = null,
                                                            tint = Color.White,
                                                            modifier = Modifier.size(14.dp),
                                                        )
                                                        Spacer(modifier = Modifier.width(4.dp))
                                                    }
                                                    Text(
                                                        text = if (isPaid) "PAGADO OK" else "POR ABORDAR",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontWeight = FontWeight.Bold,
                                                        color = if (isPaid) Color.White else OnTextileLilacContainer,
                                                    )
                                                }
                                            }
                                        }

                                        if (!isPaid) {
                                            Text(
                                                text = "Total proporcional a cobrar al subir: ${RouteFormatters.formatMxn(passenger.totalAmount)} MXN",
                                                style = MaterialTheme.typography.bodySmall,
                                                fontWeight = FontWeight.Medium,
                                                color = ObsidianInk,
                                            )
                                            KomonBePrimaryButton(
                                                text = "Generar QR CoDi (${RouteFormatters.formatMxn(passenger.totalAmount)} MXN)",
                                                onClick = { onOpenCheckoutQr(passenger.bookingId) },
                                            )
                                        } else {
                                            Text(
                                                text = "A bordo • ${RouteFormatters.formatMxn(passenger.totalAmount)} MXN acreditado",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = QuetzalTurquoise,
                                                fontWeight = FontWeight.SemiBold,
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.NotificationsActive,
                                contentDescription = null,
                                tint = QuetzalTurquoise,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Al acreditarse el CoDi, ambos recibirán notificación Push FCM.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MountainSlate,
                            )
                        }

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
                }
            }
        },
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize()) {
            KomonBeMapView(
                origin = originPoint,
                destination = destPoint,
                cameraFocusTrigger = uiState.cameraFocusTrigger,
                routePath = route.routePath,
                liveDriverPoint = uiState.liveDriverPoint ?: originPoint,
                extraPins = entry.passengers.map { passenger ->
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
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(QuetzalTurquoise),
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Viaje en curso • $paidCount de $bookedCount pagados",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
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
                    Spacer(modifier = Modifier.width(6.dp))
                    IconButton(
                        onClick = onNavigateToHistory,
                        modifier = Modifier.size(32.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.History,
                            contentDescription = "Historial de viajes",
                            tint = Color.White,
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    IconButton(
                        onClick = onRefresh,
                        modifier = Modifier.size(32.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Refresh,
                            contentDescription = "Actualizar viaje",
                            tint = Color.White,
                        )
                    }
                }
            }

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
private fun DriverBookingsPreview() {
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
                            originName = "Parque Central",
                            destinationName = "Terminal Sur",
                            encodedPolyline = "",
                            routePath = emptyList(),
                            distanceKm = 20.0,
                            durationSeconds = 1800,
                            departureTime = "2026-12-03T13:00:00Z",
                            estimatedArrivalTime = "2026-12-03T13:30:00Z",
                            totalSeatsOffered = 4,
                            availableSeats = 2,
                            fullRouteDriverContribution = 27.04,
                            fullRouteServiceFee = 2.70,
                            fullRouteSeatPrice = 29.74,
                            status = RouteStatus.ACTIVE,
                        ),
                        passengers = listOf(
                            DriverPassengerBooking(
                                bookingId = 45,
                                passengerName = "Ana López",
                                pickupLabel = "Parque Central",
                                dropoffLabel = "Plaza Cristal",
                                pickupPoint = LatLngPoint(16.7530, -93.1157),
                                dropoffPoint = LatLngPoint(16.7544, -93.1490),
                                subDistanceKm = 12.5,
                                driverContribution = 16.90,
                                totalAmount = 18.59,
                                status = "RESERVED",
                            ),
                        ),
                    ),
                ),
            ),
            onRefresh = {},
            onSelectRoute = {},
            onStartTrip = {},
            onCompleteTrip = {},
            onPreviewPassengerMap = {},
            onDismissPassengerPreview = {},
            onOpenCheckoutQr = {},
            onDismissStatus = {},
            onNavigateToExplore = {},
        )
    }
}

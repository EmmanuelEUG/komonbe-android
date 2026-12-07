package com.emma.proyects.komonbe.features.bookings.presentation.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.emma.proyects.komonbe.features.auth.domain.entities.UserRole
import com.emma.proyects.komonbe.features.auth.domain.entities.computeInitials
import com.emma.proyects.komonbe.features.auth.presentation.components.InlineErrorBanner
import com.emma.proyects.komonbe.features.auth.presentation.components.TzotzilGrecaBorder
import com.emma.proyects.komonbe.features.auth.presentation.components.TzotzilPatternBackground
import com.emma.proyects.komonbe.features.auth.presentation.components.TzotzilPatternStyle
import com.emma.proyects.komonbe.features.bookings.domain.entities.Booking
import com.emma.proyects.komonbe.features.bookings.domain.entities.BookingStatus
import com.emma.proyects.komonbe.features.bookings.presentation.viewmodels.TripHistoryViewModel
import com.emma.proyects.komonbe.features.routes.domain.entities.DriverPassengerBooking
import com.emma.proyects.komonbe.features.routes.domain.entities.DriverRouteWithBookings
import com.emma.proyects.komonbe.features.routes.domain.entities.LatLngPoint
import com.emma.proyects.komonbe.features.routes.domain.entities.RouteStatus
import com.emma.proyects.komonbe.features.routes.domain.entities.TripRoute
import com.emma.proyects.komonbe.features.routes.domain.utils.RouteFormatters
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
import com.emma.proyects.komonbe.ui.theme.OnJadeContainer
import com.emma.proyects.komonbe.ui.theme.OnTextileLilacContainer
import com.emma.proyects.komonbe.ui.theme.QuetzalTurquoise
import com.emma.proyects.komonbe.ui.theme.SurfaceCard
import com.emma.proyects.komonbe.ui.theme.TextileLilac

@Composable
fun TripHistoryScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: TripHistoryViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    if (uiState.role == null) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            CircularProgressIndicator(color = IndigoMaya)
        }
        return
    }

    TripHistoryContent(
        uiState = uiState,
        onSelectFilter = viewModel::selectFilter,
        onRefresh = viewModel::refresh,
        onNavigateBack = onNavigateBack,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TripHistoryContent(
    uiState: TripHistoryUIState,
    onSelectFilter: (TripHistoryFilter) -> Unit,
    onRefresh: () -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val role = uiState.role ?: return
    val subtitleText = if (role == UserRole.DRIVER) {
        "Conductor • ${uiState.totalCount} viajes registrados"
    } else {
        "Pasajero • ${uiState.totalCount} reservas registradas"
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Regresar",
                            tint = ObsidianInk,
                        )
                    }
                },
                title = {
                    Column {
                        Text(
                            text = "Historial de viajes",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = ObsidianInk,
                        )
                        Text(
                            text = subtitleText,
                            style = MaterialTheme.typography.bodySmall,
                            color = MountainSlate,
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = onRefresh,
                        enabled = !uiState.isLoading,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Refresh,
                            contentDescription = "Actualizar historial",
                            tint = IndigoMaya,
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = SurfaceCard,
                ),
            )
        },
    ) { innerPadding ->
        TzotzilPatternBackground(
            style = TzotzilPatternStyle.LIGHT_MIST,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                TzotzilGrecaBorder()

                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SurfaceCard.copy(alpha = 0.92f)),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(TripHistoryFilter.entries) { filter ->
                        val selected = uiState.selectedFilter == filter
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectFilter(filter) },
                            label = {
                                Text(
                                    text = filter.label,
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = IndigoMayaLight,
                                selectedLabelColor = IndigoMaya,
                                containerColor = HighlandMist,
                                labelColor = MountainSlate,
                            ),
                        )
                    }
                }

                if (uiState.isLoading && uiState.totalCount == 0) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            CircularProgressIndicator(color = IndigoMaya)
                            Text(
                                text = "Cargando historial de viajes...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MountainSlate,
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        if (uiState.isOfflineMode && role == UserRole.PASSENGER) {
                            item {
                                OfflineHistoryBanner()
                            }
                        }

                        uiState.error?.let { err ->
                            item { InlineErrorBanner(message = err) }
                        }

                        if (uiState.isFilteredListEmpty) {
                            item {
                                TripHistoryEmptyCard(
                                    filter = uiState.selectedFilter,
                                    onRefresh = onRefresh,
                                )
                            }
                        } else if (role == UserRole.DRIVER) {
                            items(uiState.filteredDriverRoutes, key = { it.route.id }) { entry ->
                                DriverHistoryCard(entry = entry)
                            }
                        } else {
                            items(uiState.filteredPassengerBookings, key = { it.bookingId }) { booking ->
                                PassengerHistoryCard(
                                    booking = booking,
                                    route = uiState.passengerRoutesById[booking.routeId],
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OfflineHistoryBanner() {
    Surface(
        color = TextileLilac,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, IndigoMayaLight),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = Icons.Outlined.CloudOff,
                contentDescription = null,
                tint = OnTextileLilacContainer,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = "Modo sin conexión: mostrando reservas guardadas localmente.",
                style = MaterialTheme.typography.bodySmall,
                color = OnTextileLilacContainer,
            )
        }
    }
}

@Composable
private fun DriverHistoryCard(entry: DriverRouteWithBookings) {
    val route = entry.route
    val (badgeBg, badgeFg) = routeStatusBadgeColors(route.status)
    val activePassengers = entry.activeBookings()
    val collectedAmount = activePassengers.sumOf { it.totalAmount }

    Surface(
        color = SurfaceCard,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, LightThreadOutline),
        shadowElevation = 1.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(IndigoMayaLight),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.DirectionsCar,
                        contentDescription = null,
                        tint = IndigoMaya,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = "${route.originName} → ${route.destinationName}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = ObsidianInk,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "Ruta #${route.id} • ${route.vehicleLabel}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MountainSlate,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    HistoryStatusPill(
                        label = route.status.label,
                        containerColor = badgeBg,
                        contentColor = badgeFg,
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Schedule,
                    contentDescription = null,
                    tint = MountainSlate,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = "Salida ${RouteFormatters.formatIsoClock(route.departureTime)} • Llegada ${RouteFormatters.formatIsoClock(route.estimatedArrivalTime)} • ${RouteFormatters.formatKm(route.distanceKm)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MountainSlate,
                )
            }

            Surface(
                color = HighlandMist,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, LightThreadOutline),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${activePassengers.size} de ${route.totalSeatsOffered} pasajeros",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = ObsidianInk,
                        )
                        Text(
                            text = "Tarifa ruta completa: ${RouteFormatters.formatMxn(route.fullRouteSeatPrice)} MXN",
                            style = MaterialTheme.typography.bodySmall,
                            color = MountainSlate,
                        )
                    }
                    Text(
                        text = RouteFormatters.formatMxn(collectedAmount),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = IndigoMaya,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }

            if (entry.passengers.isNotEmpty()) {
                HorizontalDivider(color = LightThreadOutline.copy(alpha = 0.6f))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    entry.passengers.forEach { passenger ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = passenger.passengerName,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = ObsidianInk,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${passenger.status} • ${RouteFormatters.formatMxn(passenger.totalAmount)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MountainSlate,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PassengerHistoryCard(
    booking: Booking,
    route: TripRoute?,
) {
    val (badgeLabel, badgeColors) = resolvePassengerHistoryBadge(booking, route)
    val (badgeBg, badgeFg) = badgeColors

    Surface(
        color = SurfaceCard,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, LightThreadOutline),
        shadowElevation = 1.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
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
                        .background(IndigoMayaLight),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = computeInitials(booking.driverName),
                        style = MaterialTheme.typography.titleSmall,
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
                        text = route?.let { "${it.originName} → ${it.destinationName}" } ?: booking.driverName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = ObsidianInk,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = if (route != null) {
                            "${booking.driverName} • ${booking.vehicleLabel}"
                        } else {
                            booking.vehicleLabel
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MountainSlate,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    HistoryStatusPill(
                        label = badgeLabel,
                        containerColor = badgeBg,
                        contentColor = badgeFg,
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Schedule,
                    contentDescription = null,
                    tint = MountainSlate,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = "Reserva #${booking.bookingId} • Sube ${RouteFormatters.formatIsoClock(booking.estimatedPickupTime)} • Baja ${RouteFormatters.formatIsoClock(booking.estimatedDropoffTime)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MountainSlate,
                )
            }

            if (route?.status == RouteStatus.COMPLETED || route?.status == RouteStatus.CANCELLED || booking.status == BookingStatus.REFUNDED) {
                Text(
                    text = "Pago: ${booking.status.label}",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MountainSlate,
                )
            }

            booking.refundReference?.takeIf { it.isNotBlank() }?.let { refundRef ->
                Text(
                    text = "Reembolso CoDi: $refundRef",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = QuetzalTurquoise,
                )
            }

            booking.codiReference?.takeIf { it.isNotBlank() }?.let { ref ->
                Text(
                    text = "Comprobante CoDi: $ref",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = QuetzalTurquoise,
                )
            }

            Surface(
                color = HighlandMist,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, LightThreadOutline),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Tramo ${RouteFormatters.formatKm(booking.subDistanceKm)}",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = ObsidianInk,
                        )
                        Text(
                            text = "Conductor: ${RouteFormatters.formatMxn(booking.driverContribution)} + App: ${RouteFormatters.formatMxn(booking.serviceFee)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MountainSlate,
                        )
                    }
                    Text(
                        text = "${RouteFormatters.formatMxn(booking.amount)} MXN",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = IndigoMaya,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }
        }
    }
}

@Composable
private fun TripHistoryEmptyCard(
    filter: TripHistoryFilter,
    onRefresh: () -> Unit,
) {
    Surface(
        color = SurfaceCard,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, LightThreadOutline),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                imageVector = Icons.Outlined.History,
                contentDescription = null,
                tint = IndigoMaya,
                modifier = Modifier.size(40.dp),
            )
            Text(
                text = when (filter) {
                    TripHistoryFilter.ALL -> "Aún no tienes viajes en tu historial"
                    TripHistoryFilter.ACTIVE -> "No hay viajes activos en este momento"
                    TripHistoryFilter.FINISHED -> "No tienes viajes finalizados o cancelados"
                },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = ObsidianInk,
            )
            Text(
                text = "Aquí aparecerán todos tus viajes compartidos, incluidos los finalizados y comprobantes CoDi.",
                style = MaterialTheme.typography.bodySmall,
                color = MountainSlate,
            )
            OutlinedButton(
                onClick = onRefresh,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Actualizar", color = IndigoMaya)
            }
        }
    }
}

private fun routeStatusBadgeColors(status: RouteStatus): Pair<Color, Color> = when (status) {
    RouteStatus.IN_PROGRESS -> QuetzalTurquoise to Color.White
    RouteStatus.CANCELLED -> AlertRedContainer to OnAlertRedContainer
    RouteStatus.COMPLETED -> JadeLight to OnJadeContainer
    RouteStatus.ACTIVE, RouteStatus.FULL -> TextileLilac to OnTextileLilacContainer
}

private fun resolvePassengerHistoryBadge(
    booking: Booking,
    route: TripRoute?,
): Pair<String, Pair<Color, Color>> = when {
    booking.status == BookingStatus.CANCELLED || booking.status == BookingStatus.FAILED ->
        booking.status.label to bookingStatusBadgeColors(booking.status)
    route?.status == RouteStatus.CANCELLED ->
        "Ruta Cancelada" to (AlertRedContainer to OnAlertRedContainer)
    route?.status == RouteStatus.COMPLETED ->
        "Viaje Finalizado" to (JadeLight to OnJadeContainer)
    else ->
        booking.status.label to bookingStatusBadgeColors(booking.status)
}

private fun bookingStatusBadgeColors(status: BookingStatus): Pair<Color, Color> = when (status) {
    BookingStatus.PAID, BookingStatus.REFUNDED -> JadeLight to OnJadeContainer
    BookingStatus.CANCELLED, BookingStatus.FAILED -> AlertRedContainer to OnAlertRedContainer
    BookingStatus.REFUND_PENDING -> IndigoMayaLight to IndigoMaya
    BookingStatus.RESERVED, BookingStatus.PENDING_PAYMENT -> TextileLilac to OnTextileLilacContainer
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun TripHistoryDriverPreview() {
    KomonBeTheme {
        TripHistoryContent(
            uiState = TripHistoryUIState(
                role = UserRole.DRIVER,
                isLoading = false,
                driverRoutes = listOf(
                    DriverRouteWithBookings(
                        route = TripRoute(
                            id = 14,
                            driverId = 1,
                            driverName = "Emmanuel Urbina",
                            vehicleLabel = "Nissan Versa • ABC-123-D",
                            originName = "Parque Central",
                            destinationName = "UPChiapas Suchiapa",
                            encodedPolyline = "",
                            routePath = emptyList(),
                            distanceKm = 21.4,
                            durationSeconds = 1800,
                            departureTime = "2026-12-07T07:00:00Z",
                            estimatedArrivalTime = "2026-12-07T07:30:00Z",
                            totalSeatsOffered = 4,
                            availableSeats = 2,
                            fullRouteDriverContribution = 30.0,
                            fullRouteServiceFee = 3.0,
                            fullRouteSeatPrice = 33.0,
                            status = RouteStatus.COMPLETED,
                        ),
                        passengers = listOf(
                            DriverPassengerBooking(
                                bookingId = 90,
                                passengerName = "Ana López",
                                pickupLabel = "Terán",
                                dropoffLabel = "UPChiapas",
                                pickupPoint = LatLngPoint(16.75, -93.14),
                                dropoffPoint = LatLngPoint(16.61, -93.09),
                                subDistanceKm = 18.0,
                                driverContribution = 24.30,
                                totalAmount = 26.73,
                                status = "PAID",
                            ),
                        ),
                    ),
                ),
            ),
            onSelectFilter = {},
            onRefresh = {},
            onNavigateBack = {},
        )
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun TripHistoryPassengerPreview() {
    KomonBeTheme {
        TripHistoryContent(
            uiState = TripHistoryUIState(
                role = UserRole.PASSENGER,
                isLoading = false,
                passengerBookings = listOf(
                    Booking(
                        bookingId = 204,
                        routeId = 14,
                        subDistanceKm = 14.2,
                        amount = 21.10,
                        driverContribution = 19.18,
                        serviceFee = 1.92,
                        status = BookingStatus.PAID,
                        driverName = "Carlos Pérez",
                        vehicleLabel = "Chevrolet Aveo • XYZ-987-A",
                        estimatedPickupTime = "2026-12-07T07:10:00Z",
                        estimatedDropoffTime = "2026-12-07T07:32:00Z",
                        pickupPoint = LatLngPoint(16.75, -93.14),
                        dropoffPoint = LatLngPoint(16.61, -93.09),
                        codiReference = "CODI-2026-00942",
                    ),
                ),
            ),
            onSelectFilter = {},
            onRefresh = {},
            onNavigateBack = {},
        )
    }
}

@Composable
private fun HistoryStatusPill(
    label: String,
    containerColor: Color,
    contentColor: Color,
) {
    Surface(
        color = containerColor,
        shape = RoundedCornerShape(50),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
    }
}

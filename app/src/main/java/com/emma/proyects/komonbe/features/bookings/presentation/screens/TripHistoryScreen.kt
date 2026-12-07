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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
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
import com.emma.proyects.komonbe.features.bookings.presentation.viewmodels.DriverTripsViewModel
import com.emma.proyects.komonbe.features.bookings.presentation.viewmodels.PassengerTripsViewModel
import com.emma.proyects.komonbe.features.routes.domain.entities.DriverPassengerBooking
import com.emma.proyects.komonbe.features.routes.domain.entities.DriverRouteWithBookings
import com.emma.proyects.komonbe.features.routes.domain.entities.LatLngPoint
import com.emma.proyects.komonbe.features.routes.domain.entities.RouteStatus
import com.emma.proyects.komonbe.features.routes.domain.entities.TripRoute
import com.emma.proyects.komonbe.features.routes.domain.utils.RouteFormatters
import com.emma.proyects.komonbe.features.routes.presentation.viewmodels.ExploreViewModel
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
import com.emma.proyects.komonbe.ui.theme.OnJadeContainer
import com.emma.proyects.komonbe.ui.theme.OnTextileLilacContainer
import com.emma.proyects.komonbe.ui.theme.QuetzalTurquoise
import com.emma.proyects.komonbe.ui.theme.SurfaceCard
import com.emma.proyects.komonbe.ui.theme.TextileLilac

private val FINISHED_OR_CANCELLED_STATUSES = setOf("FINALIZADA", "COMPLETED", "CANCELLED")

enum class TripHistoryFilter(val label: String) {
    ALL("Todos"),
    ACTIVE("Activos"),
    FINISHED("Finalizados"),
}

@Composable
fun TripHistoryScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    exploreViewModel: ExploreViewModel = hiltViewModel(),
) {
    val role by exploreViewModel.userRole.collectAsStateWithLifecycle()

    when (role) {
        UserRole.DRIVER -> {
            val driverViewModel: DriverTripsViewModel = hiltViewModel()
            val driverState by driverViewModel.uiState.collectAsStateWithLifecycle()
            TripHistoryContent(
                role = UserRole.DRIVER,
                driverRoutes = driverState.routes,
                passengerBookings = emptyList(),
                isLoading = driverState.isLoading,
                error = driverState.error,
                onRefresh = driverViewModel::refreshRoutes,
                onNavigateBack = onNavigateBack,
                modifier = modifier,
            )
        }
        UserRole.PASSENGER -> {
            val passengerViewModel: PassengerTripsViewModel = hiltViewModel()
            val passengerState by passengerViewModel.uiState.collectAsStateWithLifecycle()
            TripHistoryContent(
                role = UserRole.PASSENGER,
                driverRoutes = emptyList(),
                passengerBookings = passengerState.bookings,
                isLoading = passengerState.isLoading,
                error = passengerState.error,
                onRefresh = passengerViewModel::refreshBookings,
                onNavigateBack = onNavigateBack,
                modifier = modifier,
            )
        }
        null -> Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            CircularProgressIndicator(color = IndigoMaya)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TripHistoryContent(
    role: UserRole,
    driverRoutes: List<DriverRouteWithBookings>,
    passengerBookings: List<Booking>,
    isLoading: Boolean,
    error: String?,
    onRefresh: () -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedFilter by rememberSaveable { mutableStateOf(TripHistoryFilter.ALL) }

    val filteredDriverRoutes = when (selectedFilter) {
        TripHistoryFilter.ALL -> driverRoutes
        TripHistoryFilter.ACTIVE -> driverRoutes.filter { !isFinishedOrCancelledRoute(it.route) }
        TripHistoryFilter.FINISHED -> driverRoutes.filter { isFinishedOrCancelledRoute(it.route) }
    }

    val filteredPassengerBookings = when (selectedFilter) {
        TripHistoryFilter.ALL -> passengerBookings
        TripHistoryFilter.ACTIVE -> passengerBookings.filter { !isFinishedOrCancelledBooking(it) }
        TripHistoryFilter.FINISHED -> passengerBookings.filter { isFinishedOrCancelledBooking(it) }
    }

    val totalCount = if (role == UserRole.DRIVER) driverRoutes.size else passengerBookings.size
    val subtitleText = if (role == UserRole.DRIVER) {
        "Conductor • $totalCount viajes registrados"
    } else {
        "Pasajero • $totalCount reservas registradas"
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
                        enabled = !isLoading,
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
                        val selected = selectedFilter == filter
                        FilterChip(
                            selected = selected,
                            onClick = { selectedFilter = filter },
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

                val isListEmpty = if (role == UserRole.DRIVER) {
                    filteredDriverRoutes.isEmpty()
                } else {
                    filteredPassengerBookings.isEmpty()
                }

                if (isLoading && totalCount == 0) {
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
                        error?.let { err ->
                            item { InlineErrorBanner(message = err) }
                        }

                        if (isListEmpty) {
                            item {
                                TripHistoryEmptyCard(
                                    filter = selectedFilter,
                                    onRefresh = onRefresh,
                                )
                            }
                        } else if (role == UserRole.DRIVER) {
                            items(filteredDriverRoutes, key = { it.route.id }) { entry ->
                                DriverHistoryCard(entry = entry)
                            }
                        } else {
                            items(filteredPassengerBookings, key = { it.bookingId }) { booking ->
                                PassengerHistoryCard(booking = booking)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DriverHistoryCard(entry: DriverRouteWithBookings) {
    val route = entry.route
    val (badgeBg, badgeFg) = routeStatusBadgeColors(route.status)
    val activePassengers = entry.passengers.filter {
        !it.status.equals("CANCELLED", ignoreCase = true)
    }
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
                Column(modifier = Modifier.weight(1f)) {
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
                }
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    color = badgeBg,
                    shape = RoundedCornerShape(50),
                ) {
                    Text(
                        text = route.status.label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = badgeFg,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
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
private fun PassengerHistoryCard(booking: Booking) {
    val (badgeBg, badgeFg) = bookingStatusBadgeColors(booking.status)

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
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    color = badgeBg,
                    shape = RoundedCornerShape(50),
                ) {
                    Text(
                        text = booking.status.label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = badgeFg,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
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

private fun isFinishedOrCancelledRoute(route: TripRoute): Boolean {
    val name = route.status.name.uppercase()
    val label = route.status.label.uppercase()
    return name in FINISHED_OR_CANCELLED_STATUSES || label in FINISHED_OR_CANCELLED_STATUSES
}

private fun isFinishedOrCancelledBooking(booking: Booking): Boolean {
    val name = booking.status.name.uppercase()
    val label = booking.status.label.uppercase()
    return name in FINISHED_OR_CANCELLED_STATUSES || label in FINISHED_OR_CANCELLED_STATUSES
}

private fun routeStatusBadgeColors(status: RouteStatus): Pair<Color, Color> {
    val name = status.name.uppercase()
    val label = status.label.uppercase()
    return when {
        status == RouteStatus.IN_PROGRESS -> QuetzalTurquoise to Color.White
        name == "CANCELLED" || label == "CANCELLED" -> AlertRedContainer to OnAlertRedContainer
        status == RouteStatus.COMPLETED || name == "FINALIZADA" || label == "FINALIZADA" ->
            JadeLight to OnJadeContainer
        else -> TextileLilac to OnTextileLilacContainer
    }
}

private fun bookingStatusBadgeColors(status: BookingStatus): Pair<Color, Color> {
    val name = status.name.uppercase()
    val label = status.label.uppercase()
    return when {
        status == BookingStatus.PAID -> JadeLight to OnJadeContainer
        status == BookingStatus.CANCELLED || status == BookingStatus.FAILED ->
            AlertRedContainer to AlertRed
        name == "COMPLETED" || name == "FINALIZADA" || label == "FINALIZADA" ->
            IndigoMayaLight to IndigoMaya
        else -> TextileLilac to OnTextileLilacContainer
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun TripHistoryDriverPreview() {
    KomonBeTheme {
        TripHistoryContent(
            role = UserRole.DRIVER,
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
                        distanceKm = 18.4,
                        durationSeconds = 1620,
                        departureTime = "2026-12-06T07:30:00Z",
                        estimatedArrivalTime = "2026-12-06T07:57:00Z",
                        totalSeatsOffered = 4,
                        availableSeats = 2,
                        fullRouteDriverContribution = 25.00,
                        fullRouteServiceFee = 2.50,
                        fullRouteSeatPrice = 27.50,
                        status = RouteStatus.ACTIVE,
                    ),
                    passengers = listOf(
                        DriverPassengerBooking(
                            bookingId = 51,
                            passengerName = "Ana López",
                            pickupLabel = "Parque Central",
                            dropoffLabel = "Plaza Cristal",
                            pickupPoint = LatLngPoint(16.7530, -93.1157),
                            dropoffPoint = LatLngPoint(16.7544, -93.1490),
                            subDistanceKm = 10.2,
                            driverContribution = 15.00,
                            totalAmount = 16.50,
                            status = "RESERVED",
                        ),
                    ),
                ),
                DriverRouteWithBookings(
                    route = TripRoute(
                        id = 10,
                        driverId = 1,
                        driverName = "Emmanuel Urbina",
                        vehicleLabel = "Nissan Versa • ABC-123-D",
                        originName = "Terminal Sur",
                        destinationName = "Centro Tuxtla",
                        encodedPolyline = "",
                        routePath = emptyList(),
                        distanceKm = 15.0,
                        durationSeconds = 1400,
                        departureTime = "2026-12-03T13:00:00Z",
                        estimatedArrivalTime = "2026-12-03T13:24:00Z",
                        totalSeatsOffered = 4,
                        availableSeats = 0,
                        fullRouteDriverContribution = 22.00,
                        fullRouteServiceFee = 2.20,
                        fullRouteSeatPrice = 24.20,
                        status = RouteStatus.COMPLETED,
                    ),
                    passengers = listOf(
                        DriverPassengerBooking(
                            bookingId = 39,
                            passengerName = "Carlos Gómez",
                            pickupLabel = "Terminal Sur",
                            dropoffLabel = "Parque Marimba",
                            pickupPoint = LatLngPoint(16.6214, -93.0992),
                            dropoffPoint = LatLngPoint(16.7530, -93.1157),
                            subDistanceKm = 15.0,
                            driverContribution = 22.00,
                            totalAmount = 24.20,
                            status = "PAID",
                        ),
                    ),
                ),
            ),
            passengerBookings = emptyList(),
            isLoading = false,
            error = null,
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
            role = UserRole.PASSENGER,
            driverRoutes = emptyList(),
            passengerBookings = listOf(
                Booking(
                    bookingId = 48,
                    routeId = 14,
                    subDistanceKm = 12.5,
                    amount = 18.59,
                    driverContribution = 16.90,
                    serviceFee = 1.69,
                    status = BookingStatus.RESERVED,
                    driverName = "Emmanuel Urbina",
                    vehicleLabel = "Nissan Versa Gris • ABC-123-D",
                    estimatedPickupTime = "2026-12-06T07:30:00Z",
                    estimatedDropoffTime = "2026-12-06T07:55:00Z",
                    pickupPoint = LatLngPoint(16.7530, -93.1157),
                    dropoffPoint = LatLngPoint(16.7544, -93.1490),
                    codiReference = null,
                ),
                Booking(
                    bookingId = 34,
                    routeId = 10,
                    subDistanceKm = 15.0,
                    amount = 24.20,
                    driverContribution = 22.00,
                    serviceFee = 2.20,
                    status = BookingStatus.PAID,
                    driverName = "María Fernanda Ruiz",
                    vehicleLabel = "Chevrolet Aveo • XYZ-789-A",
                    estimatedPickupTime = "2026-12-03T13:00:00Z",
                    estimatedDropoffTime = "2026-12-03T13:24:00Z",
                    pickupPoint = LatLngPoint(16.6214, -93.0992),
                    dropoffPoint = LatLngPoint(16.7530, -93.1157),
                    codiReference = "KMB-94821",
                ),
                Booking(
                    bookingId = 29,
                    routeId = 8,
                    subDistanceKm = 8.0,
                    amount = 13.20,
                    driverContribution = 12.00,
                    serviceFee = 1.20,
                    status = BookingStatus.CANCELLED,
                    driverName = "Luis Morales",
                    vehicleLabel = "Volkswagen Vento • DEF-456-C",
                    estimatedPickupTime = "2026-12-01T09:00:00Z",
                    estimatedDropoffTime = "2026-12-01T09:18:00Z",
                    pickupPoint = null,
                    dropoffPoint = null,
                    codiReference = null,
                ),
            ),
            isLoading = false,
            error = null,
            onRefresh = {},
            onNavigateBack = {},
        )
    }
}

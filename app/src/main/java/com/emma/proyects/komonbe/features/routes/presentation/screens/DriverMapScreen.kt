package com.emma.proyects.komonbe.features.routes.presentation.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddLocationAlt
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.EventSeat
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.SwapVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomSheetScaffold
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.material3.rememberStandardBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import com.emma.proyects.komonbe.core.permissions.rememberLocationPermissionRequester
import com.emma.proyects.komonbe.features.auth.presentation.components.InlineErrorBanner
import com.emma.proyects.komonbe.features.auth.presentation.components.KomonBePrimaryButton
import com.emma.proyects.komonbe.features.auth.presentation.components.KomonBeSuccessBanner
import com.emma.proyects.komonbe.features.auth.presentation.components.TzotzilPatternBackground
import com.emma.proyects.komonbe.features.auth.presentation.components.TzotzilPatternStyle
import com.emma.proyects.komonbe.features.routes.domain.entities.LatLngPoint
import com.emma.proyects.komonbe.features.routes.domain.entities.PlacePreset
import com.emma.proyects.komonbe.features.routes.domain.entities.RoutePreview
import com.emma.proyects.komonbe.features.routes.domain.utils.RouteFormatters
import com.emma.proyects.komonbe.features.routes.presentation.components.CompactFilterPill
import com.emma.proyects.komonbe.features.routes.presentation.components.KomonBeMapView
import com.emma.proyects.komonbe.features.routes.presentation.components.MapPinOverlay
import com.emma.proyects.komonbe.features.routes.presentation.components.PlacePresetsRow
import com.emma.proyects.komonbe.features.routes.presentation.components.PointSelectorField
import com.emma.proyects.komonbe.features.routes.presentation.viewmodels.DriverMapViewModel
import com.emma.proyects.komonbe.ui.theme.AlertRed
import com.emma.proyects.komonbe.ui.theme.HighlandMist
import com.emma.proyects.komonbe.ui.theme.IndigoMaya
import com.emma.proyects.komonbe.ui.theme.IndigoMayaLight
import com.emma.proyects.komonbe.ui.theme.KomonBeTheme
import com.emma.proyects.komonbe.ui.theme.LightThreadOutline
import com.emma.proyects.komonbe.ui.theme.MountainSlate
import com.emma.proyects.komonbe.ui.theme.ObsidianInk
import com.emma.proyects.komonbe.ui.theme.OnIndigoMayaContainer
import com.emma.proyects.komonbe.ui.theme.QuetzalTurquoise
import com.emma.proyects.komonbe.ui.theme.SurfaceCard
import kotlinx.coroutines.launch

@Composable
fun DriverMapScreen(
    onNavigateToTrips: () -> Unit,
    onNavigateToProfile: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DriverMapViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val requestLocationPermission = rememberLocationPermissionRequester(
        autoRequestOnEnter = true,
    ) {
        viewModel.initializeOriginWithGps()
    }

    LaunchedEffect(uiState.publishedRoute?.id) {
        if (uiState.publishedRoute != null) {
            viewModel.consumePublishedRoute()
            onNavigateToTrips()
        }
    }

    DriverMapContent(
        uiState = uiState,
        onSelectDriverTarget = viewModel::selectDriverTarget,
        onMapTap = viewModel::onMapTapped,
        onOriginDragged = viewModel::onOriginDragged,
        onDestinationDragged = viewModel::onDestinationDragged,
        onWaypointDragged = viewModel::onWaypointDragged,
        onWaypointPinTapped = viewModel::onWaypointPinTapped,
        onAddWaypoint = viewModel::addWaypoint,
        onRemoveWaypoint = viewModel::removeWaypoint,
        onSelectPreset = viewModel::selectPreset,
        onSwapPoints = viewModel::swapOriginAndDestination,
        onCenterGpsClick = {
            viewModel.onCenterMapOnGps()
            requestLocationPermission()
        },
        onDepartureTimeSelected = viewModel::onDepartureTimeSelected,
        onSeatsSelected = viewModel::onSeatsSelected,
        onDismissInfoNotice = viewModel::dismissInfoNotice,
        onPublishClick = viewModel::publishRoute,
        onNavigateToTrips = onNavigateToTrips,
        onNavigateToProfile = onNavigateToProfile,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DriverMapContent(
    uiState: DriverMapUIState,
    onSelectDriverTarget: (DriverPointTarget) -> Unit,
    onMapTap: (LatLngPoint) -> Unit,
    onOriginDragged: (LatLngPoint) -> Unit,
    onDestinationDragged: (LatLngPoint) -> Unit,
    onWaypointDragged: (String, LatLngPoint) -> Unit,
    onWaypointPinTapped: (String) -> Unit,
    onAddWaypoint: () -> Unit,
    onRemoveWaypoint: (Int) -> Unit,
    onSelectPreset: (PlacePreset) -> Unit,
    onSwapPoints: () -> Unit,
    onCenterGpsClick: () -> Unit,
    onDepartureTimeSelected: (Int, Int) -> Unit,
    onSeatsSelected: (Int) -> Unit,
    onDismissInfoNotice: () -> Unit,
    onPublishClick: () -> Unit,
    onNavigateToTrips: () -> Unit,
    onNavigateToProfile: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showTimePicker by rememberSaveable { mutableStateOf(false) }
    var seatsMenuExpanded by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()
    val sheetState = rememberStandardBottomSheetState(
        initialValue = SheetValue.Expanded,
        skipHiddenState = true,
    )
    val scaffoldState = rememberBottomSheetScaffoldState(bottomSheetState = sheetState)
    val sheetExpanded = sheetState.targetValue == SheetValue.Expanded ||
        sheetState.currentValue == SheetValue.Expanded

    BottomSheetScaffold(
        modifier = modifier.fillMaxSize(),
        scaffoldState = scaffoldState,
        sheetPeekHeight = 104.dp,
        sheetSwipeEnabled = true,
        sheetDragHandle = null,
        sheetShape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        sheetContainerColor = SurfaceCard,
        sheetShadowElevation = 10.dp,
        sheetContent = {
            TzotzilPatternBackground(
                style = TzotzilPatternStyle.LIGHT_MIST,
                fillMaxSize = false,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 460.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .size(width = 40.dp, height = 4.dp)
                            .clip(RoundedCornerShape(50))
                            .background(LightThreadOutline),
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                coroutineScope.launch {
                                    if (sheetExpanded) sheetState.partialExpand() else sheetState.expand()
                                }
                            },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Publicar viaje para hoy",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = ObsidianInk,
                            modifier = Modifier.weight(1f),
                        )
                        IconButton(
                            onClick = {
                                coroutineScope.launch {
                                    if (sheetExpanded) sheetState.partialExpand() else sheetState.expand()
                                }
                            },
                            modifier = Modifier.size(36.dp),
                        ) {
                            Icon(
                                imageVector = if (sheetExpanded) {
                                    Icons.Outlined.ExpandMore
                                } else {
                                    Icons.Outlined.ExpandLess
                                },
                                contentDescription = if (sheetExpanded) "Minimizar panel" else "Expandir panel",
                                tint = MountainSlate,
                            )
                        }
                    }

                    val originDisplayLabel = if (uiState.isResolvingOrigin) {
                        "Buscando dirección..."
                    } else {
                        uiState.originLabel
                    }
                    val destinationDisplayLabel = if (uiState.isResolvingDestination) {
                        "Buscando dirección..."
                    } else {
                        uiState.destinationLabel
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        PointSelectorField(
                            pointTag = "Or",
                            dotColor = QuetzalTurquoise,
                            label = "Origen: $originDisplayLabel",
                            selected = uiState.activeDriverTarget == DriverPointTarget.Origin,
                            onClick = { onSelectDriverTarget(DriverPointTarget.Origin) },
                            modifier = Modifier.weight(1f),
                        )
                        IconButton(
                            onClick = onSwapPoints,
                            modifier = Modifier.size(40.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.SwapVert,
                                contentDescription = "Intercambiar origen y destino",
                                tint = IndigoMaya,
                            )
                        }
                    }

                    uiState.waypoints.forEachIndexed { index, wp ->
                        val isSelected = (uiState.activeDriverTarget as? DriverPointTarget.Waypoint)?.index == index
                        val wpDisplay = if (wp.isResolving) "Buscando dirección..." else wp.label
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            PointSelectorField(
                                pointTag = wp.letter.toString(),
                                dotColor = IndigoMaya,
                                label = "Punto ${wp.letter}: $wpDisplay",
                                selected = isSelected,
                                onClick = { onSelectDriverTarget(DriverPointTarget.Waypoint(index)) },
                                modifier = Modifier.weight(1f),
                            )
                            IconButton(
                                onClick = { onRemoveWaypoint(index) },
                                modifier = Modifier.size(40.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Close,
                                    contentDescription = "Quitar punto ${wp.letter}",
                                    tint = MountainSlate,
                                )
                            }
                        }
                    }

                    PointSelectorField(
                        pointTag = "Ds",
                        dotColor = AlertRed,
                        label = "Destino: $destinationDisplayLabel",
                        selected = uiState.activeDriverTarget == DriverPointTarget.Destination,
                        onClick = { onSelectDriverTarget(DriverPointTarget.Destination) },
                        modifier = Modifier.fillMaxWidth(),
                    )

                    if (uiState.canAddWaypoint) {
                        OutlinedButton(
                            onClick = onAddWaypoint,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, IndigoMaya.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 42.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.AddLocationAlt,
                                contentDescription = null,
                                tint = IndigoMaya,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Agregar punto extra ${uiState.nextWaypointLetter} (desvío)",
                                style = MaterialTheme.typography.labelLarge,
                                color = IndigoMaya,
                            )
                        }
                    }

                    Text(
                        text = "Arrastra cualquier pin en el mapa o tócalo y pulsa a donde moverlo.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MountainSlate,
                    )

                    AnimatedVisibility(visible = uiState.infoNotice != null) {
                        KomonBeSuccessBanner(
                            message = uiState.infoNotice.orEmpty(),
                            onDismiss = onDismissInfoNotice,
                        )
                    }

                    PlacePresetsRow(
                        presets = uiState.presets,
                        originLabel = uiState.originLabel,
                        destinationLabel = uiState.destinationLabel,
                        onSelectPreset = onSelectPreset,
                    )

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        CompactFilterPill(
                            icon = Icons.Outlined.Schedule,
                            text = "Salida: ${uiState.formattedDepartureTime}",
                            onClick = { showTimePicker = true },
                        )

                        Box {
                            CompactFilterPill(
                                icon = Icons.Outlined.EventSeat,
                                text = "${uiState.availableSeats} ${if (uiState.availableSeats == 1) "Asiento" else "Asientos"}",
                                onClick = { seatsMenuExpanded = true },
                            )
                            DropdownMenu(
                                expanded = seatsMenuExpanded,
                                onDismissRequest = { seatsMenuExpanded = false },
                            ) {
                                (1..4).forEach { count ->
                                    DropdownMenuItem(
                                        text = { Text("$count ${if (count == 1) "asiento" else "asientos"}") },
                                        onClick = {
                                            seatsMenuExpanded = false
                                            onSeatsSelected(count)
                                        },
                                    )
                                }
                            }
                        }
                    }

                    if (uiState.isPreviewLoading) {
                        LinearProgressIndicator(
                            modifier = Modifier.fillMaxWidth(),
                            color = IndigoMaya,
                        )
                    }

                    Surface(
                        color = IndigoMayaLight,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, LightThreadOutline),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            val distLabel = if (uiState.distanceKm > 0.0) {
                                RouteFormatters.formatKm(uiState.distanceKm)
                            } else {
                                "calculando"
                            }
                            Text(
                                text = "Distancia: $distLabel • Llegada est.: ${uiState.formattedEstimatedArrival}",
                                style = MaterialTheme.typography.bodySmall,
                                color = ObsidianInk,
                            )
                            val maxFareLabel = uiState.preview?.totalSeatPrice?.let {
                                "${RouteFormatters.formatMxn(it)} MXN"
                            } ?: "Según trayecto"
                            Text(
                                text = "Máx. trayecto completo: $maxFareLabel",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = ObsidianInk,
                            )
                            Text(
                                text = "Subtramos pagan según distancia ($6.76/km ÷ ${uiState.prorationDivisor})",
                                style = MaterialTheme.typography.labelSmall,
                                color = MountainSlate,
                            )
                        }
                    }

                    uiState.error?.let { err ->
                        InlineErrorBanner(message = err)
                    }

                    KomonBePrimaryButton(
                        text = "Publicar ruta compartida",
                        onClick = onPublishClick,
                        isLoading = uiState.isPublishing,
                    )
                }
            }
        },
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize()) {
            val defaultSegments = buildList {
                add(uiState.originPoint)
                uiState.waypoints.forEach { add(it.point) }
                add(uiState.destinationPoint)
            }
            KomonBeMapView(
                origin = uiState.originPoint,
                destination = uiState.destinationPoint,
                cameraFocusTrigger = uiState.cameraFocusTrigger,
                onMapTap = onMapTap,
                routePath = uiState.preview?.routePath ?: defaultSegments,
                extraPins = uiState.waypoints.map { wp ->
                    MapPinOverlay(
                        point = wp.point,
                        badge = wp.letter.toString(),
                        title = "Punto ${wp.letter}: ${wp.label}",
                        id = wp.letter.toString(),
                        draggable = true,
                    )
                },
                originBadge = "Or",
                destinationBadge = "Ds",
                draggableMarkers = true,
                onOriginMoved = onOriginDragged,
                onDestinationMoved = onDestinationDragged,
                onOriginTap = { onSelectDriverTarget(DriverPointTarget.Origin) },
                onDestinationTap = { onSelectDriverTarget(DriverPointTarget.Destination) },
                onExtraPinMoved = onWaypointDragged,
                onExtraPinTap = onWaypointPinTapped,
                modifier = Modifier.fillMaxSize(),
            )

            Surface(
                color = SurfaceCard,
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, LightThreadOutline),
                shadowElevation = 6.dp,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 10.dp)
                    .fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Surface(
                        color = IndigoMayaLight,
                        shape = RoundedCornerShape(50),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.DirectionsCar,
                                contentDescription = null,
                                tint = OnIndigoMayaContainer,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = "Modo Conductor",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = OnIndigoMayaContainer,
                                maxLines = 1,
                                softWrap = false,
                            )
                        }
                    }

                    Surface(
                        color = HighlandMist,
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, LightThreadOutline),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(50))
                            .clickable(onClick = onNavigateToTrips),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            Text(
                                text = "Mis viajes",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Medium,
                                color = ObsidianInk,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(IndigoMaya),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = uiState.activeRoutesCount.toString(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }

                    IconButton(
                        onClick = onNavigateToProfile,
                        modifier = Modifier.size(40.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Person,
                            contentDescription = "Ir a Mi Cuenta",
                            tint = ObsidianInk,
                        )
                    }
                }
            }

            FloatingActionButton(
                onClick = onCenterGpsClick,
                shape = CircleShape,
                containerColor = SurfaceCard,
                contentColor = IndigoMaya,
                elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 4.dp),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(innerPadding)
                    .padding(end = 16.dp, bottom = 14.dp)
                    .size(48.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.MyLocation,
                    contentDescription = "Centrar mapa en mi ubicación GPS",
                )
            }
        }
    }

    if (showTimePicker) {
        val timePickerState = rememberTimePickerState(
            initialHour = uiState.departureHour,
            initialMinute = uiState.departureMinute,
            is24Hour = false,
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            containerColor = SurfaceCard,
            title = {
                Text(
                    text = "Hora de salida",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = ObsidianInk,
                )
            },
            text = { TimePicker(state = timePickerState) },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDepartureTimeSelected(timePickerState.hour, timePickerState.minute)
                        showTimePicker = false
                    },
                ) {
                    Text("Aplicar", color = IndigoMaya, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) {
                    Text("Cancelar", color = MountainSlate)
                }
            },
        )
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun DriverMapPreview() {
    KomonBeTheme {
        DriverMapContent(
            uiState = DriverMapUIState(
                activeRoutesCount = 1,
                preview = RoutePreview(
                    encodedPolyline = "",
                    routePath = emptyList(),
                    distanceMeters = 20000,
                    durationSeconds = 2100,
                    estimatedTotalTco = 135.2,
                    driverContributionPerSeat = 27.04,
                    serviceFeePerSeat = 2.70,
                    totalSeatPrice = 29.74,
                ),
            ),
            onSelectDriverTarget = {},
            onMapTap = {},
            onOriginDragged = {},
            onDestinationDragged = {},
            onWaypointDragged = { _, _ -> },
            onWaypointPinTapped = {},
            onAddWaypoint = {},
            onRemoveWaypoint = {},
            onSelectPreset = {},
            onSwapPoints = {},
            onCenterGpsClick = {},
            onDepartureTimeSelected = { _, _ -> },
            onSeatsSelected = {},
            onDismissInfoNotice = {},
            onPublishClick = {},
            onNavigateToTrips = {},
            onNavigateToProfile = {},
        )
    }
}

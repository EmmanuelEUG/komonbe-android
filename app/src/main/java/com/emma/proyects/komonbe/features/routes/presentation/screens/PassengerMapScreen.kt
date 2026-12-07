package com.emma.proyects.komonbe.features.routes.presentation.screens

import androidx.compose.animation.AnimatedContent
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
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.outlined.EventSeat
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SwapVert
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomSheetScaffold
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import kotlinx.coroutines.launch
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
import com.emma.proyects.komonbe.features.auth.domain.entities.computeInitials
import com.emma.proyects.komonbe.features.auth.presentation.components.InlineErrorBanner
import com.emma.proyects.komonbe.features.auth.presentation.components.KomonBePrimaryButton
import com.emma.proyects.komonbe.features.auth.presentation.components.KomonBeSuccessBanner
import com.emma.proyects.komonbe.features.auth.presentation.components.TzotzilPatternBackground
import com.emma.proyects.komonbe.features.auth.presentation.components.TzotzilPatternStyle
import com.emma.proyects.komonbe.features.routes.domain.entities.LatLngPoint
import com.emma.proyects.komonbe.features.routes.domain.entities.PlacePreset
import com.emma.proyects.komonbe.features.routes.domain.entities.RouteMatch
import com.emma.proyects.komonbe.features.routes.domain.utils.RouteFormatters
import com.emma.proyects.komonbe.features.routes.presentation.components.CompactFilterPill
import com.emma.proyects.komonbe.features.routes.presentation.components.KomonBeMapView
import com.emma.proyects.komonbe.features.routes.presentation.components.PlacePresetsRow
import com.emma.proyects.komonbe.features.routes.presentation.components.PointSelectorField
import com.emma.proyects.komonbe.features.routes.presentation.components.TripDetailSheet
import com.emma.proyects.komonbe.features.routes.presentation.viewmodels.PassengerMapViewModel
import com.emma.proyects.komonbe.ui.theme.AlertRed
import com.emma.proyects.komonbe.ui.theme.HighlandMist
import com.emma.proyects.komonbe.ui.theme.IndigoMaya
import com.emma.proyects.komonbe.ui.theme.IndigoMayaLight
import com.emma.proyects.komonbe.ui.theme.JadeLight
import com.emma.proyects.komonbe.ui.theme.KomonBeTheme
import com.emma.proyects.komonbe.ui.theme.LightThreadOutline
import com.emma.proyects.komonbe.ui.theme.MountainSlate
import com.emma.proyects.komonbe.ui.theme.ObsidianInk
import com.emma.proyects.komonbe.ui.theme.QuetzalTurquoise
import com.emma.proyects.komonbe.ui.theme.SurfaceCard

@Composable
fun PassengerMapScreen(
    onNavigateToTrips: () -> Unit,
    onNavigateToProfile: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PassengerMapViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val requestLocationPermission = rememberLocationPermissionRequester(
        autoRequestOnEnter = true,
    ) {
        viewModel.initializeOriginWithGps()
    }

    LaunchedEffect(uiState.createdBooking?.bookingId) {
        if (uiState.createdBooking != null) {
            viewModel.consumeCreatedBooking()
            onNavigateToTrips()
        }
    }

    PassengerMapContent(
        uiState = uiState,
        onSelectPointTarget = viewModel::selectPointTarget,
        onMapTap = viewModel::onMapTapped,
        onOriginDragged = viewModel::onOriginDragged,
        onDestinationDragged = viewModel::onDestinationDragged,
        onOriginMarkerTap = viewModel::onOriginMarkerClicked,
        onDestinationMarkerTap = viewModel::onDestinationMarkerClicked,
        onSelectPreset = viewModel::selectPreset,
        onSwapPoints = viewModel::swapOriginAndDestination,
        onArrivalTimeSelected = viewModel::onArrivalTimeSelected,
        onWalkRadiusSelected = viewModel::onWalkRadiusSelected,
        onSeatsSelected = viewModel::onSeatsSelected,
        onCenterMapClick = {
            viewModel.onCenterMapClick()
            requestLocationPermission()
        },
        onSearchClick = viewModel::searchRoutes,
        onExpandRadiusClick = viewModel::expandWalkRadiusAndRetry,
        onSelectRoute = viewModel::selectRoute,
        onReserveClick = viewModel::openTripDetailSheet,
        onDismissNotice = viewModel::dismissInfoNotice,
        onNavigateToProfile = onNavigateToProfile,
        modifier = modifier,
    )

    uiState.detailMatch?.let { match ->
        TripDetailSheet(
            match = match,
            originLabel = uiState.originLabel,
            destinationLabel = uiState.destinationLabel,
            isReserving = uiState.isReserving,
            reservationError = uiState.reservationError,
            onDismiss = viewModel::dismissTripDetailSheet,
            onConfirmReserve = viewModel::confirmReservation,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PassengerMapContent(
    uiState: PassengerMapUIState,
    onSelectPointTarget: (MapPointTarget) -> Unit,
    onMapTap: (LatLngPoint) -> Unit,
    onOriginDragged: (LatLngPoint) -> Unit,
    onDestinationDragged: (LatLngPoint) -> Unit,
    onOriginMarkerTap: () -> Unit,
    onDestinationMarkerTap: () -> Unit,
    onSelectPreset: (PlacePreset) -> Unit,
    onSwapPoints: () -> Unit,
    onArrivalTimeSelected: (Int, Int) -> Unit,
    onWalkRadiusSelected: (Int) -> Unit,
    onSeatsSelected: (Int) -> Unit,
    onCenterMapClick: () -> Unit,
    onSearchClick: () -> Unit,
    onExpandRadiusClick: () -> Unit,
    onSelectRoute: (Int) -> Unit,
    onReserveClick: (RouteMatch) -> Unit,
    onDismissNotice: () -> Unit,
    onNavigateToProfile: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showTimePicker by rememberSaveable { mutableStateOf(false) }
    var isSearchExpanded by rememberSaveable { mutableStateOf(true) }
    var isRouteCardVisible by rememberSaveable { mutableStateOf(true) }
    val coroutineScope = rememberCoroutineScope()
    val sheetState = rememberStandardBottomSheetState(
        initialValue = SheetValue.PartiallyExpanded,
        skipHiddenState = true,
    )
    val scaffoldState = rememberBottomSheetScaffoldState(bottomSheetState = sheetState)

    val triggerSearchAndExpand: () -> Unit = {
        coroutineScope.launch { sheetState.expand() }
        onSearchClick()
    }

    val sheetExpanded = sheetState.targetValue == SheetValue.Expanded ||
        sheetState.currentValue == SheetValue.Expanded

    BottomSheetScaffold(
        modifier = modifier.fillMaxSize(),
        scaffoldState = scaffoldState,
        sheetPeekHeight = 86.dp,
        sheetSwipeEnabled = true,
        sheetDragHandle = null,
        sheetShape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
        sheetContainerColor = SurfaceCard,
        sheetShadowElevation = 10.dp,
        sheetContent = {
            PassengerResultsBottomSheetContent(
                uiState = uiState,
                isExpanded = sheetExpanded,
                onToggleExpand = {
                    coroutineScope.launch {
                        if (sheetExpanded) {
                            sheetState.partialExpand()
                        } else {
                            sheetState.expand()
                        }
                    }
                },
                onSearchClick = triggerSearchAndExpand,
                onExpandRadiusClick = {
                    coroutineScope.launch { sheetState.expand() }
                    onExpandRadiusClick()
                },
                onSelectRoute = onSelectRoute,
                onReserveClick = onReserveClick,
            )
        },
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize()) {
            KomonBeMapView(
                origin = uiState.originPoint,
                destination = uiState.destinationPoint,
                selectedMatch = uiState.selectedMatch,
                cameraFocusTrigger = uiState.cameraFocusTrigger,
                onMapTap = onMapTap,
                draggableMarkers = true,
                onOriginMoved = onOriginDragged,
                onDestinationMoved = onDestinationDragged,
                onOriginTap = onOriginMarkerTap,
                onDestinationTap = onDestinationMarkerTap,
                modifier = Modifier.fillMaxSize(),
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                AnimatedContent(
                    targetState = isRouteCardVisible,
                    label = "route_card_visibility",
                ) { cardVisible ->
                    if (cardVisible) {
                        FloatingPassengerSearchCard(
                            uiState = uiState,
                            expanded = isSearchExpanded,
                            onToggleExpanded = { isSearchExpanded = !isSearchExpanded },
                            onHideCard = { isRouteCardVisible = false },
                            onSelectPointTarget = onSelectPointTarget,
                            onSelectPreset = onSelectPreset,
                            onSwapPoints = onSwapPoints,
                            onOpenTimePicker = { showTimePicker = true },
                            onWalkRadiusSelected = onWalkRadiusSelected,
                            onSeatsSelected = onSeatsSelected,
                            onSearchClick = triggerSearchAndExpand,
                            onNavigateToProfile = onNavigateToProfile,
                        )
                    } else {
                        CollapsedRouteToggleBar(
                            onShowCard = { isRouteCardVisible = true },
                            onNavigateToProfile = onNavigateToProfile,
                        )
                    }
                }

                AnimatedVisibility(visible = uiState.infoNotice != null) {
                    KomonBeSuccessBanner(
                        message = uiState.infoNotice.orEmpty(),
                        onDismiss = onDismissNotice,
                    )
                }
            }

            FloatingActionButton(
                onClick = onCenterMapClick,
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
                    contentDescription = "Centrar mapa en mi ruta",
                )
            }
        }
    }

    if (showTimePicker) {
        val timePickerState = rememberTimePickerState(
            initialHour = uiState.desiredHour,
            initialMinute = uiState.desiredMinute,
            is24Hour = false,
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            containerColor = SurfaceCard,
            title = {
                Text(
                    text = "Llegar antes de",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = ObsidianInk,
                )
            },
            text = {
                TimePicker(state = timePickerState)
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onArrivalTimeSelected(timePickerState.hour, timePickerState.minute)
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

@Composable
private fun CollapsedRouteToggleBar(
    onShowCard: () -> Unit,
    onNavigateToProfile: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            onClick = onShowCard,
            color = SurfaceCard,
            shape = RoundedCornerShape(50),
            border = BorderStroke(1.dp, LightThreadOutline),
            shadowElevation = 6.dp,
            modifier = Modifier.heightIn(min = 44.dp),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Visibility,
                    contentDescription = "Mostrar tarjeta de ruta",
                    tint = IndigoMaya,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = "Ruta",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = ObsidianInk,
                    maxLines = 1,
                    softWrap = false,
                )
            }
        }

        Surface(
            color = SurfaceCard,
            shape = CircleShape,
            border = BorderStroke(1.dp, LightThreadOutline),
            shadowElevation = 6.dp,
        ) {
            IconButton(
                onClick = onNavigateToProfile,
                modifier = Modifier.size(44.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Person,
                    contentDescription = "Ir a Mi Cuenta",
                    tint = ObsidianInk,
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FloatingPassengerSearchCard(
    uiState: PassengerMapUIState,
    expanded: Boolean,
    onToggleExpanded: () -> Unit,
    onHideCard: () -> Unit,
    onSelectPointTarget: (MapPointTarget) -> Unit,
    onSelectPreset: (PlacePreset) -> Unit,
    onSwapPoints: () -> Unit,
    onOpenTimePicker: () -> Unit,
    onWalkRadiusSelected: (Int) -> Unit,
    onSeatsSelected: (Int) -> Unit,
    onSearchClick: () -> Unit,
    onNavigateToProfile: () -> Unit,
) {
    var walkMenuExpanded by remember { mutableStateOf(false) }
    var seatsMenuExpanded by remember { mutableStateOf(false) }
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

    Surface(
        color = SurfaceCard,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, LightThreadOutline),
        shadowElevation = 6.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Surface(
                    onClick = onHideCard,
                    color = HighlandMist,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, LightThreadOutline),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.VisibilityOff,
                            contentDescription = "Ocultar tarjeta de ruta",
                            tint = MountainSlate,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "Ocultar",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Medium,
                            color = MountainSlate,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    IconButton(
                        onClick = onToggleExpanded,
                        modifier = Modifier.size(36.dp),
                    ) {
                        Icon(
                            imageVector = if (expanded) {
                                Icons.Outlined.ExpandLess
                            } else {
                                Icons.Outlined.ExpandMore
                            },
                            contentDescription = if (expanded) "Colapsar buscador" else "Expandir buscador",
                            tint = MountainSlate,
                        )
                    }

                    IconButton(
                        onClick = onNavigateToProfile,
                        modifier = Modifier.size(36.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Person,
                            contentDescription = "Ir a Mi Cuenta",
                            tint = ObsidianInk,
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                PointSelectorField(
                    pointTag = "A",
                    dotColor = QuetzalTurquoise,
                    label = if (expanded) {
                        originDisplayLabel
                    } else {
                        "$originDisplayLabel → $destinationDisplayLabel"
                    },
                    selected = uiState.activePointTarget == MapPointTarget.ORIGIN,
                    onClick = {
                        onSelectPointTarget(MapPointTarget.ORIGIN)
                        if (!expanded) onToggleExpanded()
                    },
                    modifier = Modifier.weight(1f),
                )

                if (expanded) {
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
            }

            AnimatedVisibility(visible = expanded) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    PointSelectorField(
                        pointTag = "B",
                        dotColor = AlertRed,
                        label = destinationDisplayLabel,
                        selected = uiState.activePointTarget == MapPointTarget.DESTINATION,
                        onClick = { onSelectPointTarget(MapPointTarget.DESTINATION) },
                        modifier = Modifier.fillMaxWidth(),
                    )

                    Text(
                        text = "Arrastra un pin en el mapa o tócalo y pulsa a donde moverlo.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MountainSlate,
                    )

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
                            text = "Antes de: ${uiState.formattedArrivalTime}",
                            onClick = onOpenTimePicker,
                        )

                        Box {
                            CompactFilterPill(
                                icon = Icons.AutoMirrored.Rounded.DirectionsWalk,
                                text = "Radio: ${uiState.maxWalkMeters}m",
                                onClick = { walkMenuExpanded = true },
                            )
                            DropdownMenu(
                                expanded = walkMenuExpanded,
                                onDismissRequest = { walkMenuExpanded = false },
                            ) {
                                listOf(300, 500, 1000, 2000).forEach { meters ->
                                    DropdownMenuItem(
                                        text = { Text("Hasta $meters metros") },
                                        onClick = {
                                            walkMenuExpanded = false
                                            onWalkRadiusSelected(meters)
                                        },
                                    )
                                }
                            }
                        }

                        Box {
                            CompactFilterPill(
                                icon = Icons.Outlined.EventSeat,
                                text = "${uiState.requestedSeats} ${if (uiState.requestedSeats == 1) "asiento" else "asientos"}",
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

                    Button(
                        onClick = onSearchClick,
                        enabled = !uiState.isLoading,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = QuetzalTurquoise,
                            contentColor = Color.White,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp),
                    ) {
                        if (uiState.isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = Color.White,
                                strokeWidth = 2.dp,
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Outlined.Search,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Buscar viajes en mi subtramo",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PassengerResultsBottomSheetContent(
    uiState: PassengerMapUIState,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onSearchClick: () -> Unit,
    onExpandRadiusClick: () -> Unit,
    onSelectRoute: (Int) -> Unit,
    onReserveClick: (RouteMatch) -> Unit,
) {
    TzotzilPatternBackground(
        style = TzotzilPatternStyle.LIGHT_MIST,
        fillMaxSize = false,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 315.dp)
                .padding(horizontal = 16.dp, vertical = 10.dp),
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
                    .clickable { onToggleExpand() },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val headerText = when {
                    uiState.results.isNotEmpty() -> "Viajes compatibles (${uiState.results.size})"
                    uiState.hasSearched -> "Sin rutas disponibles"
                    else -> "Viajes compatibles"
                }
                Text(
                    text = headerText,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = ObsidianInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                IconButton(
                    onClick = onToggleExpand,
                    modifier = Modifier.size(36.dp),
                ) {
                    Icon(
                        imageVector = if (isExpanded) {
                            Icons.Outlined.ExpandMore
                        } else {
                            Icons.Outlined.ExpandLess
                        },
                        contentDescription = if (isExpanded) "Deslizar hacia abajo" else "Expandir resultados",
                        tint = MountainSlate,
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                when {
                    uiState.isLoading -> {
                        LinearProgressIndicator(
                            modifier = Modifier.fillMaxWidth(),
                            color = QuetzalTurquoise,
                        )
                        Text(
                            text = "Consultando conductores en PostGIS...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MountainSlate,
                        )
                    }

                    uiState.error != null -> {
                        InlineErrorBanner(message = uiState.error)
                        OutlinedButton(
                            onClick = onSearchClick,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp),
                        ) {
                            Text("Reintentar búsqueda", color = IndigoMaya)
                        }
                    }

                    uiState.hasSearched && uiState.results.isEmpty() -> {
                        Text(
                            text = "No encontramos conductores dentro de ${uiState.maxWalkMeters} m para esa hora.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MountainSlate,
                        )
                        if (uiState.maxWalkMeters < 2000) {
                            OutlinedButton(
                                onClick = onExpandRadiusClick,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, IndigoMaya),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp),
                            ) {
                                Text(
                                    text = "Ampliar radio de caminata",
                                    color = IndigoMaya,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                    }

                    uiState.results.isNotEmpty() -> {
                        uiState.results.forEach { match ->
                            RouteMatchCard(
                                match = match,
                                selected = match.routeId == uiState.selectedMatch?.routeId,
                                onSelect = { onSelectRoute(match.routeId) },
                                onReserveClick = { onReserveClick(match) },
                            )
                        }
                    }

                    else -> {
                        Text(
                            text = "Ajusta tu origen (A), destino (B) y radio de caminata; toca Buscar para ver trayectos disponibles.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MountainSlate,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RouteMatchCard(
    match: RouteMatch,
    selected: Boolean,
    onSelect: () -> Unit,
    onReserveClick: () -> Unit,
) {
    Surface(
        color = SurfaceCard,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) IndigoMaya else LightThreadOutline,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onSelect),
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
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(IndigoMayaLight),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = computeInitials(match.driverName),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = IndigoMaya,
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = match.driverName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = ObsidianInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = match.vehicleLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = MountainSlate,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    color = IndigoMayaLight,
                    shape = RoundedCornerShape(50),
                ) {
                    Text(
                        text = RouteFormatters.formatMxn(match.totalSeatPrice),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = IndigoMaya,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.Schedule,
                    contentDescription = null,
                    tint = IndigoMaya,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Sube: ${RouteFormatters.formatIsoClock(match.estimatedPickupTime)} • Baja: ${RouteFormatters.formatIsoClock(match.estimatedDropoffTime)} (${RouteFormatters.formatKm(match.subDistanceKm)})",
                    style = MaterialTheme.typography.bodySmall,
                    color = ObsidianInk,
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.DirectionsWalk,
                    contentDescription = null,
                    tint = QuetzalTurquoise,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Caminata: ${match.walkToPickupMeters}m subida • ${match.walkFromDropoffMeters}m bajada • ${match.availableSeats} libres",
                    style = MaterialTheme.typography.bodySmall,
                    color = MountainSlate,
                )
            }

            if (selected) {
                KomonBePrimaryButton(
                    text = "Ver detalle y reservar (${RouteFormatters.formatMxn(match.totalSeatPrice)})",
                    onClick = onReserveClick,
                )
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun PassengerMapSuccessPreview() {
    KomonBeTheme {
        PassengerMapContent(
            uiState = PassengerMapUIState(
                hasSearched = true,
                results = listOf(
                    RouteMatch(
                        routeId = 1,
                        driverName = "Luis Hernández",
                        vehicleLabel = "Chevrolet Aveo • DSK-712-B",
                        originName = "Parque Central",
                        destinationName = "Suchiapa",
                        encodedPolyline = "",
                        routePath = emptyList(),
                        departureTime = "2026-12-02T12:30:00Z",
                        estimatedPickupTime = "2026-12-02T12:36:00Z",
                        estimatedDropoffTime = "2026-12-02T12:54:00Z",
                        pickupPoint = LatLngPoint(16.7590, -93.1440),
                        dropoffPoint = LatLngPoint(16.7375, -93.1535),
                        walkToPickupMeters = 185,
                        walkFromDropoffMeters = 90,
                        subDistanceKm = 12.5,
                        availableSeats = 3,
                        driverContribution = 16.90,
                        serviceFee = 1.69,
                        totalSeatPrice = 18.59,
                    ),
                ),
            ),
            onSelectPointTarget = {},
            onMapTap = {},
            onOriginDragged = {},
            onDestinationDragged = {},
            onOriginMarkerTap = {},
            onDestinationMarkerTap = {},
            onSelectPreset = {},
            onSwapPoints = {},
            onArrivalTimeSelected = { _, _ -> },
            onWalkRadiusSelected = {},
            onSeatsSelected = {},
            onCenterMapClick = {},
            onSearchClick = {},
            onExpandRadiusClick = {},
            onSelectRoute = {},
            onReserveClick = {},
            onDismissNotice = {},
            onNavigateToProfile = {},
        )
    }
}

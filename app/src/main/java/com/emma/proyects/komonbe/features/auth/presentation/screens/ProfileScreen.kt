package com.emma.proyects.komonbe.features.auth.presentation.screens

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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Route
import androidx.compose.material.icons.outlined.SupportAgent
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.emma.proyects.komonbe.features.auth.domain.entities.User
import com.emma.proyects.komonbe.features.auth.domain.entities.UserRole
import com.emma.proyects.komonbe.features.auth.domain.entities.Vehicle
import com.emma.proyects.komonbe.features.auth.presentation.components.InlineErrorBanner
import com.emma.proyects.komonbe.features.auth.presentation.components.KomonBePrimaryButton
import com.emma.proyects.komonbe.features.auth.presentation.components.KomonBeSuccessBanner
import com.emma.proyects.komonbe.features.auth.presentation.components.TzotzilGrecaBorder
import com.emma.proyects.komonbe.features.auth.presentation.components.TzotzilPatternBackground
import com.emma.proyects.komonbe.features.auth.presentation.components.TzotzilPatternStyle
import com.emma.proyects.komonbe.features.auth.presentation.components.VehicleFormFields
import com.emma.proyects.komonbe.features.auth.presentation.viewmodels.ProfileViewModel
import com.emma.proyects.komonbe.ui.theme.AlertRed
import com.emma.proyects.komonbe.ui.theme.HighlandMist
import com.emma.proyects.komonbe.ui.theme.IndigoMaya
import com.emma.proyects.komonbe.ui.theme.IndigoMayaLight
import com.emma.proyects.komonbe.ui.theme.JadeLight
import com.emma.proyects.komonbe.ui.theme.KomonBeTheme
import com.emma.proyects.komonbe.ui.theme.LightThreadOutline
import com.emma.proyects.komonbe.ui.theme.MountainSlate
import com.emma.proyects.komonbe.ui.theme.ObsidianInk
import com.emma.proyects.komonbe.ui.theme.OnIndigoMayaContainer
import com.emma.proyects.komonbe.ui.theme.OnJadeContainer
import com.emma.proyects.komonbe.ui.theme.QuetzalTurquoise
import com.emma.proyects.komonbe.ui.theme.SplashAccentTeal
import com.emma.proyects.komonbe.ui.theme.SurfaceCard
import com.emma.proyects.komonbe.ui.theme.ZinacantanPurple

@Composable
fun ProfileScreen(
    onLoggedOut: () -> Unit,
    modifier: Modifier = Modifier,
    onNavigateToTrips: (() -> Unit)? = null,
    onNavigateToContact: () -> Unit = {},
    viewModel: ProfileViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.isLoggedOut) {
        if (uiState.isLoggedOut) {
            onLoggedOut()
        }
    }

    ProfileContent(
        uiState = uiState,
        onRefreshProfile = viewModel::refreshProfile,
        onEditVehicleClick = viewModel::openEditVehicleSheet,
        onDismissEditVehicle = viewModel::dismissEditVehicleSheet,
        onEditBrandChange = viewModel::onEditBrandChange,
        onEditModelChange = viewModel::onEditModelChange,
        onEditPlatesChange = viewModel::onEditPlatesChange,
        onEditCapacitySelected = viewModel::onEditCapacitySelected,
        onSaveVehicle = viewModel::saveVehicleChanges,
        onPushToggle = viewModel::onPushNotificationsToggle,
        onTripHistoryClick = {
            if (onNavigateToTrips != null) {
                onNavigateToTrips()
            } else {
                viewModel.onTripHistoryClick()
            }
        },
        onContactClick = onNavigateToContact,
        onDismissStatusMessage = viewModel::clearStatusMessage,
        onLogout = viewModel::logout,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileContent(
    uiState: ProfileUIState,
    onRefreshProfile: () -> Unit,
    onEditVehicleClick: () -> Unit,
    onDismissEditVehicle: () -> Unit,
    onEditBrandChange: (String) -> Unit,
    onEditModelChange: (String) -> Unit,
    onEditPlatesChange: (String) -> Unit,
    onEditCapacitySelected: (Int) -> Unit,
    onSaveVehicle: () -> Unit,
    onPushToggle: (Boolean) -> Unit,
    onTripHistoryClick: () -> Unit,
    onContactClick: () -> Unit = {},
    onDismissStatusMessage: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(HighlandMist),
    ) {
        ProfileHeader(
            user = uiState.user,
            totalTrips = uiState.totalTrips,
            isServerVerified = uiState.isServerVerified,
            isRefreshing = uiState.isRefreshing,
            onRefreshClick = onRefreshProfile,
        )

        TzotzilPatternBackground(
            style = TzotzilPatternStyle.LIGHT_MIST,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                AnimatedVisibility(visible = uiState.statusMessage != null) {
                    KomonBeSuccessBanner(
                        message = uiState.statusMessage.orEmpty(),
                        onDismiss = onDismissStatusMessage,
                    )
                }

                AnimatedVisibility(visible = uiState.error != null) {
                    InlineErrorBanner(message = uiState.error.orEmpty())
                }

                uiState.user?.let { user ->
                    ActiveRolesCard(user = user)

                    if (user.role == UserRole.DRIVER) {
                        VehicleSummaryCard(
                            vehicle = user.vehicle,
                            onEditClick = onEditVehicleClick,
                        )
                    } else {
                        PassengerAccountCard()
                    }
                }

                PreferencesAndCodiCard(
                    pushEnabled = uiState.pushNotificationsEnabled,
                    isUpdatingPush = uiState.isUpdatingPush,
                    onPushToggle = onPushToggle,
                )

                AccountActionsCard(
                    isLoading = uiState.isLoading,
                    onTripHistoryClick = onTripHistoryClick,
                    onContactClick = onContactClick,
                    onLogoutClick = onLogout,
                )

                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }

    if (uiState.isEditVehicleSheetOpen) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = onDismissEditVehicle,
            sheetState = sheetState,
            containerColor = SurfaceCard,
        ) {
            EditVehicleSheetContent(
                uiState = uiState,
                onBrandChange = onEditBrandChange,
                onModelChange = onEditModelChange,
                onPlatesChange = onEditPlatesChange,
                onCapacitySelected = onEditCapacitySelected,
                onSaveClick = onSaveVehicle,
                onCancelClick = onDismissEditVehicle,
            )
        }
    }
}

@Composable
private fun ProfileHeader(
    user: User?,
    totalTrips: Int,
    isServerVerified: Boolean,
    isRefreshing: Boolean,
    onRefreshClick: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(IndigoMaya),
        ) {
            TzotzilPatternBackground(
                style = TzotzilPatternStyle.INDIGO_SPLASH,
                modifier = Modifier.matchParentSize(),
            ) {}

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(IndigoMayaLight),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = user?.initials() ?: "KB",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = IndigoMaya,
                        )
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = user?.fullName ?: "Cargando perfil...",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = user?.email.orEmpty(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.85f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Route,
                                contentDescription = null,
                                tint = SplashAccentTeal,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = "$totalTrips viajes compartidos",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }

                    IconButton(
                        onClick = onRefreshClick,
                        enabled = !isRefreshing,
                        modifier = Modifier.size(48.dp),
                    ) {
                        if (isRefreshing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = Color.White,
                                strokeWidth = 2.dp,
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Outlined.Refresh,
                                contentDescription = "Actualizar perfil",
                                tint = Color.White,
                            )
                        }
                    }
                }

                HeaderStatusPillsRow(isServerVerified = isServerVerified)
            }
        }
        TzotzilGrecaBorder(darkBackground = true)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HeaderStatusPillsRow(
    isServerVerified: Boolean,
) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        HeaderStatusPill(
            text = if (isServerVerified) {
                "Perfil Activo • KomonBe"
            } else {
                "Sesión Local • KomonBe"
            },
            containerColor = QuetzalTurquoise,
        )
        HeaderStatusPill(
            text = "Cuenta global verificada",
            containerColor = ZinacantanPurple,
        )
    }
}

@Composable
private fun HeaderStatusPill(
    text: String,
    containerColor: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = containerColor,
        shape = RoundedCornerShape(50),
        modifier = modifier.heightIn(min = 32.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                softWrap = false,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ActiveRolesCard(user: User) {
    ProfileCardContainer {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "Roles activos:",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = ObsidianInk,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.align(Alignment.CenterVertically),
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    RoleChip(
                        label = "Pasajero",
                        isActive = user.role == UserRole.PASSENGER,
                        activeContainer = JadeLight,
                        activeContent = OnJadeContainer,
                    )
                    RoleChip(
                        label = "Conductor",
                        isActive = user.role == UserRole.DRIVER,
                        activeContainer = IndigoMayaLight,
                        activeContent = OnIndigoMayaContainer,
                    )
                }
            }

            Text(
                text = "Aportaciones sin comisión (0%)",
                style = MaterialTheme.typography.bodyMedium,
                color = QuetzalTurquoise,
                fontWeight = FontWeight.Medium,
            )

            Text(
                text = "Viajes: ${user.totalTripsAsDriver} como conductor • ${user.totalTripsAsPassenger} como pasajero",
                style = MaterialTheme.typography.labelSmall,
                color = MountainSlate,
            )
        }
    }
}

@Composable
private fun RoleChip(
    label: String,
    isActive: Boolean,
    activeContainer: Color,
    activeContent: Color,
) {
    Surface(
        color = if (isActive) activeContainer else HighlandMist,
        shape = RoundedCornerShape(50),
        border = if (isActive) {
            BorderStroke(1.5.dp, activeContent.copy(alpha = 0.55f))
        } else {
            BorderStroke(1.dp, LightThreadOutline)
        },
        modifier = Modifier.semantics {
            contentDescription = if (isActive) "$label activo" else label
        },
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Normal,
            color = if (isActive) activeContent else MountainSlate,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
        )
    }
}

@Composable
private fun VehicleSummaryCard(
    vehicle: Vehicle?,
    onEditClick: () -> Unit,
) {
    ProfileCardContainer {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Rounded.DirectionsCar,
                    contentDescription = null,
                    tint = IndigoMaya,
                    modifier = Modifier.size(22.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Mi vehículo",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = ObsidianInk,
                    modifier = Modifier.weight(1f),
                )
                TextButton(
                    onClick = onEditClick,
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(
                        text = "Editar",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = IndigoMaya,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }

            Surface(
                color = HighlandMist,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, LightThreadOutline),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    if (vehicle != null) {
                        Text(
                            text = "${vehicle.brand} ${vehicle.model}",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = ObsidianInk,
                        )
                        Text(
                            text = "Placas: ${vehicle.plates} • ${vehicle.passengerCapacity} asientos disponibles",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MountainSlate,
                        )
                    } else {
                        Text(
                            text = "Sin vehículo registrado",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MountainSlate,
                        )
                    }
                }
            }

            Text(
                text = "Cobro CoDi en tu dispositivo al abordar",
                style = MaterialTheme.typography.bodyMedium,
                color = QuetzalTurquoise,
                fontWeight = FontWeight.Medium,
            )
        }
    }
}

@Composable
private fun PassengerAccountCard() {
    ProfileCardContainer {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .semantics(mergeDescendants = true) {},
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Outlined.DirectionsCar,
                contentDescription = null,
                tint = QuetzalTurquoise,
                modifier = Modifier.size(22.dp),
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Perfil de Pasajero",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = ObsidianInk,
                )
                Text(
                    text = "Reserva asientos con prorrateo justo y paga con CoDi al abordar.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MountainSlate,
                )
            }
        }
    }
}

@Composable
private fun PreferencesAndCodiCard(
    pushEnabled: Boolean,
    isUpdatingPush: Boolean,
    onPushToggle: (Boolean) -> Unit,
) {
    ProfileCardContainer {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Outlined.NotificationsNone,
                    contentDescription = null,
                    tint = IndigoMaya,
                    modifier = Modifier.size(22.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Notificaciones en tiempo real",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = ObsidianInk,
                    )
                    Text(
                        text = "Avisos Push FCM en tiempo real de abordajes y pagos CoDi",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MountainSlate,
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Switch(
                    checked = pushEnabled,
                    onCheckedChange = onPushToggle,
                    enabled = !isUpdatingPush,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = IndigoMaya,
                        uncheckedThumbColor = Color.White,
                        uncheckedTrackColor = MountainSlate.copy(alpha = 0.4f),
                    ),
                )
            }

            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 16.dp),
                color = LightThreadOutline.copy(alpha = 0.7f),
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp)
                    .semantics(mergeDescendants = true) {},
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Outlined.CreditCard,
                    contentDescription = null,
                    tint = QuetzalTurquoise,
                    modifier = Modifier.size(22.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Cuenta CoDi vinculada",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = ObsidianInk,
                    )
                    Text(
                        text = "Banco de México • ACTIVO • Sin costo de recepción",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MountainSlate,
                    )
                }
            }
        }
    }
}

@Composable
private fun AccountActionsCard(
    isLoading: Boolean,
    onTripHistoryClick: () -> Unit,
    onContactClick: () -> Unit,
    onLogoutClick: () -> Unit,
) {
    ProfileCardContainer {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 54.dp)
                    .clickable(role = Role.Button, onClick = onTripHistoryClick)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Outlined.History,
                    contentDescription = null,
                    tint = IndigoMaya,
                    modifier = Modifier.size(22.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Historial de viajes y comprobantes",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    color = ObsidianInk,
                    modifier = Modifier.weight(1f),
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MountainSlate,
                )
            }

            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 16.dp),
                color = LightThreadOutline.copy(alpha = 0.7f),
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 54.dp)
                    .clickable(role = Role.Button, onClick = onContactClick)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Outlined.SupportAgent,
                    contentDescription = null,
                    tint = QuetzalTurquoise,
                    modifier = Modifier.size(22.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Contáctame y Soporte",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    color = ObsidianInk,
                    modifier = Modifier.weight(1f),
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MountainSlate,
                )
            }

            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 16.dp),
                color = LightThreadOutline.copy(alpha = 0.7f),
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 54.dp)
                    .clickable(
                        enabled = !isLoading,
                        role = Role.Button,
                        onClick = onLogoutClick,
                    )
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.Logout,
                    contentDescription = null,
                    tint = AlertRed,
                    modifier = Modifier.size(22.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Cerrar sesión",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = AlertRed,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun EditVehicleSheetContent(
    uiState: ProfileUIState,
    onBrandChange: (String) -> Unit,
    onModelChange: (String) -> Unit,
    onPlatesChange: (String) -> Unit,
    onCapacitySelected: (Int) -> Unit,
    onSaveClick: () -> Unit,
    onCancelClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(
            text = "Editar vehículo",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = ObsidianInk,
        )

        VehicleFormFields(
            brand = uiState.editBrand,
            model = uiState.editModel,
            plates = uiState.editPlates,
            passengerCapacity = uiState.editPassengerCapacity,
            fieldErrors = uiState.vehicleFieldErrors,
            errorKeyPrefix = "",
            onBrandChange = onBrandChange,
            onModelChange = onModelChange,
            onPlatesChange = onPlatesChange,
            onCapacitySelected = onCapacitySelected,
            onSubmit = onSaveClick,
        )

        AnimatedVisibility(visible = uiState.vehicleSaveError != null) {
            InlineErrorBanner(message = uiState.vehicleSaveError.orEmpty())
        }

        KomonBePrimaryButton(
            text = "Guardar cambios",
            onClick = onSaveClick,
            isLoading = uiState.isSavingVehicle,
        )

        OutlinedButton(
            onClick = onCancelClick,
            enabled = !uiState.isSavingVehicle,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, LightThreadOutline),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp),
        ) {
            Text(
                text = "Cancelar",
                style = MaterialTheme.typography.labelLarge,
                color = MountainSlate,
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun ProfileCardContainer(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Surface(
        color = SurfaceCard,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, LightThreadOutline),
        shadowElevation = 1.dp,
        modifier = modifier.fillMaxWidth(),
        content = content,
    )
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun ProfileDriverPreview() {
    KomonBeTheme {
        ProfileContent(
            uiState = ProfileUIState(
                user = User(
                    id = 1,
                    fullName = "Emmanuel Urbina",
                    email = "emmanuel.urbina@gmail.com",
                    role = UserRole.DRIVER,
                    vehicle = Vehicle(
                        id = 1,
                        brand = "Nissan",
                        model = "Versa 2022",
                        plates = "ABC-123-D",
                        passengerCapacity = 4,
                    ),
                    totalTripsAsDriver = 28,
                    totalTripsAsPassenger = 14,
                ),
                isServerVerified = true,
                pushNotificationsEnabled = true,
            ),
            onRefreshProfile = {},
            onEditVehicleClick = {},
            onDismissEditVehicle = {},
            onEditBrandChange = {},
            onEditModelChange = {},
            onEditPlatesChange = {},
            onEditCapacitySelected = {},
            onSaveVehicle = {},
            onPushToggle = {},
            onTripHistoryClick = {},
            onDismissStatusMessage = {},
            onLogout = {},
        )
    }
}

package com.emma.proyects.komonbe.features.auth.presentation.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.emma.proyects.komonbe.features.auth.domain.entities.User
import com.emma.proyects.komonbe.features.auth.domain.entities.UserRole
import com.emma.proyects.komonbe.features.auth.domain.entities.Vehicle
import com.emma.proyects.komonbe.features.auth.presentation.components.InlineErrorBanner
import com.emma.proyects.komonbe.features.auth.presentation.components.KomonBePrimaryButton
import com.emma.proyects.komonbe.features.auth.presentation.components.TzotzilGrecaBorder
import com.emma.proyects.komonbe.features.auth.presentation.components.TzotzilPatternBackground
import com.emma.proyects.komonbe.features.auth.presentation.viewmodels.PendingProgressViewModel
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
import com.emma.proyects.komonbe.ui.theme.OnTextileLilacContainer
import com.emma.proyects.komonbe.ui.theme.QuetzalTurquoise
import com.emma.proyects.komonbe.ui.theme.SurfaceCard
import com.emma.proyects.komonbe.ui.theme.TextileLilac
import com.emma.proyects.komonbe.ui.theme.ZinacantanPurple

enum class PendingSection(
    val title: String,
    val subtitle: String,
    val description: String,
) {
    EXPLORE(
        title = "KomonBe • Explorar",
        subtitle = "Módulo de mapas en desarrollo",
        description = "Próximamente aquí verás el mapa interactivo de rutas en tiempo real con PostGIS.",
    ),
    TRIPS(
        title = "KomonBe • Mis Viajes",
        subtitle = "Módulo de reservas y CoDi en desarrollo",
        description = "Próximamente aquí gestionarás reservas activas, abordajes y cobros QR CoDi.",
    ),
}

@Composable
fun PendingProgressScreen(
    onNavigateToProfile: () -> Unit,
    onLoggedOut: () -> Unit,
    section: PendingSection = PendingSection.EXPLORE,
    viewModel: PendingProgressViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.isLoggedOut) {
        if (uiState.isLoggedOut) {
            onLoggedOut()
        }
    }

    PendingProgressContent(
        uiState = uiState,
        section = section,
        onRefreshSession = viewModel::verifySessionWithBackend,
        onNavigateToProfile = onNavigateToProfile,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PendingProgressContent(
    uiState: PendingProgressUIState,
    section: PendingSection = PendingSection.EXPLORE,
    onRefreshSession: () -> Unit,
    onNavigateToProfile: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scrollState = rememberScrollState()

    Scaffold(
        modifier = modifier,
        containerColor = HighlandMist,
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = section.title,
                                style = MaterialTheme.typography.titleLarge,
                                color = ObsidianInk,
                            )
                            Text(
                                text = section.subtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = MountainSlate,
                            )
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = onRefreshSession,
                            modifier = Modifier.size(48.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Refresh,
                                contentDescription = "Verificar sesión con servidor",
                                tint = IndigoMaya,
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceCard),
                )
                TzotzilGrecaBorder()
            }
        },
    ) { innerPadding ->
        TzotzilPatternBackground(
            modifier = Modifier.padding(innerPadding),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Surface(
                    color = IndigoMayaLight,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = section.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = OnIndigoMayaContainer,
                        modifier = Modifier.padding(14.dp),
                    )
                }

                uiState.user?.let { user ->
                    AuthenticatedUserCard(
                        user = user,
                        isLoading = uiState.isLoading,
                        isServerVerified = uiState.isServerVerified,
                        statusMessage = uiState.statusMessage,
                        error = uiState.error,
                    )
                }

                RoadmapModulesCard()

                KomonBePrimaryButton(
                    text = "Ir a Mi Cuenta",
                    onClick = onNavigateToProfile,
                )
            }
        }
    }
}

@Composable
private fun AuthenticatedUserCard(
    user: User,
    isLoading: Boolean,
    isServerVerified: Boolean,
    statusMessage: String?,
    error: String?,
) {
    val initials = user.initials()

    Surface(
        color = SurfaceCard,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, LightThreadOutline),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.semantics(mergeDescendants = true) {},
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(IndigoMayaLight),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = initials,
                        style = MaterialTheme.typography.titleMedium,
                        color = IndigoMaya,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = user.fullName,
                        style = MaterialTheme.typography.titleMedium,
                        color = ObsidianInk,
                    )
                    Text(
                        text = user.email,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MountainSlate,
                    )
                }
                Surface(
                    color = if (user.role == UserRole.DRIVER) IndigoMayaLight else JadeLight,
                    shape = RoundedCornerShape(999.dp),
                ) {
                    Text(
                        text = if (user.role == UserRole.DRIVER) "Conductor" else "Pasajero",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (user.role == UserRole.DRIVER) OnIndigoMayaContainer else OnJadeContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    )
                }
            }

            user.vehicle?.let { vehicle ->
                Surface(
                    color = HighlandMist,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, LightThreadOutline),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DirectionsCar,
                            contentDescription = null,
                            tint = IndigoMaya,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "${vehicle.displayLabel()} • ${vehicle.passengerCapacity} asientos",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ObsidianInk,
                        )
                    }
                }
            }

            when {
                isLoading -> Text(
                    text = "Validando token JWT con servidor Ktor...",
                    style = MaterialTheme.typography.labelSmall,
                    color = IndigoMaya,
                )
                isServerVerified && statusMessage != null -> Surface(
                    color = JadeLight,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CheckCircle,
                            contentDescription = null,
                            tint = QuetzalTurquoise,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = statusMessage,
                            style = MaterialTheme.typography.labelSmall,
                            color = OnJadeContainer,
                        )
                    }
                }
                error != null -> InlineErrorBanner(message = error)
            }
        }
    }
}

@Composable
private fun RoadmapModulesCard() {
    Surface(
        color = SurfaceCard,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, LightThreadOutline),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "Estado de pantallas del MVP",
                style = MaterialTheme.typography.titleMedium,
                color = ObsidianInk,
            )

            RoadmapRow(
                icon = Icons.Outlined.CheckCircle,
                title = "Splash, Login y Registro (Conductor/Pasajero)",
                subtitle = "Tema Tzotzil, validaciones, DataStore JWT y Ktor /api/v1/auth",
                completed = true,
            )
            RoadmapRow(
                icon = Icons.Outlined.CheckCircle,
                title = "PassengerMapScreen (Mapa y búsqueda PostGIS)",
                subtitle = "Mapa OSM, filtros de caminata/horario y búsqueda en /api/v1/routes/search",
                completed = true,
            )
            RoadmapRow(
                icon = Icons.Outlined.CheckCircle,
                title = "DriverMapScreen (Publicación de ruta conductor)",
                subtitle = "Preview TCO y publicación en /api/v1/routes",
                completed = true,
            )
            RoadmapRow(
                icon = Icons.Outlined.CheckCircle,
                title = "TripDetail, Reservas y Cobro QR CoDi",
                subtitle = "Prorrateo por subtramo, ZXing QR y pasarela api.pey",
                completed = true,
            )
            RoadmapRow(
                icon = Icons.Outlined.CheckCircle,
                title = "ProfileScreen, Push FCM y GPS Realtime Firebase",
                subtitle = "Notificaciones FCM, monitoreo GPS Firebase y WebSocket guardado como por implementar",
                completed = true,
            )
        }
    }
}

@Composable
private fun RoadmapRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    completed: Boolean,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = if (completed) icon else Icons.Outlined.Schedule,
            contentDescription = null,
            tint = if (completed) QuetzalTurquoise else ZinacantanPurple,
            modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = ObsidianInk,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MountainSlate,
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Surface(
            color = if (completed) JadeLight else TextileLilac,
            shape = RoundedCornerShape(999.dp),
        ) {
            Text(
                text = if (completed) "Listo" else "Pendiente",
                style = MaterialTheme.typography.labelSmall,
                color = if (completed) OnJadeContainer else OnTextileLilacContainer,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun PendingProgressPreview() {
    KomonBeTheme {
        PendingProgressContent(
            uiState = PendingProgressUIState(
                user = User(
                    id = 1,
                    fullName = "Emmanuel Urbina López",
                    email = "emmanuel.urbina@gmail.com",
                    role = UserRole.DRIVER,
                    vehicle = Vehicle(
                        id = 1,
                        brand = "Nissan",
                        model = "Versa 2022",
                        plates = "DSK-892-A",
                        passengerCapacity = 4,
                    ),
                ),
                isServerVerified = true,
                statusMessage = "Token JWT autenticado con Ktor (/api/v1/users/me)",
            ),
            onRefreshSession = {},
            onNavigateToProfile = {},
        )
    }
}

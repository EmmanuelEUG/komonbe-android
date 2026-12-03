package com.emma.proyects.komonbe.features.routes.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.emma.proyects.komonbe.features.auth.presentation.components.InlineErrorBanner
import com.emma.proyects.komonbe.features.auth.presentation.components.KomonBePrimaryButton
import com.emma.proyects.komonbe.features.auth.presentation.components.TzotzilPatternBackground
import com.emma.proyects.komonbe.features.auth.presentation.components.TzotzilPatternStyle
import com.emma.proyects.komonbe.features.routes.domain.entities.LatLngPoint
import com.emma.proyects.komonbe.features.routes.domain.entities.RouteMatch
import com.emma.proyects.komonbe.features.routes.domain.utils.RouteFormatters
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

/**
 * Pantalla 05: Sub-segment detail modal allowing free seat reservation with payment at boarding via CoDi.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TripDetailSheet(
    match: RouteMatch,
    originLabel: String,
    destinationLabel: String,
    isReserving: Boolean,
    reservationError: String?,
    onDismiss: () -> Unit,
    onConfirmReserve: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SurfaceCard,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
    ) {
        TripDetailSheetBody(
            match = match,
            originLabel = originLabel,
            destinationLabel = destinationLabel,
            isReserving = isReserving,
            reservationError = reservationError,
            onConfirmReserve = onConfirmReserve,
        )
    }
}

@Composable
internal fun TripDetailSheetBody(
    match: RouteMatch,
    originLabel: String,
    destinationLabel: String,
    isReserving: Boolean,
    reservationError: String?,
    onConfirmReserve: () -> Unit,
) {
    val plateToken = match.vehicleLabel
        .split("•", "-")
        .lastOrNull()
        ?.trim()
        ?.takeIf { it.length >= 4 }
        ?: "KMB-MVP"

    TzotzilPatternBackground(
        style = TzotzilPatternStyle.LIGHT_MIST,
        fillMaxSize = false,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp)
                .padding(bottom = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = "Detalle de tu subtramo",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = ObsidianInk,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Conductor: ${match.driverName}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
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
                    color = SurfaceCard,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, ObsidianInk),
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    ) {
                        Text(
                            text = "CHIAPAS",
                            style = MaterialTheme.typography.labelSmall,
                            color = MountainSlate,
                        )
                        Text(
                            text = plateToken,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = ObsidianInk,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "ITINERARIO DEL SUBTRAMO (${RouteFormatters.formatKm(match.subDistanceKm)})",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MountainSlate,
                )

                ItineraryStopRow(
                    dotColor = QuetzalTurquoise,
                    timeText = "Origen",
                    description = "Caminas ${match.walkToPickupMeters} m al abordaje",
                    showConnector = true,
                )
                ItineraryStopRow(
                    dotColor = IndigoMaya,
                    timeText = RouteFormatters.formatIsoClock(match.estimatedPickupTime),
                    description = "Subes en $originLabel",
                    showConnector = true,
                )
                ItineraryStopRow(
                    dotColor = AlertRed,
                    timeText = RouteFormatters.formatIsoClock(match.estimatedDropoffTime),
                    description = "Bajas en $destinationLabel (caminas ${match.walkFromDropoffMeters} m)",
                    showConnector = false,
                )
            }

            Surface(
                color = SurfaceCard,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, LightThreadOutline),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = "TARIFA PROPORCIONAL A TU SUBTRAMO (${RouteFormatters.formatKm(match.subDistanceKm)})",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MountainSlate,
                    )
                    FareLineRow(
                        label = "Aportación al conductor:",
                        amountText = "${RouteFormatters.formatMxn(match.driverContribution)} MXN",
                    )
                    FareLineRow(
                        label = "Tarifa servicio KomonBe (10%):",
                        amountText = "${RouteFormatters.formatMxn(match.serviceFee)} MXN",
                    )
                    FareLineRow(
                        label = "Comisión bancaria CoDi:",
                        amountText = "$0.00 MXN",
                        valueColor = QuetzalTurquoise,
                    )
                    HorizontalDivider(
                        color = LightThreadOutline,
                        modifier = Modifier.padding(vertical = 4.dp),
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Total al abordar:",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = ObsidianInk,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            text = "${RouteFormatters.formatMxn(match.totalSeatPrice)} MXN",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = IndigoMaya,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }
            }

            Surface(
                color = IndigoMayaLight,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.VerifiedUser,
                        contentDescription = null,
                        tint = OnIndigoMayaContainer,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Sin pago anticipado ni retenciones. Reservas tu asiento gratis y escaneas el código QR CoDi desde la pantalla del conductor al abordar.",
                        style = MaterialTheme.typography.bodySmall,
                        color = OnIndigoMayaContainer,
                    )
                }
            }

            reservationError?.let { err ->
                InlineErrorBanner(message = err)
            }

            KomonBePrimaryButton(
                text = "Reservar asiento (Pagar al abordar)",
                onClick = onConfirmReserve,
                isLoading = isReserving,
            )
        }
    }
}

@Composable
private fun ItineraryStopRow(
    dotColor: Color,
    timeText: String,
    description: String,
    showConnector: Boolean,
) {
    Row(verticalAlignment = Alignment.Top) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(16.dp),
        ) {
            Box(
                modifier = Modifier
                    .padding(top = 4.dp)
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(dotColor),
            )
            if (showConnector) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(16.dp)
                        .background(LightThreadOutline),
                )
            }
        }
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = timeText,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = dotColor,
            modifier = Modifier.width(74.dp),
            maxLines = 1,
        )
        Text(
            text = description,
            style = MaterialTheme.typography.bodySmall,
            color = ObsidianInk,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun FareLineRow(
    label: String,
    amountText: String,
    valueColor: Color = ObsidianInk,
) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MountainSlate,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = amountText,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            color = valueColor,
            maxLines = 1,
            softWrap = false,
        )
    }
}

@Preview(showBackground = true, widthDp = 360)
@Composable
private fun TripDetailSheetPreview() {
    KomonBeTheme {
        TripDetailSheetBody(
            match = RouteMatch(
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
            originLabel = "5a Norte / Plaza Américas",
            destinationLabel = "Libramiento Sur / Terán",
            isReserving = false,
            reservationError = null,
            onConfirmReserve = {},
        )
    }
}

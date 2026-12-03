package com.emma.proyects.komonbe.features.bookings.presentation.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.emma.proyects.komonbe.features.auth.presentation.components.InlineErrorBanner
import com.emma.proyects.komonbe.features.auth.presentation.components.TzotzilGrecaBorder
import com.emma.proyects.komonbe.features.auth.presentation.components.TzotzilPatternBackground
import com.emma.proyects.komonbe.features.auth.presentation.components.TzotzilPatternStyle
import com.emma.proyects.komonbe.features.bookings.domain.entities.BookingStatus
import com.emma.proyects.komonbe.features.bookings.domain.entities.CodiOrder
import com.emma.proyects.komonbe.features.bookings.presentation.viewmodels.DriverQrViewModel
import com.emma.proyects.komonbe.features.routes.domain.utils.RouteFormatters
import com.emma.proyects.komonbe.ui.theme.HighlandMist
import com.emma.proyects.komonbe.ui.theme.IndigoMaya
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

/**
 * Pantalla 09: Driver CoDi QR checkout displayed on the driver's device when passenger boards.
 */
@Composable
fun DriverCheckoutQrScreen(
    onNavigateBack: () -> Unit,
    viewModel: DriverQrViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    DriverCheckoutQrContent(
        uiState = uiState,
        onNavigateBack = onNavigateBack,
        onRetryGenerate = viewModel::loadCodiOrder,
        onConfirmPayment = viewModel::confirmPaymentStatus,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DriverCheckoutQrContent(
    uiState: DriverQrUIState,
    onNavigateBack: () -> Unit,
    onRetryGenerate: () -> Unit,
    onConfirmPayment: () -> Unit,
) {
    Scaffold(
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
                            text = "Cobro con CoDi",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = ObsidianInk,
                        )
                        Text(
                            text = "Generado en celular del conductor",
                            style = MaterialTheme.typography.bodySmall,
                            color = MountainSlate,
                        )
                    }
                },
                actions = {
                    Surface(
                        color = JadeLight,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.padding(end = 12.dp),
                    ) {
                        Text(
                            text = "0% COMISIÓN",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = OnJadeContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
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
            Column(
                modifier = Modifier.fillMaxSize(),
            ) {
                TzotzilGrecaBorder()

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    val order = uiState.order
                    if (uiState.isLoading && order == null) {
                        Spacer(modifier = Modifier.size(32.dp))
                        CircularProgressIndicator(color = IndigoMaya)
                        Text(
                            text = "Generando cobro CoDi sin comisión...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MountainSlate,
                        )
                        return@Column
                    }

                    if (order != null) {
                        Surface(
                            color = SurfaceCard,
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(1.dp, LightThreadOutline),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = "Pasajero a bordo: ${order.passengerName} • ${RouteFormatters.formatKm(order.subDistanceKm)}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = ObsidianInk,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "${RouteFormatters.formatMxn(order.amount)} MXN",
                                    style = MaterialTheme.typography.headlineLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = IndigoMaya,
                                )
                                Text(
                                    text = "Aportación: ${RouteFormatters.formatMxn(order.driverContribution)} • App 10%: ${RouteFormatters.formatMxn(order.serviceFee)} • CoDi: $0.00",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MountainSlate,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }

                        Surface(
                            color = SurfaceCard,
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(1.2.dp, IndigoMaya),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Text(
                                    text = "Muestra este QR para que el pasajero pague",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = ObsidianInk,
                                    textAlign = TextAlign.Center,
                                )

                                Box(
                                    modifier = Modifier
                                        .size(220.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(Color.White)
                                        .padding(6.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    val bitmap = uiState.qrBitmap
                                    if (bitmap != null) {
                                        Image(
                                            bitmap = bitmap.asImageBitmap(),
                                            contentDescription = "Código QR CoDi para pagar",
                                            contentScale = ContentScale.Fit,
                                            modifier = Modifier.fillMaxSize(),
                                        )
                                        Surface(
                                            color = IndigoMaya,
                                            shape = RoundedCornerShape(10.dp),
                                            border = BorderStroke(2.dp, Color.White),
                                        ) {
                                            Text(
                                                text = "CoDi",
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                            )
                                        }
                                    } else {
                                        CircularProgressIndicator(color = IndigoMaya)
                                    }
                                }

                                if (!uiState.isPaid) {
                                    Surface(
                                        color = TextileLilac,
                                        shape = RoundedCornerShape(50),
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.Schedule,
                                                contentDescription = null,
                                                tint = OnTextileLilacContainer,
                                                modifier = Modifier.size(16.dp),
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "Vence en: ${uiState.countdownLabel}",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                color = OnTextileLilacContainer,
                                            )
                                        }
                                    }
                                }

                                Text(
                                    text = "Referencia ${order.paymentProvider} • ${order.codiReference}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MountainSlate,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }

                        if (!uiState.isPaid) {
                            Button(
                                onClick = onConfirmPayment,
                                enabled = !uiState.isVerifyingPayment,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = IndigoMaya,
                                    contentColor = Color.White,
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 52.dp),
                            ) {
                                if (uiState.isVerifyingPayment) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        color = Color.White,
                                        strokeWidth = 2.dp,
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Outlined.CheckCircle,
                                        contentDescription = null,
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Confirmar pago",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }
                            }
                        } else {
                            Surface(
                                color = JadeLight,
                                shape = RoundedCornerShape(18.dp),
                                border = BorderStroke(1.2.dp, QuetzalTurquoise),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(40.dp)
                                                .clip(CircleShape)
                                                .background(QuetzalTurquoise),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.CheckCircle,
                                                contentDescription = null,
                                                tint = Color.White,
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "¡Pago de ${RouteFormatters.formatMxn(order.amount)} MXN recibido!",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = OnJadeContainer,
                                            )
                                            Text(
                                                text = "Notificación Push enviada a conductor y pasajero",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = OnJadeContainer.copy(alpha = 0.85f),
                                            )
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Surface(
                                            color = SurfaceCard,
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.weight(1f),
                                        ) {
                                            Text(
                                                text = "Conductor: +${RouteFormatters.formatMxn(order.driverContribution)} OK",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = QuetzalTurquoise,
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier.padding(8.dp),
                                            )
                                        }
                                        Surface(
                                            color = SurfaceCard,
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.weight(1f),
                                        ) {
                                            Text(
                                                text = "Pasajero: PAGADO OK",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = IndigoMaya,
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier.padding(8.dp),
                                            )
                                        }
                                    }

                                    Button(
                                        onClick = onNavigateBack,
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = QuetzalTurquoise,
                                            contentColor = Color.White,
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp),
                                    ) {
                                        Text(
                                            text = "Volver a ruta en curso",
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    uiState.error?.let { err ->
                        InlineErrorBanner(message = err)
                        if (order == null) {
                            OutlinedButton(
                                onClick = onRetryGenerate,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text("Reintentar generar QR", color = IndigoMaya)
                            }
                        }
                    }

                    Text(
                        text = "Paga desde tu app bancaria o CoDi en segundos",
                        style = MaterialTheme.typography.labelSmall,
                        color = MountainSlate,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun DriverCheckoutQrPaidPreview() {
    KomonBeTheme {
        DriverCheckoutQrContent(
            uiState = DriverQrUIState(
                bookingId = 45,
                order = CodiOrder(
                    bookingId = 45,
                    routeId = 12,
                    passengerName = "Ana López",
                    subDistanceKm = 12.5,
                    codiReference = "KMB-94821",
                    qrPayload = "CODI://PAY?ref=KMB-94821",
                    amount = 18.59,
                    driverContribution = 16.90,
                    serviceFee = 1.69,
                    status = BookingStatus.PAID,
                    paymentProvider = "api.pey",
                    expiresAt = "2026-12-03T16:00:00Z",
                ),
                isPaid = true,
            ),
            onNavigateBack = {},
            onRetryGenerate = {},
            onConfirmPayment = {},
        )
    }
}

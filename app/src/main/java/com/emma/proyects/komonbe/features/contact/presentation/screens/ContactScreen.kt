package com.emma.proyects.komonbe.features.contact.presentation.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.SupportAgent
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.emma.proyects.komonbe.features.auth.presentation.components.InlineErrorBanner
import com.emma.proyects.komonbe.features.auth.presentation.components.KomonBePrimaryButton
import com.emma.proyects.komonbe.features.auth.presentation.components.KomonBeSuccessBanner
import com.emma.proyects.komonbe.features.auth.presentation.components.TzotzilGrecaBorder
import com.emma.proyects.komonbe.features.auth.presentation.components.TzotzilPatternBackground
import com.emma.proyects.komonbe.features.auth.presentation.components.TzotzilPatternStyle
import com.emma.proyects.komonbe.features.auth.presentation.components.authTextFieldColors
import com.emma.proyects.komonbe.features.contact.domain.entities.ContactCategory
import com.emma.proyects.komonbe.features.contact.presentation.viewmodels.ContactViewModel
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
import java.net.URLEncoder

@Composable
fun ContactScreen(
    onNavigateBack: () -> Unit,
    viewModel: ContactViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val launchSafeIntent: (Intent, String) -> Unit = { intent, fallbackError ->
        runCatching {
            context.startActivity(intent)
        }.onFailure {
            scope.launch { snackbarHostState.showSnackbar(fallbackError) }
        }
    }

    ContactContent(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onNavigateBack = onNavigateBack,
        onNameChange = viewModel::onNameChange,
        onEmailChange = viewModel::onEmailChange,
        onSubjectChange = viewModel::onSubjectChange,
        onMessageChange = viewModel::onMessageChange,
        onCategorySelected = viewModel::onCategorySelected,
        onSubmitClick = viewModel::onSubmitClick,
        onDismissMessages = viewModel::dismissMessages,
        onOpenEmailIntent = {
            val subject = URLEncoder.encode("Soporte KomonBe", "UTF-8")
            val intent = Intent(Intent.ACTION_SENDTO).apply {
                data = Uri.parse("mailto:${uiState.supportChannels.email}?subject=$subject")
            }
            launchSafeIntent(intent, "No se encontró una app de correo instalada.")
        },
        onOpenPhoneIntent = {
            val intent = Intent(Intent.ACTION_DIAL).apply {
                data = Uri.parse("tel:${uiState.supportChannels.phone}")
            }
            launchSafeIntent(intent, "No fue posible abrir el marcador telefónico.")
        },
        onOpenWhatsAppIntent = {
            val text = URLEncoder.encode("Hola equipo KomonBe, necesito ayuda con mi cuenta o viaje.", "UTF-8")
            val intent = Intent(
                Intent.ACTION_VIEW,
                Uri.parse("https://wa.me/${uiState.supportChannels.whatsappNumber}?text=$text"),
            )
            launchSafeIntent(intent, "No se pudo abrir WhatsApp o navegador.")
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ContactContent(
    uiState: ContactUIState,
    snackbarHostState: SnackbarHostState,
    onNavigateBack: () -> Unit,
    onNameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onSubjectChange: (String) -> Unit,
    onMessageChange: (String) -> Unit,
    onCategorySelected: (ContactCategory) -> Unit,
    onSubmitClick: () -> Unit,
    onDismissMessages: () -> Unit,
    onOpenEmailIntent: () -> Unit,
    onOpenPhoneIntent: () -> Unit,
    onOpenWhatsAppIntent: () -> Unit,
) {
    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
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
                            text = "Contáctame",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = ObsidianInk,
                        )
                        Text(
                            text = "Soporte directo KomonBe",
                            style = MaterialTheme.typography.bodySmall,
                            color = MountainSlate,
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceCard),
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
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding(),
            ) {
                TzotzilGrecaBorder()

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Surface(
                        color = SurfaceCard,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, LightThreadOutline),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Outlined.SupportAgent,
                                    contentDescription = null,
                                    tint = IndigoMaya,
                                    modifier = Modifier.size(22.dp),
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Canales rápidos de atención",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = ObsidianInk,
                                )
                            }

                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                OutlinedButton(
                                    onClick = onOpenEmailIntent,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, IndigoMaya),
                                    modifier = Modifier.heightIn(min = 48.dp),
                                ) {
                                    Icon(Icons.Outlined.Email, contentDescription = null, tint = IndigoMaya, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Correo", color = IndigoMaya)
                                }

                                OutlinedButton(
                                    onClick = onOpenPhoneIntent,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, QuetzalTurquoise),
                                    modifier = Modifier.heightIn(min = 48.dp),
                                ) {
                                    Icon(Icons.Outlined.Phone, contentDescription = null, tint = QuetzalTurquoise, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Teléfono", color = QuetzalTurquoise)
                                }

                                OutlinedButton(
                                    onClick = onOpenWhatsAppIntent,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, QuetzalTurquoise),
                                    modifier = Modifier.heightIn(min = 48.dp),
                                ) {
                                    Icon(Icons.AutoMirrored.Rounded.Chat, contentDescription = null, tint = QuetzalTurquoise, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("WhatsApp", color = QuetzalTurquoise)
                                }
                            }
                        }
                    }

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
                                text = "Envíanos un mensaje",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = ObsidianInk,
                            )

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                ContactCategory.entries.forEach { category ->
                                    val selected = uiState.selectedCategory == category
                                    FilterChip(
                                        selected = selected,
                                        onClick = { onCategorySelected(category) },
                                        label = { Text(category.label) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = IndigoMayaLight,
                                            selectedLabelColor = OnIndigoMayaContainer,
                                        ),
                                    )
                                }
                            }

                            OutlinedTextField(
                                value = uiState.name,
                                onValueChange = onNameChange,
                                label = { Text("Nombre completo") },
                                leadingIcon = { Icon(Icons.Outlined.Person, contentDescription = null, tint = MountainSlate) },
                                singleLine = true,
                                isError = uiState.fieldErrors["name"] != null,
                                supportingText = uiState.fieldErrors["name"]?.let { err -> { Text(err) } },
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                                shape = RoundedCornerShape(12.dp),
                                colors = authTextFieldColors(),
                                modifier = Modifier.fillMaxWidth(),
                            )

                            OutlinedTextField(
                                value = uiState.email,
                                onValueChange = onEmailChange,
                                label = { Text("Correo electrónico") },
                                leadingIcon = { Icon(Icons.Outlined.Email, contentDescription = null, tint = MountainSlate) },
                                singleLine = true,
                                isError = uiState.fieldErrors["email"] != null,
                                supportingText = uiState.fieldErrors["email"]?.let { err -> { Text(err) } },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                                shape = RoundedCornerShape(12.dp),
                                colors = authTextFieldColors(),
                                modifier = Modifier.fillMaxWidth(),
                            )

                            OutlinedTextField(
                                value = uiState.subject,
                                onValueChange = onSubjectChange,
                                label = { Text("Asunto") },
                                singleLine = true,
                                isError = uiState.fieldErrors["subject"] != null,
                                supportingText = uiState.fieldErrors["subject"]?.let { err -> { Text(err) } },
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                                shape = RoundedCornerShape(12.dp),
                                colors = authTextFieldColors(),
                                modifier = Modifier.fillMaxWidth(),
                            )

                            OutlinedTextField(
                                value = uiState.message,
                                onValueChange = onMessageChange,
                                label = { Text("Mensaje") },
                                minLines = 3,
                                maxLines = 5,
                                isError = uiState.fieldErrors["message"] != null,
                                supportingText = uiState.fieldErrors["message"]?.let { err -> { Text(err) } },
                                shape = RoundedCornerShape(12.dp),
                                colors = authTextFieldColors(),
                                modifier = Modifier.fillMaxWidth(),
                            )

                            AnimatedVisibility(visible = uiState.error != null) {
                                InlineErrorBanner(message = uiState.error.orEmpty())
                            }

                            AnimatedVisibility(visible = uiState.successMessage != null) {
                                KomonBeSuccessBanner(
                                    message = uiState.successMessage.orEmpty(),
                                    onDismiss = onDismissMessages,
                                )
                            }

                            KomonBePrimaryButton(
                                text = if (uiState.error != null) "Reintentar envío" else "Enviar mensaje",
                                isLoading = uiState.isSubmitting,
                                onClick = onSubmitClick,
                            )
                        }
                    }

                    if (uiState.myTickets.isNotEmpty()) {
                        Surface(
                            color = SurfaceCard,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, LightThreadOutline),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    text = "Solicitudes recientes",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = ObsidianInk,
                                )
                                uiState.myTickets.take(5).forEach { ticket ->
                                    Surface(
                                        color = MaterialTheme.colorScheme.background,
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, LightThreadOutline),
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Text(
                                                text = "#${ticket.id} • ${ticket.category.label}: ${ticket.subject}",
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.SemiBold,
                                                color = IndigoMaya,
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = ticket.message,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MountainSlate,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ContactScreenPreview() {
    KomonBeTheme {
        ContactContent(
            uiState = ContactUIState(
                name = "Ana López",
                email = "ana@gmail.com",
                subject = "Duda con cobro CoDi",
                message = "Quisiera confirmar cómo escanear el código QR del conductor.",
            ),
            snackbarHostState = remember { SnackbarHostState() },
            onNavigateBack = {},
            onNameChange = {},
            onEmailChange = {},
            onSubjectChange = {},
            onMessageChange = {},
            onCategorySelected = {},
            onSubmitClick = {},
            onDismissMessages = {},
            onOpenEmailIntent = {},
            onOpenPhoneIntent = {},
            onOpenWhatsAppIntent = {},
        )
    }
}

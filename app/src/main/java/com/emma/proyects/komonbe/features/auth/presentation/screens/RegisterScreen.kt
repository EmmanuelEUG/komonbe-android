package com.emma.proyects.komonbe.features.auth.presentation.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.emma.proyects.komonbe.features.auth.domain.entities.UserRole
import com.emma.proyects.komonbe.features.auth.presentation.components.InlineErrorBanner
import com.emma.proyects.komonbe.features.auth.presentation.components.KomonBePrimaryButton
import com.emma.proyects.komonbe.features.auth.presentation.components.TzotzilGrecaBorder
import com.emma.proyects.komonbe.features.auth.presentation.components.TzotzilPatternBackground
import com.emma.proyects.komonbe.features.auth.presentation.components.authTextFieldColors
import com.emma.proyects.komonbe.features.auth.presentation.viewmodels.RegisterViewModel
import com.emma.proyects.komonbe.ui.theme.HighlandMist
import com.emma.proyects.komonbe.ui.theme.InactiveCardBorder
import com.emma.proyects.komonbe.ui.theme.IndigoMaya
import com.emma.proyects.komonbe.ui.theme.IndigoMayaLight
import com.emma.proyects.komonbe.ui.theme.KomonBeTheme
import com.emma.proyects.komonbe.ui.theme.LightThreadOutline
import com.emma.proyects.komonbe.ui.theme.MountainSlate
import com.emma.proyects.komonbe.ui.theme.ObsidianInk
import com.emma.proyects.komonbe.ui.theme.OnIndigoMayaContainer
import com.emma.proyects.komonbe.ui.theme.SurfaceCard

@Composable
fun RegisterScreen(
    onNavigateBack: () -> Unit,
    onRegisterSuccess: () -> Unit,
    viewModel: RegisterViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) {
            onRegisterSuccess()
        }
    }

    RegisterContent(
        uiState = uiState,
        onBackClick = onNavigateBack,
        onRoleSelected = viewModel::onRoleSelected,
        onFullNameChange = viewModel::onFullNameChange,
        onEmailChange = viewModel::onEmailChange,
        onPasswordChange = viewModel::onPasswordChange,
        onTogglePasswordVisibility = viewModel::togglePasswordVisibility,
        onVehicleBrandChange = viewModel::onVehicleBrandChange,
        onVehicleModelChange = viewModel::onVehicleModelChange,
        onVehiclePlatesChange = viewModel::onVehiclePlatesChange,
        onPassengerCapacitySelected = viewModel::onPassengerCapacitySelected,
        onRegisterClick = viewModel::onRegisterClick,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterContent(
    uiState: RegisterUIState,
    onBackClick: () -> Unit,
    onRoleSelected: (UserRole) -> Unit,
    onFullNameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onTogglePasswordVisibility: () -> Unit,
    onVehicleBrandChange: (String) -> Unit,
    onVehicleModelChange: (String) -> Unit,
    onVehiclePlatesChange: (String) -> Unit,
    onPassengerCapacitySelected: (Int) -> Unit,
    onRegisterClick: () -> Unit,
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
                        Text(
                            text = "Crear cuenta",
                            style = MaterialTheme.typography.titleLarge,
                            color = ObsidianInk,
                        )
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = onBackClick,
                            modifier = Modifier.size(48.dp),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Regresar",
                                tint = ObsidianInk,
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceCard),
                )
                TzotzilGrecaBorder()
            }
        },
        bottomBar = {
            Surface(
                color = SurfaceCard.copy(alpha = 0.96f),
                shadowElevation = 8.dp,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .imePadding()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                ) {
                    KomonBePrimaryButton(
                        text = "Crear cuenta y continuar",
                        isLoading = uiState.isLoading,
                        onClick = onRegisterClick,
                    )
                }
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
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "Selecciona tu rol principal",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MountainSlate,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    RoleOptionCard(
                        title = "Soy Pasajero",
                        subtitle = "Busco viajes",
                        icon = Icons.Rounded.Person,
                        selected = uiState.selectedRole == UserRole.PASSENGER,
                        onClick = { onRoleSelected(UserRole.PASSENGER) },
                        modifier = Modifier.weight(1f),
                    )
                    RoleOptionCard(
                        title = "Soy Conductor",
                        subtitle = "Comparto auto",
                        icon = Icons.Rounded.DirectionsCar,
                        selected = uiState.selectedRole == UserRole.DRIVER,
                        onClick = { onRoleSelected(UserRole.DRIVER) },
                        modifier = Modifier.weight(1f),
                    )
                }

                LabeledFormField(
                    label = "Nombre completo",
                    value = uiState.fullName,
                    onValueChange = onFullNameChange,
                    placeholder = "Emmanuel Urbina López",
                    error = uiState.fieldErrors["fullName"],
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Next,
                    ),
                )

                LabeledFormField(
                    label = "Correo electrónico",
                    value = uiState.email,
                    onValueChange = onEmailChange,
                    placeholder = "correo@ejemplo.com",
                    error = uiState.fieldErrors["email"],
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next,
                    ),
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Contraseña (mínimo 8 caracteres)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MountainSlate,
                    )
                    OutlinedTextField(
                        value = uiState.password,
                        onValueChange = onPasswordChange,
                        placeholder = { Text("••••••••") },
                        singleLine = true,
                        visualTransformation = if (uiState.isPasswordVisible) {
                            VisualTransformation.None
                        } else {
                            PasswordVisualTransformation()
                        },
                        trailingIcon = {
                            IconButton(
                                onClick = onTogglePasswordVisibility,
                                modifier = Modifier.size(48.dp),
                            ) {
                                Icon(
                                    imageVector = if (uiState.isPasswordVisible) {
                                        Icons.Outlined.VisibilityOff
                                    } else {
                                        Icons.Outlined.Visibility
                                    },
                                    contentDescription = if (uiState.isPasswordVisible) {
                                        "Ocultar contraseña"
                                    } else {
                                        "Mostrar contraseña"
                                    },
                                    tint = MountainSlate,
                                )
                            }
                        },
                        isError = uiState.fieldErrors["password"] != null,
                        supportingText = uiState.fieldErrors["password"]?.let { err ->
                            { Text(text = err, style = MaterialTheme.typography.labelSmall) }
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = if (uiState.selectedRole == UserRole.DRIVER) {
                                ImeAction.Next
                            } else {
                                ImeAction.Done
                            },
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                if (uiState.selectedRole == UserRole.PASSENGER) {
                                    onRegisterClick()
                                }
                            },
                        ),
                        shape = RoundedCornerShape(12.dp),
                        colors = authTextFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp),
                    )
                }

                AnimatedVisibility(visible = uiState.selectedRole == UserRole.DRIVER) {
                    VehicleFormCard(
                        brand = uiState.vehicleBrand,
                        model = uiState.vehicleModel,
                        plates = uiState.vehiclePlates,
                        passengerCapacity = uiState.passengerCapacity,
                        fieldErrors = uiState.fieldErrors,
                        onBrandChange = onVehicleBrandChange,
                        onModelChange = onVehicleModelChange,
                        onPlatesChange = onVehiclePlatesChange,
                        onCapacitySelected = onPassengerCapacitySelected,
                        onSubmit = onRegisterClick,
                    )
                }

                AnimatedVisibility(visible = uiState.error != null) {
                    InlineErrorBanner(message = uiState.error.orEmpty())
                }

                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun RoleOptionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val containerColor = if (selected) IndigoMayaLight else SurfaceCard
    val border = if (selected) BorderStroke(2.dp, IndigoMaya) else BorderStroke(1.dp, InactiveCardBorder)
    val contentColor = if (selected) OnIndigoMayaContainer else ObsidianInk
    val secondaryTextColor = if (selected) OnIndigoMayaContainer.copy(alpha = 0.85f) else MountainSlate

    Surface(
        color = containerColor,
        shape = RoundedCornerShape(12.dp),
        border = border,
        modifier = modifier
            .heightIn(min = 72.dp)
            .clip(RoundedCornerShape(12.dp))
            .semantics(mergeDescendants = true) { this.selected = selected }
            .clickable(role = Role.RadioButton, onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) IndigoMaya else MountainSlate,
                modifier = Modifier.size(22.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = contentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = secondaryTextColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun LabeledFormField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    error: String?,
    keyboardOptions: KeyboardOptions,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MountainSlate,
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = { Text(placeholder) },
            singleLine = true,
            isError = error != null,
            supportingText = error?.let { err ->
                { Text(text = err, style = MaterialTheme.typography.labelSmall) }
            },
            keyboardOptions = keyboardOptions,
            shape = RoundedCornerShape(12.dp),
            colors = authTextFieldColors(),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp),
        )
    }
}

@Composable
private fun VehicleFormCard(
    brand: String,
    model: String,
    plates: String,
    passengerCapacity: Int,
    fieldErrors: Map<String, String>,
    onBrandChange: (String) -> Unit,
    onModelChange: (String) -> Unit,
    onPlatesChange: (String) -> Unit,
    onCapacitySelected: (Int) -> Unit,
    onSubmit: () -> Unit,
) {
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
                text = "Datos básicos de tu vehículo",
                style = MaterialTheme.typography.titleMedium,
                color = ObsidianInk,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedTextField(
                    value = brand,
                    onValueChange = onBrandChange,
                    label = { Text("Marca") },
                    placeholder = { Text("Nissan") },
                    singleLine = true,
                    isError = fieldErrors["vehicle.brand"] != null,
                    supportingText = fieldErrors["vehicle.brand"]?.let { err ->
                        { Text(text = err, style = MaterialTheme.typography.labelSmall) }
                    },
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Next,
                    ),
                    shape = RoundedCornerShape(12.dp),
                    colors = authTextFieldColors(),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 56.dp),
                )

                OutlinedTextField(
                    value = model,
                    onValueChange = onModelChange,
                    label = { Text("Modelo") },
                    placeholder = { Text("Versa 2022") },
                    singleLine = true,
                    isError = fieldErrors["vehicle.model"] != null,
                    supportingText = fieldErrors["vehicle.model"]?.let { err ->
                        { Text(text = err, style = MaterialTheme.typography.labelSmall) }
                    },
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Next,
                    ),
                    shape = RoundedCornerShape(12.dp),
                    colors = authTextFieldColors(),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 56.dp),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top,
            ) {
                OutlinedTextField(
                    value = plates,
                    onValueChange = onPlatesChange,
                    label = { Text("Placas") },
                    placeholder = { Text("DSK-892-A") },
                    singleLine = true,
                    isError = fieldErrors["vehicle.plates"] != null,
                    supportingText = fieldErrors["vehicle.plates"]?.let { err ->
                        { Text(text = err, style = MaterialTheme.typography.labelSmall) }
                    },
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Characters,
                        imeAction = ImeAction.Done,
                    ),
                    keyboardActions = KeyboardActions(onDone = { onSubmit() }),
                    shape = RoundedCornerShape(12.dp),
                    colors = authTextFieldColors(),
                    modifier = Modifier
                        .weight(0.84f)
                        .heightIn(min = 56.dp),
                )

                Column(
                    modifier = Modifier.weight(1.16f),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = "Asientos de pasajeros:",
                        style = MaterialTheme.typography.labelSmall,
                        color = MountainSlate,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        (1..4).forEach { seats ->
                            CapacityCircleChip(
                                seats = seats,
                                selected = passengerCapacity == seats,
                                onClick = { onCapacitySelected(seats) },
                            )
                        }
                    }
                    fieldErrors["vehicle.passengerCapacity"]?.let { err ->
                        Text(
                            text = err,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                }
            }

            Text(
                text = "La capacidad define el prorrateo colaborativo.",
                style = MaterialTheme.typography.labelSmall,
                color = MountainSlate,
            )
        }
    }
}

@Composable
private fun CapacityCircleChip(
    seats: Int,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .defaultMinSize(minWidth = 36.dp, minHeight = 48.dp)
            .clip(CircleShape)
            .semantics { this.selected = selected }
            .clickable(role = Role.RadioButton, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = CircleShape,
            color = if (selected) IndigoMaya else SurfaceCard,
            border = if (selected) null else BorderStroke(1.dp, LightThreadOutline),
            modifier = Modifier.size(34.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = seats.toString(),
                    style = MaterialTheme.typography.labelLarge,
                    color = if (selected) Color.White else ObsidianInk,
                )
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun RegisterPassengerPreview() {
    KomonBeTheme {
        RegisterContent(
            uiState = RegisterUIState(selectedRole = UserRole.PASSENGER),
            onBackClick = {},
            onRoleSelected = {},
            onFullNameChange = {},
            onEmailChange = {},
            onPasswordChange = {},
            onTogglePasswordVisibility = {},
            onVehicleBrandChange = {},
            onVehicleModelChange = {},
            onVehiclePlatesChange = {},
            onPassengerCapacitySelected = {},
            onRegisterClick = {},
        )
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun RegisterDriverPreview() {
    KomonBeTheme {
        RegisterContent(
            uiState = RegisterUIState(
                selectedRole = UserRole.DRIVER,
                fullName = "Emmanuel Urbina López",
                email = "emmanuel.urbina@gmail.com",
                password = "Password123!",
                vehicleBrand = "Nissan",
                vehicleModel = "Versa 2022",
                vehiclePlates = "DSK-892-A",
                passengerCapacity = 4,
            ),
            onBackClick = {},
            onRoleSelected = {},
            onFullNameChange = {},
            onEmailChange = {},
            onPasswordChange = {},
            onTogglePasswordVisibility = {},
            onVehicleBrandChange = {},
            onVehicleModelChange = {},
            onVehiclePlatesChange = {},
            onPassengerCapacitySelected = {},
            onRegisterClick = {},
        )
    }
}

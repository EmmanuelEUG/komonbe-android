package com.emma.proyects.komonbe.features.auth.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.emma.proyects.komonbe.ui.theme.IndigoMaya
import com.emma.proyects.komonbe.ui.theme.LightThreadOutline
import com.emma.proyects.komonbe.ui.theme.MountainSlate
import com.emma.proyects.komonbe.ui.theme.ObsidianInk
import com.emma.proyects.komonbe.ui.theme.SurfaceCard

@Composable
fun VehicleFormCard(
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
    modifier: Modifier = Modifier,
    title: String = "Datos básicos de tu vehículo",
    errorKeyPrefix: String = "vehicle.",
) {
    Surface(
        color = SurfaceCard,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, LightThreadOutline),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = ObsidianInk,
            )
            VehicleFormFields(
                brand = brand,
                model = model,
                plates = plates,
                passengerCapacity = passengerCapacity,
                fieldErrors = fieldErrors,
                errorKeyPrefix = errorKeyPrefix,
                onBrandChange = onBrandChange,
                onModelChange = onModelChange,
                onPlatesChange = onPlatesChange,
                onCapacitySelected = onCapacitySelected,
                onSubmit = onSubmit,
            )
        }
    }
}

@Composable
fun VehicleFormFields(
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
    modifier: Modifier = Modifier,
    errorKeyPrefix: String = "",
) {
    val brandError = fieldErrors["${errorKeyPrefix}brand"]
    val modelError = fieldErrors["${errorKeyPrefix}model"]
    val platesError = fieldErrors["${errorKeyPrefix}plates"]
    val capacityError = fieldErrors["${errorKeyPrefix}passengerCapacity"]

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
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
                isError = brandError != null,
                supportingText = brandError?.let { err ->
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
                isError = modelError != null,
                supportingText = modelError?.let { err ->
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
                isError = platesError != null,
                supportingText = platesError?.let { err ->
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
                capacityError?.let { err ->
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

@Composable
fun CapacityCircleChip(
    seats: Int,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .defaultMinSize(minWidth = 36.dp, minHeight = 48.dp)
            .clip(CircleShape)
            .semantics {
                this.selected = selected
                contentDescription = "$seats asientos disponibles"
            }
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

package com.emma.proyects.komonbe.features.routes.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.emma.proyects.komonbe.features.routes.domain.entities.PlacePreset
import com.emma.proyects.komonbe.ui.theme.HighlandMist
import com.emma.proyects.komonbe.ui.theme.IndigoMaya
import com.emma.proyects.komonbe.ui.theme.IndigoMayaLight
import com.emma.proyects.komonbe.ui.theme.JadeLight
import com.emma.proyects.komonbe.ui.theme.LightThreadOutline
import com.emma.proyects.komonbe.ui.theme.MountainSlate
import com.emma.proyects.komonbe.ui.theme.ObsidianInk
import com.emma.proyects.komonbe.ui.theme.SurfaceCard

@Composable
fun PointSelectorField(
    pointTag: String,
    dotColor: Color,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = HighlandMist,
        shape = RoundedCornerShape(12.dp),
        border = if (selected) {
            BorderStroke(1.5.dp, IndigoMaya)
        } else {
            BorderStroke(1.dp, LightThreadOutline)
        },
        modifier = modifier
            .heightIn(min = 44.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .semantics {
                contentDescription = "Punto $pointTag: $label"
            },
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(dotColor),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = ObsidianInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
fun PlacePresetsRow(
    presets: List<PlacePreset>,
    originLabel: String,
    destinationLabel: String,
    onSelectPreset: (PlacePreset) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        contentPadding = PaddingValues(vertical = 2.dp),
    ) {
        items(presets, key = { it.label }) { preset ->
            val isSelectedOrigin = preset.label == originLabel
            val isSelectedDest = preset.label == destinationLabel
            Surface(
                color = when {
                    isSelectedOrigin -> JadeLight
                    isSelectedDest -> IndigoMayaLight
                    else -> HighlandMist
                },
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, LightThreadOutline),
                modifier = Modifier.clickable { onSelectPreset(preset) },
            ) {
                Text(
                    text = preset.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = ObsidianInk,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                )
            }
        }
    }
}

@Composable
fun CompactFilterPill(
    icon: ImageVector,
    text: String,
    onClick: () -> Unit,
) {
    FilterChip(
        selected = false,
        onClick = onClick,
        leadingIcon = {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MountainSlate,
                modifier = Modifier.size(16.dp),
            )
        },
        label = {
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                color = ObsidianInk,
                maxLines = 1,
                softWrap = false,
            )
        },
        shape = RoundedCornerShape(50),
        colors = FilterChipDefaults.filterChipColors(
            containerColor = SurfaceCard,
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = false,
            borderColor = LightThreadOutline,
        ),
    )
}

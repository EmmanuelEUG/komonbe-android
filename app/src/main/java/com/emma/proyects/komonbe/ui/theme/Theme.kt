package com.emma.proyects.komonbe.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val TzotzilLightColorScheme = lightColorScheme(
    primary = IndigoMaya,
    onPrimary = OnIndigoMaya,
    primaryContainer = IndigoMayaLight,
    onPrimaryContainer = OnIndigoMayaContainer,
    secondary = QuetzalTurquoise,
    onSecondary = OnQuetzalTurquoise,
    secondaryContainer = JadeLight,
    onSecondaryContainer = OnJadeContainer,
    tertiary = ZinacantanPurple,
    onTertiary = OnZinacantanPurple,
    tertiaryContainer = TextileLilac,
    onTertiaryContainer = OnTextileLilacContainer,
    background = HighlandMist,
    onBackground = ObsidianInk,
    surface = HighlandMist,
    onSurface = ObsidianInk,
    surfaceVariant = IndigoMayaLight,
    onSurfaceVariant = MountainSlate,
    surfaceContainerLowest = SurfaceCard,
    outline = InactiveCardBorder,
    outlineVariant = LightThreadOutline,
    error = AlertRed,
    onError = OnAlertRed,
    errorContainer = AlertRedContainer,
    onErrorContainer = OnAlertRedContainer,
)

@Composable
fun KomonBeTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = TzotzilLightColorScheme,
        typography = Typography,
        content = content,
    )
}

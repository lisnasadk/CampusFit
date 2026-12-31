package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val CampusLightColorScheme = lightColorScheme(
    primary = CampusForest,
    onPrimary = CampusSurface,
    primaryContainer = CampusLime,
    onPrimaryContainer = CampusForest,
    secondary = CampusLimeText,
    onSecondary = CampusSurface,
    secondaryContainer = CampusLimeTint,
    onSecondaryContainer = CampusForest,
    tertiary = CampusWaterAccent,
    onTertiary = CampusSurface,
    tertiaryContainer = CampusWaterTint,
    onTertiaryContainer = CampusForest,
    background = CampusBackground,
    onBackground = CampusForest,
    surface = CampusSurface,
    onSurface = CampusForest,
    surfaceVariant = CampusSurfaceMuted,
    onSurfaceVariant = CampusForestMuted,
    surfaceContainerLowest = CampusSurface,
    surfaceContainerLow = CampusBackground,
    surfaceContainer = CampusSurfaceMuted,
    surfaceContainerHigh = CampusForestSoft,
    surfaceContainerHighest = CampusBorder,
    outline = CampusBorder,
    outlineVariant = CampusBorder,
    error = CampusError,
    onError = CampusSurface,
    errorContainer = CampusErrorContainer,
    onErrorContainer = CampusError,
)

private val CampusShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun CampusFitTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = CampusLightColorScheme,
        typography = CampusTypography,
        shapes = CampusShapes,
        content = content,
    )
}

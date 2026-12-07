package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ArjunDarkColorScheme = darkColorScheme(
    primary = AuroraCyan,
    onPrimary = DeepOnAccent,
    primaryContainer = CosmicSurfaceHighest,
    onPrimaryContainer = AuroraCyan,
    secondary = AuroraIndigo,
    onSecondary = DeepOnAccent,
    secondaryContainer = CosmicSurfaceElevated,
    onSecondaryContainer = StarlightPrimary,
    tertiary = AuroraViolet,
    onTertiary = DeepOnAccent,
    background = CosmicVoid,
    onBackground = StarlightPrimary,
    surface = CosmicSurface,
    onSurface = StarlightPrimary,
    surfaceVariant = CosmicSurfaceElevated,
    onSurfaceVariant = StarlightSecondary,
    surfaceContainerLowest = CosmicVoid,
    surfaceContainerLow = CosmicSurface,
    surfaceContainer = CosmicSurfaceElevated,
    surfaceContainerHigh = CosmicSurfaceHighest,
    outline = CosmicBorder,
    outlineVariant = CosmicBorder,
    error = AuroraRose,
    onError = DeepOnAccent
)

val ArjunShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun ArjunAITheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = ArjunDarkColorScheme,
        typography = ArjunTypography,
        shapes = ArjunShapes,
        content = content
    )
}

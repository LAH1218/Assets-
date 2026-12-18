package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = EmeraldOnPrimary,
    primaryContainer = EmeraldContainer,
    onPrimaryContainer = EmeraldOnContainer,
    secondary = BrassSecondary,
    onSecondary = BrassOnSecondary,
    secondaryContainer = BrassContainer,
    onSecondaryContainer = BrassOnContainer,
    tertiary = TealTertiary,
    onTertiary = TealOnTertiary,
    tertiaryContainer = TealContainer,
    onTertiaryContainer = TealOnContainer,
    background = IvoryBackground,
    onBackground = IvoryOnBackground,
    surface = IvorySurface,
    onSurface = IvoryOnBackground,
    surfaceVariant = IvorySurfaceContainer,
    onSurfaceVariant = MutedText,
    surfaceContainerLowest = IvorySurfaceCard,
    surfaceContainerLow = IvorySurfaceContainerLow,
    surfaceContainer = IvorySurfaceContainer,
    surfaceContainerHigh = IvorySurfaceContainerHigh,
    outline = WarmOutline,
    outlineVariant = WarmOutlineVariant,
    error = DueCrimson,
    onError = EmeraldOnPrimary,
    errorContainer = DueCrimsonContainer,
    onErrorContainer = DueOnCrimsonContainer
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkEmeraldPrimary,
    onPrimary = DarkEmeraldOnPrimary,
    primaryContainer = DarkEmeraldContainer,
    onPrimaryContainer = DarkEmeraldOnContainer,
    secondary = DarkBrassSecondary,
    onSecondary = DarkBrassOnSecondary,
    secondaryContainer = DarkBrassContainer,
    onSecondaryContainer = DarkBrassOnContainer,
    tertiary = DarkTealTertiary,
    onTertiary = DarkTealOnTertiary,
    tertiaryContainer = DarkTealContainer,
    onTertiaryContainer = DarkTealOnContainer,
    background = ForestDarkBackground,
    onBackground = ForestDarkOnBackground,
    surface = ForestDarkBackground,
    onSurface = ForestDarkOnBackground,
    surfaceVariant = ForestDarkSurfaceContainer,
    onSurfaceVariant = ForestDarkOnBackground.copy(alpha = 0.72f),
    surfaceContainerLowest = ForestDarkSurfaceContainerLow,
    surfaceContainerLow = ForestDarkSurfaceContainerLow,
    surfaceContainer = ForestDarkSurfaceContainer,
    surfaceContainerHigh = ForestDarkSurfaceContainerHigh,
    outline = ForestDarkOutline,
    outlineVariant = ForestDarkOutline.copy(alpha = 0.6f),
    error = DueCrimsonContainer,
    onError = DueOnCrimsonContainer,
    errorContainer = DueOnCrimsonContainer,
    onErrorContainer = DueCrimsonContainer
)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun SompodHisabTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}

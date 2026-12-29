package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LightColors = lightColorScheme(
    primary = NavyPrimary,
    onPrimary = OnNavyPrimary,
    primaryContainer = NavyMistContainer,
    onPrimaryContainer = OnNavyMistContainer,
    secondary = GoldSecondary,
    onSecondary = OnGoldSecondary,
    secondaryContainer = GoldWashContainer,
    onSecondaryContainer = OnGoldWashContainer,
    tertiary = SlateTertiary,
    onTertiary = OnSlateTertiary,
    tertiaryContainer = SandContainer,
    onTertiaryContainer = OnSandContainer,
    background = AlabasterBackground,
    onBackground = OnAlabaster,
    surface = CreamSurface,
    onSurface = OnAlabaster,
    surfaceVariant = CreamSurfaceHigh,
    onSurfaceVariant = SlateOnVariant,
    surfaceContainerLowest = CreamSurface,
    surfaceContainerLow = CreamSurfaceLow,
    surfaceContainer = CreamSurfaceHigh,
    surfaceContainerHigh = CreamSurfaceHighest,
    surfaceContainerHighest = CreamSurfaceHighest,
    outline = PebbleOutline,
    outlineVariant = PebbleOutlineVariant,
    error = ErrorCrimson,
    errorContainer = ErrorContainerLight,
    onErrorContainer = OnErrorContainerLight
)

private val DarkColors = darkColorScheme(
    primary = DarkNavyPrimary,
    onPrimary = DarkOnNavyPrimary,
    primaryContainer = DarkNavyContainer,
    onPrimaryContainer = DarkOnNavyContainer,
    secondary = DarkGoldSecondary,
    onSecondary = DarkOnGold,
    secondaryContainer = DarkGoldContainer,
    onSecondaryContainer = DarkOnGoldContainer,
    tertiary = DarkSlateTertiary,
    onTertiary = DarkOnSlate,
    background = ObsidianBackground,
    onBackground = DarkOnObsidian,
    surface = ObsidianSurface,
    onSurface = DarkOnObsidian,
    surfaceVariant = ObsidianSurfaceHigh,
    onSurfaceVariant = DarkOnVariant,
    surfaceContainerLowest = ObsidianBackground,
    surfaceContainerLow = ObsidianSurfaceLow,
    surfaceContainer = ObsidianSurface,
    surfaceContainerHigh = ObsidianSurfaceHigh,
    surfaceContainerHighest = ObsidianSurfaceHighest,
    outline = DarkOutline,
    outlineVariant = ObsidianSurfaceHigh
)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun HuanShiTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColors else LightColors

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = AppShapes,
        content = content
    )
}

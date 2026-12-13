package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val AtelierLightColorScheme = lightColorScheme(
    primary = AtelierTerracotta,
    onPrimary = Color.White,
    primaryContainer = AtelierTerracottaContainer,
    onPrimaryContainer = AtelierOnTerracottaContainer,
    secondary = AtelierSage,
    onSecondary = Color.White,
    secondaryContainer = AtelierSageContainer,
    onSecondaryContainer = AtelierOnSageContainer,
    tertiary = AtelierCharcoal,
    onTertiary = AtelierCream,
    background = AtelierCream,
    onBackground = AtelierCharcoal,
    surface = AtelierCream,
    onSurface = AtelierCharcoal,
    surfaceVariant = AtelierCreamSurface,
    onSurfaceVariant = AtelierCharcoalMuted,
    surfaceContainerLow = AtelierCreamSurface,
    surfaceContainer = AtelierCreamContainerHigh,
    surfaceContainerHigh = AtelierCreamContainerHigh,
    surfaceContainerHighest = AtelierCreamContainerHighest,
    outline = AtelierOutline,
    outlineVariant = AtelierOutlineVariant,
    error = AtelierError,
)

private val AtelierDarkColorScheme = darkColorScheme(
    primary = AtelierDarkTerracotta,
    onPrimary = Color(0xFF2B1006),
    primaryContainer = AtelierDarkTerracottaContainer,
    onPrimaryContainer = AtelierDarkOnTerracottaContainer,
    secondary = AtelierDarkSage,
    onSecondary = Color(0xFF12231B),
    secondaryContainer = AtelierDarkSageContainer,
    onSecondaryContainer = AtelierDarkOnSageContainer,
    tertiary = AtelierDarkInk,
    onTertiary = AtelierDarkBg,
    background = AtelierDarkBg,
    onBackground = AtelierDarkInk,
    surface = AtelierDarkSurface,
    onSurface = AtelierDarkInk,
    surfaceVariant = AtelierDarkSurfaceHigh,
    onSurfaceVariant = AtelierDarkInkMuted,
    surfaceContainerLow = AtelierDarkSurface,
    surfaceContainer = AtelierDarkSurfaceHigh,
    surfaceContainerHigh = AtelierDarkSurfaceHigh,
    surfaceContainerHighest = AtelierDarkSurfaceHighest,
    outline = AtelierDarkOutline,
    outlineVariant = AtelierDarkOutlineVariant,
)

val AtelierShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

@Composable
fun AtelierTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) AtelierDarkColorScheme else AtelierLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AtelierTypography,
        shapes = AtelierShapes,
        content = content,
    )
}

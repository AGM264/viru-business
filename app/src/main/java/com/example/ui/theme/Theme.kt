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

private val BarrioLightColorScheme = lightColorScheme(
    primary = CoralPrimary,
    onPrimary = PureWhite,
    primaryContainer = CoralSoftContainer,
    onPrimaryContainer = OnCoralSoftContainer,
    secondary = IndigoAnalytics,
    onSecondary = PureWhite,
    secondaryContainer = IndigoSoft,
    onSecondaryContainer = InkCharcoal,
    tertiary = EmeraldOpen,
    onTertiary = PureWhite,
    tertiaryContainer = EmeraldSoft,
    onTertiaryContainer = OnEmeraldSoft,
    background = AlabasterCanvas,
    onBackground = InkCharcoal,
    surface = PureWhite,
    onSurface = InkCharcoal,
    surfaceVariant = SoftGraySurface,
    onSurfaceVariant = SlateSecondary,
    outline = BorderHairline,
    outlineVariant = BorderHairline,
    error = ClosedRed,
    onError = PureWhite,
    errorContainer = ClosedRedSoft,
    onErrorContainer = ClosedRed
)

private val BarrioDarkColorScheme = darkColorScheme(
    primary = CoralPrimary,
    onPrimary = PureWhite,
    primaryContainer = Color(0xFF4C190D),
    onPrimaryContainer = Color(0xFFFFD8CE),
    secondary = Color(0xFF818CF8),
    onSecondary = InkCharcoal,
    secondaryContainer = Color(0xFF312E81),
    onSecondaryContainer = IndigoSoft,
    tertiary = Color(0xFF34D399),
    onTertiary = InkCharcoal,
    tertiaryContainer = Color(0xFF064E3B),
    onTertiaryContainer = EmeraldSoft,
    background = DarkCanvas,
    onBackground = DarkOnSurface,
    surface = DarkSurfaceCard,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceElevated,
    onSurfaceVariant = DarkOnSurfaceMuted,
    outline = DarkBorder,
    outlineVariant = DarkBorder,
    error = Color(0xFFF87171),
    onError = InkCharcoal,
    errorContainer = Color(0xFF7F1D1D),
    onErrorContainer = ClosedRedSoft
)

val BarrioShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun BarrioPromoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) BarrioDarkColorScheme else BarrioLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = BarrioTypography,
        shapes = BarrioShapes,
        content = content
    )
}

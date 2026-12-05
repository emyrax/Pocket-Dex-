package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val PocketDexColorScheme = darkColorScheme(
    primary = SolanaCyan,
    onPrimary = DarkCanvas,
    primaryContainer = DarkSurfaceHighlight,
    onPrimaryContainer = TextPrimary,
    secondary = SolanaTeal,
    onSecondary = DarkCanvas,
    secondaryContainer = PositiveGreenSoft,
    onSecondaryContainer = PositiveGreen,
    tertiary = SolanaGold,
    onTertiary = DarkCanvas,
    background = DarkCanvas,
    onBackground = TextPrimary,
    surface = DarkSurface,
    onSurface = TextPrimary,
    surfaceVariant = DarkSurfaceElevated,
    onSurfaceVariant = TextSecondary,
    outline = DarkCardBorder,
    error = NegativeRed,
    onError = TextPrimary,
    errorContainer = NegativeRedSoft,
    onErrorContainer = NegativeRed
)

val PocketDexShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun PocketDexTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = PocketDexColorScheme,
        typography = PocketDexTypography,
        shapes = PocketDexShapes,
        content = content
    )
}

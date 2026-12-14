package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val SmartKisanDarkColorScheme = darkColorScheme(
    primary = DarkLeafPrimary,
    onPrimary = DarkLeafOnPrimary,
    primaryContainer = DarkLeafContainer,
    onPrimaryContainer = DarkLeafOnContainer,
    secondary = DarkTerracottaSecondary,
    onSecondary = DarkTerracottaOnSecondary,
    secondaryContainer = DarkTerracottaContainer,
    onSecondaryContainer = DarkTerracottaOnContainer,
    tertiary = DarkAmberTertiary,
    onTertiary = DarkAmberOnTertiary,
    tertiaryContainer = DarkAmberContainer,
    onTertiaryContainer = DarkAmberOnContainer,
    background = ForestDarkBackground,
    onBackground = ForestDarkText,
    surface = ForestDarkSurface,
    onSurface = ForestDarkText,
    surfaceVariant = ForestDarkSurfaceVariant,
    onSurfaceVariant = ForestDarkMutedText,
    outline = EarthOutline
)

private val SmartKisanLightColorScheme = lightColorScheme(
    primary = LeafGreenPrimary,
    onPrimary = LeafGreenOnPrimary,
    primaryContainer = LeafGreenContainer,
    onPrimaryContainer = LeafGreenOnContainer,
    secondary = TerracottaSecondary,
    onSecondary = TerracottaOnSecondary,
    secondaryContainer = TerracottaContainer,
    onSecondaryContainer = TerracottaOnContainer,
    tertiary = HarvestAmberTertiary,
    onTertiary = HarvestAmberOnTertiary,
    tertiaryContainer = HarvestAmberContainer,
    onTertiaryContainer = HarvestAmberOnContainer,
    background = WarmParchmentBackground,
    onBackground = DarkSoilText,
    surface = WarmSurface,
    onSurface = DarkSoilText,
    surfaceVariant = WarmSurfaceVariant,
    onSurfaceVariant = MutedLeafText,
    outline = EarthOutline
)

private val SmartKisanShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp)
)

@Composable
fun SmartKisanTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) SmartKisanDarkColorScheme else SmartKisanLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = SmartKisanShapes,
        content = content
    )
}

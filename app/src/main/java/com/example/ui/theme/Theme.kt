package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val FruitSeasColorScheme = darkColorScheme(
    primary = SeaTurquoise,
    onPrimary = DarkInk,
    primaryContainer = OceanCard,
    onPrimaryContainer = SeaFoam,
    secondary = TreasureGold,
    onSecondary = DarkInk,
    secondaryContainer = ColorTokens.GoldContainer,
    onSecondaryContainer = TreasureGold,
    tertiary = CrimsonFlame,
    onTertiary = MistWhite,
    background = OceanAbyss,
    onBackground = MistWhite,
    surface = OceanDeep,
    onSurface = MistWhite,
    surfaceVariant = OceanSurface,
    onSurfaceVariant = MistMuted,
    outline = OceanBorder,
    outlineVariant = OceanCard,
    error = CrimsonFlame,
    onError = MistWhite
)

private object ColorTokens {
    val GoldContainer = androidx.compose.ui.graphics.Color(0xFF3E2E10)
}

private val FruitSeasShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun FruitSeasTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = FruitSeasColorScheme,
        typography = FruitSeasTypography,
        shapes = FruitSeasShapes,
        content = content
    )
}

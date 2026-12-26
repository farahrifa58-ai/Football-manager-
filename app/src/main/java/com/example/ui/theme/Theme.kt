package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val StadiumDarkColorScheme = darkColorScheme(
    primary = FloodlightEmerald,
    onPrimary = PitchObsidian,
    primaryContainer = ColorTokens.PrimaryContainer,
    onPrimaryContainer = TextPrimary,
    secondary = ChampionshipGold,
    onSecondary = PitchObsidian,
    secondaryContainer = ColorTokens.SecondaryContainer,
    onSecondaryContainer = ChampionshipGold,
    tertiary = TacticalSky,
    onTertiary = PitchObsidian,
    background = PitchObsidian,
    onBackground = TextPrimary,
    surface = StadiumSlate,
    onSurface = TextPrimary,
    surfaceVariant = TurfCard,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = PitchObsidian,
    surfaceContainerLow = StadiumSlate,
    surfaceContainer = TurfCard,
    surfaceContainerHigh = TurfCardElevated,
    surfaceContainerHighest = TurfBorder,
    outline = TurfBorder,
    outlineVariant = ColorTokens.OutlineSubtle,
    error = AlertCrimson,
    onError = PitchObsidian
)

private object ColorTokens {
    val PrimaryContainer = androidx.compose.ui.graphics.Color(0xFF0D4A36)
    val SecondaryContainer = androidx.compose.ui.graphics.Color(0xFF3A2D0B)
    val OutlineSubtle = androidx.compose.ui.graphics.Color(0xFF1E372D)
}

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun FootballManagerTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = StadiumDarkColorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}

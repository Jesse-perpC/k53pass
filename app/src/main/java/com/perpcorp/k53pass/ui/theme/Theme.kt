package com.perpcorp.k53pass.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightK53ColorScheme = lightColorScheme(
    primary = GuidanceEmerald,
    onPrimary = Color.White,
    primaryContainer = GuidanceEmeraldContainer,
    onPrimaryContainer = OnGuidanceEmeraldContainer,
    secondary = CommandCobalt,
    onSecondary = Color.White,
    secondaryContainer = CommandCobaltContainer,
    onSecondaryContainer = OnCommandCobaltContainer,
    tertiary = SignalAmber,
    onTertiary = AsphaltCharcoal,
    tertiaryContainer = SignalAmberContainer,
    onTertiaryContainer = OnSignalAmberContainer,
    error = RegulatoryCrimson,
    onError = Color.White,
    errorContainer = RegulatoryCrimsonContainer,
    onErrorContainer = OnRegulatoryCrimsonContainer,
    background = RoadChalk,
    onBackground = AsphaltCharcoal,
    surface = CardWhite,
    onSurface = AsphaltCharcoal,
    surfaceVariant = AsphaltSurfaceVariant,
    onSurfaceVariant = AsphaltSlate,
    outline = AsphaltOutline,
    outlineVariant = Color(0xFFD0D7E2)
)

private val DarkK53ColorScheme = darkColorScheme(
    primary = NightEmerald,
    onPrimary = Color(0xFF022C1B),
    primaryContainer = NightEmeraldContainer,
    onPrimaryContainer = Color(0xFFA7F3D0),
    secondary = NightCobalt,
    onSecondary = Color(0xFF0A1D42),
    secondaryContainer = Color(0xFF1E3A8A),
    onSecondaryContainer = Color(0xFFDBEAFE),
    tertiary = NightAmber,
    onTertiary = Color(0xFF2E1500),
    tertiaryContainer = Color(0xFF451A03),
    onTertiaryContainer = Color(0xFFFEF3C7),
    error = NightCrimson,
    onError = Color(0xFF450A0A),
    errorContainer = Color(0xFF7F1D1D),
    onErrorContainer = Color(0xFFFEE2E2),
    background = NightAsphalt,
    onBackground = Color(0xFFF1F5F9),
    surface = NightCard,
    onSurface = Color(0xFFF1F5F9),
    surfaceVariant = NightCardElevated,
    onSurfaceVariant = Color(0xFF94A3B8),
    outline = NightOutline,
    outlineVariant = Color(0xFF21262D)
)

val K53Shapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun K53PassTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkK53ColorScheme else LightK53ColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = K53Shapes,
        content = content
    )
}

package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = FrostCyan,
    onPrimary = MidnightObsidian,
    primaryContainer = Color(0xFF0E3A5C),
    onPrimaryContainer = WinterIce,
    secondary = AuroraMint,
    onSecondary = MidnightObsidian,
    secondaryContainer = Color(0xFF0F3D39),
    onSecondaryContainer = Color(0xFFCCFBF1),
    tertiary = ElectricIndigo,
    onTertiary = MidnightObsidian,
    background = MidnightObsidian,
    onBackground = SnowWhite,
    surface = DeepSapphire,
    onSurface = SnowWhite,
    surfaceVariant = AeroSurfaceVariant,
    onSurfaceVariant = MutedSlate,
    outline = SubtleBorder,
    error = CoralRose,
    onError = MidnightObsidian
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF0284C7),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE0F2FE),
    onPrimaryContainer = Color(0xFF0C4A6E),
    secondary = Color(0xFF0D9488),
    onSecondary = Color.White,
    background = Color(0xFFF1F5F9),
    onBackground = Color(0xFF0F172A),
    surface = Color.White,
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFE2E8F0),
    onSurfaceVariant = Color(0xFF475569),
    outline = Color(0xFFCBD5E1)
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

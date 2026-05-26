package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val VibrantPaletteColorScheme = lightColorScheme(
    primary = VibrantPalettePrimary,
    secondary = VibrantPaletteSecondary,
    tertiary = VibrantPaletteTertiary,
    background = VibrantPaletteBg,
    surface = VibrantPaletteSurface,
    onPrimary = Color.White,
    onSecondary = VibrantPaletteTextMain,
    onTertiary = VibrantPalettePrimary,
    onBackground = VibrantPaletteTextMain,
    onSurface = VibrantPaletteTextMain,
    surfaceVariant = VibrantPaletteSecondary,
    onSurfaceVariant = VibrantPaletteTextMuted,
    outlineVariant = VibrantPaletteAccentBorder
)

private val DarkFocusColorScheme = darkColorScheme(
    primary = DarkFocusPrimary,
    secondary = DarkFocusSecondary,
    tertiary = DarkFocusTertiary,
    background = DarkFocusBg,
    surface = DarkFocusSurface,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = Color(0xFFF1F5F9),
    onSurface = Color(0xFFF1F5F9),
    surfaceVariant = Color(0xFF262C3A),
    onSurfaceVariant = Color(0xFF94A3B8)
)

private val OceanBlueColorScheme = darkColorScheme(
    primary = OceanBluePrimary,
    secondary = OceanBlueSecondary,
    tertiary = OceanBlueTertiary,
    background = OceanBlueBg,
    surface = OceanBlueSurface,
    onPrimary = Color(0xFF0F172A),
    onSecondary = Color.White,
    onTertiary = Color(0xFF0F172A),
    onBackground = Color(0xFFF8FAFC),
    onSurface = Color(0xFFF8FAFC),
    surfaceVariant = Color(0xFF1E293B),
    onSurfaceVariant = Color(0xFF94A3B8)
)

private val AmoledColorScheme = darkColorScheme(
    primary = AmoledPrimary,
    secondary = AmoledSecondary,
    tertiary = AmoledTertiary,
    background = AmoledBg,
    surface = AmoledSurface,
    onPrimary = Color.Black,
    onSecondary = Color.White,
    onTertiary = Color.Black,
    onBackground = Color(0xFFECECEC),
    onSurface = Color(0xFFECECEC),
    surfaceVariant = Color(0xFF1B1B1B),
    onSurfaceVariant = Color(0xFFAAAAAA)
)

private val ForestGreenColorScheme = darkColorScheme(
    primary = ForestGreenPrimary,
    secondary = ForestGreenSecondary,
    tertiary = ForestGreenTertiary,
    background = ForestGreenBg,
    surface = ForestGreenSurface,
    onPrimary = Color(0xFF172018),
    onSecondary = Color.White,
    onTertiary = Color(0xFF172018),
    onBackground = Color(0xFFF4F9F4),
    onSurface = Color(0xFFF4F9F4),
    surfaceVariant = Color(0xFF2C3E2D),
    onSurfaceVariant = Color(0xFFA5BFA6)
)

private val SunsetOrangeColorScheme = darkColorScheme(
    primary = SunsetOrangePrimary,
    secondary = SunsetOrangeSecondary,
    tertiary = SunsetOrangeTertiary,
    background = SunsetOrangeBg,
    surface = SunsetOrangeSurface,
    onPrimary = Color(0xFF1C1310),
    onSecondary = Color.White,
    onTertiary = Color(0xFF1C1310),
    onBackground = Color(0xFFFFF6F4),
    onSurface = Color(0xFFFFF6F4),
    surfaceVariant = Color(0xFF382723),
    onSurfaceVariant = Color(0xFFD7CCC8)
)

@Composable
fun FocusFlowTheme(
    themeName: String = "Vibrant Palette",
    content: @Composable () -> Unit
) {
    val colorScheme = when (themeName) {
        "Vibrant Palette" -> VibrantPaletteColorScheme
        "Dark Focus" -> DarkFocusColorScheme
        "Ocean Blue" -> OceanBlueColorScheme
        "AMOLED Black" -> AmoledColorScheme
        "Forest Green" -> ForestGreenColorScheme
        "Sunset Orange" -> SunsetOrangeColorScheme
        else -> VibrantPaletteColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

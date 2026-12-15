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

private val DcDarkColorScheme = darkColorScheme(
    primary = DcCobaltBlue,
    onPrimary = Color.White,
    primaryContainer = DcCobaltContainer,
    onPrimaryContainer = TextPrimaryDark,
    secondary = JusticeGold,
    onSecondary = Color(0xFF1A1400),
    secondaryContainer = JusticeGoldContainer,
    onSecondaryContainer = JusticeGold,
    tertiary = EmeraldLantern,
    onTertiary = Color.White,
    tertiaryContainer = EmeraldContainer,
    onTertiaryContainer = EmeraldLantern,
    error = CrimsonAlert,
    onError = Color.White,
    errorContainer = CrimsonContainer,
    onErrorContainer = Color(0xFFFFB4AB),
    background = ObsidianBg,
    onBackground = TextPrimaryDark,
    surface = SlateSurface,
    onSurface = TextPrimaryDark,
    surfaceVariant = SlateSurfaceElevated,
    onSurfaceVariant = TextSecondaryDark,
    surfaceContainerLow = SlateSurface,
    surfaceContainer = SlateSurfaceElevated,
    surfaceContainerHigh = SlateSurfaceHighest,
    outline = PanelBorder,
    outlineVariant = Color(0xFF1E293B)
)

private val DcLightColorScheme = lightColorScheme(
    primary = DcCobaltLight,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD6E6FF),
    onPrimaryContainer = Color(0xFF001B3E),
    secondary = JusticeAmberLight,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFF0C2),
    onSecondaryContainer = Color(0xFF2B1E00),
    tertiary = EmeraldLantern,
    onTertiary = Color.White,
    error = CrimsonAlert,
    onError = Color.White,
    background = PrintPaperBg,
    onBackground = TextPrimaryLight,
    surface = PrintSurface,
    onSurface = TextPrimaryLight,
    surfaceVariant = PrintSurfaceVariant,
    onSurfaceVariant = TextSecondaryLight,
    outline = Color(0xFFCBD5E1)
)

val DcShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun DcVaultTheme(
    darkTheme: Boolean = true, // Dark Watchtower aesthetic by default; supports light toggle if desired
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme || isSystemInDarkTheme()) DcDarkColorScheme else DcLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = DcShapes,
        content = content
    )
}

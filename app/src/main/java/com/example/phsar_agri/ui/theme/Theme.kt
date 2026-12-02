package com.example.phsar_agri.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Material 3 uses these "roles" everywhere (buttons, cards, nav bar...).
// We map every role to a Phsar-Agri color so no default purple appears.
private val PhsarAgriColors = lightColorScheme(
    primary = PrimaryGreen,
    onPrimary = Color.White,
    primaryContainer = AccentSurface,
    onPrimaryContainer = PrimaryGreen,
    secondary = PrimaryGreen,
    onSecondary = Color.White,
    secondaryContainer = AccentSurface,     // the pill behind the selected nav icon
    onSecondaryContainer = PrimaryGreen,
    background = BackgroundLight,
    onBackground = TextPrimary,
    surface = SurfaceWhite,
    onSurface = TextPrimary,
    surfaceVariant = AccentSurface,
    onSurfaceVariant = TextSecondary,
    surfaceTint = PrimaryGreen,
    surfaceContainerLowest = SurfaceWhite,
    surfaceContainerLow = BackgroundLight,
    surfaceContainer = SurfaceWhite,
    surfaceContainerHigh = BackgroundLight,
    surfaceContainerHighest = AccentSurface,
    outline = BorderLight,
    outlineVariant = BorderLight,
    error = ErrorRed,
    onError = Color.White
)

@Composable
fun PhsarAgriTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = PhsarAgriColors,
        typography = Typography,   // from Type.kt (generated, keep it)
        content = content
    )
}
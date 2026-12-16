package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val AccentVoiceColorScheme = lightColorScheme(
    primary = BrandPurple,
    onPrimary = Color.White,
    primaryContainer = SurfaceLavenderSoft,
    onPrimaryContainer = InkPrimary,
    secondary = BrandViolet,
    onSecondary = Color.White,
    secondaryContainer = SurfaceChipInactive,
    onSecondaryContainer = InkPrimary,
    tertiary = GoldAccent,
    onTertiary = InkPrimary,
    background = SurfacePageBg,
    onBackground = InkPrimary,
    surface = SurfaceCardWhite,
    onSurface = InkPrimary,
    surfaceVariant = SurfaceLavenderSoft,
    onSurfaceVariant = InkSecondary,
    outline = BorderLavender,
    error = CoralLogoutText,
    onError = Color.White
)

@Composable
fun AccentVoiceTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = AccentVoiceColorScheme,
        typography = AppTypography,
        content = content
    )
}

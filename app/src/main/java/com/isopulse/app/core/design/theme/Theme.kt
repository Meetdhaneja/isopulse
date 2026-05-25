package com.isopulse.app.core.design.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val IsopulseScheme = darkColorScheme(
    primary = EmeraldGlow,
    secondary = MistBlue,
    background = IsopulseBackground,
    surface = SurfaceDark,
    surfaceVariant = SurfaceRaised,
    onPrimary = IsopulseBackground,
    onSecondary = IsopulseBackground,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    onSurfaceVariant = TextSecondary
)

@Composable
fun IsopulseTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = IsopulseScheme,
        typography = IsopulseTypography,
        content = content
    )
}

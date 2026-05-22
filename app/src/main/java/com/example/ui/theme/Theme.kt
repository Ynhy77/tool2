package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val CyberColorScheme = darkColorScheme(
    primary = CyberPrimary,
    secondary = CyberSecondary,
    tertiary = CyberTertiary,
    background = CyberBg,
    surface = CyberCard,
    error = CyberAlert,
    onPrimary = CyberBg,
    onSecondary = CyberBg,
    onTertiary = CyberTextPrimary,
    onBackground = CyberTextPrimary,
    onSurface = CyberTextPrimary
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true, // We consistently run in immersive cyber-dark mode
    dynamicColor: Boolean = false, // Disable dynamic wallpaper tinting to preserve custom styling
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = CyberColorScheme,
        typography = Typography,
        content = content
    )
}

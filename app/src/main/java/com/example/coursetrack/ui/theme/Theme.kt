package com.example.coursetrack.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = Green900,
    onPrimary = OnPrimary,
    primaryContainer = Green100,
    onPrimaryContainer = Green900,
    secondary = Amber800,
    onSecondary = OnSecondary,
    secondaryContainer = Amber200,
    onSecondaryContainer = Color(0xFF3E2723),
    background = BackgroundLight,
    onBackground = Color(0xFF1C1B1F),
    surface = SurfaceLight,
    onSurface = Color(0xFF1C1B1F),
    surfaceVariant = Color(0xFFE8F5E9),
    onSurfaceVariant = Color(0xFF555F61)
)

private val DarkColorScheme = darkColorScheme(
    primary = Green700,
    onPrimary = OnPrimary,
    primaryContainer = Green900,
    onPrimaryContainer = Green100,
    secondary = Amber800,
    onSecondary = OnSecondary,
    secondaryContainer = Amber200,
    background = Color(0xFF1C1C1E),
    surface = Color(0xFF2C2C2E)
)

@Composable
fun CourseTrackTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = Shapes,
        content = content
    )
}

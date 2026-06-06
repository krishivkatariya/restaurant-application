package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = RotliAmber,
    secondary = RotliClay,
    tertiary = RotliGoldAccent,
    background = RotliDarkChocolate,
    surface = RotliDarkChocolate,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = Color.White,
    onSurface = Color.White
)

private val LightColorScheme = lightColorScheme(
    primary = RotliAmber,
    secondary = RotliClay,
    tertiary = RotliGoldAccent,
    background = RotliOffWhite,
    surface = Color.White,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = RotliDarkChocolate,
    onSurface = RotliDarkChocolate,
    surfaceVariant = Color(0xFFE5E2E1),
    onSurfaceVariant = Color(0xFF554336),
    secondaryContainer = RotliSecondaryContainer,
    onSecondaryContainer = RotliOnSecondaryContainer
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

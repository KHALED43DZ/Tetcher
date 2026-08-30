package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = Color.Black,
    primaryContainer = VibrantTeal800,
    onPrimaryContainer = VibrantTeal50,
    secondary = DarkSecondary,
    onSecondary = Color.Black,
    secondaryContainer = VibrantAmber700,
    onSecondaryContainer = VibrantAmber100,
    tertiary = VibrantTeal600,
    background = DarkBackground,
    surface = DarkSurface,
    surfaceVariant = DarkSurfaceVariant,
    onBackground = Color(0xFFE2E8F0),
    onSurface = Color(0xFFF1F5F9),
    outline = Color(0xFF334155)
)

private val LightColorScheme = lightColorScheme(
    primary = VibrantTeal700,
    onPrimary = Color.White,
    primaryContainer = VibrantTeal50,
    onPrimaryContainer = VibrantTeal900,
    secondary = VibrantAmber600,
    onSecondary = Color.White,
    secondaryContainer = VibrantAmber100,
    onSecondaryContainer = VibrantAmber700,
    tertiary = VibrantTeal600,
    onTertiary = Color.White,
    tertiaryContainer = VibrantTeal100,
    onTertiaryContainer = VibrantTeal800,
    background = Slate50,
    surface = CrispWhite,
    surfaceVariant = Slate100,
    onBackground = Slate900,
    onSurface = Slate900,
    onSurfaceVariant = Slate700,
    outline = Slate200,
    outlineVariant = Slate300
)

@Composable
fun QuranExamBuilderTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

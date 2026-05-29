package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

// Custom Deep Cosmic Colors (to represent the Universe vibe)
val SpaceDeepBackground = Color(0xFF090D16)
val SpaceLayerSurface = Color(0xFF111726)
val NebulaViolet = Color(0xFF8B5CF6)
val SolarBlue = Color(0xFF3B82F6)
val SupernovaEmerald = Color(0xFF10B981)

private val DarkColorScheme = darkColorScheme(
    primary = NebulaViolet,
    secondary = SolarBlue,
    tertiary = SupernovaEmerald,
    background = SpaceDeepBackground,
    surface = SpaceLayerSurface,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = Color.White,
    onSurface = Color.White
)

private val LightColorScheme = lightColorScheme(
    primary = NebulaViolet,
    secondary = SolarBlue,
    tertiary = SupernovaEmerald,
    background = SpaceDeepBackground, // Maintain gorgeous dark style as standard brand
    surface = SpaceLayerSurface,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = Color.White,
    onSurface = Color.White
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true, // Force dark theme for the Cosmic Space Univer aesthetic
    dynamicColor: Boolean = false, // Disable dynamic colors to preserve our tailored space branding
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

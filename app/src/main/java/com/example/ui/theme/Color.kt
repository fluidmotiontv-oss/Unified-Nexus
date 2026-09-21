package com.example.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color

val ObsidianVoid = Color(0xFF050505)
val DeepGray = Color(0xFF1A1A1A)
val IridescentCyan = Color(0xFF00E5FF)
val IridescentMagenta = Color(0xFFFF00E5)
val IridescentYellow = Color(0xFFF2FF00)
val AegisRed = Color(0xFFFF3D00)
val HarmonicGreen = Color(0xFF00E676)

val DarkColorScheme: ColorScheme = darkColorScheme(
    primary = IridescentCyan,
    secondary = IridescentMagenta,
    tertiary = IridescentYellow,
    background = ObsidianVoid,
    surface = DeepGray,
    onPrimary = Color.Black,
    onSecondary = Color.White,
    onTertiary = Color.Black,
    onBackground = Color.White,
    onSurface = Color.White,
    error = AegisRed
)

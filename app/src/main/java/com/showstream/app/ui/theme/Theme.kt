package com.showstream.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val BrandNavy = Color(0xFF1B2A4A)
val BrandAmber = Color(0xFFFFB547)
val BrandBlue = Color(0xFF6FA8FF)

private val LightColors = lightColorScheme(
    primary = BrandNavy,
    onPrimary = Color.White,
    secondary = Color(0xFF8A5A00),
    onSecondary = Color.White,
    tertiary = BrandBlue,
    background = Color(0xFFF7F8FB),
    surface = Color.White,
    surfaceVariant = Color(0xFFE6E9F0),
    error = Color(0xFFB3261E)
)

private val DarkColors = darkColorScheme(
    primary = BrandAmber,
    onPrimary = Color(0xFF2B1A00),
    secondary = BrandBlue,
    tertiary = BrandBlue,
    background = Color(0xFF10172A),
    surface = Color(0xFF16203A),
    surfaceVariant = Color(0xFF26324F),
    error = Color(0xFFF2B8B5)
)

@Composable
fun ShowStreamTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content
    )
}

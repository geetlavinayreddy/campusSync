package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val IdeateColorScheme = darkColorScheme(
    primary = PrimaryOrange,
    onPrimary = Color.White,
    primaryContainer = SecondaryBlue,
    onPrimaryContainer = Color.White,
    secondary = SecondaryBlue,
    onSecondary = Color.White,
    secondaryContainer = DarkTertiary,
    onSecondaryContainer = Color.White,
    tertiary = AccentGold,
    onTertiary = Color.Black,
    background = DarkBackground,
    onBackground = TextPrimary,
    surface = DarkSecondary,
    onSurface = TextPrimary,
    surfaceVariant = DarkTertiary,
    onSurfaceVariant = TextDim,
    outline = GlassBorder,
    error = DangerRed,
    onError = Color.White
)

@Composable
fun MyApplicationTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = IdeateColorScheme,
        typography = Typography,
        content = content
    )
}

@Composable
fun CampusSyncTheme(
    content: @Composable () -> Unit,
) {
    MyApplicationTheme(content = content)
}

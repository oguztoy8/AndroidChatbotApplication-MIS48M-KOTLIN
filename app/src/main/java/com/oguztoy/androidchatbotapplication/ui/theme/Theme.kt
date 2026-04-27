package com.oguztoy.androidchatbotapplication.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = Blue800,
    onPrimary = SurfaceColor,
    secondary = Blue700,
    onSecondary = SurfaceColor,
    background = BackgroundColor,
    surface = SurfaceColor,
)

@Composable
fun ChatbotTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = Typography,
        content = content
    )
}

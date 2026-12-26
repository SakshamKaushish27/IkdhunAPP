package com.ikdhun.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFF4A6146),
    onPrimary = Color(0xFFFFFDF9),
    primaryContainer = Color(0xFFE6EBDD),
    onPrimaryContainer = Color(0xFF302D29),
    secondary = Color(0xFF795F56),
    tertiary = Color(0xFFC87562),
    background = Color(0xFFF8F3EB),
    surface = Color(0xFFFFFCF8),
    surfaceVariant = Color(0xFFEADBCD),
    onBackground = Color(0xFF39322F),
    onSurface = Color(0xFF39322F),
    onSurfaceVariant = Color(0xFF75594E),
    outline = Color(0xFFEADDD2)
)

@Composable
fun IkdhunTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        typography = Typography,
        content = content
    )
}

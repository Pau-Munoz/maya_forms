package org.maya.forms.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color

val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF4A9EFF),
    background = Color(0xFF1A1F2E),
    surface = Color(0xFF242938),
    onBackground = Color.White,
    onSurface = Color.White,
)

val LightColorScheme = lightColorScheme(
    primary = Color(0xFF1A6FD4),
    background = Color(0xFFF4F6FA),
    surface = Color(0xFFFFFFFF),
    onBackground = Color(0xFF1A1F2E),
    onSurface = Color(0xFF1A1F2E),
)

@Composable
fun AppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colors = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(colorScheme = colors, content = content)
}
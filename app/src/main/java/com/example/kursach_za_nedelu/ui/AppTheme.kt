package com.example.kursach_za_nedelu.ui

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

// Светлая тема: очень светлый розовый с оранжевым оттенком (персиковый)
private val LightColors = lightColorScheme(
    primary = Color(0xFFD9553A),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFDDD2),
    onPrimaryContainer = Color(0xFF5C1A09),
    secondary = Color(0xFFA9634B),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFFFE2D6),
    onSecondaryContainer = Color(0xFF3E1A0F),
    tertiary = Color(0xFFC2476F),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFD9E3),
    onTertiaryContainer = Color(0xFF3F0A1D),
    background = Color(0xFFFFF5F1),
    onBackground = Color(0xFF3A2620),
    surface = Color(0xFFFFF5F1),
    onSurface = Color(0xFF3A2620),
    surfaceVariant = Color(0xFFF8E1D8),
    onSurfaceVariant = Color(0xFF6B5047),
    outline = Color(0xFFA08379),
    outlineVariant = Color(0xFFE9D3CA),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFFF0EA),
    surfaceContainer = Color(0xFFFDEAE2),
    surfaceContainerHigh = Color(0xFFFBE3D9),
    surfaceContainerHighest = Color(0xFFF8DCD0)
)

// Тёмная тема: тёмно-фиолетовая
private val DarkColors = darkColorScheme(
    primary = Color(0xFFD6BBFF),
    onPrimary = Color(0xFF3B1F73),
    primaryContainer = Color(0xFF52378F),
    onPrimaryContainer = Color(0xFFEBDDFF),
    secondary = Color(0xFFCFC2E3),
    onSecondary = Color(0xFF352D47),
    secondaryContainer = Color(0xFF4C4360),
    onSecondaryContainer = Color(0xFFEADFFB),
    tertiary = Color(0xFFF4B6D3),
    onTertiary = Color(0xFF4A1F35),
    tertiaryContainer = Color(0xFF65354D),
    onTertiaryContainer = Color(0xFFFFD8E8),
    background = Color(0xFF1A1026),
    onBackground = Color(0xFFEBE0F5),
    surface = Color(0xFF1A1026),
    onSurface = Color(0xFFEBE0F5),
    surfaceVariant = Color(0xFF4A4059),
    onSurfaceVariant = Color(0xFFCDC3DA),
    outline = Color(0xFF978DA5),
    outlineVariant = Color(0xFF4A4059),
    surfaceContainerLowest = Color(0xFF140B1F),
    surfaceContainerLow = Color(0xFF21172F),
    surfaceContainer = Color(0xFF271C37),
    surfaceContainerHigh = Color(0xFF322641),
    surfaceContainerHighest = Color(0xFF3D314C),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005)
)

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun AppTheme(darkTheme: Boolean, content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        shapes = AppShapes,
        content = content
    )
}

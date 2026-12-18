package com.ember.launcher.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val Ember = Color(0xFFFF7A3D)

private val EmberColors = darkColorScheme(
    primary = Ember,
    onPrimary = Color(0xFF2B1000),
    primaryContainer = Color(0xFF5A2A10),
    onPrimaryContainer = Color(0xFFFFDBCB),
    secondary = Color(0xFFFFB68F),
    onSecondary = Color(0xFF2B1000),
    tertiary = Color(0xFF7AD9C4),
    background = Color(0xFF0F0D0C),
    onBackground = Color(0xFFEDE0DA),
    surface = Color(0xFF171413),
    onSurface = Color(0xFFEDE0DA),
    surfaceVariant = Color(0xFF26211F),
    onSurfaceVariant = Color(0xFFD7C2B9),
    outline = Color(0xFF9F8D85),
    error = Color(0xFFFFB4AB),
)

private val EmberShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
)

@Composable
fun EmberTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = EmberColors, shapes = EmberShapes, content = content)
}

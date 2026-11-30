package com.stupid.chlorodachi.ui.theme

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

data class GraphColors(
    val moisture: Color,
    val temperature: Color,
    val illuminance: Color,
    val humidity: Color
)

val LightGraphColors = GraphColors(
    moisture = Color(0xFF1565C0),
    temperature = Color(0xFFC62828),
    illuminance = Color(0xFF8A6500),
    humidity = Color(0xFF2E7D32)
)

val DarkGraphColors = GraphColors(
    moisture = Color(0xFF90CAF9),
    temperature = Color(0xFFEF9A9A),
    illuminance = Color(0xFFFFD54F),
    humidity = Color(0xFFA5D6A7),
)

val LocalGraphColors = staticCompositionLocalOf { LightGraphColors }
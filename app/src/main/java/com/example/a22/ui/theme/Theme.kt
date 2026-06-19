package com.example.a22.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF2F80ED),
    secondary = Color(0xFF27AE60),
    error = Color(0xFFEB5757),
    background = Color(0xFFF5F5F5),
    surface = Color.White
)

@Composable
fun MemoriaGameTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = MaterialTheme.typography,
        content = content
    )
}
package com.example.proff.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val ProffColorScheme = lightColorScheme(
    primary = ProffPrimary,
    background = ProffBackground,
    surface = ProffCardSurface,
    onPrimary = ProffOnPrimary,
    onBackground = ProffText,
    onSurface = ProffText
)

@Composable
fun ProffTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ProffColorScheme,
        typography = Typography,
        content = content
    )
}
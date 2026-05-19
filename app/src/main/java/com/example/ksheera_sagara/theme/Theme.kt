package com.example.ksheera_sagara.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable

private val ColorScheme = lightColorScheme(
    primary = PrimaryGreen,
    background = BackgroundColor
)

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ColorScheme,
        typography = AppTypography,
        content = content
    )
}
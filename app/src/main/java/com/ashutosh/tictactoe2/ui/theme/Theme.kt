package com.ashutosh.tictactoe2.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val AppColorScheme = darkColorScheme(
    primary = Color(0xFF3A7CA5),
    secondary = Color(0xFF4FC3F7),
    tertiary = Color(0xFFFF8A65),
    background = Color(0xFF0B1214),
    surface = Color(0xFF252320)
)

@Composable
fun TicTacToe20Theme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = AppColorScheme,
        typography = Typography,
        content = content
    )
}

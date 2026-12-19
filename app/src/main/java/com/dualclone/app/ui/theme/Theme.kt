package com.dualclone.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightAccent = Color(0xFF0E9F8C)
private val DarkAccent = Color(0xFF2CC4AE)

@Composable
fun DualCloneTheme(content: @Composable () -> Unit) {
    val colors = if (isSystemInDarkTheme()) darkColorScheme(primary = DarkAccent) else lightColorScheme(primary = LightAccent)
    MaterialTheme(colorScheme = colors, content = content)
}

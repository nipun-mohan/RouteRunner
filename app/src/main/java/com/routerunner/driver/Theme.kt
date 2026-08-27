package com.routerunner.driver

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val colors = lightColorScheme(
    primary = Color(0xFF146EB4),
    onPrimary = Color.White,
    secondary = Color(0xFFFF9900),
    background = Color(0xFFF4F6F8),
    surface = Color.White,
    onBackground = Color(0xFF17212B),
)

@Composable
fun RouteRunnerTheme(content: @Composable () -> Unit) = MaterialTheme(
    colorScheme = colors,
    typography = MaterialTheme.typography,
    content = content,
)

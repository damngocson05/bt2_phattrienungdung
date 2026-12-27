package com.damngocson.gonhanh.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Light = lightColorScheme(
    primary = Color(0xFF1A56DB), onPrimary = Color.White,
    primaryContainer = Color(0xFFDBE6FF), onPrimaryContainer = Color(0xFF07205C),
    secondaryContainer = Color(0xFFDBE6FF), onSecondaryContainer = Color(0xFF07205C),
    background = Color(0xFFF7F9FD), surface = Color(0xFFF7F9FD),
    surfaceVariant = Color(0xFFE8EDF7),
)
private val Dark = darkColorScheme(
    primary = Color(0xFF9DB9FF), onPrimary = Color(0xFF002C77),
    primaryContainer = Color(0xFF1E47A0), onPrimaryContainer = Color(0xFFDBE6FF),
    secondaryContainer = Color(0xFF1E47A0), onSecondaryContainer = Color(0xFFDBE6FF),
    background = Color(0xFF0F131C), surface = Color(0xFF0F131C),
    surfaceVariant = Color(0xFF242B3A),
)

@Composable
fun correctColor() = if (isSystemInDarkTheme()) Color(0xFF6FD99A) else Color(0xFF137A3D)

@Composable
fun wrongColor() = if (isSystemInDarkTheme()) Color(0xFFFF8A8A) else Color(0xFFC62828)

@Composable
fun GoNhanhTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (isSystemInDarkTheme()) Dark else Light, content = content)
}

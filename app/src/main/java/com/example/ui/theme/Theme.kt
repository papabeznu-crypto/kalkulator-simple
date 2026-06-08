package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme =
  darkColorScheme(primary = Purple80, secondary = PurpleGrey80, tertiary = Pink80)

private val LightColorScheme =
  lightColorScheme(
    primary = Color(0xFF005FAF),
    secondary = Color(0xFFD3E3FD),
    tertiary = Color(0xFFF9D9D9),
    background = Color(0xFFF7F9FB),
    surface = Color(0xFFF2F4F7),
    onPrimary = Color.White,
    onSecondary = Color(0xFF041E49),
    onTertiary = Color(0xFF410002),
    onBackground = Color(0xFF1C1B1F),
    onSurface = Color(0xFF1C1B1F),
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = false, // Enforce light theme as requested by Professional Polish preset
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme = LightColorScheme
  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}

package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Color

private val DarkColorScheme =
  lightColorScheme(
    primary = NeonTeal,
    onPrimary = Color.White,
    secondary = LaserBlue,
    onSecondary = TextPrimary,
    tertiary = EmeraldGreen,
    background = DeepObsidian,
    surface = DarkGraphite,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    error = CoralRed
  )

private val LightColorScheme =
  lightColorScheme(
    primary = NeonTeal,
    onPrimary = Color.White,
    secondary = LaserBlue,
    onSecondary = TextPrimary,
    tertiary = EmeraldGreen,
    background = DeepObsidian,
    surface = DarkGraphite,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    error = CoralRed
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  // Dynamic color is available on Android 12+
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}

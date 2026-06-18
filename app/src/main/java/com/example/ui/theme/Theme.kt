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
  darkColorScheme(
    primary = PrimaryCyan,
    onPrimary = DarkBackground,
    primaryContainer = DarkSurface,
    onPrimaryContainer = Slate100,
    secondary = AccentEmerald,
    onSecondary = DarkBackground,
    secondaryContainer = Color(0x13F43F5E), // 7% opacity rose for a gorgeous subtle red accent container
    onSecondaryContainer = AccentRose,
    tertiary = AccentRose,
    onTertiary = DarkBackground,
    tertiaryContainer = Color(0x1322D3EE), // 7% opacity cyan accent container
    onTertiaryContainer = PrimaryCyan,
    background = DarkBackground,
    onBackground = Slate100,
    surface = DarkSurface,
    onSurface = Slate100,
    surfaceVariant = DarkSurface,
    onSurfaceVariant = Slate400,
    error = AccentRose,
    onError = Slate100,
    errorContainer = Color(0x2BF43F5E), // high visibility red container for errors
    onErrorContainer = Slate100,
    outline = WhiteOpacity10
  )

private val LightColorScheme = DarkColorScheme // Standardize on Elegant Dark for both modes

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = true, // Force Dark Theme for Elegant Dark look
  dynamicColor: Boolean = false, // Disable dynamic styling to preserve carefully crafted visual identity
  content: @Composable () -> Unit,
) {
  val colorScheme = DarkColorScheme

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}

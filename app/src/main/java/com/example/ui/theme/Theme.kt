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

private val DarkColorScheme =
  darkColorScheme(
    primary = PrimaryPurple,
    background = DarkBg,
    surface = DarkBg,
    onPrimary = androidx.compose.ui.graphics.Color.White,
    onBackground = DarkOnSurface,
    onSurface = DarkOnSurface,
    secondary = AccentLavender,
    tertiary = DarkPurpleText,
    surfaceVariant = DarkCardBg,
    outline = DarkCardBorder
  )

private val LightColorScheme =
  lightColorScheme(
    primary = PrimaryPurple,
    background = LightPurpleBg,
    surface = LightPurpleBg,
    onPrimary = androidx.compose.ui.graphics.Color.White,
    onBackground = DarkText,
    onSurface = DarkText,
    secondary = DarkPurpleText,
    tertiary = AccentLavender,
    surfaceVariant = CardBgLight,
    outline = GridBorderLight
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  // Dynamic color is available on Android 12+
  dynamicColor: Boolean = true,
  content: @Composable () -> Unit,
) {
  val colorScheme =
    when {
      dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
        val context = LocalContext.current
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
      }

      darkTheme -> DarkColorScheme
      else -> LightColorScheme
    }

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}

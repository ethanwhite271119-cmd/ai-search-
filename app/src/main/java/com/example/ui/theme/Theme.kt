package com.example.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val FallbackDarkColorScheme = darkColorScheme(
  primary = CyanPrimary,
  onPrimary = Obsidian950,
  primaryContainer = CyanContainer,
  onPrimaryContainer = CyanBright,
  secondary = IndigoSecondary,
  onSecondary = Obsidian950,
  secondaryContainer = IndigoContainer,
  onSecondaryContainer = Color(0xFFE0E7FF),
  tertiary = EmeraldAccent,
  onTertiary = Obsidian950,
  background = Obsidian950,
  onBackground = Slate50,
  surface = Obsidian900,
  onSurface = Slate50,
  surfaceVariant = Obsidian800,
  onSurfaceVariant = Color(0xFF94A3B8),
  outline = Obsidian700,
  error = RoseError,
  onError = Obsidian950,
)

private val FallbackLightColorScheme = lightColorScheme(
  primary = CyanDark,
  onPrimary = Color.White,
  primaryContainer = Color(0xFFE0F2FE),
  onPrimaryContainer = Color(0xFF075985),
  secondary = IndigoDark,
  onSecondary = Color.White,
  secondaryContainer = Color(0xFFE0E7FF),
  onSecondaryContainer = Color(0xFF312E81),
  tertiary = Color(0xFF059669),
  onTertiary = Color.White,
  background = Slate50,
  onBackground = Slate900,
  surface = Color.White,
  onSurface = Slate900,
  surfaceVariant = Slate100,
  onSurfaceVariant = Color(0xFF475569),
  outline = Color(0xFFCBD5E1),
  error = Color(0xFFE11D48),
  onError = Color.White,
)

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  // Enabled by default so the app and status bar use the phone's system default theme colors
  dynamicColor: Boolean = true,
  transparentNavBar: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme = when {
    dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
      val context = LocalContext.current
      if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    }
    darkTheme -> FallbackDarkColorScheme
    else -> FallbackLightColorScheme
  }

  val view = LocalView.current
  if (!view.isInEditMode) {
    SideEffect {
      val window = (view.context as? Activity)?.window ?: return@SideEffect
      val insetsController = WindowCompat.getInsetsController(window, view)
      insetsController.isAppearanceLightStatusBars = !darkTheme
      insetsController.isAppearanceLightNavigationBars = !darkTheme
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        window.isNavigationBarContrastEnforced = !transparentNavBar
      }
    }
  }

  MaterialTheme(
    colorScheme = colorScheme,
    typography = Typography,
    content = content,
  )
}

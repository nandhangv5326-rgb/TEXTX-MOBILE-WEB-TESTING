package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// ====================================================================
// TestPilot QA Dynamic Theme Provider
// Default: Dark Navy (#0F172A) with Electric Cyan (#22D3EE) & Blue (#3B82F6)
// ====================================================================

data class AppThemeColors(
  val isDark: Boolean,
  val workspaceBg: Color,
  val cardBg: Color,
  val cardBorder: Color,
  val cardBorderHighlight: Color,
  val textPrimary: Color,
  val textSecondary: Color,
  val textMuted: Color,
  val surfaceSubtle: Color,
  val inputContainer: Color,
  val primaryAccent: Color,
  val secondaryAccent: Color
)

val LocalAppColors = staticCompositionLocalOf {
  AppThemeColors(
    isDark = true,
    workspaceBg = BrandNavy,
    cardBg = BrandDeepNavy,
    cardBorder = BrandCardBorder,
    cardBorderHighlight = BrandCardBorderHighlight,
    textPrimary = BrandWhite,
    textSecondary = BrandSlate,
    textMuted = BrandSlateDark,
    surfaceSubtle = BrandSurfaceSubtle,
    inputContainer = Color(0xFF0B1324),
    primaryAccent = BrandCyan,
    secondaryAccent = BrandBlue
  )
}

object AppTheme {
  val colors: AppThemeColors
    @Composable
    @ReadOnlyComposable
    get() = LocalAppColors.current
}

// Dark Navy Default Color Scheme (Source of Truth)
private val DarkNavyColorScheme = darkColorScheme(
  primary = BrandCyan,
  onPrimary = Color(0xFF0F172A),
  primaryContainer = Color(0xFF132E47),
  onPrimaryContainer = BrandCyan,
  secondary = BrandBlue,
  onSecondary = Color.White,
  secondaryContainer = Color(0xFF1E3A8A),
  onSecondaryContainer = Color(0xFFBFDBFE),
  tertiary = BrandCyan,
  onTertiary = Color(0xFF0F172A),
  background = BrandNavy,
  onBackground = BrandWhite,
  surface = BrandDeepNavy,
  onSurface = BrandWhite,
  surfaceVariant = BrandSurfaceSubtle,
  onSurfaceVariant = BrandSlate,
  outline = BrandCardBorder,
  outlineVariant = Color(0xFF1E293B),
  error = BrandError,
  onError = Color.White,
  errorContainer = Color(0xFF450A0A),
  onErrorContainer = Color(0xFFFCA5A5)
)

// Optional Light Mode (using clean cyan/blue accent)
private val LightCleanColorScheme = lightColorScheme(
  primary = BrandBlue,
  onPrimary = Color.White,
  primaryContainer = Color(0xFFE0F2FE),
  onPrimaryContainer = Color(0xFF0369A1),
  secondary = BrandCyan,
  onSecondary = Color(0xFF0F172A),
  secondaryContainer = Color(0xFFECFEFF),
  onSecondaryContainer = Color(0xFF0E7490),
  tertiary = BrandBlue,
  onTertiary = Color.White,
  background = Color(0xFFF8FAFC),
  onBackground = Color(0xFF0F172A),
  surface = Color(0xFFFFFFFF),
  onSurface = Color(0xFF0F172A),
  surfaceVariant = Color(0xFFF1F5F9),
  onSurfaceVariant = Color(0xFF64748B),
  outline = Color(0xFFCBD5E1),
  outlineVariant = Color(0xFFE2E8F0),
  error = BrandError,
  onError = Color.White,
  errorContainer = Color(0xFFFEE2E2),
  onErrorContainer = BrandError
)

@Composable
fun TestPilotQATheme(
  themeMode: String = "DARK",
  content: @Composable () -> Unit
) {
  // Dark navy is the default theme per brand specification
  val isDark = when (themeMode) {
    "LIGHT" -> false
    "SYSTEM" -> true // Default to dark navy for system
    else -> true // "DARK"
  }

  val colorScheme = if (isDark) DarkNavyColorScheme else LightCleanColorScheme

  val appColors = if (isDark) {
    AppThemeColors(
      isDark = true,
      workspaceBg = BrandNavy,
      cardBg = BrandDeepNavy,
      cardBorder = BrandCardBorder,
      cardBorderHighlight = BrandCardBorderHighlight,
      textPrimary = BrandWhite,
      textSecondary = BrandSlate,
      textMuted = BrandSlateDark,
      surfaceSubtle = BrandSurfaceSubtle,
      inputContainer = Color(0xFF0B1324),
      primaryAccent = BrandCyan,
      secondaryAccent = BrandBlue
    )
  } else {
    AppThemeColors(
      isDark = false,
      workspaceBg = Color(0xFFF8FAFC),
      cardBg = Color(0xFFFFFFFF),
      cardBorder = Color(0xFFE2E8F0),
      cardBorderHighlight = BrandBlue.copy(alpha = 0.35f),
      textPrimary = Color(0xFF0F172A),
      textSecondary = Color(0xFF64748B),
      textMuted = Color(0xFF94A3B8),
      surfaceSubtle = Color(0xFFF1F5F9),
      inputContainer = Color(0xFFFFFFFF),
      primaryAccent = BrandBlue,
      secondaryAccent = BrandCyan
    )
  }

  CompositionLocalProvider(LocalAppColors provides appColors) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = Typography,
      content = content
    )
  }
}

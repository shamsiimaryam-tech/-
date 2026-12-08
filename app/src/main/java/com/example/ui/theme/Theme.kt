package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

@Immutable
data class LiquidGlassColors(
  val isDark: Boolean,
  val canvasTop: Color,
  val canvasMid: Color,
  val canvasBottom: Color,
  val glassFill: Color,
  val glassFillElevated: Color,
  val glassBorderHighlight: Color,
  val glassBorderSubtle: Color,
  val orbPrimary: Color,
  val orbSecondary: Color,
  val orbTertiary: Color,
  val success: Color,
  val warning: Color,
  val danger: Color,
)

val LocalLiquidGlassColors = staticCompositionLocalOf {
  LiquidGlassColors(
    isDark = false,
    canvasTop = GlassCanvasTop,
    canvasMid = GlassCanvasMid,
    canvasBottom = GlassCanvasBottom,
    glassFill = GlassSurfaceLight,
    glassFillElevated = GlassSurfaceElevatedLight,
    glassBorderHighlight = Color.White.copy(alpha = 0.92f),
    glassBorderSubtle = Color.White.copy(alpha = 0.35f),
    orbPrimary = Color(0xFF7DD3FC),
    orbSecondary = Color(0xFF6EE7B7),
    orbTertiary = Color(0xFFC4B5FD),
    success = LiquidMintSuccess,
    warning = LiquidAmberWarn,
    danger = LiquidCoralAlert,
  )
}

private val LightColorScheme =
  lightColorScheme(
    primary = LiquidSkyPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD8ECFF),
    onPrimaryContainer = Color(0xFF002855),
    secondary = LiquidTealAccent,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD2F7F2),
    onSecondaryContainer = Color(0xFF003831),
    tertiary = LiquidLavenderAccent,
    onTertiary = Color.White,
    background = GlassCanvasMid,
    onBackground = GlassInkPrimaryLight,
    surface = GlassSurfaceElevatedLight,
    onSurface = GlassInkPrimaryLight,
    surfaceVariant = Color(0xFFE3EEF8),
    onSurfaceVariant = GlassInkSecondaryLight,
    outline = Color(0xFFBDD0E4),
    error = LiquidCoralAlert,
  )

private val DarkColorScheme =
  darkColorScheme(
    primary = Color(0xFF5EB4FF),
    onPrimary = Color(0xFF00254B),
    primaryContainer = Color(0xFF0B3B6E),
    onPrimaryContainer = Color(0xFFD4E9FF),
    secondary = Color(0xFF4BE0CE),
    onSecondary = Color(0xFF003731),
    secondaryContainer = Color(0xFF0A4740),
    onSecondaryContainer = Color(0xFFBDF8F0),
    tertiary = Color(0xFFB3A6FF),
    onTertiary = Color(0xFF211657),
    background = GlassCanvasDarkMid,
    onBackground = GlassInkPrimaryDark,
    surface = GlassSurfaceElevatedDark,
    onSurface = GlassInkPrimaryDark,
    surfaceVariant = Color(0xFF1A293F),
    onSurfaceVariant = GlassInkSecondaryDark,
    outline = Color(0xFF344B6B),
    error = Color(0xFFFF7A93),
  )

val LiquidShapes =
  Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(34.dp),
  )

@Composable
fun GhorsYarTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  dynamicColor: Boolean = false,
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

  val liquidColors =
    if (darkTheme) {
      LiquidGlassColors(
        isDark = true,
        canvasTop = GlassCanvasDarkTop,
        canvasMid = GlassCanvasDarkMid,
        canvasBottom = GlassCanvasDarkBottom,
        glassFill = GlassSurfaceDark,
        glassFillElevated = GlassSurfaceElevatedDark,
        glassBorderHighlight = Color.White.copy(alpha = 0.28f),
        glassBorderSubtle = Color(0xFF60A5FA).copy(alpha = 0.14f),
        orbPrimary = Color(0xFF0369A1),
        orbSecondary = Color(0xFF0F766E),
        orbTertiary = Color(0xFF4C1D95),
        success = Color(0xFF34D399),
        warning = Color(0xFFFBBF24),
        danger = Color(0xFFFF7A93),
      )
    } else {
      LiquidGlassColors(
        isDark = false,
        canvasTop = GlassCanvasTop,
        canvasMid = GlassCanvasMid,
        canvasBottom = GlassCanvasBottom,
        glassFill = GlassSurfaceLight,
        glassFillElevated = GlassSurfaceElevatedLight,
        glassBorderHighlight = Color.White.copy(alpha = 0.94f),
        glassBorderSubtle = Color(0xFF93C5FD).copy(alpha = 0.36f),
        orbPrimary = Color(0xFF7DD3FC),
        orbSecondary = Color(0xFF6EE7B7),
        orbTertiary = Color(0xFFC4B5FD),
        success = LiquidMintSuccess,
        warning = LiquidAmberWarn,
        danger = LiquidCoralAlert,
      )
    }

  CompositionLocalProvider(
    LocalLiquidGlassColors provides liquidColors,
    LocalLayoutDirection provides LayoutDirection.Rtl,
  ) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = AppTypography,
      shapes = LiquidShapes,
      content = content,
    )
  }
}

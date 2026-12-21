package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val DarkColorScheme = darkColorScheme(
  primary = DarkEmeraldPrimary,
  onPrimary = DarkEmeraldOnPrimary,
  primaryContainer = DarkEmeraldContainer,
  onPrimaryContainer = DarkEmeraldOnContainer,
  secondary = DarkAmberSecondary,
  onSecondary = DarkAmberOnSecondary,
  secondaryContainer = DarkAmberContainer,
  onSecondaryContainer = DarkAmberOnContainer,
  tertiary = DarkStationeryBlue,
  tertiaryContainer = DarkStationeryContainer,
  onTertiaryContainer = DarkStationeryOnContainer,
  background = DarkBackground,
  onBackground = DarkOnSurface,
  surface = DarkSurface,
  onSurface = DarkOnSurface,
  surfaceVariant = DarkSurfaceVariant,
  onSurfaceVariant = DarkOnSurfaceVariant,
  outline = DarkOutline,
  outlineVariant = DarkOutlineVariant,
  error = ExpenseRed,
  errorContainer = ExpenseRedBg,
)

private val LightColorScheme = lightColorScheme(
  primary = EmeraldPrimary,
  onPrimary = EmeraldOnPrimary,
  primaryContainer = EmeraldContainer,
  onPrimaryContainer = EmeraldOnContainer,
  secondary = AmberSecondary,
  onSecondary = AmberOnSecondary,
  secondaryContainer = AmberContainer,
  onSecondaryContainer = AmberOnContainer,
  tertiary = StationeryBlue,
  onTertiary = StationeryOnTertiary,
  tertiaryContainer = StationeryContainer,
  onTertiaryContainer = StationeryOnContainer,
  background = WarmBackground,
  onBackground = WarmOnSurface,
  surface = WarmSurface,
  onSurface = WarmOnSurface,
  surfaceVariant = WarmSurfaceVariant,
  onSurfaceVariant = WarmOnSurfaceVariant,
  outline = WarmOutline,
  outlineVariant = WarmOutlineVariant,
  error = ExpenseRed,
  errorContainer = ExpenseRedBg,
)

val AppShapes = Shapes(
  small = RoundedCornerShape(10.dp),
  medium = RoundedCornerShape(16.dp),
  large = RoundedCornerShape(22.dp),
  extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun BarirBazarTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

  MaterialTheme(
    colorScheme = colorScheme,
    typography = AppTypography,
    shapes = AppShapes,
    content = content,
  )
}

package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val SagipLightColorScheme = lightColorScheme(
  primary = SanctuaryForest,
  onPrimary = OnSanctuaryForest,
  primaryContainer = PandanMist,
  onPrimaryContainer = DeepCanopy,
  secondary = TerracottaClay,
  onSecondary = OnTerracottaClay,
  secondaryContainer = SunrisePeach,
  onSecondaryContainer = RoastedClay,
  tertiary = SunlitBamboo,
  onTertiary = OnSunlitBamboo,
  tertiaryContainer = WarmHoney,
  onTertiaryContainer = DeepAmber,
  error = RescueCrimson,
  onError = OnRescueCrimson,
  errorContainer = SoftCoral,
  onErrorContainer = DeepCrimson,
  background = CapizCream,
  onBackground = InkCharcoal,
  surface = CapizCream,
  onSurface = InkCharcoal,
  surfaceVariant = LinenContainer,
  onSurfaceVariant = StoneMuted,
  surfaceContainerLowest = LinenCard,
  surfaceContainerLow = LinenLow,
  surfaceContainer = LinenContainer,
  surfaceContainerHigh = LinenHigh,
  outline = BambooOutline,
  outlineVariant = BambooOutlineVariant,
)

private val SagipDarkColorScheme = darkColorScheme(
  primary = DarkForestPrimary,
  onPrimary = DarkForestOnPrimary,
  primaryContainer = DarkForestContainer,
  onPrimaryContainer = PandanMist,
  secondary = DarkClaySecondary,
  onSecondary = DarkClayOnSecondary,
  secondaryContainer = DarkClayContainer,
  onSecondaryContainer = SunrisePeach,
  tertiary = DarkAmberTertiary,
  onTertiary = DeepAmber,
  tertiaryContainer = DarkAmberContainer,
  onTertiaryContainer = WarmHoney,
  error = Color(0xFFFFB4AB),
  onError = Color(0xFF690005),
  errorContainer = Color(0xFF93000A),
  onErrorContainer = SoftCoral,
  background = RainforestNight,
  onBackground = NightText,
  surface = RainforestNight,
  onSurface = NightText,
  surfaceVariant = NightContainer,
  onSurfaceVariant = NightMuted,
  surfaceContainerLowest = NightCard,
  surfaceContainerLow = Color(0xFF141D19),
  surfaceContainer = NightContainer,
  surfaceContainerHigh = NightHigh,
  outline = NightOutline,
  outlineVariant = Color(0xFF2B3A33),
)

private val SagipShapes = Shapes(
  small = RoundedCornerShape(10.dp),
  medium = RoundedCornerShape(16.dp),
  large = RoundedCornerShape(24.dp),
  extraLarge = RoundedCornerShape(32.dp),
)

@Composable
fun SagipPawsTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) SagipDarkColorScheme else SagipLightColorScheme
  MaterialTheme(
    colorScheme = colorScheme,
    typography = SagipPawsTypography,
    shapes = SagipShapes,
    content = content,
  )
}

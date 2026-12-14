package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
  primary = CelestialGold,
  onPrimary = MidnightIndigo,
  primaryContainer = GoldContainerDark,
  onPrimaryContainer = WarmParchmentCream,
  secondary = EmeraldTeal,
  onSecondary = MidnightIndigo,
  secondaryContainer = EmeraldContainerDark,
  onSecondaryContainer = WarmParchmentCream,
  tertiary = BurnishedGold,
  onTertiary = MidnightIndigo,
  background = MidnightIndigo,
  onBackground = WarmParchmentCream,
  surface = DeepSapphire,
  onSurface = WarmParchmentCream,
  surfaceVariant = RoyalSlate,
  onSurfaceVariant = MutedSilver,
  outline = SoftBorderDark,
  outlineVariant = SoftBorderDark,
)

private val LightColorScheme = lightColorScheme(
  primary = DeepRoyalBlue,
  onPrimary = Color.White,
  primaryContainer = GoldContainerLight,
  onPrimaryContainer = InkCharcoal,
  secondary = DeepEmerald,
  onSecondary = Color.White,
  secondaryContainer = Color(0xFFD5EFE5),
  onSecondaryContainer = InkCharcoal,
  tertiary = WarmGoldAccent,
  onTertiary = Color.White,
  background = IvoryParchment,
  onBackground = InkCharcoal,
  surface = ElevatedCream,
  onSurface = InkCharcoal,
  surfaceVariant = WarmSandCard,
  onSurfaceVariant = MutedInk,
  outline = SoftBorderLight,
  outlineVariant = SoftBorderLight,
)

@Composable
fun SeawayFalakTheme(
  darkTheme: Boolean = true,
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
  MaterialTheme(
    colorScheme = colorScheme,
    typography = AppTypography,
    content = content,
  )
}

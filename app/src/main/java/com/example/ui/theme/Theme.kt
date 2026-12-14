package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ConnectlyLightColorScheme = lightColorScheme(
  primary = SkyPrimary,
  onPrimary = PureWhite,
  primaryContainer = SkyContainer,
  onPrimaryContainer = SkyOnContainer,
  secondary = SkyPrimaryDark,
  onSecondary = PureWhite,
  secondaryContainer = SkySurfaceTint,
  onSecondaryContainer = SkyOnContainer,
  tertiary = SkyPrimaryLight,
  onTertiary = PureWhite,
  background = SoftWhite,
  onBackground = InkSlate,
  surface = PureWhite,
  onSurface = InkSlate,
  surfaceVariant = SkySurfaceTint,
  onSurfaceVariant = SlateSecondary,
  outline = CardBorder,
  outlineVariant = CardBorder,
  error = ErrorCoral,
  onError = PureWhite,
  errorContainer = ErrorContainerLight,
  onErrorContainer = InkSlate,
)

private val ConnectlyShapes = Shapes(
  small = RoundedCornerShape(12.dp),
  medium = RoundedCornerShape(18.dp),
  large = RoundedCornerShape(24.dp),
  extraLarge = RoundedCornerShape(32.dp),
)

@Composable
fun ConnectlyTheme(
  content: @Composable () -> Unit,
) {
  MaterialTheme(
    colorScheme = ConnectlyLightColorScheme,
    typography = ConnectlyTypography,
    shapes = ConnectlyShapes,
    content = content,
  )
}

package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val RappiColorScheme =
  lightColorScheme(
    primary = RappiOrange,
    onPrimary = BrandWhite,
    primaryContainer = RappiOrangeSoft,
    onPrimaryContainer = RappiOrangeDark,
    secondary = BrandGreen,
    onSecondary = BrandWhite,
    tertiary = BrandAmber,
    background = BrandWhite,
    onBackground = CharcoalText,
    surface = BrandWhite,
    onSurface = CharcoalText,
    surfaceVariant = WarmSurface,
    onSurfaceVariant = MutedText,
    outline = DividerSubtle,
  )

@Composable
fun MyApplicationTheme(
  content: @Composable () -> Unit,
) {
  MaterialTheme(
    colorScheme = RappiColorScheme,
    typography = Typography,
    content = content,
  )
}

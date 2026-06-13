package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme =
  darkColorScheme(
    primary = BrassGold,
    secondary = DeepNavy,
    tertiary = PaleBrass,
    background = PureGraphite,
    surface = LightGraphite,
    onPrimary = PureGraphite,
    onSecondary = Color.White,
    onBackground = PaleBrass,
    onSurface = Color.White,
    outline = DarkBrass
  )

private val LightColorScheme =
  darkColorScheme( // We use our dark cryptographic aesthetic for light mode too to maintain Vault security consistency!
    primary = BrassGold,
    secondary = DeepNavy,
    tertiary = PaleBrass,
    background = PureGraphite,
    surface = LightGraphite,
    onPrimary = PureGraphite,
    onSecondary = Color.White,
    onBackground = PaleBrass,
    onSurface = Color.White,
    outline = DarkBrass
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = true, // Default to true!
  dynamicColor: Boolean = false, // Force our custom high-security Vault theme
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else DarkColorScheme // Aligned brand feel
  
  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}

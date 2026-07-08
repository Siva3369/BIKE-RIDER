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

private val DarkColorScheme = darkColorScheme(
    primary = NeonGreen,
    secondary = AccentBlue,
    tertiary = WarningYellow,
    background = SlateDark,
    surface = SlateCard,
    onPrimary = TextDark,
    onSecondary = TextLight,
    onBackground = TextLight,
    onSurface = TextLight,
    primaryContainer = SlateMuted,
    onPrimaryContainer = NeonGreenLight,
    error = ErrorRed
)

private val LightColorScheme = lightColorScheme(
    primary = NeonGreenDark,
    secondary = AccentBlue,
    tertiary = WarningYellow,
    background = SlateDark, // We default to dark theme even in "light" because drivers need dark mode!
    surface = SlateCard,
    onPrimary = TextLight,
    onSecondary = TextLight,
    onBackground = TextLight,
    onSurface = TextLight,
    primaryContainer = SlateMuted,
    onPrimaryContainer = NeonGreenLight,
    error = ErrorRed
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true, // Force dark theme by default for premium driver HUD feel
    dynamicColor: Boolean = false, // Disable dynamic colors to enforce our beautiful cohesive brand colors!
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

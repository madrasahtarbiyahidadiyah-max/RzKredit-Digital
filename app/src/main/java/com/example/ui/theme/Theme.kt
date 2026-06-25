package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = ColorHold,
    secondary = ColorPay,
    tertiary = ColorWarn,
    background = BgMainDark,
    surface = PanelBgDark,
    onBackground = TextMainDark,
    onSurface = TextMainDark,
    surfaceVariant = LedgerBgDark,
    onSurfaceVariant = TextSubDark,
    error = ColorDanger
)

private val LightColorScheme = lightColorScheme(
    primary = ColorHold,
    secondary = ColorPay,
    tertiary = ColorWarn,
    background = BgMainLight,
    surface = PanelBgLight,
    onBackground = TextMainLight,
    onSurface = TextMainLight,
    surfaceVariant = LedgerBgLight,
    onSurfaceVariant = TextSubLight,
    error = ColorDanger
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

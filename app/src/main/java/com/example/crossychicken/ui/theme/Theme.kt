package com.example.crossychicken.ui.theme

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

private val DarkColorScheme = darkColorScheme(
    primary = BeakOrange,
    onPrimary = Ink,
    secondary = ScarfBlueLight,
    onSecondary = Ink,
    secondaryContainer = ScarfBlueLight,
    onSecondaryContainer = Ink,
    tertiary = CombRed,
    onTertiary = Cream,
    surface = Ink,
    onSurface = Cream,
    surfaceVariant = InkLight,
    onSurfaceVariant = Cream,
    outline = InkDark
)

private val LightColorScheme = lightColorScheme(
    primary = BeakOrange,
    onPrimary = Ink,
    secondary = ScarfBlue,
    onSecondary = Cream,
    secondaryContainer = ScarfBlueLight,
    onSecondaryContainer = Ink,
    tertiary = CombRed,
    onTertiary = Cream,
    surface = Cream,
    onSurface = Ink,
    surfaceVariant = Color.White,
    onSurfaceVariant = Ink,
    outline = Ink
)

@Composable
fun CrossyChickenTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Off by default so the menus keep the game's own colors (available on Android 12+)
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme

        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        shapes = Shapes,
        typography = Typography,
        content = content
    )
}

package com.sauter.insights.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat


private val DarkColorScheme = darkColorScheme(
    primary = SauterPurple,
    onPrimary = SauterWhite,
    secondary = SauterPurpleLight,
    onSecondary = SauterWhite,
    background = SauterBlack,
    onBackground = SauterWhite,
    surface = SauterGray,
    onSurface = SauterWhite,
    surfaceVariant = SauterSurfaceVariant
)

private val LightColorScheme = lightColorScheme(
    primary = SauterPurple,
    onPrimary = SauterWhite,
    secondary = SauterPurpleLight,
    onSecondary = SauterWhite,
    background = SauterWhite,
    onBackground = SauterBlack,
    surface = SauterWhite,
    onSurface = SauterBlack
)

@Composable
fun SauterInsightsMobileTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    // Ajusta status bar para combinar com a cor primária
    val view = LocalView.current
    if (!view.isInEditMode) {
        val window = (view.context as Activity).window
        SideEffect {
            window.statusBarColor = colorScheme.primary.toArgb()
            // se true, status bar terá ícones escuros (não queremos ícones escuros no dark theme)
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
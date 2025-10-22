package com.fernanda.nbaapp.ui.theme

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

val PrimaryNBA = Color(0xFFC80A2E)
val SecondaryNBA = Color(0xFF2B547E)
val BackgroundLight = Color(0xFFF0F2F5)
val SurfaceLight = Color(0xFFFFFFFF)
val TextDark = Color(0xFF1A1A1A)
val TextLight = Color(0xFFFFFFFF)
val AccentGray = Color(0xFF6C7A89)
val WinnerGreen = Color(0xFF4CAF50)
val LoserRed = Color(0xFFE57373)

// Cores para tema claro
private val LightColorScheme = lightColorScheme(
    primary = PrimaryNBA,
    onPrimary = TextLight,
    secondary = SecondaryNBA,
    onSecondary = TextLight,
    tertiary = AccentGray,
    background = BackgroundLight,
    onBackground = TextDark,
    surface = SurfaceLight,
    onSurface = TextDark,
    error = LoserRed,
    onError = TextLight
)
private val DarkColorScheme = darkColorScheme(
    primary = PrimaryNBA,
    onPrimary = TextLight,
    secondary = SecondaryNBA,
    onSecondary = TextLight,
    tertiary = AccentGray,
    background = Color(0xFF121212),
    onBackground = TextLight,
    surface = Color(0xFF1E1E1E),
    onSurface = TextLight,
    error = LoserRed,
    onError = TextLight
)

@Composable
fun NBAAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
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
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.primary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
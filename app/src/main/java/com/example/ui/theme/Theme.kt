package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColorScheme = lightColorScheme(
    primary = GigMatePrimaryGreen,
    onPrimary = Color.White,
    primaryContainer = GigMateMint,
    onPrimaryContainer = GigMateDarkGreen,
    secondary = TealSecondary,
    onSecondary = LightSurface,
    secondaryContainer = TealContainerLight,
    onSecondaryContainer = TealSecondary,
    tertiary = WarningOrange,
    background = LightBackground,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightTextSecondary,
    outline = LightTextMuted,
    outlineVariant = LightBorder,
    error = ExpenseRed,
    onError = LightSurface,
    errorContainer = ExpenseRedContainerLight
)

private val DarkColorScheme = LightColorScheme

@Composable
fun GigMateTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    // GigMate is permanently in Light Mode as requested by UI design guidelines
    val colorScheme = LightColorScheme
    val view = LocalView.current

    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            val bgColor = colorScheme.background.toArgb()
            window.statusBarColor = bgColor
            window.navigationBarColor = bgColor
            
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = true
            insetsController.isAppearanceLightNavigationBars = true
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

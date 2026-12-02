package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

val LocalAppThemePreset = staticCompositionLocalOf { ThemeCatalog.defaultTheme }

val PrachurjoShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun PrachurjoGamesTheme(
    themePreset: AppThemePreset = ThemeCatalog.defaultTheme,
    content: @Composable () -> Unit
) {
    val colorScheme = if (themePreset.isDark) {
        darkColorScheme(
            primary = themePreset.primary,
            onPrimary = Color(0xFFFFFFFF),
            primaryContainer = themePreset.primary.copy(alpha = 0.22f),
            onPrimaryContainer = themePreset.onBackground,
            secondary = themePreset.secondary,
            onSecondary = Color(0xFFFFFFFF),
            background = themePreset.background,
            onBackground = themePreset.onBackground,
            surface = themePreset.surface,
            onSurface = themePreset.onBackground,
            surfaceVariant = themePreset.surfaceVariant,
            onSurfaceVariant = themePreset.onSurfaceVariant,
            outline = themePreset.border,
            outlineVariant = themePreset.border.copy(alpha = 0.7f),
            error = DangerRed,
            onError = Color.White
        )
    } else {
        lightColorScheme(
            primary = themePreset.primary,
            onPrimary = Color(0xFFFFFFFF),
            primaryContainer = themePreset.primary.copy(alpha = 0.12f),
            onPrimaryContainer = themePreset.primary,
            secondary = themePreset.secondary,
            onSecondary = Color(0xFFFFFFFF),
            background = themePreset.background,
            onBackground = themePreset.onBackground,
            surface = themePreset.surface,
            onSurface = themePreset.onBackground,
            surfaceVariant = themePreset.surfaceVariant,
            onSurfaceVariant = themePreset.onSurfaceVariant,
            outline = themePreset.border,
            outlineVariant = themePreset.border.copy(alpha = 0.8f),
            error = DangerRed,
            onError = Color.White
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !themePreset.isDark
                controller.isAppearanceLightNavigationBars = !themePreset.isDark
            }
        }
    }

    CompositionLocalProvider(LocalAppThemePreset provides themePreset) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = PrachurjoTypography,
            shapes = PrachurjoShapes,
            content = content
        )
    }
}

package com.app.presentation.ui.theme

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

internal tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

/**
 * BudGi Material3 Theme — Frosted Layered Liquid Glass.
 * Provides [LocalIsDarkTheme], [LocalGlassColors], and [LocalAmbientState]
 * across the entire composition tree.
 */
val LocalIsDarkTheme = staticCompositionLocalOf { true }

private val BudgiDarkScheme = darkColorScheme(
    primary = DarkColors.Accent,
    onPrimary = Color(0xFF06131C),
    primaryContainer = DarkColors.AccentDim,
    onPrimaryContainer = DarkColors.AccentBright,
    secondary = DarkColors.Secondary,
    onSecondary = Color(0xFF06131C),
    secondaryContainer = DarkColors.SecondaryDim,
    onSecondaryContainer = DarkColors.Secondary,
    tertiary = DarkColors.Green,
    onTertiary = Color(0xFF04170F),
    tertiaryContainer = DarkColors.GreenDim,
    onTertiaryContainer = DarkColors.Green,
    error = DarkColors.Red,
    onError = Color.White,
    errorContainer = DarkColors.RedDim,
    onErrorContainer = DarkColors.Red,
    background = DarkColors.BgBase,
    onBackground = DarkColors.TextPrimary,
    surface = DarkColors.BgElevated,
    onSurface = DarkColors.TextPrimary,
    surfaceVariant = DarkColors.SurfaceContainerHighest,
    onSurfaceVariant = DarkColors.TextSecondary,
    surfaceContainer = DarkColors.SurfaceContainer,
    surfaceContainerHigh = DarkColors.SurfaceContainerHigh,
    surfaceContainerHighest = DarkColors.SurfaceContainerHighest,
    outline = DarkColors.Border,
    outlineVariant = DarkColors.BorderStrong,
    inverseSurface = DarkColors.TextPrimary,
    inverseOnSurface = DarkColors.BgBase,
    inversePrimary = DarkColors.AccentBright,
    surfaceTint = Color.Transparent,
)

private val BudgiLightScheme = lightColorScheme(
    primary = LightColors.Accent,
    onPrimary = Color.White,
    primaryContainer = LightColors.AccentDim,
    onPrimaryContainer = Color(0xFF0C4A6E),
    secondary = LightColors.Blue,
    onSecondary = Color.White,
    secondaryContainer = LightColors.GlassSurface,
    onSecondaryContainer = LightColors.TextPrimary,
    tertiary = LightColors.Green,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFD4F5E4),
    onTertiaryContainer = Color(0xFF003D20),
    error = LightColors.Red,
    onError = Color.White,
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF93000A),
    background = LightColors.BgBase,
    onBackground = LightColors.TextPrimary,
    surface = LightColors.BgSurface,
    onSurface = LightColors.TextPrimary,
    surfaceVariant = LightColors.GlassSurface,
    onSurfaceVariant = LightColors.TextSecondary,
    surfaceContainer = LightColors.SurfaceContainer,
    surfaceContainerHigh = LightColors.SurfaceContainerHigh,
    surfaceContainerHighest = LightColors.SurfaceContainerHighest,
    outline = LightColors.BorderStrong,
    outlineVariant = LightColors.Border,
    inverseSurface = LightColors.TextPrimary,
    inverseOnSurface = LightColors.BgBase,
    inversePrimary = LightColors.Accent,
    surfaceTint = Color.Transparent,
)

@Composable
fun AppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> BudgiDarkScheme
        else -> BudgiLightScheme
    }

    val glassPalette = if (darkTheme) DarkGlassPalette else LightGlassPalette
    val ambientState = remember { mutableStateOf(AmbientLightState()) }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val activity = view.context.findActivity()
            activity?.window?.let { window ->
                window.statusBarColor = Color.Transparent.toArgb()
                window.navigationBarColor = Color.Transparent.toArgb()
                val insetsController = WindowCompat.getInsetsController(window, view)
                insetsController.isAppearanceLightStatusBars = !darkTheme
                insetsController.isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    CompositionLocalProvider(
        LocalIsDarkTheme provides darkTheme,
        LocalGlassColors provides glassPalette,
        LocalAmbientState provides ambientState
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = BudgiTypography,
            shapes = BudgiShapes,
            content = content
        )
    }
}

package com.mediaflow.downloader.theme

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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// CapCut dark: pure black background, charcoal cards, bold white text,
// electric cyan-teal primary with black on-primary.
private val DarkColorScheme = darkColorScheme(
    primary = CapCutCyan,
    onPrimary = CapCutOnAccent,
    primaryContainer = CapCutCyanContainer,
    onPrimaryContainer = CapCutOnCyanContainer,
    secondary = CapCutBlue,
    onSecondary = CapCutOnAccent,
    secondaryContainer = Color(0xFF0A2A3D),
    onSecondaryContainer = Color(0xFFBDEBFF),
    tertiary = CategoryPurple,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFF2E1A52),
    onTertiaryContainer = Color(0xFFE4D6FF),
    error = StudioRoseMuted,
    onError = Color(0xFF3B0808),
    errorContainer = Color(0xFF471616),
    onErrorContainer = Color(0xFFFEE2E2),
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceElevated,
    onSurfaceVariant = DarkOnSurfaceVariant,
    surfaceTint = Color.Transparent,
    inverseSurface = CapCutWhite,
    inverseOnSurface = CapCutBlack,
    inversePrimary = CapCutCyanLight,
    surfaceDim = CapCutBlack,
    surfaceBright = DarkSurfaceHighlight,
    surfaceContainerLowest = CapCutBlack,
    surfaceContainerLow = DarkSurface,
    surfaceContainer = DarkSurface,
    surfaceContainerHigh = DarkSurfaceElevated,
    surfaceContainerHighest = DarkSurfaceHighlight,
    outline = DarkBorder,
    outlineVariant = DarkBorderSubtle,
    scrim = Color.Black
)

// Clean light variant: white cards on soft grey, same cyan-teal hue deepened
// for contrast. The theme toggle keeps working exactly as before.
private val LightColorScheme = lightColorScheme(
    primary = CapCutCyanLight,
    onPrimary = Color.White,
    primaryContainer = CapCutCyanLightContainer,
    onPrimaryContainer = CapCutOnCyanLightContainer,
    secondary = Color(0xFF0284C7),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDFF3FF),
    onSecondaryContainer = Color(0xFF0C3A54),
    tertiary = Color(0xFF7C3AED),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFEDE4FF),
    onTertiaryContainer = Color(0xFF3B1470),
    error = StudioCrimson,
    onError = Color.White,
    errorContainer = Color(0xFFFEE2E2),
    onErrorContainer = Color(0xFF7F1D1D),
    background = LightBackground,
    onBackground = LightOnBackground,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceElevated,
    onSurfaceVariant = LightOnSurfaceVariant,
    surfaceTint = Color.Transparent,
    inverseSurface = CapCutBlack,
    inverseOnSurface = CapCutWhite,
    inversePrimary = CapCutCyan,
    surfaceDim = LightSurfaceElevated,
    surfaceBright = LightSurface,
    surfaceContainerLowest = LightSurface,
    surfaceContainerLow = LightSurface,
    surfaceContainer = LightSurfaceElevated,
    surfaceContainerHigh = LightSurfaceElevated,
    surfaceContainerHighest = LightSurfaceHighlight,
    outline = LightBorder,
    outlineVariant = LightBorderSubtle,
    scrim = Color.Black
)

@Composable
fun PocketStudioTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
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

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !darkTheme
                controller.isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

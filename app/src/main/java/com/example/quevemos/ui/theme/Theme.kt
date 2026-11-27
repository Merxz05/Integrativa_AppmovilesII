package com.example.quevemos.ui.theme

import android.os.Build
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = BrandPrimary,
    onPrimary = OnBrandPrimary,
    secondary = BrandSecondary,
    onSecondary = OnBrandSecondary,
    background = CineBackground,
    onBackground = TextPrimary,
    surface = CineSurface,
    onSurface = TextPrimary,
    surfaceVariant = CineSurfaceVariant,
    onSurfaceVariant = TextSecondary,
    error = SemanticError,
    onError = TextPrimary
)

private val LightColorScheme = lightColorScheme(
    primary = BrandPrimary,
    onPrimary = OnBrandPrimary,
    secondary = BrandSecondary,
    onSecondary = OnBrandSecondary,
    background = CineBackground,
    onBackground = TextPrimary,
    surface = CineSurface,
    onSurface = TextPrimary,
    surfaceVariant = CineSurfaceVariant,
    onSurfaceVariant = TextSecondary,
    error = SemanticError,
    onError = TextPrimary
)

@Composable
fun QuevemosTheme(
    darkTheme: Boolean = true,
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
        typography = Typography,
        content = content
    )
}

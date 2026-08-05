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

private val LightColorScheme = lightColorScheme(
    primary = ReayaPrimary,
    onPrimary = ReayaOnPrimary,
    primaryContainer = ReayaPrimaryContainer,
    onPrimaryContainer = ReayaOnPrimaryContainer,
    secondary = ReayaSecondary,
    onSecondary = ReayaOnSecondary,
    secondaryContainer = ReayaSecondaryContainer,
    onSecondaryContainer = ReayaOnSecondaryContainer,
    tertiary = ReayaAccentWarm,
    onTertiary = ReayaOnPrimary,
    tertiaryContainer = ReayaAccentWarmContainer,
    background = ReayaBackground,
    onBackground = ReayaOnBackground,
    surface = ReayaSurface,
    onSurface = ReayaOnSurface,
    surfaceVariant = ReayaSurfaceVariant,
    onSurfaceVariant = ReayaOnSurfaceVariant,
    outline = ReayaOutline,
    outlineVariant = ReayaOutlineVariant,
    error = ReayaError
)

private val DarkColorScheme = darkColorScheme(
    primary = ReayaDarkPrimary,
    onPrimary = ReayaDarkOnPrimary,
    primaryContainer = ReayaOnPrimaryContainer,
    onPrimaryContainer = ReayaPrimaryContainer,
    secondary = ReayaSecondary,
    onSecondary = ReayaOnSecondary,
    background = ReayaDarkBackground,
    onBackground = ReayaDarkOnSurface,
    surface = ReayaDarkSurface,
    onSurface = ReayaDarkOnSurface,
    error = ReayaError
)

@Composable
fun ReayaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    language: AppLanguage = AppLanguage.AR,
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

    ReayaLanguageProvider(language = language) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}

// Compatibility wrapper for initial code & tests
@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    ReayaTheme(darkTheme = darkTheme, dynamicColor = dynamicColor, content = content)
}

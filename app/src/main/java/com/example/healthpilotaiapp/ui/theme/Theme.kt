package com.example.healthpilotaiapp.ui.theme

import android.app.Activity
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
    primary = HealthDarkPrimary,
    onPrimary = HealthDarkOnPrimary,
    secondary = HealthDarkSecondary,
    onSecondary = HealthDarkOnSecondary,
    tertiary = HealthTertiary,
    background = HealthDarkBackground,
    surface = HealthDarkSurface,
    surfaceVariant = Color(0xFF253041),
    outline = Color(0xFF8597B3)
)

private val LightColorScheme = lightColorScheme(
    primary = HealthPrimary,
    onPrimary = HealthOnPrimary,
    primaryContainer = HealthPrimaryContainer,
    onPrimaryContainer = HealthOnPrimaryContainer,
    secondary = HealthSecondary,
    onSecondary = HealthOnSecondary,
    secondaryContainer = HealthSecondaryContainer,
    onSecondaryContainer = HealthOnSecondaryContainer,
    tertiary = HealthTertiary,
    onTertiary = HealthOnTertiary,
    background = HealthBackground,
    surface = HealthSurface,
    surfaceVariant = HealthSurfaceVariant,
    outline = HealthOutline
)

@Composable
fun HealthPilotAIAPPTheme(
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

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

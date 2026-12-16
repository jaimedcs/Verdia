package com.verdia.app.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val LightColors = lightColorScheme(
    primary = Green40,
    onPrimary = Neutral99,
    primaryContainer = Green90,
    onPrimaryContainer = Green10,
    secondary = Sage40,
    secondaryContainer = Sage90,
    onSecondaryContainer = Green20,
    tertiary = Clay40,
    tertiaryContainer = Clay90,
    background = Neutral99,
    surface = Neutral99,
    surfaceVariant = Neutral95,
    onBackground = Neutral10,
    onSurface = Neutral10,
    error = ErrorRed
)

private val DarkColors = darkColorScheme(
    primary = Green80,
    onPrimary = Green20,
    primaryContainer = Green30,
    onPrimaryContainer = Green90,
    secondary = Sage80,
    secondaryContainer = Sage40,
    tertiary = Clay80,
    tertiaryContainer = Clay40,
    background = Neutral10,
    surface = Neutral10,
    surfaceVariant = Neutral20,
    onBackground = Neutral90,
    onSurface = Neutral90,
    error = ErrorRedDark
)

/**
 * Tema Material 3 de la aplicación.
 * @param darkTheme preferencia del usuario (null = seguir al sistema)
 * @param dynamicColor usa Material You en Android 12+ si el usuario lo activa
 */
@Composable
fun VerdiaTheme(
    darkTheme: Boolean? = null,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val useDark = darkTheme ?: isSystemInDarkTheme()
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (useDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        useDark -> DarkColors
        else -> LightColors
    }
    MaterialTheme(
        colorScheme = colorScheme,
        typography = VerdiaTypography,
        content = content
    )
}

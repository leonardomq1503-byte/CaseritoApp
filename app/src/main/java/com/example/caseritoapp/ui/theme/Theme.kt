package com.example.caseritoapp.ui.theme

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

private val LightColorScheme = lightColorScheme(
    primary = CaseritoPrimary,
    onPrimary = CaseritoOnPrimary,
    primaryContainer = CaseritoPrimaryContainer,
    onPrimaryContainer = CaseritoOnPrimaryContainer,

    secondary = CaseritoSecondary,
    onSecondary = CaseritoOnSecondary,
    secondaryContainer = CaseritoSecondaryContainer,
    onSecondaryContainer = CaseritoOnSecondaryContainer,

    tertiary = CaseritoTertiary,
    onTertiary = CaseritoOnTertiary,
    tertiaryContainer = CaseritoTertiaryContainer,
    onTertiaryContainer = CaseritoOnTertiaryContainer,

    background = CaseritoBackground,
    onBackground = CaseritoOnBackground,

    surface = CaseritoSurface,
    onSurface = CaseritoOnSurface,
    surfaceVariant = CaseritoSurfaceVariant,
    onSurfaceVariant = CaseritoOnSurfaceVariant,

    surfaceContainerLowest = CaseritoSurface,
    surfaceContainerLow = CaseritoSurfaceVariant,
    surfaceContainer = Color(0xFFE7EEFF),
    surfaceContainerHigh = Color(0xFFDEE8FF),
    surfaceContainerHighest = Color(0xFFD8E3FB),
    surfaceTint = CaseritoPrimary,
    outlineVariant = Color(0xFFE2E6EF),
    outline = CaseritoOutline,
    error = CaseritoError
)

private val DarkColorScheme = darkColorScheme(
    primary = CaseritoDarkPrimary,
    onPrimary = CaseritoDarkOnPrimary,
    primaryContainer = CaseritoDarkPrimaryContainer,
    onPrimaryContainer = CaseritoDarkOnPrimaryContainer,

    secondary = CaseritoDarkSecondary,
    onSecondary = CaseritoDarkOnSecondary,
    secondaryContainer = CaseritoDarkSecondaryContainer,
    onSecondaryContainer = CaseritoDarkOnSecondaryContainer,

    tertiary = CaseritoDarkTertiary,
    onTertiary = CaseritoDarkOnTertiary,
    tertiaryContainer = CaseritoDarkTertiaryContainer,
    onTertiaryContainer = CaseritoDarkOnTertiaryContainer,

    background = CaseritoDarkBackground,
    onBackground = CaseritoDarkOnBackground,

    surface = CaseritoDarkSurface,
    onSurface = CaseritoDarkOnSurface,
    surfaceVariant = CaseritoDarkSurfaceVariant,
    onSurfaceVariant = CaseritoDarkOnSurfaceVariant,

    surfaceContainerLowest = CaseritoDarkBackground,
    surfaceContainerLow = CaseritoDarkSurface,
    surfaceContainer = CaseritoDarkSurfaceVariant,
    surfaceContainerHigh = Color(0xFF2B3748),
    surfaceContainerHighest = Color(0xFF344054),
    surfaceTint = CaseritoDarkPrimary,
    outlineVariant = Color(0xFF394659),
    outline = CaseritoDarkOutline,
    error = CaseritoDarkError
)

@Composable
fun CaseritoAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Desactivamos dynamicColor por defecto para preservar la identidad naranja de Caserito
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
        typography = CaseritoTypography,
        shapes = CaseritoShapes,
        content = content
    )
}

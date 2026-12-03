package com.example.appmastermartini_grupo9.ui.theme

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
    primary = MartiniGreenLight,
    onPrimary = MartiniGreenDark,
    primaryContainer = MartiniGreen,
    onPrimaryContainer = MartiniWhite,
    secondary = MartiniDarkKhaki,
    onSecondary = MartiniGreenDark,
    secondaryContainer = MartiniSaddleBrown,
    onSecondaryContainer = MartiniKhaki,
    tertiary = MartiniKhaki,
    onTertiary = MartiniGreenDark,
    background = MartiniGreenDark,
    surface = Color(0xFF141E1C),
    surfaceVariant = MartiniSlate,
    onBackground = MartiniWhite,
    onSurface = MartiniWhite,
    onSurfaceVariant = MartiniGreenContainer,
    error = MartiniCrimson,
    onError = MartiniWhite
)

private val LightColorScheme = lightColorScheme(
    primary = MartiniGreen,
    onPrimary = MartiniWhite,
    primaryContainer = MartiniGreenContainer,
    onPrimaryContainer = MartiniGreenDark,
    secondary = MartiniDarkKhaki,
    onSecondary = MartiniWhite,
    secondaryContainer = MartiniKhaki,
    onSecondaryContainer = MartiniSaddleBrown,
    tertiary = MartiniSaddleBrown,
    onTertiary = MartiniWhite,
    background = MartiniFloralWhite,
    surface = MartiniWhite,
    surfaceVariant = MartiniWhiteSmoke,
    onBackground = MartiniCharcoal,
    onSurface = MartiniCharcoal,
    onSurfaceVariant = MartiniSlate,
    error = MartiniCrimson,
    onError = MartiniWhite
)

@Composable
fun AppMasterMartini_Grupo9Theme(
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

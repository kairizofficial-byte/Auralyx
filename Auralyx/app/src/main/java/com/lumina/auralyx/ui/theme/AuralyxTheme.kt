package com.lumina.auralyx.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.ui.ContextClamp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.fontfamily.FontFamily
import androidx.compose.ui.graphics.fontfamily.FontWeight
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.sp

// Auralyx Brand Colors
val AuralyxBlue = Color(0xFF007AFF)
val AuralyxPurple = Color(0xFF5856D6)
val AuralyxGreen = Color(0xFF34C759)
val AuralyxRed = Color(0xFFFF3B30)

// Dark theme colors
private val DarkColorScheme = darkColorScheme(
    primary = AuralyxBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF004E8C),
    onPrimaryContainer = Color.White,
    secondary = AuralyxPurple,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF2C2BA1),
    onSecondaryContainer = Color.White,
    tertiary = AuralyxGreen,
    onTertiary = Color.Black,
    tertiaryContainer = Color(0xFF004D40),
    onTertiaryContainer = Color.White,
    error = AuralyxRed,
    onError = Color.White,
    errorContainer = Color(0xFF8C1D1D),
    onErrorContainer = Color.White,
    background = Color(0xFF121212),
    onBackground = Color.White,
    surface = Color(0xFF1E1E1E),
    onSurface = Color.White,
    surfaceVariant = Color(0xFF363636),
    onSurfaceVariant = Color(0xFFAEAEB2),
    outline = Color(0xFF585858),
    outlineVariant = Color(0xFF363636),
    scrim = Color(0xFF000000),
    inverseOn = Color(0xFF121212),
    inverseSurface = Color(0xFFE4E4E8),
    inversePrimary = Color(0xFF5856D6),
)

// Light theme colors
private val LightColorScheme = lightColorScheme(
    primary = AuralyxBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFB3DAFF),
    onPrimaryContainer = Color(0xFF001E3C),
    secondary = AuralyxPurple,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD4D5EA),
    onSecondaryContainer = Color(0xFF1E1E3A),
    tertiary = AuralyxGreen,
    onTertiary = Color.Black,
    tertiaryContainer = Color(0xFFA2F4B7),
    onTertiaryContainer = Color(0xFF002A1A),
    error = AuralyxRed,
    onError = Color.White,
    errorContainer = Color(0xFFFFDED7),
    onErrorContainer = Color(0xFF5E0A0A),
    background = Color(0xFFFCFCFF),
    onBackground = Color(0xFF1A1A1A),
    surface = Color.White,
    onSurface = Color(0xFF1A1A1A),
    surfaceVariant = Color(0xFFF0F0F1),
    onSurfaceVariant = Color(0xFF585858),
    outline = Color(0xFF757575),
    outlineVariant = Color(0xFF757575),
    scrim = Color(0xFF000000),
    inverseOn = Color(0xFFFCFCFF),
    inverseSurface = Color(0xFF1A1A1A),
    inversePrimary = Color(0xFF5856D6),
)

@Stable
fun auralyxColorScheme(
    isDarkTheme: Boolean = isSystemInDarkTheme()
): ColorScheme {
    return if (isDarkTheme) DarkColorScheme else LightColorScheme
}

// Auralyx typography based on Material 3
val AuralyxTypography = Typography(
    bodyLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.W400,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.15.sp
    )
)

@Composable
fun AuralyxTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            // Use system dynamic color if available
            if (darkTheme) dynamicDarkColorScheme(LocalContext.current) else dynamicLightColorScheme(LocalContext.current)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AuralyxTypography,
        content = content
    )
}
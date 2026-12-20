package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val DarkColorScheme = darkColorScheme(
    primary = CoralPrimaryDark,
    onPrimary = Color(0xFF1A0A07),
    primaryContainer = CoralContainerDark,
    onPrimaryContainer = Color(0xFFFFDBD4),
    secondary = MintSecondaryDark,
    onSecondary = Color(0xFF062119),
    secondaryContainer = MintContainerDark,
    onSecondaryContainer = Color(0xFFCFF7E8),
    tertiary = LavenderTertiaryDark,
    onTertiary = Color(0xFF1D1344),
    background = ObsidianBackground,
    onBackground = ObsidianOnSurface,
    surface = ObsidianSurface,
    onSurface = ObsidianOnSurface,
    surfaceVariant = ObsidianSurfaceHigh,
    onSurfaceVariant = ObsidianOnSurfaceVariant,
    surfaceContainerLowest = Color(0xFF0A0C12),
    surfaceContainerLow = ObsidianSurfaceLow,
    surfaceContainer = ObsidianSurface,
    surfaceContainerHigh = ObsidianSurfaceHigh,
    surfaceContainerHighest = ObsidianSurfaceHighest,
    outline = ObsidianOutline,
    outlineVariant = ObsidianOutlineVariant,
    error = ErrorDark,
    onError = Color(0xFF3E0005)
)

private val LightColorScheme = lightColorScheme(
    primary = CoralPrimaryLight,
    onPrimary = Color.White,
    primaryContainer = CoralContainerLight,
    onPrimaryContainer = Color(0xFF420D06),
    secondary = MintSecondaryLight,
    onSecondary = Color.White,
    secondaryContainer = MintContainerLight,
    onSecondaryContainer = Color(0xFF082E23),
    tertiary = LavenderTertiaryLight,
    onTertiary = Color.White,
    background = IvoryBackground,
    onBackground = IvoryOnSurface,
    surface = IvorySurface,
    onSurface = IvoryOnSurface,
    surfaceVariant = IvorySurfaceHigh,
    onSurfaceVariant = IvoryOnSurfaceVariant,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = IvorySurfaceLow,
    surfaceContainer = IvorySurface,
    surfaceContainerHigh = IvorySurfaceHigh,
    surfaceContainerHighest = IvorySurfaceHighest,
    outline = IvoryOutline,
    outlineVariant = IvoryOutlineVariant,
    error = ErrorLight,
    onError = Color.White
)

val TinyKeysShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun TinyKeysTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = TinyKeysShapes,
        content = content
    )
}

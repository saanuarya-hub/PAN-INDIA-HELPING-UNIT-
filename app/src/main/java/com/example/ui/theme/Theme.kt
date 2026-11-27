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

private val PihuLightColorScheme = lightColorScheme(
    primary = PihuSaffron,
    onPrimary = Color.White,
    primaryContainer = PihuSaffronLight,
    onPrimaryContainer = PihuSaffronInk,
    secondary = PihuGreen,
    onSecondary = Color.White,
    secondaryContainer = PihuGreenContainer,
    onSecondaryContainer = PihuGreenInk,
    tertiary = PihuTerracotta,
    onTertiary = Color.White,
    tertiaryContainer = PihuTerracottaContainer,
    onTertiaryContainer = PihuTerracottaInk,
    background = PihuSurface,
    onBackground = PihuOnSurface,
    surface = PihuSurface,
    onSurface = PihuOnSurface,
    surfaceVariant = PihuSurfaceContainer,
    onSurfaceVariant = PihuOnSurfaceVariant,
    surfaceContainerLowest = PihuSurfaceLowest,
    surfaceContainerLow = PihuSurfaceLow,
    surfaceContainer = PihuSurfaceContainer,
    surfaceContainerHigh = PihuSurfaceHigh,
    outline = PihuOutline,
    outlineVariant = PihuOutlineVariant,
    error = PihuError,
    onError = Color.White,
    errorContainer = PihuErrorContainer,
    onErrorContainer = PihuOnErrorContainer
)

private val PihuDarkColorScheme = darkColorScheme(
    primary = PihuDarkPrimary,
    onPrimary = PihuDarkOnPrimary,
    primaryContainer = PihuSaffron,
    onPrimaryContainer = PihuSaffronLight,
    secondary = PihuDarkSecondary,
    onSecondary = PihuDarkOnSecondary,
    secondaryContainer = PihuGreen,
    onSecondaryContainer = PihuGreenContainer,
    tertiary = PihuDarkPrimary,
    onTertiary = PihuDarkOnPrimary,
    background = PihuDarkSurface,
    onBackground = PihuDarkOnSurface,
    surface = PihuDarkSurface,
    onSurface = PihuDarkOnSurface,
    surfaceVariant = PihuDarkSurfaceContainer,
    onSurfaceVariant = Color(0xFFBFC9C1)
)

val PihuShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun PihuTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) PihuDarkColorScheme else PihuLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = PihuShapes,
        content = content
    )
}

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
import com.example.data.model.ThemeMode

val OrbitDarkColorScheme = darkColorScheme(
    primary = OrbitSunsetOrange,
    onPrimary = Color.White,
    primaryContainer = OrbitSunsetOrange.copy(alpha = 0.22f),
    onPrimaryContainer = OrbitPeach,
    secondary = OrbitCoral,
    onSecondary = Color.White,
    secondaryContainer = OrbitSoftPink.copy(alpha = 0.18f),
    onSecondaryContainer = OrbitSoftPinkLight,
    tertiary = OrbitPeach,
    onTertiary = OrbitMidnight,
    background = OrbitMidnight,
    onBackground = OrbitCreamInk,
    surface = OrbitMidnightSurface,
    onSurface = OrbitCreamInk,
    surfaceVariant = OrbitMidnightElevated,
    onSurfaceVariant = OrbitCreamInkMuted,
    outline = OrbitMidnightOutline,
    error = OrbitCoral,
    onError = Color.White
)

val OrbitLightColorScheme = lightColorScheme(
    primary = OrbitSunsetOrange,
    onPrimary = Color.White,
    primaryContainer = OrbitPeachSoft,
    onPrimaryContainer = OrbitWarmInk,
    secondary = OrbitCoral,
    onSecondary = Color.White,
    secondaryContainer = OrbitSoftPinkLight,
    onSecondaryContainer = OrbitWarmInk,
    tertiary = OrbitPeach,
    onTertiary = OrbitWarmInk,
    background = OrbitWarmCream,
    onBackground = OrbitWarmInk,
    surface = OrbitCreamCard,
    onSurface = OrbitWarmInk,
    surfaceVariant = OrbitCreamElevated,
    onSurfaceVariant = OrbitWarmInkMuted,
    outline = OrbitCreamOutline,
    error = OrbitCoralDeep,
    onError = Color.White
)

val OrbitShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun OrbitTheme(
    themeMode: ThemeMode = ThemeMode.LIGHT,
    content: @Composable () -> Unit,
) {
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    MaterialTheme(
        colorScheme = if (darkTheme) OrbitDarkColorScheme else OrbitLightColorScheme,
        typography = OrbitTypography,
        shapes = OrbitShapes,
        content = content
    )
}

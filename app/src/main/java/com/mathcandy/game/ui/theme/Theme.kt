package com.mathcandy.game.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColors = lightColorScheme(
    primary = CandyPink,
    secondary = CandyTeal,
    tertiary = CandyAmber,
    background = LightBgBottom,
    surface = LightSurface,
    onBackground = LightInk,
    onSurface = LightInk,
)

private val DarkColors = darkColorScheme(
    primary = CandyPink,
    secondary = CandyTeal,
    tertiary = CandyAmber,
    background = DarkBgBottom,
    surface = DarkSurface,
    onBackground = DarkInk,
    onSurface = DarkInk,
)

/** گرادیان پس‌زمینهٔ صفحه؛ چون متناسب با تم است، جداگانه نگه‌داشته شده. */
object CandyGradient {
    val top: androidx.compose.ui.graphics.Color
        @Composable get() = if (isSystemInDarkTheme()) DarkBgTop else LightBgTop
    val bottom: androidx.compose.ui.graphics.Color
        @Composable get() = if (isSystemInDarkTheme()) DarkBgBottom else LightBgBottom
}

@Composable
fun MathCandyTheme(content: @Composable () -> Unit) {
    val colors = if (isSystemInDarkTheme()) DarkColors else LightColors
    MaterialTheme(colorScheme = colors, typography = AppTypography, content = content)
}

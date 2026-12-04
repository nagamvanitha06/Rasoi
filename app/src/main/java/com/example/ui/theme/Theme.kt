package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val RasoiLightColorScheme = lightColorScheme(
    primary = TerracottaPrimary,
    onPrimary = OnTerracottaPrimary,
    primaryContainer = TerracottaContainer,
    onPrimaryContainer = OnTerracottaContainer,
    secondary = SaffronSecondary,
    onSecondary = OnSaffronSecondary,
    secondaryContainer = SaffronContainer,
    onSecondaryContainer = OnSaffronContainer,
    tertiary = CardamomTertiary,
    onTertiary = OnCardamomTertiary,
    tertiaryContainer = CardamomContainer,
    onTertiaryContainer = OnCardamomContainer,
    background = WarmBackground,
    onBackground = WarmOnBackground,
    surface = WarmSurface,
    onSurface = WarmOnBackground,
    surfaceVariant = WarmSurfaceVariant,
    onSurfaceVariant = WarmOnSurfaceVariant,
    outline = WarmOutline,
    outlineVariant = WarmOutlineVariant
)

private val RasoiDarkColorScheme = darkColorScheme(
    primary = DarkTerracottaPrimary,
    onPrimary = DarkOnTerracottaPrimary,
    primaryContainer = DarkTerracottaContainer,
    onPrimaryContainer = DarkOnTerracottaContainer,
    secondary = DarkSaffronSecondary,
    onSecondary = DarkOnSaffronSecondary,
    secondaryContainer = DarkSaffronContainer,
    onSecondaryContainer = DarkOnSaffronContainer,
    tertiary = DarkCardamomTertiary,
    onTertiary = DarkOnCardamomTertiary,
    tertiaryContainer = DarkCardamomContainer,
    onTertiaryContainer = DarkOnCardamomContainer,
    background = DarkWarmBackground,
    onBackground = DarkWarmOnBackground,
    surface = DarkWarmSurface,
    onSurface = DarkWarmOnBackground,
    surfaceVariant = DarkWarmSurfaceVariant,
    onSurfaceVariant = DarkWarmOnSurfaceVariant,
    outline = DarkWarmOutline,
    outlineVariant = DarkWarmOutlineVariant
)

val RasoiShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun RasoiTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) RasoiDarkColorScheme else RasoiLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = RasoiTypography,
        shapes = RasoiShapes,
        content = content
    )
}

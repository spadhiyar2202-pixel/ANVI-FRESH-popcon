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

private val AnviLightColorScheme = lightColorScheme(
    primary = RoastedBrown,
    onPrimary = Color.White,
    primaryContainer = AmberSoft,
    onPrimaryContainer = RoastedBrown,
    secondary = AmberRich,
    onSecondary = Color.White,
    secondaryContainer = CreamWarmCard,
    onSecondaryContainer = RoastedBrownDark,
    tertiary = EmeraldStrong,
    onTertiary = Color.White,
    tertiaryContainer = EmeraldSoft,
    onTertiaryContainer = EmeraldDark,
    error = RosePrimary,
    onError = Color.White,
    errorContainer = RoseSoft,
    onErrorContainer = RoseDark,
    background = CreamBackground,
    onBackground = EspressoText,
    surface = CreamSurface,
    onSurface = EspressoText,
    surfaceVariant = CreamWarmCard,
    onSurfaceVariant = StoneMuted,
    outline = AmberBorder,
    outlineVariant = StoneBorder,
)

private val AnviDarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = AmberGold,
    onSecondary = Color.White,
    secondaryContainer = DarkSurfaceVariant,
    onSecondaryContainer = AmberLight,
    tertiary = EmeraldBorder,
    onTertiary = EmeraldDark,
    tertiaryContainer = EmeraldDark,
    onTertiaryContainer = EmeraldLightText,
    error = RoseBorder,
    onError = RoseDark,
    errorContainer = RoseDark,
    onErrorContainer = RoseSoft,
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceMuted,
    outline = DarkBorder,
    outlineVariant = DarkBorder,
)

val AnviShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

@Composable
fun AnviFreshTheme(
    darkTheme: Boolean = false, // Warm cream brand aesthetic by default to match letterhead & receipt
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) AnviDarkColorScheme else AnviLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AnviShapes,
        content = content,
    )
}

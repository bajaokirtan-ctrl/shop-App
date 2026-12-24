package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ColorDarkSaffron = androidx.compose.ui.graphics.Color(0xFF7B4B08)

private val SpiritualLightColorScheme = lightColorScheme(
    primary = DeepMaroon,
    onPrimary = PureWhite,
    primaryContainer = MaroonSoft,
    onPrimaryContainer = DeepMaroonDark,
    secondary = PremiumSaffron,
    onSecondary = PureWhite,
    secondaryContainer = SaffronSoft,
    onSecondaryContainer = ColorDarkSaffron,
    tertiary = GoldenAccent,
    onTertiary = PureWhite,
    tertiaryContainer = WarmCreamDarker,
    onTertiaryContainer = DarkText,
    background = IvoryWhite,
    onBackground = DarkText,
    surface = IvoryWhite,
    onSurface = DarkText,
    surfaceVariant = WarmCream,
    onSurfaceVariant = MutedText,
    surfaceContainerLowest = PureWhite,
    surfaceContainerLow = WarmCream,
    surfaceContainer = WarmCream,
    surfaceContainerHigh = WarmCreamDarker,
    surfaceContainerHighest = LightGrey,
    outline = GoldenBorder,
    outlineVariant = DividerWarm,
    error = WishlistRed,
    onError = PureWhite
)

val SpiritualShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun TheSpiritualShopTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = SpiritualLightColorScheme,
        typography = AppTypography,
        shapes = SpiritualShapes,
        content = content
    )
}

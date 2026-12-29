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

private val LightColorScheme = lightColorScheme(
    primary = RoyalFlushBlue,
    onPrimary = Color.White,
    primaryContainer = SoftSplashBlue,
    onPrimaryContainer = OnSoftSplashBlue,
    secondary = AquaSwirl,
    onSecondary = Color.White,
    secondaryContainer = AquaFoam,
    onSecondaryContainer = OnAquaFoam,
    tertiary = GoldenPlunger,
    onTertiary = Color.White,
    tertiaryContainer = GoldenPlungerLight,
    onTertiaryContainer = OnGoldenPlungerLight,
    error = RubberDuckCoral,
    onError = Color.White,
    errorContainer = RubberDuckBlush,
    onErrorContainer = OnRubberDuckBlush,
    background = PorcelainWhite,
    onBackground = NavyInk,
    surface = CeramicSurface,
    onSurface = NavyInk,
    surfaceVariant = CeramicContainer,
    onSurfaceVariant = SlateInk,
    surfaceContainerLowest = CeramicSurface,
    surfaceContainerLow = PorcelainWhite,
    surfaceContainer = CeramicContainer,
    surfaceContainerHigh = CeramicHighContainer,
    outline = GroutOutline,
    outlineVariant = CeramicHighContainer,
)

private val DarkColorScheme = darkColorScheme(
    primary = LuminousBlue,
    onPrimary = DeepTankBlue,
    primaryContainer = Color(0xFF1E3A8A),
    onPrimaryContainer = SoftSplashBlue,
    secondary = LuminousAqua,
    onSecondary = OnAquaFoam,
    secondaryContainer = Color(0xFF164E63),
    onSecondaryContainer = AquaFoam,
    tertiary = LuminousGold,
    onTertiary = OnGoldenPlungerLight,
    tertiaryContainer = Color(0xFF78350F),
    onTertiaryContainer = GoldenPlungerLight,
    error = LuminousCoral,
    onError = OnRubberDuckBlush,
    errorContainer = Color(0xFF881337),
    onErrorContainer = RubberDuckBlush,
    background = MidnightTileBg,
    onBackground = IceInk,
    surface = MidnightSurface,
    onSurface = IceInk,
    surfaceVariant = MidnightContainer,
    onSurfaceVariant = MistInk,
    surfaceContainerLowest = MidnightTileBg,
    surfaceContainerLow = MidnightSurface,
    surfaceContainer = MidnightContainer,
    surfaceContainerHigh = MidnightHighContainer,
    outline = MidnightGrout,
    outlineVariant = MidnightContainer,
)

val FlushBrainShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

@Composable
fun FlushBrainTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = FlushBrainTypography,
        shapes = FlushBrainShapes,
        content = content,
    )
}

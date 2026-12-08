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
    primary = MatchaDeep,
    onPrimary = Color.White,
    primaryContainer = MatchaSoftContainer,
    onPrimaryContainer = OnMatchaSoftContainer,
    secondary = SageMuted,
    onSecondary = Color.White,
    secondaryContainer = SageContainer,
    onSecondaryContainer = OnSageContainer,
    tertiary = TerracottaWarm,
    onTertiary = Color.White,
    tertiaryContainer = TerracottaContainer,
    onTertiaryContainer = OnTerracottaContainer,
    background = WashiCream,
    onBackground = InkEspresso,
    surface = WashiCream,
    onSurface = InkEspresso,
    surfaceVariant = WashiSurface,
    onSurfaceVariant = InkMossMuted,
    surfaceContainerLow = WashiSurface,
    surfaceContainer = WashiSurface,
    surfaceContainerHigh = WashiSurfaceHigh,
    outline = LinenOutline,
    error = AlertCrimsonLight,
    onError = Color.White,
    errorContainer = AlertCrimsonBgLight,
    onErrorContainer = AlertCrimsonLight
)

private val DarkColorScheme = darkColorScheme(
    primary = CeladonLight,
    onPrimary = Color(0xFF0A2916),
    primaryContainer = CeladonDarkContainer,
    onPrimaryContainer = OnCeladonDarkContainer,
    secondary = SageTextMuted,
    onSecondary = Color(0xFF1A251E),
    secondaryContainer = CharcoalTeaSurfaceHigh,
    onSecondaryContainer = ParchmentText,
    tertiary = AmberCopper,
    onTertiary = Color(0xFF3A1808),
    tertiaryContainer = AmberDarkContainer,
    onTertiaryContainer = OnAmberDarkContainer,
    background = CharcoalTeaBg,
    onBackground = ParchmentText,
    surface = CharcoalTeaBg,
    onSurface = ParchmentText,
    surfaceVariant = CharcoalTeaSurface,
    onSurfaceVariant = SageTextMuted,
    surfaceContainerLow = CharcoalTeaSurface,
    surfaceContainer = CharcoalTeaSurface,
    surfaceContainerHigh = CharcoalTeaSurfaceHigh,
    outline = SlateMossOutline,
    error = AlertCrimsonDark,
    onError = Color(0xFF420D08),
    errorContainer = AlertCrimsonBgDark,
    onErrorContainer = AlertCrimsonDark
)

private val TeaCaddyShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun TeaCaddyTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = TeaCaddyTypography,
        shapes = TeaCaddyShapes,
        content = content
    )
}

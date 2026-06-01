package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val EsportDarkColorScheme = darkColorScheme(
    primary = CyberTealAccent,
    secondary = ElectricBlueAccent,
    tertiary = NeonCrimsonFire,
    background = DeepSpaceObsidian,
    surface = HyperionBlueCard,
    surfaceVariant = MidnightAbyssal,
    onPrimary = TextDeepDark,
    onSecondary = TextWhitePrimary,
    onBackground = TextWhitePrimary,
    onSurface = TextWhitePrimary,
    onSurfaceVariant = TextMutedSecondary
)

@Composable
fun TitanEsportTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = EsportDarkColorScheme,
        typography = Typography,
        content = content
    )
}

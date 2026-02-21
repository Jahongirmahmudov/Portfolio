package com.fulcrum.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val FulcrumColorScheme = darkColorScheme(
    primary = SteelBlue,
    secondary = SteelBlue,
    background = SlateBlack,
    surface = Charcoal,
    onPrimary = FogText,
    onBackground = FogText,
    onSurface = FogText
)

@Composable
fun FulcrumTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = FulcrumColorScheme,
        typography = FulcrumTypography,
        content = content
    )
}

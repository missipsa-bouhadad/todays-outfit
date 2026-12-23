package com.todaysoutfit.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val Couleurs = lightColorScheme(
    primary = VertSauge,
    onPrimary = Blanc,
    primaryContainer = VertClair,
    onPrimaryContainer = VertFonce,
    secondary = VertMoyen,
    onSecondary = Blanc,
    secondaryContainer = VertClair,
    onSecondaryContainer = VertFonce,
    background = Blanc,
    onBackground = TextePrincipal,
    surface = Blanc,
    onSurface = TextePrincipal,
    onSurfaceVariant = TexteSecondaire,
    outline = Contour,
    outlineVariant = ContourClair,
    surfaceContainerLow = FondClair,
    surfaceContainer = FondClair,
    surfaceContainerHigh = FondMoyen,
    surfaceContainerHighest = FondMoyen,
)

@Composable
fun TodaysOutfitTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Couleurs, content = content)
}

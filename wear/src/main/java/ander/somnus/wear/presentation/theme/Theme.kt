package ander.somnus.wear.presentation.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.Colors

private val WearAppColorPalette = Colors(
    primary = Color(0xFF89D4F6), // Un azul claro
    primaryVariant = Color(0xFF007B9E),
    secondary = Color(0xFF03DAC6),
    onPrimary = Color.Black,
    onSecondary = Color.Black,
    surface = Color(0xFF202124),
    onSurface = Color.White,
    background = Color.Black,
    onBackground = Color.White
)

@Composable
fun SomnusTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colors = WearAppColorPalette,
        content = content
    )
}
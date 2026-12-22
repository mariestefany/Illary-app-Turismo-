package com.illary.app.prototipo.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = LilaNoche,
    onPrimary = FondoNoche,
    primaryContainer = LilaContenedorNoche,
    onPrimaryContainer = TextoNoche,
    secondary = GrisNoche,
    background = FondoNoche,
    onBackground = TextoNoche,
    surface = SuperficieNoche,
    onSurface = TextoNoche,
    surfaceVariant = Color(0xFF2B2240),
    onSurfaceVariant = GrisNoche,
    outline = BordeNoche,
    error = Color(0xFFFF8A80),
)

private val LightColorScheme = lightColorScheme(
    primary = Lila,
    onPrimary = Color.White,
    primaryContainer = LilaClaro,
    onPrimaryContainer = Tinta,
    secondary = Gris,
    background = Fondo,
    onBackground = Tinta,
    surface = Color.White,
    onSurface = Tinta,
    surfaceVariant = Color(0xFFF0EBF9),
    onSurfaceVariant = Gris,
    outline = Borde,
    error = Color(0xFFB3261E),
)

@Composable
fun IllariTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = Typography,
        content = content,
    )
}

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
    onSurfaceVariant = GrisNoche,
    outline = BordeNoche,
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
    onSurfaceVariant = Gris,
    outline = Borde,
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

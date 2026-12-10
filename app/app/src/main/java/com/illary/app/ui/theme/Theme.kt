package com.illary.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val IllariLightColors = lightColorScheme(
    primary = RosaPalo,
    onPrimary = Ciruela,
    secondary = AzulLago,
    onSecondary = BlancoPuro,
    tertiary = DoradoSol,
    onTertiary = Ciruela,
    background = Crema,
    onBackground = Ciruela,
    surface = BlancoPuro,
    onSurface = Ciruela,
    surfaceVariant = Crema,
    onSurfaceVariant = TextoSecundario,
    outline = BordeSuave,
    error = ErrorRojo,
    onError = BlancoPuro,
)

@Composable
fun IllariTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = IllariLightColors,
        typography = IllariTypography,
        shapes = IllariShapes,
        content = content,
    )
}

package com.illary.app.prototipo.ui.screens.resenas

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.illary.app.prototipo.model.Lugar
import com.illary.app.prototipo.ui.components.BotonVolver
import com.illary.app.prototipo.ui.components.Campo
import com.illary.app.prototipo.ui.components.ErrorTexto
import com.illary.app.prototipo.ui.components.Pantalla
import com.illary.app.prototipo.ui.components.Titulo

@Composable
fun ResenaScreen(lugar: Lugar, onVolver: () -> Unit, onPublicar: (puntaje: Int, comentario: String) -> String?) {
    var puntaje by rememberSaveable { mutableIntStateOf(5) }
    var comentario by rememberSaveable { mutableStateOf("") }
    var error by rememberSaveable { mutableStateOf<String?>(null) }

    Pantalla {
        BotonVolver(onVolver)
        Titulo("Tu reseña")
        Text(lugar.nombre, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(8.dp))
        Row {
            (1..5).forEach { n ->
                TextButton(onClick = { puntaje = n }) {
                    Text(
                        "★",
                        fontSize = 30.sp,
                        color = if (n <= puntaje) Color(0xFFE6A817) else MaterialTheme.colorScheme.outline,
                    )
                }
            }
        }
        Campo(comentario, { comentario = it }, "Cuenta tu experiencia", lineas = 3)
        ErrorTexto(error)
        Button(onClick = { error = onPublicar(puntaje, comentario) }, modifier = Modifier.fillMaxWidth()) {
            Text("Publicar reseña")
        }
    }
}

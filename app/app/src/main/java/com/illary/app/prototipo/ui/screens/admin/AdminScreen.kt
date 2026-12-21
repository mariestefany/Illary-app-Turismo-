package com.illary.app.prototipo.ui.screens.admin

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.illary.app.prototipo.model.Lugar
import com.illary.app.prototipo.model.Resena
import com.illary.app.prototipo.ui.components.Apoyo
import com.illary.app.prototipo.ui.components.Pantalla
import com.illary.app.prototipo.ui.components.Seccion
import com.illary.app.prototipo.ui.components.Tarjeta
import com.illary.app.prototipo.ui.components.Titulo
import com.illary.app.prototipo.ui.components.Vacio

@Composable
fun AdminScreen(
    lugares: List<Lugar>,
    resenas: List<Resena>,
    onAprobar: (Int) -> Unit,
    onOcultar: (Int) -> Unit,
) {
    val pendientes = lugares.filter { it.estado == "pendiente" }
    val publicadas = resenas.filter { it.estado == "publicado" }

    Pantalla {
        Titulo("Administración")
        Seccion("Negocios por aprobar")
        if (pendientes.isEmpty()) Vacio("No hay negocios pendientes.")
        pendientes.forEach { l ->
            Tarjeta {
                Text(l.nombre, fontWeight = FontWeight.SemiBold)
                Apoyo(l.tipo)
                Button(onClick = { onAprobar(l.id) }, modifier = Modifier.padding(top = 8.dp)) { Text("Aprobar") }
            }
        }
        Seccion("Reseñas publicadas")
        if (publicadas.isEmpty()) Vacio("No hay reseñas.")
        publicadas.forEach { r ->
            val nombre = lugares.firstOrNull { it.id == r.lugarId }?.nombre ?: "un lugar eliminado"
            Tarjeta {
                Text("${r.autor} sobre $nombre", fontWeight = FontWeight.SemiBold)
                Text(r.comentario)
                OutlinedButton(onClick = { onOcultar(r.id) }, modifier = Modifier.padding(top = 8.dp)) { Text("Ocultar") }
            }
        }
    }
}

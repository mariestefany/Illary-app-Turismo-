package com.illary.app.prototipo.ui.screens.detalle

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import com.illary.app.prototipo.ui.components.BotonVolver
import com.illary.app.prototipo.ui.components.Pantalla
import com.illary.app.prototipo.ui.components.Portada
import com.illary.app.prototipo.ui.components.Seccion
import com.illary.app.prototipo.ui.components.Tarjeta
import com.illary.app.prototipo.ui.components.Titulo
import com.illary.app.prototipo.ui.components.Vacio

@Composable
fun DetalleScreen(
    lugar: Lugar,
    resenas: List<Resena>,
    promedio: String,
    tieneHistoria: Boolean,
    onVolver: () -> Unit,
    onHistoria: () -> Unit,
    onReservar: () -> Unit,
    onItinerario: () -> Unit,
    onEscribirResena: () -> Unit,
) {
    val visibles = resenas.filter { it.estado == "publicado" }
    Pantalla {
        BotonVolver(onVolver)
        Portada(lugar.emoji)
        Spacer(Modifier.height(12.dp))
        Titulo(lugar.nombre)
        Apoyo("${lugar.tipo}, ⭐ $promedio")
        Spacer(Modifier.height(8.dp))
        Text(lugar.descripcion)
        Spacer(Modifier.height(12.dp))

        if (tieneHistoria) {
            Button(onClick = onHistoria, modifier = Modifier.fillMaxWidth()) { Text("📖 Conocer su historia") }
        }
        OutlinedButton(onClick = onReservar, modifier = Modifier.fillMaxWidth()) { Text("Reservar") }
        OutlinedButton(onClick = onItinerario, modifier = Modifier.fillMaxWidth()) { Text("Agregar al itinerario") }

        Seccion("Reseñas")
        if (visibles.isEmpty()) {
            Vacio("Aún no hay reseñas. Sé la primera persona en opinar.")
        } else {
            visibles.forEach { r ->
                Tarjeta {
                    Text("${r.autor} · ${"★".repeat(r.puntaje)}", fontWeight = FontWeight.SemiBold)
                    Text(r.comentario)
                }
            }
        }
        OutlinedButton(onClick = onEscribirResena, modifier = Modifier.fillMaxWidth()) { Text("Escribir reseña") }
    }
}

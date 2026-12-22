package com.illary.app.prototipo.ui.screens.detalle

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.illary.app.prototipo.model.Lugar
import com.illary.app.prototipo.model.Resena
import com.illary.app.prototipo.ui.components.Apoyo
import com.illary.app.prototipo.ui.components.BotonVolver
import com.illary.app.prototipo.ui.components.Campo
import com.illary.app.prototipo.ui.components.Cargando
import com.illary.app.prototipo.ui.components.ErrorTexto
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
    esFavorito: Boolean,
    estaAutenticado: Boolean,
    cargandoResenas: Boolean,
    enviandoResena: Boolean,
    errorResenas: String?,
    onVolver: () -> Unit,
    onToggleFavorito: () -> Unit,
    onHistoria: () -> Unit,
    onReservar: () -> Unit,
    onItinerario: () -> Unit,
    onReintentarResenas: () -> Unit,
    onPublicarResena: (puntaje: Int, comentario: String, onError: (String?) -> Unit, onExito: () -> Unit) -> Unit,
    onEscribirResena: () -> Unit,
) {
    val visibles = resenas.filter { it.estado == "publicado" }
    var puntaje by rememberSaveable(lugar.id) { mutableIntStateOf(5) }
    var comentario by rememberSaveable(lugar.id) { mutableStateOf("") }
    var errorForm by rememberSaveable(lugar.id) { mutableStateOf<String?>(null) }

    Pantalla {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BotonVolver(onVolver)
            FilledTonalButton(onClick = onToggleFavorito) {
                Text(if (esFavorito) "❤️ Guardado" else "🤍 Favorito")
            }
        }
        Portada(lugar.emoji, lugar.imagenUrl)
        Spacer(Modifier.height(12.dp))
        Titulo(lugar.nombre)
        Apoyo("${lugar.tipo}, ⭐ $promedio")
        if (lugar.direccion.isNotBlank()) Apoyo("📍 ${lugar.direccion}")
        if (lugar.horario.isNotBlank()) Apoyo("🕒 ${lugar.horario}")
        if (lugar.contacto.isNotBlank()) Apoyo("📞 ${lugar.contacto}")
        Spacer(Modifier.height(8.dp))
        Text(lugar.descripcion)
        Spacer(Modifier.height(12.dp))

        if (tieneHistoria) {
            Button(onClick = onHistoria, modifier = Modifier.fillMaxWidth()) { Text("📖 Conocer su historia") }
        }
        OutlinedButton(onClick = onItinerario, modifier = Modifier.fillMaxWidth()) { Text("Agregar al itinerario") }
        OutlinedButton(onClick = onReservar, modifier = Modifier.fillMaxWidth()) { Text("Reservar (opcional)") }

        Seccion("Deja tu reseña")
        if (estaAutenticado) {
            Tarjeta {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    (1..5).forEach { n ->
                        TextButton(onClick = { puntaje = n }) {
                            Text(
                                "★",
                                fontSize = 26.sp,
                                color = if (n <= puntaje) Color(0xFFE6A817) else MaterialTheme.colorScheme.outline,
                            )
                        }
                    }
                }
                Campo(
                    valor = comentario,
                    alCambiar = { comentario = it; errorForm = null },
                    etiqueta = "Cuenta tu experiencia",
                    lineas = 3,
                )
                ErrorTexto(errorForm)
                Button(
                    onClick = {
                        onPublicarResena(
                            puntaje,
                            comentario,
                            { errorForm = it },
                            { comentario = ""; puntaje = 5; errorForm = null },
                        )
                    },
                    enabled = !enviandoResena,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(if (enviandoResena) "Publicando..." else "Publicar reseña")
                }
            }
        } else {
            OutlinedButton(onClick = onEscribirResena, modifier = Modifier.fillMaxWidth()) {
                Text("Inicia sesión para escribir una reseña")
            }
        }

        Seccion("Reseñas")
        if (errorResenas != null) {
            ErrorTexto(errorResenas)
            OutlinedButton(onClick = onReintentarResenas, modifier = Modifier.padding(bottom = 8.dp)) {
                Text("Reintentar")
            }
        }
        if (cargandoResenas && visibles.isEmpty()) {
            Cargando("Cargando reseñas...")
        } else if (visibles.isEmpty()) {
            Vacio("Aún no hay reseñas publicadas. Sé la primera persona en opinar.")
        } else {
            visibles.forEach { r ->
                Tarjeta {
                    Text("${r.autor} · ${"★".repeat(r.puntaje)}", fontWeight = FontWeight.SemiBold)
                    Text(r.comentario)
                }
            }
        }
    }
}

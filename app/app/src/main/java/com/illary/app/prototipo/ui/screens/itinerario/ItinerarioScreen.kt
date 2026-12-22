package com.illary.app.prototipo.ui.screens.itinerario

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.illary.app.data.api.emojiPorTipo
import com.illary.app.prototipo.model.Itinerario
import com.illary.app.prototipo.model.Lugar
import com.illary.app.prototipo.ui.components.Apoyo
import com.illary.app.prototipo.ui.components.Campo
import com.illary.app.prototipo.ui.components.Cargando
import com.illary.app.prototipo.ui.components.ErrorTexto
import com.illary.app.prototipo.ui.components.Fila
import com.illary.app.prototipo.ui.components.Pantalla
import com.illary.app.prototipo.ui.components.Seccion
import com.illary.app.prototipo.ui.components.Tarjeta
import com.illary.app.prototipo.ui.components.Titulo
import com.illary.app.prototipo.ui.components.Vacio
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ItinerarioScreen(
    itinerarios: List<Itinerario>,
    itinerarioActivo: Itinerario?,
    lugares: List<Lugar>,
    cargando: Boolean,
    error: String?,
    onReintentar: () -> Unit,
    onSeleccionar: (Int) -> Unit,
    onCrear: (nombre: String, fecha: String) -> String?,
    onEliminar: (Int) -> Unit,
    onSubir: (Int) -> Unit,
    onBajar: (Int) -> Unit,
    onQuitar: (Int) -> Unit,
) {
    var mostrarNuevo by rememberSaveable { mutableStateOf(false) }
    var nombre by rememberSaveable { mutableStateOf("") }
    var fecha by rememberSaveable { mutableStateOf(LocalDate.now().toString()) }
    var errorForm by rememberSaveable { mutableStateOf<String?>(null) }

    Pantalla {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Titulo("Mis itinerarios")
            TextButton(onClick = { mostrarNuevo = !mostrarNuevo; errorForm = null }) {
                Text(if (mostrarNuevo) "Cancelar" else "+ Nuevo")
            }
        }
        Apoyo("Crea planes por día y ordena tus paradas.")

        if (mostrarNuevo) {
            Spacer(Modifier.height(8.dp))
            Tarjeta {
                Text("Nuevo itinerario", fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(6.dp))
                Campo(nombre, { nombre = it; errorForm = null }, "Nombre (ej. Día 1 en Puno)")
                Campo(fecha, { fecha = it; errorForm = null }, "Fecha (AAAA-MM-DD)")
                ErrorTexto(errorForm)
                Button(
                    onClick = {
                        val err = onCrear(nombre, fecha)
                        errorForm = err
                        if (err == null) {
                            nombre = ""
                            mostrarNuevo = false
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) { Text("Crear itinerario") }
            }
        }

        if (error != null) {
            Spacer(Modifier.height(8.dp))
            ErrorTexto(error)
            OutlinedButton(onClick = onReintentar) { Text("Reintentar") }
        }

        if (cargando && itinerarios.isEmpty()) {
            Cargando("Cargando itinerarios...")
            return@Pantalla
        }

        if (itinerarios.isEmpty()) {
            Spacer(Modifier.height(8.dp))
            Vacio("Aún no tienes itinerarios. Toca \"+ Nuevo\" o agrega un lugar desde su detalle.")
            return@Pantalla
        }

        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()).padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            itinerarios.forEach { it ->
                FilterChip(
                    selected = it.id == itinerarioActivo?.id,
                    onClick = { onSeleccionar(it.id) },
                    label = { Text("${it.nombre} (${it.fecha})") },
                )
            }
        }

        val activo = itinerarioActivo ?: return@Pantalla
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Seccion("${activo.nombre} · ${activo.fecha}")
            TextButton(onClick = { onEliminar(activo.id) }) { Text("Eliminar") }
        }

        val paradas = activo.paradas.sortedBy { it.orden }
        if (paradas.isEmpty()) {
            Vacio("Este itinerario no tiene paradas todavía. Abre un lugar y toca Agregar al itinerario.")
        } else {
            paradas.forEachIndexed { i, parada ->
                val lugar = lugares.firstOrNull { it.id == parada.lugarId }
                val emoji = lugar?.emoji ?: emojiPorTipo(parada.lugarTipo)
                val tituloLugar = lugar?.nombre ?: parada.lugarNombre.ifBlank { "Lugar #${parada.lugarId}" }
                val tipoLugar = lugar?.tipo ?: parada.lugarTipo
                Fila(emoji, "${parada.horaSugerida} · $tituloLugar", "Parada ${i + 1} · $tipoLugar", imagenUrl = lugar?.imagenUrl.orEmpty()) {
                    Row(
                        modifier = Modifier.padding(top = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        OutlinedButton(onClick = { onSubir(i) }, enabled = i > 0) { Text("↑") }
                        OutlinedButton(onClick = { onBajar(i) }, enabled = i < paradas.lastIndex) { Text("↓") }
                        OutlinedButton(onClick = { onQuitar(i) }) { Text("Quitar") }
                    }
                }
            }
        }
    }
}

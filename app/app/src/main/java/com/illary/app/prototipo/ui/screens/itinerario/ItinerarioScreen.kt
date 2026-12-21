package com.illary.app.prototipo.ui.screens.itinerario

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.illary.app.prototipo.model.Lugar
import com.illary.app.prototipo.ui.components.Apoyo
import com.illary.app.prototipo.ui.components.Fila
import com.illary.app.prototipo.ui.components.Pantalla
import com.illary.app.prototipo.ui.components.Titulo
import com.illary.app.prototipo.ui.components.Vacio

@Composable
fun ItinerarioScreen(
    paradas: List<Int>,
    lugares: List<Lugar>,
    onSubir: (Int) -> Unit,
    onBajar: (Int) -> Unit,
    onQuitar: (Int) -> Unit,
) {
    Pantalla {
        Titulo("Mi día en Puno")
        Apoyo("Ordena tus paradas con las flechas.")
        if (paradas.isEmpty()) {
            Vacio("Tu itinerario está vacío. Abre un lugar y toca Agregar al itinerario, o usa una ruta.")
        }
        paradas.forEachIndexed { i, id ->
            val l = lugares.firstOrNull { it.id == id } ?: return@forEachIndexed
            Fila(l.emoji, "${9 + i * 2}:00 · ${l.nombre}", l.tipo) {
                Row(
                    modifier = Modifier.padding(top = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    OutlinedButton(onClick = { onSubir(i) }) { Text("↑") }
                    OutlinedButton(onClick = { onBajar(i) }) { Text("↓") }
                    OutlinedButton(onClick = { onQuitar(i) }) { Text("Quitar") }
                }
            }
        }
    }
}

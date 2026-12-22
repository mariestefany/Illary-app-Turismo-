package com.illary.app.prototipo.ui.screens.rutas

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.illary.app.prototipo.model.Lugar
import com.illary.app.prototipo.model.Ruta
import com.illary.app.prototipo.ui.components.Apoyo
import com.illary.app.prototipo.ui.components.BotonVolver
import com.illary.app.prototipo.ui.components.Fila
import com.illary.app.prototipo.ui.components.Pantalla
import com.illary.app.prototipo.ui.components.Portada
import com.illary.app.prototipo.ui.components.Titulo

@Composable
fun RutasScreen(rutas: List<Ruta>, onRuta: (Int) -> Unit) {
    Pantalla {
        Titulo("Rutas")
        Apoyo("Recorridos armados para que no tengas que planear nada.")
        Spacer(Modifier.height(12.dp))
        rutas.forEach { r ->
            Fila(r.emoji, r.nombre, "${r.duracion}, ${r.lugarIds.size} paradas", onClick = { onRuta(r.id) })
        }
    }
}

@Composable
fun RutaDetalleScreen(
    ruta: Ruta,
    lugares: List<Lugar>,
    tieneHistoria: (Int) -> Boolean,
    onVolver: () -> Unit,
    onLugar: (Int) -> Unit,
    onVerEnMapa: () -> Unit,
    onUsar: () -> Unit,
) {
    Pantalla {
        BotonVolver(onVolver)
        Portada(ruta.emoji)
        Spacer(Modifier.height(12.dp))
        Titulo(ruta.nombre)
        Apoyo("${ruta.duracion}, ${ruta.lugarIds.size} paradas")
        Spacer(Modifier.height(8.dp))
        Text(ruta.descripcion)
        Spacer(Modifier.height(12.dp))
        ruta.lugarIds.forEachIndexed { i, id ->
            val l = lugares.firstOrNull { it.id == id } ?: return@forEachIndexed
            val historia = if (tieneHistoria(id)) " · 📖 con historia" else ""
            Fila(l.emoji, "${9 + i * 2}:00 · ${l.nombre}", "${l.tipo}$historia", imagenUrl = l.imagenUrl, onClick = { onLugar(id) })
        }
        Button(onClick = onVerEnMapa, modifier = Modifier.fillMaxWidth()) { Text("Ver en el mapa") }
        OutlinedButton(onClick = onUsar, modifier = Modifier.fillMaxWidth()) { Text("Usar como mi itinerario") }
    }
}

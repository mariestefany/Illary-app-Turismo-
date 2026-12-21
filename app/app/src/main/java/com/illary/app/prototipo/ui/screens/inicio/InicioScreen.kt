package com.illary.app.prototipo.ui.screens.inicio

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.illary.app.prototipo.model.Lugar
import com.illary.app.prototipo.model.Ruta
import com.illary.app.prototipo.ui.components.Apoyo
import com.illary.app.prototipo.ui.components.Fila
import com.illary.app.prototipo.ui.components.Pantalla
import com.illary.app.prototipo.ui.components.Seccion
import com.illary.app.prototipo.ui.components.Titulo
import com.illary.app.prototipo.ui.components.Vacio

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InicioScreen(
    lugares: List<Lugar>,
    rutas: List<Ruta>,
    promedio: (Int) -> String,
    tieneHistoria: (Int) -> Boolean,
    onLugar: (Int) -> Unit,
    onRuta: (Int) -> Unit,
) {
    var consulta by rememberSaveable { mutableStateOf("") }
    var tipo by rememberSaveable { mutableStateOf("todos") }
    val filtrados = lugares.filter {
        it.estado == "publicado" &&
            (tipo == "todos" || it.tipo == tipo) &&
            it.nombre.contains(consulta.trim(), ignoreCase = true)
    }

    Pantalla {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        ) {
            Column(Modifier.padding(16.dp)) {
                Apoyo("Hoy en Puno")
                Titulo("Descubre Puno")
                Text("Historias, rutas y lugares del altiplano.")
            }
        }

        Seccion("Rutas para hoy")
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            rutas.forEach { r ->
                Card(
                    modifier = Modifier.width(160.dp).clickable { onRuta(r.id) },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                ) {
                    Column(Modifier.padding(12.dp)) {
                        Text(r.emoji, fontSize = 26.sp)
                        Text(r.nombre, fontWeight = FontWeight.Bold)
                        Apoyo("${r.duracion}, ${r.lugarIds.size} paradas")
                    }
                }
            }
        }

        Seccion("Explora")
        OutlinedTextField(
            value = consulta,
            onValueChange = { consulta = it },
            label = { Text("Buscar lugares") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()).padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf("todos", "atractivo", "restaurante", "hotel").forEach { t ->
                FilterChip(selected = tipo == t, onClick = { tipo = t }, label = { Text(t) })
            }
        }

        if (filtrados.isEmpty()) {
            Vacio("No hay lugares con ese filtro. Prueba con otra categoría.")
        } else {
            filtrados.forEach { l ->
                val historia = if (tieneHistoria(l.id)) " · 📖 con historia" else ""
                Fila(l.emoji, l.nombre, "${l.tipo}, ⭐ ${promedio(l.id)}$historia", onClick = { onLugar(l.id) })
            }
        }
    }
}

package com.illary.app.prototipo.ui.screens.inicio

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.illary.app.prototipo.model.Lugar
import com.illary.app.prototipo.model.Ruta
import com.illary.app.prototipo.ui.components.Apoyo
import com.illary.app.prototipo.ui.components.Cargando
import com.illary.app.prototipo.ui.components.ErrorTexto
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
    consulta: String,
    tipo: String,
    cargando: Boolean,
    cargandoMas: Boolean,
    hayMas: Boolean,
    error: String?,
    onConsultaChange: (String) -> Unit,
    onTipoChange: (String) -> Unit,
    onReintentar: () -> Unit,
    onCargarMas: () -> Unit,
    promedio: (Int) -> String,
    tieneHistoria: (Int) -> Boolean,
    onLugar: (Int) -> Unit,
    onRuta: (Int) -> Unit,
) {
    val visibles = lugares.filter { it.estado == "publicado" }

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
                    modifier = Modifier
                        .width(164.dp)
                        .height(124.dp)
                        .clickable { onRuta(r.id) },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                ) {
                    Column(
                        modifier = Modifier.fillMaxHeight().padding(12.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column {
                            Text(r.emoji, fontSize = 26.sp)
                            Text(
                                r.nombre,
                                fontWeight = FontWeight.Bold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Apoyo("${r.duracion}, ${r.lugarIds.size} paradas")
                    }
                }
            }
        }

        Seccion("Explora")
        OutlinedTextField(
            value = consulta,
            onValueChange = onConsultaChange,
            label = { Text("Buscar lugares") },
            singleLine = true,
            trailingIcon = {
                if (consulta.isNotEmpty()) {
                    TextButton(onClick = { onConsultaChange("") }) { Text("✕") }
                }
            },
            modifier = Modifier.fillMaxWidth(),
        )
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()).padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf("todos", "atractivo", "restaurante", "hospedaje", "transporte", "servicio").forEach { t ->
                FilterChip(selected = tipo == t, onClick = { onTipoChange(t) }, label = { Text(t) })
            }
        }

        if (error != null) {
            ErrorTexto(error)
            OutlinedButton(onClick = onReintentar, modifier = Modifier.padding(bottom = 8.dp)) {
                Text("Reintentar")
            }
        }

        if (cargando && visibles.isEmpty()) {
            Cargando("Cargando lugares...")
        } else if (visibles.isEmpty()) {
            Vacio("No hay lugares con ese filtro. Prueba con otra búsqueda o categoría.")
        } else {
            visibles.forEach { l ->
                val historia = if (tieneHistoria(l.id)) " · 📖 con historia" else ""
                Fila(
                    emoji = l.emoji,
                    titulo = l.nombre,
                    apoyo = "${l.tipo}, ⭐ ${promedio(l.id)}$historia",
                    imagenUrl = l.imagenUrl,
                    onClick = { onLugar(l.id) },
                )
            }
            if (hayMas) {
                Spacer(Modifier.height(4.dp))
                OutlinedButton(
                    onClick = onCargarMas,
                    enabled = !cargandoMas,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    if (cargandoMas) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        Spacer(Modifier.width(8.dp))
                        Text("Cargando más...")
                    } else {
                        Text("Cargar más lugares")
                    }
                }
            }
        }
    }
}

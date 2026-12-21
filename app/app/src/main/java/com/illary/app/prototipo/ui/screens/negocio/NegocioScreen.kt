package com.illary.app.prototipo.ui.screens.negocio

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.illary.app.prototipo.model.Lugar
import com.illary.app.prototipo.ui.components.Campo
import com.illary.app.prototipo.ui.components.ErrorTexto
import com.illary.app.prototipo.ui.components.Fila
import com.illary.app.prototipo.ui.components.Insignia
import com.illary.app.prototipo.ui.components.Pantalla
import com.illary.app.prototipo.ui.components.Seccion
import com.illary.app.prototipo.ui.components.Titulo

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NegocioScreen(
    misNegocios: List<Lugar>,
    onCrear: (nombre: String, tipo: String, descripcion: String) -> String?,
) {
    var nombre by rememberSaveable { mutableStateOf("") }
    var tipo by rememberSaveable { mutableStateOf("restaurante") }
    var descripcion by rememberSaveable { mutableStateOf("") }
    var error by rememberSaveable { mutableStateOf<String?>(null) }

    Pantalla {
        Titulo("Mi negocio")
        misNegocios.forEach { l ->
            Fila(l.emoji, l.nombre, l.tipo) { Insignia(l.estado) }
        }
        Seccion("Registrar otro negocio")
        Campo(nombre, { nombre = it }, "Nombre")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(bottom = 8.dp)) {
            listOf("restaurante", "hotel", "atractivo").forEach { t ->
                FilterChip(selected = tipo == t, onClick = { tipo = t }, label = { Text(t) })
            }
        }
        Campo(descripcion, { descripcion = it }, "Descripción", lineas = 3)
        ErrorTexto(error)
        Button(
            onClick = {
                error = onCrear(nombre, tipo, descripcion)
                if (error == null) { nombre = ""; descripcion = "" }
            },
            modifier = Modifier.fillMaxWidth(),
        ) { Text("Enviar a revisión") }
    }
}

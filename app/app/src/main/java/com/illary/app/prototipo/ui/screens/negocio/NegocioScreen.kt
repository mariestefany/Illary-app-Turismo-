package com.illary.app.prototipo.ui.screens.negocio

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
import androidx.compose.ui.unit.dp
import com.illary.app.prototipo.model.Lugar
import com.illary.app.prototipo.ui.components.Apoyo
import com.illary.app.prototipo.ui.components.Campo
import com.illary.app.prototipo.ui.components.Cargando
import com.illary.app.prototipo.ui.components.ErrorTexto
import com.illary.app.prototipo.ui.components.Fila
import com.illary.app.prototipo.ui.components.Insignia
import com.illary.app.prototipo.ui.components.Pantalla
import com.illary.app.prototipo.ui.components.Seccion
import com.illary.app.prototipo.ui.components.Titulo
import com.illary.app.prototipo.ui.components.Vacio

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NegocioScreen(
    misNegocios: List<Lugar>,
    cargando: Boolean,
    guardando: Boolean,
    errorCarga: String?,
    onReintentar: () -> Unit,
    onCrear: (
        nombre: String,
        tipo: String,
        descripcion: String,
        direccion: String,
        horario: String,
        contacto: String,
        onError: (String?) -> Unit,
        onExito: () -> Unit,
    ) -> Unit,
    onEditar: (
        id: Int,
        nombre: String,
        tipo: String,
        descripcion: String,
        direccion: String,
        horario: String,
        contacto: String,
        onError: (String?) -> Unit,
        onExito: () -> Unit,
    ) -> Unit,
) {
    var editandoId by rememberSaveable { mutableStateOf<Int?>(null) }
    var nombre by rememberSaveable { mutableStateOf("") }
    var tipo by rememberSaveable { mutableStateOf("restaurante") }
    var descripcion by rememberSaveable { mutableStateOf("") }
    var direccion by rememberSaveable { mutableStateOf("") }
    var horario by rememberSaveable { mutableStateOf("") }
    var contacto by rememberSaveable { mutableStateOf("") }
    var errorForm by rememberSaveable { mutableStateOf<String?>(null) }

    fun limpiar() {
        editandoId = null
        nombre = ""
        tipo = "restaurante"
        descripcion = ""
        direccion = ""
        horario = ""
        contacto = ""
        errorForm = null
    }

    Pantalla {
        Titulo("Mi negocio")
        Apoyo("Registra o edita tus negocios. Cada cambio pasa a revisión hasta ser aprobado por un administrador.")

        if (errorCarga != null) {
            Spacer(Modifier.height(8.dp))
            ErrorTexto(errorCarga)
            OutlinedButton(onClick = onReintentar) { Text("Reintentar") }
        }

        if (cargando && misNegocios.isEmpty()) {
            Cargando("Cargando negocios...")
        } else if (misNegocios.isEmpty()) {
            Spacer(Modifier.height(8.dp))
            Vacio("Aún no has registrado ningún negocio.")
        } else {
            Spacer(Modifier.height(8.dp))
            misNegocios.forEach { l ->
                Fila(l.emoji, l.nombre, l.tipo, imagenUrl = l.imagenUrl) {
                    if (l.direccion.isNotBlank()) Apoyo("📍 ${l.direccion}")
                    Insignia(l.estado)
                    TextButton(onClick = {
                        editandoId = l.id
                        nombre = l.nombre
                        tipo = if (l.tipo == "hotel") "hospedaje" else l.tipo
                        descripcion = l.descripcion
                        direccion = l.direccion
                        horario = l.horario
                        contacto = l.contacto
                        errorForm = null
                    }) {
                        Text("Editar")
                    }
                }
            }
        }

        Seccion(if (editandoId != null) "Editar negocio" else "Registrar negocio")
        Campo(nombre, { nombre = it; errorForm = null }, "Nombre")
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.horizontalScroll(rememberScrollState()).padding(bottom = 8.dp),
        ) {
            listOf("restaurante", "hospedaje", "atractivo", "transporte", "servicio").forEach { t ->
                FilterChip(selected = tipo == t, onClick = { tipo = t }, label = { Text(t) })
            }
        }
        Campo(descripcion, { descripcion = it; errorForm = null }, "Descripción", lineas = 3)
        Campo(direccion, { direccion = it }, "Dirección")
        Campo(horario, { horario = it }, "Horario (ej. 08:00 - 20:00)")
        Campo(contacto, { contacto = it }, "Contacto (teléfono o correo)")
        ErrorTexto(errorForm)

        val actualId = editandoId
        Button(
            onClick = {
                if (actualId != null) {
                    onEditar(
                        actualId, nombre, tipo, descripcion, direccion, horario, contacto,
                        { errorForm = it },
                        { limpiar() },
                    )
                } else {
                    onCrear(
                        nombre, tipo, descripcion, direccion, horario, contacto,
                        { errorForm = it },
                        { limpiar() },
                    )
                }
            },
            enabled = !guardando,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                when {
                    guardando -> "Guardando..."
                    actualId != null -> "Guardar cambios"
                    else -> "Enviar a revisión"
                }
            )
        }
        if (actualId != null) {
            OutlinedButton(onClick = { limpiar() }, modifier = Modifier.fillMaxWidth()) {
                Text("Cancelar edición")
            }
        }
    }
}

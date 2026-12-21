package com.illary.app.prototipo.ui.screens.reservar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.illary.app.prototipo.model.Lugar
import com.illary.app.prototipo.model.Reserva
import com.illary.app.prototipo.ui.components.Apoyo
import com.illary.app.prototipo.ui.components.BotonVolver
import com.illary.app.prototipo.ui.components.Campo
import com.illary.app.prototipo.ui.components.ErrorTexto
import com.illary.app.prototipo.ui.components.Insignia
import com.illary.app.prototipo.ui.components.Pantalla
import com.illary.app.prototipo.ui.components.Tarjeta
import com.illary.app.prototipo.ui.components.Titulo
import com.illary.app.prototipo.ui.components.Vacio
import java.time.LocalDate

@Composable
fun ReservarScreen(
    lugar: Lugar,
    onVolver: () -> Unit,
    onEnviar: (fecha: String, personas: Int, nota: String) -> String?,
) {
    var fecha by rememberSaveable { mutableStateOf(LocalDate.now().plusDays(1).toString()) }
    var personas by rememberSaveable { mutableIntStateOf(2) }
    var nota by rememberSaveable { mutableStateOf("") }
    var error by rememberSaveable { mutableStateOf<String?>(null) }

    Pantalla {
        BotonVolver(onVolver)
        Titulo("Reservar")
        Text(lugar.nombre, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(12.dp))
        Campo(fecha, { fecha = it }, "Fecha (AAAA-MM-DD)")
        Text("Personas")
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(onClick = { if (personas > 1) personas-- }) { Text("−") }
            Text("$personas", fontWeight = FontWeight.Bold)
            OutlinedButton(onClick = { if (personas < 20) personas++ }) { Text("+") }
        }
        Spacer(Modifier.height(8.dp))
        Campo(nota, { nota = it }, "Nota para el negocio", lineas = 3)
        ErrorTexto(error)
        Button(onClick = { error = onEnviar(fecha, personas, nota) }, modifier = Modifier.fillMaxWidth()) {
            Text("Enviar solicitud")
        }
    }
}

@Composable
fun MisReservasScreen(
    reservas: List<Reserva>,
    lugares: List<Lugar>,
    esResponsable: Boolean,
    onEstado: (id: Int, estado: String) -> Unit,
) {
    Pantalla {
        Titulo(if (esResponsable) "Reservas de mi negocio" else "Mis reservas")
        if (reservas.isEmpty()) Vacio("No hay reservas todavía. Elige un lugar y toca Reservar.")
        reservas.forEach { r ->
            val l = lugares.firstOrNull { it.id == r.lugarId } ?: return@forEach
            Tarjeta {
                Text(l.nombre, fontWeight = FontWeight.SemiBold)
                Apoyo("${r.fecha}, ${r.personas} personas" + if (r.nota.isNotBlank()) ". ${r.nota}" else "")
                Insignia(r.estado)
                if (esResponsable && r.estado == "pendiente") {
                    Row(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { onEstado(r.id, "confirmada") }) { Text("Confirmar") }
                        OutlinedButton(onClick = { onEstado(r.id, "rechazada") }) { Text("Rechazar") }
                    }
                }
            }
        }
    }
}

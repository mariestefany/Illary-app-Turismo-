package com.illary.app.prototipo.ui.screens.historia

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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.illary.app.prototipo.model.Capitulo
import com.illary.app.prototipo.model.Lugar
import com.illary.app.prototipo.ui.components.Apoyo
import com.illary.app.prototipo.ui.components.BotonVolver
import com.illary.app.prototipo.ui.components.Pantalla
import com.illary.app.prototipo.ui.components.Portada
import com.illary.app.prototipo.ui.components.Tarjeta
import com.illary.app.prototipo.ui.components.Titulo

@Composable
fun HistoriaScreen(lugar: Lugar, capitulos: List<Capitulo>, onVolver: () -> Unit, onTerminar: () -> Unit) {
    var i by rememberSaveable { mutableIntStateOf(0) }
    val cap = capitulos.getOrNull(i) ?: return
    val ultimo = i == capitulos.lastIndex

    Pantalla {
        BotonVolver(onVolver)
        Portada(lugar.emoji, lugar.imagenUrl)
        Spacer(Modifier.height(12.dp))
        Apoyo("${lugar.nombre}, capítulo ${i + 1} de ${capitulos.size}")
        Titulo(cap.titulo)
        Text(cap.texto, modifier = Modifier.padding(vertical = 8.dp))
        Tarjeta {
            Text("Consejo del guía", fontWeight = FontWeight.Bold)
            Text(cap.consejo)
        }
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedButton(onClick = { if (i > 0) i-- }, enabled = i > 0) { Text("← Anterior") }
            Button(onClick = { if (ultimo) onTerminar() else i++ }) { Text(if (ultimo) "Terminar" else "Siguiente →") }
        }
    }
}

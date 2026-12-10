package com.illary.app.ui.screens.itinerario

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun ItinerarioScreen() {
    Column(modifier = Modifier.fillMaxSize().padding(20.dp)) {
        Text("Mis itinerarios", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            "Aquí podrás crear itinerarios por fecha, agregar paradas y reordenarlas con botones subir/bajar (Semana 4).",
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

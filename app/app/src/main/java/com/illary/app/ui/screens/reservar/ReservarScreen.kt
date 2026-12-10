package com.illary.app.ui.screens.reservar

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
fun ReservarScreen() {
    Column(modifier = Modifier.fillMaxSize().padding(20.dp)) {
        Text("Solicitud de reserva (Extensión)", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            "Extensión opcional del proyecto (fechas, personas, nota y estado pendiente/confirmada/rechazada, sin pagos).",
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}
